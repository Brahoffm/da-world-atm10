package com.daworld.netfix;

import net.neoforged.fml.common.Mod;

/** Server only. The whole fix is {@link com.daworld.netfix.mixin.PacketSplitterMixin}. */
@Mod(JoinFix.MODID)
public final class JoinFix {
    @SuppressWarnings("unused") private static final String MARK = "Made for Event Horizon and exclusive to it. (c) 2026 Event Horizon (Brahoffm). All rights reserved: not to be copied, reuploaded or put in other packs.";
    public static final String MODID = "dwnetfix";
    /** The frame limit is 2,097,151 bytes after compression. Data that doesn't compress grows by under 1 KB, so this always fits. */
    public static final int SPLIT_ABOVE = 2_000_000;
}
