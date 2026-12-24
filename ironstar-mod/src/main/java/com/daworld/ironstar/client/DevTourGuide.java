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
        // the books that two other mods had, and sneaking on the blocks of other mods
        for (String[] t : new String[][]{{"starwrought:machine_guide", "starwrought"}, {"dwquests:hollow_guide", "dwquests"}}) { at(5, () -> { mc.setScreen(null); hold(item(t[0])); }); at(12, () -> mc.gameMode.useItem(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND)); at(8, () -> { window(t[1]); shot("g01_old_" + t[1]); }); }
        for (String b : new String[]{"starhold:nightsteel_dock", "starhold:singularity_belt", "starhold:silo_shell", "starhold:stellar_drum", "starwrought:meteor_drill", "starwrought:stellar_casing", "ironstar:leviathan_controller", "ironstar:field_kiln"}) at(1, () -> log("GUIDE page about {}: {}", b, GuideScreen.about(b)));
        boolean all = Boolean.getBoolean("ironstar.guideAll");
        for (int c = 0; c < GuideScreen.chapters().size(); c++) { int n = c, m = GuideScreen.count(c); String id = GuideScreen.chapters().get(c).id().replace(':', '_'); if (GuideScreen.book(c) == 0 && c > 0 && !all && !id.matches(".*_?(lost|belt|site6|wonders|calls|singularities|welcome|oru)")) continue; for (int p = 0; p < m; p++) { int q = p; at(3, () -> { GuideScreen.open(n, q); mouse(5, 5); }); at(p == 0 ? 5 : 3, () -> shot("g_" + (100 + n) + "_" + id + "_" + (q + 1))); } }
        // layer by layer
        at(5, () -> { GuideScreen.open(GuideScreen.find("starwrought:star_forge"), 1); }); at(3, () -> press(cx() - 176 + 116 + 9 + 113, cy() - 125 + 42 + 15 + 150)); at(3, () -> press(cx() - 176 + 116 + 9 + 113, cy() - 125 + 42 + 15 + 150)); at(5, () -> shot("g_903_layer2"));
        // by the bookmarks
        at(5, () -> GuideScreen.open(0, 0)); at(3, () -> press(cx() - 176 - 10, cy() - 125 + 42 + 35)); at(5, () -> shot("g_904_bookmark"));
        // search, a tooltip and JEI
        at(5, () -> { GuideScreen.open(0, 0); }); at(3, () -> { press(cx() - 160, cy() + 110); for (char ch : "diamond".toCharArray()) mc.screen.charTyped(ch, 0); }); at(5, () -> shot("g_900_search"));
        at(5, () -> GuideScreen.open(GuideScreen.find("rooms5"), 0)); at(4, () -> mouse(cx() - 176 + 116 + 9 + 30, cy() + 86)); at(5, () -> shot("g_901_tip")); at(3, () -> { GuideScreen.open(GuideScreen.find("generator"), 2); }); at(4, () -> press(cx() - 176 + 116 + 9 + 9, cy() - 125 + 42 + 15 + 20)); at(20, () -> { window("jei"); shot("g_902_jei"); });
        at(10, () -> { mc.setScreen(null); mc.options.hideGui = true; log("guide seen"); if (!PACK) { log("TOUR DONE"); mc.stop(); } });
    }
    private static ItemStack item(String id) { return new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.parse(id))); }
}
