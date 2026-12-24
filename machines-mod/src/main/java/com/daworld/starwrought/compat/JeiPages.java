package com.daworld.starwrought.compat;

import com.daworld.starwrought.Starwrought;
import com.daworld.starwrought.Reg;
import com.daworld.starwrought.machine.*;
import com.daworld.starwrought.recipe.ForgeRecipe;
import com.daworld.starwrought.singularity.Kind;
import com.daworld.starwrought.recipe.MakeRecipe;
import com.daworld.starwrought.recipe.RollRecipe;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.ItemLike;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Recipe pages in JEI. Only loaded when JEI is there. */
@JeiPlugin
public final class JeiPages implements IModPlugin {
    static final Map<RollRecipe.Kind, RecipeType<RollRecipe>> PAGE = new EnumMap<>(RollRecipe.Kind.class);
    static { for (RollRecipe.Kind k : RollRecipe.Kind.values()) PAGE.put(k, RecipeType.create(Starwrought.MODID, k.id, RollRecipe.class)); }
    static ItemLike machine(RollRecipe.Kind k) { return switch (k) { case SIFTING -> Reg.SIEVE; case DRILLING -> Reg.DRILL; case GROWING -> Reg.DOME; case COLLECTING -> Reg.COLLECTOR; case EXTRACTING -> Reg.RIFT; }; }
    static ItemLike machine(MakeRecipe.Kind k) { return switch (k) { case FUSING -> Reg.FUSER; case FUELING -> Reg.REACTOR; }; }
    static final Map<MakeRecipe.Kind, RecipeType<MakeRecipe>> MAKE = new EnumMap<>(MakeRecipe.Kind.class);
    static { for (MakeRecipe.Kind k : MakeRecipe.Kind.values()) MAKE.put(k, RecipeType.create(Starwrought.MODID, k.id, MakeRecipe.class)); }
    static final RecipeType<ForgeRecipe> FORGE = RecipeType.create(Starwrought.MODID, "forging", ForgeRecipe.class);

    record Pressing(Kind kind, int step) { }
    static final RecipeType<Pressing> PRESS = RecipeType.create(Starwrought.MODID, "pressing", Pressing.class); static final RecipeType<MachineRelic> RELIC = RecipeType.create(Starwrought.MODID, "relics", MachineRelic.class);
    static ItemLike machine(MachineRelic k) { return switch (k) { case DRILL -> Reg.DRILL; case DOME -> Reg.DOME; case SALVAGE -> Reg.SALVAGE; case FOUNDRY -> Reg.FOUNDRY; case RIFT -> Reg.RIFT; case FORGE -> Reg.FORGE; case REACTOR -> Reg.REACTOR; case PRESS -> Reg.PRESS; }; }

