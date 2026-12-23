package one.syx.mohorses.mixin.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.core.Registry;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import one.syx.mohorses.client.renderer.DecayingZombieHorseRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/// Replaces the vanilla zombie horse renderer, to show the rotting stages. The renderers are in a registry, where an
/// entry can't be registered twice, so ours goes in instead of the vanilla one.
@Mixin(EntityRenderers.class)
public abstract class EntityRenderersMixin {
    @ModifyVariable(method = "register", at = @At("HEAD"), argsOnly = true)
    private static EntityRendererProvider<?> mohorses$decayingZombieHorse(EntityRendererProvider<?> renderer, Registry<EntityRendererProvider<?>> registry, EntityType<?> type) {
        return type == EntityTypes.ZOMBIE_HORSE ? (EntityRendererProvider<AbstractHorse>)DecayingZombieHorseRenderer::new : renderer;
    }
}
