package com.daworld.starwrought.machine;

import com.daworld.starwrought.Config;
import com.daworld.starwrought.Reg;
import com.daworld.starwrought.singularity.Kind;
import com.daworld.starwrought.singularity.SingularityItem;
import com.daworld.starwrought.singularity.Worth;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

import java.util.Arrays;
import java.util.List;

/**
 * Singularity Press: takes in blocks, liquids, power, what grows and souls, and counts points for each. With enough of them, the kind that has 51% of it all decides the singularity.
 * It takes in only so much each tick, whatever feeds it; finished singularities go in at once, so five of one step become one of the next right away.
 */
public class PressBE extends MultiBE {
    private static final String GAP = " ..... "; private static final String[] OPEN = {"P     P", GAP, GAP, GAP, GAP, GAP, "P     P"};
    static final String[][] SHAPE = {
            {"FCLNLCF", "CKKKKKC", "LKVWVKL", "CKWKWKC", "LKVWVKL", "CKKKKKC", "FCLCLCF"}, {"P     P", GAP, " .KKK. ", " .KVK. ", " .KKK. ", GAP, "P     P"}, OPEN, OPEN, OPEN,
            {"F     F", " K   K ", "  KWK  ", "  WFW  ", "  KWK  ", " K   K ", "F     F"}, {"X     X", "       ", "       ", "       ", "       ", "       ", "X     X"}};

