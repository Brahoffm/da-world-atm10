package com.daworld.hollowvoid.test;

import com.daworld.hollowvoid.HollowVoid;
import com.daworld.hollowvoid.merchant.KubeData;
import com.daworld.hollowvoid.ModRegistry;
import com.daworld.hollowvoid.rift.HollowRift;
import com.daworld.hollowvoid.rift.CallItem;
import com.daworld.hollowvoid.rift.RiftBoss;
import com.daworld.hollowvoid.rift.devourer.Devourer;
import com.daworld.hollowvoid.rift.echo.Echo;
import com.daworld.hollowvoid.rift.echo.EchoClone;
import com.daworld.hollowvoid.rift.unmade.UnmadeArm;
import com.daworld.hollowvoid.rift.unmade.UnmadeCore;
import com.daworld.hollowvoid.rift.unmade.UnmadeTentacle;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;

/** Headless checks of the three weekly bosses and the rotation. Each runs alone on a 64-block floor ("rift"). */
@GameTestHolder(HollowVoid.MODID)
@PrefixGameTestTemplate(false)
public final class RiftTests {
    static Vec3 centre(GameTestHelper h) { return h.absoluteVec(new Vec3(32, 1, 32)); }

    /** a tough, still stand-in for a player that the bosses treat as a target */
    static IronGolem dummy(GameTestHelper h, Vec3 at) {
        IronGolem g = EntityType.IRON_GOLEM.create(h.getLevel());
        g.setNoAi(true);
        g.addTag(RiftBoss.DUMMY);
        g.getAttribute(Attributes.MAX_HEALTH).setBaseValue(5000);
        g.setHealth(5000);
        g.moveTo(at.x, at.y, at.z, 0, 0);
        h.getLevel().addFreshEntity(g);
        return g;
    }
    static boolean hurt(LivingEntity e) { return e.getHealth() < e.getMaxHealth(); }
    static <T extends net.minecraft.world.entity.Entity> List<T> near(GameTestHelper h, Class<T> c) {
        Vec3 m = centre(h);
        return h.getLevel().getEntitiesOfClass(c, new AABB(m, m).inflate(40), net.minecraft.world.entity.Entity::isAlive);
    }
    static void check(GameTestHelper h, boolean ok, String msg) { Checks.check(h, ok, msg); }

    // ---------- the Unmade ----------
    @GameTest(template = "rift", timeoutTicks = 400, batch = "rift_tentacle")
    public static void tentacleSlams(GameTestHelper h) {
        Vec3 c = centre(h);
        UnmadeTentacle t = new UnmadeTentacle(ModRegistry.UNMADE_TENTACLE.get(), h.getLevel());
        t.plant(c, 0, 3);
        h.getLevel().addFreshEntity(t);
        Vec3 toward = c.subtract(t.position()).multiply(1, 0, 1).normalize();
        IronGolem g = dummy(h, new Vec3(t.getX(), c.y, t.getZ()).add(toward.scale(6)));
        h.succeedWhen(() -> check(h, hurt(g), "the tentacle never slammed the dummy 6 blocks in front of it"));
    }

