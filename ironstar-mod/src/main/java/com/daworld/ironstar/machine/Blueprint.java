package com.daworld.ironstar.machine;

import com.google.gson.*;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** What a giant looks like, block by block, from the file giant_plan.py writes. Places are counted from the controller, facing north. */
public final class Blueprint {
    public record Spot(BlockPos at, BlockState state) { }
    private record Raw(int x, int y, int z, int b) { }
    private record Foot(int stage, int x, int z, int b, int tall) { }
    public static final Blueprint LEVIATHAN = new Blueprint("/leviathan.json");
    private static Blueprint eater; public static Blueprint worldeater() { if (eater == null) eater = new Blueprint("/worldeater.json"); return eater; }
    private static Blueprint fault; public static Blueprint faultbreaker() { if (fault == null) fault = new Blueprint("/faultbreaker.json"); return fault; }
    /** columns the ground is measured in: this far to each side of the controller, and this far behind it */
    private final int side, far, sink; private final List<double[]> corners = new ArrayList<>(), legs = new ArrayList<>(); private final Map<String, double[]> marks = new HashMap<>();
    private final BlockState[] palette; private final List<List<Raw>> stages = new ArrayList<>(); private final List<Foot> foot = new ArrayList<>(); public final List<Spot> jib = new ArrayList<>(); public final double[] crane, hook, flame, string;
    private final List<List<ItemStack>> parts = new ArrayList<>();
    private static BlockState state(String s) { try { return BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK.asLookup(), "ironstar:" + s, false).blockState(); } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) { throw new IllegalStateException(s, e); } }
    private static double[] three(JsonElement e) { if (e == null) return new double[3]; JsonArray a = e.getAsJsonArray(); return new double[]{a.get(0).getAsDouble(), a.get(1).getAsDouble(), a.get(2).getAsDouble()}; }
    private Blueprint(String file) {
        JsonObject o; try (var in = new InputStreamReader(Objects.requireNonNull(Blueprint.class.getResourceAsStream(file)), StandardCharsets.UTF_8)) { o = JsonParser.parseReader(in).getAsJsonObject(); } catch (java.io.IOException e) { throw new java.io.UncheckedIOException(e); }
        palette = o.getAsJsonArray("palette").asList().stream().map(e -> { BlockState s = state(e.getAsString()); return s.hasProperty(com.daworld.ironstar.block.GiantBlocks.FIXED) ? s.setValue(com.daworld.ironstar.block.GiantBlocks.FIXED, true) : s; }).toArray(BlockState[]::new);
        for (JsonElement e : o.getAsJsonArray("stages")) { byte[] b = Base64.getDecoder().decode(e.getAsString()); List<Raw> l = new ArrayList<>(b.length / 4); for (int k = 0; k < b.length; k += 4) l.add(new Raw(b[k], b[k + 1], b[k + 2], b[k + 3] & 255)); stages.add(l); }
        for (JsonElement e : o.getAsJsonArray("foot")) { JsonArray a = e.getAsJsonArray(); foot.add(new Foot(a.get(0).getAsInt(), a.get(1).getAsInt(), a.get(2).getAsInt(), a.get(3).getAsInt(), a.get(4).getAsInt())); }
        for (JsonElement e : o.getAsJsonArray("jib")) { JsonArray a = e.getAsJsonArray(); jib.add(new Spot(new BlockPos(a.get(0).getAsInt(), a.get(1).getAsInt(), a.get(2).getAsInt()), palette[a.get(3).getAsInt()])); }
        sink = o.has("sink") ? o.get("sink").getAsInt() : 1; side = o.has("side") ? o.get("side").getAsInt() : 24; far = o.has("far") ? o.get("far").getAsInt() : 48;
        for (String k : List.of("corners", "legs")) for (JsonElement e : o.getAsJsonArray(k)) (k.equals("legs") ? legs : corners).add(three(e)); for (var e : o.entrySet()) if (e.getValue() instanceof JsonArray a && a.size() == 3 && a.get(0).isJsonPrimitive() && a.get(0).getAsJsonPrimitive().isNumber()) marks.put(e.getKey(), three(a));
        crane = three(o.get("crane")); hook = three(o.get("hook")); flame = three(o.get("flame")); string = three(o.get("string"));
        for (JsonElement e : o.getAsJsonArray("parts")) { List<ItemStack> l = new ArrayList<>(); for (var q : e.getAsJsonObject().entrySet()) l.add(new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(q.getKey())), q.getValue().getAsInt())); parts.add(List.copyOf(l)); }
    }
    /** the box around stage n (from 0), in the blueprint's own directions: two corners */
    public double[] bounds(int n) { double[] b = {99, 99, 99, -99, -99, -99}; for (Raw c : stages.get(n)) { b[0] = Math.min(b[0], c.x); b[1] = Math.min(b[1], c.y); b[2] = Math.min(b[2], c.z); b[3] = Math.max(b[3], c.x + 1); b[4] = Math.max(b[4], c.y + 1); b[5] = Math.max(b[5], c.z + 1); } return b; }
    /** a place the file gives a name */
    public double[] mark(String k) { return marks.get(k); }
    public int stages() { return stages.size(); }
    /** what stage n (from 0) is made of */
    public List<ItemStack> parts(int n) { return parts.get(n); }
    public static Rotation turn(Direction f) { return switch (f) { case EAST -> Rotation.CLOCKWISE_90; case SOUTH -> Rotation.CLOCKWISE_180; case WEST -> Rotation.COUNTERCLOCKWISE_90; default -> Rotation.NONE; }; }
    private int column(int x, int z) { return x + side + (z + 4) * (2 * side + 1); }
    /** every column that reaches into the water, in the order {@link #column} counts them: how far down it is to the seabed, or 0 where nothing goes down */
    public byte[] measure(java.util.function.ToIntFunction<BlockPos> deep, Direction f) {
        byte[] d = new byte[(2 * side + 1) * (far + 5)]; Rotation r = turn(f); for (List<Raw> l : stages) for (Raw c : l) if (c.y < 0) measure(d, c.x, c.z, deep, r); for (Foot c : foot) measure(d, c.x, c.z, deep, r); return d;
    }
    private void measure(byte[] d, int x, int z, java.util.function.ToIntFunction<BlockPos> deep, Rotation r) { int k = column(x, z); if (d[k] == 0) d[k] = (byte) Math.min(120, deep.applyAsInt(new BlockPos(x, 0, z).rotate(r))); }
    /** the blocks of stage n (from 0), bottom up; what would be under the seabed is left out */
    public Spot[] spots(int n, Direction f, byte[] deep) {
        Rotation r = turn(f); BlockState[] turned = new BlockState[palette.length]; for (int k = 0; k < turned.length; k++) turned[k] = palette[k].rotate(r); Map<BlockPos, BlockState> out = new LinkedHashMap<>();
        for (Foot c : foot) if (c.stage == n + 1) { int d = deep[column(c.x, c.z)]; for (int k = 0; k < c.tall && d - k > 3; k++) out.put(new BlockPos(c.x, k - d, c.z).rotate(r), turned[c.b]); }
        for (Raw c : stages.get(n)) if (c.y >= -Math.max(sink, deep.length == 0 ? 127 : deep[column(c.x, c.z)]) || c.y >= 0) out.putIfAbsent(new BlockPos(c.x, c.y, c.z).rotate(r), turned[c.b]);
        return out.entrySet().stream().map(e -> new Spot(e.getKey(), e.getValue())).sorted(Comparator.comparingInt(s -> s.at.getY())).toArray(Spot[]::new);
    }
    private static BlockPos[] turned(List<double[]> l, Direction f) { Rotation r = turn(f); return l.stream().map(q -> new BlockPos((int) q[0], (int) q[1], (int) q[2]).rotate(r)).toArray(BlockPos[]::new); }
    /** the corners of the ground it covers, from the controller */
    public BlockPos[] corners(Direction f) { return turned(corners, f); }
    /** the middle of each leg, from the controller */
    public BlockPos[] legs(Direction f) { return turned(legs, f); }
}
