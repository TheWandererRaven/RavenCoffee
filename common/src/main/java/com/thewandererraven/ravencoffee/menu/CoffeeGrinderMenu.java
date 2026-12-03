package com.thewandererraven.ravencoffee.menu;

import com.thewandererraven.ravencoffee.menu.slots.CoffeeGrinderResultSlot;
import com.thewandererraven.ravencoffee.recipe.CoffeeGrindingRecipe;
import com.thewandererraven.ravencoffee.recipe.CoffeeGrindingRecipeInput;
import com.thewandererraven.ravencoffee.recipe.RecipesRegistry;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.*;

import java.util.Optional;

public class CoffeeGrinderMenu extends AbstractContainerMenu {
    public static final int INGREDIENT_SLOTS_COUNT = 2;

    private final SimpleContainer resultContainer = new SimpleContainer(1);
    private final SimpleContainer ingredientsContainer = new SimpleContainer(INGREDIENT_SLOTS_COUNT);
    private Player player;
    private CoffeeGrindingRecipe currentRecipe;

    public CoffeeGrinderMenu(int syncId, Inventory playerInventory) {
        super(MenusRegistry.COFFEE_GRINDER.get(), syncId);
        this.player = playerInventory.player;
        this.currentRecipe = null;

        addSlot(new CoffeeGrinderResultSlot(this.resultContainer, 0, RESULT_SLOT_POS_X, RESULT_SLOT_POS_Y, this));

        for(int i = 0; i < INGREDIENT_SLOTS_COUNT; i++)
            addSlot(new Slot(
                    this.ingredientsContainer,
                    i,
                    INGREDIENT_SLOT_POS_X,
                    INGREDIENT_SLOT_POS_Y + ((INGREDIENT_SLOT_Y_SPACING + INGREDIENT_SLOT_HEIGHT) * i)
                    )
            );

        addStandardInventorySlots(playerInventory, PLAYER_INVENTORY_XPOS, PLAYER_INVENTORY_YPOS);
        this.ingredientsContainer.addListener(this::slotsChanged);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int originSlotIndex) {
        if(this.slots.get(originSlotIndex).getItem().isEmpty())
            return ItemStack.EMPTY;

        boolean movedSuccessfully = true;

        ItemStack stackToMove = this.slots.get(originSlotIndex).getItem();

        // ------------------------------------------------------ from the RESULT SLOT
        if(originSlotIndex == RESULT_SLOT_START_INDEX) {
            if (player.level().isClientSide() || this.currentRecipe == null)
                return ItemStack.EMPTY;
            //int countToMove = this.calculateMaxCraftableCount();
            ItemStack resultStack = stackToMove.copy();
            if(!this.moveItemStackTo(resultStack, PLAYER_HOTBAR_START_INDEX, PLAYER_HOTBAR_END_INDEX, true))
                if(!this.moveItemStackTo(resultStack, PLAYER_INV_START_INDEX, PLAYER_HOTBAR_START_INDEX, true))
                    movedSuccessfully = false;
            if(movedSuccessfully)
                consumeIngredients(1);
        }
        // ------------------------------------------------------ from any CRAFTING SLOTS
        else if(originSlotIndex < PLAYER_INV_START_INDEX) {
            if(!this.moveItemStackTo(stackToMove, PLAYER_INV_START_INDEX, PLAYER_HOTBAR_START_INDEX, false))
                if(!this.moveItemStackTo(stackToMove, PLAYER_HOTBAR_START_INDEX, PLAYER_HOTBAR_END_INDEX, false))
                    movedSuccessfully = false;
        }
        // ------------------------------------------------------ from PLAYER INVENTORY
        else {
            if (!this.moveItemStackTo(stackToMove, INGREDIENTS_SLOTS_START_INDEX, PLAYER_INV_START_INDEX, false))
                if (originSlotIndex < PLAYER_HOTBAR_START_INDEX) { // Aka: it's in the player inventory (not hotbar)
                    if (!this.moveItemStackTo(stackToMove, PLAYER_HOTBAR_START_INDEX, PLAYER_HOTBAR_END_INDEX, false))
                        movedSuccessfully = false;
                } else { // the only remaining slots are the ones from the hotbar
                    if (!this.moveItemStackTo(stackToMove, PLAYER_INV_START_INDEX, PLAYER_HOTBAR_START_INDEX, false))
                        movedSuccessfully = false;
                }
        }

        if(movedSuccessfully) {
            this.updateResultSlot();
            return stackToMove;
        } else {
            return ItemStack.EMPTY;
        }
    }

