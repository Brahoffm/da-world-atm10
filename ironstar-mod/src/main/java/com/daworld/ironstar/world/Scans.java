package com.daworld.ironstar.world;

import com.daworld.ironstar.Reg;
import com.daworld.ironstar.item.ScannerItem;
import com.daworld.ironstar.net.Net;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.*;
import java.util.function.Predicate;

/**
 * Looks through chunks for the scanners and the Core Sampler. The server does the looking, one chunk a tick for each player, and tells the player only
 * how rich a chunk is and roughly how deep: never where a block is. Chunks that nobody has loaded are not touched.
 */
public final class Scans {
    /** what to look for: blocks, or a hidden deposit. "steps" are the counts at which a chunk becomes rich 2, 3 and 4; "floor" leaves out what lies under it */
    public record Target(Predicate<BlockState> block, ResourceLocation deposit, int[] steps, int floor) { }
    /** what a poor, a usual and a rich chunk of these hold, measured in normal worlds: with one scale for all, iron would be "plenty" everywhere */
    private static final Map<String, int[]> USUAL = Map.of("coal", new int[]{45, 90, 150}, "iron", new int[]{66, 85, 110}, "copper", new int[]{55, 95, 150}, "gold", new int[]{18, 28, 38});
    private static final int[] ORE = {12, 40, 100}, POOL = {8, 20, 45}, OIL = {400, 1200, 2600}, SOLID = {150, 400, 800}, DUSK = {60, 160, 320}, SEA = {4000, 12000, 26000};
    private static final class Job { final Target t; final ServerLevel l; final List<ChunkPos> todo; final boolean wide; final int each; Job(Target t, ServerLevel l, List<ChunkPos> todo, boolean wide, int each) { this.each = each; this.t = t; this.l = l; this.todo = todo; this.wide = wide; } }
    private static final Map<UUID, Job> JOBS = new HashMap<>();

