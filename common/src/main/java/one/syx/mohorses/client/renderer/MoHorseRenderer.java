package one.syx.mohorses.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import one.syx.mohorses.ModConstants;
import one.syx.mohorses.client.model.HorsePoses;
import one.syx.mohorses.client.model.MoHorseModel;
import one.syx.mohorses.entity.EggNuzzle;
import one.syx.mohorses.entity.HorseKind;
import one.syx.mohorses.entity.MoHorse;
import one.syx.mohorses.entity.TransformFlicker;
import one.syx.mohorses.entity.ZombieHorseDecay;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.Map;

/// Renders a horse kind with the vanilla horse model plus its extra parts (see [MoHorseModel]). Foals are the same model
/// drawn small, with the adult textures, like vanilla foals of this version.
///
/// While a horse transforms after being given an essence, it flickers between its own look and the one of the kind it
/// turns into, slowly at first and faster and faster. That is why every renderer holds the model of every shape.
public class MoHorseRenderer extends MobRenderer<MoHorse, MoHorseModel> {
    private static final ResourceLocation ZOMBIE_HORSE_TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/horse/horse_zombie.png");
    /// Vanilla draws horses 10% larger than the model, and donkeys at 87%
    private static final float HORSE_SCALE = 1.1F;
    private static final float DONKEY_SCALE = 0.87F;

    private final Map<HorseKind.Shape, MoHorseModel> models = new EnumMap<>(HorseKind.Shape.class);
    /// What the model and the layers need to know about the horse being drawn
    final MoHorseRenderState state = new MoHorseRenderState();

    public MoHorseRenderer(EntityRendererProvider.Context context, HorseKind kind) {
        super(context, new MoHorseModel(context.bakeLayer(MoHorseModel.layer(kind.shape()))), 0.75F);

        for (HorseKind.Shape shape : HorseKind.Shape.values()) {
            this.models.put(shape, shape == kind.shape() ? this.model : new MoHorseModel(context.bakeLayer(MoHorseModel.layer(shape))));
        }

        addLayer(new HorseGlowLayer(this));
        addLayer(new HorseEyesLayer(this));

        if (kind.armorRule() != HorseKind.ArmorRule.NONE)
            addLayer(HorseEquipmentLayer.armor(this, context));

        addLayer(HorseEquipmentLayer.saddle(this, context));
    }

    @Override
    public void render(MoHorse horse, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffers, int light) {
        fill(horse, partialTicks);

        // The flicker towards a vanilla zombie horse shows the plain horse body
        this.model = this.models.get(this.state.showsZombieHorse ? HorseKind.Shape.HORSE : this.state.displayedKind.shape());
        this.model.state = this.state;

        // Ghosts hover a little above the ground, bobbing gently
        poseStack.pushPose();

        if (this.state.floating)
            poseStack.translate(0.0F, (MoHorse.GHOST_HOVER + Mth.sin(this.state.ageInTicks * 0.08F) * 0.04F) * this.state.scale, 0.0F);

        super.render(horse, entityYaw, partialTicks, poseStack, buffers, light);
        HorseAura.render(this.state, poseStack, buffers);
        poseStack.popPose();
    }

    /// The same size as vanilla horses and donkeys
    @Override
    protected void scale(MoHorse horse, PoseStack poseStack, float partialTick) {
        float scale = this.state.displayedKind.shape() == HorseKind.Shape.DONKEY ? DONKEY_SCALE : HORSE_SCALE;

        poseStack.scale(scale, scale, scale);
        super.scale(horse, poseStack, partialTick);
    }

    /// Fairy Horses have see-through wings and ghosts are see-through altogether: they are drawn translucent, and with
    /// back-face culling, so the top and bottom face of the flat wings (painted with the same picture) don't flicker
    /// against each other
    @Override
    protected @Nullable RenderType getRenderType(MoHorse horse, boolean bodyVisible, boolean translucent, boolean glowing) {
        if (bodyVisible && !translucent && (this.state.displayedKind.shape() == HorseKind.Shape.FAIRY || this.state.displayedKind.isGhost()))
            return RenderType.entityTranslucentCull(getTextureLocation(horse));

        return super.getRenderType(horse, bodyVisible, translucent, glowing);
    }

