package com.daworld.starhold.client;

import com.daworld.starhold.*;
import com.daworld.starhold.Tier;
import com.daworld.starhold.belt.*;
import com.daworld.starhold.line.*;
import com.daworld.starhold.silo.*;
import com.daworld.starhold.store.*;
import net.minecraft.client.Minecraft;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;

import static com.daworld.starhold.client.DevTour.*;

/** three corners of a workshop, with everything running */
final class Tour {
    static final boolean PACK = "pack".equals(System.getProperty("starhold.showcaseMode"));
    static BlockPos p(int x, int y, int z) { return o.offset(x, y, z); }
    static FluidStack f(String id, int n) { return new FluidStack(BuiltInRegistries.FLUID.get(ResourceLocation.parse(id.contains(":") ? id : "ironstar:" + id)), n); }
    static ItemStack i(String id) { return new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(id))); }
    static void set(ServerLevel l, BlockPos p, Block b) { l.setBlockAndUpdate(p, b.defaultBlockState()); }
    static void face(ServerLevel l, BlockPos p, Block b, Direction d) { l.setBlockAndUpdate(p, b.defaultBlockState().setValue(DrumBlock.FACING, d)); }
    static void drum(ServerLevel l, BlockPos p, Tier t, String id, float full) { face(l, p, Reg.DRUMS.get(t).get(), Direction.SOUTH); if (id != null) ((DrumBE) l.getBlockEntity(p)).tank.fill(f(id, (int) (t.drum * full)), net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE); }
    static void belt(ServerLevel l, BlockPos p, Direction d) { l.setBlockAndUpdate(p, Reg.BELT.get().defaultBlockState().setValue(BeltBlock.FACING, d)); }
    static void fill(ServerLevel l, BlockPos p, String... ids) { Container c = (Container) l.getBlockEntity(p); for (int k = 0; k < 27; k++) { ItemStack s = i(ids[k % ids.length]); s.setCount(2); c.setItem(k, s); } }
    static void stock(ServerPlayer w) {
        ServerLevel l = w.serverLevel(); fill(l, p(20, 0, -4), "minecraft:iron_ingot", "minecraft:gold_ingot", "ironstar:abyssite", "minecraft:copper_ingot", "ironstar:rigsteel_ingot");
        for (int z : new int[]{-4, 2}) fill(l, p(40, 1, z), "minecraft:gold_ingot", "minecraft:copper_block", "minecraft:diamond", "ironstar:rigsteel_block", "minecraft:emerald", "minecraft:gold_block", "ironstar:abyssite", "minecraft:redstone_block", "minecraft:diamond_block");
    }
    static void dock(ServerLevel l, int x, int y, int z) { set(l, p(x, y, z), Reg.PIPE.get()); PipeBlock.refresh(l, p(x, y, z)); ((PipeBE) l.getBlockEntity(p(x, y, z))).chip.setStackInSlot(0, new ItemStack(Reg.CHIPS.get(Tier.RIGSTEEL).get())); }
    static void link(ServerLevel l, BlockPos a, BlockPos b) { ((PipeBE) l.getBlockEntity(a)).link((PipeBE) l.getBlockEntity(b), true); }
    static Head take(ServerLevel l, BlockPos p, Direction d) { PipeBlock.refresh(l, p); PipeBE b = (PipeBE) l.getBlockEntity(p); Head h = b.head(d); if (b.end(d) != PipeBlock.End.HEAD) log("step failed: no head at {} {}", p, d); h.mode = Head.Mode.TAKE; h.changed(); return h; }

    static void plan(Minecraft mc) {
        at(40, () -> server(w -> {
            o = w.blockPosition().atY(-60); ServerLevel l = w.serverLevel(); l.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, l.getServer()); l.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false, l.getServer()); l.setDayTime(3500); l.setWeatherParameters(99999, 0, false, false);
            Block floor = BuiltInRegistries.BLOCK.get(ResourceLocation.parse("ironstar:tarcrete")); for (int x = -4; x < 64; x++) for (int z = -8; z < 9; z++) l.setBlock(p(x, -1, z), floor.defaultBlockState(), 2);
            stores(l); lines(l); belts(l); silos(l);
        }));
        if (PACK && Boolean.getBoolean("starhold.quick")) { PackCheck.plan(mc); at(20, () -> { log("DONE"); mc.stop(); }); return; }
        at(20, () -> { mc.options.hideGui = true; mc.options.fov().set(60); stand(5.5, 2.2, 5.5, 180, 14); }); at(50, () -> shot("drums"));
        // the silos go up while the camera is on them, then stand full
        at(1, () -> stand(29, 8, 66, 180, 2)); at(1, () -> server(w -> { for (int k = 0; k < 4; k++) ((SiloBE) w.serverLevel().getBlockEntity(silo(k))).load(w); })); film("rise", 40); at(130, () -> shot("silos_empty"));
        at(1, () -> server(w -> { String[] in = {"crude_oil", "nebula_gas", "tarfire", "duskwater"}; float[] full = {.72f, .55f, .8f, .64f}; for (int k = 0; k < 4; k++) { SiloBE b = (SiloBE) w.serverLevel().getBlockEntity(silo(k)); if (!b.stands()) log("step failed: silo {} does not stand: {}", k, b.why()); if (k == 1) b.kit.setStackInSlot(0, new ItemStack(Reg.KITS.get(Tier.STELLAR).get())); b.tank.fill(f(in[k], (int) (b.tank.getCapacity() * full[k])), net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE); } silodocks(w.serverLevel()); }));
        at(60, () -> shot("silos")); film("silos", 30); String[] name = {"plain", "gas", "hot", "cold"}; for (int k = 0; k < 4; k++) { int x = 8 + 14 * k; String q = name[k]; at(1, () -> stand(x + 7.5, 6.5, 50.5, 154, 0)); at(40, () -> shot("silo_" + q)); }
        at(1, () -> stand(29, 12, 10, 0, 12)); at(30, () -> shot("silo_top")); at(1, () -> server(w -> w.serverLevel().setDayTime(18000))); at(1, () -> stand(29, 8, 66, 180, 2)); at(60, () -> shot("silos_night")); at(1, () -> server(w -> w.serverLevel().setDayTime(3500)));
        at(1, () -> { mc.options.hideGui = false; hold(ItemStack.EMPTY); stand(8.5, .4, 41.5, 180, 20); }); at(10, () -> server(w -> w.openMenu((SiloBE) w.serverLevel().getBlockEntity(silo(0)), silo(0)))); at(20, () -> { window("silo"); shot("silo_window"); mc.player.closeContainer(); });
        at(1, () -> server(w -> { set(w.serverLevel(), p(8, 0, 60), Reg.SILO.get()); SiloBE b = (SiloBE) w.serverLevel().getBlockEntity(p(8, 0, 60)); b.pick(w, Silo.HOT); b.parts.insertItem(0, i("ironstar:nightsteel_plate").copyWithCount(64), false); b.parts.insertItem(0, i("ironstar:heat_exchanger").copyWithCount(4), false); })); at(1, () -> stand(8.5, .4, 62.5, 180, 20)); at(20, () -> server(w -> w.openMenu((SiloBE) w.serverLevel().getBlockEntity(p(8, 0, 60)), p(8, 0, 60)))); at(20, () -> { window("silo2"); shot("silo_plan"); mc.player.closeContainer(); mc.options.hideGui = true; });
        // the five steps of docks and belts next to each other
        at(1, () -> stand(-9.5, 3.4, 5, 180, 36)); at(60, () -> shot("steps")); film("steps", 20);
        if ("silos".equals(System.getProperty("starhold.showcaseMode"))) { at(20, () -> { log("DONE"); mc.stop(); }); return; }
        at(1, () -> stand(1.5, 1.2, .8, 180, 2)); at(20, () -> shot("rack")); at(1, () -> stand(10.2, 1.1, 2.2, 205, 14)); at(20, () -> shot("stands"));
        at(1, () -> stand(28, 5, 7.5, 180, 24)); at(5, () -> server(Tour::stock)); at(70, () -> { shot("lines"); log("shuttles in the air {}, highest {}", Glides.count(), String.format("%.1f", Glides.top() - o.getY())); }); at(1, () -> server(Tour::stock)); film("wide", 45);
        at(1, () -> stand(23.6, 1.6, .9, 150, 16)); at(5, () -> server(Tour::stock)); at(60, () -> shot("line_near")); film("line"); at(1, () -> stand(22.8, 1.1, -2.2, 135, 24)); at(3, () -> server(Tour::stock)); at(40, () -> shot("head_near")); film("pipe");
        at(1, () -> stand(47.6, 1.1, 4.6, 205, 26)); at(3, () -> server(Tour::stock)); at(70, () -> shot("box_near")); at(1, () -> server(w -> w.serverLevel().setDayTime(18000))); at(1, () -> stand(28, 3.4, 5.6, 165, 18)); at(3, () -> server(Tour::stock)); at(80, () -> shot("line_night")); film("night"); at(1, () -> server(w -> w.serverLevel().setDayTime(3500)));
        at(1, () -> stand(49, 5.4, 7.5, 180, 32)); at(5, () -> server(Tour::stock)); at(110, () -> server(Tour::stock)); at(20, () -> shot("belts")); at(1, () -> stand(46, 1.8, 1.6, 205, 24)); at(20, () -> shot("belt_near"));
        at(1, () -> { mc.options.hideGui = false; hold(ItemStack.EMPTY); stand(20.6, .6, -2.2, 180, 40); }); at(20, () -> server(w -> open(w, p(21, 0, -4), Direction.WEST))); at(20, () -> { window("head"); shot("head_full"); mouse(cx() - 70, cy() - 95); }); at(10, () -> shot("head_tip"));
        at(1, () -> { press(cx() + 60, cy() - 92); mouse(cx() - 200, cy() + 60); }); at(10, () -> { shot("head_after"); server(w -> log("mode now {}", ((PipeBE) w.serverLevel().getBlockEntity(p(21, 0, -4))).head(Direction.WEST).mode)); mc.player.closeContainer(); }); at(5, () -> stand(32, .6, -2.2, 180, 40)); at(20, () -> server(w -> open(w, p(33, 0, -4), Direction.EAST))); at(20, () -> { window("head2"); shot("head_empty"); mc.player.closeContainer(); });
        at(5, () -> stand(51.5, 1, 5, 180, 40)); at(20, () -> server(w -> { BeltBE b = (BeltBE) w.serverLevel().getBlockEntity(p(51, 0, 2)); w.openMenu(new net.minecraft.world.SimpleMenuProvider((id, inv, q) -> new SorterMenu(id, inv, b), b.getBlockState().getBlock().getName()), b.getBlockPos()); })); at(20, () -> { window("sorter"); shot("sorter"); mc.player.closeContainer(); });
        at(5, () -> server(w -> { w.setGameMode(net.minecraft.world.level.GameType.SURVIVAL); for (int k = 0; k < 36; k++) w.getInventory().setItem(k, ItemStack.EMPTY); var all = Reg.TAB.get().getDisplayItems().stream().toList(); for (int k = 0; k < Math.min(36, all.size()); k++) w.getInventory().setItem(k, all.get(k).copy()); ItemStack d = new ItemStack(Reg.DRUMS.get(Tier.RIGSTEEL).get()); d.set(Reg.CONTENT.get(), net.neoforged.neoforge.fluids.SimpleFluidContent.copyOf(f("crude_oil", 21500))); w.getInventory().setItem(35, d); }));
        at(20, () -> { mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player)); }); at(10, () -> { shot("items"); mc.player.closeContainer(); });
        at(5, () -> server(w -> { w.setGameMode(net.minecraft.world.level.GameType.SURVIVAL); w.getAbilities().flying = false; w.onUpdateAbilities(); w.teleportTo(w.serverLevel(), o.getX() + 41.5, o.getY() + .4, o.getZ() - 3.5, -90, 10); })); int[] n = {0}; double[] x0 = {0}; at(5, () -> x0[0] = mc.player.getX()); at(60, () -> { double far = mc.player.getX() - x0[0]; log("rode {} blocks in 3 s, now {} up", String.format("%.1f", far), String.format("%.2f", mc.player.getY() - o.getY())); if (far < 5) log("step failed: the belt doesn't carry the player"); shot("ride"); log("flights seen {}", Glides.flown); });
        if (PACK) PackCheck.plan(mc);
        at(20, () -> { log("DONE"); mc.stop(); });
    }
    /** pictures, two ticks apart: once round for everything that moves */
    private static void film(String n) { film(n, 24); }
    private static void film(String n, int many) { if (PACK) { at(2 * many, () -> { }); return; } for (int k = 0; k < many; k++) { String f = String.format("film_%s_%02d", n, k); at(2, () -> shot(f)); } }
    static void open(ServerPlayer w, BlockPos p, Direction d) { PipeBE b = (PipeBE) w.serverLevel().getBlockEntity(p); w.openMenu(new net.minecraft.world.SimpleMenuProvider((id, inv, q) -> new HeadMenu(id, inv, b.head(d)), w.serverLevel().getBlockState(p.relative(d)).getBlock().getName()), k -> { k.writeBlockPos(p); k.writeEnum(d); }); }

    static BlockPos silo(int k) { return p(8 + 14 * k, 0, 39); }
    private static void silos(ServerLevel l) {
        Block floor = BuiltInRegistries.BLOCK.get(ResourceLocation.parse("ironstar:tarcrete")); for (int x = -2; x < 60; x++) for (int z = 26; z < 44; z++) l.setBlock(p(x, -1, z), floor.defaultBlockState(), 2);
        for (int k = 0; k < 4; k++) { l.setBlockAndUpdate(silo(k), Reg.SILO.get().defaultBlockState().setValue(SiloBlock.FACING, Direction.SOUTH)); SiloBE b = (SiloBE) l.getBlockEntity(silo(k)); b.kind = Silo.values()[k]; b.tank.setCapacity(b.kind.room(false)); }
        for (Tier t : Tier.values()) { int x = -16 + 3 * t.ordinal(); set(l, p(x, 0, -4), Blocks.CHEST); set(l, p(x, 0, -3), Reg.DOCKS.get(t).get()); PipeBlock.refresh(l, p(x, 0, -3)); for (int z = -1; z < 2; z++) l.setBlockAndUpdate(p(x, 0, z), Reg.BELTS.get(t).get().defaultBlockState().setValue(BeltBlock.FACING, Direction.SOUTH)); }
    }
    /** a drum on each side of the first silo: one fills it, the other is filled */
    private static void silodocks(ServerLevel l) {
        drum(l, p(18, 0, 41), Tier.SINGULARITY, "crude_oil", 1); BlockPos a = p(17, 0, 41), b = p(14, 0, 34); for (BlockPos q : new BlockPos[]{a, b}) { set(l, q, Reg.DOCKS.get(Tier.NIGHTSTEEL).get()); PipeBlock.refresh(l, q); } take(l, a, Direction.EAST); link(l, a, b);
    }
    private static void stores(ServerLevel l) {
        String[] in = {"crude_oil", "seep", "brine", "natural_gas", "crude_oil", "duskwater", "tarfire", "seep", null}; for (int k = 0; k < 9; k++) { BlockPos q = p(k % 3, k / 3, -3); face(l, q, Reg.RACK.get(), Direction.SOUTH); RackBE r = (RackBE) l.getBlockEntity(q); r.put(new ItemStack(Reg.DRUMS.get(Tier.values()[k == 6 ? 2 : k == 5 ? 1 : 0]).get())); if (in[k] != null) r.tank.fill(f(in[k], (int) (r.tank.getCapacity() * (.35f + .08f * k))), net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE); }
        String[] own = {"crude_oil", "natural_gas", "duskwater", "tarfire", "nebula_gas"}; for (Tier t : Tier.values()) drum(l, p(4 + t.ordinal() * 2 - (t.ordinal() > 9 ? 1 : 0), 0, -3), t, own[t.ordinal()], .5f + .1f * t.ordinal());
        String[] s = {"matter", "tidal", "light", "living", "soul", "black_hole"}; for (int k = 0; k < 6; k++) { BlockPos q = p(5 + k + k / 2, 0, 0); set(l, q, Reg.STAND.get()); ((StandBE) l.getBlockEntity(q)).set(i("starwrought:" + s[k] + "_singularity")); }
    }
    private static void lines(ServerLevel l) {
        // row 1: chest to barrel over a wall, and to a chest up on a tower
        set(l, p(20, 0, -4), Blocks.CHEST); fill(l, p(20, 0, -4), "minecraft:iron_ingot"); set(l, p(34, 0, -4), Blocks.BARREL); for (int z = -6; z < -2; z++) for (int y = 0; y < 3; y++) l.setBlock(p(26, y, z), Blocks.STONE_BRICKS.defaultBlockState(), 2); for (int y = 0; y < 3; y++) { set(l, p(30, y, -7), Blocks.STONE_BRICKS); set(l, p(31, y, -7), Blocks.STONE_BRICKS); } set(l, p(31, 3, -7), Blocks.CHEST);
        dock(l, 21, 0, -4); dock(l, 33, 0, -4); dock(l, 30, 3, -7); link(l, p(21, 0, -4), p(33, 0, -4)); link(l, p(21, 0, -4), p(30, 3, -7));
        // row 2: oil out of one drum into two
        drum(l, p(20, 0, -1), Tier.PRESSTEEL, "crude_oil", .9f); drum(l, p(34, 0, -1), Tier.PRESSTEEL, null, 0); drum(l, p(29, 0, 0), Tier.PRESSTEEL, null, 0); dock(l, 21, 0, -1); dock(l, 33, 0, -1); dock(l, 28, 0, 0); link(l, p(21, 0, -1), p(33, 0, -1)); link(l, p(21, 0, -1), p(28, 0, 0));
        // row 3: lava
        drum(l, p(20, 0, 2), Tier.NIGHTSTEEL, "minecraft:lava", .6f); drum(l, p(34, 0, 2), Tier.NIGHTSTEEL, null, 0); dock(l, 21, 0, 2); dock(l, 33, 0, 2); link(l, p(21, 0, 2), p(33, 0, 2));
        Head h = take(l, p(21, 0, -4), Direction.WEST); for (Card c : new Card[]{Card.FILTER, Card.SPEED, Card.SHARE, Card.REDSTONE}) for (int k = 0; k < 4; k++) if (h.cards.insertItem(k, new ItemStack(Reg.CARDS.get(c).get()), false).isEmpty()) break; h.signal = false; String[] fl = {"minecraft:iron_ingot", "minecraft:copper_ingot", "minecraft:gold_ingot", "ironstar:rigsteel_ingot", "ironstar:abyssite"}; for (int k = 0; k < 5; k++) h.filter.setStackInSlot(k, i(fl[k])); h.changed();
        Head g = take(l, p(21, 0, -1), Direction.WEST); g.cards.insertItem(0, new ItemStack(Reg.CARDS.get(Card.SHARE).get()), false); take(l, p(21, 0, 2), Direction.WEST); Head q = ((PipeBE) l.getBlockEntity(p(33, 0, -1))).head(Direction.EAST); q.mode = Head.Mode.GIVE; q.changed();
    }
    private static void belts(ServerLevel l) {
        // over the hill
        set(l, p(40, 1, -4), Blocks.CHEST); set(l, p(40, 0, -4), Blocks.CHEST); set(l, p(39, 0, -4), Blocks.AIR); for (int x = 41; x < 45; x++) belt(l, p(x, 0, -4), Direction.EAST); for (int x = 45; x < 47; x++) belt(l, p(x, x - 44, -4), Direction.EAST); for (int x = 47; x < 52; x++) belt(l, p(x, 2, -4), Direction.EAST); belt(l, p(52, 1, -4), Direction.EAST); for (int x = 53; x < 58; x++) belt(l, p(x, 0, -4), Direction.EAST); set(l, p(58, 0, -4), Blocks.BARREL);
        // a sorter and a splitter
        for (int x = 41; x < 58; x++) if (x != 51 && x != 46) belt(l, p(x, 0, 2), Direction.EAST); l.setBlockAndUpdate(p(51, 0, 2), Reg.SORTER.get().defaultBlockState().setValue(BeltBlock.FACING, Direction.EAST)); l.setBlockAndUpdate(p(46, 0, 2), Reg.SPLITTER.get().defaultBlockState().setValue(BeltBlock.FACING, Direction.EAST));
        for (int d = -1; d < 2; d += 2) { Direction q = d < 0 ? Direction.NORTH : Direction.SOUTH; for (int k = 1; k < 3; k++) { belt(l, p(51, 0, 2 + d * k), q); belt(l, p(46, 0, 2 + d * k), q); } set(l, p(51, 0, 2 + d * 3), Blocks.BARREL); set(l, p(46, 0, 2 + d * 3), Blocks.BARREL); } set(l, p(58, 0, 2), Blocks.BARREL);
        BeltBE s = (BeltBE) l.getBlockEntity(p(51, 0, 2)); s.lists.setStackInSlot(0, i("minecraft:gold_ingot")); s.lists.setStackInSlot(1, i("minecraft:gold_block")); s.lists.setStackInSlot(10, i("minecraft:diamond")); s.lists.setStackInSlot(11, i("minecraft:diamond_block"));
        // chests full of things, and a pipe from each onto its belt
        set(l, p(40, 0, 2), Blocks.AIR); for (int z : new int[]{-4, 2}) { set(l, p(40, 0, z), Reg.PIPE.get()); set(l, p(40, 1, z), Blocks.CHEST); fill(l, p(40, 1, z), "minecraft:iron_block", "minecraft:gold_ingot", "minecraft:copper_block", "minecraft:diamond", "ironstar:rigsteel_block", "minecraft:emerald", "minecraft:gold_block", "ironstar:abyssite", "minecraft:redstone_block"); PipeBlock.refresh(l, p(40, 0, z)); Head h = take(l, p(40, 0, z), Direction.UP); h.cards.insertItem(0, new ItemStack(Reg.CARDS.get(Card.SHARE).get()), false); }
        log("slopes {}", l.getBlockState(p(44, 0, -4)).getValue(BeltBlock.SLOPE));
    }
}
