package com.daworld.startouched.power;

import com.daworld.startouched.StarTouched;
import com.mojang.serialization.Codec;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.*;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.*;

import java.util.*;

/** What each singularity brings to a weapon. Its level is how many of it went in, plus one once the weapon is awakened. The numbers here are the ones in the texts. */
public enum Power implements StringRepresentable {
    COBBLESTONE(0xB4B4BC, Motif.FACET, 5), COAL(0xFF7A30, Motif.RISE, 2, 4), COPPER(0xE87E54, Motif.ZAP, 1, 20), IRON(0xE2E2E6, Motif.FACET, 8), GOLD(0xFFD646, Motif.FALL, 20, 10), REDSTONE(0xF03A2C, Motif.ZAP, 3), LAPIS(0x4A78F0, Motif.RISE, 5),
    QUARTZ(0xF6EEE6, Motif.FACET, 3, 10), DIAMOND(0x5CF0E6, Motif.FACET, 15), EMERALD(0x30E270, Motif.FALL, 1), NETHERITE(0xA0707E, Motif.RISE, 2, 10), STARDUST(0xFFBE54, Motif.FALL, 1), OSMIUM(0x96C4DC, Motif.SWIRL, 1), TIN(0xD0DEEA, Motif.ZAP, .3, 6),
    LEAD(0x8A82C8, Motif.FALL, 15), URANIUM(0x8CE246, Motif.RISE, 5), ZINC(0xB6D6B4, Motif.FALL, 3), ALUMINUM(0xF0C8DC, Motif.RISE, 4), NICKEL(0xDCD4A0, Motif.SWIRL, 4), SILVER(0xD6E6F6, Motif.SWIRL, 6, 3);

    /** how the specks in the weapon's window move */
    public enum Motif { ZAP, RISE, FACET, FALL, SWIRL }
    public static final Codec<Power> CODEC = StringRepresentable.fromEnum(Power::values);
    public final int color; public final Motif motif; private final double[] per;
    Power(int color, Motif motif, double... per) { this.color = color; this.motif = motif; this.per = per; }
    @Override public String getSerializedName() { return name().toLowerCase(Locale.ROOT); }
    /** the k-th number of this power at that level, as the texts show it */
    public double at(int level, int k) { return switch (this) { case EMERALD -> level; case STARDUST -> Math.max(3, 10 - level); case OSMIUM -> 2 + level; case LEAD -> Math.min(90, per[0] * level); case COPPER -> k == 0 ? level : per[1]; default -> per[k] * level; }; }
    /** the same as a share: 15 percent is .15 */
    public double share(int level, int k) { return at(level, k) / 100 * StarTouched.strength(); }
    public MutableComponent title() { return StarTouched.tr("power." + getSerializedName()).withColor(color); }
    public MutableComponent text(int level) { Object[] a = new Object[per.length]; for (int k = 0; k < a.length; k++) a[k] = num(at(level, k)); return StarTouched.tr("power." + getSerializedName() + ".tip", a); }
    /** the same, about the kind of weapon it is on */
    public MutableComponent text(int level, boolean far) { return this != TIN ? text(level) : StarTouched.tr(far ? "power.tin.far" : "power.tin.near", num(at(level, far ? 1 : 0))); }
    private static String num(double v) { return v == Math.rint(v) ? String.valueOf((int) v) : String.format(Locale.ROOT, "%.1f", v); }
    public Item singularity() { return BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("starwrought", getSerializedName() + "_singularity")); }

    private static final Map<Item, Power> OF = new IdentityHashMap<>();
    /** the power a singularity holds, or null */
    public static synchronized Power of(ItemStack s) { if (OF.isEmpty()) for (Power p : values()) if (p.singularity() != Items.AIR) OF.put(p.singularity(), p); return OF.get(s.getItem()); }
    public static boolean cosmic(ItemStack s) { return !s.isEmpty() && BuiltInRegistries.ITEM.getKey(s.getItem()).toString().equals("starwrought:cosmic_singularity"); }
}
