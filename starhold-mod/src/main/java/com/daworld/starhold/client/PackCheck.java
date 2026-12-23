package com.daworld.starhold.client;

import com.daworld.starhold.*;
import com.daworld.starhold.Tier;
import com.daworld.starhold.line.*;
import com.daworld.starhold.line.PipeBlock;
import com.daworld.starhold.silo.*;
import net.minecraft.client.Minecraft;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.block.*;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;

import java.util.*;

import static com.daworld.starhold.client.DevTour.*;
import static com.daworld.starhold.client.Tour.*;

/** Development only: what can only be seen in the whole modpack. Recipes that clash, where other mods' liquids go, their storage at our docks, and how fast many silos draw. */
final class PackCheck {
    private static final int COLS = 5, ROWS = 4; private static BlockPos mek, drawerF, barrel, drawerI; private static int had, had4, poured;
    static BlockPos spot(int k) { return p(-20 + 14 * (k % COLS), 0, 110 + 14 * (k / COLS)); }
    static SiloBE silo(ServerLevel l, int k) { return (SiloBE) l.getBlockEntity(spot(k)); }
    static void plan(Minecraft mc) {
        at(5, () -> server(PackCheck::clashes)); at(5, () -> server(w -> liquids()));
        at(1, () -> { mc.options.enableVsync().set(false); mc.options.framerateLimit().set(260); mc.options.hideGui = true; stand(8.5, 16, 72, 0, 8); }); at(200, () -> { }); fps(mc, "no silos");
        at(1, () -> server(w -> up(w, 0, 4))); at(300, () -> server(w -> fill(w.serverLevel(), 0, 4))); at(100, () -> { }); fps(mc, "4 silos"); at(1, () -> shot("pack_four"));
        at(1, () -> server(w -> up(w, 4, COLS * ROWS))); at(300, () -> server(w -> fill(w.serverLevel(), 4, COLS * ROWS))); at(100, () -> { }); fps(mc, "20 silos"); at(1, () -> shot("pack_twenty"));
        at(1, () -> server(PackCheck::others)); at(1, () -> stand(-24, 4, 96, 0, 20)); at(60, () -> server(PackCheck::pump)); at(200, () -> shot("pack_others")); at(1, () -> server(PackCheck::outcome));
    }
    private static void fps(Minecraft mc, String n) { int[] sum = {0}; for (int k = 0; k < 6; k++) at(20, () -> sum[0] += mc.getFps()); at(1, () -> log("fps with {}: {}, server tick {} ms", n, sum[0] / 6, String.format("%.1f", mc.getSingleplayerServer().getAverageTickTimeNanos() / 1e6))); }
    private static void up(ServerPlayer w, int a, int b) { w.setGameMode(net.minecraft.world.level.GameType.CREATIVE); w.getAbilities().flying = true; w.onUpdateAbilities(); ServerLevel l = w.serverLevel(); for (int k = a; k < b; k++) { l.setBlockAndUpdate(spot(k), Reg.SILO.get().defaultBlockState().setValue(SiloBlock.FACING, Direction.NORTH)); SiloBE s = silo(l, k); s.pick(w, Silo.values()[k % 4]); s.load(w); } }
    private static void fill(ServerLevel l, int a, int b) { String[] in = {"minecraft:water", "nebula_gas", "minecraft:lava", "duskwater"}; for (int k = a; k < b; k++) { SiloBE s = silo(l, k); if (!s.stands()) log("step failed: silo {} does not stand: {} {}", k, s.phase, s.why()); s.tank.fill(f(in[k % 4], 60_000_000), FluidAction.EXECUTE); } }

