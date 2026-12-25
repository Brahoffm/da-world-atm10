package com.daworld.ironstar.client;

import com.daworld.ironstar.IronStar;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.resources.ResourceLocation;

/** Development only, not in the jar: lets our tours open JEI's pages and type into its search. */
@JeiPlugin
public final class DevJei implements IModPlugin {
    @Override public ResourceLocation getPluginUid() { return ResourceLocation.fromNamespaceAndPath(IronStar.MODID, "dev"); }
    @Override public void onRuntimeAvailable(IJeiRuntime rt) {
        DevTour.filter = rt.getIngredientFilter()::setFilterText;
        DevTour.jei = (s, make) -> rt.getRecipesGui().show(rt.getJeiHelpers().getFocusFactory().createFocus(make ? RecipeIngredientRole.OUTPUT : RecipeIngredientRole.CATALYST, VanillaTypes.ITEM_STACK, s));
    }
}
