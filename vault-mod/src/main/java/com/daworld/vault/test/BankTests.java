package com.daworld.vault.test;

import com.daworld.vault.DaVault;
import com.daworld.vault.bank.BankMenu;
import com.daworld.vault.bank.Banker;
import com.daworld.vault.bank.BankerEvents;
import com.daworld.vault.bank.Banks;
import com.daworld.vault.bank.Factions;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Headless checks of the Vault: what players own must survive the move from KubeJS and every kind of click. */
@GameTestHolder(DaVault.MODID)
@PrefixGameTestTemplate(false)
public final class BankTests {
    static final Map<UUID, Factions.Faction> TEAMS = new ConcurrentHashMap<>();
    static final Set<UUID> GONE = ConcurrentHashMap.newKeySet();

    static ServerPlayer player(GameTestHelper h) {
        Factions.testLookup = p -> TEAMS.get(p.getUUID()); Factions.testExists = id -> !GONE.contains(id);
        ServerPlayer p = h.makeMockServerPlayerInLevel();
        p.setGameMode(GameType.SURVIVAL);
        Vec3 at = h.absoluteVec(new Vec3(12.5, 2, 12.5)); p.moveTo(at.x, at.y, at.z, 0, 0);
        p.getInventory().clearContent();
        return p;
    }
    static BankMenu open(ServerPlayer p, boolean personal) { BankMenu m = new BankMenu(7, p.getInventory(), p, personal, null); p.containerMenu = m; return m; }
    static void join(ServerPlayer p, UUID team, UUID leader, int rank) { TEAMS.put(p.getUUID(), new Factions.Faction(team, "Testers", leader, rank == 2, rank >= 1)); }
    static void eq(GameTestHelper h, Object want, Object got, String what) { check(h, want.equals(got), what + ": wanted " + want + ", got " + got); }
    static void check(GameTestHelper h, boolean ok, String what) { if (!ok) h.fail(what); }
    static MinecraftServer srv(GameTestHelper h) { return h.getLevel().getServer(); }
    static int inv(ServerPlayer p, Item i) { return p.getInventory().countItem(i); }
    static int inTab(Banks.Tab t, Item i) { int n = 0; for (int k = 0; k < t.getContainerSize(); k++) if (t.getItem(k).is(i)) n += t.getItem(k).getCount(); return n; }

