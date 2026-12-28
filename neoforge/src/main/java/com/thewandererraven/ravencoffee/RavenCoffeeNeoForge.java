package com.thewandererraven.ravencoffee;


import com.thewandererraven.ravencoffee.brew.CoffeeBrewEffectsManager;
import com.thewandererraven.ravencoffee.entitites.EntityTypesRegistry;
import com.thewandererraven.ravencoffee.item.properties.BrewVariantProperty;
import com.thewandererraven.ravencoffee.menu.MenusRegistry;
import com.thewandererraven.ravencoffee.networking.SyncBrewGuiDisplayCaffeinePayload;
import com.thewandererraven.ravencoffee.networking.SyncBrewGuiDisplayDurationsPayload;
import com.thewandererraven.ravencoffee.networking.SyncBrewGuiDisplayIconsPayload;
import com.thewandererraven.ravencoffee.platform.services.IBrewGuiDisplayHolder;
import com.thewandererraven.ravencoffee.screen.CoffeeBrewingStationScreen;
import com.thewandererraven.ravencoffee.screen.CoffeeGrinderScreen;
import com.thewandererraven.ravencoffee.util.RavenCoffeeGeneralUtils;
import com.thewandererraven.ravencoffee.worldgen.village.RavenCoffeeVillages;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterSelectItemModelPropertyEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@Mod(Constants.MOD_ID)
public class RavenCoffeeNeoForge {

    public RavenCoffeeNeoForge(IEventBus eventBus) {

        // This method is invoked by the NeoForge mod loader when it is ready
        // to load your mod. You can access NeoForge and Common code in this
        // project.

        // Use NeoForge to bootstrap the Common mod.
        Constants.LOG.info("Hello NeoForge world!");
        RavenCoffeeCommon.init();
    }

    @EventBusSubscriber(modid = Constants.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents {

        @SubscribeEvent
        public static void registerScreens(RegisterMenuScreensEvent event) {
            event.register(MenusRegistry.COFFEE_GRINDER.get(), CoffeeGrinderScreen::new);
            event.register(MenusRegistry.COFFEE_BREWING_STATION.get(), CoffeeBrewingStationScreen::new);
        }

        @SubscribeEvent
        public static void registerPayloads(RegisterPayloadHandlersEvent event) {
            final PayloadRegistrar registrar = event.registrar("1");

            registrar.playToClient(
                    SyncBrewGuiDisplayCaffeinePayload.TYPE,
                    SyncBrewGuiDisplayCaffeinePayload.STREAM_CODEC,
                    (payload, context) -> {
                        Minecraft client = Minecraft.getInstance();
                        IBrewGuiDisplayHolder holder = (IBrewGuiDisplayHolder) client.gui;
                        if(payload.caffeinePercentage() >= 0) {
                            holder.ravencoffee$getBrewGuiDisplayHolder().setCaffeinePercentage(payload.caffeinePercentage());
                        }
                        holder.ravencoffee$getBrewGuiDisplayHolder().setCaffeineOverload(payload.isOverloaded());
                    }
            );
            registrar.playToClient(
                    SyncBrewGuiDisplayDurationsPayload.TYPE,
                    SyncBrewGuiDisplayDurationsPayload.STREAM_CODEC,
                    (payload, context) -> {
                        Minecraft client = Minecraft.getInstance();
                        IBrewGuiDisplayHolder holder = (IBrewGuiDisplayHolder) client.gui;
                        holder.ravencoffee$getBrewGuiDisplayHolder().setCurrentActiveEffectsDurationSeconds(payload.activeEffectsDurations());
                        holder.ravencoffee$getBrewGuiDisplayHolder().setBrewTotalDurationSeconds(payload.totalDuration());
                    }
            );
            registrar.playToClient(
                    SyncBrewGuiDisplayIconsPayload.TYPE,
                    SyncBrewGuiDisplayIconsPayload.STREAM_CODEC,
                    (payload, context) -> {
                        Minecraft client = Minecraft.getInstance();
                        IBrewGuiDisplayHolder holder = (IBrewGuiDisplayHolder) client.gui;
                        holder.ravencoffee$getBrewGuiDisplayHolder().setActiveEffectIcons(payload.activeEffectIcons());
                        holder.ravencoffee$getBrewGuiDisplayHolder().setInactiveEffectIcons(payload.inactiveEffectIcons());
                    }
            );
        }

        @SubscribeEvent
        public static void registerSelectItemModelProperties(RegisterSelectItemModelPropertyEvent event) {
            event.register(
                    // The name to reference as the type
                    ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "brew_variant"),
                    // The map codec
                    BrewVariantProperty.TYPE
            );
        }

        @SubscribeEvent
        public static void registerEntityRenderer(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(
                    EntityTypesRegistry.MUFFIN.get(),
                    ThrownItemRenderer::new
            );
        }

        @SubscribeEvent
        public static void serverAboutToStart(ServerAboutToStartEvent event) {
            RavenCoffeeVillages.register(event.getServer());
        }
    }

    @EventBusSubscriber(modid = Constants.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
    public static class ClientNeoForgeEvents {
        @SubscribeEvent
        public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
            if(event.getEntity() instanceof ServerPlayer player) {
                CoffeeBrewEffectsManager manager = RavenCoffeeGeneralUtils.getCastCoffeeBrewEffectsManager(player);
                if(manager == null) {
                    Constants.LOG.warn("On player join event, no default coffee brew effects manager was found!");
                    return;
                }
                manager.sendAllInfoToClient();
            }
        }
    }
}