    @Override public ResourceLocation getPluginUid() { return Starwrought.rl("jei"); }
    @Override public void registerCategories(IRecipeCategoryRegistration r) { for (RollRecipe.Kind k : RollRecipe.Kind.values()) r.addRecipeCategories(new Page(k, r.getJeiHelpers().getGuiHelper())); for (MakeRecipe.Kind k : MakeRecipe.Kind.values()) r.addRecipeCategories(new MakePage(k, r.getJeiHelpers().getGuiHelper())); r.addRecipeCategories(new ForgePage(r.getJeiHelpers().getGuiHelper()), new PressPage(r.getJeiHelpers().getGuiHelper()), new RelicPage(r.getJeiHelpers().getGuiHelper())); }
    @Override public void registerRecipes(IRecipeRegistration r) {
        var rm = Minecraft.getInstance().level.getRecipeManager();
        for (RollRecipe.Kind k : RollRecipe.Kind.values()) r.addRecipes(PAGE.get(k), rm.getAllRecipesFor(Reg.TYPE.get(k).get()).stream().map(RecipeHolder::value).filter(x -> !x.real().isEmpty()).toList());
        for (MakeRecipe.Kind k : MakeRecipe.Kind.values()) r.addRecipes(MAKE.get(k), rm.getAllRecipesFor(Reg.MAKE.get(k).get()).stream().map(RecipeHolder::value).filter(MakeRecipe::possible).toList());
        r.addRecipes(PRESS, java.util.Arrays.stream(Kind.ALL).flatMap(k -> java.util.stream.IntStream.rangeClosed(0, Kind.STEPS).mapToObj(s -> new Pressing(k, s))).toList()); r.addRecipes(RELIC, List.of(MachineRelic.values()));
        r.addRecipes(FORGE, rm.getAllRecipesFor(Reg.FORGING.get()).stream().map(RecipeHolder::value).toList());
    }
    @Override public void registerRecipeCatalysts(IRecipeCatalystRegistration r) {
        for (RollRecipe.Kind k : RollRecipe.Kind.values()) r.addRecipeCatalyst(new ItemStack(machine(k)), PAGE.get(k));
        r.addRecipeCatalyst(new ItemStack(Reg.KILN), RecipeTypes.SMELTING); r.addRecipeCatalyst(new ItemStack(Reg.FOUNDRY), RecipeTypes.SMELTING);
        for (MakeRecipe.Kind k : MakeRecipe.Kind.values()) r.addRecipeCatalyst(new ItemStack(machine(k)), MAKE.get(k));
        r.addRecipeCatalyst(new ItemStack(Reg.FOUNDRY), MAKE.get(MakeRecipe.Kind.FUSING)); r.addRecipeCatalyst(new ItemStack(Reg.FORGE), FORGE); r.addRecipeCatalyst(new ItemStack(Reg.PRESS), PRESS); r.addRecipeCatalyst(new ItemStack(Reg.LANTERN), PRESS); for (MachineRelic k : MachineRelic.values()) r.addRecipeCatalyst(new ItemStack(machine(k)), RELIC);
    }
    /** the + on a recipe page moves the ingredients into an open Star Forge or Alloy Fuser */
    @Override public void registerRecipeTransferHandlers(mezz.jei.api.registration.IRecipeTransferRegistration r) {
        r.addRecipeTransferHandler(new Fill<>(ForgeBE.class, FORGE, 81)); r.addRecipeTransferHandler(new Fill<>(FuserBE.class, MAKE.get(MakeRecipe.Kind.FUSING), 3));
    }
    /** every machine shares one kind of window, so this also checks that the right machine is behind it */
    record Fill<R>(Class<? extends MachineBE> of, RecipeType<R> type, int in) implements mezz.jei.api.recipe.transfer.IRecipeTransferInfo<MachineMenu, R> {
        @Override public Class<? extends MachineMenu> getContainerClass() { return MachineMenu.class; }
        @Override public java.util.Optional<net.minecraft.world.inventory.MenuType<MachineMenu>> getMenuType() { return java.util.Optional.of(Reg.MENU.get()); }
        @Override public RecipeType<R> getRecipeType() { return type; }
        @Override public boolean canHandle(MachineMenu m, R r) { return of.isInstance(m.machine); }
        @Override public List<net.minecraft.world.inventory.Slot> getRecipeSlots(MachineMenu m, R r) { return m.slots.subList(0, in); }
        @Override public List<net.minecraft.world.inventory.Slot> getInventorySlots(MachineMenu m, R r) { return m.slots.subList(m.slots.size() - 36, m.slots.size()); }
    }

    @Override public void onRuntimeAvailable(mezz.jei.api.runtime.IJeiRuntime rt) {
        com.daworld.starwrought.client.GuideScreen.jei = (s, make) -> rt.getRecipesGui().show(rt.getJeiHelpers().getFocusFactory().createFocus(make ? RecipeIngredientRole.OUTPUT : RecipeIngredientRole.CATALYST, mezz.jei.api.constants.VanillaTypes.ITEM_STACK, s));
    }
    @Override public void onRuntimeUnavailable() { com.daworld.starwrought.client.GuideScreen.jei = null; }
    /** keeps JEI's lists off the Sides panel */
    @Override public void registerGuiHandlers(mezz.jei.api.registration.IGuiHandlerRegistration r) {
        r.addGuiContainerHandler(com.daworld.starwrought.client.MachineScreen.class, new mezz.jei.api.gui.handlers.IGuiContainerHandler<>() {
            @Override public List<net.minecraft.client.renderer.Rect2i> getGuiExtraAreas(com.daworld.starwrought.client.MachineScreen s) { return s.extraAreas(); }
        });
    }

