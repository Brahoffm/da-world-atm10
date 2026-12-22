package com.daworld.hollowvoid.client;

import com.daworld.hollowvoid.rift.HollowRift;
import com.daworld.hollowvoid.rift.RiftBoss;
import com.daworld.hollowvoid.rift.VoidOrb;
import com.daworld.hollowvoid.rift.VoidPool;
import com.daworld.hollowvoid.rift.devourer.Devourer;
import com.daworld.hollowvoid.rift.echo.Echo;
import com.daworld.hollowvoid.rift.unmade.UnmadeTentacle;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Development only (-PdwShowcase=bosses): builds a floating arena of vanilla blocks and runs each weekly boss in
 * turn against armoured stand-ins, filming from a spectator camera, then quits.
 */
final class DevBossShowcase {
    /** the arena's standing centre: fixed, away from spawn and earlier runs, so every run builds one arena in one place */
    static final Vec3 ARENA = new Vec3(4000.5, 121, 4000.5);
    static Vec3 c;

    /** -PdwShowcase=echo: only the Echo, filmed close from its side by a camera that follows it */
    static void echo(Minecraft mc, int t) {
        if (t >= 70 && t < 430 && t % 2 == 0) DevShowcase.shot("echo_close_" + String.format("%04d", t));
        if (t >= 64 && t < 430 && t % 2 == 0) DevShowcase.server(p -> each(p.serverLevel(), Echo.class, e -> {
            if (e.isClone()) return;
            Vec3 f = com.daworld.hollowvoid.rift.Chain.front(e.getYRot()), side = new Vec3(-f.z, 0, f.x);
            Vec3 at = e.position();
            look(p, at.add(side.scale(8)).add(f.scale(2)).add(0, 3.5, 0), at.add(0, 2.8, 0));     // from its right, a little ahead
        }));
        switch (t) {
            case 30 -> { mc.options.hideGui = true; mc.options.gamma().set(1.0); mc.options.setCameraType(CameraType.FIRST_PERSON); DevShowcase.server(p -> {
                p.setGameMode(GameType.SPECTATOR);
                p.serverLevel().setDayTime(18000);
                c = ARENA;
                cam(p, 0, 6, -14, 2);
            }); }
            case 40 -> DevShowcase.server(p -> { build(p.serverLevel()); clear(p.serverLevel()); });
            case 60 -> DevShowcase.server(p -> { standIns(p.serverLevel(), 3, 5); HollowRift.start(p.serverLevel(), HollowRift.Boss.ECHO, c, 1); });
            // each move once, in turn, so every swing is on film
            case 130, 160, 190 -> DevShowcase.server(p -> each(p.serverLevel(), Echo.class, e -> { if (!e.isClone()) e.act(Echo.SLASH); }));
            case 220 -> DevShowcase.server(p -> each(p.serverLevel(), Echo.class, e -> { if (!e.isClone()) e.act(Echo.REAP); }));
            case 290 -> DevShowcase.server(p -> each(p.serverLevel(), Echo.class, e -> { if (!e.isClone()) e.act(Echo.PARRY); }));
            case 360 -> DevShowcase.server(p -> each(p.serverLevel(), Echo.class, e -> { if (!e.isClone()) e.act(Echo.STEP_WIND); }));
            case 440 -> mc.stop();
            default -> {}
        }
    }

