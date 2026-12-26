package com.daworld.steady.early;

import cpw.mods.jarhandling.JarContents;
import net.neoforged.neoforgespi.ILaunchContext;
import net.neoforged.neoforgespi.locating.*;

import java.net.URI;
import java.nio.file.*;
import java.util.*;

/** A jar that starts this early is not looked at as a mod, so this hands NeoForge the mod that lies inside. */
public final class Inner implements IModFileCandidateLocator {
    @Override public void findCandidates(ILaunchContext context, IDiscoveryPipeline to) {
        try {
            // opened the way NeoForge opens a jar inside a jar: it takes neither a path in a plain zip nor one in its own kind of file system
            Path here = Path.of(Inner.class.getProtectionDomain().getCodeSource().getLocation().toURI()).resolve("/META-INF/jarjar"); List<Path> jars;
            try (var in = Files.list(here)) { jars = in.filter(p -> p.toString().endsWith(".jar")).toList(); }
            if (jars.isEmpty()) throw new java.io.FileNotFoundException("nothing in " + here);
            for (Path p : jars) {
                FileSystem in = FileSystems.newFileSystem(new URI("jij:" + p.toAbsolutePath().toUri().getRawSchemeSpecificPart()).normalize(), Map.of("packagePath", p));
                to.addJarContent(JarContents.of(in.getPath("/")), ModFileDiscoveryAttributes.DEFAULT, IncompatibleFileReporting.ERROR);
            }
        } catch (Exception e) { Early.LOG.error("Steady Star: its inner part was not found", e); }
    }
    @Override public String toString() { return "steadystar"; }
}
