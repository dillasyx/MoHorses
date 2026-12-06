package one.syx.mohorses.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import one.syx.mohorses.ModConstants;
import one.syx.mohorses.item.AmuletTooltip;

/// Initializer class for NeoForge-specific client setup tasks
@Mod(value = ModConstants.MODID, dist = Dist.CLIENT)
public final class NeoForgeClient {
    public NeoForgeClient(IEventBus modBus, ModContainer modContainer) {
        modBus.addListener(EntityRenderersEvent.RegisterLayerDefinitions.class, event -> ClientRegistration.registerLayerDefinitions(event::registerLayerDefinition));
        modBus.addListener(RegisterParticleProvidersEvent.class, event -> ClientRegistration.registerParticles((type, provider) -> event.registerSpriteSet(type, provider::apply)));
        modBus.addListener(EntityRenderersEvent.RegisterRenderers.class, event -> ClientRegistration.registerRenderers(event::registerEntityRenderer));
        modBus.addListener(RegisterClientTooltipComponentFactoriesEvent.class, event -> event.register(AmuletTooltip.class, AmuletPreviewTooltip::new));
        modBus.addListener(RegisterColorHandlersEvent.Item.class, event -> ClientRegistration.registerItemColors((color, item) -> event.register(color, item)));
        modBus.addListener(FMLClientSetupEvent.class, event -> event.enqueueWork(ClientRegistration::registerItemProperties));
    }
}
