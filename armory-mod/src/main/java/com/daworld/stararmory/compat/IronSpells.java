package com.daworld.stararmory.compat;

import com.daworld.stararmory.*;
import com.daworld.stararmory.gear.*;
import io.redspace.ironsspellbooks.api.events.ChangeManaEvent;
import io.redspace.ironsspellbooks.item.SpellBook;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.item.*;
import net.neoforged.neoforge.common.NeoForge;
import top.theillusivec4.curios.api.SlotContext;

import java.util.List;

/** only touched when Iron's Spells is there: our spell books, and no mana spent in the four black hole robes */
public final class IronSpells {
    public static void init() { NeoForge.EVENT_BUS.addListener((ChangeManaEvent e) -> { if (e.getNewMana() < e.getOldMana() && Piece.robes(e.getEntity()) == Line.OMNI) e.setNewMana(e.getOldMana()); }); }
    public static Item book(Line l, Item.Properties p) { return new Book(l, p.stacksTo(1).fireResistant().rarity(l == Line.OMNI ? Rarity.EPIC : Rarity.RARE)); }
    /** worn on the belt it gives half of what a whole set of robes does, to both spell mods */
    public static final class Book extends SpellBook implements Kinded {
        private final Line line;
        Book(Line l, Properties p) { super(l.spells, p); line = l; }
        @Override public Line line() { return line; }
        @Override public String mesh() { return "book"; }
        @Override public com.google.common.collect.Multimap<Holder<Attribute>, AttributeModifier> getAttributeModifiers(SlotContext c, ResourceLocation id, ItemStack s) {
            var m = com.google.common.collect.LinkedHashMultimap.create(super.getAttributeModifiers(c, id, s));
            if ("spellbook".equals(c.identifier())) for (Piece.Gift g : Piece.gifts(line)) m.put(g.what(), new AttributeModifier(id.withSuffix("_" + g.key()), g.much() / 2, g.how())); return m;
        }
        @Override public void appendHoverText(ItemStack s, TooltipContext c, List<Component> out, TooltipFlag f) { super.appendHoverText(s, c, out, f); Kinded.tips(this, out); }
    }
}