    static CompoundTag saved(GameTestHelper h, ItemStack s, int slot) { CompoundTag t = new CompoundTag(); t.putByte("Slot", (byte) slot); return (CompoundTag) s.save(h.getLevel().registryAccess(), t); }
    static List<ItemStack> oddments(GameTestHelper h) {
        ItemStack sword = new ItemStack(Items.NETHERITE_SWORD);
        sword.enchant(h.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SHARPNESS), 5);
        sword.setDamageValue(123); sword.set(DataComponents.CUSTOM_NAME, Component.literal("Old Faithful"));
        ItemStack box = new ItemStack(Items.SHULKER_BOX);
        box.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(new ItemStack(Items.DIAMOND, 64), sword.copy())));
        return List.of(sword, box, new ItemStack(Items.TRIDENT), new ItemStack(Items.NETHERITE_INGOT, 33), new ItemStack(Items.BREAD, 17), new ItemStack(Items.DIRT, 64),
                new ItemStack(Items.ENDER_PEARL, 16), new ItemStack(Items.WATER_BUCKET), new ItemStack(Items.RAW_IRON, 5), new ItemStack(Items.COMMAND_BLOCK, 2));
    }

    /** a bank exactly as dw_bank.js saved it opens with every item in its slot, and closing it leaves the data equal */
    @GameTest(template = "arena", timeoutTicks = 40)
    public static void bankCarriesOver(GameTestHelper h) {
        ServerPlayer p = player(h);
        CompoundTag n = Banks.node(srv(h), true, p.getUUID());
        n.putInt("tabs", 2);
        ListTag l = new ListTag(); List<ItemStack> odd = oddments(h);
        for (int i = 0; i < odd.size(); i++) l.add(saved(h, odd.get(i), i * 2 + 3));
        n.put("t1", l); Tag before = l.copy();
        BankMenu m = open(p, true);
        eq(h, 2, m.owned, "tabs owned");
        m.act("tab", "1");
        for (int i = 0; i < odd.size(); i++) check(h, ItemStack.matches(odd.get(i), m.slots.get(i * 2 + 3).getItem()), "slot " + (i * 2 + 3) + " holds " + m.slots.get(i * 2 + 3).getItem());
        Banks.tab(srv(h), true, p.getUUID(), 1).setChanged();
        eq(h, before, n.getList("t1", Tag.TAG_COMPOUND), "saved data after a save");
        h.succeed();
    }

    /** any item goes in any tab, and comes out unchanged */
    @GameTest(template = "arena", timeoutTicks = 40)
    public static void bankTakesAnything(GameTestHelper h) {
        ServerPlayer p = player(h);
        BankMenu m = open(p, true);
        m.act("name", "Ores");                                   // a name is only a label
        List<ItemStack> odd = oddments(h);
        for (int i = 0; i < odd.size(); i++) p.getInventory().setItem(9 + i, odd.get(i).copy());
        for (int i = 0; i < odd.size(); i++) m.clicked(BankMenu.SLOTS + i, 0, ClickType.QUICK_MOVE, p);
        check(h, p.getInventory().isEmpty(), "something was refused");
        for (int i = 0; i < odd.size(); i++) m.clicked(i, 0, ClickType.QUICK_MOVE, p);
        List<ItemStack> back = new ArrayList<>(p.getInventory().items); back.removeIf(ItemStack::isEmpty);
        eq(h, odd.size(), back.size(), "stacks back");
        for (ItemStack o : odd) check(h, back.stream().anyMatch(b -> ItemStack.matches(o, b)), "came back changed: " + o);
        check(h, Banks.tab(srv(h), true, p.getUUID(), 0).isEmpty(), "copies left in the bank");
        eq(h, 27, m.size(), "personal slots");
        check(h, !m.slots.get(30).mayPlace(new ItemStack(Items.DIRT)), "a slot past the tab's 27 takes items");
        h.succeed();
    }

    /** an item whose mod is missing stays in the save, through other changes to the tab */
    @GameTest(template = "arena", timeoutTicks = 40)
    public static void bankKeepsUnreadable(GameTestHelper h) {
        ServerPlayer p = player(h);
        CompoundTag n = Banks.node(srv(h), true, p.getUUID()), t = new CompoundTag();
        t.putByte("Slot", (byte) 0); t.putString("id", "gonemod:relic"); t.putInt("count", 3);
        ListTag l = new ListTag(); l.add(t); n.put("t0", l);
        BankMenu m = open(p, true);
        p.getInventory().setItem(9, new ItemStack(Items.DIAMOND, 5));
        m.clicked(BankMenu.SLOTS, 0, ClickType.QUICK_MOVE, p);
        m.act("sort", "");
        ListTag now = n.getList("t0", Tag.TAG_COMPOUND);
        check(h, now.contains(t), "the relic is gone: " + now);
        eq(h, 2, now.size(), "items saved");
        h.succeed();
    }

    @GameTest(template = "arena", timeoutTicks = 40)
    public static void bankUnlock(GameTestHelper h) {
        ServerPlayer p = player(h);
        BankMenu m = open(p, true);
        m.act("tab", "3"); eq(h, 0, m.sel, "selecting a tab beyond the next one");
        m.act("tab", "1"); eq(h, 0, m.size(), "slots of a locked tab");
        p.getInventory().add(new ItemStack(Items.NETHERITE_BLOCK, 7));
        m.act("unlock", ""); eq(h, 1, m.owned, "tabs after paying too little"); eq(h, 7, inv(p, Items.NETHERITE_BLOCK), "blocks after a refusal");
        p.getInventory().add(new ItemStack(Items.NETHERITE_BLOCK, 3));
        m.act("unlock", ""); eq(h, 2, m.owned, "tabs after paying"); eq(h, 2, inv(p, Items.NETHERITE_BLOCK), "blocks left (cost 8)"); eq(h, 27, m.size(), "slots of the new tab");
        eq(h, 2, Banks.node(srv(h), true, p.getUUID()).getInt("tabs"), "tabs saved");
        h.succeed();
    }

    /** deposit, sort and restock move items without making or losing any */
    @GameTest(template = "arena", timeoutTicks = 40)
    public static void bankTools(GameTestHelper h) {
        ServerPlayer p = player(h);
        BankMenu m = open(p, true);
        Banks.Tab t = Banks.tab(srv(h), true, p.getUUID(), 0);
        t.setItem(20, new ItemStack(Items.DIAMOND, 50)); t.setItem(3, new ItemStack(Items.APPLE, 10)); t.setItem(9, new ItemStack(Items.DIAMOND, 40));
        p.getInventory().setItem(0, new ItemStack(Items.DIAMOND, 1)); p.getInventory().setItem(12, new ItemStack(Items.DIAMOND, 30)); p.getInventory().setItem(13, new ItemStack(Items.STICK, 4));
        m.act("deposit", "");
        eq(h, 120, inTab(t, Items.DIAMOND), "diamonds deposited"); eq(h, 1, inv(p, Items.DIAMOND), "the hotbar's diamond"); eq(h, 4, inv(p, Items.STICK), "sticks (not in the tab)");
        m.act("deposit", "all"); eq(h, 4, inTab(t, Items.STICK), "sticks after deposit all");
        m.act("sort", "");
        eq(h, 120, inTab(t, Items.DIAMOND), "diamonds after sorting"); eq(h, 10, inTab(t, Items.APPLE), "apples after sorting"); check(h, t.getItem(4).isEmpty() && !t.getItem(3).isEmpty(), "not packed together");
        m.act("restock", ""); eq(h, 64, inv(p, Items.DIAMOND), "diamonds restocked"); eq(h, 57, inTab(t, Items.DIAMOND), "diamonds left");
        h.succeed();
    }

    /** members: view, deposit, and a few stacks a day; the leader's rules hold for every kind of click */
    @GameTest(template = "arena", timeoutTicks = 40)
    public static void vaultRules(GameTestHelper h) {
        ServerPlayer p = player(h); UUID team = UUID.randomUUID(), lead = UUID.randomUUID();
        join(p, team, lead, 0);
        CompoundTag n = Banks.node(srv(h), false, team); n.putInt("tabs", 1);
        Banks.Tab t = Banks.tab(srv(h), false, team, 0);
        for (int i = 0; i < 5; i++) t.setItem(i, new ItemStack(Items.DIAMOND, 10));
        BankMenu m = open(p, false);
        eq(h, Banks.LIMITED, m.access, "first tab's default access"); eq(h, 45, m.size(), "faction slots");
        n.putInt("l0", 2);
        m.clicked(0, 0, ClickType.PICKUP, p); m.clicked(1, 0, ClickType.QUICK_MOVE, p); m.clicked(2, 0, ClickType.PICKUP, p);
        eq(h, 20, inv(p, Items.DIAMOND), "diamonds taken with a limit of 2 stacks"); eq(h, 30, inTab(t, Items.DIAMOND), "diamonds left");
        n.putInt("a0", Banks.DEPOSIT);
        for (ClickType c : ClickType.values()) if (c != ClickType.QUICK_CRAFT) for (int b = 0; b < 2; b++) m.clicked(3, b, c, p);
        eq(h, 30, inTab(t, Items.DIAMOND), "diamonds after clicking a deposit-only tab"); check(h, m.getCarried().isEmpty(), "holding " + m.getCarried());
        p.getInventory().setItem(20, new ItemStack(Items.BREAD, 9));
        m.clicked(BankMenu.SLOTS + 11, 0, ClickType.QUICK_MOVE, p); eq(h, 9, inTab(t, Items.BREAD), "bread deposited");
        m.setCarried(new ItemStack(Items.STICK, 5)); m.clicked(9, 1, ClickType.PICKUP, p); eq(h, 1, inTab(t, Items.STICK), "one stick by right-click");
        m.clicked(9, 0, ClickType.PICKUP, p); eq(h, 5, inTab(t, Items.STICK), "the rest by left-click"); check(h, m.getCarried().isEmpty(), "still holding " + m.getCarried());
        n.putInt("a0", Banks.VIEW);
        m.setCarried(new ItemStack(Items.DIRT, 5)); m.clicked(0, 0, ClickType.PICKUP, p); m.act("deposit", "all"); m.act("sort", "");
        eq(h, 0, inTab(t, Items.DIRT), "dirt in a view-only tab"); m.setCarried(ItemStack.EMPTY);
        n.putInt("a0", Banks.NONE); m.clicked(0, 0, ClickType.PICKUP, p);
        check(h, m.slots.get(3).getItem().isEmpty(), "a closed tab's items are sent");
        m.act("access", "0:4"); eq(h, Banks.NONE, n.getInt("a0"), "a member changed the rules"); m.act("tab", "1"); m.act("unlock", ""); eq(h, 1, n.getInt("tabs"), "a member unlocked a tab");
        m.removed(p);
        check(h, n.getList("log0", Tag.TAG_STRING).toString().contains("took|20|Diamond"), "log: " + n.getList("log0", Tag.TAG_STRING));
        // thrown out of the party while the window is open
        BankMenu m2 = open(p, false); TEAMS.remove(p.getUUID());
        m2.clicked(0, 0, ClickType.PICKUP, p); check(h, !m2.stillValid(p), "window stays open after leaving the party");
        h.succeed();
    }

    /** two people in one tab see one inventory: a stack can only be taken once */
    @GameTest(template = "arena", timeoutTicks = 40)
    public static void vaultShared(GameTestHelper h) {
        ServerPlayer a = player(h), b = player(h); UUID team = UUID.randomUUID();
        join(a, team, a.getUUID(), 2); join(b, team, a.getUUID(), 1);
        a.getInventory().add(new ItemStack(Items.DIAMOND_BLOCK, 5));
        BankMenu ma = open(a, false); ma.act("unlock", ""); eq(h, 1, ma.owned, "faction tab bought"); eq(h, 0, inv(a, Items.DIAMOND_BLOCK), "blocks left");
        BankMenu mb = open(b, false);
        Banks.tab(srv(h), false, team, 0).setItem(0, new ItemStack(Items.EMERALD, 40));
        ma.clicked(0, 0, ClickType.PICKUP, a); mb.clicked(0, 0, ClickType.PICKUP, b); mb.clicked(0, 0, ClickType.QUICK_MOVE, b);
        eq(h, 40, ma.getCarried().getCount(), "the first player's emeralds"); check(h, mb.getCarried().isEmpty() && inv(b, Items.EMERALD) == 0, "the second player got some too");
        h.succeed();
    }

    /** the party is disbanded; its leader starts a new one and gets the vault back, and nobody else does */
    @GameTest(template = "arena", timeoutTicks = 40)
    public static void vaultFollowsLeader(GameTestHelper h) {
        ServerPlayer a = player(h), b = player(h); UUID old = UUID.randomUUID(), other = UUID.randomUUID(), fresh = UUID.randomUUID();
        join(a, old, a.getUUID(), 2);
        Banks.node(srv(h), false, old).putInt("tabs", 2);
        Banks.tab(srv(h), false, old, 1).setItem(4, new ItemStack(Items.NETHER_STAR, 3));
        open(a, false).removed(a);
        join(b, other, b.getUUID(), 2); eq(h, 0, open(b, false).owned, "a stranger's vault while the party lives");
        GONE.add(old);
        eq(h, 0, open(b, false).owned, "a stranger's vault after it is gone");
        join(a, fresh, a.getUUID(), 2);
        BankMenu m = open(a, false); eq(h, 2, m.owned, "tabs in the new party");
        m.act("tab", "1"); eq(h, 3, m.slots.get(4).getItem().getCount(), "nether stars");
        check(h, Banks.node(srv(h), false, old).getInt("tabs") == 0, "the old vault still exists: items would be doubled");
        h.succeed();
    }

    /** the old villager makes way, one banker stands on the marker, and he can't be hurt */
    @GameTest(template = "arena", timeoutTicks = 40)
    public static void bankersReplaceVillagers(GameTestHelper h) {
        var lvl = h.getLevel();
        Vec3 at = h.absoluteVec(new Vec3(12.5, 2, 12.5));
        Entity mk = EntityType.MARKER.create(lvl); mk.moveTo(at); mk.addTag("dw_banker_faction"); lvl.addFreshEntity(mk);
        Entity v = EntityType.VILLAGER.create(lvl); v.moveTo(at); v.addTag("dw_banker"); lvl.addFreshEntity(v);
        BankerEvents.place(lvl); BankerEvents.place(lvl);
        List<Banker> l = lvl.getEntitiesOfClass(Banker.class, mk.getBoundingBox().inflate(6));
        eq(h, 1, l.size(), "bankers"); check(h, !l.get(0).personal(), "it's Nyx"); check(h, v.isRemoved(), "the villager is still here");
        l.get(0).hurt(lvl.damageSources().fall(), 1000);
        check(h, l.get(0).getHealth() == 20, "hurt");
        mk.discard(); l.get(0).discard(); h.succeed();
    }
}