    /** what a press from before held. Only here so that those which were picked up can still be read; it counts as Matter */
    public record Matter(ResourceLocation result, int amount) {
        public static final Codec<Matter> CODEC = RecordCodecBuilder.create(i -> i.group(ResourceLocation.CODEC.fieldOf("result").forGetter(Matter::result), Codec.INT.fieldOf("amount").forGetter(Matter::amount)).apply(i, Matter::new));
        public static final StreamCodec<RegistryFriendlyByteBuf, Matter> STREAM = StreamCodec.composite(ResourceLocation.STREAM_CODEC, Matter::result, ByteBufCodecs.VAR_INT, Matter::amount, Matter::new);
    }
    /** what a press holds when it's picked up: thousandths of a point of each kind, and how it was set */
    public record Mix(List<Long> in, int step, boolean feed, long owed) {
        public static final Codec<Mix> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.LONG.listOf().fieldOf("in").forGetter(Mix::in), Codec.INT.optionalFieldOf("step", 0).forGetter(Mix::step), Codec.BOOL.optionalFieldOf("feed", false).forGetter(Mix::feed), Codec.LONG.optionalFieldOf("owed", 0L).forGetter(Mix::owed)).apply(i, Mix::new));
        public static final StreamCodec<ByteBuf, Mix> STREAM = StreamCodec.composite(ByteBufCodecs.VAR_LONG.apply(ByteBufCodecs.list()), Mix::in, ByteBufCodecs.VAR_INT, Mix::step, ByteBufCodecs.BOOL, Mix::feed, ByteBufCodecs.VAR_LONG, Mix::owed, Mix::new);
        public Mix { in = List.copyOf(in); }
        public long total() { long n = 0; for (long k : in) n += k; return n / Worth.ONE; }
    }
    public static final int TANK = 1_000_000, STORE = 40_000_000, KEEP = 2_000_000, MORE = 18;
    private final long[] in = new long[Kind.ALL.length];
    private int step; private boolean feed;
    /** what it took in ahead of its speed, in thousandths; it waits until that is worked off */
    private long owed;
    private boolean shownEmpty = true;
    /** work that is not yet a whole tick towards its relic: Speed Runes do more than one in a tick */
    private long part;
    public final FluidTank tank = new FluidTank(TANK) { @Override protected void onContentsChanged() { setChanged(); } };
    /** pipes only fill it */
    private final IFluidHandler filling = new IFluidHandler() {
        @Override public int getTanks() { return 1; }
        @Override public FluidStack getFluidInTank(int t) { return tank.getFluid(); }
        @Override public int getTankCapacity(int t) { return TANK; }
        @Override public boolean isFluidValid(int t, FluidStack f) { return Worth.of(f.getFluid()).exact() > 0; }
        @Override public int fill(FluidStack f, FluidAction a) { return isFluidValid(0, f) ? tank.fill(f, a) : 0; }
        @Override public FluidStack drain(FluidStack f, FluidAction a) { return FluidStack.EMPTY; }
        @Override public FluidStack drain(int n, FluidAction a) { return FluidStack.EMPTY; }
    };
    public PressBE(BlockPos p, BlockState s) { super(Reg.PRESS_BE.get(), p, s, 9, 2, STORE, STORE); }
    @Override protected String[][] shape() { return SHAPE; }
    @Override protected MachineRelic relic() { return MachineRelic.PRESS; }

    public IFluidHandler liquid() { return filling; }
    public long points(Kind k) { return in[k.ordinal()] / Worth.ONE; }
    private long sum() { long n = 0; for (long k : in) n += k; return n; }
    public long points() { return sum() / Worth.ONE; }
    public boolean empty() { return level != null && level.isClientSide ? shownEmpty : sum() == 0; }
    public int step() { return step; }
    public boolean feeds() { return feed; }
    private long need() { return Kind.points(step) * Worth.ONE; }
    /** the kind with enough of what is inside, or null */
    public Kind leads() {
        int best = 0; for (int k = 1; k < in.length; k++) if (in[k] > in[best]) best = k;
        return in[best] > 0 && in[best] * 100. >= sum() * (double) Config.pressShare() ? Kind.ALL[best] : null;
    }
    public void setStep(int n) { step = Math.floorMod(n, Kind.STEPS + 1); setChanged(); }
    public void setFeed(boolean on) { feed = on; setChanged(); }

    @Override protected boolean accepts(int slot, ItemStack s) { return Worth.of(level, s) != null && !(s.getItem() instanceof SingularityItem q && q.kind != null && q.step == Kind.STEPS); }
    @Override protected Status check() { return Status.IDLE; }
    @Override protected int time() { return 20; }
    @Override protected int power() { return 4_000; }
    @Override protected void finish() { }
    @Override public boolean takesFortune() { return false; }
    @Override protected int shownProgress() { return (int) Math.min(1000, sum() * 1000. / need()); }
    /** thousandths of a point a tick, with its runes */
    public long speed() { return Math.max(1, (long) (Config.pressSpeed() * Worth.ONE * Math.pow(1 / .65, runes(Reg.SPEED.get())))); }

    /** how much more a press takes in beside a Timeless Rune: it has no single job that could be finished */
    public static final int HURRY = 10;
    @Override public void serverTick() {
        boolean fast = takeHurry(); everyTick(); if (!built()) { status = Status.NOT_BUILT; light(false); return; }
        long need = need(), sum = sum(); Kind won = sum >= need ? leads() : null;
        if (won != null) {
            ItemStack out = new ItemStack(Reg.KINDS.get(won).get(step).get());
            if (!fits(out)) { status = Status.FULL; light(false); return; }
            put(out, 0, outs); burst(won, step, false); double left = (double) (sum - need) / sum; long rest = sum - need; for (int k = 0; k < in.length; k++) if (k != won.ordinal()) { in[k] = Math.min(rest, (long) (in[k] * left)); rest -= in[k]; } in[won.ordinal()] = rest;      // what is over keeps its mix
            changed(); sum = sum();
        }
        int cost = cost(); boolean working = false; fold(); publish();
        if (owed > 0 || waiting()) {
            if (energy.getEnergyStored() < cost) { status = Status.NO_POWER; light(false); return; }
            long slow = speed(), speed = fast ? slow * HURRY : slow; owed = Math.max(0, owed - speed);
            if (owed == 0) { long most = sum >= need ? Long.MAX_VALUE : need - sum; working = take(speed, most); } else working = true;
            if (working) { energy.add(-cost); changed(); part += slow; long tick = Math.max(1, Config.pressSpeed()) * Worth.ONE; if (part >= tick) { done((int) (part / tick)); part %= tick; } }
        }
        status = working ? Status.WORKING : sum() >= need && leads() == null ? Status.MIXED : Status.IDLE; light(working);
    }
    /** a singularity that is already at the step this press makes, or beyond it: no use pressing it into the same again, so it waits until there are five */
    private boolean done(ItemStack s) { return s.getItem() instanceof SingularityItem q && q.kind != null && q.step >= step; }
    /** five of those become one of the next step, whatever the press is set to */
    private void fold() {
        for (int k = 0; k < ins; k++) {
            if (!done(in(k)) || !(in(k).getItem() instanceof SingularityItem q) || q.step >= Kind.STEPS) continue;
            int have = 0; for (int j = k; j < ins; j++) if (in(j).is(q)) have += in(j).getCount(); if (have < Kind.FACTOR) continue;
            ItemStack out = new ItemStack(Reg.KINDS.get(q.kind).get(q.step + 1).get()); if (!fits(out)) continue;
            int need = Kind.FACTOR; for (int j = k; j < ins && need > 0; j++) if (in(j).is(q)) need -= items.extractItem(j, need, false).getCount(); put(out, 0, outs); burst(q.kind, q.step + 1, true); setChanged(); return;
        }
    }
    private boolean waiting() {
        if (!tank.isEmpty() || feed && energy.getEnergyStored() - KEEP >= Config.fePerPoint()) return true;
        for (int k = 0; k < ins; k++) if (!in(k).isEmpty() && !done(in(k))) return true;
        return false;
    }
    /** one tick's worth: items, liquid and power take turns at going first */
    private boolean take(long speed, long most) {
        long left = Math.min(speed, most), room = most; boolean any = false; int turn = (int) (level.getGameTime() % 3);
        for (int k = 0; k < ins; k++) if (in(k).getItem() instanceof SingularityItem && !done(in(k)) && room > 0) {                       // these are done already and need no pressing
            Worth w = Worth.of(level, in(k)); if (w == null) continue; saw(in(k)); int n = (int) Math.min(in(k).getCount(), up(room, w.exact())); items.extractItem(k, n, false); in[w.kind().ordinal()] += n * w.exact(); room -= n * w.exact(); any = true;
        }
        left = Math.min(left, room);
        for (int q = 0; q < 3 && left > 0; q++) {
            long got = switch ((turn + q) % 3) { case 0 -> solids(left); case 1 -> liquid(left); default -> light(left); };
            if (got > 0) { any = true; left -= got; }
        }
        if (left < 0) owed = -left;
        return any;
    }
    private static long up(long a, long b) { return a / b + (a % b == 0 ? 0 : 1); }
    private long solids(long left) {
        long got = 0;
        for (int k = 0; k < ins && got < left; k++) {
            Worth w = in(k).getItem() instanceof SingularityItem ? null : Worth.of(level, in(k)); if (w == null) continue; saw(in(k));
            int n = (int) Math.min(in(k).getCount(), up(left - got, w.exact())); items.extractItem(k, n, false); in[w.kind().ordinal()] += n * w.exact(); got += n * w.exact();
        }
        return got;
    }
    private long liquid(long left) {
        if (tank.isEmpty()) return 0;
        Worth w = Worth.of(tank.getFluid().getFluid()); long each = w.exact(); if (each <= 0) return 0;
        long n = Math.min(left, tank.getFluidAmount() * each / 1000); if (n <= 0) return 0;
        drops |= 1; tank.drain((int) up(n * 1000, each), IFluidHandler.FluidAction.EXECUTE); in[w.kind().ordinal()] += n; return n;
    }
    private long light(long left) {
        if (!feed) return 0; int fe = Config.fePerPoint(); long n = Math.min(left, (energy.getEnergyStored() - KEEP) * Worth.ONE / fe); if (n <= 0) return 0;
        drops |= 2; energy.add((int) -up(n * fe, Worth.ONE)); in[Kind.LIGHT.ordinal()] += n; return n;
    }
    private void changed() { setChanged(); if (shownEmpty != (sum() == 0)) { shownEmpty = !shownEmpty; level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS); } }
    /** throws away what's inside */
    public void clear() { Arrays.fill(in, 0); owed = 0; changed(); }
    public void put(Kind k, long points) { in[k.ordinal()] += points * Worth.ONE; changed(); }

    /** for the window: parts of 10,000 for each kind, all points, the step, whether it burns power, the tank, and the seconds it still has to work off */
    @Override protected int more(int i) {
        long sum = sum(), t = points(); FluidStack f = tank.getFluid(); int id = f.isEmpty() ? -1 : BuiltInRegistries.FLUID.getId(f.getFluid()), wait = (int) Math.min(Integer.MAX_VALUE, owed / speed() / 20);
        return switch (i) { case 0, 1, 2, 3, 4 -> sum == 0 ? 0 : (int) Math.round(in[i] * 10_000. / sum); case 5, 6, 7, 8 -> (int) (t >>> 16 * (i - 5) & 0xFFFF); case 9 -> step; case 10 -> feed ? 1 : 0;
            case 11 -> tank.getFluidAmount() & 0xFFFF; case 12 -> tank.getFluidAmount() >>> 16; case 13 -> id & 0xFFFF; case 14 -> id >>> 16; case 15 -> wait & 0xFFFF; case 16 -> wait >>> 16; case 17 -> super.more(0); default -> 0; };
    }

    private Mix mix() {
        long[] all = in.clone(); if (!tank.isEmpty()) { Worth w = Worth.of(tank.getFluid().getFluid()); all[w.kind().ordinal()] += tank.getFluidAmount() * w.exact() / 1000; }    // the tank goes along, already counted
        return new Mix(Arrays.stream(all).boxed().toList(), step, feed, owed);
    }
    private void set(Mix m) { for (int k = 0; k < in.length; k++) in[k] = k < m.in.size() ? Math.max(0, m.in.get(k)) : 0; step = Math.floorMod(m.step, Kind.STEPS + 1); feed = m.feed; owed = Math.max(0, m.owed); }
    @Override protected void saveAdditional(CompoundTag t, HolderLookup.Provider r) {
        super.saveAdditional(t, r); t.putLongArray("mix", in); t.putInt("step", step); t.putBoolean("feed", feed); t.putLong("owed", owed); if (!tank.isEmpty()) t.put("tank", tank.writeToNBT(r, new CompoundTag()));
    }
    @Override protected void loadAdditional(CompoundTag t, HolderLookup.Provider r) {
        CompoundTag i = t.getCompound("items");
        if (!t.contains("mix") && i.getInt("Size") == 5) {                                    // from before: one slot in, one out, three runes
            t = t.copy(); i = t.getCompound("items"); for (var e : i.getList("Items", 10)) { CompoundTag s = (CompoundTag) e; int k = s.getInt("Slot"); if (k > 0) s.putInt("Slot", k == 1 ? 9 : k + 9); }
        }
        else if (i.getInt("Size") == 13) { t = t.copy(); for (var e : t.getCompound("items").getList("Items", 10)) { CompoundTag s = (CompoundTag) e; if (s.getInt("Slot") > 9) s.putInt("Slot", s.getInt("Slot") + 1); } }      // from when it was a single block: no place for a relic yet
        super.loadAdditional(t, r); Arrays.fill(in, 0); long[] m = t.getLongArray("mix"); for (int k = 0; k < Math.min(in.length, m.length); k++) in[k] = m[k];
        if (t.contains("matter")) in[0] += t.getInt("amount") * Worth.ONE;
        step = Math.floorMod(t.getInt("step"), Kind.STEPS + 1); feed = t.getBoolean("feed"); owed = t.getLong("owed"); tank.readFromNBT(r, t.getCompound("tank")); shownEmpty = sum() == 0;
        if (t.contains("show")) { show = t.getList("show", 10).stream().map(q -> ItemStack.parseOptional(r, (CompoundTag) q)).filter(q -> !q.isEmpty()).toList(); shownDrops = t.getInt("drops"); }
    }
    @Override protected void applyImplicitComponents(DataComponentInput c) {
        super.applyImplicitComponents(c); Mix m = c.get(Reg.MIX.get()); Matter old = c.get(Reg.MATTER.get()); if (m != null) set(m); if (old != null) in[0] += old.amount * Worth.ONE; shownEmpty = sum() == 0;
    }
    @Override protected void collectImplicitComponents(DataComponentMap.Builder b) { super.collectImplicitComponents(b); Mix m = mix(); if (m.total() > 0 || step != 0 || feed) b.set(Reg.MIX.get(), m); }
    @SuppressWarnings("deprecation") @Override public void removeComponentsFromTag(CompoundTag t) { for (String k : new String[]{"mix", "step", "feed", "owed", "tank", "matter", "amount"}) t.remove(k); }

    // ---- what it looks like at work: nearby players are told what goes in, once per blow of the ram, and when a singularity is done
    /** ticks from one blow of the ram to the next; the part of that at which it hits; when a finished singularity bursts out; and how long all of that takes */
    public static final int BLOW = 60, POP = 14, LAST = 60; public static final float HIT = .7f;
    private static final int LOOKS = 6, FOLD = 64;
    private final java.util.ArrayList<ItemStack> seen = new java.util.ArrayList<>(); private int drops;
    /** what is flying in: items, then 1 for liquid and 2 for power */
    private List<ItemStack> show = List.of(); private int shownDrops;
    private long burstAt = Long.MIN_VALUE; private int burst; private boolean popped = true;

    private void saw(ItemStack s) { if (seen.size() < LOOKS && seen.stream().noneMatch(q -> q.is(s.getItem()))) seen.add(s.copyWithCount(1)); }
    private void publish() {
        if (seen.isEmpty() && drops == 0 || level.getGameTime() % BLOW != 0 && !(show.isEmpty() && shownDrops == 0)) return;
        for (int k = 0; k < ins; k++) if (!in(k).isEmpty() && !done(in(k))) saw(in(k));             // what waits its turn is on its way, too
        show = List.copyOf(seen); shownDrops = drops; seen.clear(); drops = 0; level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }
    private void burst(Kind k, int step, boolean fold) { level.blockEvent(worldPosition, getBlockState().getBlock(), 1, k.ordinal() * 8 + step + (fold ? FOLD : 0)); }
    @Override public boolean triggerEvent(int id, int n) {
        if (id != 1) return super.triggerEvent(id, n);
        if (level.isClientSide && (burstAt == Long.MIN_VALUE || level.getGameTime() - burstAt > LAST || level.getGameTime() < burstAt)) { burst = n; burstAt = level.getGameTime() + (folds() ? 20 : 0); popped = false; }     // one that comes while another is still flying is not shown
        return true;
    }
    public List<ItemStack> show() { return show; }
    public int shownDrops() { return shownDrops; }
    /** ticks since the last blow for a finished singularity began, below 0 while five fly together for it, or a lot if there is none */
    public float burstAge(float pt) { long n = level == null || burstAt == Long.MIN_VALUE ? 10_000 : level.getGameTime() - burstAt; return n < -20 || n > LAST ? 10_000 : n + pt; }
    public Kind burstKind() { return Kind.ALL[Math.min(Kind.ALL.length - 1, (burst & 63) / 8)]; }
    public int burstStep() { return Math.min(Kind.STEPS, burst & 7); }
    public boolean folds() { return (burst & FOLD) != 0; }
    /** how much of the next one is in it, 0 to 1 */
    public float fullness() { return Math.min(1, (float) sum() / need()); }
    /** the kind there is most of, or null */
    public Kind most() { int best = 0; for (int k = 1; k < in.length; k++) if (in[k] > in[best]) best = k; return in[best] > 0 ? Kind.ALL[best] : null; }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) {
        CompoundTag t = super.getUpdateTag(r); var l = new net.minecraft.nbt.ListTag(); for (ItemStack s : show) l.add(s.save(r)); t.put("show", l); t.putInt("drops", shownDrops); return t;
    }
    private void sound(BlockPos c, net.minecraft.sounds.SoundEvent s, float loud, float pitch) { level.playLocalSound(c, s, net.minecraft.sounds.SoundSource.BLOCKS, loud, pitch, false); }
    private void spray(net.minecraft.core.particles.ParticleOptions p, BlockPos c, double y, int n, double out, double up) {
        var r = level.random; for (int i = 0; i < n; i++) { double a = r.nextDouble() * Math.PI * 2, v = out * (.5 + r.nextDouble() * .5); level.addParticle(p, c.getX() + .5 + Math.cos(a) * .5, c.getY() + y, c.getZ() + .5 + Math.sin(a) * .5, Math.cos(a) * v, up * r.nextDouble(), Math.sin(a) * v); }
    }
    @Override public void clientTick() {
        BlockPos c = worldPosition.relative(front().getOpposite(), 3); float b = burstAge(0);
        if (!popped && b >= POP && b < LAST) {
            popped = true; level.addParticle(net.minecraft.core.particles.ParticleTypes.FLASH, c.getX() + .5, c.getY() + 2.8, c.getZ() + .5, 0, 0, 0);
            spray(new net.minecraft.core.particles.DustParticleOptions(net.minecraft.world.phys.Vec3.fromRGB24(burstKind().color).toVector3f(), 2), c, 2.8, 40, 1, 1); spray(net.minecraft.core.particles.ParticleTypes.END_ROD, c, 2.8, 30, .45, .4); spray(net.minecraft.core.particles.ParticleTypes.POOF, c, 2.4, 16, .4, .1);
            sound(c, net.minecraft.sounds.SoundEvents.GENERIC_EXPLODE.value(), .7f, 1.3f); sound(c, net.minecraft.sounds.SoundEvents.RESPAWN_ANCHOR_CHARGE, 1, .6f);
        }
        if (!getBlockState().getValue(MachineBlock.LIT)) return;
        if (b >= LAST && level.getGameTime() % BLOW == (int) (HIT * BLOW)) {
            for (ItemStack s : show) spray(new net.minecraft.core.particles.ItemParticleOption(net.minecraft.core.particles.ParticleTypes.ITEM, s), c, 2.3, 7, .32, .35);
            spray(net.minecraft.core.particles.ParticleTypes.CRIT, c, 2.3, 14, .7, .4); sound(c, net.minecraft.sounds.SoundEvents.ANVIL_LAND, .22f, .5f);
        }
        var r = level.random; double a = r.nextDouble() * Math.PI * 2, q = 1.6 + r.nextDouble() * .8, x = Math.cos(a) * q, z = Math.sin(a) * q;
        level.addParticle(net.minecraft.core.particles.ParticleTypes.REVERSE_PORTAL, c.getX() + .5 + x, c.getY() + 2.9 + (r.nextDouble() - .5) * .6, c.getZ() + .5 + z, -x * .06, 0, -z * .06);
    }
}
