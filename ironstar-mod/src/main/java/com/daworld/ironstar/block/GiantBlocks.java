package com.daworld.ironstar.block;

import com.daworld.ironstar.machine.GiantBE;
import com.daworld.ironstar.machine.PlatformBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.level.material.*;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;

import java.util.Locale;

/** What the giants are made of. All of it can be built with by hand too; "fixed" marks the ones a giant put there itself: those drop nothing and can't be broken off while it stands. */
public final class GiantBlocks {
    public static final BooleanProperty FIXED = BooleanProperty.create("fixed");
    public static boolean fixed(BlockState s) { return s.hasProperty(FIXED) && s.getValue(FIXED); }

    public static class Plain extends Block {
        public Plain(Properties p) { super(p); registerDefaultState(defaultBlockState().setValue(FIXED, false)); }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FIXED); }
    }
    public static class Stairs extends StairBlock {
        public Stairs(BlockState base, Properties p) { super(base, p); registerDefaultState(defaultBlockState().setValue(FIXED, false)); }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { super.createBlockStateDefinition(b); b.add(FIXED); }
    }
    public static class Slab extends SlabBlock {
        public Slab(Properties p) { super(p); registerDefaultState(defaultBlockState().setValue(FIXED, false)); }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { super.createBlockStateDefinition(b); b.add(FIXED); }
    }
    public static class Rail extends IronBarsBlock {
        public Rail(Properties p) { super(p); registerDefaultState(defaultBlockState().setValue(FIXED, false)); }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { super.createBlockStateDefinition(b); b.add(FIXED); }
    }
    public static class Rungs extends LadderBlock {
        public Rungs(Properties p) { super(p); registerDefaultState(defaultBlockState().setValue(FIXED, false)); }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { super.createBlockStateDefinition(b); b.add(FIXED); }
        @Override protected boolean canSurvive(BlockState s, LevelReader l, BlockPos p) { return s.getValue(FIXED) || super.canSurvive(s, l, p); }
    }
    /** a block that water can stand in: trusses, crystals and the like */
    public static class Wet extends Plain implements SimpleWaterloggedBlock {
        private final VoxelShape shape;
        public Wet(Properties p, VoxelShape shape) { super(p); this.shape = shape; registerDefaultState(defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, false)); }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { super.createBlockStateDefinition(b); b.add(BlockStateProperties.WATERLOGGED); }
        @Override public BlockState getStateForPlacement(BlockPlaceContext c) { return defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, c.getLevel().getFluidState(c.getClickedPos()).getType() == Fluids.WATER); }
        @Override protected FluidState getFluidState(BlockState s) { return s.getValue(BlockStateProperties.WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(s); }
        @Override protected BlockState updateShape(BlockState s, Direction d, BlockState n, LevelAccessor l, BlockPos p, BlockPos q) { if (s.getValue(BlockStateProperties.WATERLOGGED)) l.scheduleTick(p, Fluids.WATER, Fluids.WATER.getTickDelay(l)); return super.updateShape(s, d, n, l, p, q); }
        @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return shape; }
        @Override protected boolean propagatesSkylightDown(BlockState s, BlockGetter l, BlockPos p) { return !s.getValue(BlockStateProperties.WATERLOGGED); }
        @Override protected float getShadeBrightness(BlockState s, BlockGetter l, BlockPos p) { return 1; }
    }
    /** a pipe or the drill string: it lies along one axis */
    public static class Tube extends Wet {
        private final VoxelShape[] along;
        public Tube(Properties p, double r) { super(p, Shapes.block()); along = new VoxelShape[]{Block.box(0, 8 - r, 8 - r, 16, 8 + r, 8 + r), Block.box(8 - r, 0, 8 - r, 8 + r, 16, 8 + r), Block.box(8 - r, 8 - r, 0, 8 + r, 8 + r, 16)}; registerDefaultState(defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y)); }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { super.createBlockStateDefinition(b); b.add(RotatedPillarBlock.AXIS); }
        @Override public BlockState getStateForPlacement(BlockPlaceContext c) { return super.getStateForPlacement(c).setValue(RotatedPillarBlock.AXIS, c.getClickedFace().getAxis()); }
        @Override protected BlockState rotate(BlockState s, Rotation r) { return RotatedPillarBlock.rotatePillar(s, r); }
        @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return along[s.getValue(RotatedPillarBlock.AXIS).ordinal()]; }
    }
    public static class Casing extends RotatedPillarBlock {
        public Casing(Properties p) { super(p); registerDefaultState(defaultBlockState().setValue(FIXED, false)); }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { super.createBlockStateDefinition(b); b.add(FIXED); }
    }

    /** the six places on the landing where pipes, wires and hoppers go */
    public enum Port implements StringRepresentable { OIL, GAS, BRINE, POWER, FUEL, CARGO; @Override public String getSerializedName() { return name().toLowerCase(Locale.ROOT); } }
    /** a piece of a platform that opens its window; there is no item for it */
    public static class Panel extends Plain {
        public Panel(Properties p) { super(p); }
        @Override protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos p, Player pl, BlockHitResult hit) {
            if (pl instanceof ServerPlayer sp && GiantBE.at(l, p, GiantBE.class) instanceof GiantBE b) sp.openMenu(b, b.getBlockPos()); return InteractionResult.sidedSuccess(l.isClientSide);
        }
        @Override public ItemStack getCloneItemStack(LevelReader l, BlockPos p, BlockState s) { return new ItemStack(this == com.daworld.ironstar.Reg7.PORT.get() || this == com.daworld.ironstar.Reg7.TERMINAL.get() || this == com.daworld.ironstar.Reg7.SOCKET.get() ? com.daworld.ironstar.Reg7.CONTROLLER.get() : this == com.daworld.ironstar.Reg5.PORT.get() || this == com.daworld.ironstar.Reg5.TERMINAL.get() || this == com.daworld.ironstar.Reg5.SOCKET.get() ? com.daworld.ironstar.Reg5.CONTROLLER.get() : com.daworld.ironstar.Reg6.CONTROLLER.get()); }
    }
    public static class PortBlock extends Panel {
        public static final EnumProperty<Port> KIND = EnumProperty.create("kind", Port.class);
        public PortBlock(Properties p) { super(p); registerDefaultState(defaultBlockState().setValue(KIND, Port.OIL)); }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { super.createBlockStateDefinition(b); b.add(KIND); }
        /** by hand: a bucket or tank is filled here (or emptied, at the fuel port), and the cargo port takes parts and drill heads */
        @Override protected net.minecraft.world.ItemInteractionResult useItemOn(ItemStack st, BlockState s, Level l, BlockPos p, Player pl, net.minecraft.world.InteractionHand h, BlockHitResult hit) {
            if (st.isEmpty()) return net.minecraft.world.ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION; Port k = s.getValue(KIND); boolean tank = k != Port.POWER && k != Port.CARGO && net.neoforged.neoforge.fluids.FluidUtil.getFluidHandler(st.copyWithCount(1)).isPresent();
            if (!tank && k != Port.CARGO) return net.minecraft.world.ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION; if (l.isClientSide) return net.minecraft.world.ItemInteractionResult.SUCCESS;
            PlatformBE b = PlatformBE.at(l, p); if (b == null) return net.minecraft.world.ItemInteractionResult.CONSUME;
            if (tank) { b.dip((ServerPlayer) pl, k, h); return net.minecraft.world.ItemInteractionResult.CONSUME; }
            ItemStack left = b.goods.insertItem(0, st, false); if (left.getCount() == st.getCount()) return net.minecraft.world.ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION; if (!pl.hasInfiniteMaterials()) pl.setItemInHand(h, left); l.playSound(null, p, net.minecraft.sounds.SoundEvents.ITEM_PICKUP, net.minecraft.sounds.SoundSource.BLOCKS, .6f, 1); return net.minecraft.world.ItemInteractionResult.CONSUME;
        }
    }
    public static class Terminal extends Panel {
        public Terminal(Properties p) { super(p); registerDefaultState(defaultBlockState().setValue(HeatBlock.FACING, Direction.NORTH)); }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { super.createBlockStateDefinition(b); b.add(HeatBlock.FACING); }
        @Override protected BlockState rotate(BlockState s, Rotation r) { return s.setValue(HeatBlock.FACING, r.rotate(s.getValue(HeatBlock.FACING))); }
    }

    /** the rooms, each an add-on with parts of its own: the stage it needs, the room it stands on, and in {@link PlatformBE} what each does. A circuit in its socket sets it going and is never used up */
    public enum Room implements StringRepresentable {
        PUMP(1), ENGINE(2), SWITCH(2), DRILL(3), WORKSHOP(3), BUNK(2), CONTROL(3); public final int stage; Room(int stage) { this.stage = stage; }
        /** the crew's rooms are stacked: this one is the floor of the next */
        public Room under() { return this == WORKSHOP ? BUNK : this == CONTROL ? WORKSHOP : null; }
        @Override public String getSerializedName() { return name().toLowerCase(Locale.ROOT); }
    }
    /** a room's console: right-click works it, right-click with a circuit or its supply puts that in, sneak and right-click takes the circuit back */
    public static abstract class Console extends Terminal {
        public static final IntegerProperty LEVEL = IntegerProperty.create("level", 0, 4);
        public Console(Properties p) { super(p); }
        protected abstract int room(BlockState s);
        protected abstract GiantBE giant(Level l, BlockPos p);
        protected abstract net.minecraft.world.item.Item supply(int room);
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { super.createBlockStateDefinition(b); b.add(LEVEL); }
        @Override protected net.minecraft.world.ItemInteractionResult useItemOn(ItemStack st, BlockState s, Level l, BlockPos p, Player pl, net.minecraft.world.InteractionHand h, BlockHitResult hit) {
            int r = room(s); if (GiantBE.tier(st) == 0 && !st.is(supply(r))) return net.minecraft.world.ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION; if (pl instanceof ServerPlayer sp && giant(l, p) instanceof GiantBE b) { if (GiantBE.tier(st) > 0) b.swap(sp, r, h); else b.supply(sp, r, st); } return net.minecraft.world.ItemInteractionResult.sidedSuccess(l.isClientSide);
        }
        @Override protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos p, Player pl, BlockHitResult hit) {
            if (pl instanceof ServerPlayer sp && giant(l, p) instanceof GiantBE b) { if (pl.isSecondaryUseActive()) b.swap(sp, room(s), null); else b.act(sp, room(s), p); } return InteractionResult.sidedSuccess(l.isClientSide);
        }
    }
    public static class Socket extends Console {
        public static final EnumProperty<Room> ROOM = EnumProperty.create("room", Room.class);
        public Socket(Properties p) { super(p); registerDefaultState(defaultBlockState().setValue(ROOM, Room.PUMP).setValue(LEVEL, 0)); }
        @Override protected int room(BlockState s) { return s.getValue(ROOM).ordinal(); }
        @Override protected GiantBE giant(Level l, BlockPos p) { return PlatformBE.at(l, p); }
        @Override protected net.minecraft.world.item.Item supply(int r) { return com.daworld.ironstar.Reg5.SUPPLY.get(Room.values()[r]).get(); }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { super.createBlockStateDefinition(b); b.add(ROOM); }
    }

    /** the controller of a giant, which goes up behind it */
    public static class Controller extends Block implements EntityBlock {
        private final java.util.function.BiFunction<BlockPos, BlockState, GiantBE> make;
        public Controller(Properties p, java.util.function.BiFunction<BlockPos, BlockState, GiantBE> make) { super(p); this.make = make; registerDefaultState(defaultBlockState().setValue(HeatBlock.FACING, Direction.NORTH).setValue(HeatBlock.LIT, false)); }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(HeatBlock.FACING, HeatBlock.LIT); }
        @Override public BlockState getStateForPlacement(BlockPlaceContext c) { return defaultBlockState().setValue(HeatBlock.FACING, c.getHorizontalDirection().getOpposite()); }
        @Override protected BlockState rotate(BlockState s, Rotation r) { return s.setValue(HeatBlock.FACING, r.rotate(s.getValue(HeatBlock.FACING))); }
        @Override public net.minecraft.world.level.block.entity.BlockEntity newBlockEntity(BlockPos p, BlockState s) { return make.apply(p, s); }
        @Override public <T extends net.minecraft.world.level.block.entity.BlockEntity> net.minecraft.world.level.block.entity.BlockEntityTicker<T> getTicker(Level l, BlockState s, net.minecraft.world.level.block.entity.BlockEntityType<T> t) { return (lv, p, st, be) -> { if (be instanceof GiantBE b) { if (lv.isClientSide) b.clientTick(); else b.serverTick(); } }; }
        @Override protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos p, Player pl, BlockHitResult hit) { if (pl instanceof ServerPlayer sp && l.getBlockEntity(p) instanceof GiantBE b) sp.openMenu(b, p); return InteractionResult.sidedSuccess(l.isClientSide); }
        /** once anything of it stands it only comes off with a Cutting Torch */
        @Override protected float getDestroyProgress(BlockState s, Player pl, BlockGetter l, BlockPos p) { return l.getBlockEntity(p) instanceof GiantBE b && b.begun() ? 0 : super.getDestroyProgress(s, pl, l, p); }
        @Override public void setPlacedBy(Level l, BlockPos p, BlockState s, net.minecraft.world.entity.LivingEntity by, ItemStack st) { if (!l.isClientSide && by instanceof Player pl && l.getBlockEntity(p) instanceof GiantBE b) b.placed(pl); }
        @Override protected void onRemove(BlockState s, Level l, BlockPos p, BlockState now, boolean moved) { if (!s.is(now.getBlock()) && !l.isClientSide && l.getBlockEntity(p) instanceof GiantBE b) b.gone(); super.onRemove(s, l, p, now, moved); }
        @Override protected boolean hasAnalogOutputSignal(BlockState s) { return true; }
        @Override protected int getAnalogOutputSignal(BlockState s, Level l, BlockPos p) { return l.getBlockEntity(p) instanceof GiantBE b ? Math.max(0, b.fill()) * 15 / 100 : 0; }
    }
}
