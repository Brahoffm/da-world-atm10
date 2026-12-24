package com.daworld.starwrought.machine;

import com.daworld.starwrought.Reg;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.common.util.BlockSnapshot;
import net.neoforged.neoforge.event.EventHooks;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A machine made of many blocks. Its shape is text: layers from the ground up, each a list of rows from the front to the back.
 * F frame, C casing (or lamp, vent, hatch), V vent, L lamp, P pillar, G glass, X crystal, S soil, . air, N this controller, space anything.
 * K and W are a casing and a lamp too, but left out of the Sides panel, for machines with more of them than it can show. Which blocks these are depends on the stage: {@link Reg.Tier}.
 */
public abstract class MultiBE extends MachineBE {
    public record Part(BlockPos pos, char what, Reg.Tier set) {
        public boolean fits(BlockState s) {
            return switch (what) {
                case 'F' -> s.is(set.frame().get()); case 'C', 'L', 'K', 'W' -> s.is(set.casings()); case 'V' -> s.is(set.vent().get()); case 'P' -> s.is(set.pillar().get()); case 'G' -> s.is(set.glass().get());
                case 'X' -> s.is(set.crystal().get()); case 'S' -> s.is(BlockTags.DIRT) || s.is(Blocks.FARMLAND); case '.' -> s.isAir(); default -> true;
            };
        }
        public Block block() {
            return switch (what) { case 'F' -> set.frame().get(); case 'C', 'K' -> set.casing().get(); case 'L', 'W' -> set.lamp().get(); case 'V' -> set.vent().get(); case 'P' -> set.pillar().get(); case 'G' -> set.glass().get(); case 'X' -> set.crystal().get(); case 'S' -> Blocks.DIRT; default -> Blocks.AIR; };
        }
    }

    private boolean formed;
    private List<Part> parts;
    /** client: the hologram of missing blocks stays up until this game time */
    public long showUntil;

    protected MultiBE(BlockEntityType<?> t, BlockPos p, BlockState s, int ins, int outs, int cap, int maxIn) { super(t, p, s, ins, outs, cap, maxIn); }
    protected abstract String[][] shape();

    public Direction front() { return getBlockState().getValue(MachineBlock.FACING); }
    @Override public void setBlockState(BlockState s) { if (s.getValue(MachineBlock.FACING) != front()) parts = null; super.setBlockState(s); }
    public List<Part> parts() {
        if (parts != null) return parts;
        List<Part> out = new ArrayList<>();
        String[][] sh = shape(); int mid = sh[0][0].indexOf('N'); Reg.Tier set = Reg.tier(tier());
        Direction back = front().getOpposite(), right = front().getClockWise();
        for (int y = 0; y < sh.length; y++) for (int z = 0; z < sh[y].length; z++) for (int x = 0; x < sh[y][z].length(); x++) {
            char c = sh[y][z].charAt(x);
            if (c != ' ' && c != 'N') out.add(new Part(worldPosition.relative(back, z).relative(right, x - mid).above(y), c, set));
        }
        return parts = out;
    }
    public List<Part> missing() { return parts().stream().filter(q -> level.isLoaded(q.pos) && !q.fits(level.getBlockState(q.pos))).toList(); }

    // ---- its relic
    private long worked;
    protected abstract MachineRelic relic();
    public ItemStack relicItem() { return new ItemStack(Reg.MACHINE_RELICS.get(relic()).get()); }
    public long relicWork() { return Math.max(1, Math.round(relic().work * com.daworld.starwrought.Config.relicTime())); }
    @Override protected void done(int ticks) { worked += ticks; relicDue(); }
    /** a finished relic waits until there is room for it */
    private void relicDue() { if (worked < relicWork()) return; ItemStack s = relicItem(); if (fits(s)) { put(s, 0, outs); worked -= relicWork(); level.playSound(null, worldPosition, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1, .7f); setChanged(); } }
    @Override protected int more(int i) { return i == 0 ? (int) Math.min(1000, worked * 1000 / relicWork()) : 0; }
    @Override protected void saveAdditional(net.minecraft.nbt.CompoundTag t, net.minecraft.core.HolderLookup.Provider r) { super.saveAdditional(t, r); t.putLong("worked", worked); }
    @Override protected void loadAdditional(net.minecraft.nbt.CompoundTag t, net.minecraft.core.HolderLookup.Provider r) { super.loadAdditional(t, r); worked = t.getLong("worked"); }

