package com.daworld.stararmory.compat;

import com.daworld.stararmory.*;
import io.redspace.ironsspellbooks.render.SpellBookCurioRenderer;
import top.theillusivec4.curios.api.client.CuriosRendererRegistry;

/** our spell books hang from the belt like any other */
public final class BeltBook {
    public static void register() { for (Line l : Line.values()) CuriosRendererRegistry.register(Reg.ALL.get(l.id + "_book").get(), SpellBookCurioRenderer::new); }
}
