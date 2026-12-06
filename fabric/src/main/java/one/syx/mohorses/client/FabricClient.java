package one.syx.mohorses.client;

import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.TooltipComponentCallback;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import one.syx.mohorses.item.AmuletTooltip;

/// Initializer class for Fabric-specific client setup tasks
public final class FabricClient implements ClientModInitializer {
    @SuppressWarnings("deprecation")
    @Override
    public void onInitializeClient() {
        ClientRegistration.registerLayerDefinitions((layer, definition) -> EntityModelLayerRegistry.registerModelLayer(layer, definition::get));
        ClientRegistration.registerParticles((type, provider) -> ParticleFactoryRegistry.getInstance().register(type, provider::apply));
        ClientRegistration.registerRenderers(EntityRendererRegistry::register);
        ClientRegistration.registerItemColors((color, item) -> ColorProviderRegistry.ITEM.register(color, item));
        ClientRegistration.registerItemProperties();
        TooltipComponentCallback.EVENT.register(data -> data instanceof AmuletTooltip amulet ? new AmuletPreviewTooltip(amulet) : null);
    }
}
