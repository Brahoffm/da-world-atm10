package com.daworld.ironstar.item;

import com.daworld.ironstar.Reg3;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/** Duskium and its ore turn to Husk, one by one, while somebody carries them; in a chest, or with a Pressium Canister, they keep. The metal also slows its carrier, and a lot of it dims the light. */
public class DuskItem extends Item {
    /** seconds that a piece lasts, on average */
    public final int lasts; private final boolean cold;
    public DuskItem(Properties p, int lasts, boolean cold) { super(p); this.lasts = lasts; this.cold = cold; }
    @Override public void inventoryTick(ItemStack s, Level l, Entity e, int slot, boolean held) {
        if (l.isClientSide || !(e instanceof Player p) || p.isSpectator() || (p.tickCount + slot) % 20 != 0) return;
        if (cold && !p.hasInfiniteMaterials() && !Suits.sealed(p)) { p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, s.getCount() >= 16 ? 1 : 0, true, false, true)); if (s.getCount() >= 16) p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0, true, false, true)); }
        if (!p.hasInfiniteMaterials() && !p.getInventory().hasAnyMatching(q -> q.is(com.daworld.ironstar.Reg4.CANISTER.get()))) fade(s, p, l.random.nextFloat());
    }
    /** true when one of them went */
    public boolean fade(ItemStack s, Player p, float roll) { if (roll >= (float) s.getCount() / lasts) return false; s.shrink(1); ItemHandlerHelper.giveItemToPlayer(p, new ItemStack(Reg3.HUSK.get())); return true; }
}
