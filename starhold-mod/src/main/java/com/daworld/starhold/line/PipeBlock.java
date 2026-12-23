package com.daworld.starhold.line;

import com.daworld.starhold.Swap;
import com.daworld.starhold.Reg;
import com.daworld.starhold.Starhold;
import com.daworld.starhold.Tier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.*;
import net.neoforged.neoforge.capabilities.Capabilities;

import java.util.*;

/** A dock for items, liquids, gas and power. It serves every machine it touches, and shuttles fly from it to the docks it is linked to. */
public class PipeBlock extends Block implements EntityBlock {
    public enum End implements StringRepresentable { NONE, HEAD; @Override public String getSerializedName() { return name().toLowerCase(Locale.ROOT); } }
    public static final Map<Direction, EnumProperty<End>> END = new EnumMap<>(Direction.class); static { for (Direction d : Direction.values()) END.put(d, EnumProperty.create(d.getName(), End.class)); }
    private static final VoxelShape PAD = box(1, 0, 1, 15, 3, 15); private static final VoxelShape[] SHAPES = new VoxelShape[64]; public final Tier tier;
    public PipeBlock(Properties p, Tier t) { super(p); tier = t; BlockState s = defaultBlockState(); for (var e : END.values()) s = s.setValue(e, End.NONE); registerDefaultState(s); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { END.values().forEach(b::add); }
    private static VoxelShape arm(Direction d, double w, double from) { double a = 8 - w, b = 8 + w; return switch (d) { case DOWN -> box(a, 0, a, b, from, b); case UP -> box(a, 16 - from, a, b, 16, b); case NORTH -> box(a, a, 0, b, b, from); case SOUTH -> box(a, a, 16 - from, b, b, 16); case WEST -> box(0, a, a, from, b, b); case EAST -> box(16 - from, a, a, 16, b, b); }; }
    @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
        int k = 0; for (Direction d : Direction.values()) k = k * 2 + s.getValue(END.get(d)).ordinal(); if (SHAPES[k] != null) return SHAPES[k]; VoxelShape v = PAD;
        for (Direction d : Direction.values()) { End e = s.getValue(END.get(d)); if (e == End.HEAD) v = Shapes.or(v, arm(d, 7, 3)); } return SHAPES[k] = v.optimize();
    }
    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new PipeBE(p, s); }
    /** only pipes at a machine have anything to do */
    @SuppressWarnings("unchecked") @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l, BlockState s, BlockEntityType<T> t) { return l.isClientSide || END.values().stream().noneMatch(e -> s.getValue(e) == End.HEAD) ? null : (BlockEntityTicker<T>) (BlockEntityTicker<PipeBE>) PipeBE::serverTick; }

    /** looks at all six sides again */
    public static void refresh(Level l, BlockPos p) {
        if (l.isClientSide || !(l.getBlockEntity(p) instanceof PipeBE b)) return; BlockState was = l.getBlockState(p), s = was; if (!(was.getBlock() instanceof PipeBlock)) return;
        for (Direction d : Direction.values()) {
            BlockPos q = p.relative(d); if (!l.isLoaded(q)) continue; End e = !(l.getBlockEntity(q) instanceof PipeBE) && meets(l, q, d.getOpposite()) ? End.HEAD : End.NONE; s = s.setValue(END.get(d), e);
        }
        if (s != was) { l.setBlock(p, s, UPDATE_ALL); b.loosen(); }
    }
    private static boolean meets(Level l, BlockPos q, Direction side) { return l.getCapability(Capabilities.ItemHandler.BLOCK, q, side) != null || l.getCapability(Capabilities.FluidHandler.BLOCK, q, side) != null || l.getCapability(Capabilities.EnergyStorage.BLOCK, q, side) != null; }
    @Override protected void onPlace(BlockState s, Level l, BlockPos p, BlockState was, boolean moved) { super.onPlace(s, l, p, was, moved); if (!was.is(this) && !l.isClientSide) l.scheduleTick(p, this, 1); }
    // not while it is being placed: the game would put the state it began with back into the block entity
    @Override public void setPlacedBy(Level l, BlockPos p, BlockState s, net.minecraft.world.entity.LivingEntity who, ItemStack st) { super.setPlacedBy(l, p, s, who, st); refresh(l, p); }
    @Override protected void tick(BlockState s, ServerLevel l, BlockPos p, RandomSource r) { refresh(l, p); }
    @Override protected void neighborChanged(BlockState s, Level l, BlockPos p, Block b, BlockPos from, boolean moved) { super.neighborChanged(s, l, p, b, from, moved); refresh(l, p); }
    /** some machines grow their outlets without telling anyone */
    @Override protected void randomTick(BlockState s, ServerLevel l, BlockPos p, RandomSource r) { refresh(l, p); }
    @Override protected void onRemove(BlockState s, Level l, BlockPos p, BlockState now, boolean moved) { if (!s.is(now.getBlock()) && !l.isClientSide && l.getBlockEntity(p) instanceof PipeBE b) { b.loosen(); if (!Swap.now) { b.unlink(); b.drop(); } } super.onRemove(s, l, p, now, moved); }

    /** which machine a click on the dock meant: the one nearest to where it was hit; null when there is none */
    public static Direction aimed(BlockState s, BlockPos p, BlockHitResult h) { Vec3 v = h.getLocation().subtract(Vec3.atCenterOf(p)); return Arrays.stream(Direction.values()).filter(d -> s.getValue(END.get(d)) == End.HEAD).max(Comparator.comparingDouble(d -> v.x * d.getStepX() + v.y * d.getStepY() + v.z * d.getStepZ())).orElse(null); }
    @Override protected ItemInteractionResult useItemOn(ItemStack st, BlockState s, Level l, BlockPos p, Player who, InteractionHand hand, BlockHitResult hit) {
        if (st.getItem() instanceof BlockItem i && i.getBlock() instanceof PipeBlock to) { if (to == this || who.isSecondaryUseActive()) return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION; if (!l.isClientSide) { Swap.with(l, p, to, who, st); if (l.getBlockEntity(p) instanceof PipeBE b) b.loosenAll(); } return ItemInteractionResult.sidedSuccess(l.isClientSide); } Direction d = aimed(s, p, hit);
        if (st.getItem() instanceof ChipItem && l.getBlockEntity(p) instanceof PipeBE b) { if (!l.isClientSide) { ItemStack had = b.chip.getStackInSlot(0); if (ItemStack.isSameItem(had, st)) return ItemInteractionResult.CONSUME; b.chip.setStackInSlot(0, st.copyWithCount(1)); if (!who.hasInfiniteMaterials()) { st.shrink(1); if (!had.isEmpty()) net.neoforged.neoforge.items.ItemHandlerHelper.giveItemToPlayer(who, had.copy()); } who.displayClientMessage(ChipItem.reach(b.reach()), true); } return ItemInteractionResult.sidedSuccess(l.isClientSide); }
        if (!(st.getItem() instanceof Card.CardItem) || d == null || !(l.getBlockEntity(p) instanceof PipeBE b)) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!l.isClientSide) { ItemStack one = st.copyWithCount(1); for (int k = 0; k < 4 && !one.isEmpty(); k++) one = b.head(d).cards.insertItem(k, one, false); if (one.isEmpty()) { if (!who.hasInfiniteMaterials()) st.shrink(1); who.displayClientMessage(Starhold.tr("head.card", st.getItem().getDescription()), true); } else who.displayClientMessage(Starhold.tr("head.card.no"), true); } return ItemInteractionResult.sidedSuccess(l.isClientSide);
    }
    @Override protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos p, Player who, BlockHitResult hit) {
        Direction to = aimed(s, p, hit); if (to == null) { if (!l.isClientSide) who.displayClientMessage(Starhold.tr("dock.alone"), true); return InteractionResult.sidedSuccess(l.isClientSide); }
        if (!l.isClientSide && l.getBlockEntity(p) instanceof PipeBE b) who.openMenu(new SimpleMenuProvider((id, inv, w) -> new HeadMenu(id, inv, b.head(to)), l.getBlockState(p.relative(to)).getBlock().getName()), f -> { f.writeBlockPos(p); f.writeEnum(to); }); return InteractionResult.sidedSuccess(l.isClientSide);
    }
    @Override public void appendHoverText(ItemStack s, Item.TooltipContext c, List<Component> l, TooltipFlag f) { l.add(Starhold.tr("line.rates", tier.items, tier.fluid / 1000, String.format("%,d", tier.power)).withColor(0xF2A33A)); if (!tier.heatproof()) l.add(Starhold.tr("line.hot").withColor(0x93A0AA)); l.add(Starhold.tr("swap.tip").withColor(0x93A0AA)); l.add(Starhold.tr("line.tip").withColor(0x93A0AA)); }
}
