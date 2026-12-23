package com.daworld.starhold.belt;

import com.daworld.starhold.Swap;
import com.daworld.starhold.Reg;
import com.daworld.starhold.Starhold;
import com.daworld.starhold.Tier;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;
import net.neoforged.neoforge.items.ItemHandlerHelper;

import java.util.List;
import java.util.Locale;

/** Belts, which climb by themselves where the next one is a step higher or lower, and the two boxes that part the goods. */
public class BeltBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public enum Kind { BELT, SPLITTER, SORTER }
    public enum Slope implements StringRepresentable { FLAT, UP, DOWN; @Override public String getSerializedName() { return name().toLowerCase(Locale.ROOT); } }
    public static final EnumProperty<Slope> SLOPE = EnumProperty.create("slope", Slope.class); private static final VoxelShape FLAT = box(0, 0, 0, 16, 4, 16), BOX = Shapes.or(FLAT, box(1, 4, 1, 15, 15, 15)); private static final VoxelShape[] RAMP = new VoxelShape[4];
    static { for (Direction d : Direction.Plane.HORIZONTAL) { VoxelShape v = Shapes.empty(); for (int k = 0; k < 4; k++) { int a = k * 4, b = a + 4, h = 4 + k * 4; v = Shapes.or(v, switch (d) { case EAST -> box(a, 0, 0, b, h, 16); case WEST -> box(16 - b, 0, 0, 16 - a, h, 16); case SOUTH -> box(0, 0, a, 16, h, b); default -> box(0, 0, 16 - b, 16, h, 16 - a); }); } RAMP[d.get2DDataValue()] = v.optimize(); } }
    public final Tier tier; public final Kind kind;
    public BeltBlock(Properties p, Tier t, Kind k) { super(p); tier = t; kind = k; registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(SLOPE, Slope.FLAT)); }
    @Override protected MapCodec<? extends HorizontalDirectionalBlock> codec() { return simpleCodec(p -> new BeltBlock(p, tier, kind)); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING, SLOPE); }
    @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return kind != Kind.BELT ? BOX : switch (s.getValue(SLOPE)) { case FLAT -> FLAT; case UP -> RAMP[s.getValue(FACING).get2DDataValue()]; case DOWN -> RAMP[s.getValue(FACING).getOpposite().get2DDataValue()]; }; }
    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new BeltBE(p, s); }
    @SuppressWarnings("unchecked") @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l, BlockState s, BlockEntityType<T> t) { return t == Reg.BELT_BE.get() ? (BlockEntityTicker<T>) (BlockEntityTicker<BeltBE>) BeltBE::tick : null; }
    @Override public BlockState getStateForPlacement(BlockPlaceContext c) { return bend(c.getLevel(), c.getClickedPos(), defaultBlockState().setValue(FACING, c.getHorizontalDirection())); }

    private static boolean runs(LevelReader l, BlockPos p, Direction d) { BlockState s = l.getBlockState(p); return s.getBlock() instanceof BeltBlock && s.getValue(FACING) == d; }
    /** up when the belt goes on one block higher, down when it comes from one block higher */
    private BlockState bend(LevelReader l, BlockPos p, BlockState s) {
        if (kind != Kind.BELT) return s; Direction f = s.getValue(FACING); BlockPos to = p.relative(f), from = p.relative(f.getOpposite()); BlockState n = l.getBlockState(to), up = l.getBlockState(to.above());
        if (!(n.getBlock() instanceof BeltBlock) && up.getBlock() instanceof BeltBlock && up.getValue(FACING) != f.getOpposite()) return s.setValue(SLOPE, Slope.UP);
        return s.setValue(SLOPE, !(l.getBlockState(from).getBlock() instanceof BeltBlock) && runs(l, from.above(), f) ? Slope.DOWN : Slope.FLAT);
    }
    /** a belt a step up or down is no neighbour of ours, so it has to be told */
    private static void around(Level l, BlockPos p) { for (Direction d : Direction.Plane.HORIZONTAL) for (int y = -1; y < 2; y++) { BlockPos q = p.relative(d).above(y); BlockState s = l.getBlockState(q); if (s.getBlock() instanceof BeltBlock b) { BlockState n = b.bend(l, q, s); if (n != s) l.setBlock(q, n, UPDATE_ALL); } } }
    public static void turn(Level l, BlockPos p) { BlockState s = l.getBlockState(p); if (s.getBlock() instanceof BeltBlock b) { l.setBlock(p, b.bend(l, p, s.setValue(FACING, s.getValue(FACING).getClockWise())), UPDATE_ALL); around(l, p); } }
    @Override protected void onPlace(BlockState s, Level l, BlockPos p, BlockState was, boolean moved) { super.onPlace(s, l, p, was, moved); if (!l.isClientSide && !was.is(this)) around(l, p); }
    @Override protected void onRemove(BlockState s, Level l, BlockPos p, BlockState now, boolean moved) { if (!s.is(now.getBlock()) && !l.isClientSide) { if (!Swap.now && l.getBlockEntity(p) instanceof BeltBE b) b.drop(); super.onRemove(s, l, p, now, moved); around(l, p); } else super.onRemove(s, l, p, now, moved); }
    @Override protected void neighborChanged(BlockState s, Level l, BlockPos p, Block b, BlockPos from, boolean moved) { super.neighborChanged(s, l, p, b, from, moved); if (!l.isClientSide && l.getBlockEntity(p) instanceof BeltBE e) e.signal(); }

    @Override protected void entityInside(BlockState s, Level l, BlockPos p, Entity e) {
        if (!(l.getBlockEntity(p) instanceof BeltBE b) || kind != Kind.BELT) return;
        if (e instanceof ItemEntity i) { if (!l.isClientSide && i.isAlive() && i.getY() < p.getY() + 1.1) { ItemStack had = i.getItem(), left = b.put(had, .5f, 0, false); if (left.getCount() < had.getCount()) { if (left.isEmpty()) i.discard(); else i.setItem(left); } } return; }
        carry(s, b, e);
    }
    /** the top step of a ramp is as high as the block, so whoever stands there is no longer inside it */
    @Override public void stepOn(Level l, BlockPos p, BlockState s, Entity e) { if (kind == Kind.BELT && !(e instanceof ItemEntity) && e.getY() >= p.getY() + .999 && l.getBlockEntity(p) instanceof BeltBE b) carry(s, b, e); super.stepOn(l, p, s, e); }
    private static final java.util.Map<Entity, Integer> CARRIED = java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());
    private void carry(BlockState s, BeltBE b, Entity e) {
        if (b.stopped || e.isShiftKeyDown() || e instanceof Player w && w.getAbilities().flying) return; Integer t = CARRIED.put(e, e.tickCount); if (t != null && t == e.tickCount) return;     // two belts under one pair of feet push once
        // on the ground friction (0.546) comes after this, so this much every tick settles at the belt's own speed; in the small drops of a ramp there is hardly any
        Direction d = s.getValue(FACING); var v = e.getDeltaMovement(); double on = tier.speed / 20, along = v.x * d.getStepX() + v.z * d.getStepZ(), add = e.onGround() ? on * (1 - .546) / .546 : Math.max(0, on - along); e.setDeltaMovement(v.add(d.getStepX() * add, 0, d.getStepZ() * add));
    }
    @Override protected ItemInteractionResult useItemOn(ItemStack st, BlockState s, Level l, BlockPos p, Player who, InteractionHand hand, BlockHitResult hit) {
        if (st.getItem() instanceof BlockItem i && i.getBlock() instanceof BeltBlock to) { if (to == this || to.kind != kind || who.isSecondaryUseActive()) return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION; if (!l.isClientSide) Swap.with(l, p, to, who, st); return ItemInteractionResult.sidedSuccess(l.isClientSide); } if (kind != Kind.BELT || !(l.getBlockEntity(p) instanceof BeltBE b)) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!l.isClientSide) { ItemStack left = b.put(st, .5f, 0, false); if (!who.hasInfiniteMaterials()) st.setCount(left.getCount()); } return ItemInteractionResult.sidedSuccess(l.isClientSide);
    }
    /** an empty hand takes what lies nearest; a sorter opens its lists */
    @Override protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos p, Player who, BlockHitResult hit) {
        if (!(l.getBlockEntity(p) instanceof BeltBE b)) return InteractionResult.PASS; if (kind == Kind.SORTER) { if (!l.isClientSide) who.openMenu(new SimpleMenuProvider((id, inv, w) -> new SorterMenu(id, inv, b), getName()), p); return InteractionResult.sidedSuccess(l.isClientSide); }
        if (b.load.isEmpty()) return InteractionResult.PASS; if (l.isClientSide) return InteractionResult.SUCCESS; Direction d = s.getValue(FACING); var v = hit.getLocation().subtract(p.getCenter()); double at = v.x * d.getStepX() + v.z * d.getStepZ() + .5; int near = 0;
        for (int k = 1; k < b.load.size(); k++) if (Math.abs(b.load.get(k).at - at) < Math.abs(b.load.get(near).at - at)) near = k; ItemHandlerHelper.giveItemToPlayer(who, b.take(near, 64, false)); return InteractionResult.CONSUME;
    }
    @Override public void appendHoverText(ItemStack s, Item.TooltipContext c, List<Component> l, TooltipFlag f) { if (kind == Kind.BELT) l.add(Starhold.tr("belt.rate", String.format("%,d", Math.min(20, Math.round(tier.speed / BeltBE.GAP)) * tier.bundle)).withColor(0xF2A33A)); if (kind == Kind.BELT) l.add(Starhold.tr("swap.tip").withColor(0x93A0AA)); l.add(Starhold.tr("belt." + kind.name().toLowerCase(Locale.ROOT)).withColor(0x93A0AA)); }
}
