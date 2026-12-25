package com.daworld.steady.early;

import com.sun.jna.*;
import com.sun.jna.ptr.*;

import java.util.*;

/** What we ask of Windows. Only about our own process and its threads. */
final class Windows {
    private static int call(String lib, String f, Object... a) { return Function.getFunction(lib, f).invokeInt(a); }
    private static Pointer get(String f, Object... a) { return Function.getFunction("kernel32", f).invokePointer(a); }

    /**
     * After about five seconds without an answer, Windows puts a stand-in over a window that is clicked on, and from there it closes the program.
     * A big pack is often busy for longer than that. Without the stand-in the click simply waits until the game has time for it.
     */
    static void keepWindow() { Function.getFunction("user32", "DisableProcessWindowsGhosting").invokeVoid(new Object[0]); }

    /** Intel's 13th and 14th generation desktop processors (family 6, models 183 and 191), whose fast cores are known to go bad in many units */
    static boolean shaky() { String id = System.getenv("PROCESSOR_IDENTIFIER"); return id != null && id.contains("GenuineIntel") && id.matches(".*Family 6 Model (183|191) .*"); }

    /** the processor's efficient cores, or 0 when all its cores are alike */
    private static long calmCores() {
        IntByReference n = new IntByReference(); call("kernel32", "GetSystemCpuSetInformation", Pointer.NULL, 0, n, Pointer.NULL, 0); if (n.getValue() < 32) return 0;
        Memory m = new Memory(n.getValue()); if (call("kernel32", "GetSystemCpuSetInformation", m, (int) m.size(), n, Pointer.NULL, 0) == 0) return 0;
        int low = 255, high = 0; long mask = 0;
        for (long o = 0; o + 32 <= n.getValue(); o += m.getInt(o)) { int e = m.getByte(o + 18) & 255; low = Math.min(low, e); high = Math.max(high, e); if (m.getShort(o + 12) != 0) return 0; }      // more than 64 processors: not a desktop
        if (low == high) return 0;
        for (long o = 0; o + 32 <= n.getValue(); o += m.getInt(o)) if ((m.getByte(o + 18) & 255) == low) mask |= 1L << (m.getByte(o + 14) & 63);
        return mask;
    }

    /** Java starts and ends its compiler threads as it needs them, so we look again now and then */
    static void calmCompiler() {
        long cores = calmCores(); if (Long.bitCount(cores) < 4) return;
        Thread t = new Thread(() -> {
            Set<Integer> done = new HashSet<>(); int told = 0;
            try {
                for (int round = 0; ; round++) {
                    done.retainAll(move(cores, done)); if (told == 0 && !done.isEmpty()) { told = 1; Early.LOG.info("Steady Star: Java's compiler now works on the {} calm cores of this processor", Long.bitCount(cores)); }
                    Thread.sleep(round < 240 ? 500 : 10_000);
                }
            } catch (Throwable x) { Early.LOG.warn("Steady Star: the compiler stays where it is, because of {}", x.toString()); }
        }, "Steady Star"); t.setDaemon(true); t.setPriority(Thread.MIN_PRIORITY); t.start();
    }
    /** moves what is new, and gives back every compiler thread there is now */
    private static Set<Integer> move(long cores, Set<Integer> done) {
        Set<Integer> now = new HashSet<>(); int me = call("kernel32", "GetCurrentProcessId"); Pointer all = get("CreateToolhelp32Snapshot", 4, 0); if (Pointer.nativeValue(all) == -1) return now;
        try (Memory e = new Memory(28)) {
            e.setInt(0, 28);
            for (int ok = call("kernel32", "Thread32First", all, e); ok != 0; ok = call("kernel32", "Thread32Next", all, e)) {
                if (e.getInt(12) != me) continue; int id = e.getInt(8);
                if (done.contains(id)) { now.add(id); continue; }
                Pointer h = get("OpenThread", 0x0800 | 0x0040 | 0x0020, 0, id); if (h == null) continue;        // ask its name, set its cores
                try {
                    PointerByReference p = new PointerByReference(); if (call("kernel32", "GetThreadDescription", h, p) < 0 || p.getValue() == null) continue;
                    boolean compiler = p.getValue().getWideString(0).startsWith("C2 CompilerThread"); get("LocalFree", p.getValue());
                    if (compiler && get("SetThreadAffinityMask", h, cores) != null) { done.add(id); now.add(id); }
                } finally { call("kernel32", "CloseHandle", h); }
            }
        } finally { call("kernel32", "CloseHandle", all); }
        return now;
    }
}
