package com.daworld.vault.bank;

import com.daworld.vault.ModRegistry;
import com.daworld.vault.bank.Banks.Cost;
import com.daworld.vault.bank.Banks.Tab;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * One window for a whole bank: 45 slots that show whichever tab is selected, over the player's inventory.
 * The server decides everything; the client gets the state (see state()) and only draws it.
 * With full access the slots work like a chest. Members with less can't touch the slots directly: clicking one with an
 * item on the cursor, or shift-clicking, deposits; clicking a stack takes it whole and counts towards the daily limit.
 */
public class BankMenu extends AbstractContainerMenu {
    public static final int SLOTS = Banks.FACTION, GX = 110, GY = 36, IY = 144;
    static final Map<Boolean, List<String>> LINES = Map.of(
            true, List.of("Your things rest safe in the void.", "Nothing is lost out here. Only stored.", "The void keeps what you give it. I keep the void."),
            false, List.of("Shared spoils, shared vault.", "Your leader sets the rules. I just guard the airlock.", "A faction that saves together survives together."));

    public final boolean personal;
    public int sel, owned, access;
    /** the last state from the server (client) */
    public CompoundTag state = new CompoundTag();

    private final ServerPlayer sp;              // null on the client
    private final Vec3 at;                      // where the banker is; null = opened by an admin, works anywhere
    private Factions.Faction faction;
    private Tab tab;
    private Container back = new SimpleContainer(SLOTS);
    private boolean dead;
    private int ticks;
    private String find = "";
    private final Map<String, Integer> moved = new HashMap<>();

    /** client */
    public BankMenu(int id, Inventory inv, boolean personal) { this(id, inv, null, personal, null); }

    public BankMenu(int id, Inventory inv, ServerPlayer sp, boolean personal, Vec3 at) {
        super(ModRegistry.BANK_MENU.get(), id);
        this.personal = personal; this.sp = sp; this.at = at;
        View view = new View();
        for (int i = 0; i < SLOTS; i++) addSlot(new BankSlot(view, i, GX + i % 9 * 18 + 1, GY + i / 9 * 18 + 1));
        for (int r = 0; r < 4; r++) for (int c = 0; c < 9; c++)
            addSlot(new Slot(inv, r == 3 ? c : 9 + r * 9 + c, GX + c * 18 + 1, IY + r * 18 + 1 + (r == 3 ? 4 : 0)) { @Override public boolean isActive() { return size() > 0; } });
        if (sp != null) {
            if (!personal) {
                faction = Factions.of(sp);
                if (faction != null) { Banks.adopt(sp.server, faction, sp.getUUID()); node().putString("leader", faction.leader().toString()); }
            }
            bind();
        }
    }

    public static void open(ServerPlayer p, boolean personal, Vec3 at) {
        if (BankerEvents.oldScript(p.server)) {
            p.sendSystemMessage(Component.literal("The Vault is sealed: an admin must delete kubejs/server_scripts/dw_bank.js and restart (the mod runs the bank now).").withStyle(net.minecraft.ChatFormatting.RED));
            return;
        }
        p.openMenu(new SimpleMenuProvider((id, inv, pl) -> new BankMenu(id, inv, p, personal, at), Component.literal(personal ? "Personal Banking" : "Faction Vaults")), b -> b.writeBoolean(personal));
        if (p.containerMenu instanceof BankMenu m) { List<String> l = LINES.get(personal); m.sync("open", l.get(p.getRandom().nextInt(l.size()))); }
    }

    // ---------- the slots ----------
    /** slots shown for the selected tab: none while it is locked */
    public int size() { return sel < owned ? personal ? Banks.PERSONAL : Banks.FACTION : 0; }

    final class View implements Container {
        boolean in(int i) { return i >= 0 && i < back.getContainerSize(); }
        @Override public int getContainerSize() { return SLOTS; }
        @Override public boolean isEmpty() { return back.isEmpty(); }
        @Override public ItemStack getItem(int i) { return in(i) ? back.getItem(i) : ItemStack.EMPTY; }
        @Override public ItemStack removeItem(int i, int n) { return in(i) ? back.removeItem(i, n) : ItemStack.EMPTY; }
        @Override public ItemStack removeItemNoUpdate(int i) { return in(i) ? back.removeItemNoUpdate(i) : ItemStack.EMPTY; }
        @Override public void setItem(int i, ItemStack s) { if (in(i)) back.setItem(i, s); }
        @Override public void setChanged() { back.setChanged(); }
        @Override public boolean stillValid(Player p) { return true; }
        @Override public void clearContent() {}
    }

