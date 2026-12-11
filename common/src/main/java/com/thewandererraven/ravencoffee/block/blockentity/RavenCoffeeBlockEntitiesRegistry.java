package com.thewandererraven.ravencoffee.block.blockentity;

import com.thewandererraven.ravencoffee.Constants;
import com.thewandererraven.ravencoffee.block.BlocksRegistry;
import com.thewandererraven.ravencoffee.platform.Services;
import com.thewandererraven.ravencoffee.registry.RegistryObject;
import com.thewandererraven.ravencoffee.registry.RegistryProvider;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class RavenCoffeeBlockEntitiesRegistry {
    public static final RegistryProvider<BlockEntityType<?>> BLOCK_ENTITIES = RegistryProvider.get(Registries.BLOCK_ENTITY_TYPE, Constants.MOD_ID);

    public static final String _stacking_mugs_block_entity_id = "stacking_mugs_block_entity";
    public static final RegistryObject<BlockEntityType<StackingMugsBlockEntity>> STACKING_MUGS_BLOCK_ENTITY =
            BLOCK_ENTITIES.register(_stacking_mugs_block_entity_id, () -> Services.REGISTRY_UTIL.createBlockEntityType(
                    StackingMugsBlockEntity::new,
                    BlocksRegistry.STACKING_MUGS.get()
            ));

    public static void init() {

    }
}
