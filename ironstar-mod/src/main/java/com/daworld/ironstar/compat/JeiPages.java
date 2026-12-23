package com.daworld.ironstar.compat;

import com.daworld.ironstar.Reg;
import com.daworld.ironstar.Reg3;
import com.daworld.ironstar.Reg4;
import com.daworld.ironstar.Reg5;
import com.daworld.ironstar.IronStar;
import com.daworld.ironstar.machine.Making;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.registration.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.ItemLike;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Recipe pages in JEI, and a page for everything that is found instead of made. Only loaded when JEI is there. */
@JeiPlugin
public final class JeiPages implements IModPlugin {
    static final Map<Making.Kind, RecipeType<Making>> PAGE = new EnumMap<>(Making.Kind.class);
    static { for (Making.Kind k : Making.Kind.values()) PAGE.put(k, RecipeType.create(IronStar.MODID, k.id, Making.class)); }
    static ItemLike machine(Making.Kind k) { return switch (k) { case CRUCIBLE -> Reg.CRUCIBLE; case BENCH -> Reg.BENCH; case CRUSHER -> Reg.CRUSHER; case KILN -> Reg.KILN; case GRINDER -> Reg.POWERED_CRUSHER; case WIRE -> Reg.WIRE_MILL; case PRESS -> Reg.PRESS; case WASHER -> Reg.WASHER; case COMPRESSOR -> Reg.COMPRESSOR; default -> Reg3.CONTROLLER; }; }

    @Override public ResourceLocation getPluginUid() { return IronStar.rl("jei"); }
    @Override public void registerCategories(IRecipeCategoryRegistration r) { for (Making.Kind k : Making.Kind.values()) r.addRecipeCategories(new Page(k, r.getJeiHelpers().getGuiHelper())); }
    @Override public void registerRecipes(IRecipeRegistration r) {
        for (Making.Kind k : Making.Kind.values()) r.addRecipes(PAGE.get(k), Making.all(Minecraft.getInstance().level, k).stream().map(RecipeHolder::value).toList());
        for (ItemLike i : List.of(Reg.SEEP.bucket(), Reg.BOGSALT, Reg.BOGLIGHT, Reg.STONE.get("tarstone"), Reg.KILN, Reg.QUARTZ, Reg.PRESSIUM_ORE, Reg.AMBER, Reg.STONE.get("hushstone"), Reg.CRUDE.bucket(), Reg.GAS.bucket(), Reg.BRINE.bucket(), Reg.CONTROLLER, Reg.TANK, Reg.CINDER, Reg3.CONTROLLER, Reg3.DUSKIUM_ORE, Reg3.DUSKIUM, Reg3.HUSK, Reg3.PITCHSTONE, Reg3.COREMELT.bucket(), Reg3.PITCH_URANIUM, Reg4.REACTOR_CONTROLLER, Reg4.DUSKWATER.bucket(), Reg4.SPENT, Reg5.CONTROLLER_ITEM, Reg5.ABYSSITE, Reg5.HEART, com.daworld.ironstar.Reg6.CONTROLLER_ITEM, com.daworld.ironstar.Reg6.COREGLASS, com.daworld.ironstar.Reg6.RAW, com.daworld.ironstar.Reg6.SHARD, com.daworld.ironstar.Reg6.CRUST, com.daworld.ironstar.Reg6.DUST, com.daworld.ironstar.Reg7.CONTROLLER_ITEM, com.daworld.ironstar.Reg7.SHALE.bucket(), com.daworld.ironstar.Reg7.LITHIUM.bucket(), com.daworld.ironstar.Reg7.NEBULA.bucket(), com.daworld.ironstar.Reg7.FAULTLIGHT.bucket(), com.daworld.ironstar.Reg7.MOON, com.daworld.ironstar.Reg7.SEED, com.daworld.ironstar.Reg7.EMBER)) r.addIngredientInfo(i, Component.translatable("ironstar.found." + net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(i.asItem()).getPath()));
    }
    @Override public void registerRecipeCatalysts(IRecipeCatalystRegistration r) { for (Making.Kind k : Making.Kind.values()) r.addRecipeCatalyst(new ItemStack(machine(k)), PAGE.get(k)); r.addRecipeCatalyst(new ItemStack(Reg.POWERED_CRUSHER), PAGE.get(Making.Kind.CRUSHER)); r.addRecipeCatalyst(new ItemStack(Reg3.AUTO_BENCH), PAGE.get(Making.Kind.BENCH)); r.addRecipeCatalyst(new ItemStack(Reg.KILN), mezz.jei.api.constants.RecipeTypes.BLASTING); }

