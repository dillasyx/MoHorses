package one.syx.mohorses.client.renderer;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import one.syx.mohorses.ModConstants;
import one.syx.mohorses.client.model.MaggotModel;
import one.syx.mohorses.entity.MaggotEntity;

public class MaggotRenderer extends MobRenderer<MaggotEntity, MaggotRenderState, MaggotModel> {
    private static final Identifier TEXTURE = ModConstants.id("textures/entity/maggot.png");

    public MaggotRenderer(EntityRendererProvider.Context context) {
        super(context, new MaggotModel(context.bakeLayer(MaggotModel.LAYER)), 0.3F);
    }

    @Override
    public MaggotRenderState createRenderState() {
        return new MaggotRenderState();
    }

    @Override
    public void extractRenderState(MaggotEntity maggot, MaggotRenderState state, float partialTick) {
        super.extractRenderState(maggot, state, partialTick);
        state.wiggleTicks = maggot.wiggleTicks() - partialTick;
    }

    @Override
    public Identifier getTextureLocation(MaggotRenderState state) {
        return TEXTURE;
    }
}
