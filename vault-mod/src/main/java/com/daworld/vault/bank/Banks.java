package com.daworld.vault.bank;

import com.daworld.vault.DaVault;
import com.daworld.vault.bank.KubeData;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

/**
 * The Vault's storage. It keeps the exact data the KubeJS script (dw_bank.js) wrote, in the same place
 * (server.persistentData.dw_bank.{players.<uuid>, factions.<team id>}), so every existing bank carries over as it is:
 *   tabs = tabs owned, t<n> = a tab's items, a<n>/l<n> = member access and daily limit, d<n>_<uuid>_* = taken today, log<n>
 * New here: name<n>, icon<n> and leader (the faction's owner, so a vault can follow them if the party is disbanded).
 * A tab takes any item at all. An item this server can't read (its mod is missing) is kept as raw data, never dropped.
 */
public final class Banks {
    public static final int TABS = 6, PERSONAL = 27, FACTION = 45, LOG_KEEP = 50, DEFAULT_LIMIT = 10;
    public static final int NONE = 0, VIEW = 1, DEPOSIT = 2, LIMITED = 3, FULL = 4;
    static final int[] DEFAULT_ACCESS = {LIMITED, DEPOSIT, DEPOSIT, DEPOSIT, DEPOSIT, DEPOSIT};

    public record Cost(int count, String id, String name, String brief) {}
    /** what the later tabs cost, by what the pack has: its own rare metals and star, else IronStar's metals and the Cosmic Black Hole, else Nether Stars */
    private static final boolean RARE = has("allthemodium") && has("allthetweaks"), OURS = has("ironstar") && has("starwrought");
    private static boolean has(String mod) { return net.neoforged.fml.ModList.get().isLoaded(mod); }
    private static Cost metal(int step, int count) {
        if (RARE) return switch (step) {
            case 1 -> new Cost(count, "allthemodium:allthemodium_ingot", "Allthemodium Ingot", count + " ATM");
            case 2 -> new Cost(count, "allthemodium:vibranium_allthemodium_alloy_ingot", "Vibranium-Allthemodium Alloy", count + (count > 99 ? " Vibran." : " Vibranium"));
            case 3 -> new Cost(count, "allthemodium:unobtainium_vibranium_alloy_ingot", "Unobtainium-Vibranium Alloy", count + (count > 99 ? " Unobt." : " Unobtain."));
            default -> new Cost(count, "allthetweaks:atm_star", "ATM Star", count + (count > 1 ? " ATM Stars" : " ATM Star"));
        };
        if (OURS) return switch (step) {
            case 1 -> new Cost(count, "ironstar:beltium_ingot", "Beltium Ingot", count + " Beltium");
            case 2 -> new Cost(count, "ironstar:shadesteel_ingot", "Shadesteel Ingot", count + " Shadesteel");
            case 3 -> new Cost(count, "ironstar:faultsteel_ingot", "Faultsteel Ingot", count + " Faultsteel");
            default -> new Cost(count, "starwrought:cosmic_black_hole", "Cosmic Black Hole", count + " Black Hole" + (count > 1 ? "s" : ""));
        };
        int stars = step == 4 ? 32 * count : Math.max(1, count / 8); return new Cost(stars, "minecraft:nether_star", "Nether Star", stars + " Stars");
    }
    static final Cost[] PERSONAL_COST = {null, new Cost(8, "minecraft:netherite_block", "Netherite Block", "8 Netherite"), metal(1, 16), metal(2, 32), metal(3, 64), metal(4, 1)};
    static final Cost[] FACTION_COST = {new Cost(5, "minecraft:diamond_block", "Diamond Block", "5 Diamond"), new Cost(40, "minecraft:netherite_block", "Netherite Block", "40 Netherite"), metal(1, 80), metal(2, 160), metal(3, 320), metal(4, 5)};
    public static Cost cost(boolean personal, int tab) { return (personal ? PERSONAL_COST : FACTION_COST)[tab]; }

