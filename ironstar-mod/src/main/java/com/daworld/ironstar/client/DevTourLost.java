package com.daworld.ironstar.client;

import com.daworld.ironstar.world.*;
import net.minecraft.client.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.*;
import static com.daworld.ironstar.client.DevTour.*;

/** Development only, -PdwShowcase=lost: draws a map of the Shattered Belt, counts the ore on each kind of island, takes pictures and quits. */
final class DevTourLost {
    private static final String[] KINDS = {"shattered_belt", "lost_meadow", "lost_depths", "lost_nether", "lost_end"}; private static final int[] COLOUR = {0x8A6FD0, 0x5CB85C, 0x707884, 0xB03A34, 0xE4DF9C};
    private static final int N = 150, STEP = 16; private static final BlockPos[] MID = new BlockPos[5];
    private static int kind(LevelReader l, BlockPos p) { String n = l.getBiome(p).unwrapKey().orElseThrow().location().getPath(); for (int k = 0; k < 5; k++) if (KINDS[k].equals(n)) return k; return -1; }
    private static void map(ServerPlayer p) {
        ServerLevel l = p.server.getLevel(Belt.KEY); var g = l.getChunkSource().getGenerator(); var rs = l.getChunkSource().randomState(); long t = System.currentTimeMillis();
        int[][] kind = new int[N][N], top = new int[N][N], deep = new int[N][N]; int[] cells = new int[5], land = new int[5], rock = new int[5], thick = new int[5], flat = new int[5]; var im = new java.awt.image.BufferedImage(N * 4, N * 4, 1);
        for (int x = 0; x < N; x++) for (int z = 0; z < N; z++) {
            int bx = (x - N / 2) * STEP, bz = (z - N / 2) * STEP; var col = g.getBaseColumn(bx, bz, l, rs); int n = 0, h = 0; for (int y = 0; y < 256; y++) if (!col.getBlock(y).isAir()) { n++; h = y; }
            var b = g.getBiomeSource().getNoiseBiome(bx >> 2, 20, bz >> 2, rs.sampler()).unwrapKey().orElseThrow().location().getPath(); int k = Arrays.asList(KINDS).indexOf(b); kind[x][z] = k; top[x][z] = h; deep[x][z] = n; cells[k]++; if (n > 0) { land[k]++; rock[k] += n; if (n > 60) thick[k]++; }
            int c = COLOUR[k]; double f = n == 0 ? .16 : .45 + Math.min(.55, n / 160.); int rgb = (int) ((c >> 16 & 255) * f) << 16 | (int) ((c >> 8 & 255) * f) << 8 | (int) ((c & 255) * f); for (int q = 0; q < 16; q++) im.setRGB(x * 4 + q % 4, z * 4 + q / 4, rgb);
        }
        int[] best = new int[5]; for (int x = 4; x < N - 4; x++) for (int z = 4; z < N - 4; z++) { int k = kind[x][z], r = 0; if (deep[x][z] == 0) continue; out: for (; r < 20; r++) for (int a = -r; a <= r; a++) for (int b = -r; b <= r; b++) { int i = x + a, j = z + b; if (i < 0 || j < 0 || i >= N || j >= N || kind[i][j] != k || deep[i][j] < 12) break out; } if (r >= 4 && Math.abs(top[x][z] - top[x - 2][z]) < 4) flat[k]++; if (r > best[k] || r == best[k] && MID[k] != null && deep[x][z] > deep[(MID[k].getX() / STEP) + N / 2][(MID[k].getZ() / STEP) + N / 2]) { best[k] = r; MID[k] = new BlockPos((x - N / 2) * STEP, top[x][z], (z - N / 2) * STEP); } }
        try { javax.imageio.ImageIO.write(im, "png", new java.io.File("screenshots/sb_lost_map.png")); } catch (java.io.IOException e) { log("no map: {}", e.toString()); }
        for (int k = 0; k < 5; k++) log("LOST {}: {}% of the Belt, {}% of it land, {} blocks of rock in a column of land, {}% of land over 60 deep, widest island {} blocks across at {}, {} wide places", KINDS[k], cells[k] * 100 / (N * N), land[k] * 100 / Math.max(1, cells[k]), rock[k] / Math.max(1, land[k]), thick[k] * 100 / Math.max(1, land[k]), best[k] * 2 * STEP, MID[k], flat[k]);
        log("LOST map in {} ms; landing from 0,0: {}", System.currentTimeMillis() - t, Belt.land(l, 0, 0)); for (int d : new int[]{1000, 5000, -3000, 12000}) { BlockPos q = Belt.land(l, d, -d); log("LOST landing from {},{}: {} in {}", d, -d, q, KINDS[Math.max(0, kind(l, q))]); }
    }
    private static void census(ServerPlayer p, int k) {
        ServerLevel l = p.server.getLevel(Belt.KEY); if (MID[k] == null) { log("LOST none of {}", KINDS[k]); return; } ChunkPos c = new ChunkPos(MID[k]); Map<String, Integer> n = new TreeMap<>(); int solid = 0, ore = 0, size = 6; long t = System.nanoTime(); Map<String, Integer> all = new TreeMap<>();
        for (int x = 0; x < size; x++) for (int z = 0; z < size; z++) for (var s : l.getChunk(c.x - 3 + x, c.z - 3 + z).getSections()) if (!s.hasOnlyAir()) for (int i = 0; i < 4096; i++) { var b = s.getBlockState(i & 15, i >> 4 & 15, i >> 8); if (b.isAir()) continue; solid++; var id = BuiltInRegistries.BLOCK.getKey(b.getBlock()); all.merge(id.getPath(), 1, Integer::sum); if (b.is(net.neoforged.neoforge.common.Tags.Blocks.ORES)) { ore++; n.merge(id.getNamespace().equals("minecraft") ? id.getPath() : id.toString(), 1, Integer::sum); } }
        float m = size * size; log("LOST {} at {} ({} ms a chunk): {} blocks and {} ore a chunk, {}% ore: {}", KINDS[k], MID[k], (System.nanoTime() - t) / 1_000_000 / 36, (int) (solid / m), (int) (ore / m), String.format("%.1f", 100f * ore / solid), n.entrySet().stream().sorted(Map.Entry.<String, Integer>comparingByValue().reversed()).map(e -> e.getKey() + "=" + String.format("%.1f", e.getValue() / m)).toList());
        all.keySet().removeAll(n.keySet()); log("LOST {} else: {}", KINDS[k], all.entrySet().stream().sorted(Map.Entry.<String, Integer>comparingByValue().reversed()).limit(12).toList());
    }
    static void plan(Minecraft mc) {
        at(20, () -> { mc.getWindow().setWindowed(1600, 900); mc.options.fov().set(75); mc.options.renderDistance().set(16); mc.options.hideGui = true; mc.resizeDisplay(); server(DevTourLost::map); });
        for (int k = 0; k < 5; k++) { int i = k; at(5, () -> server(p -> { census(p, i); if (MID[i] == null) return; ServerLevel l = p.server.getLevel(Belt.KEY); o = new BlockPos(MID[i].getX(), l.getHeight(Heightmap.Types.MOTION_BLOCKING, MID[i].getX(), MID[i].getZ()), MID[i].getZ()); p.getAbilities().flying = true; p.onUpdateAbilities(); p.teleportTo(l, o.getX() - 100, o.getY() + 45, o.getZ() + 100, -135, 22); }));
            at(200, () -> { shot("lost_" + KINDS[i]); stand(.5, 1, .5, 45, 4); }); at(60, () -> { shot("lost_" + KINDS[i] + "_ground"); server(p -> { ServerLevel l = p.serverLevel(); for (BlockPos q : BlockPos.betweenClosed(o.offset(-9, -26, -4), o.offset(9, 6, 14))) l.setBlock(q, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2 | 16); p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.NIGHT_VISION, 99999, 0, false, false)); }); stand(.5, -14, 13, 180, 0); }); at(60, () -> { shot("lost_" + KINDS[i] + "_wall"); server(p -> p.removeAllEffects()); }); }
        at(5, () -> server(p -> { p.getAbilities().flying = true; p.onUpdateAbilities(); BlockPos q = Belt.land(p.serverLevel(), 0, 0); p.teleportTo(p.serverLevel(), q.getX(), 215, q.getZ(), 0, 40); })); at(200, () -> shot("lost_above")); at(20, () -> { log("DONE"); mc.stop(); });
    }
}
