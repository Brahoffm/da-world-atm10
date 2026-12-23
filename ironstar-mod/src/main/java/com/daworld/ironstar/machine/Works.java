package com.daworld.ironstar.machine;

import com.daworld.ironstar.Reg3;
import com.daworld.ironstar.block.HeatBlock;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** What a Works Controller can raise. Sizes, parts and shapes come from works.json, which gen.py writes together with the models. */
public enum Works implements Plan {
    // power a tick, item inputs, liquids in, liquids out, whether it has a fourth slot (filter or pinch), what it makes
    GAS_SEPARATOR(60, 0, 1, 2, true, Making.Kind.SEPARATOR), FIELD_STILL(80, 1, 3, 2, false, Making.Kind.STILL), GAS_TURBINE(0, 0, 1, 0, false), SURVEY_STATION(0, 0, 0, 0, false), CONTROL_ROOM(0, 0, 0, 0, false), DEPOT(0, 0, 0, 0, false),
    DUSKIUM_SEPARATOR(120, 1, 1, 0, false, Making.Kind.SPIN), ARC_KILN(240, 3, 2, 1, true, Making.Kind.ARC, Making.Kind.KILN), MELT_FORGE(200, 3, 2, 1, false, Making.Kind.MELT), MELT_GENERATOR(0, 0, 1, 0, false),
    ROD_ASSEMBLER(150, 3, 1, 0, false, Making.Kind.RODS), CLASH_GENERATOR(0, 0, 2, 0, false), DUSK_BEACON(0, 0, 0, 0, false), LAUNCH_GATE(0, 0, 1, 0, false), COLD_REACTOR(0, 0, 1, 1, false), LARGE_REACTOR(0, 0, 1, 1, false), GRAND_REACTOR(0, 0, 1, 1, false);

    public final int watts, ins, wets, pours; public final boolean special; public final Making.Kind[] kinds;
    public int wide, deep, tall; public IntegerProperty part;
    private final Map<String, Integer> needs = new LinkedHashMap<>();
    /** cell to what goes in or out there: a, b, power, load, unload */
    public final Map<Integer, String> ports = new LinkedHashMap<>();
    private double[][][] boxes; private VoxelShape[][] shapes;
    Works(int watts, int ins, int wets, int pours, boolean special, Making.Kind... kinds) { this.watts = watts; this.ins = ins; this.wets = wets; this.pours = pours; this.special = special; this.kinds = kinds; }
    public static JsonObject file() { try (var in = new InputStreamReader(Objects.requireNonNull(Works.class.getResourceAsStream("/works.json")), StandardCharsets.UTF_8)) { return JsonParser.parseReader(in).getAsJsonObject(); } catch (java.io.IOException e) { throw new java.io.UncheckedIOException(e); } }
    static {
        JsonObject all = file();
        for (Works w : values()) {
            JsonObject o = all.getAsJsonObject(w.id()); w.wide = o.get("wide").getAsInt(); w.deep = o.get("deep").getAsInt(); w.tall = o.get("tall").getAsInt(); w.part = IntegerProperty.create("part", 0, w.cells() - 1);
            o.getAsJsonObject("parts").entrySet().forEach(e -> w.needs.put(e.getKey(), e.getValue().getAsInt())); o.getAsJsonObject("ports").entrySet().forEach(e -> w.ports.put(Integer.parseInt(e.getKey()), e.getValue().getAsString()));
            w.boxes = new double[w.cells()][][]; w.shapes = new VoxelShape[w.cells()][4];
            for (var e : o.getAsJsonObject("shapes").entrySet()) { JsonArray l = e.getValue().getAsJsonArray(); double[][] b = new double[l.size()][6]; for (int i = 0; i < b.length; i++) for (int k = 0; k < 6; k++) b[i][k] = l.get(i).getAsJsonArray().get(k).getAsDouble(); w.boxes[Integer.parseInt(e.getKey())] = b; }
        }
    }
    @Override public String id() { return name().toLowerCase(Locale.ROOT); }
    /** a Cold Reactor, whatever its size */
    public boolean reactor() { return ordinal() >= COLD_REACTOR.ordinal(); }
    /** the block it is raised from and folds back into */
    public net.minecraft.world.level.block.Block base() { return reactor() ? com.daworld.ironstar.Reg4.REACTOR_CONTROLLER.get() : Reg3.CONTROLLER.get(); }
    public static Works of(String id) { for (Works w : values()) if (w.id().equals(id)) return w; return null; }
    @Override public int cells() { return wide * deep * tall; }
    @Override public int[] size() { return new int[]{wide, deep, tall}; }
    @Override public int core() { return wide / 2; }
    @Override public boolean solid(int n) { return boxes[n] != null; }
    /** worked out when first needed (the shell blocks have dynamicShape for that): all of them in one go at startup is slow, and that burst has made Java crash */
    public synchronized VoxelShape shape(int n, Direction f) {
        if (n >= boxes.length || boxes[n] == null) return Shapes.block(); int t = (f.get2DDataValue() + 2) % 4; if (shapes[n][t] != null) return shapes[n][t];
        VoxelShape v = Shapes.empty(); for (double[] b : boxes[n]) { double[] a = b; for (int k = 0; k < t; k++) a = new double[]{16 - a[5], a[1], a[0], 16 - a[2], a[4], a[3]}; v = Shapes.joinUnoptimized(v, Shapes.box(a[0] / 16, a[1] / 16, a[2] / 16, a[3] / 16, a[4] / 16, a[5] / 16), net.minecraft.world.phys.shapes.BooleanOp.OR); }
        return shapes[n][t] = v.optimize();
    }
    /** seen from the front: across, then back, then up */
    @Override public BlockPos cell(BlockPos front, Direction f, int n) { return front.relative(f.getClockWise(), n % wide - wide / 2).relative(f.getOpposite(), n / wide % deep).above(n / (wide * deep)); }
    public BlockPos front(BlockPos at, Direction f, int n) { return at.below(n / (wide * deep)).relative(f, n / wide % deep).relative(f.getClockWise(), wide / 2 - n % wide); }
    @Override public BlockState shell(Direction f, int n) { return Reg3.SHELL.get(this).get().defaultBlockState().setValue(HeatBlock.FACING, f).setValue(part, n); }
    @Override public BlockState coreState(Direction f) { return Reg3.CORE.get(this).get().defaultBlockState().setValue(HeatBlock.FACING, f); }
    /** what it is built from, besides the controller */
    @Override public List<ItemStack> parts() { List<ItemStack> l = new ArrayList<>(); needs.forEach((k, n) -> l.add(new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(k)), n))); return l; }
}
