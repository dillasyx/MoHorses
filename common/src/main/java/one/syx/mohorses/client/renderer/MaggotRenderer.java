package one.syx.mohorses.client.renderer;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import one.syx.mohorses.ModConstants;
import one.syx.mohorses.entity.MaggotEntity;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class MaggotRenderer extends GeoEntityRenderer<MaggotEntity> {
    public MaggotRenderer(EntityRendererProvider.Context context) {
        super(context, new DefaultedEntityGeoModel<>(ModConstants.id("maggot")));

        this.shadowRadius = 0.3f;
    }
}
