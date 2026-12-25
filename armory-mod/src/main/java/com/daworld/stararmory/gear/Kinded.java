package com.daworld.stararmory.gear;

import com.daworld.stararmory.Line;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;

import java.util.List;

/** an item of ours that is drawn from the set's own model: which set, and which model in it */
public interface Kinded {
    Line line();
    String mesh();
    /** what it does, a line at a time, as far as the language file goes */
    static void tips(Item i, List<Component> out) { for (int k = 1; k < 5; k++) { String t = i.getDescriptionId() + ".tip" + k; if (!Language.getInstance().has(t)) return; out.add(Component.translatable(t).withColor(0x9AA0BC)); } }
}
