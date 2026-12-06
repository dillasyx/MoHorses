package one.syx.mohorses.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.DyeColor;
import one.syx.mohorses.ModConstants;
import one.syx.mohorses.client.model.MoHorseModel;
import one.syx.mohorses.entity.HorseKind;
import one.syx.mohorses.entity.MoHorse;
import org.jetbrains.annotations.Nullable;

/// The eyes of the magical horses: they shine in the colour of the horse and sparkle now and then. The texture is white,
/// with nothing on it but the eyes.
public class HorseEyesLayer extends RenderLayer<MoHorse, MoHorseModel> {
    private final MoHorseRenderer renderer;

    private static final ResourceLocation ADULT = ModConstants.id("textures/entity/eyes.png");
    // The Ghost Horse's texture is only half the size, it has neither horn nor wings
    private static final ResourceLocation ADULT_SMALL = ModConstants.id("textures/entity/eyes_small.png");

    public HorseEyesLayer(MoHorseRenderer renderer) {
        super(renderer);
        this.renderer = renderer;
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffers, int light, MoHorse horse, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        MoHorseRenderState state = this.renderer.state;
        if (state.isInvisible || state.showsZombieHorse)
            return;

        int color = color(state);

        if (color == 0)
            return;

        // Two sparkles that never meet the same way twice, short and bright
        float age = state.ageInTicks + state.sparkleOffset;
        float sparkle = Math.max(flash(age * 0.083F), flash(age * 0.131F + 2.0F) * 0.8F);
        float strength = (0.8F + Mth.sin(age * 0.1F) * 0.08F + sparkle * 0.3F) * (0.45F + 0.55F * state.darkness);

        if (state.displayedKind.isGhost())
            strength *= Math.min(1.0F, state.ghostOpacity * 2.0F);

        ResourceLocation texture = state.displayedKind == HorseKind.GHOST_HORSE ? ADULT_SMALL : ADULT;
        int tint = Colors.color(Mth.clamp(strength, 0.0F, 1.0F), Colors.lerp(sparkle * 0.75F, Colors.opaque(color), 0xFFFFFFFF));

        getParentModel().renderToBuffer(poseStack, buffers.getBuffer(RenderType.entityTranslucentEmissive(texture)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, tint);
    }

    /// Mostly 0, with a short peak of 1 each turn
    private static float flash(float angle) {
        float wave = Math.max(0.0F, Mth.sin(angle));
        float squared = wave * wave;

        return squared * squared * squared * squared * squared * squared;
    }

    /// 0 if its eyes don't shine
    private static int color(MoHorseRenderState state) {
        return switch (state.displayedKind) {
            case UNICORN -> 0xFFB43C;
            case FAIRY_HORSE -> fairyColor(state.fairyColor);
            case PEGASUS -> 0x6F9BFF;
            case DARK_PEGASUS -> 0xFF2A1C;
            case GHOST_HORSE -> 0x6FFFE6;
            case GHOST_PEGASUS -> 0x9FC8FF;
            default -> 0;
        };
    }

    private static int fairyColor(@Nullable DyeColor color) {
        if (color == null || color == DyeColor.WHITE)
            return 0xFFD36A;

        if (color == DyeColor.BLACK)
            return 0xA060FF;

        return color.getTextureDiffuseColor() & 0xFFFFFF;
    }
}