    final class BankSlot extends Slot {
        BankSlot(Container c, int i, int x, int y) { super(c, i, x, y); }
        @Override public boolean isActive() { return getContainerSlot() < size() && access > Banks.NONE; }
        boolean open() { return isActive() && access == Banks.FULL && (tab == null || tab.free(getContainerSlot())); }
        @Override public boolean mayPlace(ItemStack s) { return open(); }       // any item, always
        @Override public boolean mayPickup(Player p) { return open(); }
    }

    @Override public boolean stillValid(Player p) { return !dead && (sp == null || at == null || p.position().distanceToSqr(at) < 144); }

    @Override public ItemStack quickMoveStack(Player p, int i) {
        Slot s = slots.get(i);
        if (!s.hasItem() || !s.mayPickup(p)) return ItemStack.EMPTY;
        ItemStack st = s.getItem(), was = st.copy();
        if (i < SLOTS ? !moveItemStackTo(st, SLOTS, SLOTS + 36, true) : size() == 0 || !moveItemStackTo(st, 0, size(), false)) return ItemStack.EMPTY;
        if (st.isEmpty()) s.setByPlayer(ItemStack.EMPTY); else s.setChanged();
        if (st.getCount() == was.getCount()) return ItemStack.EMPTY;
        s.onTake(p, st);
        return was;
    }

    @Override public void clicked(int i, int button, ClickType type, Player p) {
        boolean bank = i >= 0 && i < SLOTS, special = access < Banks.FULL && (bank || type == ClickType.QUICK_MOVE);
        if (sp == null) { if (!special) super.clicked(i, button, type, p); return; }
        if (!refresh()) return;
        special = access < Banks.FULL && (bank || type == ClickType.QUICK_MOVE);
        track(special ? () -> limited(i, button, type) : () -> super.clicked(i, button, type, p));
    }

    /** runs a change and remembers what it moved, for the vault log */
    private void track(Runnable r) {
        if (personal || tab == null) { r.run(); return; }
        Map<String, Integer> before = tab.counts();
        r.run();
        Map<String, Integer> after = tab.counts();
        Set<String> names = new HashSet<>(before.keySet()); names.addAll(after.keySet());
        for (String n : names) { int d = after.getOrDefault(n, 0) - before.getOrDefault(n, 0); if (d != 0) moved.merge(n, d, Integer::sum); }
    }
    private void flush() {
        if (tab != null && !personal) moved.forEach((n, d) -> { if (d != 0) Banks.log(node(), sel, sp.getGameProfile().getName(), d < 0, Math.abs(d), n); });
        moved.clear();
    }

    private void limited(int i, int button, ClickType type) {
        if (tab == null || i < 0 || i >= slots.size()) return;
        Slot s = slots.get(i);
        if (i >= SLOTS) {                                        // shift-click in the inventory
            if (access >= Banks.DEPOSIT && s.hasItem()) s.set(tab.insert(s.getItem()));
            return;
        }
        ItemStack held = getCarried();
        if (!held.isEmpty()) {
            if (type != ClickType.PICKUP || access < Banks.DEPOSIT) return;
            ItemStack left = tab.insert(held.copyWithCount(button == 1 ? 1 : held.getCount()));
            int in = (button == 1 ? 1 : held.getCount()) - left.getCount();
            held.shrink(in); setCarried(held);
            return;
        }
        ItemStack st = i < tab.getContainerSize() ? tab.getItem(i) : ItemStack.EMPTY;
        if (st.isEmpty() || type != ClickType.PICKUP && type != ClickType.QUICK_MOVE) return;
        if (access != Banks.LIMITED) { sync("error", access == Banks.VIEW ? "Look, but don't touch. Your leader's rules." : "This tab only takes deposits."); return; }
        int lim = Banks.limit(node(), sel);
        if (Banks.taken(node(), sp.getUUID(), sel) >= lim) { sync("error", "You've taken your " + lim + " stacks for today from this tab."); return; }
        ItemStack got = st.copy();
        sp.getInventory().add(got);
        int n = st.getCount() - got.getCount();
        if (n <= 0) { sync("error", "Your inventory is full."); return; }
        tab.removeItem(i, n);
        Banks.addTaken(node(), sp.getUUID(), sel);
        sync("", "");
    }

