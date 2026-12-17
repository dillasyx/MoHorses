package one.syx.mohorses.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import one.syx.mohorses.ModConstants;
import one.syx.mohorses.client.model.MaggotModel;
import one.syx.mohorses.entity.MaggotEntity;

public class MaggotRenderer extends MobRenderer<MaggotEntity, MaggotModel> {
    private static final ResourceLocation TEXTURE = ModConstants.id("textures/entity/maggot.png");

    public MaggotRenderer(EntityRendererProvider.Context context) {
        super(context, new MaggotModel(context.bakeLayer(MaggotModel.LAYER)), 0.3F);
    }

    @Override
    public void render(MaggotEntity maggot, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffers, int light) {
        poseStack.pushPose();

        // Drawn mirrored (the guide book), near and far would be swapped: flip the depth back, as for the horses
        if (MoHorseRenderer.isMirrored(poseStack))
            poseStack.scale(1.0F, 1.0F, -1.0F);

        super.render(maggot, entityYaw, partialTicks, poseStack, buffers, light);
        poseStack.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(MaggotEntity maggot) {
        return TEXTURE;
    }
}