    static final class Page implements IRecipeCategory<RollRecipe> {
        private final RollRecipe.Kind kind; private final IDrawable icon, slot;
        Page(RollRecipe.Kind k, IGuiHelper g) { kind = k; icon = g.createDrawableItemStack(new ItemStack(machine(k))); slot = g.getSlotDrawable(); }
        @Override public RecipeType<RollRecipe> getRecipeType() { return PAGE.get(kind); }
        @Override public Component getTitle() { return Component.translatable("starwrought.jei." + kind.id); }
        @Override public IDrawable getIcon() { return icon; }
        @Override public int getWidth() { return 176; }
        @Override public int getHeight() { return 78; }
        @Override public void setRecipe(IRecipeLayoutBuilder b, RollRecipe r, IFocusGroup f) {
            if (!r.ingredient().isEmpty()) b.addSlot(RecipeIngredientRole.INPUT, 51, 21).setBackground(slot, -1, -1).addIngredients(r.ingredient());
            List<RollRecipe.Drop> real = r.real(); float all = 0; for (RollRecipe.Drop d : real) all += d.chance();
            int cols = r.ingredient().isEmpty() ? 7 : 5;
            for (int i = 0; i < real.size(); i++) {
                RollRecipe.Drop d = real.get(i); float c = kind == RollRecipe.Kind.DRILLING ? d.chance() / all : d.chance();
                String pct = c >= .1f || c == 0 ? Math.round(c * 100) + "%" : String.format("%.1f%%", c * 100);
                b.addSlot(RecipeIngredientRole.OUTPUT, 176 - cols * 18 + i % cols * 18, 1 + i / cols * 18).setBackground(slot, -1, -1).addItemStack(new ItemStack(d.get().get(), d.most()))
                        .addRichTooltipCallback((v, t) -> {
                            t.add(Component.translatable("starwrought.jei.chance", pct).withColor(MCOLOR));
                            if (d.most() > d.min()) t.add(Component.translatable("starwrought.jei.amount", d.min(), d.most()).withColor(MCOLOR));
                        });
            }
        }
        static final int MCOLOR = 0xFFB240;
        @Override public void draw(RollRecipe r, IRecipeSlotsView v, GuiGraphics g, double mx, double my) {
            var font = Minecraft.getInstance().font; ItemStack[] in = r.ingredient().getItems();
            whole(g, machine(kind), in.length > 0 ? in[0] : ItemStack.EMPTY);
            Component s = kind == RollRecipe.Kind.DRILLING || kind == RollRecipe.Kind.COLLECTING ? Component.translatable("starwrought.jei.where", r.dimension().map(d -> Component.translatable("starwrought.dim." + d.getPath())).orElse(Component.translatable("starwrought.dim.other")))
                    : kind == RollRecipe.Kind.GROWING ? Component.translatable("starwrought.jei.kept") : r.rolls() > 1 ? Component.translatable("starwrought.jei.rolls", r.rolls()) : Component.empty();
            g.drawString(font, s, 2, 68, 0xFF606060, false);
            String t = String.format("%.0f s", r.time() / 20f); g.drawString(font, t, 174 - font.width(t), 68, 0xFF606060, false);
        }
    }
    static void whole(GuiGraphics g, ItemLike machine, ItemStack... in) { if (machine.asItem() instanceof net.minecraft.world.item.BlockItem b && b.getBlock() instanceof MachineBlock m) com.daworld.starwrought.client.Scene.draw(g, m, 0, 0, 48, 64, com.daworld.starwrought.client.Scene.spin(), 25, 0, in); }
    static String big(long n) { return n >= 1_000_000_000 ? num(n / 1_000_000_000) + " billion" : n >= 1_000_000 ? num(n / 1_000_000) + " million" : num(n); }
    static String num(long n) { return String.format("%,d", n); }

