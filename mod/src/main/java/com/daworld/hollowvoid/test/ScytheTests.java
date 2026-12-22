package com.daworld.hollowvoid.test;

import com.daworld.hollowvoid.HollowVoid;
import com.daworld.hollowvoid.ModRegistry;
import com.daworld.hollowvoid.scythe.ScytheSkills;
import com.daworld.hollowvoid.scythe.VoidScytheItem;
import com.daworld.hollowvoid.util.Fx;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Headless checks of the scythe's skills (run with ./gradlew runGameTestServer). Husks, so daylight doesn't burn them. */
@GameTestHolder(HollowVoid.MODID)
@PrefixGameTestTemplate(false)
public final class ScytheTests {
    static ServerPlayer player(GameTestHelper h, double x, double z, float yaw) {
        ServerPlayer p = h.makeMockServerPlayerInLevel();
        Vec3 at = h.absoluteVec(new Vec3(x, 2, z));
        p.moveTo(at.x, at.y, at.z, yaw, 0);
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModRegistry.VOID_SCYTHE.get()));
        return p;
    }
    static Husk husk(GameTestHelper h, double x, double z) {
        Husk m = h.spawnWithNoFreeWill(EntityType.HUSK, new Vec3(x, 2, z));
        m.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000); m.setHealth(1000);
        m.getAttribute(Attributes.ARMOR).setBaseValue(0);
        return m;
    }
    static void check(GameTestHelper h, boolean ok, String msg) { if (!ok) h.fail(msg); }
    static float taken(net.minecraft.world.entity.LivingEntity m) { return 1000 - m.getHealth(); }

    @GameTest(template = "arena", timeoutTicks = 80)
    public static void harvest(GameTestHelper h) {
        ServerPlayer p = player(h, 12.5, 12.5, -90);
        Husk near = husk(h, 15.5, 12.5), behind = husk(h, 9.5, 12.5), pulled = husk(h, 12.5, 20.5), far = husk(h, 1.5, 1.5);
        Villager vill = h.spawnWithNoFreeWill(EntityType.VILLAGER, new Vec3(14.5, 2, 14.5));
        float vh = vill.getHealth();
        float atk = (float) p.getAttributeValue(Attributes.ATTACK_DAMAGE), want = atk * 3;
        p.getItemInHand(InteractionHand.MAIN_HAND).use(h.getLevel(), p, InteractionHand.MAIN_HAND);
        h.runAfterDelay(45, () -> {
            check(h, Math.abs(taken(near) - want) < 0.01, "near took " + taken(near) + ", wanted " + want);
            check(h, Math.abs(taken(behind) - want) < 0.01, "behind took " + taken(behind) + ", wanted " + want);
            check(h, Math.abs(taken(pulled) - want) < 0.01, "pulled took " + taken(pulled) + ", wanted " + want + " (pulled to " + pulled.position() + ")");
            check(h, taken(far) == 0, "far mob was hit");
            check(h, vill.getHealth() == vh, "villager was hit");
            check(h, h.getLevel().getEntitiesOfClass(Display.BlockDisplay.class, new AABB(h.absolutePos(new net.minecraft.core.BlockPos(0, 0, 0))).inflate(40),
                    d -> d.getTags().contains(Fx.TAG)).isEmpty(), "effect blocks left behind");
            check(h, VoidScytheItem.cooldowns(p.getMainHandItem()).harvestReady() > 0, "no cooldown stored");
            h.succeed();
        });
    }

    @GameTest(template = "arena", timeoutTicks = 60)
    public static void harvestCooldown(GameTestHelper h) {
        ServerPlayer p = player(h, 12.5, 12.5, -90);
        Husk near = husk(h, 14.5, 12.5);
        p.getMainHandItem().use(h.getLevel(), p, InteractionHand.MAIN_HAND);
        h.runAfterDelay(2, () -> p.getMainHandItem().use(h.getLevel(), p, InteractionHand.MAIN_HAND));   // on cooldown: nothing
        h.runAfterDelay(45, () -> {
            float atk = (float) p.getAttributeValue(Attributes.ATTACK_DAMAGE);
            check(h, Math.abs(taken(near) - atk * 3) < 0.01, "second use went through: took " + taken(near));
            h.succeed();
        });
    }

    @GameTest(template = "arena", timeoutTicks = 60)
    public static void rift(GameTestHelper h) {
        ServerPlayer p = player(h, 6.5, 12.5, -90);          // facing +x
        p.setShiftKeyDown(true);
        Husk on = husk(h, 7.5, 12.5), off = husk(h, 6.5, 20.5);
        float atk = (float) p.getAttributeValue(Attributes.ATTACK_DAMAGE);
        p.getMainHandItem().use(h.getLevel(), p, InteractionHand.MAIN_HAND);
        check(h, p.getDeltaMovement().x > 2, "no dash: " + p.getDeltaMovement());
        h.runAfterDelay(25, () -> {
            check(h, Math.abs(taken(on) - atk * 2) < 0.01, "on-path mob took " + taken(on) + ", wanted " + atk * 2);
            check(h, taken(off) == 0, "off-path mob was hit");
            check(h, VoidScytheItem.cooldowns(p.getMainHandItem()).riftReady() > 0, "no cooldown stored");
            h.succeed();
        });
    }

    @GameTest(template = "arena", timeoutTicks = 20)
    public static void reap(GameTestHelper h) {
        ServerPlayer p = player(h, 12.5, 12.5, -90);
        Husk target = husk(h, 14.5, 12.5), beside = husk(h, 14.5, 13.8), behind = husk(h, 10.5, 12.5), out = husk(h, 18.5, 12.5);
        target.hurt(p.damageSources().playerAttack(p), 10);
        h.runAfterDelay(2, () -> {
            check(h, Math.abs(taken(beside) - 6) < 0.01, "beside took " + taken(beside) + ", wanted 6");
            check(h, taken(behind) == 0, "mob behind was hit");
            check(h, taken(out) == 0, "mob out of reach was hit");
            h.succeed();
        });
    }

    @GameTest(template = "arena", timeoutTicks = 30)
    public static void soul(GameTestHelper h) {
        ServerPlayer p = player(h, 12.5, 12.5, -90);
        Husk m = h.spawnWithNoFreeWill(EntityType.HUSK, new Vec3(14.5, 2, 12.5));
        m.hurt(p.damageSources().playerAttack(p), 1000);
        h.runAfterDelay(2, () -> check(h, h.getLevel().getEntitiesOfClass(Display.BlockDisplay.class, m.getBoundingBox().inflate(4), d -> d.getTags().contains(Fx.TAG)).size() == 1, "no soul block"));
        h.runAfterDelay(15, () -> {
            check(h, h.getLevel().getEntitiesOfClass(Display.BlockDisplay.class, m.getBoundingBox().inflate(4), d -> d.getTags().contains(Fx.TAG)).isEmpty(), "soul block left");
            h.succeed();
        });
    }
}
