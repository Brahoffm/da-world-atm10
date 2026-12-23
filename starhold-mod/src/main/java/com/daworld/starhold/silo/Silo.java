package com.daworld.starhold.silo;

import com.google.gson.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.shapes.*;
import net.neoforged.neoforge.fluids.FluidStack;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** The four silos: what each may hold, what it is built from, and its shape from silos.json, which silo_plan.py writes together with the models. */
public enum Silo implements StringRepresentable {
    PLAIN(250_000, "ironstar:rigsteel_plate", 192, "ironstar:rigsteel_rod", 64, "ironstar:pipe", 16, "starhold:pressteel_drum", 4, "ironstar:pressure_gauge", 2),
    GAS(500_000, "ironstar:pressteel_plate", 160, "ironstar:rigsteel_rod", 64, "ironstar:pipe", 16, "starhold:pressteel_drum", 4, "ironstar:relief_valve", 4),
    HOT(125_000, "ironstar:nightsteel_plate", 96, "ironstar:cinder_bricks", 128, "ironstar:heat_exchanger", 4, "starhold:nightsteel_drum", 2, "ironstar:flare_stack", 1),
    COLD(125_000, "ironstar:nightsteel_plate", 128, "ironstar:gloamglass", 32, "ironstar:heat_exchanger", 4, "starhold:nightsteel_drum", 2, "ironstar:vacuum_valve", 4);

