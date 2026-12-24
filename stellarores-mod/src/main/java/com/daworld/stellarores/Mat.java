package com.daworld.stellarores;

import java.util.Locale;

/** Every material, and what there is of it. gen.py reads this list too, so it is the only place to change one. */
public enum Mat {
    // metals: where their ores are (s: stone and deepslate, n: netherrack, e: end stone, b: beltrock), and the pickaxe it takes (0 stone, 1 iron, 2 diamond)
    ALUMINUM(Kind.METAL, "se", 0), IRIDIUM(Kind.METAL, "eb", 2), LEAD(Kind.METAL, "sn", 1), NICKEL(Kind.METAL, "snb", 1), OSMIUM(Kind.METAL, "seb", 1), PLATINUM(Kind.METAL, "eb", 2),
    SILVER(Kind.METAL, "se", 1), TIN(Kind.METAL, "sn", 0), URANIUM(Kind.METAL, "snb", 1), ZINC(Kind.METAL, "se", 0),
    // gems and minerals
    CINNABAR(Kind.GEM, "sn", 1), FLUORITE(Kind.GEM, "se", 1), PERIDOT(Kind.GEM, "se", 1), RUBY(Kind.GEM, "sn", 1), SAPPHIRE(Kind.GEM, "se", 1), SALT(Kind.MINERAL, "s", 0), SULFUR(Kind.MINERAL, "sn", 0),
    // alloys
    BRASS(Kind.ALLOY, "", 0), BRONZE(Kind.ALLOY, "", 0), CONSTANTAN(Kind.ALLOY, "", 0), ELECTRUM(Kind.ALLOY, "", 0), ENDERIUM(Kind.ALLOY, "", 0), INVAR(Kind.ALLOY, "", 0), LUMIUM(Kind.ALLOY, "", 0), SIGNALUM(Kind.ALLOY, "", 0), STEEL(Kind.ALLOY, "", 0),
    // parts of what the game already has
    IRON(Kind.PARTS, "", 0), GOLD(Kind.PARTS, "", 0), COPPER(Kind.PARTS, "", 0), NETHERITE(Kind.PARTS, "", 0), DIAMOND(Kind.DUST, "", 0);

    public enum Kind { METAL, GEM, MINERAL, ALLOY, PARTS, DUST }
    public final Kind kind; public final String rocks; public final int tool;
    Mat(Kind kind, String rocks, int tool) { this.kind = kind; this.rocks = rocks; this.tool = tool; }
    public String id() { return name().toLowerCase(Locale.ROOT); }

    /** the rocks an ore can sit in: the letter used above and how its block's name starts */
    public enum Rock {
        STONE('s', ""), DEEPSLATE('s', "deepslate_"), NETHER('n', "nether_"), END('e', "end_"), BELT('b', "belt_");
        public final char in; public final String prefix;
        Rock(char in, String prefix) { this.in = in; this.prefix = prefix; }
    }
}
