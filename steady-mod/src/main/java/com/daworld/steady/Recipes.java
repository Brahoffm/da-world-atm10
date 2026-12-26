package com.daworld.steady;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.resources.ResourceLocation;

import java.lang.ref.WeakReference;
import java.lang.reflect.*;
import java.util.*;

/**
 * JEI makes its recipe lists anew for every world, some hundreds of megabytes. Dozens of mods remember a part of the old ones, and then all of it stays.
 * Instead of asking each of them to forget, the old lists are emptied once JEI has stopped using them: what is still remembered then weighs next to nothing.
 */
@JeiPlugin
public final class Recipes implements IModPlugin {
    private static WeakReference<IJeiRuntime> now; private static final List<WeakReference<IJeiRuntime>> old = new ArrayList<>();
    @Override public ResourceLocation getPluginUid() { return ResourceLocation.fromNamespaceAndPath("steadystar", "recipes"); }
    @Override public void onRuntimeAvailable(IJeiRuntime rt) { now = new WeakReference<>(rt); Menu.later = Recipes::empty; }
    @Override public void onRuntimeUnavailable() { if (now != null) old.add(now); now = null; }

    /** on a tick, so JEI is through with stopping */
    private static void empty() {
        if (old.isEmpty() || Boolean.getBoolean("steadystar.keep")) return;
        for (var r : old) { IJeiRuntime rt = r.get(); if (rt == null || now != null && now.get() == rt) continue; try { long t = System.nanoTime(); int[] n = {0}; walk(rt, n, Collections.newSetFromMap(new IdentityHashMap<>())); SteadyStar.LOG.info("Steady Star: emptied {} of JEI's old lists, in {} ms", n[0], (System.nanoTime() - t) / 1_000_000); } catch (Throwable t) { SteadyStar.LOG.warn("Steady Star: JEI's old lists are left alone, because of {}", t.toString()); } }
        old.clear();
    }
    /** what leads to the lists, and the lists themselves. Nothing else of JEI is touched: bookmarks, history and settings live on from world to world */
    private static final Map<String, List<String>> THROUGH = Map.of(
        "library.runtime.JeiRuntime", List.of("recipeManager", "ingredientManager", "guiRuntime"),
        "library.recipes.RecipeManager", List.of("internal"),
        "library.recipes.RecipeManagerInternal", List.of("recipeTypeDataMap", "recipeMaps"),
        "library.recipes.collect.RecipeMap", List.of("recipeTable", "ingredientUidToCategoryMap", "categoryCatalystUidToRecipeCategoryMap"),
        "library.ingredients.IngredientManager", List.of("registeredIngredients"),
        "library.ingredients.RegisteredIngredients", List.of("typeToInfo"),
        "library.ingredients.IngredientInfo", List.of("ingredientIndex"),
        "library.load.registration.RegisteredGuiRuntime", List.of("recipesGui", "ingredientFilter"),
        "gui.recipes.RecipesGui", List.of("logic"),
        "gui.ingredients.IngredientFilterApi", List.of("ingredientFilter"));
    private static final Map<String, List<String>> EMPTY = Map.of(
        "library.recipes.RecipeManagerInternal", List.of("recipeCategoriesVisibleCache"),
        "library.recipes.collect.RecipeTypeDataMap", List.of("uidMap"),
        "library.recipes.collect.RecipeIngredientTable", List.of("map"),
        "library.recipes.collect.IngredientUidIndex", List.of("rows"),
        "library.ingredients.RegisteredIngredientIndex", List.of("ingredientsByUid", "ingredientsByGroupingUid"),
        "gui.recipes.RecipeGuiLogic", List.of("state", "cachedRecipeCategory", "cachedRecipeLayoutsWithButtons"),
        "gui.recipes.NavigationHistory", List.of("backwardHistory", "forwardHistory"),
        "gui.ingredients.IngredientFilter", List.of("ingredientListCached", "elementInfoCache", "dirtyIngredients"),
        "gui.search.ElementSearch", List.of("prefixedSearchables", "combinedSearchables", "allElements"));

    private static void walk(Object o, int[] n, Set<Object> seen) throws IllegalAccessException {
        if (o == null || !seen.add(o)) return;
        if (o instanceof Map<?, ?> m) { for (Object v : m.values()) walk(v, n, seen); return; }
        String c = o.getClass().getName(); if (!c.startsWith("mezz.jei.")) return; c = c.substring(9);
        for (Field f : o.getClass().getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers())) continue;
            boolean go = THROUGH.getOrDefault(c, List.of()).contains(f.getName()) || c.equals("gui.recipes.RecipeGuiLogic") && f.getName().equals("stateHistory") || c.equals("gui.ingredients.IngredientFilter") && f.getName().equals("elementSearch");
            boolean gone = EMPTY.getOrDefault(c, List.of()).contains(f.getName()); if (!go && !gone) continue;
            f.setAccessible(true); if (go) { walk(f.get(o), n, seen); continue; }
            // a new empty one, not clear(): some of these lists belong to other mods
            Class<?> t = f.getType(); Object fresh = t == Map.class ? new HashMap<>() : t == List.class ? new ArrayList<>() : t == Set.class ? new HashSet<>() : t == Deque.class ? new ArrayDeque<>() : null;
            if (fresh == null && Modifier.isFinal(f.getModifiers())) continue;
            f.set(o, f.getName().endsWith("Cached") || f.getName().endsWith("VisibleCache") ? null : fresh); n[0]++;
        }
    }
}
