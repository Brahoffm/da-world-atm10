package com.daworld.ironstar.machine;

import com.daworld.ironstar.Reg;
import com.daworld.ironstar.block.HeatBlock;
import com.daworld.ironstar.block.RigShell;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** The big machines a Field Controller can raise. Their size, parts and shapes come from rigs.json, which gen.py writes together with the models. */
public enum Rig implements StringRepresentable, Plan {
    NONE, CORE_DRILL, PUMPJACK;
    public static final int CELLS = 150;
    public int wide, deep, tall, first;
    private final Map<String, Integer> needs = new LinkedHashMap<>();
    /** cell to tank */
    public final Map<Integer, Integer> ports = new HashMap<>();
    private VoxelShape[][] shapes = new VoxelShape[0][];
    static {
        try (var in = new InputStreamReader(Objects.requireNonNull(Rig.class.getResourceAsStream("/rigs.json")), StandardCharsets.UTF_8)) {
            JsonObject all = JsonParser.parseReader(in).getAsJsonObject();
            for (Rig r : values()) {
                if (r == NONE) continue; JsonObject o = all.getAsJsonObject(r.getSerializedName()); r.wide = o.get("wide").getAsInt(); r.deep = o.get("deep").getAsInt(); r.tall = o.get("tall").getAsInt(); r.first = o.get("first").getAsInt();
                o.getAsJsonObject("parts").entrySet().forEach(e -> r.needs.put(e.getKey(), e.getValue().getAsInt())); o.getAsJsonObject("ports").entrySet().forEach(e -> r.ports.put(Integer.parseInt(e.getKey()), e.getValue().getAsInt()));
                r.shapes = new VoxelShape[r.cells()][4]; for (var e : o.getAsJsonObject("shapes").entrySet()) for (int f = 0; f < 4; f++) r.shapes[Integer.parseInt(e.getKey())][f] = shape(e.getValue().getAsJsonArray(), f);
            }
        } catch (java.io.IOException e) { throw new java.io.UncheckedIOException(e); }
    }
    private static VoxelShape shape(JsonArray boxes, int turns) {
        VoxelShape v = Shapes.empty();
        for (var b : boxes) { double[] a = new double[6]; for (int k = 0; k < 6; k++) a[k] = b.getAsJsonArray().get(k).getAsDouble(); for (int t = 0; t < turns; t++) a = new double[]{16 - a[5], a[1], a[0], 16 - a[2], a[4], a[3]}; v = Shapes.or(v, Block.box(a[0], a[1], a[2], a[3], a[4], a[5])); }
        return v.optimize();
    }
    @Override public String id() { return getSerializedName(); }
    @Override public int core() { return 1; }
    @Override public int[] size() { return new int[]{wide, deep, tall}; }
    @Override public BlockState coreState(Direction f) { return Reg.CONTROLLER.get().defaultBlockState().setValue(HeatBlock.FACING, f).setValue(com.daworld.ironstar.block.RigBlock.RIG, this); }
    @Override public String getSerializedName() { return name().toLowerCase(Locale.ROOT); }
    public int cells() { return wide * deep * tall; }
    /** whether anything stands in this cell; the moving parts need theirs to be empty */
    public boolean solid(int n) { return shapes[n][0] != null; }
    public VoxelShape shape(int n, Direction f) { VoxelShape[] s = n < shapes.length ? shapes[n] : null; return s == null || s[0] == null ? Shapes.block() : s[(f.get2DDataValue() + 2) % 4]; }
    /** seen from the front: across, then back, then up. Cell 1 is the controller itself */
    public BlockPos cell(BlockPos front, Direction f, int n) { return front.relative(f.getClockWise(), n % wide - 1).relative(f.getOpposite(), n / wide % deep).above(n / (wide * deep)); }
    public BlockPos front(BlockPos at, Direction f, int n) { return at.below(n / (wide * deep)).relative(f, n / wide % deep).relative(f.getClockWise(), 1 - n % wide); }
    public BlockState shell(Direction f, int n) { return Reg.RIG_SHELL.get().defaultBlockState().setValue(HeatBlock.FACING, f).setValue(RigShell.PART, first + n); }
    public static Rig of(int part) { return part >= PUMPJACK.first ? PUMPJACK : CORE_DRILL; }
    /** what it is built from, besides the controller */
    public List<ItemStack> parts() { List<ItemStack> l = new ArrayList<>(); needs.forEach((k, n) -> l.add(new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(k)), n))); return l; }
}