    /** -PdwShowcase=devourer: only the Devourer, its head filmed close by a following camera, then its maw from the front */
    static void devourer(Minecraft mc, int t) {
        if (t >= 70 && t < 700 && t % 2 == 0) DevShowcase.shot((t < 380 ? "dev_follow_" : "dev_mouth_") + String.format("%04d", t));
        if (t % 20 == 0) System.out.println("[dwfps] t=" + t + " fps=" + mc.getFps());
        if (t >= 64 && t < 380 && mc.player != null) {
            // followed on the client, with the camera's last spot kept as its previous one, so it glides every frame
            // (a server teleport each tick would hold the view still between ticks and make the boss look like it stutters)
            for (Devourer d : mc.level.getEntitiesOfClass(Devourer.class, mc.player.getBoundingBox().inflate(200))) {
                Vec3 h = d.position(), v = h.subtract(d.xo, d.yo, d.zo);
                Vec3 f = v.lengthSqr() < 1e-5 ? new Vec3(0, 0, 1) : v.normalize();
                Vec3 side = new Vec3(-f.z, 0, f.x);
                side = side.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : side.normalize();
                Vec3 want = h.add(side.scale(13)).add(f.scale(9)).add(0, 4, 0);
                camSide = camSide == null ? want : camSide.lerp(want, 0.25);                     // eased, so turns don't jerk it
                glide(mc, camSide, h.add(f.scale(2)));
                break;
            }
        }
        switch (t) {
            case 30 -> { mc.options.hideGui = true; mc.options.gamma().set(1.0); mc.options.setCameraType(CameraType.FIRST_PERSON); DevShowcase.server(p -> {
                p.setGameMode(GameType.SPECTATOR);
                p.serverLevel().setDayTime(18000);
                c = ARENA;
                cam(p, 0, 12, -30, 2);
            }); }
            case 40 -> DevShowcase.server(p -> { build(p.serverLevel()); clear(p.serverLevel()); });
            case 60 -> DevShowcase.server(p -> { standIns(p.serverLevel(), 3, 8); HollowRift.start(p.serverLevel(), HollowRift.Boss.DEVOURER, c, 1); });
            case 380 -> DevShowcase.server(p -> { look(p, c.add(14, 6, -12), c.add(0, 3, -22));
                each(p.serverLevel(), Devourer.class, d -> d.forceMaw(Math.PI)); });
            case 540 -> DevShowcase.server(p -> look(p, c.add(3, 5, -7), c.add(0, 3, -21)));     // and from the front
            case 710 -> mc.stop();
            default -> {}
        }
    }

    static void tick(Minecraft mc, int t) {
        if (frames(t)) DevShowcase.shot(name(t) + "_" + String.format("%04d", t));
        if (t % 20 == 0 && c != null) DevShowcase.server(p -> keepStandIns(p.serverLevel()));
        switch (t) {
            case 30 -> { mc.options.hideGui = true; mc.options.gamma().set(1.0); mc.options.setCameraType(CameraType.FIRST_PERSON); DevShowcase.server(p -> {
                p.setGameMode(GameType.SPECTATOR);
                ServerLevel lv = p.serverLevel();
                lv.setDayTime(18000);
                lv.setWeatherParameters(6000, 0, false, false);
                c = ARENA;                                             // always the same spot, never where the camera ended up
                cam(p, 0, 16, -32, 2);
            }); }
            case 40 -> DevShowcase.server(p -> build(p.serverLevel()));
            // ---- the Unmade: the edge tentacles, the rising, the fight ----
            case 60 -> DevShowcase.server(p -> { standIns(p.serverLevel(), 4, 9); HollowRift.start(p.serverLevel(), HollowRift.Boss.UNMADE, c, 1); });
            case 250 -> DevShowcase.server(p -> { each(p.serverLevel(), UnmadeTentacle.class, Entity::kill); cam(p, 0, 11, -27, 8); });
            case 640 -> DevShowcase.server(p -> cam(p, 0, 12, -16, 11));
            // ---- the Devourer: its entrance, its coil, a breach seen side-on, then its maw from inside the arena ----
            case 700 -> DevShowcase.server(p -> { clear(p.serverLevel()); standIns(p.serverLevel(), 3, 8);
                look(p, c.add(-20, 6, -10), c.add(0, -4, -24));
                HollowRift.start(p.serverLevel(), HollowRift.Boss.DEVOURER, c, 1); });
            case 820 -> DevShowcase.server(p -> look(p, c.add(0, 12, -36), c.add(0, -2, 0)));
            case 900 -> DevShowcase.server(p -> { look(p, c.add(0, 9, -32), c.add(0, 5, 0));
                each(p.serverLevel(), Devourer.class, d -> d.forceBreach(new Vec3(1, 0, 0))); });
            case 1160 -> DevShowcase.server(p -> { look(p, c.add(0, 5, -6), c.add(0, 2, -21));
                each(p.serverLevel(), Devourer.class, d -> d.forceMaw(Math.PI)); });
            // ---- the Echo: from the front, from the side, then its mirrors ----
            case 1500 -> DevShowcase.server(p -> { clear(p.serverLevel()); standIns(p.serverLevel(), 3, 6); cam(p, 0, 5, -13, 2);
                HollowRift.start(p.serverLevel(), HollowRift.Boss.ECHO, c, 1); });
            case 1650 -> DevShowcase.server(p -> look(p, c.add(13, 4, 0), c.add(0, 2, 0)));
            case 1800 -> DevShowcase.server(p -> { cam(p, 0, 12, -22, 1);
                each(p.serverLevel(), Echo.class, e -> { if (!e.isClone()) e.setHealth(e.getMaxHealth() * 0.45f); }); });
            case 1960 -> mc.stop();
            default -> {}
        }
    }

