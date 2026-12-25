package com.daworld.steady.early;

import net.neoforged.neoforgespi.earlywindow.GraphicsBootstrapper;
import org.slf4j.*;

import java.io.*;
import java.nio.file.*;
import java.util.Properties;

/** Runs before the game has a window. Nothing in here may ever stop the game from starting: whatever goes wrong is logged and left. */
public final class Early implements GraphicsBootstrapper {
    static final Logger LOG = LoggerFactory.getLogger("Steady Star");
    @Override public String name() { return "steadystar"; }

    @Override public void bootstrap(String[] args) {
        try {
            if (Boolean.getBoolean("steadystar.off") || !System.getProperty("os.name", "").startsWith("Windows")) return;
            Properties p = settings();
            if (on(p, "window")) { Windows.keepWindow(); LOG.info("Steady Star: Windows no longer gives up on the game while it is busy"); }
            String c = p.getProperty("compiler", "auto").trim();
            if (c.equals("true") || c.equals("auto") && Windows.shaky()) Windows.calmCompiler();
        } catch (Throwable t) { LOG.warn("Steady Star: left alone, because of {}", t.toString()); }
    }
    private static boolean on(Properties p, String k) { return Boolean.parseBoolean(p.getProperty(k, "true").trim()); }

    private static Properties settings() throws IOException {
        Path f = Path.of("config", "steadystar.properties"); Properties p = new Properties();
        if (Files.exists(f)) { try (Reader r = Files.newBufferedReader(f)) { p.load(r); } return p; }
        Files.createDirectories(f.getParent()); Files.writeString(f, """
                # Steady Star, by Event Horizon
                # true: a click while the game is busy loading no longer lets Windows close it
                window=true
                # true: Java's background compiler works on the processor's calm cores. auto: only on Intel's 13th and 14th generation desktop processors. false: never
                compiler=auto
                """); return p;
    }
}
