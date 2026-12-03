package com.thewandererraven.ravencoffee.menu.slots;

import com.thewandererraven.ravencoffee.menu.CoffeeBrewingStationMenu;
import com.thewandererraven.ravencoffee.menu.CoffeeGrinderMenu;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class CoffeeGrinderResultSlot extends Slot {
    private final CoffeeGrinderMenu menu;
    public CoffeeGrinderResultSlot(Container container, int slot, int x, int y, CoffeeGrinderMenu menu) {
        super(container, slot, x, y);
        this.menu = menu;
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return false;
    }

    @Override
    public void onTake(Player player, ItemStack stack) {
        super.onTake(player, stack);
        menu.consumeIngredients(stack.getCount());
    }
}
