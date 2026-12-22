package com.thewandererraven.ravencoffee.worldgen.village;

import com.mojang.datafixers.util.Pair;
import com.thewandererraven.ravencoffee.Constants;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;

import java.util.ArrayList;

public class RavenCoffeeVillages {

    public static void register(MinecraftServer server) {
        // Seed for Testing: 1.
        int coffeeShopsWeight = 10;
        int coffeeShopEntrancesWeight = 2;//RavenCoffeeFabric.CONFIG.generateCoffeeShops() ? RavenCoffeeFabric.CONFIG.coffeeShopsRarity() : 0;

        // DESERT VILLAGE
        addToPool(server.registryAccess(),
                ResourceLocation.withDefaultNamespace("village/desert/houses"),
                ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "village/desert/houses/desert_coffee_lounge"),
                StructureTemplatePool.Projection.RIGID,
                coffeeShopsWeight
        );
        addToPool(server.registryAccess(),
                ResourceLocation.withDefaultNamespace("village/desert/streets"),
                ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "village/desert/streets/coffee_lounge_entrance"),
                StructureTemplatePool.Projection.TERRAIN_MATCHING,
                coffeeShopEntrancesWeight
        );

        // PLAINS VILLAGE
        addToPool(server.registryAccess(),
                ResourceLocation.withDefaultNamespace("village/plains/houses"),
                ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "village/plains/houses/plains_coffee_lounge"),
                StructureTemplatePool.Projection.RIGID,
                coffeeShopsWeight
        );
        addToPool(server.registryAccess(),
                ResourceLocation.withDefaultNamespace("village/plains/streets"),
                ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "village/plains/streets/coffee_lounge_entrance"),
                StructureTemplatePool.Projection.TERRAIN_MATCHING,
                coffeeShopEntrancesWeight
        );

        // SAVANNA VILLAGE
        addToPool(server.registryAccess(),
                ResourceLocation.withDefaultNamespace("village/savanna/decor"),
                ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "village/savanna/savanna_coffee_tree_fenced_1"),
                StructureTemplatePool.Projection.RIGID,
                3
        );
        addToPool(server.registryAccess(),
                ResourceLocation.withDefaultNamespace("village/savanna/decor"),
                ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "village/savanna/savanna_coffee_tree_fenced_2"),
                StructureTemplatePool.Projection.RIGID,
                2
        );
        addToPool(server.registryAccess(),
                ResourceLocation.withDefaultNamespace("village/savanna/houses"),
                ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "village/savanna/houses/savanna_coffee_lounge"),
                StructureTemplatePool.Projection.RIGID,
                coffeeShopsWeight
        );
        addToPool(server.registryAccess(),
                ResourceLocation.withDefaultNamespace("village/savanna/streets"),
                ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "village/savanna/streets/coffee_lounge_entrance"),
                StructureTemplatePool.Projection.TERRAIN_MATCHING,
                coffeeShopEntrancesWeight
        );

        // SNOWY VILLAGE
        addToPool(server.registryAccess(),
                ResourceLocation.withDefaultNamespace("village/snowy/houses"),
                ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "village/snowy/houses/snowy_coffee_lounge"),
                StructureTemplatePool.Projection.RIGID,
                coffeeShopsWeight
        );
        addToPool(server.registryAccess(),
                ResourceLocation.withDefaultNamespace("village/snowy/streets"),
                ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "village/snowy/streets/coffee_lounge_entrance"),
                StructureTemplatePool.Projection.TERRAIN_MATCHING,
                coffeeShopEntrancesWeight
        );

        // TAIGA VILLAGE
        addToPool(server.registryAccess(),
                ResourceLocation.withDefaultNamespace("village/taiga/houses"),
                ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "village/taiga/houses/taiga_coffee_lounge"),
                StructureTemplatePool.Projection.RIGID,
                coffeeShopsWeight
        );
        addToPool(server.registryAccess(),
                ResourceLocation.withDefaultNamespace("village/taiga/streets"),
                ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "village/taiga/streets/coffee_lounge_entrance"),
                StructureTemplatePool.Projection.TERRAIN_MATCHING,
                coffeeShopEntrancesWeight
        );
    }

    public static void addToPool(RegistryAccess registryAccess, ResourceLocation poolId, ResourceLocation structureId, StructureTemplatePool.Projection projection, int weight) {
        StructureTemplatePool pool = registryAccess.lookupOrThrow(Registries.TEMPLATE_POOL).getOrThrow(ResourceKey.create(Registries.TEMPLATE_POOL, poolId)).value();

        StructurePoolElement element = StructurePoolElement.legacy(structureId.toString()).apply(projection);

        pool.rawTemplates = new ArrayList<>(pool.rawTemplates);
        pool.rawTemplates.add(Pair.of(element, weight));

        for(int i = 0; i < weight; i++)
            pool.templates.add(element);

        pool.maxSize = Integer.MIN_VALUE;
    }
}
