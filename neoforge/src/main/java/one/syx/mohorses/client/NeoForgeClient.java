package one.syx.mohorses.client;

import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.particle.ParticleResources;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import one.syx.mohorses.ModConstants;
import one.syx.mohorses.item.AmuletTooltip;

/// Initializer class for NeoForge-specific client setup tasks
@Mod(value = ModConstants.MODID, dist = Dist.CLIENT)
public final class NeoForgeClient {
    public NeoForgeClient(IEventBus modBus, ModContainer modContainer) {
        modBus.addListener(EntityRenderersEvent.RegisterLayerDefinitions.class, event -> ClientRegistration.registerLayerDefinitions(event::registerLayerDefinition));
        modBus.addListener(RegisterEvent.class, event -> {
            event.register(ClientRegistries.PARTICLE_PROVIDER, helper -> ClientRegistration.registerParticles((type, provider) ->
                    helper.register(BuiltInRegistries.PARTICLE_TYPE.getKey(type), ParticleResources.instantiateSpriteParticleRegistration(type, provider::apply))));
            event.register(ClientRegistries.ENTITY_RENDERER, helper -> ClientRegistration.registerRenderers((type, renderer) ->
                    helper.register(EntityType.getKey(type), renderer)));
        });
        modBus.addListener(RegisterClientTooltipComponentFactoriesEvent.class, event -> event.register(AmuletTooltip.class, AmuletPreviewTooltip::new));
    }
}
