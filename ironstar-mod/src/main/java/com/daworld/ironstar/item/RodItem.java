package com.daworld.ironstar.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/** Fuel for a Cold Reactor. Its durability is how many seconds it still runs. */
public class RodItem extends Item {
    /** power a tick, how much cold it makes, how many seconds it lasts */
    public enum Kind {
        STARTER(150, .06f, 2400), DUSK(400, .2f, 3600), TAR(250, .05f, 10800), SALT(100, .1f, 3600), CHIME(300, .15f, 3600), AMBER(200, -.1f, 5400), TIDAL(350, .15f, 28_800), CORE(1200, .5f, 3600), FAULT(1400, .35f, 3600);
        public final int power, lasts; public final float cold;
        Kind(int power, float cold, int lasts) { this.power = power; this.cold = cold; this.lasts = lasts; }
        public String id() { return name().toLowerCase(java.util.Locale.ROOT) + "_rod"; }
    }
    /** what one rod gives where it stands: power, cold, and Duskwater in mB, all for each tick */
    public record Gives(float power, float cold, float water) { }
    public final Kind kind;
    public RodItem(Properties p, Kind k) { super(p); kind = k; }
    public static Kind of(ItemStack s) { return s.getItem() instanceof RodItem r ? r.kind : null; }
    /** a Chime Rod rings one second in five */
    public static boolean ringing(long time) { return time % 100 < 20; }
    /** rod k of a square of n by n; "all" has null where there is none */
    public static Gives at(Kind[] all, int n, int k, boolean ring) {
        Kind me = all[k]; if (me == null) return new Gives(0, 0, 0); float power = me.power, cold = me.cold, water = me == Kind.SALT ? 1 : 0, calm = 1; int x = k % n, z = k / n;
        for (int d = 0; d < 4; d++) {
            int u = x + (d == 0 ? 1 : d == 1 ? -1 : 0), v = z + (d == 2 ? 1 : d == 3 ? -1 : 0); if (u < 0 || v < 0 || u >= n || v >= n || all[u + v * n] == null) continue;
            switch (all[u + v * n]) { case DUSK -> { if (me == Kind.DUSK) { power += 100; cold += .05f; } if (me == Kind.SALT) water += .5f; } case TAR -> calm *= .85f; case AMBER -> calm *= .7f; default -> { } }
        }
        if (ring) for (int u = 0; u < n; u++) if (all[u + z * n] == Kind.CHIME) { power *= 3; break; } if (ring && me == Kind.FAULT) power *= 2;
        return new Gives(power, cold > 0 ? cold * calm : cold, water);
    }
    @Override public void appendHoverText(ItemStack s, TooltipContext c, List<Component> out, TooltipFlag f) {
        out.add(Component.translatable("ironstar.rod.gives", kind.power, String.format("%.2f", kind.cold)).withColor(0x8FD8F0)); int left = s.getMaxDamage() - s.getDamageValue(); out.add(Component.translatable("ironstar.rod.left", left / 60).withColor(0x9AA7B0));
    }
}