    static final class MakePage implements IRecipeCategory<MakeRecipe> {
        private final MakeRecipe.Kind kind; private final IDrawable icon, slot, arrow;
        MakePage(MakeRecipe.Kind k, IGuiHelper g) { kind = k; icon = g.createDrawableItemStack(new ItemStack(machine(k))); slot = g.getSlotDrawable(); arrow = g.getRecipeArrow(); }
        @Override public RecipeType<MakeRecipe> getRecipeType() { return MAKE.get(kind); }
        @Override public Component getTitle() { return Component.translatable("starwrought.jei." + kind.id); }
        @Override public IDrawable getIcon() { return icon; }
        @Override public int getWidth() { return 176; }
        @Override public int getHeight() { return 78; }
        @Override public void setRecipe(IRecipeLayoutBuilder b, MakeRecipe r, IFocusGroup f) {
            List<MakeRecipe.Part> in = kind == MakeRecipe.Kind.FUSING ? r.in() : r.in().stream().filter(MakeRecipe.Part::exists).toList(); int cols = in.size() > 3 ? 3 : Math.max(1, in.size()), rows = (in.size() + cols - 1) / cols;
            for (int i = 0; i < (kind == MakeRecipe.Kind.FUSING ? 3 : in.size()); i++) {
                var s = b.addSlot(RecipeIngredientRole.INPUT, 57 + i % cols * 18, 27 - rows * 9 + 1 + i / cols * 18).setBackground(slot, -1, -1);
                if (i >= in.size()) continue;
                MakeRecipe.Part p = in.get(i);
                if (kind == MakeRecipe.Kind.FUSING) s.addItemStacks(java.util.Arrays.stream(p.item().getItems()).map(x -> x.copyWithCount(p.n())).toList());
                else s.addIngredients(p.item());
            }
            if (kind != MakeRecipe.Kind.FUELING) b.addSlot(RecipeIngredientRole.OUTPUT, 152, 19).setBackground(slot, -1, -1).addItemStack(r.out());
        }
        @Override public void draw(MakeRecipe r, IRecipeSlotsView v, GuiGraphics g, double mx, double my) {
            var font = Minecraft.getInstance().font; whole(g, machine(kind), r.in().stream().limit(kind == MakeRecipe.Kind.FUSING ? 3 : 1).map(p -> p.exists() ? p.item().getItems()[0] : ItemStack.EMPTY).toArray(ItemStack[]::new));
            if (kind != MakeRecipe.Kind.FUELING) arrow.draw(g, 120, 19);
            else { g.drawString(font, Component.translatable("starwrought.jei.power", big(r.power())), 80, 14, 0xFF404040, false); g.drawString(font, Component.translatable("starwrought.jei.total", big((long) r.power() * r.time())), 80, 26, 0xFF707070, false); }
            Component s = kind == MakeRecipe.Kind.FUSING ? Component.translatable("starwrought.jei.power", num(r.power())) : Component.empty();
            g.drawString(font, s, 2, 68, 0xFF606060, false);
            String t = String.format("%,.0f s", r.time() / 20f); g.drawString(font, t, 174 - font.width(t), 68, 0xFF606060, false);
        }
    }