    @Override public void onRuntimeAvailable(mezz.jei.api.runtime.IJeiRuntime rt) { com.daworld.ironstar.client.GuideScreen.jei = (s, make) -> rt.getRecipesGui().show(rt.getJeiHelpers().getFocusFactory().createFocus(make ? RecipeIngredientRole.OUTPUT : RecipeIngredientRole.INPUT, mezz.jei.api.constants.VanillaTypes.ITEM_STACK, s)); com.daworld.ironstar.client.DevTour.jei = (s, make) -> rt.getRecipesGui().show(rt.getJeiHelpers().getFocusFactory().createFocus(make ? RecipeIngredientRole.OUTPUT : RecipeIngredientRole.CATALYST, mezz.jei.api.constants.VanillaTypes.ITEM_STACK, s)); }

    static final class Page implements IRecipeCategory<Making> {
        private final Making.Kind kind; private final IDrawable icon; private final IDrawableStatic slot, arrow;
        Page(Making.Kind k, IGuiHelper g) { kind = k; icon = g.createDrawableItemStack(new ItemStack(machine(k))); slot = g.getSlotDrawable(); arrow = g.getRecipeArrow(); }
        @Override public RecipeType<Making> getRecipeType() { return PAGE.get(kind); }
        @Override public Component getTitle() { return Component.translatable("ironstar.jei." + kind.id); }
        @Override public IDrawable getIcon() { return icon; }
        @Override public int getWidth() { return 160; }
        @Override public int getHeight() { return 34; }
        @Override public void setRecipe(IRecipeLayoutBuilder b, Making r, IFocusGroup f) {
            int x = 1;
            for (var i : r.in()) { b.addSlot(RecipeIngredientRole.INPUT, x, 9).setBackground(slot, -1, -1).addItemStacks(Arrays.asList(i.getItems())); x += 18; }
            for (var q : r.liquids()) buckets(b, RecipeIngredientRole.INPUT, q.getFluids()); buckets(b, RecipeIngredientRole.OUTPUT, r.pours(), r.also());
            for (var q : r.liquids()) { b.addSlot(RecipeIngredientRole.INPUT, x, 9).setBackground(slot, -1, -1).setFluidRenderer(q.amount(), false, 16, 16).addIngredients(NeoForgeTypes.FLUID_STACK, Arrays.asList(q.getFluids())); x += 18; }
            if (r.hammer()) b.addSlot(RecipeIngredientRole.CATALYST, x, 9).setBackground(slot, -1, -1).addItemStack(new ItemStack(Reg.HAMMER.get()));
            if (!r.result().isEmpty()) b.addSlot(RecipeIngredientRole.OUTPUT, r.extra().isEmpty() ? 139 : 121, 9).setBackground(slot, -1, -1).addItemStack(r.result());
            if (!r.extra().isEmpty()) b.addSlot(RecipeIngredientRole.OUTPUT, 139, 9).setBackground(slot, -1, -1).addItemStack(r.extra()).addRichTooltipCallback((v, t) -> t.add(Component.translatable("ironstar.jei.chance", Math.round(r.chance() * 100))));
            if (!r.pours().isEmpty()) b.addSlot(RecipeIngredientRole.OUTPUT, r.result().isEmpty() ? 139 : 121, 9).setBackground(slot, -1, -1).setFluidRenderer(r.pours().getAmount(), false, 16, 16).addIngredient(NeoForgeTypes.FLUID_STACK, r.pours());
            if (!r.also().isEmpty()) b.addSlot(RecipeIngredientRole.OUTPUT, 121, 9).setBackground(slot, -1, -1).setFluidRenderer(r.also().getAmount(), false, 16, 16).addIngredient(NeoForgeTypes.FLUID_STACK, r.also());
        }
        /** so that looking up a bucket finds what is done with the liquid */
        private static void buckets(mezz.jei.api.gui.builder.IRecipeLayoutBuilder b, RecipeIngredientRole role, net.neoforged.neoforge.fluids.FluidStack... all) { for (var f : all) if (!f.isEmpty()) { ItemStack s = new ItemStack(f.getFluid().getBucket()); if (!s.isEmpty()) b.addInvisibleIngredients(role).addItemStack(s); } }
        @Override public void draw(Making r, IRecipeSlotsView v, GuiGraphics g, double mx, double my) {
            arrow.draw(g, 96, 9); if (!r.extra().isEmpty()) { var c = net.minecraft.client.Minecraft.getInstance().font; String t = Math.round(r.chance() * 100) + "%"; g.drawString(c, t, 156 - c.width(t), 27, 0xFF808080, false); } if (kind == Making.Kind.BENCH) return;
            var font = Minecraft.getInstance().font; Component t = kind == Making.Kind.CRUSHER ? Component.translatable("ironstar.jei.turns", r.time()) : Component.translatable("ironstar.jei.seconds", r.time() / 20);
            g.drawString(font, t, 108 - font.width(t) / 2, 26, 0xFF6A6A6A, false);
        }
    }
}
