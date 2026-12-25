package com.daworld.stararmory.compat;

import com.daworld.stararmory.Line;
import com.daworld.stararmory.gear.Piece;
import com.hollingsworth.arsnouveau.api.event.SpellCostCalcEvent;
import net.neoforged.neoforge.common.NeoForge;

/** only touched when Ars Nouveau is there: in the four black hole robes its spells cost nothing. Everything else the robes do for it are attributes, in Piece. */
public final class ArsSpells {
    public static void init() {
        NeoForge.EVENT_BUS.addListener(SpellCostCalcEvent.Pre.class, ArsSpells::free); NeoForge.EVENT_BUS.addListener(SpellCostCalcEvent.Post.class, ArsSpells::free);
    }
    private static void free(SpellCostCalcEvent e) { var c = e.context == null ? null : e.context.getUnwrappedCaster(); if (c != null && Piece.robes(c) == Line.OMNI) e.currentCost = 0; }
}
