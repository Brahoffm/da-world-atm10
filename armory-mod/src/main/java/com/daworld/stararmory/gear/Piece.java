package com.daworld.stararmory.gear;

import com.daworld.stararmory.*;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.ItemAttributeModifiers;

import java.util.*;

/** One piece of armor or robe. What a whole set does is in Powers; what one piece gives are attributes, so it ends the moment it's taken off. */
public final class Piece extends ArmorItem implements Kinded {
    public final Line line; public final boolean robe; private ItemAttributeModifiers made;
    public Piece(Line l, boolean robe, Holder<ArmorMaterial> m, Type t, Properties p) { super(m, t, l.uses == 0 ? Arms.fit(l, p) : Arms.fit(l, p).durability(t.getDurability(l.uses / (robe ? 70 : 50)))); line = l; this.robe = robe; }
    @Override public Line line() { return line; }
    @Override public String mesh() { return robe ? "robe" : "armor"; }

    /** the set, when all four pieces of one are worn; the black hole set counts armor and robes together */
    public static Line whole(LivingEntity e) {
        Piece one = null;
        for (ArmorItem.Type t : Reg.TYPES) { if (!(e.getItemBySlot(t.getSlot()).getItem() instanceof Piece p)) return null; if (one == null) one = p; else if (p.line != one.line || p.line != Line.OMNI && p.robe != one.robe) return null; }
        return one.line;
    }
    /** the set, when all four pieces are robes */
    public static Line robes(LivingEntity e) { Line l = whole(e); if (l != null) for (ArmorItem.Type t : Reg.TYPES) if (!((Piece) e.getItemBySlot(t.getSlot()).getItem()).robe) return null; return l; }

    @Override public ItemAttributeModifiers getDefaultAttributeModifiers() {
        if (!robe) return super.getDefaultAttributeModifiers(); if (made != null) return made;
        ItemAttributeModifiers b = super.getDefaultAttributeModifiers(); List<Gift> all = gifts(line);
        for (Gift g : all) b = b.withModifierAdded(g.what, new AttributeModifier(StarArmory.rl("robe_" + g.key + "_" + type.getName()), g.much / 4, g.how), EquipmentSlotGroup.bySlot(type.getSlot()));
        return all.isEmpty() ? b : (made = b);
    }
    /** what a whole set of robes adds to the spells of the two spell mods, whichever of them is there */
    public record Gift(String key, Holder<Attribute> what, double much, AttributeModifier.Operation how) { }
    public static List<Gift> gifts(Line l) {
        List<Gift> out = new ArrayList<>(); var add = AttributeModifier.Operation.ADD_VALUE; var share = AttributeModifier.Operation.ADD_MULTIPLIED_BASE;
        gift(out, StarArmory.IRONS, "max_mana", l.mana, add); gift(out, StarArmory.IRONS, "spell_power", l.power, share); gift(out, StarArmory.IRONS, "mana_regen", l.power, share);
        gift(out, StarArmory.ARS, "ars_nouveau.perk.max_mana", l.mana, add); gift(out, StarArmory.ARS, "ars_nouveau.perk.spell_damage", l.sting, add); gift(out, StarArmory.ARS, "ars_nouveau.perk.mana_regen", l.sting * 4, add);
        return out;
    }
    private static void gift(List<Gift> out, String mod, String id, double much, AttributeModifier.Operation how) { BuiltInRegistries.ATTRIBUTE.getHolder(ResourceLocation.fromNamespaceAndPath(mod, id)).ifPresent(h -> out.add(new Gift(mod.substring(0, 4) + "_" + id.substring(id.lastIndexOf('.') + 1), h, much, how))); }

    @Override public void appendHoverText(ItemStack s, TooltipContext c, List<Component> out, TooltipFlag f) {
        for (int k = 0; k < 5; k++) { String t = "stararmory.set." + line.id + (robe ? "_robe" : "") + "." + k; if (Language.getInstance().has(t)) out.add(Component.translatable(t).withColor(k == 0 ? line.color : 0x9AA0BC)); }
    }
}