    /** blocks to each side of the middle, and how far the controller stands from it */
    public static final int R = 5, WIDE = 11, PARTS = 96; private static final int MORE = 4;
    /** the controller's own cell: in the middle of the front, on the ground */
    public static final int CORE = 10 * WIDE + R;
    /** hotter than this needs the hot silo, colder than that the cold one */
    public static final int HOT_FROM = 1000, COLD_TO = 230;
    public final int buckets; private final Object[] needs; public int tall, ladder; public int[] ladderAt; public float[] view, lamp;
    /** the cells it fills, from the ground up, as index = y * 121 + z * 11 + x; and for each of them what is solid in it, in quarters of a block */
    public int[] cells; private long[] mask; private final Set<Integer> parts = new HashSet<>(); private VoxelShape[][] shapes;
    Silo(int buckets, Object... needs) { this.buckets = buckets; this.needs = needs; }
    static {
        JsonObject all; try (var in = new InputStreamReader(Objects.requireNonNull(Silo.class.getResourceAsStream("/silos.json")), StandardCharsets.UTF_8)) { all = JsonParser.parseReader(in).getAsJsonObject(); } catch (java.io.IOException e) { throw new java.io.UncheckedIOException(e); }
        for (Silo s : values()) {
            JsonObject o = all.getAsJsonObject(s.getSerializedName()); s.tall = o.get("tall").getAsInt(); String[] m = o.get("solid").getAsString().split(" "); s.mask = new long[m.length]; for (int k = 0; k < m.length; k++) s.mask[k] = Long.parseUnsignedLong(m[k], 16);
            o.getAsJsonArray("parts").forEach(e -> s.parts.add(e.getAsInt())); int[] l = ints(o, "ladder"); s.ladder = l[2]; s.ladderAt = l; s.view = floats(o, "view"); s.lamp = floats(o, "lamp"); s.shapes = new VoxelShape[4][m.length];
            List<Integer> c = new ArrayList<>(); for (int k = 0; k < m.length; k++) if (k != Silo.CORE && (s.mask[k] != 0 || s.part(k) >= 0 || s.rung(k))) c.add(k); s.cells = c.stream().mapToInt(i -> i).toArray();
        }
    }
    private static float[] floats(JsonObject o, String k) { JsonArray a = o.getAsJsonArray(k); float[] f = new float[a.size()]; for (int i = 0; i < f.length; i++) f[i] = a.get(i).getAsFloat(); return f; }
    private static int[] ints(JsonObject o, String k) { JsonArray a = o.getAsJsonArray(k); int[] f = new int[a.size()]; for (int i = 0; i < f.length; i++) f[i] = a.get(i).getAsInt(); return f; }
    private static int x(int c) { return c % WIDE; } private static int z(int c) { return c / WIDE % WIDE; } private static int y(int c) { return c / (WIDE * WIDE); }
    @Override public String getSerializedName() { return name().toLowerCase(Locale.ROOT); }
    public Component title() { return Component.translatable("starhold.silo." + getSerializedName()); }
    public boolean rung(int c) { return x(c) - R == ladderAt[0] && z(c) - R == ladderAt[1] && y(c) < ladder; }
    /** which piece of the picture hangs on this cell, or -1: every third cell in each direction carries one */
    public int part(int c) { int x = x(c), y = y(c), z = z(c); if (x % 3 != 1 || y % 3 != 1 || z % 3 != 1) return -1; int p = y / 3 * 16 + z / 3 * 4 + x / 3; return parts.contains(p) ? p : -1; }
    /** from the controller to a cell, for a silo whose front looks that way */
    public static BlockPos offset(int c, Direction f) { return turn(x(c) - R, y(c), z(c) - 2 * R, f); }
    private static BlockPos turn(int x, int y, int z, Direction f) { return switch (f) { case WEST -> new BlockPos(-z, y, x); case NORTH -> new BlockPos(-x, y, -z); case EAST -> new BlockPos(z, y, -x); default -> new BlockPos(x, y, z); }; }
    /** the other way round; -1 when it is outside */
    public int cell(BlockPos d, Direction f) { BlockPos b = turn(d.getX(), d.getY(), d.getZ(), f == Direction.WEST ? Direction.EAST : f == Direction.EAST ? Direction.WEST : f); int x = b.getX() + R, y = b.getY(), z = b.getZ() + 2 * R; return x < 0 || x >= WIDE || z < 0 || z >= WIDE || y < 0 || y >= tall ? -1 : y * WIDE * WIDE + z * WIDE + x; }
    public VoxelShape shape(int c, Direction f) {
        if (c < 0) return Shapes.block(); VoxelShape[] own = shapes[f.get2DDataValue()]; if (own[c] != null) return own[c]; long m = mask[c]; if (m == 0) return own[c] = Shapes.empty(); if (m == -1) return own[c] = Shapes.block();
        var v = new BitSetDiscreteVoxelShape(4, 4, 4); for (int i = 0; i < 64; i++) if ((m >>> i & 1) != 0) { int x = i >> 4, y = i >> 2 & 3, z = i & 3; switch (f) { case WEST -> v.fill(3 - z, y, x); case NORTH -> v.fill(3 - x, y, 3 - z); case EAST -> v.fill(z, y, 3 - x); default -> v.fill(x, y, z); } }
        VoxelShape[] s = {Shapes.empty()}; v.forAllBoxes((a, b, d, e, g, h) -> s[0] = Shapes.joinUnoptimized(s[0], Shapes.box(a / 4., b / 4., d / 4., e / 4., g / 4., h / 4.), BooleanOp.OR), true); return own[c] = s[0].optimize();
    }
    private static final net.minecraft.tags.TagKey<net.minecraft.world.level.material.Fluid> STEAM = net.minecraft.tags.FluidTags.create(ResourceLocation.fromNamespaceAndPath("c", "steam"));
    /** lighter than air, or called a gas or steam by its own mod: not every mod gives its gases a weight */
    public static boolean gas(FluidStack f) { return f.is(net.neoforged.neoforge.common.Tags.Fluids.GASEOUS) || f.is(STEAM) || f.getFluidType().isLighterThanAir() || f.getFluidType().getDensity(f) < 0; }
    /** gas goes into the sphere whatever its heat; everything else goes by how hot it is */
    public boolean takes(FluidStack f) { if (f.isEmpty()) return false; int t = f.getFluidType().getTemperature(f); return this == (gas(f) ? GAS : t >= HOT_FROM ? HOT : t <= COLD_TO ? COLD : PLAIN); }
    public static Silo right(FluidStack f) { for (Silo s : values()) if (s.takes(f)) return s; return PLAIN; }
    public int room(boolean kit) { return buckets * 1000 * (kit ? MORE : 1); }
    public List<ItemStack> parts() { List<ItemStack> l = new ArrayList<>(); for (int k = 0; k < needs.length; k += 2) l.add(new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse((String) needs[k])), (int) needs[k + 1])); return l; }
}
