package com.daworld.ironstar.client;

import com.daworld.ironstar.compat.Fills;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;

import java.util.*;

import static com.daworld.ironstar.client.DevTour.*;

/** Development only, mode quests: our chapters in the pack's quest book (asked for by name, this mod is built without it), and JEI's page for every bucket. */
final class DevTourQuests {
    private static Object call(Object o, String n, Object... a) { try { Class<?> c = o instanceof Class<?> k ? k : o.getClass(); for (var m : c.getMethods()) if (m.getName().equals(n) && m.getParameterCount() == a.length) return m.invoke(o instanceof Class<?> ? null : o, a); throw new NoSuchMethodException(n); } catch (ReflectiveOperationException e) { log("QUESTS can't {}: {}", n, String.valueOf(e.getCause() == null ? e : e.getCause())); return null; } }
    static void plan(Minecraft mc) {
        at(20, () -> { mc.getWindow().setWindowed(1600, 900); mc.options.guiScale().set(2); mc.resizeDisplay(); });
        ready(mc, 60);
    }
    /** the quest book and JEI both come in a while after the player does */
    private static void ready(Minecraft mc, int left) {
        at(20, () -> { Object f = null; try { f = call(cls(), "getInstance"); } catch (IllegalStateException e) { left(mc); return; } if ((f == null || DevTour.jei == null) && left > 0) ready(mc, left - 1); else left(mc); });
    }
    private static void left(Minecraft mc) {
        at(40, () -> { try {
            Object file = call(Class.forName("dev.ftb.mods.ftbquests.client.ClientQuestFile"), "getInstance"); List<Object> ours = new ArrayList<>();
            for (Object g : (List<?>) call(file, "getChapterGroups")) { List<?> cs = (List<?>) call(g, "getChapters"); String t = String.valueOf(((net.minecraft.network.chat.Component) call(g, "getTitle")).getString()); log("QUESTS section '{}' with {} chapters", t, cs.size()); if (t.contains("Event Horizon")) ours.addAll(cs); }
            for (Object c : ours) log("QUESTS chapter '{}' {} quests", ((net.minecraft.network.chat.Component) call(c, "getTitle")).getString(), ((List<?>) call(c, "getQuests")).size());
int n = 0; for (Object c : ours) { int k = n++; at(5, () -> gui = call(cls(), "openGui")); at(10, () -> call(gui, "selectChapter", c)); at(10, () -> { mouse(4, 200); list(true); }); at(10, () -> { list(true); shot("q_" + k); }); at(3, () -> { mouse(790, 440); list(false); for (int z = 0; z < 2; z++) call(gui, "addZoom", -1d); }); at(10, () -> shot("q_" + k + "_far")); }
            at(5, () -> { mc.setScreen(null); }); buckets(mc);
        } catch (ClassNotFoundException e) { log("QUESTS no quest book"); buckets(mc); } });
    }
    private static Object gui;
    private static void list(boolean open) { try { var f = gui.getClass().getDeclaredField("chapterPanel"); f.setAccessible(true); call(f.get(gui), "setExpanded", open); } catch (ReflectiveOperationException e) { log("QUESTS no list: {}", e.toString()); } }
    private static Class<?> cls() { try { return Class.forName("dev.ftb.mods.ftbquests.client.ClientQuestFile"); } catch (ClassNotFoundException e) { throw new IllegalStateException(e); } }
    /** what our mods ask of each other: JEI's page and the guide's page of each */
    private static void links(Minecraft mc) {
        for (String s : ("ironstar:leviathan_controller ironstar:worldeater_controller ironstar:faultbreaker_controller ironstar:hydraulic_piston ironstar:heating_coil ironstar:perforator ironstar:star_dust ironstar:wheel_hub starwrought:meteor_drill starwrought:stellar_casing starwrought:star_cell starwrought:salvage_beacon "
                + "starwrought:star_foundry starwrought:void_collector starwrought:singularity_press starwrought:star_forge").split(" ")) {
            at(2, () -> { mc.setScreen(null); page(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.parse(s))), true); }); at(5, () -> { log("LINK {}: {}", s, mc.screen == null ? "NOTHING" : mc.screen.getClass().getSimpleName()); shot("l_" + s.replace(':', '_')); });
        }
        for (String s : new String[]{"starwrought:meteor_drill", "starwrought:stellar", "starwrought:star_cell", "starwrought:star_forge", "dwquests:metal"}) { int c = GuideScreen.find(s), m = GuideScreen.count(c); for (int p = 0; p < m; p++) { int q = p; at(3, () -> { GuideScreen.open(c, q); mouse(5, 5); }); at(6, () -> shot("lg_" + s.replace(':', '_') + "_" + q)); } }
        for (String s : new String[]{"welcome", "starhold:silo_hot", "starwrought:star_forge", "dwquests:echo", "dwquests:start", "dwquests:rift", "dwquests:sigils"}) { at(3, () -> { GuideScreen.open(GuideScreen.find(s), s.endsWith("rift") ? 1 : 0); mouse(5, 5); }); at(8, () -> shot("lb_" + s.replace(':', '_'))); }
        for (var i : net.minecraft.core.registries.BuiltInRegistries.ITEM.keySet()) if (i.getPath().contains("scythe") && i.getNamespace().equals("dwquests")) log("STILL THERE {}", i);
        at(5, () -> mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player))); at(5, () -> { if (filter != null) filter.accept("guide"); }); at(20, () -> shot("l_guides")); at(3, () -> { if (filter != null) filter.accept("@dwquests"); }); at(20, () -> shot("l_hollow"));
    }
    private static void buckets(Minecraft mc) {
        Set<String> done = new LinkedHashSet<>();
        for (Fills f : Fills.all(mc.level)) if (done.add(f.liquid().id())) { String id = f.liquid().id(); at(2, () -> { mc.setScreen(null); page(new ItemStack(f.liquid().bucket().get()), true); }); at(3, () -> { log("BUCKET {}: {}", id, mc.screen == null ? "NOTHING" : mc.screen.getClass().getSimpleName()); shot("b_" + id); }); }
        for (net.minecraft.world.level.ItemLike i : List.<net.minecraft.world.level.ItemLike>of(com.daworld.ironstar.Reg3.MELT_BUCKET.get(), com.daworld.ironstar.Reg.BENCH.get())) { at(2, () -> { mc.setScreen(null); page(new ItemStack(i), true); }); at(5, () -> shot("m_" + i.asItem().toString().replace("ironstar:", ""))); }
        links(mc);
        at(2, () -> { mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player)); if (filter != null) filter.accept("@ironstar bucket"); }); at(20, () -> shot("m_list"));
        at(10, () -> { log("BUCKET {} liquids", done.size()); log("TOUR DONE"); mc.stop(); });
    }
}