    private static void clashes(ServerPlayer p) {
        var m = p.server.getRecipeManager(); int ours = 0, bad = 0;
        for (var h : m.getRecipes()) {
            if (!h.id().getNamespace().equals(Starhold.MODID)) continue; ours++; if (!(h.value() instanceof CraftingRecipe c)) continue; int w = c instanceof ShapedRecipe s ? s.getWidth() : 3, ht = c instanceof ShapedRecipe s ? s.getHeight() : 3;
            List<ItemStack> in = new ArrayList<>(); for (var i : c.getIngredients()) { if (!i.isEmpty() && i.hasNoItems()) log("EMPTY ingredient in {}", h.id()); in.add(i.isEmpty() ? ItemStack.EMPTY : i.getItems().length == 0 ? new ItemStack(Items.BARRIER) : i.getItems()[0].copyWithCount(1)); } while (in.size() < w * ht) in.add(ItemStack.EMPTY);
            for (var q : m.getRecipesFor(RecipeType.CRAFTING, CraftingInput.of(w, ht, in), p.serverLevel())) if (!q.id().equals(h.id())) { bad++; log("CLASH {} with {}", h.id(), q.id()); }
        }
        log("recipes of ours loaded: {}, clashes {}", ours, bad); for (Silo k : Silo.values()) for (ItemStack s : k.parts()) if (s.isEmpty()) log("step failed: {} has a part that does not exist", k);
    }
    private static void liquids() {
        Map<Silo, List<String>> by = new EnumMap<>(Silo.class); int n = 0, none = 0;
        for (var f : BuiltInRegistries.FLUID) { if (!f.isSource(f.defaultFluidState()) || f == net.minecraft.world.level.material.Fluids.EMPTY) continue; n++; FluidStack s = new FluidStack(f, 1000); int fits = 0; for (Silo k : Silo.values()) if (k.takes(s)) { fits++; by.computeIfAbsent(k, q -> new ArrayList<>()).add(BuiltInRegistries.FLUID.getKey(f) + "@" + s.getFluidType().getTemperature(s)); } if (fits != 1) { none++; log("step failed: {} fits {} silos", s, fits); } }
        log("liquids in the pack: {}, without exactly one silo: {}", n, none); by.forEach((k, v) -> log("LIQUIDS {} {}: {}", k, v.size(), String.join(" ", v)));
    }
    private static Block block(String id) { Block b = BuiltInRegistries.BLOCK.get(ResourceLocation.parse(id)); if (b == Blocks.AIR) log("step failed: no block {}", id); return b; }
    private static PipeBE dock(ServerLevel l, BlockPos p) { set(l, p, Reg.DOCKS.get(Tier.NIGHTSTEEL).get()); PipeBlock.refresh(l, p); PipeBE b = (PipeBE) l.getBlockEntity(p); b.chip.setStackInSlot(0, new ItemStack(Reg.CHIPS.get(Tier.STELLAR).get())); return b; }
    /** a dock at the middle of a side of the first silo; far = the other side */
    private static BlockPos side(SiloBE s, boolean far) { int c = 5 * 11 + (far ? 10 : 0); BlockPos in = s.where(c), more = s.where(c + (far ? -1 : 1)); return in.offset(in.subtract(more)); }
    private static Direction toward(BlockPos from, BlockPos to) { return Direction.fromDelta(to.getX() - from.getX(), to.getY() - from.getY(), to.getZ() - from.getZ()); }
    private static void lay(ServerPlayer w, BlockPos p, String id) { var r = ((BlockItem) block(id).asItem()).place(new net.minecraft.world.item.context.BlockPlaceContext(w.serverLevel(), w, net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(block(id)), new net.minecraft.world.phys.BlockHitResult(p.getCenter(), Direction.UP, p, false))); if (!r.consumesAction()) log("step failed: {} not placed: {}", id, r); }
    private static void others(ServerPlayer w) {
        ServerLevel l = w.serverLevel(); SiloBE s = silo(l, 0); had = s.tank.getFluidAmount(); mek = p(-30, 0, 104); drawerF = p(-27, 0, 104); barrel = p(-24, 0, 104); drawerI = p(-21, 0, 104);
        set(l, mek, block("mekanism:ultimate_fluid_tank")); set(l, drawerF, block("functionalstorage:fluid_1")); set(l, barrel, block("sophisticatedstorage:barrel")); set(l, drawerI, block("functionalstorage:oak_1"));
        var t = l.getCapability(Capabilities.FluidHandler.BLOCK, mek, Direction.UP); int n = t == null ? -1 : t.fill(f("minecraft:water", 200_000), FluidAction.EXECUTE); log("Mekanism tank took {} mB", n); var i = l.getCapability(Capabilities.ItemHandler.BLOCK, barrel, Direction.UP); if (i == null) log("step failed: no way into the barrel"); else i.insertItem(0, new ItemStack(Items.IRON_INGOT, 64), false);
        BlockPos in = side(s, false), out = side(s, true); PipeBE di = dock(l, in), dn = dock(l, out), a = dock(l, mek.north()), b = dock(l, drawerF.north()), c = dock(l, barrel.north()), d = dock(l, drawerI.north());
        take(l, mek.north(), Direction.SOUTH); a.link(di, true); take(l, out, toward(out, out.offset(in.subtract(out).getX() > 0 ? 1 : -1, 0, 0))); dn.link(b, true); take(l, barrel.north(), Direction.SOUTH); c.link(d, true);
// other mods' pipes, laid by a player: Pipez pumps out of a silo into a tank, Mekanism's pipe brings something in
        s = silo(l, 4); BlockPos q = spot(4).offset(5, 0, -1), r = spot(4).offset(-5, 0, -1); set(l, q.north(), block("mekanism:ultimate_fluid_tank")); lay(w, q, "pipez:fluid_pipe"); lay(w, r, "mekanism:ultimate_mechanical_pipe"); had4 = s.tank.getFluidAmount();
    }
    /** a moment later, once the pipes have found their neighbours: what a wrench does to Pipez, and water into the other one */
    private static void pump(ServerPlayer w) {
        ServerLevel l = w.serverLevel(); BlockPos q = spot(4).offset(5, 0, -1), r = spot(4).offset(-5, 0, -1); Block b = l.getBlockState(q).getBlock();
        try { b.getClass().getMethod("setExtracting", net.minecraft.world.level.Level.class, BlockPos.class, Direction.class, boolean.class).invoke(b, l, q, Direction.SOUTH, true); } catch (Exception x) { log("step failed: Pipez can't be set to pull: {}", x.toString()); }
        for (Direction d : Direction.values()) { var c = l.getCapability(Capabilities.FluidHandler.BLOCK, r, d); int n = c == null ? 0 : c.fill(f("minecraft:water", 7_000), FluidAction.EXECUTE); if (n > 0) { poured = n; break; } }
    }
    private static void outcome(ServerPlayer w) {
        ServerLevel l = w.serverLevel(); SiloBE s = silo(l, 0); var m = l.getCapability(Capabilities.FluidHandler.BLOCK, mek, Direction.UP); var f = l.getCapability(Capabilities.FluidHandler.BLOCK, drawerF, Direction.UP); var a = l.getCapability(Capabilities.ItemHandler.BLOCK, barrel, Direction.UP); var b = l.getCapability(Capabilities.ItemHandler.BLOCK, drawerI, Direction.UP);
        int left = m == null ? -1 : m.getFluidInTank(0).getAmount(), got = f == null ? -1 : f.getFluidInTank(0).getAmount(), now = s.tank.getFluidAmount(); log("Mekanism tank left with {} mB, drawer got {} mB, silo {} -> {}; all there: {}", left, got, had, now, now + left + got == had + 200_000);
        int i = 0, j = 0; for (int k = 0; a != null && k < a.getSlots(); k++) i += a.getStackInSlot(k).getCount(); for (int k = 0; b != null && k < b.getSlots(); k++) j += b.getStackInSlot(k).getCount(); log("barrel has {} ingots, drawer {}", i, j);
        BlockPos q = spot(4).offset(5, 0, -1); var c = l.getCapability(Capabilities.FluidHandler.BLOCK, q.north(), Direction.UP); int out = c == null ? -1 : c.getFluidInTank(0).getAmount(), now4 = silo(l, 4).tank.getFluidAmount();
        log("Pipez beside a silo {}: pumped {} mB out; Mekanism pipe took {} mB in; silo {} -> {}, all there: {}", l.getBlockState(q), out, poured, had4, now4, now4 + out == had4 + poured);
    }
}
