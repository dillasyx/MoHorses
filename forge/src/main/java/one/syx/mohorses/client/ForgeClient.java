package one.syx.mohorses.client;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.common.Mod;
import one.syx.mohorses.ModConstants;
import one.syx.mohorses.item.AmuletTooltip;

/// Initializer class for Forge-specific client setup tasks
@Mod.EventBusSubscriber(modid = ModConstants.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ForgeClient {
    /// Register the model layers of the horse shapes
    @SubscribeEvent
    public static void registerLayerDefinitions(final EntityRenderersEvent.RegisterLayerDefinitions event) {
        ClientRegistration.registerLayerDefinitions(event::registerLayerDefinition);
    }

    /// Register the particle providers
    @SubscribeEvent
    public static void registerParticles(final RegisterParticleProvidersEvent event) {
        ClientRegistration.registerParticles((type, provider) -> event.registerSpriteSet(type, provider::apply));
    }

    /// Register the entity renderers
    @SubscribeEvent
    public static void registerRenderers(final EntityRenderersEvent.RegisterRenderers event) {
        ClientRegistration.registerRenderers(event::registerEntityRenderer);
    }

    /// Register the preview of the animal in a full amulet
    @SubscribeEvent
    public static void registerTooltipComponents(final RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(AmuletTooltip.class, AmuletPreviewTooltip::new);
    }

    /// Tint the fairy spawn egg in the colour of its fairy
    @SubscribeEvent
    public static void registerItemColors(final RegisterColorHandlersEvent.Item event) {
        ClientRegistration.registerItemColors((color, item) -> event.register(color, item));
    }

    /// Show whether an amulet holds an animal
    @SubscribeEvent
    public static void clientSetup(final FMLClientSetupEvent event) {
        event.enqueueWork(ClientRegistration::registerItemProperties);
    }
}
