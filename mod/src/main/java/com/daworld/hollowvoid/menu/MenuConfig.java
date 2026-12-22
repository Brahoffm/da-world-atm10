package com.daworld.hollowvoid.menu;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

/**
 * What the Da World Menu says, in serverconfig/dwquests-menu.toml (per world), so the rules change
 * without a new jar: edit the file and the menu shows it the next time someone opens it.
 */
public final class MenuConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> RULES;
    public static final ModConfigSpec.ConfigValue<String> PACK_URL, GUIDE_URL;
    public static final ModConfigSpec.IntValue WARMUP_TICKS, COOLDOWN_SECONDS;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.comment("The Da World Menu (; or /dw)").push("menu");
        RULES = b.comment("Server rules, one per line").defineListAllowEmpty("rules", List.of(
                "Be kind. Everyone is here to have fun.",
                "No griefing, stealing or killing other players' pets.",
                "No lag machines. Keep big farms chunk-friendly.",
                "Claim your base with the map (M) so it stays safe.",
                "Ask before building right next to someone."), () -> "", o -> o instanceof String);
        PACK_URL = b.define("pack_url", "https://github.com/Brahoffm/da-world-atm10/releases/latest");
        GUIDE_URL = b.define("guide_url", "https://github.com/Brahoffm/da-world-atm10#readme");
        WARMUP_TICKS = b.comment("Ticks to hold still before travelling").defineInRange("warmup_ticks", 60, 0, 600);
        COOLDOWN_SECONDS = b.comment("Seconds between trips").defineInRange("cooldown_seconds", 30, 0, 3600);
        b.pop();
        SPEC = b.build();
    }

    static <T> T get(ModConfigSpec.ConfigValue<T> v) {
        try { return v.get(); } catch (IllegalStateException notLoaded) { return v.getDefault(); }
    }
}
