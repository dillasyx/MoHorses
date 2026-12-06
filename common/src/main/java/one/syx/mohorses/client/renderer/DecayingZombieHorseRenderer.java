package one.syx.mohorses.client.renderer;

import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.UndeadHorseRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.animal.horse.ZombieHorse;
import one.syx.mohorses.ModConstants;
import one.syx.mohorses.entity.ZombieHorseDecay;

/// The vanilla zombie horse renderer, showing how far the horse has rotted (see [ZombieHorseDecay])
public class DecayingZombieHorseRenderer extends UndeadHorseRenderer {
    public DecayingZombieHorseRenderer(EntityRendererProvider.Context context) {
        super(context, ModelLayers.ZOMBIE_HORSE);
    }

    @Override
    public ResourceLocation getTextureLocation(AbstractHorse horse) {
        int stage = horse instanceof ZombieHorse zombieHorse ? ZombieHorseDecay.stageOf(zombieHorse) : 0;

        if (stage <= 0)
            return super.getTextureLocation(horse);

        return ModConstants.id("textures/entity/zombie_horse/decay_" + Math.min(stage, ZombieHorseDecay.STAGES) + ".png");
    }
}
