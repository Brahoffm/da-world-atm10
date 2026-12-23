package com.daworld.ironstar.block;

import com.daworld.ironstar.world.Ducts;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

/** Wires, pipes and hoses. They hold nothing: what goes in at one end comes out at the others at once, see {@link Ducts}. A Rig Hammer makes an end pull instead of push. */
public class DuctBlock extends Block {
    public enum End implements StringRepresentable { NONE, JOIN, PULL; @Override public String getSerializedName() { return name().toLowerCase(Locale.ROOT); } }
    public static final Map<Direction, EnumProperty<End>> END = new EnumMap<>(Direction.class);
    static { for (Direction d : Direction.values()) END.put(d, EnumProperty.create(d.getName(), End.class)); }
    public final boolean power, bare, strong; public final int flow; private final VoxelShape[] shapes = new VoxelShape[64];
    public DuctBlock(Properties p, boolean power, boolean bare, int flow, double thick) {
        super(p); this.power = power; this.bare = bare; this.flow = flow; strong = !power && flow >= 4000; double a = 8 - thick, b = 8 + thick; BlockState s = defaultBlockState(); for (var e : END.values()) s = s.setValue(e, End.NONE); registerDefaultState(s);
        for (int k = 0; k < 64; k++) { VoxelShape v = box(a, a, a, b, b, b); for (Direction d : Direction.values()) if ((k >> d.ordinal() & 1) == 1) v = Shapes.or(v, box(d == Direction.WEST ? 0 : a, d == Direction.DOWN ? 0 : a, d == Direction.NORTH ? 0 : a, d == Direction.EAST ? 16 : b, d == Direction.UP ? 16 : b, d == Direction.SOUTH ? 16 : b)); shapes[k] = v.optimize(); }
    }
    public boolean kin(BlockState s) { return s.getBlock() instanceof DuctBlock d && d.power == power; }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { END.values().forEach(b::add); }
    @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { int k = 0; for (Direction d : Direction.values()) if (s.getValue(END.get(d)) != End.NONE) k |= 1 << d.ordinal(); return shapes[k]; }
    private End end(BlockState was, LevelAccessor a, BlockPos p, Direction d) {
        BlockPos q = p.relative(d); if (kin(a.getBlockState(q))) return End.JOIN; if (!(a instanceof Level l)) return was.getValue(END.get(d));
        return !Ducts.takes(l, q, d.getOpposite(), power) ? End.NONE : was.getValue(END.get(d)) == End.PULL ? End.PULL : End.JOIN;
    }
    private BlockState look(BlockState s, LevelAccessor l, BlockPos p) { for (Direction d : Direction.values()) s = s.setValue(END.get(d), end(s, l, p, d)); return s; }
    @Override public BlockState getStateForPlacement(BlockPlaceContext c) { return look(defaultBlockState(), c.getLevel(), c.getClickedPos()); }
    @Override protected BlockState updateShape(BlockState s, Direction d, BlockState n, LevelAccessor l, BlockPos p, BlockPos np) { return s.setValue(END.get(d), end(s, l, p, d)); }
    @Override protected void neighborChanged(BlockState s, Level l, BlockPos p, Block b, BlockPos from, boolean moved) { BlockState now = look(s, l, p); if (now != s) l.setBlock(p, now, UPDATE_ALL); }
    @Override protected void onPlace(BlockState s, Level l, BlockPos p, BlockState was, boolean moved) { Ducts.changed(l); if (!l.isClientSide && s.getValue(END.get(Direction.UP)) != null && pulls(s)) l.scheduleTick(p, this, 10); }
    @Override protected void onRemove(BlockState s, Level l, BlockPos p, BlockState now, boolean moved) { Ducts.changed(l); super.onRemove(s, l, p, now, moved); }
    private static boolean pulls(BlockState s) { for (var e : END.values()) if (s.getValue(e) == End.PULL) return true; return false; }
    @Override protected void tick(BlockState s, ServerLevel l, BlockPos p, RandomSource r) {
        if (!pulls(s)) return; for (Direction d : Direction.values()) if (s.getValue(END.get(d)) == End.PULL) Ducts.pull(l, p, d, this); l.scheduleTick(p, this, 10);
    }
    /** which arm a click means: the side it is on, or the arm it hit */
    public static Direction arm(BlockPos p, net.minecraft.world.phys.Vec3 at, Direction face) {
        double x = at.x - p.getX() - .5, y = at.y - p.getY() - .5, z = at.z - p.getZ() - .5, m = Math.max(Math.abs(x), Math.max(Math.abs(y), Math.abs(z))); return m < .24 ? face : Direction.getNearest(x, y, z);
    }
    /** a Rig Hammer on an end */
    public boolean hammer(ServerPlayer pl, BlockState s, BlockPos p, Direction d) {
        End e = s.getValue(END.get(d)); Level l = pl.level(); if (e == End.NONE || kin(l.getBlockState(p.relative(d)))) return false;
        l.setBlock(p, s.setValue(END.get(d), e == End.PULL ? End.JOIN : End.PULL), UPDATE_ALL); if (e != End.PULL) l.scheduleTick(p, this, 10);
        pl.displayClientMessage(net.minecraft.network.chat.Component.translatable(e == End.PULL ? "ironstar.duct.push" : "ironstar.duct.pull").withColor(e == End.PULL ? 0x7CE08A : 0xF2A33A), true); return true;
    }
    /** bare wire bites while it carries power; rubber boots help */
    @Override protected void entityInside(BlockState s, Level l, BlockPos p, Entity e) {
        if (bare && l instanceof ServerLevel sl && e instanceof LivingEntity v && !(v.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.FEET).is(com.daworld.ironstar.Reg4.BITE_PROOF)) && Ducts.live(sl, p) && getShape(s, l, p, CollisionContext.empty()).move(p.getX(), p.getY(), p.getZ()).bounds().inflate(.05).intersects(e.getBoundingBox())) e.hurt(l.damageSources().lightningBolt(), 1);
    }
    @Override protected BlockState rotate(BlockState s, Rotation r) { BlockState o = s; for (Direction d : Direction.Plane.HORIZONTAL) o = o.setValue(END.get(r.rotate(d)), s.getValue(END.get(d))); return o; }
    @Override protected BlockState mirror(BlockState s, Mirror m) { BlockState o = s; for (Direction d : Direction.Plane.HORIZONTAL) o = o.setValue(END.get(m.mirror(d)), s.getValue(END.get(d))); return o; }
}
