package com.daworld.hollowvoid.test;

import com.daworld.hollowvoid.HollowVoid;
import com.daworld.hollowvoid.ModRegistry;
import com.daworld.hollowvoid.merchant.HollowMerchant;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.Vec3;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Headless checks of the Hollow Merchant entity. */
@GameTestHolder(HollowVoid.MODID)
@PrefixGameTestTemplate(false)
public final class MerchantTests {
    static HollowMerchant spawn(GameTestHelper h) { return h.spawn(ModRegistry.HOLLOW_MERCHANT.get(), new Vec3(12.5, 2, 12.5)); }

    /** players and mobs can't hurt or shove him; he stays where he was put */
    @GameTest(template = "arena", timeoutTicks = 60)
    public static void merchantUntouchable(GameTestHelper h) {
        HollowMerchant m = spawn(h);
        var p = h.makeMockServerPlayerInLevel();
        Vec3 at = m.position();
        m.hurt(h.getLevel().damageSources().playerAttack(p), 1000);
        m.hurt(h.getLevel().damageSources().fall(), 1000);
        m.knockback(5, 1, 1);
        h.runAfterDelay(20, () -> {
            ScytheTests.check(h, m.isAlive() && m.getHealth() == m.getMaxHealth(), "he was hurt: " + m.getHealth());
            ScytheTests.check(h, m.position().distanceTo(at) < 0.01, "he moved to " + m.position());
            h.succeed();
        });
    }

    /** the KubeJS script sends him away by merging {DwLeave:1b}: he warps out and is gone */
    @GameTest(template = "arena", timeoutTicks = 80)
    public static void merchantDeparts(GameTestHelper h) {
        HollowMerchant m = spawn(h);
        h.runAfterDelay(5, () -> {
            CompoundTag tag = m.saveWithoutId(new CompoundTag());
            tag.putBoolean("DwLeave", true);
            m.load(tag);
            ScytheTests.check(h, m.departing(), "not departing after DwLeave");
        });
        h.runAfterDelay(5 + HollowMerchant.DEPART_TICKS / 2, () -> ScytheTests.check(h, m.isAlive(), "gone before the warp finished"));
        h.runAfterDelay(8 + HollowMerchant.DEPART_TICKS, () -> {
            ScytheTests.check(h, m.isRemoved(), "still here after the warp");
            h.succeed();
        });
    }

    /** a reload (chunk unload, restart) doesn't replay his arrival */
    @GameTest(template = "arena", timeoutTicks = 30)
    public static void merchantKeepsArrival(GameTestHelper h) {
        HollowMerchant m = spawn(h);
        h.runAfterDelay(10, () -> {
            CompoundTag tag = m.saveWithoutId(new CompoundTag());
            HollowMerchant copy = ModRegistry.HOLLOW_MERCHANT.get().create(h.getLevel());
            copy.load(tag);
            ScytheTests.check(h, copy.arrivedAt() == m.arrivedAt(), "arrival time lost: " + copy.arrivedAt() + " vs " + m.arrivedAt());
            h.succeed();
        });
    }
}