    @Override public void removed(Player p) { if (sp != null) flush(); super.removed(p); }

    @Override public void broadcastChanges() {
        if (sp != null && ++ticks % 20 == 0) refresh();
        super.broadcastChanges();
    }

    // ---------- the server's side ----------
    private UUID ownerId() { return personal ? sp.getUUID() : faction.id(); }
    private CompoundTag node() { return Banks.node(sp.server, personal, ownerId()); }
    private boolean none() { return !personal && faction == null; }
    private int accessTo(int t) { return personal || faction != null && faction.officer() ? Banks.FULL : none() ? Banks.NONE : Banks.access(node(), t); }

    private void bind() {
        owned = none() ? 0 : Banks.owned(node(), personal);
        sel = Math.clamp(sel, 0, Math.min(owned, Banks.TABS - 1));
        access = accessTo(sel);
        tab = sel < owned ? Banks.tab(sp.server, personal, ownerId(), sel) : null;
        // a tab the player may not see is never sent to them
        back = tab == null || access == Banks.NONE ? new SimpleContainer(0) : tab;
    }

    /** rank, rules or tabs may have changed while the window is open; false when it has to close */
    private boolean refresh() {
        if (dead) return false;
        if (!personal) {
            Factions.Faction f = Factions.of(sp);
            if ((f == null) != (faction == null) || f != null && !f.id().equals(faction.id())) { flush(); dead = true; return false; }
            faction = f;
        }
        int a = accessTo(sel), n = none() ? 0 : Banks.owned(node(), personal);
        if (a != access || n != owned) { bind(); sync("", ""); }
        return true;
    }

    public void act(String action, String arg) {
        if (sp == null || !refresh() || none()) return;
        boolean lead = personal || faction.officer();
        String event = "", say = "";
        switch (action) {
            case "tab" -> { int n = num(arg); if (n < 0 || n > Math.min(owned, Banks.TABS - 1)) return; flush(); sel = n; bind(); event = "tab"; }
            case "unlock" -> {
                if (sel != owned) return;
                Cost c = Banks.cost(personal, sel);
                int held = held(c.id());
                if (!lead) { event = "error"; say = "Only your leader or a co-leader can unlock tabs."; }
                else if (held < c.count()) { event = "error"; say = "You need " + (c.count() - held) + " more " + c.name() + "."; }
                else {
                    take(c.id(), c.count());
                    node().putInt("tabs", owned + 1);
                    if (!personal) Banks.log(node(), sel, sp.getGameProfile().getName(), false, c.count(), c.name() + " (unlocked)");
                    bind(); event = "unlocked"; say = personal ? "There. A little more of the dark is yours." : "Airlock cycled. The new bay is yours.";
                }
            }
            case "sort" -> { if (tab == null || access < Banks.FULL) return; tab.sort(); }
            case "deposit" -> {
                if (tab == null || access < Banks.DEPOSIT) return;
                track(() -> {
                    Inventory inv = sp.getInventory();
                    for (int i = 9; i < 36; i++) { ItemStack st = inv.getItem(i); if (!st.isEmpty() && (arg.equals("all") || holds(st))) inv.setItem(i, tab.insert(st)); }
                });
            }
            case "restock" -> { if (tab == null || access < Banks.FULL) return; track(this::restock); }
            case "name" -> {
                if (!lead || sel >= owned) return;
                String s = net.minecraft.util.StringUtil.filterText(arg).strip();
                if (s.isEmpty()) node().remove("name" + sel); else node().putString("name" + sel, s.substring(0, Math.min(14, s.length())));
            }
            case "icon" -> {
                if (!lead || sel >= owned) return;
                if (getCarried().isEmpty()) node().remove("icon" + sel); else node().putString("icon" + sel, BuiltInRegistries.ITEM.getKey(getCarried().getItem()).toString());
            }
            case "access", "limit" -> {
                if (personal || !faction.owner()) return;
                String[] v = arg.split(":"); int t = num(v[0]), n = v.length > 1 ? num(v[1]) : -1;
                if (t < 0 || t >= owned || n < 0) return;
                if (action.equals("access")) node().putInt("a" + t, Math.min(n, Banks.FULL)); else node().putInt("l" + t, Math.clamp(n, 1, 64));
            }
            case "find" -> find = arg.toLowerCase(Locale.ROOT);
            default -> { return; }
        }
        sync(event, say);
    }

