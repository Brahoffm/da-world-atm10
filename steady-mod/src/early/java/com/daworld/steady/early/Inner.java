package com.daworld.steady.early;

import net.neoforged.neoforgespi.ILaunchContext;
import net.neoforged.neoforgespi.locating.*;

import java.nio.file.*;

/** A jar that starts this early is not looked at as a mod, so this hands NeoForge the mod that lies inside. */
public final class Inner implements IModFileCandidateLocator {
    @Override public void findCandidates(ILaunchContext context, IDiscoveryPipeline to) {
        try {
            // the place we run from is written as union:/C:/.../mods/steadystar.jar%23123!/ : open that jar itself. A path of the loader's own kind has no full name, and is taken for one it has seen
            String at = Inner.class.getProtectionDomain().getCodeSource().getLocation().toURI().getRawSchemeSpecificPart(); int cut = at.lastIndexOf("%23"); if (cut < 0) cut = at.lastIndexOf('#'); if (cut >= 0) at = at.substring(0, cut);
            FileSystem jar = FileSystems.newFileSystem(Path.of(java.net.URI.create("file:" + at)));
            try (var in = Files.list(jar.getPath("META-INF", "jarjar").toAbsolutePath())) {
                in.filter(p -> p.toString().endsWith(".jar")).forEach(p -> to.addPath(p, ModFileDiscoveryAttributes.DEFAULT, IncompatibleFileReporting.ERROR));
            }
        } catch (Exception e) { Early.LOG.error("Steady Star: its inner part was not found", e); }
    }
    @Override public String toString() { return "steadystar"; }
}