    static boolean frames(int t) {
        if (t >= 64 && t < 700) return t % 4 == 0;
        if (t >= 702 && t < 1500) return t % 4 == 0;
        if (t >= 1505 && t < 1960) return t % 3 == 0;
        return false;
    }
    static String name(int t) {
        if (t < 250) return "unmade1";
        if (t < 420) return "unmade_rise";
        if (t < 640) return "unmade2";
        if (t < 700) return "unmade_close";
        if (t < 820) return "devourer_enter";
        if (t < 900) return "devourer_coil";
        if (t < 1160) return "devourer_breach";
        if (t < 1500) return "devourer_maw";
        if (t < 1650) return "echo_front";
        if (t < 1800) return "echo_side";
        return "echo_mirror";
    }

    /** the spectator camera at `from`, looking at `to` */
    static Vec3 camSide;
    /** move the local camera to `from`, looking at `to`, keeping its old spot and angles as the previous ones so frames interpolate */
    static void glide(Minecraft mc, Vec3 from, Vec3 to) {
        var pl = mc.player;
        Vec3 d = to.subtract(from);
        float yaw = (float) Math.toDegrees(Math.atan2(-d.x, d.z));
        float pitch = (float) Math.toDegrees(Math.atan2(-d.y, Math.sqrt(d.x * d.x + d.z * d.z)));
        pl.xo = pl.getX(); pl.yo = pl.getY(); pl.zo = pl.getZ();
        pl.xOld = pl.getX(); pl.yOld = pl.getY(); pl.zOld = pl.getZ();
        pl.yRotO = pl.getYRot(); pl.xRotO = pl.getXRot();
        float yw = pl.getYRot() + net.minecraft.util.Mth.wrapDegrees(yaw - pl.getYRot());
        pl.setPos(from.x, from.y - pl.getEyeHeight(), from.z);
        pl.setYRot(yw); pl.setXRot(pitch); pl.setYHeadRot(yw);
        pl.setDeltaMovement(Vec3.ZERO);
    }

    static void look(ServerPlayer p, Vec3 from, Vec3 to) {
        Vec3 d = to.subtract(from);
        float yaw = (float) Math.toDegrees(Math.atan2(-d.x, d.z));
        float pitch = (float) Math.toDegrees(Math.atan2(-d.y, Math.sqrt(d.x * d.x + d.z * d.z)));
        p.teleportTo(p.serverLevel(), from.x, from.y, from.z, yaw, pitch);
    }