    /** each kind and step: five of the one before, or anything of its kind. The things shown are only examples */
    static final class PressPage implements IRecipeCategory<Pressing> {
        private final IDrawable icon, slot, arrow;
        PressPage(IGuiHelper g) { icon = g.createDrawableItemStack(new ItemStack(Reg.PRESS)); slot = g.getSlotDrawable(); arrow = g.getRecipeArrow(); }
        @Override public RecipeType<Pressing> getRecipeType() { return PRESS; }
        @Override public Component getTitle() { return Component.translatable("starwrought.jei.pressing"); }
        @Override public IDrawable getIcon() { return icon; }
        @Override public int getWidth() { return 176; }
        @Override public int getHeight() { return 90; }
        static List<ItemStack> examples(Kind k) {
            var all = switch (k) { case MATTER -> List.of("minecraft:cobblestone", "minecraft:iron_block", "minecraft:diamond", "starwrought:void_matter", "starwrought:compressed_cobblestone_4"); case LIVING -> List.of("minecraft:wheat", "minecraft:oak_log", "minecraft:hay_block", "mysticalagriculture:inferium_essence");
                case SOUL -> List.of("starwrought:soul"); case LIGHT -> List.of("ironstar:spent_rod", "mekanism:pellet_polonium", "mekanism:pellet_plutonium", "bigreactors:cyanite_ingot"); case TIDAL -> List.<String>of(); };
            return all.stream().map(ResourceLocation::parse).map(net.minecraft.core.registries.BuiltInRegistries.ITEM::getOptional).flatMap(java.util.Optional::stream).map(i -> new ItemStack(i)).toList();
        }
        @Override public void setRecipe(IRecipeLayoutBuilder b, Pressing r, IFocusGroup f) {
            if (r.step > 0) b.addSlot(RecipeIngredientRole.INPUT, 57, 19).setBackground(slot, -1, -1).addItemStack(new ItemStack(Reg.KINDS.get(r.kind).get(r.step - 1).get(), Kind.FACTOR));
            else if (r.kind == Kind.TIDAL) { int i = 0; for (var l : new net.minecraft.world.level.material.Fluid[]{net.minecraft.world.level.material.Fluids.WATER, net.minecraft.world.level.material.Fluids.LAVA}) { b.addSlot(RecipeIngredientRole.INPUT, 57 + 18 * i++, 19).setBackground(slot, -1, -1).addFluidStack(l, 1000).addRichTooltipCallback((v, t) -> t.add(worth(com.daworld.starwrought.singularity.Worth.of(l)))); } }
            else { int i = 0; for (ItemStack s : examples(r.kind)) { b.addSlot(RecipeIngredientRole.INPUT, 57 + i % 3 * 18, 10 + i / 3 * 18).setBackground(slot, -1, -1).addItemStack(s).addRichTooltipCallback((v, t) -> { var w = com.daworld.starwrought.singularity.Worth.of(Minecraft.getInstance().level, s); if (w != null) t.add(worth(w)); }); i++; } }
            b.addSlot(RecipeIngredientRole.OUTPUT, 152, 19).setBackground(slot, -1, -1).addItemStack(new ItemStack(Reg.KINDS.get(r.kind).get(r.step).get()));
        }
        private static Component worth(com.daworld.starwrought.singularity.Worth w) { return Component.translatable("starwrought.worth", com.daworld.starwrought.client.MachineScreen.num(w.points()), w.kind().title()).withColor(Page.MCOLOR); }
        @Override public void draw(Pressing r, IRecipeSlotsView v, GuiGraphics g, double mx, double my) {
            var font = Minecraft.getInstance().font; whole(g, Reg.PRESS); arrow.draw(g, 120, 19);
            g.drawString(font, Component.translatable("starwrought.jei.needs", num(Kind.points(r.step))), 2, 68, 0xFF606060, false);
            g.drawString(font, Component.translatable(r.step > 0 ? "starwrought.jei.press.step" : "starwrought.jei.press." + r.kind.id, num(com.daworld.starwrought.Config.fePerPoint())), 2, 79, 0xFF606060, false);
        }
    }
    /** what each big machine makes on the side */
    static final class RelicPage implements IRecipeCategory<MachineRelic> {
        private final IDrawable icon, slot, arrow;
        RelicPage(IGuiHelper g) { icon = g.createDrawableItemStack(new ItemStack(Reg.MACHINE_RELICS.get(MachineRelic.DRILL).get())); slot = g.getSlotDrawable(); arrow = g.getRecipeArrow(); }
        @Override public RecipeType<MachineRelic> getRecipeType() { return RELIC; }
        @Override public Component getTitle() { return Component.translatable("starwrought.jei.relics"); }
        @Override public IDrawable getIcon() { return icon; }
        @Override public int getWidth() { return 176; }
        @Override public int getHeight() { return 78; }
        @Override public void setRecipe(IRecipeLayoutBuilder b, MachineRelic r, IFocusGroup f) { b.addSlot(RecipeIngredientRole.OUTPUT, 152, 19).setBackground(slot, -1, -1).addItemStack(new ItemStack(Reg.MACHINE_RELICS.get(r).get())); }
        @Override public void draw(MachineRelic r, IRecipeSlotsView v, GuiGraphics g, double mx, double my) {
            var font = Minecraft.getInstance().font; whole(g, machine(r)); arrow.draw(g, 90, 19);
            g.drawString(font, Component.translatable("starwrought.jei.relic", num(Math.round(r.work * com.daworld.starwrought.Config.relicTime() / 1200))), 2, 68, 0xFF606060, false);
        }
    }

    static final class ForgePage implements IRecipeCategory<ForgeRecipe> {
        private final IDrawable icon, slot, arrow;
        ForgePage(IGuiHelper g) { icon = g.createDrawableItemStack(new ItemStack(Reg.FORGE)); slot = g.getSlotDrawable(); arrow = g.getRecipeArrow(); }
        @Override public RecipeType<ForgeRecipe> getRecipeType() { return FORGE; }
        @Override public Component getTitle() { return Component.translatable("starwrought.jei.forging"); }
        @Override public IDrawable getIcon() { return icon; }
        @Override public int getWidth() { return 164; }
        @Override public int getHeight() { return 190; }
        @Override public void setRecipe(IRecipeLayoutBuilder b, ForgeRecipe r, IFocusGroup f) {
            for (int k = 0; k < 81; k++) { var s = b.addSlot(RecipeIngredientRole.INPUT, 2 + k % 9 * 18, 1 + k / 9 * 18).setBackground(slot, -1, -1); if (!r.at(k).isEmpty()) s.addIngredients(r.at(k)); }
            b.addSlot(RecipeIngredientRole.OUTPUT, 146, 169).setBackground(slot, -1, -1).addItemStack(r.result());
        }
        @Override public void draw(ForgeRecipe r, IRecipeSlotsView v, GuiGraphics g, double mx, double my) {
            var font = Minecraft.getInstance().font; arrow.draw(g, 116, 169);
            g.drawString(font, Component.translatable("starwrought.jei.power", num(r.power())), 2, 168, 0xFF606060, false); g.drawString(font, String.format("%.0f s", r.time() / 20f), 2, 179, 0xFF606060, false);
        }
    }
}
