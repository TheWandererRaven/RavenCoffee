package com.thewandererraven.ravencoffee.block.blockentity;

import com.thewandererraven.ravencoffee.block.StackingMugsBlock;
import com.thewandererraven.ravencoffee.item.GeneralItemsRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

public class StackingMugsBlockEntity extends BlockEntity implements Container {
    public static final int CONTENTS_SLOT_COUNT = 9;
    public static final int SLOT_MAX_COUNT = 1;

    private NonNullList<ItemStack> items = NonNullList.withSize(CONTENTS_SLOT_COUNT, ItemStack.EMPTY);

    public StackingMugsBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(RavenCoffeeBlockEntitiesRegistry.STACKING_MUGS_BLOCK_ENTITY.get(), blockPos, blockState);
    }

    public int getCount() {
        int count = 0;
        for (ItemStack item : items) {
            if (!item.isEmpty()) count++;
        }
        return count;
    }

    private void updateBlockCount() {
        this.level.setBlockAndUpdate(
                this.worldPosition,
                this.getBlockState().setValue(StackingMugsBlock.MUGS_COUNT, this.getCount())
        );
    }

    // ================================================= CONTAINER =================================================

    public int getContainerSize() {
        return CONTENTS_SLOT_COUNT;
    }

    @Override
    public boolean isEmpty() {
        return this.getCount() == 0;
    }

    public void drops() {
        Containers.dropContents(this.level, this.worldPosition, this);
    }

    public boolean contains(ItemStack itemStack) {
        for (ItemStack item : items) {
            if (!itemStack.isEmpty())
                if(itemStack.is(item.getItem()) && itemStack.getDisplayName().getContents().equals(item.getDisplayName().getContents()))
                    return true;
        }
        return false;
    }

    public boolean containsItem(Item item) {
        for (ItemStack itemStack : items) {
            if (!item.equals(Items.AIR))
                if(itemStack.is(item))
                    return true;
        }
        return false;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack itemStack) {
        return canPlaceItem(itemStack);
    }

    public boolean canPlaceItem(ItemStack itemStack) {
        return (this.containsItem(itemStack.getItem()) && this.getCount() < 9) || (itemStack.is(GeneralItemsRegistry.COFFEE_MUG.get()) && isEmpty());
    }

    private boolean placeItem(ItemStack itemStack) {
        for(int i = 0; i < this.items.size(); i++) {
            ItemStack currentItem = this.items.get(i);
            if(currentItem.isEmpty()) {
                this.items.set(i, itemStack.copy());
                updateBlockCount();
                return true;
            }
        }
        return false;
    }

    public boolean placeItem(ItemStack originalStack, Player player) {
        boolean isOperationSuccessful = this.placeItem(originalStack.copyWithCount(1));
        if (!player.getAbilities().instabuild) {
            originalStack.consume(1, player);
        }
        return isOperationSuccessful;
    }

    public Item getItem() {
        return this.items.get(0).getItem();
    }

    @Override
    public ItemStack getItem(int slot) {
        return this.items.get(slot);
    }

    private static ItemStack duplicateItemWithCount(ItemStack originalStack, int newCount) {
        ItemStack newStack = originalStack.copy();
        newStack.setCount(newCount);
        return newStack;
    }

    @Override
    public ItemStack removeItem(int slot, int count) {
        ItemStack oldStack = this.items.get(slot);
        if(!oldStack.isEmpty()) {
            this.items.set(slot, ItemStack.EMPTY);
            updateBlockCount();
            return duplicateItemWithCount(oldStack, count);
        }
        return ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        ItemStack retVal = this.items.set(slot, ItemStack.EMPTY);
        updateBlockCount();
        return retVal;
    }

    @Override
    public void setItem(int slot, ItemStack itemStack) {
        this.items.set(slot, itemStack.copy());
        updateBlockCount();
    }

    @Override
    public boolean stillValid(Player p_18946_) {
        return true;
    }

    // ================================================= DATA =================================================

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.items = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, this.items, registries);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, this.items, registries);
    }

    @Override
    public void clearContent() {
        for(int i = 0; i < CONTENTS_SLOT_COUNT; i++ ) {
            this.items.set(i, ItemStack.EMPTY);
        }
    }
}