    private int calculateMaxCraftableCount() {
        int minStackSize = 64;
        for (ItemStack ingStack : this.ingredientsContainer) {
            if(ingStack.isEmpty())
                continue;
            if(ingStack.getCount() < minStackSize)
                minStackSize = ingStack.getCount();
        }
        return (minStackSize * (this.currentRecipe != null ? this.currentRecipe.getResult().getCount() : 1));
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (!player.level().isClientSide()) {
            this.clearContainer(player, this.ingredientsContainer);
        }
    }

    @Override
    public void slotsChanged(Container container) {
        this.updateResultSlot();
    }

    public void updateResultSlot() {
        if(player.level() instanceof ServerLevel serverLevel) {
            ItemStack resultStack = ItemStack.EMPTY;
            if(!this.ingredientsContainer.isEmpty()) {
                CoffeeGrindingRecipeInput recipeInput = new CoffeeGrindingRecipeInput(this.ingredientsContainer.getItems());
                Optional<RecipeHolder<CoffeeGrindingRecipe>> optional = serverLevel.recipeAccess().getRecipeFor(RecipesRegistry.COFFEE_GRINDING.get(), recipeInput, serverLevel);
                if(optional.isPresent()) {
                    this.currentRecipe = optional.get().value();
                    resultStack = this.currentRecipe.assemble(recipeInput, serverLevel.registryAccess());
                } else {
                    this.currentRecipe = null;
                }
            }
            this.resultContainer.setItem(0, resultStack);
        }
    }

    public void consumeIngredients(int count) {
        //int realCount = (int) Math.floor((double) count / (this.currentRecipe != null ? this.currentRecipe.getResult().getCount() : 1));
        for(int i = 0; i < this.ingredientsContainer.getContainerSize(); i++) {
            ItemStack stack = this.ingredientsContainer.getItem(i);
            if(stack.is(Items.MILK_BUCKET) || stack.is(Items.WATER_BUCKET)) {
                this.ingredientsContainer.setItem(i, new ItemStack(Items.BUCKET));
            } else if(!stack.isEmpty()) {
                stack.shrink(count);
            }
        }
        //this.updateResultSlot();
    }

    private static final int RESULT_SLOT_START_INDEX = 0;
    private static final int INGREDIENTS_SLOTS_START_INDEX = 1;
    private static final int GRINDER_SLOTS_COUNT = 3;

    private static final int PLAYER_INV_START_INDEX = GRINDER_SLOTS_COUNT;
    private static final int PLAYER_HOTBAR_START_INDEX = GRINDER_SLOTS_COUNT + 27;
    private static final int PLAYER_HOTBAR_END_INDEX = PLAYER_HOTBAR_START_INDEX + 9;

        // ########################### POSITIONS ###########################

    private static final int PLAYER_HOTBAR_XPOS = 8;
    private static final int PLAYER_HOTBAR_YPOS = 142;
    private static final int PLAYER_INVENTORY_XPOS = 8;
    private static final int PLAYER_INVENTORY_YPOS = 84;

    private static final int RESULT_SLOT_POS_X = 116;
    private static final int RESULT_SLOT_POS_Y = 35;

    private static final int INGREDIENT_SLOT_POS_X = 56;
    private static final int INGREDIENT_SLOT_Y_SPACING = 3;
    private static final int INGREDIENT_SLOT_HEIGHT = 16;
    private static final int INGREDIENT_SLOT_POS_Y = 25;

    private static final int SLOT_X_SPACING = 18;
    private static final int SLOT_Y_SPACING = 18;
}
