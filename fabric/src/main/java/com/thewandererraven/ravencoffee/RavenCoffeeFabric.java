package com.thewandererraven.ravencoffee;

import com.thewandererraven.ravencoffee.brew.CoffeeBrewEffectsManager;
import com.thewandererraven.ravencoffee.networking.SyncBrewGuiDisplayCaffeinePayload;
import com.thewandererraven.ravencoffee.networking.SyncBrewGuiDisplayDurationsPayload;
import com.thewandererraven.ravencoffee.networking.SyncBrewGuiDisplayIconsPayload;
import com.thewandererraven.ravencoffee.util.RavenCoffeeGeneralUtils;
import com.thewandererraven.ravencoffee.worldgen.RavenCoffeeWorldPlacedFeatures;
import com.thewandererraven.ravencoffee.worldgen.village.RavenCoffeeVillages;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.GenerationStep;

public class RavenCoffeeFabric implements ModInitializer {
    
    @Override
    public void onInitialize() {
        
        // This method is invoked by the Fabric mod loader when it is ready
        // to load your mod. You can access Fabric and Common code in this
        // project.

        // Use Fabric to bootstrap the Common mod.
        Constants.LOG.info("Hello Fabric world!");
        RavenCoffeeCommon.init();
        BiomeModifications.addFeature(
                BiomeSelectors.tag(BiomeTags.IS_SAVANNA).or(BiomeSelectors.includeByKey(Biomes.SPARSE_JUNGLE)).or(BiomeSelectors.includeByKey(Biomes.BAMBOO_JUNGLE)),
                GenerationStep.Decoration.VEGETAL_DECORATION,
                RavenCoffeeWorldPlacedFeatures.COFFEE_TREE_REGULAR_BIOME_PATCH
        );
        BiomeModifications.addFeature(
                BiomeSelectors.includeByKey(Biomes.JUNGLE),
                GenerationStep.Decoration.VEGETAL_DECORATION,
                RavenCoffeeWorldPlacedFeatures.COFFEE_TREE_DENSE_BIOME_PATCH
        );
        PayloadTypeRegistry.playS2C().register(SyncBrewGuiDisplayIconsPayload.TYPE, SyncBrewGuiDisplayIconsPayload.STREAM_CODEC);
        PayloadTypeRegistry.playS2C().register(SyncBrewGuiDisplayDurationsPayload.TYPE, SyncBrewGuiDisplayDurationsPayload.STREAM_CODEC);
        PayloadTypeRegistry.playS2C().register(SyncBrewGuiDisplayCaffeinePayload.TYPE, SyncBrewGuiDisplayCaffeinePayload.STREAM_CODEC);

        ServerPlayConnectionEvents.JOIN.register((listener, sender, server) -> {
            ServerPlayer player = listener.player;
            CoffeeBrewEffectsManager manager = RavenCoffeeGeneralUtils.getCastCoffeeBrewEffectsManager(player);
            if(manager == null) {
                Constants.LOG.warn("On player join event, no default coffee brew effects manager was found!");
                return;
            }
            manager.sendAllInfoToClient();
        });

        ServerLifecycleEvents.SERVER_STARTING.register(RavenCoffeeVillages::register);
    }
}
