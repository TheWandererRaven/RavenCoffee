package com.thewandererraven.ravencoffee.item;

import com.thewandererraven.ravencoffee.Constants;
import com.thewandererraven.ravencoffee.block.BlocksRegistry;
import com.thewandererraven.ravencoffee.block.StackingMugsBlock;
import com.thewandererraven.ravencoffee.block.blockentity.StackingMugsBlockEntity;
import com.thewandererraven.ravencoffee.registry.RegistryObject;
import com.thewandererraven.ravencoffee.registry.RegistryProvider;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

public class GeneralItemsRegistry {
    public static final RegistryProvider<Item> ITEMS = RegistryProvider.get(Registries.ITEM, Constants.MOD_ID);

    public static final String _coffee_mug_id = "coffee_mug";
    public static final RegistryObject<Item> COFFEE_MUG =
            ITEMS.register(_coffee_mug_id, () -> new BlockItem(
                    BlocksRegistry.STACKING_MUGS.get(),
                    new Item.Properties().setId(ResourceKey.create(
                            Registries.ITEM,
                            ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, _coffee_mug_id)
                    ))
            ) {

                @Override
                protected boolean canPlace(BlockPlaceContext context, BlockState state) {
                    boolean stackMugsCheck = true;
                    BlockState placedOnBlock = context.getLevel().getBlockState(context.getClickedPos());
                    if(placedOnBlock.getBlock().equals(BlocksRegistry.STACKING_MUGS.get()))
                        stackMugsCheck = placedOnBlock.getValue(StackingMugsBlock.MUGS_COUNT) >= 9;
                    return stackMugsCheck && super.canPlace(context, state);
                }

                @Override
                public InteractionResult place(BlockPlaceContext context) {
                    boolean isStackingMugsBlock = context.getLevel().getBlockState(context.getClickedPos()).is(BlocksRegistry.STACKING_MUGS.get());
                    // Yes, I could make my own place method and no reuse the one from the parent, but I rather use as much as I can from the OG code
                    if (!isStackingMugsBlock) {
                        if (super.place(context).equals(InteractionResult.FAIL))
                            return InteractionResult.FAIL;
                    }
                    if (context.getLevel().getBlockEntity(context.getClickedPos()) instanceof StackingMugsBlockEntity blockEntity) {
                        ItemStack itemInHand = context.getItemInHand();
                        if (itemInHand.is(this) && blockEntity.canPlaceItem(itemInHand)) {
                            ItemStack newStack = itemInHand.copyWithCount(1);
                            if (context.getPlayer() != null) {
                                blockEntity.placeItem(newStack, context.getPlayer());
                                if(isStackingMugsBlock)
                                    StackingMugsBlock.playPlaceSound(context.getLevel().getBlockState(context.getClickedPos()), context.getClickedPos(), context.getLevel(), context.getPlayer());
                            }
                        }
                        return InteractionResult.SUCCESS_SERVER;
                    }
                    return InteractionResult.PASS;
                }
            });

    public static final String _coffee_brew_id = "coffee_brew";
    public static final RegistryObject<Item> COFFEE_BREW =
            ITEMS.register(_coffee_brew_id, () -> new CoffeeBrewItem(new Item.Properties()
                    .setId(ResourceKey.create(
                            Registries.ITEM,
                            ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, _coffee_brew_id)
                    )).component(DataComponents.CONSUMABLE, Consumables.DEFAULT_DRINK)
                    .usingConvertsTo(COFFEE_MUG.get())
            ));

    // ############################################### BASIC COFFEE STUFF ##############################################
    public static final String _coffee_cherries_id = "coffee_cherries";
    public static final RegistryObject<Item> COFFEE_CHERRIES =
            ITEMS.register(_coffee_cherries_id, () -> new BlockItem(BlocksRegistry.COFFEE_TREE_TRUNK.get(),
                    new Item.Properties()
                    .setId(ResourceKey.create(
                            Registries.ITEM,
                            ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, _coffee_cherries_id)
                    ))
                    .food((new FoodProperties.Builder())
                            .nutrition(1)
                            .saturationModifier(0.05f)
                            .build()
                    )
            ));

    public static final String _coffee_beans_id = "coffee_beans";
    public static final RegistryObject<Item> COFFEE_BEANS =
            ITEMS.register(_coffee_beans_id, () -> new Item(new Item.Properties()
                    .setId(ResourceKey.create(
                            Registries.ITEM,
                            ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, _coffee_beans_id)
                    ))
            ));

    public static final String _roasted_coffee_beans_id = "roasted_coffee_beans";
    public static final RegistryObject<Item> ROASTED_COFFEE_BEANS =
            ITEMS.register(_roasted_coffee_beans_id, () -> new Item(new Item.Properties()
                    .setId(ResourceKey.create(
                            Registries.ITEM,
                            ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, _roasted_coffee_beans_id)
                    ))
            ));

    public static final String _magma_coffee_beans_id = "magma_coffee_beans";
    public static final RegistryObject<Item> MAGMA_COFFEE_BEANS =
            ITEMS.register(_magma_coffee_beans_id, () -> new Item(new Item.Properties()
                    .setId(ResourceKey.create(
                            Registries.ITEM,
                            ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, _magma_coffee_beans_id)
                    ))
            ));

    // ############################################### COFFEE INGREDIENTS ##############################################

    public static final String _ground_coffee_id = "ground_coffee";
    public static final RegistryObject<Item> GROUND_COFFEE =
            ITEMS.register(_ground_coffee_id, () -> new BoneMealItem(new Item.Properties()
                    .setId(ResourceKey.create(
                            Registries.ITEM,
                            ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, _ground_coffee_id)
                    ))
            ));

    public static final String _ground_magma_coffee_id = "ground_magma_coffee";
    public static final RegistryObject<Item> GROUND_MAGMA_COFFEE =
            ITEMS.register(_ground_magma_coffee_id, () -> new Item(new Item.Properties()
                    .setId(ResourceKey.create(
                            Registries.ITEM,
                            ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, _ground_magma_coffee_id)
                    ))
            ));

    // ############################################### FOODSTUFF ##############################################
    public static final String _popchorus_coffee_id = "popchorus";
    // TODO: Create popchorus food item
    public static final RegistryObject<Item> POPCHORUS =
            ITEMS.register(_popchorus_coffee_id, () -> new Item(new Item.Properties()
                    .setId(ResourceKey.create(
                            Registries.ITEM,
                            ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, _popchorus_coffee_id)
                    ))
                    .food((new FoodProperties.Builder())
                            .nutrition(12)
                            .saturationModifier(0.15f)
                            .build(),
                            Consumables.CHORUS_FRUIT
                    )
            ));
    public static final String _muffin_id = "muffin";
    public static final RegistryObject<Item> MUFFIN =
            ITEMS.register(_muffin_id, () -> new MuffinItem(new Item.Properties()
                    .setId(ResourceKey.create(
                            Registries.ITEM,
                            ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, _muffin_id)
                    ))
                    .food((new FoodProperties.Builder())
                            .nutrition(2)
                            .saturationModifier(0.5f/2f)
                            .build()
                    )
            ));

    public static final String _melon_pan_id = "melon_pan";
    public static final RegistryObject<Item> MELON_PAN =
            ITEMS.register(_melon_pan_id, () -> new Item(new Item.Properties()
                    .setId(ResourceKey.create(
                            Registries.ITEM,
                            ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, _melon_pan_id)
                    ))
                    .food((new FoodProperties.Builder())
                            .nutrition(7)
                            .saturationModifier(0.8f/2f)
                            .build()
                    )
            ));

    public static final String _coffee_eclair_id = "coffee_eclair";
    public static final RegistryObject<Item> COFFEE_ECLAIR =
            ITEMS.register(_coffee_eclair_id, () -> new Item(new Item.Properties()
                    .setId(ResourceKey.create(
                            Registries.ITEM,
                            ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, _coffee_eclair_id)
                    ))
                    .food((new FoodProperties.Builder())
                            .nutrition(3)
                            .saturationModifier(0.1f/2f)
                            .build()
                    )
            ));

    public static final String _brownie_id = "brownie";
    public static final RegistryObject<Item> BROWNIE =
            ITEMS.register(_brownie_id, () -> new Item(new Item.Properties()
                    .setId(ResourceKey.create(
                            Registries.ITEM,
                            ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, _brownie_id)
                    ))
                    .food((new FoodProperties.Builder())
                            .nutrition(2)
                            .saturationModifier(0.4f/2f)
                            .build()
                    )
            ));

    public static final String _tiramisu_slice_id = "tiramisu_slice";
    public static final RegistryObject<Item> TIRAMISU_SLICE =
            ITEMS.register(_tiramisu_slice_id, () -> new Item(new Item.Properties()
                    .setId(ResourceKey.create(
                            Registries.ITEM,
                            ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, _tiramisu_slice_id)
                    ))
                    .food((new FoodProperties.Builder())
                            .nutrition(2)
                            .saturationModifier(0.5f/2f)
                            .build()
                    )
            ));

    public static final String _ham_sandwich_id = "ham_sandwich";
    public static final RegistryObject<Item> HAM_SANDWICH =
            ITEMS.register(_ham_sandwich_id, () -> new Item(new Item.Properties()
                    .setId(ResourceKey.create(
                            Registries.ITEM,
                            ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, _ham_sandwich_id)
                    ))
                    .food((new FoodProperties.Builder())
                            .nutrition(8)
                            .saturationModifier(0.9f/2f)
                            .build()
                    )
            ));

    public static final String _beef_sandwich_id = "beef_sandwich";
    public static final RegistryObject<Item> BEEF_SANDWICH =
            ITEMS.register(_beef_sandwich_id, () -> new Item(new Item.Properties()
                    .setId(ResourceKey.create(
                            Registries.ITEM,
                            ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, _beef_sandwich_id)
                    ))
                    .food((new FoodProperties.Builder())
                            .nutrition(11)
                            .saturationModifier(1.4f/2f)
                            .build()
                    )
            ));

    public static final String _chicken_sandwich_id = "chicken_sandwich";
    public static final RegistryObject<Item> CHICKEN_SANDWICH =
            ITEMS.register(_chicken_sandwich_id, () -> new Item(new Item.Properties()
                    .setId(ResourceKey.create(
                            Registries.ITEM,
                            ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, _chicken_sandwich_id)
                    ))
                    .food((new FoodProperties.Builder())
                            .nutrition(9)
                            .saturationModifier(1.2f/2f)
                            .build()
                    )
            ));

    public static final String _croissant_id = "croissant";
    public static final RegistryObject<Item> CROISSANT =
            ITEMS.register(_croissant_id, () -> new Item(new Item.Properties()
                    .setId(ResourceKey.create(
                            Registries.ITEM,
                            ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, _croissant_id)
                    ))
                    .food((new FoodProperties.Builder())
                            .nutrition(5)
                            .saturationModifier(1.2f/2f)
                            .build()
                    )
            ));

    public static final String _ham_croissant_id = "ham_croissant";
    public static final RegistryObject<Item> HAM_CROISSANT =
            ITEMS.register(_ham_croissant_id, () -> new Item(new Item.Properties()
                    .setId(ResourceKey.create(
                            Registries.ITEM,
                            ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, _ham_croissant_id)
                    ))
                    .food((new FoodProperties.Builder())
                            .nutrition(8)
                            .saturationModifier(0.9f/2f)
                            .build()
                    )
            ));

    public static final String _beef_croissant_id = "beef_croissant";
    public static final RegistryObject<Item> BEEF_CROISSANT =
            ITEMS.register(_beef_croissant_id, () -> new Item(new Item.Properties()
                    .setId(ResourceKey.create(
                            Registries.ITEM,
                            ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, _beef_croissant_id)
                    ))
                    .food((new FoodProperties.Builder())
                            .nutrition(11)
                            .saturationModifier(1.4f/2f)
                            .build()
                    )
            ));

    public static final String _chicken_croissant_id = "chicken_croissant";
    public static final RegistryObject<Item> CHICKEN_CROISSANT =
            ITEMS.register(_chicken_croissant_id, () -> new Item(new Item.Properties()
                    .setId(ResourceKey.create(
                            Registries.ITEM,
                            ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, _chicken_croissant_id)
                    ))
                    .food((new FoodProperties.Builder())
                            .nutrition(9)
                            .saturationModifier(1.2f/2f)
                            .build()
                    )
            ));

    public static final String _bagel_id = "bagel";
    public static final RegistryObject<Item> BAGEL =
            ITEMS.register(_bagel_id, () -> new Item(new Item.Properties()
                    .setId(ResourceKey.create(
                            Registries.ITEM,
                            ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, _bagel_id)
                    ))
                    .food((new FoodProperties.Builder())
                            .nutrition(7)
                            .saturationModifier(1.2f/2f)
                            .build()
                    )
            ));

    public static final String _ham_bagel_id = "ham_bagel";
    public static final RegistryObject<Item> HAM_BAGEL =
            ITEMS.register(_ham_bagel_id, () -> new Item(new Item.Properties()
                    .setId(ResourceKey.create(
                            Registries.ITEM,
                            ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, _ham_bagel_id)
                    ))
                    .food((new FoodProperties.Builder())
                            .nutrition(10)
                            .saturationModifier(0.9f/2f)
                            .build()
                    )
            ));

    public static final String _beef_bagel_id = "beef_bagel";
    public static final RegistryObject<Item> BEEF_BAGEL =
            ITEMS.register(_beef_bagel_id, () -> new Item(new Item.Properties()
                    .setId(ResourceKey.create(
                            Registries.ITEM,
                            ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, _beef_bagel_id)
                    ))
                    .food((new FoodProperties.Builder())
                            .nutrition(13)
                            .saturationModifier(1.4f/2f)
                            .build()
                    )
            ));

    public static final String _chicken_bagel_id = "chicken_bagel";
    public static final RegistryObject<Item> CHICKEN_BAGEL =
            ITEMS.register(_chicken_bagel_id, () -> new Item(new Item.Properties()
                    .setId(ResourceKey.create(
                            Registries.ITEM,
                            ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, _chicken_bagel_id)
                    ))
                    .food((new FoodProperties.Builder())
                            .nutrition(11)
                            .saturationModifier(1.2f/2f)
                            .build()
                    )
            ));

    // ############################################### COFFEE BLOCK ITEMS ################################################

    public static final String _brownie_block_item_id = "brownie_block";
    public static final RegistryObject<Item> BROWNIE_BLOCK_ITEM =
            ITEMS.register(_brownie_block_item_id, () -> new BlockItem(
                    BlocksRegistry.BROWNIE_BLOCK.get(),
                    new Item.Properties()
                            .setId(ResourceKey.create(
                                    Registries.ITEM,
                                    ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, _brownie_block_item_id)
                            ))
                            .food((new FoodProperties.Builder())
                                    .nutrition(11)
                                    .saturationModifier(1.2f/2f)
                                    .build(),
                            Consumables.defaultFood()
                                    .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.SLOWNESS, 5 * 60 * 20, 5))).build()
                            ).component(DataComponents.LORE,new ItemLore(generateComponentTranslatableByItemId(_brownie_block_item_id, true)))
            ));

    public static final String _rosca_de_reyes_id = "rosca_de_reyes";
    public static final RegistryObject<Item> ROSCA_DE_REYES =
            ITEMS.register(_rosca_de_reyes_id, () -> new BlockItem(
                    BlocksRegistry.ROSCA_DE_REYES.get(),
                    new Item.Properties()
                            .setId(ResourceKey.create(
                                    Registries.ITEM,
                                    ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, _rosca_de_reyes_id)
                            ))
                            .component(DataComponents.LORE,new ItemLore(generateComponentTranslatableByItemId(_rosca_de_reyes_id, true)))
            ));

    public static final String _tiramisu_id = "tiramisu";
    public static final RegistryObject<Item> TIRAMISU =
            ITEMS.register(_tiramisu_id, () -> new BlockItem(
                    BlocksRegistry.TIRAMISU.get(),
                    new Item.Properties()
                            .setId(ResourceKey.create(
                                    Registries.ITEM,
                                    ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, _tiramisu_id)
                            ))
            ));

    public static final String _coffee_machine_item_id = "coffee_machine";
    public static final RegistryObject<Item> COFFEE_MACHINE_ITEM =
            ITEMS.register(_coffee_machine_item_id, () -> new BlockItem(
                    BlocksRegistry.COFFEE_MACHINE.get(),
                    new Item.Properties()
                            .setId(ResourceKey.create(
                                    Registries.ITEM,
                                    ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, _coffee_machine_item_id)
                            ))
            ));

    public static final String _coffee_brewing_station_id = "coffee_brewing_station";
    public static final RegistryObject<Item> COFFEE_BREWING_STATION =
            ITEMS.register(_coffee_brewing_station_id, () -> new BlockItem(
                    BlocksRegistry.COFFEE_BREWING_STATION.get(),
                    new Item.Properties()
                            .setId(ResourceKey.create(
                                    Registries.ITEM,
                                    ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, _coffee_brewing_station_id)
                            ))
            ));

    public static final String _coffee_grinder_item_id = "coffee_grinder";
    public static final RegistryObject<Item> COFFEE_GRINDER_ITEM =
            ITEMS.register(_coffee_grinder_item_id, () -> new BlockItem(
                    BlocksRegistry.COFFEE_GRINDER.get(),
                    new Item.Properties()
                            .setId(ResourceKey.create(
                                    Registries.ITEM,
                                    ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, _coffee_grinder_item_id)
                            ))
            ));

    public static final String _debug_mug_id = "debug_mug";
    public static final RegistryObject<Item> DEBUG_MUG =
            ITEMS.register(_debug_mug_id, () -> new DebugMug(new Item.Properties()
                    .setId(ResourceKey.create(
                            Registries.ITEM,
                            ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, _debug_mug_id)
                    ))
            ));

    public static List<Component> generateComponentTranslatableByItemId(String itemId) {
        return generateComponentTranslatableByItemId(itemId, false);
    }

    public static List<Component> generateComponentTranslatableByItemId(String itemId, boolean isItemDescription) {
        return List.of(Component.translatable("item." + Constants.MOD_ID + "." + itemId + (isItemDescription ? ".desc" : "")));
    }

    public static List<Component> generateMultiLineByItemId(String itemId, int numberOfLines) {
        List<Component> components =  new ArrayList<Component>();
        for(int i = 0; i < numberOfLines; i++)
            components.add(Component.translatable("item." + Constants.MOD_ID + "." + itemId + ".desc." + i));
        return components;
    }

    public static void init() {

    }
}
