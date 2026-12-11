package com.thewandererraven.ravencoffee.block;

import com.thewandererraven.ravencoffee.Constants;
import com.thewandererraven.ravencoffee.registry.RegistryObject;
import com.thewandererraven.ravencoffee.registry.RegistryProvider;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;

public class BlocksRegistry {
    public static final RegistryProvider<Block> BLOCKS = RegistryProvider.get(Registries.BLOCK, Constants.MOD_ID);

    public static final String _brownie_block_id = "brownie_block";
    public static final RegistryObject<Block> BROWNIE_BLOCK =
            BLOCKS.register(_brownie_block_id, () -> new Block(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(
                            Registries.BLOCK,
                            ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, _brownie_block_id)
                    ))
                    .forceSolidOn()
                    .pushReaction(PushReaction.NORMAL)
                    .sound(SoundType.WOOL)
                    .destroyTime(0.5F)
            ));

    public static final String _rosca_de_reyes_id = "rosca_de_reyes";
    public static final RegistryObject<Block> ROSCA_DE_REYES =
            BLOCKS.register(_rosca_de_reyes_id, () -> new RoscaDeReyesBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(
                            Registries.BLOCK,
                            ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, _rosca_de_reyes_id)
                    ))
                    .forceSolidOn()
                    .noOcclusion()
                    .pushReaction(PushReaction.DESTROY)
                    .sound(SoundType.WOOL)
                    .destroyTime(0.5F),
                    2,
                    1.5f
            ));

    public static final String _tiramisu_id = "tiramisu";
    public static final RegistryObject<Block> TIRAMISU =
            BLOCKS.register(_tiramisu_id, () -> new TiramisuBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(
                            Registries.BLOCK,
                            ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, _tiramisu_id)
                    ))
                    .forceSolidOn()
                    .noOcclusion()
                    .pushReaction(PushReaction.DESTROY)
                    .sound(SoundType.WOOL)
                    .destroyTime(0.5F),
                    2,
                    1.5f
            ));

    public static final String _coffee_grinder_id = "coffee_grinder";
    public static final RegistryObject<Block> COFFEE_GRINDER =
            BLOCKS.register(_coffee_grinder_id, () -> new CoffeeGrinderBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(
                            Registries.BLOCK,
                            ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, _coffee_grinder_id)
                    ))
                    .forceSolidOn()
                    .pushReaction(PushReaction.NORMAL)
                    .sound(SoundType.WOOD)
                    .destroyTime(0.8F)
            ));

    public static final String _coffee_machine_id = "coffee_machine";
    public static final RegistryObject<Block> COFFEE_MACHINE =
            BLOCKS.register(_coffee_machine_id, () -> new CoffeeMachineBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(
                            Registries.BLOCK,
                            ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, _coffee_machine_id)
                    ))
                    .forceSolidOn()
                    .pushReaction(PushReaction.NORMAL)
                    .sound(SoundType.METAL)
                    .destroyTime(0.8F)
                    //.noOcclusion() //nonOpaque()????
            ));

    public static final String _coffee_brewing_station_id = "coffee_brewing_station";
    public static final RegistryObject<Block> COFFEE_BREWING_STATION =
            BLOCKS.register(_coffee_brewing_station_id, () -> new CoffeeBrewingStation(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(
                            Registries.BLOCK,
                            ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, _coffee_brewing_station_id)
                    ))
                    .forceSolidOn()
                    .pushReaction(PushReaction.NORMAL)
                    .sound(SoundType.WOOD)
                    .destroyTime(1.0F)
            ));

    public static final String _coffee_tree_leaves_id = "coffee_tree_leaves";
    public static final RegistryObject<Block> COFFEE_TREE_LEAVES =
            BLOCKS.register(_coffee_tree_leaves_id, () -> new CoffeeTreeLeavesBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(
                            Registries.BLOCK,
                            ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, _coffee_tree_leaves_id)
                    ))
                    .forceSolidOn()
                    .pushReaction(PushReaction.DESTROY)
                    .sound(SoundType.CHERRY_LEAVES)
                    .destroyTime(0.15F)
                    .ignitedByLava()
                    .noOcclusion()
                    //.randomTicks()
            ));

    public static final String _coffee_tree_trunk_id = "coffee_tree_trunk";
    public static final RegistryObject<Block> COFFEE_TREE_TRUNK =
            BLOCKS.register(_coffee_tree_trunk_id, () -> new CoffeeTreeTrunkBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(
                            Registries.BLOCK,
                            ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, _coffee_tree_trunk_id)
                    ))
                    .forceSolidOn()
                    .pushReaction(PushReaction.DESTROY)
                    .sound(SoundType.WOOD)
                    .destroyTime(0.3F)
                    .ignitedByLava()
            ));

    public static final String _stacking_mugs_id = "stacking_mugs";
    public static final RegistryObject<Block> STACKING_MUGS =
            BLOCKS.register(_stacking_mugs_id, () -> new StackingMugsBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(
                            Registries.BLOCK,
                            ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, _stacking_mugs_id)
                    ))
                    .forceSolidOn()
                    .pushReaction(PushReaction.DESTROY)
                    .sound(SoundType.DECORATED_POT)
                    .instabreak()
            ));

    public static void init() {

    }
}