    @GameTest(template = "rift", timeoutTicks = 1000, batch = "rift_unmade")
    public static void unmadeRisesAndRegrowsArms(GameTestHelper h) {
        Vec3 c = centre(h);
        dummy(h, c.add(8, 0, 0));
        UnmadeCore core = UnmadeCore.begin(h.getLevel(), c, 1);
        float[] hp = new float[1];
        h.startSequence()
                .thenExecuteAfter(5, () -> check(h, near(h, UnmadeTentacle.class).size() == 8, "wanted 8 edge tentacles, got " + near(h, UnmadeTentacle.class).size()))
                .thenExecuteAfter(70, () -> { check(h, core.state() == UnmadeCore.SUBMERGED, "it rose with tentacles alive");
                    check(h, !core.hurt(h.getLevel().damageSources().generic(), 50), "it can be hurt while submerged");
                    near(h, UnmadeTentacle.class).forEach(LivingEntity::kill); })
                .thenWaitUntil(() -> check(h, core.state() == UnmadeCore.RISING, "it didn't start rising once the tentacles died"))
                .thenWaitUntil(() -> check(h, core.state() >= UnmadeCore.FIGHT, "it never finished rising"))
                .thenExecuteAfter(2, () -> {
                    check(h, near(h, UnmadeArm.class).size() == 2, "wanted 2 arms, got " + near(h, UnmadeArm.class).size());
                    check(h, Math.abs(core.getY() - c.y) < 0.5, "it should stand on the floor, it's at y " + core.getY() + " vs " + c.y);
                    hp[0] = core.getHealth();
                    core.invulnerableTime = 0;
                    core.hurt(h.getLevel().damageSources().generic(), 100);
                    check(h, Math.abs(hp[0] - core.getHealth() - 25) < 0.01, "with arms up 100 damage should do 25, did " + (hp[0] - core.getHealth()));
                })
                .thenExecuteAfter(55, () -> near(h, UnmadeArm.class).forEach(LivingEntity::kill))     // once they've finished rising
                .thenExecuteAfter(2, () -> {
                    check(h, !core.anyArm(), "the arms didn't die");
                    hp[0] = core.getHealth();
                    core.invulnerableTime = 0;
                    core.hurt(h.getLevel().damageSources().generic(), 100);
                    check(h, Math.abs(hp[0] - core.getHealth() - 100) < 0.01, "with no arms 100 damage should do 100, did " + (hp[0] - core.getHealth()));
                })
                .thenExecuteAfter(150, () -> check(h, !core.anyArm(), "an arm came back before 10 s"))
                .thenWaitUntil(() -> check(h, near(h, UnmadeArm.class).size() == 2, "the arms didn't grow back"))
                .thenSucceed();
    }

    // ---------- the Devourer ----------
    @GameTest(template = "rift", timeoutTicks = 1400, batch = "rift_devourer")
    public static void devourerSwimsAndStrikes(GameTestHelper h) {
        Vec3 c = centre(h);
        IronGolem g = dummy(h, c.add(3, 0, 2));
        Devourer d = Devourer.begin(h.getLevel(), c, 1);
        Vec3 start = d.position();
        h.startSequence()
                .thenExecuteAfter(5, () -> check(h, !d.hurt(h.getLevel().damageSources().generic(), 10), "it can be hurt while entering"))
                .thenWaitUntil(() -> check(h, d.mode() != Devourer.ENTER, "it never left its entrance"))
                .thenExecute(() -> {
                    check(h, d.position().distanceTo(start) > 10, "it didn't move");
                    check(h, d.trail.size() > 20, "its trail is only " + d.trail.size() + " points");
                    float before = d.getHealth();
                    d.invulnerableTime = 0;
                    d.hurt(h.getLevel().damageSources().generic(), 50);
                    check(h, d.getHealth() < before, "its head can't be hurt");
                })
                .thenWaitUntil(() -> {
                    check(h, RiftBoss.dist2D(d.position(), c) < 45 && d.getY() > c.y - 40 && d.getY() < c.y + 40, "it wandered off to " + d.position().subtract(c));
                    check(h, hurt(g), "it never hurt the dummy");
                })
                .thenSucceed();
    }

