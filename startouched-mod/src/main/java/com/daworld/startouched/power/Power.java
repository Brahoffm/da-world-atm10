package com.daworld.startouched.power;

import com.daworld.startouched.StarTouched;
import com.mojang.serialization.Codec;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.*;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.*;

import java.util.*;

/** What a star brings to a weapon. Each of the five kinds of singularity offers four of them, and the player picks one. Its level is one for each star, a fifth more for each step of its singularity, and one more once the weapon is awakened. The numbers here are the ones in the texts. */
public enum Power implements StringRepresentable {
    COBBLESTONE(0xB4B4BC, Motif.FACET, 5), COAL(0xFF7A30, Motif.RISE, 2, 4), COPPER(0xE87E54, Motif.ZAP, 1, 20), IRON(0xE2E2E6, Motif.FACET, 8), GOLD(0xFFD646, Motif.FALL, 20, 10), REDSTONE(0xF03A2C, Motif.ZAP, 3), LAPIS(0x4A78F0, Motif.RISE, 5),
    QUARTZ(0xF6EEE6, Motif.FACET, 3, 10), DIAMOND(0x5CF0E6, Motif.FACET, 15), EMERALD(0x30E270, Motif.FALL, 1), NETHERITE(0xA0707E, Motif.RISE, 2, 10), STARDUST(0xFFBE54, Motif.FALL, 1), OSMIUM(0x96C4DC, Motif.SWIRL, 1), TIN(0xD0DEEA, Motif.ZAP, .3, 6),
    LEAD(0x8A82C8, Motif.FALL, 15), URANIUM(0x8CE246, Motif.RISE, 5), ZINC(0xB6D6B4, Motif.FALL, 3), ALUMINUM(0xF0C8DC, Motif.RISE, 4), NICKEL(0xDCD4A0, Motif.SWIRL, 4), SILVER(0xD6E6F6, Motif.SWIRL, 6, 3);

    /** the kinds of singularities, and what each has to offer */
    public enum Sort {
        MATTER(COBBLESTONE, IRON, NETHERITE, LEAD), TIDAL(OSMIUM, TIN, ZINC, NICKEL), LIGHT(COPPER, REDSTONE, STARDUST, DIAMOND), LIVING(EMERALD, ALUMINUM, GOLD, QUARTZ), SOUL(COAL, LAPIS, URANIUM, SILVER);
        public static final int STEPS = 5; public final List<Power> powers; Sort(Power... p) { powers = List.of(p); }
        public String id() { return name().toLowerCase(Locale.ROOT); }
        public Item item(int step) { return find(id() + "_singularity" + (step == 0 ? "" : "_" + step)); }
    }
    /** what a singularity can give: the powers to pick from, and its step */
    public record Source(List<Power> powers, int step) { public Power pick(int n) { return powers.get(Math.floorMod(n, powers.size())); } }
    /** how the specks in the weapon's window move */
    public enum Motif { ZAP, RISE, FACET, FALL, SWIRL }
    public static final Codec<Power> CODEC = StringRepresentable.fromEnum(Power::values);
    public final int color; public final Motif motif; private final double[] per;
    Power(int color, Motif motif, double... per) { this.color = color; this.motif = motif; this.per = per; }
    @Override public String getSerializedName() { return name().toLowerCase(Locale.ROOT); }
    /** the k-th number of this power at that level, as the texts show it */
    public double at(double level, int k) { return switch (this) { case EMERALD -> Math.floor(level + 1e-6); case STARDUST -> Math.max(3, Math.round(10 - level)); case OSMIUM -> 2 + level; case LEAD -> Math.min(90, per[0] * level); case COPPER -> k == 0 ? Math.floor(level + 1e-6) : per[1]; default -> per[k] * level; }; }
    /** the same as a share: 15 percent is .15 */
    public double share(double level, int k) { return at(level, k) / 100 * StarTouched.strength(); }
    public MutableComponent title() { return StarTouched.tr("power." + getSerializedName()).withColor(color); }
    public MutableComponent text(double level) { Object[] a = new Object[per.length]; for (int k = 0; k < a.length; k++) a[k] = num(at(level, k)); return StarTouched.tr("power." + getSerializedName() + ".tip", a); }
    /** the same, about the kind of weapon it is on */
    public MutableComponent text(double level, boolean far) { return this != TIN ? text(level) : StarTouched.tr(far ? "power.tin.far" : "power.tin.near", num(at(level, far ? 1 : 0))); }
    private static String num(double v) { return Math.abs(v - Math.rint(v)) < 1e-6 ? String.valueOf((int) Math.rint(v)) : String.format(Locale.ROOT, "%.1f", v); }
    private static Item find(String n) { return BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("starwrought", n)); }
    public Sort sort() { for (Sort s : Sort.values()) if (s.powers.contains(this)) return s; throw new IllegalStateException(name()); }
    /** the plain singularity that offers it */
    public Item singularity() { return sort().item(0); }
    /** the singularities from before had one power each; those that are left still give it */
    public Item old() { return find(getSerializedName() + "_singularity"); }

    private static final Map<Item, Source> OF = new IdentityHashMap<>();
    /** what a singularity can give, or null */
    public static synchronized Source of(ItemStack s) {
        if (OF.isEmpty()) { for (Power p : values()) OF.put(p.old(), new Source(List.of(p), 0)); for (Sort k : Sort.values()) for (int n = 0; n <= Sort.STEPS; n++) OF.put(k.item(n), new Source(k.powers, n)); OF.remove(Items.AIR); }
        return endless(s) ? new Source(Sort.values()[turned(s)].powers, Sort.STEPS) : OF.get(s.getItem());
    }
    /** Starwrought's Perfect Singularity: a 5x of the kind it is turned to, and the forge gives it back */
    public static boolean endless(ItemStack s) { return !s.isEmpty() && BuiltInRegistries.ITEM.getKey(s.getItem()).toString().equals("starwrought:perfect_singularity"); }
    private static int turned(ItemStack s) { var t = BuiltInRegistries.DATA_COMPONENT_TYPE.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("starwrought", "turned")); return t != null && s.get(t) instanceof Integer n ? Math.floorMod(n, Sort.values().length) : 0; }
    public static boolean cosmic(ItemStack s) { if (s.isEmpty()) return false; String n = BuiltInRegistries.ITEM.getKey(s.getItem()).toString(); return n.equals("starwrought:black_hole_singularity") || n.equals("starwrought:cosmic_singularity"); }
}