    private static int num(String s) { try { return Integer.parseInt(s); } catch (NumberFormatException e) { return -1; } }
    private boolean holds(ItemStack st) { for (int i = 0; i < tab.getContainerSize(); i++) if (tab.getItem(i).is(st.getItem())) return true; return false; }
    private int held(String id) { int n = 0; for (ItemStack s : sp.getInventory().items) if (is(s, id)) n += s.getCount(); return n; }
    private void take(String id, int n) { for (ItemStack s : sp.getInventory().items) if (n > 0 && is(s, id)) { int k = Math.min(n, s.getCount()); s.shrink(k); n -= k; } sp.getInventory().setChanged(); }
    private static boolean is(ItemStack s, String id) { return !s.isEmpty() && BuiltInRegistries.ITEM.getKey(s.getItem()).toString().equals(id); }

    /** tops up the stacks the player already carries */
    private void restock() {
        for (ItemStack st : sp.getInventory().items) {
            if (st.isEmpty()) continue;
            for (int i = 0; i < tab.getContainerSize() && st.getCount() < st.getMaxStackSize(); i++)
                if (ItemStack.isSameItemSameComponents(st, tab.getItem(i))) st.grow(tab.removeItem(i, st.getMaxStackSize() - st.getCount()).getCount());
        }
        sp.getInventory().setChanged();
    }

    private boolean hit(int t) {
        if (find.isEmpty() || accessTo(t) == Banks.NONE) return false;
        Tab x = Banks.tab(sp.server, personal, ownerId(), t);
        return x.counts().keySet().stream().anyMatch(n -> n.toLowerCase(Locale.ROOT).contains(find));
    }

    /** everything the window shows, apart from the items themselves */
    public CompoundTag state(String event, String say) {
        CompoundTag s = new CompoundTag();
        s.putInt("sel", sel); s.putInt("owned", owned); s.putInt("access", access); s.putString("event", event); s.putString("say", say);
        s.putBoolean("none", none());
        if (none()) return s;
        CompoundTag n = node();
        if (!personal) { s.putString("faction", faction.name()); s.putBoolean("owner", faction.owner()); }
        s.putBoolean("lead", personal || faction.officer());
        ListTag tabs = new ListTag();
        for (int t = 0; t < Banks.TABS; t++) {
            CompoundTag c = new CompoundTag();
            if (t < owned) {
                c.putString("name", n.getString("name" + t)); c.putString("icon", n.getString("icon" + t)); c.putInt("mine", accessTo(t)); c.putBoolean("hit", hit(t));
                if (!personal) { c.putInt("access", Banks.access(n, t)); c.putInt("limit", Banks.limit(n, t)); }
            } else c.putString("cost", Banks.cost(personal, t).brief());
            tabs.add(c);
        }
        s.put("tabs", tabs);
        if (sel == owned && owned < Banks.TABS) { Cost c = Banks.cost(personal, sel); s.putInt("need", c.count()); s.putString("needName", c.name()); s.putString("needId", c.id()); s.putInt("held", held(c.id())); }
        if (!personal && sel < owned) {
            s.putInt("taken", Banks.taken(n, sp.getUUID(), sel)); s.putInt("limit", Banks.limit(n, sel));
            ListTag log = n.getList("log" + sel, Tag.TAG_STRING), out = new ListTag();
            if (access > Banks.NONE) for (int i = 0; i < Math.min(16, log.size()); i++) out.add(StringTag.valueOf(log.getString(i)));
            s.put("log", out);
        }
        return s;
    }

    private void sync(String event, String say) {
        if (sp.containerMenu != this) return;
        if (sp.connection != null && sp.connection.hasChannel(BankNet.Show.TYPE)) PacketDistributor.sendToPlayer(sp, new BankNet.Show(containerId, state(event, say)));
        sendAllDataToRemote();
    }

    /** client: the server's word on what is selected and allowed */
    public void apply(CompoundTag s) { state = s; sel = s.getInt("sel"); owned = s.getInt("owned"); access = s.getInt("access"); }

    public static ItemStack icon(String id) {
        ResourceLocation r = id.isEmpty() ? null : ResourceLocation.tryParse(id);
        return r == null ? ItemStack.EMPTY : new ItemStack(BuiltInRegistries.ITEM.get(r));
    }
    public static BlockPos pos(Vec3 v) { return BlockPos.containing(v); }
}
