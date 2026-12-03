package com.thewandererraven.ravencoffee.recipe;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class CoffeeGrindingRecipe implements Recipe<CoffeeGrindingRecipeInput> {

    private final List<Ingredient> ingredients;
    private final ItemStack result;

    public CoffeeGrindingRecipe(List<Ingredient> ingredients, ItemStack result) {
        this.ingredients = ingredients;
        this.result = result;
    }

    public List<Ingredient> getIngredients() {
        return ingredients;
    }

    public ItemStack getResult() {
        return result;
    }

    @Override
    public boolean matches(CoffeeGrindingRecipeInput recipeInput, Level level) {
        List<ItemStack> currentItems = recipeInput.ingredients().stream().filter(stack -> !stack.isEmpty()).toList();
        IntArrayList matchedIngredients = new IntArrayList();
        for(Ingredient ingredient : this.ingredients) {
            if(matchedIngredients.size() >= this.ingredients.size())
                return false;
            boolean ingHasInput = false;
            for(int i = 0; i < currentItems.size(); i++) {
                if(matchedIngredients.contains(i))
                    continue;
                if(ingredient.test(currentItems.get(i))) {
                    matchedIngredients.add(i);
                    ingHasInput = true;
                    break;
                }
            }
            if(!ingHasInput)
                return false;
        }
        return matchedIngredients.size() == currentItems.size();
    }

    @Override
    public ItemStack assemble(CoffeeGrindingRecipeInput coffeeGrindingRecipeInput, HolderLookup.Provider provider) {
        return this.result.copy();
    }

    @Override
    public RecipeSerializer<? extends Recipe<CoffeeGrindingRecipeInput>> getSerializer() {
        return RecipesRegistry.COFFEE_GRINDING_SERIALIZER.get();
    }

    @Override
    public RecipeType<? extends Recipe<CoffeeGrindingRecipeInput>> getType() {
        return RecipesRegistry.COFFEE_GRINDING.get();
    }

    @Override
    public PlacementInfo placementInfo() {
        return PlacementInfo.NOT_PLACEABLE;
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        // TODO: Check later https://docs.neoforged.net/docs/resources/server/recipes/custom/#recipe-book-information
        return null;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }
}
