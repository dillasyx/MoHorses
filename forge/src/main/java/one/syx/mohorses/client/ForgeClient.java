package one.syx.mohorses.client;

import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleResources;
import net.minecraft.core.WritableRegistry;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.RegisterEvent;
import one.syx.mohorses.ModConstants;
import one.syx.mohorses.item.AmuletTooltip;

/// Initializer class for Forge-specific client setup tasks
@Mod.EventBusSubscriber(modid = ModConstants.MODID, value = Dist.CLIENT)
public final class ForgeClient {
    /// Register the model layers of the horse shapes
    @SubscribeEvent
    public static void registerLayerDefinitions(final EntityRenderersEvent.RegisterLayerDefinitions event) {
        ClientRegistration.registerLayerDefinitions(event::registerLayerDefinition);
    }

    /// Register the particle providers and the entity renderers
    @SubscribeEvent
    public static void registerClientObjects(final RegisterEvent event) {
        if (event.getRegistryKey().equals(ClientRegistries.PARTICLE_PROVIDER)) {
            WritableRegistry<ParticleProvider<?>> registry = (WritableRegistry<ParticleProvider<?>>)event.<ParticleProvider<?>>getVanillaRegistry();

            ClientRegistration.registerParticles((type, provider) -> ParticleResources.register(registry, type, provider::apply));
        }

        event.register(ClientRegistries.ENTITY_RENDERER, helper -> ClientRegistration.registerRenderers((type, renderer) ->
                helper.register(EntityType.getKey(type), renderer)));
    }

    /// Register the preview of the animal in a full amulet
    @SubscribeEvent
    public static void registerTooltipComponents(final RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(AmuletTooltip.class, AmuletPreviewTooltip::new);
    }
}
