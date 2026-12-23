package com.daworld.hollowvoid.test;

import com.daworld.hollowvoid.HollowVoid;
import com.daworld.hollowvoid.merchant.HollowMerchant;
import com.daworld.hollowvoid.merchant.KubeData;
import com.daworld.hollowvoid.merchant.MerchantData;
import com.daworld.hollowvoid.merchant.MerchantShop;
import com.daworld.hollowvoid.merchant.MerchantVisits;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Headless checks of his shop rules, ported from dw_hollow_merchant.js. */
@GameTestHolder(HollowVoid.MODID)
@PrefixGameTestTemplate(false)
public final class ShopTests {
    static final MerchantData.Request DIAMONDS = new MerchantData.Request(0, new MerchantData.Req(3, "minecraft:diamond", "Diamond"));

    /** a visit with him standing in the arena, and a player beside him */
    static ServerPlayer setup(GameTestHelper h, double px) {
        MerchantData.testRequest = DIAMONDS;
        var s = h.getLevel().getServer();
        CompoundTag d = KubeData.server(s);
        d.putBoolean("dw_hollow_here", true);
        d.putInt("dw_hollow_visit", MerchantData.today());
        HollowMerchant m = MerchantVisits.place(h.getLevel(), h.absolutePos(new BlockPos(12, 2, 14)), 180);
        Checks.check(h, MerchantVisits.merchant(s) == m, "he isn't the visit's merchant");
        ServerPlayer p = h.makeMockServerPlayerInLevel();
        Vec3 at = h.absoluteVec(new Vec3(px, 2, 12.5));
        p.moveTo(at.x, at.y, at.z, 0, 0);
        KubeData.player(p).putInt("dw_sigils", 0);
        return p;
    }
    static void done(GameTestHelper h) { MerchantData.testRequest = null; h.succeed(); }
    static void eq(GameTestHelper h, Object want, Object got, String what) { Checks.check(h, want.equals(got), what + ": wanted " + want + ", got " + got); }

    @GameTest(template = "arena", timeoutTicks = 40)
    public static void shopHandIn(GameTestHelper h) {
        ServerPlayer p = setup(h, 12.5);
        eq(h, "Bring me 3 Diamond.", MerchantShop.handIn(p), "with nothing");
        p.getInventory().add(new ItemStack(Items.DIAMOND, 5));
        eq(h, "null", String.valueOf(MerchantShop.handIn(p)), "hand-in");
        eq(h, 2, MerchantShop.countHeld(p, "minecraft:diamond"), "diamonds left");
        eq(h, 1, MerchantShop.sigils(p), "sigils");
        eq(h, 1, KubeData.player(p).getInt("dw_hollow_points"), "skill points waiting");
        eq(h, "You have already given me something this visit.", MerchantShop.handIn(p), "second hand-in");
        eq(h, "null", String.valueOf(MerchantShop.placePoint(p, "combat")), "placing the point");
        eq(h, 0, KubeData.player(p).getInt("dw_hollow_points"), "points after placing");
        eq(h, "You have no gift of mine left to place.", MerchantShop.placePoint(p, "mining"), "placing with none left");
        CompoundTag st = MerchantShop.state(p, "open", "");
        Checks.check(h, st.getBoolean("done"), "window doesn't show it done");
        done(h);
    }

    @GameTest(template = "arena", timeoutTicks = 40)
    public static void shopBuy(GameTestHelper h) {
        ServerPlayer p = setup(h, 12.5);
        KubeData.player(p).putInt("dw_sigils", 10);
        eq(h, "null", String.valueOf(MerchantShop.buy(p, "room")), "buying a room");
        eq(h, 5, MerchantShop.sigils(p), "sigils after the room");
        eq(h, 1, KubeData.player(p).getInt("dw_room"), "rooms");
        eq(h, "You need 100 sigils. You hold 5.", MerchantShop.buy(p, "mantle"), "mantle without the sigils");
        eq(h, "null", String.valueOf(MerchantShop.buy(p, "veil")), "buying the veil");
        eq(h, 3, MerchantShop.sigils(p), "sigils after the veil");
        eq(h, "I have no such thing.", MerchantShop.buy(p, "moon"), "a ware he doesn't sell");
        // Voidrend is sold I, II, III
        KubeData.player(p).putInt("dw_sigils", 100);
        eq(h, "null", String.valueOf(MerchantShop.buy(p, "voidrend")), "Voidrend I");
        eq(h, 80, MerchantShop.sigils(p), "sigils after Voidrend I (20)");
        eq(h, "null", String.valueOf(MerchantShop.buy(p, "voidrend")), "Voidrend II");
        eq(h, 45, MerchantShop.sigils(p), "sigils after Voidrend II (35)");
        done(h);
    }

    @GameTest(template = "arena", timeoutTicks = 40)
    public static void shopOwnedAndFar(GameTestHelper h) {
        ServerPlayer p = setup(h, 12.5);
        CompoundTag pd = KubeData.player(p);
        pd.putInt("dw_sigils", 500); pd.putBoolean("dw_title", true); pd.putInt("dw_room", 3); pd.putBoolean("dw_mantle", true);
        eq(h, "You are already Hollow-Touched.", MerchantShop.buy(p, "title"), "title twice");
        eq(h, "You already have all the room the dark can give.", MerchantShop.buy(p, "room"), "a fourth room");
        eq(h, "The dark already clings to you.", MerchantShop.buy(p, "mantle"), "mantle twice");
        eq(h, 500, MerchantShop.sigils(p), "sigils after refusals");
        var wares = MerchantShop.state(p, "open", "").getList("wares", Tag.TAG_COMPOUND);
        int owned = 0;
        for (int i = 0; i < wares.size(); i++) if (wares.getCompound(i).getBoolean("owned")) owned++;
        eq(h, 3, owned, "wares shown as owned");
        Vec3 far = h.absoluteVec(new Vec3(12.5, 2, 40));
        p.moveTo(far.x, far.y, far.z, 0, 0);
        eq(h, "You must stand near me to trade.", MerchantShop.buy(p, "veil"), "buying from afar");
        done(h);
    }

