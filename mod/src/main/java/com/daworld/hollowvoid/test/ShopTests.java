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
        ScytheTests.check(h, MerchantVisits.merchant(s) == m, "he isn't the visit's merchant");
        ServerPlayer p = h.makeMockServerPlayerInLevel();
        Vec3 at = h.absoluteVec(new Vec3(px, 2, 12.5));
        p.moveTo(at.x, at.y, at.z, 0, 0);
        KubeData.player(p).putInt("dw_sigils", 0);
        return p;
    }
    static void done(GameTestHelper h) { MerchantData.testRequest = null; h.succeed(); }
    static void eq(GameTestHelper h, Object want, Object got, String what) { ScytheTests.check(h, want.equals(got), what + ": wanted " + want + ", got " + got); }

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
        ScytheTests.check(h, st.getBoolean("done"), "window doesn't show it done");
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

    /** the same request and hub as the old script for the same day */
    @GameTest(template = "arena", timeoutTicks = 10)
    public static void shopSameMathsAsScript(GameTestHelper h) {
        MerchantData.testRequest = null;
        var r = new MerchantData.Rng(20440);
        eq(h, 0.4575483703520149, r.next(), "first roll for day 20440");
        eq(h, 0.9372281604446471, r.next(), "second roll for day 20440");
        eq(h, 2, MerchantData.hubIndex(20440), "hub for day 20440");
        var q = MerchantData.requestFor(20443);       // roll 52.3 -> Offering; 0.6568 * 10 -> item 6
        eq(h, "mekanism:pellet_polonium", q.req().id(), "request for day 20443");
        h.succeed();
    }
}
