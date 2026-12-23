package com.daworld.ironstar.client;

import com.daworld.ironstar.*;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import static com.daworld.ironstar.client.DevTour.*;

/** Development only, -PdwShowcase=guide: opens every page of the guide, takes its picture and says which ones don't fit. */
final class DevTourGuide {
    static void plan(Minecraft mc) {
        at(20, () -> { mc.getWindow().setWindowed(1600, 900); mc.options.guiScale().set(3); mc.resizeDisplay(); hold(new ItemStack(Reg.GUIDE.get())); });
        at(40, () -> GuideScreen.check(DevTour::log));
        // by hand: in the air, and sneaking on a machine
        at(10, () -> { click(); window("guide"); }); at(10, () -> { mc.setScreen(null); server(p -> { p.setGameMode(net.minecraft.world.level.GameType.CREATIVE); o = p.blockPosition().atY(230); for (BlockPos q : BlockPos.betweenClosed(o.offset(-2, -1, -2), o.offset(4, -1, 3))) p.serverLevel().setBlock(q, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 3); p.serverLevel().setBlock(o.offset(0, 0, 2), Reg.KILN.get().defaultBlockState(), 3); p.serverLevel().setBlock(o.offset(3, 0, 0), Reg.CRUSHER.get().defaultBlockState(), 3); view(p, o.getX() + .5, o.getY(), o.getZ() + .5, 0, 30); }); });
        at(20, () -> { mc.options.hideGui = false; mc.options.keyShift.setDown(true); }); at(5, () -> { log("looks at {}", mc.hitResult.getType()); click(); mc.options.keyShift.setDown(false); }); at(10, () -> { window("kiln"); shot("g00_from_kiln"); });
        for (int c = 0; c < GuideScreen.chapters().size(); c++) { int n = c, m = GuideScreen.count(c); String id = GuideScreen.chapters().get(c).id(); for (int p = 0; p < m; p++) { int q = p; at(3, () -> { GuideScreen.open(n, q); mouse(5, 5); }); at(p == 0 ? 5 : 3, () -> shot("g_" + (100 + n) + "_" + id + "_" + (q + 1))); } }
        // search, a tooltip and JEI
        at(5, () -> { GuideScreen.open(0, 0); }); at(3, () -> { press(cx() - 160, cy() + 110); for (char ch : "diamond".toCharArray()) mc.screen.charTyped(ch, 0); }); at(5, () -> shot("g_900_search"));
        at(5, () -> GuideScreen.open(GuideScreen.find("rooms5"), 0)); at(4, () -> mouse(cx() - 176 + 116 + 9 + 30, cy() + 86)); at(5, () -> shot("g_901_tip")); at(3, () -> { GuideScreen.open(GuideScreen.find("generator"), 2); }); at(4, () -> press(cx() - 176 + 116 + 9 + 9, cy() - 125 + 42 + 15 + 20)); at(20, () -> { window("jei"); shot("g_902_jei"); });
        at(10, () -> { mc.setScreen(null); mc.options.hideGui = true; log("guide seen"); if (!PACK) { log("TOUR DONE"); mc.stop(); } });
    }
}