    /** the spectator camera at the arena centre + (dx, dy, dz), looking at the centre */
    static void cam(ServerPlayer p, double dx, double dy, double dz) { cam(p, dx, dy, dz, 3); }
    static void cam(ServerPlayer p, double dx, double dy, double dz, double lookY) {
        double h = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) Math.toDegrees(Math.atan2(-(-dx), -dz));
        float pitch = (float) Math.toDegrees(Math.atan2(dy - lookY, h));
        p.teleportTo(p.serverLevel(), c.x + dx, c.y + dy, c.z + dz, yaw, pitch);
    }

    /** a floating disc like the Hollow's (vanilla stand-ins for its modded blocks) */
    static void build(ServerLevel lv) {
        int cx = (int) Math.floor(c.x), cy = (int) c.y - 1, cz = (int) Math.floor(c.z);
        // clear the whole space first, so a rerun replaces the arena instead of stacking a new one on the old
        var air = Blocks.AIR.defaultBlockState();
        for (int x = -28; x <= 28; x++) for (int z = -28; z <= 28; z++) for (int y = -8; y <= 30; y++) {
            BlockPos at = new BlockPos(cx + x, cy + y, cz + z);
            if (!lv.getBlockState(at).isAir()) lv.setBlock(at, air, 2);
        }
        for (int x = -22; x <= 22; x++) for (int z = -22; z <= 22; z++) {
            double r = Math.sqrt(x * x + z * z);
            if (r > 21) continue;
            BlockPos at = new BlockPos(cx + x, cy, cz + z);
            var b = r > 19.6 ? Blocks.OBSIDIAN : (x * 7 + z * 13) % 11 == 0 ? Blocks.CRYING_OBSIDIAN
                    : ((int) r) % 6 == 0 ? Blocks.POLISHED_BLACKSTONE_BRICKS : Blocks.POLISHED_BLACKSTONE;
            lv.setBlock(at, b.defaultBlockState(), 2);
            lv.setBlock(at.below(), Blocks.BLACKSTONE.defaultBlockState(), 2);
            if (r > 19.6 && (x + z) % 5 == 0) lv.setBlock(at.above(), Blocks.AMETHYST_CLUSTER.defaultBlockState(), 2);
        }
    }

    static void standIns(ServerLevel lv, int n, double r) {
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2 * i / n + 0.4;
            ArmorStand s = new ArmorStand(lv, c.x + Math.sin(a) * r, c.y, c.z + Math.cos(a) * r);
            s.addTag(RiftBoss.DUMMY);
            s.setShowArms(true);
            s.setInvulnerable(true);
            s.setYRot((float) Math.toDegrees(Math.atan2(Math.sin(a), -Math.cos(a))));
            s.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.NETHERITE_HELMET));
            s.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.NETHERITE_CHESTPLATE));
            s.setItemSlot(net.minecraft.world.entity.EquipmentSlot.LEGS, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.NETHERITE_LEGGINGS));
            s.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.NETHERITE_BOOTS));
            s.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.NETHERITE_SWORD));
            lv.addFreshEntity(s);
        }
    }

    /** stand-ins thrown off the arena are put back */
    static void keepStandIns(ServerLevel lv) {
        for (ArmorStand s : lv.getEntitiesOfClass(ArmorStand.class, new AABB(c, c).inflate(60), s -> s.getTags().contains(RiftBoss.DUMMY))) {
            if (s.getY() < c.y - 4 || RiftBoss.dist2D(s.position(), c) > 20) {
                double a = lv.random.nextDouble() * Math.PI * 2;
                s.teleportTo(c.x + Math.sin(a) * 8, c.y, c.z + Math.cos(a) * 8);
                s.setDeltaMovement(Vec3.ZERO);
            }
        }
    }

    static <T extends Entity> void each(ServerLevel lv, Class<T> cls, java.util.function.Consumer<T> job) {
        for (T e : lv.getEntitiesOfClass(cls, new AABB(c, c).inflate(80), Entity::isAlive)) job.accept(e);
    }

    static void clear(ServerLevel lv) {
        for (Entity e : lv.getEntitiesOfClass(Entity.class, new AABB(c, c).inflate(90),
                e -> e instanceof RiftBoss || e instanceof VoidOrb || e instanceof VoidPool || e instanceof ArmorStand)) e.discard();
    }

    static boolean isLiving(Entity e) { return e instanceof LivingEntity; }
}