    /** every page of the guide book has its text, and the book can be made */
    @GameTest(template = "arena", timeoutTicks = 10)
    public static void guideIsWhole(GameTestHelper h) {
        var lang = net.minecraft.locale.Language.getInstance(); var pages = java.util.Map.of("start", 2, "merchant", 1, "sigils", 1, "wares", 1, "rift", 2, "unmade", 2, "devourer", 2, "echo", 2, "voidrend", 2);
        pages.forEach((id, n) -> { for (int i = 1; i <= n; i++) Checks.check(h, lang.has("dwquests.guide." + id + "." + i) && lang.has("dwquests.guide." + id), "no text for " + id + " " + i); });
        for (String k : new String[]{"metal.1", "metal.1.table", "stage.1", "stage.2", "stage.3"}) Checks.check(h, lang.has("dwquests.guide." + k), "no text for " + k);
        Checks.check(h, h.getLevel().getRecipeManager().byKey(net.minecraft.resources.ResourceLocation.parse("dwquests:hollow_guide")).isPresent(), "no recipe for the guide"); h.succeed();
    }

    /** with Starwrought he sells the Hollow Seal and seeks its items, and its Star Forge makes the ingot */
    @GameTest(template = "arena", timeoutTicks = 40)
    public static void shopWithStarwrought(GameTestHelper h) {
        ServerPlayer p = setup(h, 12.5); var rm = h.getLevel().getRecipeManager(); boolean on = MerchantData.STARWROUGHT;
        KubeData.player(p).putInt("dw_sigils", 15);
        eq(h, on ? "null" : "I have no such thing.", String.valueOf(MerchantShop.buy(p, "seal")), "buying a seal");
        eq(h, on ? 1 : 0, h.getLevel().getServer().getPlayerList().getPlayers().stream().mapToInt(q -> MerchantShop.countHeld(q, "dwquests:hollow_seal")).sum(), "seals"); eq(h, on ? 7 : 15, MerchantShop.sigils(p), "sigils left");
        if (on) eq(h, "You need 8 sigils. You hold 7.", MerchantShop.buy(p, "seal"), "a second seal");
        for (String n : new String[]{"void_ingot"}) eq(h, on, java.util.stream.Stream.of(n, n + "_alone").anyMatch(k -> rm.byKey(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("dwquests", "forging/" + k)).isPresent()), n + " in the Star Forge");
        for (var t : MerchantData.TIERS) for (var r : t.items()) if (r.id().startsWith("starwrought:")) {
            var i = net.minecraft.core.registries.BuiltInRegistries.ITEM.getOptional(net.minecraft.resources.ResourceLocation.parse(r.id()));
            Checks.check(h, i.isPresent(), "unknown " + r.id()); eq(h, r.name(), new ItemStack(i.get()).getHoverName().getString(), "name of " + r.id());
        }
        eq(h, MerchantData.SHOP.size(), MerchantShop.state(p, "open", "").getList("wares", Tag.TAG_COMPOUND).size(), "wares"); eq(h, on ? 9 : 8, MerchantData.SHOP.size(), "wares in all");
        done(h);
    }

    /** the same request and hub as the old script for the same day */
    @GameTest(template = "arena", timeoutTicks = 10)
    public static void shopSameMathsAsScript(GameTestHelper h) {
        MerchantData.testRequest = null;
        var r = new MerchantData.Rng(20440);
        eq(h, 0.4575483703520149, r.next(), "first roll for day 20440");
        eq(h, 0.9372281604446471, r.next(), "second roll for day 20440");
        eq(h, 2, MerchantData.hubIndex(20440), "hub for day 20440");
        var q = MerchantData.requestFor(20443);       // roll 52.3 -> Offering; 0.6568 * 10 -> item 6
        eq(h, MerchantData.STARWROUGHT ? "mekanism:supercharged_coil" : "mekanism:pellet_polonium", q.req().id(), "request for day 20443");   // 12 offerings with Starwrought
        h.succeed();
    }

    /** the Void Scythe is gone; one from before, used and enchanted, loads as a Void Ingot instead of vanishing or breaking the chest it is in */
    @GameTest(template = "arena", timeoutTicks = 10)
    public static void oldScytheLoads(GameTestHelper h) {
        var reg = h.getLevel().registryAccess();
        try {
            for (String s : new String[]{"{id:'dwquests:void_scythe',count:1}", "{id:'dwquests:void_scythe',count:1,components:{'minecraft:damage':12,'minecraft:enchantments':{levels:{'minecraft:looting':3}},'dwquests:scythe_cooldowns':{harvest_start:5L,harvest_ready:405L,rift_start:0L,rift_ready:0L}}}"}) {
                ItemStack i = ItemStack.parse(reg, net.minecraft.nbt.TagParser.parseTag(s)).orElse(ItemStack.EMPTY);
                eq(h, "dwquests:void_ingot", net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(i.getItem()).toString(), s); eq(h, 1, i.getCount(), "how many");
                ItemStack again = ItemStack.parse(reg, i.save(reg)).orElse(ItemStack.EMPTY); Checks.check(h, ItemStack.matches(i, again), "it doesn't save and load");
            }
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException x) { throw new RuntimeException(x); }
        Checks.check(h, h.getLevel().getRecipeManager().getRecipes().stream().noneMatch(r -> r.id().getPath().contains("void_scythe")), "the scythe can still be made"); h.succeed();
    }
}
