package com.thewandererraven.ravencoffee.recipe;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;

import java.util.List;

public record CoffeeGrindingRecipeInput(List<ItemStack> ingredients) implements RecipeInput {
    @Override
    public ItemStack getItem(int i) {
        ItemStack foundStack = this.ingredients().get(i);
        if(foundStack == null)
            foundStack = ItemStack.EMPTY;
        return foundStack;
    }

    @Override
    public int size() {
        return 2;
    }
}
