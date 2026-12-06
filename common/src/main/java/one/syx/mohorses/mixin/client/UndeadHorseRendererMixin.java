package one.syx.mohorses.mixin.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.UndeadHorseRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import one.syx.mohorses.entity.VanillaHorseEssences;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/// Shows the look a horse that an essence is changing flickers to (see VanillaHorseEssences.flickerTexture)
@Mixin(UndeadHorseRenderer.class)
public abstract class UndeadHorseRendererMixin {
    @Inject(method = "getTextureLocation(Lnet/minecraft/world/entity/animal/horse/AbstractHorse;)Lnet/minecraft/resources/ResourceLocation;", at = @At("HEAD"), cancellable = true)
    private void mohorses$flicker(AbstractHorse horse, CallbackInfoReturnable<ResourceLocation> cir) {
        ResourceLocation flicker = VanillaHorseEssences.flickerTexture(horse, Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true));

        if (flicker != null)
            cir.setReturnValue(flicker);
    }
}