    @Override
    public ResourceLocation getTextureLocation(MoHorse horse) {
        return textureOf(this.state);
    }

    static ResourceLocation textureOf(MoHorseRenderState state) {
        if (state.showsZombieHorse)
            return ZOMBIE_HORSE_TEXTURE;

        if (state.displayedKind == state.kind && state.decayStage > 0)
            return ModConstants.id("textures/entity/" + state.kind.id() + "/decay_" + Math.min(state.decayStage, ZombieHorseDecay.STAGES) + ".png");

        if (state.displayedKind == HorseKind.FAIRY_HORSE && state.fairyColor != null)
            return ModConstants.id("textures/entity/fairy_horse/" + state.fairyColor.getSerializedName() + ".png");

        return state.displayedKind.texture(state.ageInTicks, false);
    }

    /// A shuffling zebra sways from side to side and bobs to the beat
    @Override
    protected void setupRotations(MoHorse horse, PoseStack poseStack, float bob, float bodyRot, float partialTick, float scale) {
        super.setupRotations(horse, poseStack, bob, bodyRot, partialTick, scale);

        if (this.state.shuffling) {
            float beat = this.state.ageInTicks * HorsePoses.SHUFFLE_TEMPO;

            poseStack.translate(0.0F, Math.abs(Mth.sin(beat)) * 0.08F * scale, 0.0F);
            poseStack.mulPose(Axis.ZP.rotationDegrees(Mth.sin(beat) * 5.0F));
        }
    }

    private void fill(MoHorse horse, float partialTicks) {
        MoHorseRenderState state = this.state;

        state.ageInTicks = horse.tickCount + partialTicks;
        state.isBaby = horse.isBaby();
        state.isInvisible = horse.isInvisible();
        state.hasChest = horse.hasChest();
        state.walkAnimationPos = horse.walkAnimation.position(partialTicks);
        state.walkAnimationSpeed = horse.walkAnimation.speed(partialTicks);
        state.x = Mth.lerp(partialTicks, horse.xOld, horse.getX());
        state.y = Mth.lerp(partialTicks, horse.yOld, horse.getY());
        state.z = Mth.lerp(partialTicks, horse.zOld, horse.getZ());
        state.scale = horse.getScale();

        state.kind = horse.kind();
        state.displayedKind = displayedKind(horse, partialTicks);
        state.showsZombieHorse = horse.isTurningIntoZombieHorse() && showsTarget(horse, partialTicks);
        state.fairyColor = horse.getFairyColor();
        state.decayStage = horse.getDecayStage();
        state.ghostOpacity = horse.kind().isGhost() ? horse.getGhostOpacity(partialTicks) : 1.0F;
        state.floating = horse.kind().isGhost();
        state.darkness = horse.getDarkness(partialTicks);
        state.groundY = horse.getGroundY(partialTicks);
        state.legSweep = state.floating ? 1.0F : horse.getLegSweep(partialTicks);
        state.charging = horse.isCharging();
        state.ablaze = horse.isAblaze();
        state.sparkleOffset = horse.getId() * 37 % 1000;
        state.shuffling = horse.isShuffling();
        state.flying = horse.isFlying();
        state.flapping = state.flying && horse.getDeltaMovement().y > 0.0;
        state.wingSpread = horse.getWingSpread(partialTicks);
        state.wingBeat = horse.getWingBeat(partialTicks);
        state.nuzzle = EggNuzzle.progress(horse, partialTicks);
    }

    /// During a transformation: the old or the new kind, switching back and forth faster and faster
    private static HorseKind displayedKind(MoHorse horse, float partialTicks) {
        HorseKind target = horse.getTransformTarget();

        return target != null && showsTarget(horse, partialTicks) ? target : horse.kind();
    }

    /// Whether a transforming horse shows its new look right now
    private static boolean showsTarget(MoHorse horse, float partialTicks) {
        return horse.isTransforming() && TransformFlicker.showsNewLook(horse.getTransformProgress(partialTicks));
    }
}
