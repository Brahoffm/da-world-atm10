package com.daworld.hollowvoid.test;

import net.minecraft.gametest.framework.GameTestHelper;

/** what the tests share */
final class Checks {
    static void check(GameTestHelper h, boolean ok, String msg) { if (!ok) h.fail(msg); }
}
