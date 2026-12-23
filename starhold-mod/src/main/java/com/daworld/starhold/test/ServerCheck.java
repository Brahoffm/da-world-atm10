package com.daworld.starhold.test;

import com.daworld.starhold.*;
import com.daworld.starhold.Tier;
import com.daworld.starhold.belt.*;
import com.daworld.starhold.silo.*;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.*;
import net.minecraft.world.Container;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.fluids.*;

/** Development only, with -Dstarhold.servertest=true: lays things out on a private server for client/JoinTour, and says what the server sees. */
public final class ServerCheck {
    private static final org.slf4j.Logger LOG = com.mojang.logging.LogUtils.getLogger();
    public static final BlockPos SILO = new BlockPos(0, -60, 4), CHEST = new BlockPos(15, -60, 0), CHEST2 = new BlockPos(22, -60, 0), BELT = new BlockPos(15, -60, 8);
    public static void init() {
        if (!Boolean.getBoolean("starhold.servertest")) return;
        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent e) -> e.getDispatcher().register(Commands.literal("shtest").then(Commands.argument("what", StringArgumentType.greedyString()).executes(c -> { try { run(c.getSource().getPlayerOrException(), StringArgumentType.getString(c, "what").split(" ")); } catch (RuntimeException x) { LOG.error("CHECK failed", x); } return 1; }))));
    }
    private static void put(ServerPlayer p, int slot, ItemStack s) { p.getInventory().setItem(slot, s); }
    private static void run(ServerPlayer p, String[] a) {
        ServerLevel l = p.serverLevel();
        switch (a[0]) {
            case "setup" -> {
                p.setGameMode(GameType.SURVIVAL); l.setDayTime(3000); l.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, l.getServer()); p.getInventory().clearContent(); for (BlockPos q : BlockPos.betweenClosed(-14, -61, -14, 30, -61, 14)) l.setBlock(q, Blocks.SMOOTH_STONE.defaultBlockState(), 2);
                put(p, 0, new ItemStack(Reg.SILO.get())); int k = 9; for (ItemStack s : Silo.PLAIN.parts()) for (int n = s.getCount(); n > 0; n -= 64) put(p, k++, s.copyWithCount(Math.min(64, n)));
            }
            case "at" -> p.teleportTo(l, Double.parseDouble(a[1]), Double.parseDouble(a[2]), Double.parseDouble(a[3]), Float.parseFloat(a[4]), Float.parseFloat(a[5]));
            case "drum" -> { ItemStack d = new ItemStack(Reg.DRUMS.get(Tier.SINGULARITY).get()); d.set(Reg.CONTENT.get(), SimpleFluidContent.copyOf(new FluidStack(Fluids.WATER, 8_000_000))); put(p, 0, d); }
            case "docks" -> { for (BlockPos q : new BlockPos[]{CHEST, CHEST2}) l.setBlockAndUpdate(q, Blocks.CHEST.defaultBlockState()); refill(l); put(p, 0, new ItemStack(Reg.PIPE.get(), 2)); put(p, 1, new ItemStack(Reg.KEY.get())); }
            case "refill" -> refill(l);
            case "belts" -> { for (int k = 0; k < 6; k++) l.setBlockAndUpdate(BELT.east(k), Reg.BELT.get().defaultBlockState().setValue(BeltBlock.FACING, Direction.EAST)); l.setBlockAndUpdate(BELT.east(6), Blocks.BARREL.defaultBlockState()); put(p, 2, new ItemStack(Reg.BELTS.get(Tier.NIGHTSTEEL).get())); }
            case "cargo" -> LOG.info("CHECK put on the belt: {}", 32 - ((BeltBE) l.getBlockEntity(BELT)).handler(Direction.WEST).insertItem(0, new ItemStack(Items.DIAMOND, 32), false).getCount());
            default -> { }
        }
        if (a[0].equals("state")) LOG.info("CHECK {} | players {} | {} | chests {} -> {} | barrel {} | belt 3 {} | {} carries {}", a.length > 1 ? a[1] : "", l.players().size(), l.getBlockEntity(SILO) instanceof SiloBE b ? b.kind + " " + b.phase + " " + b.tank.getFluidAmount() + " mB, locked " + !b.tank.lock().isEmpty() + ", parts in place " + java.util.Arrays.stream(b.kind.cells).filter(c -> l.getBlockState(b.where(c)).getBlock() instanceof SiloBlock.Shell).count() + "/" + b.kind.cells.length : "no silo", count(l, CHEST), count(l, CHEST2), count(l, BELT.east(6)), l.getBlockState(BELT.east(2)).getBlock(), p.getGameProfile().getName(), p.getInventory().items.stream().filter(s -> !s.isEmpty()).toList());
    }
    private static void refill(ServerLevel l) { if (l.getBlockEntity(CHEST) instanceof Container c) for (int k = 0; k < 9; k++) c.setItem(k, new ItemStack(Items.IRON_INGOT, 64)); }
    private static int count(ServerLevel l, BlockPos p) { if (!(l.getBlockEntity(p) instanceof Container c)) return -1; int n = 0; for (int k = 0; k < c.getContainerSize(); k++) n += c.getItem(k).getCount(); return n; }
}
