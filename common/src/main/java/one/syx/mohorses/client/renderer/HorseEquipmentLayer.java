package one.syx.mohorses.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HorseModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.AnimalArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import one.syx.mohorses.client.model.MoHorseModel;
import one.syx.mohorses.entity.HorseKind;
import one.syx.mohorses.entity.MoHorse;

import java.util.List;

/// Saddle or horse armor, drawn on a copy of the vanilla horse mesh that is posed like the horse. On a ghost the
/// equipment is as see-through as the ghost itself.
///
/// The saddle comes from the vanilla horse and donkey textures: in this version saddle, bridle and reins are part of
/// the horse mesh and painted on the horse's own texture, which the horses of this mod don't have.
public class HorseEquipmentLayer extends RenderLayer<MoHorse, MoHorseModel> {
    private static final ResourceLocation HORSE_SADDLE = ResourceLocation.withDefaultNamespace("textures/entity/horse/horse_brown.png");
    private static final ResourceLocation DONKEY_SADDLE = ResourceLocation.withDefaultNamespace("textures/entity/horse/donkey.png");

    private final MoHorseRenderer renderer;
    private final boolean saddle;
    private final HorseModel<MoHorse> model;
    private final ModelPart root;
    private final List<ModelPart> saddleParts;

    private HorseEquipmentLayer(MoHorseRenderer renderer, ModelPart root, boolean saddle) {
        super(renderer);
        this.renderer = renderer;
        this.saddle = saddle;
        this.model = new HorseModel<>(root);
        this.root = root;
        this.saddleParts = MoHorseModel.saddleParts(root);
    }

    public static HorseEquipmentLayer armor(MoHorseRenderer renderer, EntityRendererProvider.Context context) {
        return new HorseEquipmentLayer(renderer, context.bakeLayer(ModelLayers.HORSE_ARMOR), false);
    }

    public static HorseEquipmentLayer saddle(MoHorseRenderer renderer, EntityRendererProvider.Context context) {
        return new HorseEquipmentLayer(renderer, context.bakeLayer(ModelLayers.HORSE), true);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffers, int light, MoHorse horse, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        MoHorseRenderState state = this.renderer.state;

        if (state.isInvisible || state.isBaby)
            return;

        ResourceLocation texture;
        int color = -1;

        if (this.saddle) {
            if (!horse.isSaddled())
                return;

            texture = state.displayedKind.shape() == HorseKind.Shape.DONKEY ? DONKEY_SADDLE : HORSE_SADDLE;
        }
        else {
            ItemStack armor = horse.getBodyArmorItem();

            if (!(armor.getItem() instanceof AnimalArmorItem armorItem) || armorItem.getBodyType() != AnimalArmorItem.BodyType.EQUESTRIAN)
                return;

            texture = armorItem.getTexture();

            if (armor.is(ItemTags.DYEABLE))
                color = Colors.opaque(DyedItemColor.getOrDefault(armor, -6265536));
        }

        getParentModel().copyPropertiesTo(this.model);
        this.model.prepareMobModel(horse, limbSwing, limbSwingAmount, partialTick);
        this.model.setupAnim(horse, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        MoHorseModel.applyPoses(state, this.root.getChild("head_parts"), this.root.getChild("left_front_leg"), this.root.getChild("right_front_leg"),
                this.root.getChild("left_hind_leg"), this.root.getChild("right_hind_leg"), this.root.getChild("left_front_baby_leg"),
                this.root.getChild("right_front_baby_leg"), this.root.getChild("left_hind_baby_leg"), this.root.getChild("right_hind_baby_leg"));

        // The saddle: only its own cubes, not the horse they hang on
        this.root.getAllParts().forEach(part -> part.skipDraw = this.saddle && !this.saddleParts.contains(part));

        boolean ghost = state.displayedKind.isGhost();
        RenderType type = ghost ? RenderType.entityTranslucent(texture) : RenderType.entityCutoutNoCull(texture);

        this.model.renderToBuffer(poseStack, buffers.getBuffer(type), light, OverlayTexture.NO_OVERLAY, ghost ? Colors.multiplyAlpha(color, state.ghostOpacity) : color);
    }
}
