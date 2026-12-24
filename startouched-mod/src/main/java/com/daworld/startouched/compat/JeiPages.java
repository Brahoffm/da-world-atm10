package com.daworld.startouched.compat;

import com.daworld.startouched.*;
import com.daworld.startouched.forge.StarRecipe;
import com.daworld.startouched.power.*;
import mezz.jei.api.*;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.*;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.*;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.registration.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

import java.util.*;

/** The five stars and the awakening in JEI. Only loaded when JEI is there. */
@JeiPlugin
public final class JeiPages implements IModPlugin {
    /** star 6 is the awakening */
    record Row(int star, int power, List<SizedIngredient> parts) { }
    static final RecipeType<Row> STAR = RecipeType.create(StarTouched.MODID, "star", Row.class);
    @Override public ResourceLocation getPluginUid() { return StarTouched.rl("jei"); }
    @Override public void registerCategories(IRecipeCategoryRegistration r) { r.addRecipeCategories(new Page(r.getJeiHelpers().getGuiHelper())); }
    @Override public void registerRecipes(IRecipeRegistration r) { List<Row> l = new ArrayList<>(); for (int n = 1; n <= StarTouched.STARS; n++) { StarRecipe q = StarRecipe.of(Minecraft.getInstance().level, n); if (q != null) l.add(new Row(n, q.power(), q.parts())); } l.add(new Row(StarTouched.STARS + 1, 0, List.of())); r.addRecipes(STAR, l); }
    @Override public void registerRecipeCatalysts(IRecipeCatalystRegistration r) { r.addRecipeCatalyst(new ItemStack(Reg.FORGE.get()), STAR); }

    static final class Page implements IRecipeCategory<Row> {
        private final IDrawable icon; private final IDrawableStatic slot, arrow;
        Page(IGuiHelper g) { icon = g.createDrawableItemStack(new ItemStack(Reg.FORGE.get())); slot = g.getSlotDrawable(); arrow = g.getRecipeArrow(); }
        @Override public RecipeType<Row> getRecipeType() { return STAR; }
        @Override public Component getTitle() { return StarTouched.tr("jei.star"); }
        @Override public IDrawable getIcon() { return icon; }
        @Override public int getWidth() { return 164; }
        @Override public int getHeight() { return 56; }
        private static ItemStack sword(int stars, Power last) { ItemStack s = new ItemStack(Items.NETHERITE_SWORD); for (int k = 0; k < stars; k++) s = Touch.add(s, last); return s; }
        /** the sword only stands for any weapon, so looking up a sword does not lead here */
        @Override public void setRecipe(IRecipeLayoutBuilder b, Row r, IFocusGroup f) {
            boolean wake = r.star > StarTouched.STARS; List<ItemStack> in = new ArrayList<>(), was = new ArrayList<>(), out = new ArrayList<>(); for (int q = 0; q <= (wake ? 0 : Power.Sort.STEPS); q++) for (Power p : Power.values()) { ItemStack w = sword(r.star - 1, p); in.add(new ItemStack(p.sort().item(q))); was.add(w); out.add(wake ? Touch.awaken(w) : Touch.add(w, p, q)); }
            var a = b.addSlot(RecipeIngredientRole.RENDER_ONLY, 5, 14).setBackground(slot, -1, -1).addItemStacks(was).addRichTooltipCallback((v, t) -> t.add(StarTouched.tr("jei.any"))); var c = b.addSlot(RecipeIngredientRole.INPUT, 25, 14).setBackground(slot, -1, -1);
            if (wake) c.addItemStack(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("starwrought", "black_hole_singularity")))); else c.addItemStacks(in); int x = 45; for (var p : r.parts) { b.addSlot(RecipeIngredientRole.INPUT, x, 14).setBackground(slot, -1, -1).addItemStacks(Arrays.asList(p.getItems())); x += 18; }
            var o = b.addSlot(RecipeIngredientRole.RENDER_ONLY, 140, 14).setBackground(slot, -1, -1).addItemStacks(out); if (wake) b.createFocusLink(a, o); else b.createFocusLink(a, c, o);
        }
        @Override public void draw(Row r, IRecipeSlotsView v, GuiGraphics g, double mx, double my) {
            var f = Minecraft.getInstance().font; boolean wake = r.star > StarTouched.STARS; arrow.draw(g, 108, 14); g.drawString(f, wake ? StarTouched.tr("awakened", "") : StarTouched.tr("jei.nth", r.star), 4, 2, 0xFF404040, false); Component t = wake ? StarTouched.tr("jei.awaken") : StarTouched.tr("jei.power", r.power / 1_000_000); g.drawString(f, t, 4, 36, 0xFF606060, false); if (!wake) g.drawString(f, StarTouched.tr("jei.kinds"), 4, 46, 0xFF808080, false);
        }
    }
}