    @Override protected boolean built() { return formed; }
    @Override protected void everyTick() { if ((level.getGameTime() + worldPosition.asLong()) % 20 == 0) { look(); if (formed) relicDue(); } }
    @Override public void onLoad() { super.onLoad(); if (level != null && level.isClientSide) formed = true; }
    /** checks the shape again; parts in chunks that aren't loaded count as they were */
    public boolean look() {
        boolean now = missing().isEmpty();
        if (level.isClientSide) return now;
        if (now != formed) {
            formed = now; refresh(); link();
            if (now) level.playSound(null, worldPosition, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 0.8f, 1.2f);
        }
        else if (formed) for (Part q : parts()) if (level.isLoaded(q.pos) && level.getBlockEntity(q.pos) instanceof HatchBE h && !h.linkedTo(worldPosition)) h.link(worldPosition);     // swapped in for a casing between two looks
        return formed;
    }
    private void link() { for (Part q : parts()) if (level.isLoaded(q.pos) && level.getBlockEntity(q.pos) instanceof HatchBE h) h.link(formed ? worldPosition : null); }
    /** the places a Rune Hatch can go, in a fixed order; the Sides panel numbers them by it */
    public List<Part> casings() { return parts().stream().filter(q -> q.what == 'C' || q.what == 'L').toList(); }
    public String[][] layout() { return shape(); }
    /** what a cable on one of its hatches finds */
    public net.neoforged.neoforge.energy.IEnergyStorage hatchPower(Port p) { return p.power ? energy : null; }
    /** a hatch on Output, twice a second */
    protected void pushFrom(BlockPos hatch) { for (Direction d : Direction.values()) { BlockPos to = hatch.relative(d); if (!isPart(to)) Port.push(this, level, to, d); } }
    /** a hatch on any setting, every tick */
    protected void hatchTick(BlockPos hatch, Port p) { }
    /** the widest side of its floor, in blocks */
    public int span() { return Math.max(shape()[0].length, shape()[0][0].length()); }
    void unlink() { if (!level.isClientSide) { formed = false; link(); } }
    public boolean isPart(BlockPos p) { return p.equals(worldPosition) || parts().stream().anyMatch(q -> q.what != '.' && q.pos.equals(p)); }

    /** tells the player what is still missing */
    void explain(ServerPlayer p) {
        Map<Block, Integer> need = new LinkedHashMap<>(); int blocked = 0;
        for (Part q : missing()) { if (q.block() == Blocks.AIR || !level.getBlockState(q.pos).canBeReplaced()) blocked++; if (q.block() != Blocks.AIR) need.merge(q.block(), 1, Integer::sum); }
        if (need.isEmpty() && blocked == 0) { p.displayClientMessage(Component.translatable("starwrought.built", getDisplayName()).withStyle(ChatFormatting.GREEN), true); return; }
        MutableComponent list = Component.empty(); boolean first = true;
        for (var e : need.entrySet()) { if (!first) list.append(", "); first = false; list.append(e.getValue() + "x ").append(e.getKey().getName()); }
        if (!need.isEmpty()) p.sendSystemMessage(Component.translatable("starwrought.missing", list).withStyle(ChatFormatting.GOLD));
        if (blocked > 0) p.sendSystemMessage(Component.translatable("starwrought.blocked", blocked).withStyle(ChatFormatting.RED));
        if (!need.isEmpty()) p.sendSystemMessage(Component.translatable("starwrought.build_hint").withStyle(ChatFormatting.GRAY));
    }
    /** places missing parts from the player's inventory. Each one goes through the normal place event, so land claims still count. */
    public void build(ServerPlayer p) {
        ServerLevel l = (ServerLevel) level;
        for (Part q : missing()) {
            if (q.block() == Blocks.AIR || !l.getBlockState(q.pos).canBeReplaced() || !l.mayInteract(p, q.pos) || !p.mayBuild()) continue;
            Block b = q.block(); ItemStack from = ItemStack.EMPTY;
            if (!p.hasInfiniteMaterials()) {
                for (ItemStack s : p.getInventory().items) if (s.is(b.asItem()) || q.what == 'S' && s.is(Blocks.GRASS_BLOCK.asItem())) { from = s; break; }
                if (from.isEmpty()) continue;
                b = Block.byItem(from.getItem());
            }
            BlockState s = b.defaultBlockState();
            if (!l.isUnobstructed(s, q.pos, CollisionContext.empty())) continue;
            BlockSnapshot was = BlockSnapshot.create(l.dimension(), l, q.pos);
            l.setBlock(q.pos, s, Block.UPDATE_ALL);
            if (EventHooks.onBlockPlace(p, was, Direction.UP)) { was.restore(Block.UPDATE_ALL); continue; }
            from.shrink(1);
        }
        l.playSound(null, worldPosition, SoundEvents.COPPER_PLACE, SoundSource.BLOCKS, 1, 1);
        look();
    }
    public void clientTick() { }
}