    // ---------- saved data ----------
    static CompoundTag child(CompoundTag parent, String key) {
        if (!parent.contains(key, Tag.TAG_COMPOUND)) parent.put(key, new CompoundTag());
        return parent.getCompound(key);
    }
    static CompoundTag all(MinecraftServer s, boolean personal) { return child(child(KubeData.server(s), "dw_bank"), personal ? "players" : "factions"); }
    public static CompoundTag node(MinecraftServer s, boolean personal, UUID owner) { return child(all(s, personal), owner.toString()); }
    public static int owned(CompoundTag node, boolean personal) { return Math.min(TABS, personal ? Math.max(1, node.getInt("tabs")) : node.getInt("tabs")); }
    static int access(CompoundTag n, int tab) { return n.contains("a" + tab) ? Math.clamp(n.getInt("a" + tab), 0, FULL) : DEFAULT_ACCESS[tab]; }
    static int limit(CompoundTag n, int tab) { return n.contains("l" + tab) ? n.getInt("l" + tab) : DEFAULT_LIMIT; }
    static int today() { return (int) LocalDate.now().toEpochDay(); }
    static int taken(CompoundTag n, UUID who, int tab) { String k = "d" + tab + "_" + who; return n.getInt(k + "_day") == today() ? n.getInt(k + "_n") : 0; }
    static void addTaken(CompoundTag n, UUID who, int tab) {
        int had = taken(n, who, tab); String k = "d" + tab + "_" + who;
        n.putInt(k + "_day", today()); n.putInt(k + "_n", had + 1);
    }

    static void log(CompoundTag n, int tab, String who, boolean took, int count, String what) {
        ListTag l = n.getList("log" + tab, Tag.TAG_STRING);
        LocalDateTime d = LocalDateTime.now();
        l.add(0, StringTag.valueOf(d.getMonthValue() + "/" + d.getDayOfMonth() + " " + String.format("%02d:%02d", d.getHour(), d.getMinute())
                + "|" + who + "|" + (took ? "took" : "put") + "|" + count + "|" + what.replace('|', '/')));
        while (l.size() > LOG_KEEP) l.remove(l.size() - 1);
        n.put("log" + tab, l);
    }

    // ---------- live tabs: one shared inventory for everyone who has the tab open ----------
    private static final Map<String, Tab> LIVE = new HashMap<>();
    public static Tab tab(MinecraftServer s, boolean personal, UUID owner, int index) {
        return LIVE.computeIfAbsent((personal ? "p:" : "f:") + owner + ":" + index, k -> new Tab(s, personal, owner, index));
    }
    /** forget what is in memory (the server stopped, or a vault changed hands); everything is saved on every change */
    public static void forget() { LIVE.clear(); }

    public static final class Tab extends SimpleContainer {
        final MinecraftServer server; final boolean personal; final UUID owner; final int index;
        /** saved items that can't be read right now, by slot: written back untouched */
        final Map<Integer, CompoundTag> stuck = new TreeMap<>();
        private boolean quiet = true;

        Tab(MinecraftServer s, boolean personal, UUID owner, int index) {
            super(personal ? PERSONAL : FACTION);
            this.server = s; this.personal = personal; this.owner = owner; this.index = index;
            ListTag l = node(s, personal, owner).getList("t" + index, Tag.TAG_COMPOUND);
            for (int i = 0; i < l.size(); i++) {
                CompoundTag t = l.getCompound(i);
                int slot = t.getByte("Slot") & 255;
                ItemStack st = slot < getContainerSize() ? ItemStack.parse(s.registryAccess(), t).orElse(ItemStack.EMPTY) : ItemStack.EMPTY;
                if (st.isEmpty()) { stuck.put(slot, t.copy()); DaVault.LOG.warn("[bank] kept an unreadable item in {} tab {} slot {}: {}", owner, index + 1, slot, t.getString("id")); }
                else setItem(slot, st);
            }
            quiet = false;
        }

        @Override public void setChanged() { super.setChanged(); if (!quiet) save(); }