    static TagKey<Block> ores(String m) { return TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("c", "ores/" + m)); }
    static Target ore(String m) { TagKey<Block> t = ores(m); return new Target(s -> s.is(t), null, USUAL.getOrDefault(m, ORE), Integer.MIN_VALUE); }
    /** null when the Hand Scanner can't look for it */
    public static Target target(String id) { return target(id, false); }
    /** "wide" is the Survey Scanner: it hears every ore, and what lies too deep to dig for */
    public static Target target(String id, boolean wide) { return target(id, wide ? 1 : 0); }
    /** 0 the Hand Scanner, 1 the Survey Scanner, 2 the Survey Station */
    public static Target target(String id, int how) {
        boolean wide = how > 0;
        if (how > 1) switch (id) { case "offshore": return new Target(s -> false, Deposits.OFFSHORE, SEA, 0); case "debris": return new Target(s -> s.is(net.minecraft.world.level.block.Blocks.ANCIENT_DEBRIS), null, new int[]{3, 5, 8}, Integer.MIN_VALUE); }
        if (wide && id.equals("duskium")) return new Target(s -> false, Deposits.DUSKIUM, DUSK, 0);
        if (wide) switch (id) { case "gas": return new Target(s -> false, Deposits.GAS, OIL, 0); case "pressium": return new Target(s -> false, Deposits.PRESSIUM, SOLID, 0); case "diamond", "redstone", "lapis", "emerald": return ore(id); }
        switch (id) {
            case "seep": return new Target(s -> s.getFluidState().isSource() && Reg.SEEP.still().get().isSame(s.getFluidState().getType()), null, POOL, Integer.MIN_VALUE);
            case "oil": return new Target(null, Deposits.SHALLOW_OIL, OIL, 0);
            case "lava": return new Target(s -> s.getFluidState().isSource() && s.getFluidState().is(FluidTags.LAVA), null, POOL, -50);          // the lava at the bottom of the world is everywhere
            case "coal", "iron", "copper", "gold": return ore(id);
        }
        if (!id.startsWith("item/")) return null;
        ResourceLocation rl = ResourceLocation.tryParse(id.substring(5)); Item i = rl == null ? Items.AIR : BuiltInRegistries.ITEM.get(rl);
        if (i == Items.AIR) return null;
        if (i == Items.LAVA_BUCKET) return target("lava");
        if (i == Reg.SEEP.bucket().get()) return target("seep");
        if (i == Reg.STONE.get("tarstone").asItem() || i == Reg.TAR.bucket().get()) return target("oil");
        if (i == Reg.BOGSALT.get()) i = Reg.BOGSALT_CLUSTER.asItem();
        // an ore, or an ingot, gem, dust or raw piece of one: every mod's ore of that material counts, through the shared tags
        for (var t : (Iterable<TagKey<Item>>) i.builtInRegistryHolder().tags()::iterator) {
            String p = t.location().getPath(); int cut = p.indexOf('/');
            if (!t.location().getNamespace().equals("c") || cut < 0) continue;
            String of = p.substring(0, cut), m = p.substring(cut + 1);
            if (List.of("ores", "raw_materials", "ingots", "gems", "dusts", "nuggets").contains(of) && heard(ores(m), wide)) return ore(m);
        }
        if (i == Items.COAL) return ore("coal");
        if (i instanceof BlockItem b && (b.getBlock().defaultBlockState().is(Reg.Tags.HAND_SCAN) || wide && b.getBlock().defaultBlockState().is(net.neoforged.neoforge.common.Tags.Blocks.ORES))) { Block block = b.getBlock(); return new Target(s -> s.is(block), null, ORE, Integer.MIN_VALUE); }
        return null;
    }
    /** whether the hand scanner is good enough for this ore: all of its blocks have to be in the tag */
    private static boolean heard(TagKey<Block> ore, boolean wide) {
        var in = BuiltInRegistries.BLOCK.getTag(ore); return in.isPresent() && in.get().size() > 0 && (wide || in.get().stream().allMatch(h -> h.is(Reg.Tags.HAND_SCAN)));
    }

    public static void start(ServerPlayer p, String id) {
        ScannerItem with = p.getMainHandItem().getItem() instanceof ScannerItem a ? a : p.getOffhandItem().getItem() instanceof ScannerItem b ? b : null; if (with == null || p.getCooldowns().isOnCooldown(with)) return;
        ChunkPos c = p.chunkPosition(); ServerLevel l = p.serverLevel(); Target t = target(id, with.wide());
        var flags = Flags.of(l).near(c, with.reach);
        if (t == null) { PacketDistributor.sendToPlayer(p, new Net.Began(c.x, c.z, false, Component.translatable("ironstar.scan.cant"), flags)); return; }
        p.getCooldowns().addCooldown(with, with.wide() ? 40 : 20);
        List<ChunkPos> todo = new ArrayList<>(ChunkPos.rangeClosed(c, with.reach).toList()); todo.sort(Comparator.comparingInt(q -> -c.distanceSquared(q)));       // taken from the end: nearest first
        PacketDistributor.sendToPlayer(p, new Net.Began(c.x, c.z, true, Component.empty(), flags)); JOBS.put(p.getUUID(), new Job(t, l, todo, with.wide(), with.wide() ? 2 : 1));
        l.playSound(null, p.blockPosition(), net.minecraft.sounds.SoundEvents.SCULK_CLICKING, net.minecraft.sounds.SoundSource.PLAYERS, .6f, 1.6f);
    }
    /** for the Survey Station: round a place of its own, as far and as fast as it says. False when it can't look for that */
    public static boolean begin(ServerPlayer p, String id, ChunkPos c, int reach, int how, int each) {
        ServerLevel l = p.serverLevel(); Target t = target(id, how); var flags = Flags.of(l).near(c, reach); PacketDistributor.sendToPlayer(p, new Net.Began(c.x, c.z, t != null, t != null ? Component.empty() : Component.translatable("ironstar.scan.cant"), flags)); if (t == null) return false;
        List<ChunkPos> todo = new ArrayList<>(ChunkPos.rangeClosed(c, reach).toList()); todo.sort(Comparator.comparingInt(q -> -c.distanceSquared(q))); JOBS.put(p.getUUID(), new Job(t, l, todo, true, each)); return true;
    }
    public static void tick(ServerTickEvent.Post e) {
        for (var it = JOBS.entrySet().iterator(); it.hasNext(); ) {
            var j = it.next(); ServerPlayer p = e.getServer().getPlayerList().getPlayer(j.getKey()); Job job = j.getValue();
            if (p == null || p.serverLevel() != job.l) { it.remove(); continue; }
            for (int k = job.each; k > 0 && !job.todo.isEmpty(); k--) { ChunkPos c = job.todo.remove(job.todo.size() - 1); PacketDistributor.sendToPlayer(p, listen(job.l, c, job.t, job.wide)); }
            if (job.todo.isEmpty()) it.remove();
        }
    }
    public static void left(PlayerEvent.PlayerLoggedOutEvent e) { JOBS.remove(e.getEntity().getUUID()); }

    public static Net.Heard listen(ServerLevel l, ChunkPos c, Target t) { return listen(l, c, t, false); }
    public static Net.Heard listen(ServerLevel l, ChunkPos c, Target t, boolean wide) {
        int n; int depth = 0;
        if (t.deposit != null) { n = Deposits.left(l, c, t.deposit); depth = Deposits.type(l, t.deposit) == null ? 0 : Deposits.type(l, t.deposit).depth(); }
        else {
            LevelChunk ch = l.getChunkSource().getChunkNow(c.x, c.z); if (ch == null) return new Net.Heard(c.x, c.z, -1, 0, 0);
            long[] r = {0, 0}; count(ch, t.block, (s, y) -> { if (y >= t.floor) { r[0]++; r[1] += y; } }); n = (int) r[0]; if (n > 0) depth = (int) Math.floorDiv(r[1], (long) n);
        }
        int rich = n == 0 ? 0 : 1; for (int s : t.steps) if (n >= s) rich++;
        return new Net.Heard(c.x, c.z, rich, Math.floorDiv(depth + 8, 16) * 16, wide && t.deposit != null ? n : 0);
    }
    public static int amount(LevelChunk ch, Target t) { int[] n = {0}; count(ch, t.block, (s, y) -> { if (y >= t.floor) n[0]++; }); return n[0]; }
    interface Found { void at(BlockState s, int y); }
    /** sections that can't hold it are skipped by their list of blocks, so most of a chunk costs nothing */
    static void count(LevelChunk ch, Predicate<BlockState> want, Found f) {
        for (int k = 0; k < ch.getSectionsCount(); k++) {
            LevelChunkSection s = ch.getSection(k); if (s.hasOnlyAir() || !s.maybeHas(want)) continue;
            int y0 = ch.getSectionYFromSectionIndex(k) << 4;
            for (int y = 0; y < 16; y++) for (int z = 0; z < 16; z++) for (int x = 0; x < 16; x++) { BlockState b = s.getBlockState(x, y, z); if (want.test(b)) f.at(b, y0 + y); }
        }
    }

    public static void sample(ServerPlayer p, BlockPos at) {
        ServerLevel l = p.serverLevel(); ChunkPos c = new ChunkPos(at); LevelChunk ch = l.getChunkSource().getChunkNow(c.x, c.z); if (ch == null) return;
        Map<Block, int[]> all = new LinkedHashMap<>(); int[] seep = {0, 999, -999}; Predicate<BlockState> pool = target("seep").block;
        count(ch, s -> s.is(Reg.Tags.HAND_SCAN) || pool.test(s), (s, y) -> { int[] r = pool.test(s) ? seep : all.computeIfAbsent(s.getBlock(), b -> new int[]{0, 999, -999}); r[0]++; r[1] = Math.min(r[1], y); r[2] = Math.max(r[2], y); });
        List<Net.Line> out = new ArrayList<>();
        int oil = Deposits.left(l, c, Deposits.SHALLOW_OIL); if (oil > 0) { int d = Deposits.type(l, Deposits.SHALLOW_OIL).depth(); out.add(new Net.Line(new ItemStack(Reg.STONE.get("tarstone")), Component.translatable("ironstar.oil"), oil, d, d)); }
        if (seep[0] > 0) out.add(new Net.Line(new ItemStack(Reg.SEEP.bucket().get()), Component.translatable("fluid_type.ironstar.seep"), seep[0], seep[1], seep[2]));
        all.entrySet().stream().sorted(Comparator.comparingInt(e -> -e.getValue()[0])).limit(60).forEach(e -> { int[] r = e.getValue(); out.add(new Net.Line(new ItemStack(e.getKey()), e.getKey().getName(), r[0], r[1], r[2])); });
        PacketDistributor.sendToPlayer(p, new Net.Core(c.x, c.z, out));
    }
}