    // ---------- the Echo ----------
    @GameTest(template = "rift", timeoutTicks = 600, batch = "rift_echo")
    public static void echoFightsParriesAndMirrors(GameTestHelper h) {
        Vec3 c = centre(h);
        IronGolem g = dummy(h, c.add(0, 0, -2));
        Echo e = Echo.begin(h.getLevel(), c, 1);
        float[] hp = new float[2];
        h.startSequence()
                .thenWaitUntil(() -> check(h, hurt(g), "it never hit the dummy"))
                .thenExecute(() -> {
                    check(h, RiftBoss.dist2D(e.position(), c) < 20 && e.getY() > c.y - 2, "it left the floor: " + e.position().subtract(c));
                    e.act(Echo.PARRY);
                    hp[0] = e.getHealth(); hp[1] = g.getHealth();
                    e.invulnerableTime = 0; g.invulnerableTime = 0;
                    boolean took = e.hurt(h.getLevel().damageSources().mobAttack(g), 40);
                    check(h, !took && e.getHealth() == hp[0], "the parry didn't block");
                    check(h, Math.abs(hp[1] - g.getHealth() - 20) < 0.01, "the parry should send 20 back, sent " + (hp[1] - g.getHealth()));
                    e.setHealth(e.getMaxHealth() * 0.45f);
                })
                .thenExecuteAfter(3, () -> check(h, near(h, EchoClone.class).size() == 3, "wanted 3 mirrors below half, got " + near(h, EchoClone.class).size()))
                .thenExecute(() -> { near(h, EchoClone.class).forEach(LivingEntity::kill); })
                .thenWaitUntil(() -> check(h, near(h, EchoClone.class).size() == 3, "the mirrors didn't come back"))
                .thenExecute(() -> { e.kill(); })
                .thenExecuteAfter(3, () -> check(h, near(h, EchoClone.class).isEmpty(), "its mirrors outlived it"))
                .thenSucceed();
    }

    // ---------- calling one back ----------
    @GameTest(template = "arena", timeoutTicks = 40, batch = "rift_call")
    public static void callsWakeTheirBoss(GameTestHelper h) {
        var s = h.getLevel().getServer();                                                              // a test server has no Hollow: only the place itself is not checked
        net.minecraft.server.level.ServerPlayer p = h.makeMockServerPlayerInLevel(); p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        CallItem echo = ModRegistry.CALLS.get(HollowRift.Boss.ECHO).get(), dev = ModRegistry.CALLS.get(HollowRift.Boss.DEVOURER).get();
        check(h, "where".equals(HollowRift.call(p, echo)), "it answered outside the Hollow");
        KubeData.player(p).putInt("dw_rift_week", HollowRift.weekNow());                                  // this week's sigils are taken: only a Call wakes anything
        int was = KubeData.player(p).getInt("dw_sigils");
        check(h, HollowRift.answer(p, echo) == null, "the Echo didn't answer"); check(h, HollowRift.current == HollowRift.Boss.ECHO && HollowRift.state == HollowRift.State.WAKING, "woke " + HollowRift.current);
        check(h, "busy".equals(HollowRift.answer(p, dev)), "two at once");
        HollowRift.fighters.add(p.getGameProfile().getName()); HollowRift.bossDied(s);
        check(h, KubeData.player(p).getInt("dw_sigils") == was + 1, "sigils for a called boss: " + (KubeData.player(p).getInt("dw_sigils") - was));
        check(h, p.getInventory().countItem(ModRegistry.HOLLOW_MARK.get()) == 1, "no Mark");
        HollowRift.reset(s); check(h, HollowRift.answer(p, dev) == null && HollowRift.current == HollowRift.Boss.DEVOURER, "not a second time in one week");
        HollowRift.giveBack(s); check(h, p.getInventory().countItem(dev) == 1, "the Call wasn't given back"); HollowRift.reset(s);
        h.succeed();
    }

    // ---------- the rotation ----------
    @GameTest(template = "arena", timeoutTicks = 20, batch = "rift_rotation")
    public static void rotationAndOverride(GameTestHelper h) {
        var s = h.getLevel().getServer();
        CompoundTag d = KubeData.server(s);
        d.remove("dw_rift_force");
        HollowRift.Boss auto = HollowRift.thisWeek(s);
        check(h, auto == HollowRift.Boss.values()[Math.floorMod(HollowRift.weekNow(), 3)], "the week's boss is " + auto);
        HollowRift.Boss other = HollowRift.Boss.values()[(auto.ordinal() + 1) % 3];
        d.putString("dw_rift_force", other.name());
        d.putInt("dw_rift_force_week", HollowRift.weekNow());
        check(h, HollowRift.thisWeek(s) == other, "the override didn't take");
        d.putInt("dw_rift_force_week", HollowRift.weekNow() - 1);
        check(h, HollowRift.thisWeek(s) == auto, "last week's override still applies");
        d.remove("dw_rift_force");
        h.succeed();
    }
}