        void save() {
            ListTag l = new ListTag();
            try {
                for (int i = 0; i < getContainerSize(); i++) {
                    if (getItem(i).isEmpty()) continue;
                    CompoundTag t = new CompoundTag(); t.putByte("Slot", (byte) i);
                    l.add(getItem(i).save(server.registryAccess(), t));
                }
            } catch (RuntimeException e) { DaVault.LOG.error("[bank] couldn't save {} tab {}; the last good save is kept", owner, index + 1, e); return; }
            stuck.values().forEach(t -> l.add(t.copy()));
            node(server, personal, owner).put("t" + index, l);
        }

        boolean free(int slot) { return !stuck.containsKey(slot); }

        /** several changes, one save */
        void batch(Runnable r) { quiet = true; try { r.run(); } finally { quiet = false; setChanged(); } }

        /** adds as much as fits and returns what doesn't */
        public ItemStack insert(ItemStack in) {
            ItemStack left = in.copy();
            batch(() -> {
                for (int i = 0; i < getContainerSize() && !left.isEmpty(); i++) {
                    ItemStack st = getItem(i);
                    if (st.isEmpty() || !ItemStack.isSameItemSameComponents(st, left)) continue;
                    int k = Math.min(left.getCount(), Math.min(getMaxStackSize(st), st.getMaxStackSize()) - st.getCount());
                    if (k > 0) { st.grow(k); left.shrink(k); }
                }
                for (int i = 0; i < getContainerSize() && !left.isEmpty(); i++)
                    if (getItem(i).isEmpty() && free(i)) setItem(i, left.split(Math.min(left.getCount(), left.getMaxStackSize())));
            });
            return left;
        }

        void sort() {
            List<ItemStack> all = new ArrayList<>();
            for (int i = 0; i < getContainerSize(); i++) {
                ItemStack st = getItem(i).copy();
                for (ItemStack a : all) if (!st.isEmpty() && ItemStack.isSameItemSameComponents(a, st)) { int k = Math.min(st.getCount(), a.getMaxStackSize() - a.getCount()); if (k > 0) { a.grow(k); st.shrink(k); } }
                if (!st.isEmpty()) all.add(st);
            }
            all.sort(Comparator.comparing((ItemStack s) -> BuiltInRegistries.ITEM.getKey(s.getItem()).toString()).thenComparing(s -> -s.getCount()));
            batch(() -> { int n = 0; for (int i = 0; i < getContainerSize(); i++) if (free(i)) setItem(i, n < all.size() ? all.get(n++) : ItemStack.EMPTY); });
        }

        /** item name -> how many, to see what a click moved */
        Map<String, Integer> counts() {
            Map<String, Integer> m = new HashMap<>();
            for (int i = 0; i < getContainerSize(); i++) if (!getItem(i).isEmpty()) m.merge(getItem(i).getHoverName().getString(), getItem(i).getCount(), Integer::sum);
            return m;
        }
    }

    // ---------- vaults whose party is gone ----------
    /** the leader of a disbanded party gets its vault back in their new one, as long as that has no tabs yet */
    static boolean adopt(MinecraftServer s, Factions.Faction f, UUID who) {
        if (!f.owner() || node(s, false, f.id()).getInt("tabs") > 0) return false;
        for (UUID id : orphans(s)) if (node(s, false, id).getString("leader").equals(who.toString())) { assign(s, id, f.id()); return true; }
        return false;
    }
    static List<UUID> orphans(MinecraftServer s) {
        List<UUID> out = new ArrayList<>();
        CompoundTag all = all(s, false);
        for (String k : List.copyOf(all.getAllKeys())) {
            try { UUID id = UUID.fromString(k); if (all.getCompound(k).getInt("tabs") > 0 && !Factions.exists(id)) out.add(id); } catch (IllegalArgumentException ignored) {}
        }
        return out;
    }
    static void assign(MinecraftServer s, UUID from, UUID to) {
        CompoundTag all = all(s, false);
        all.put(to.toString(), all.getCompound(from.toString()).copy());
        all.remove(from.toString());
        LIVE.keySet().removeIf(k -> k.startsWith("f:" + from + ":") || k.startsWith("f:" + to + ":"));
        DaVault.LOG.info("[bank] the vault of disbanded party {} moved to {}", from, to);
    }
}
