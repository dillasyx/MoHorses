package one.syx.mohorses.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.HorseModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import one.syx.mohorses.ModConstants;
import one.syx.mohorses.client.renderer.Colors;
import one.syx.mohorses.client.renderer.MoHorseRenderState;
import one.syx.mohorses.entity.HorseKind;
import one.syx.mohorses.entity.MoHorse;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;
import java.util.function.BiConsumer;
import java.util.function.Supplier;

/// The vanilla horse model with the extra parts of the special horses.
///
/// Head, neck, legs and tail come straight from vanilla ([HorseModel]), so these horses look and move exactly like
/// vanilla ones. On top of that every shape gets saddle bags (chests), and depending on [HorseKind.Shape] donkey ears,
/// feathered wings, a horn or butterfly wings. Foals are this model drawn small, like vanilla foals.
///
/// The saddle of the vanilla mesh is never drawn with the horse: its texture has no saddle on it. The saddle layer draws
/// it on its own (see HorseEquipmentLayer).
///
/// The wing poses and flapping are taken from the original Mo' Creatures horse model.
public class MoHorseModel extends HorseModel<MoHorse> {
    private static final float DEG_TO_RAD = Mth.DEG_TO_RAD;
    /// How much of their texture's opacity the butterfly wings keep
    private static final float BUTTERFLY_WING_OPACITY = 0.6F;

    /// What the renderer found out about the horse for this frame
    public MoHorseRenderState state = new MoHorseRenderState();

    private final ModelPart leftFrontLeg;
    private final ModelPart rightFrontLeg;
    private final ModelPart leftHindLeg;
    private final ModelPart rightHindLeg;
    private final ModelPart leftFrontBabyLeg;
    private final ModelPart rightFrontBabyLeg;
    private final ModelPart leftHindBabyLeg;
    private final ModelPart rightHindBabyLeg;
    private final List<ModelPart> saddleParts;
    private final @Nullable ModelPart leftChest;
    private final @Nullable ModelPart rightChest;
    private final @Nullable ModelPart leftWing;
    private final @Nullable ModelPart rightWing;
    private final @Nullable ModelPart leftWingMiddle;
    private final @Nullable ModelPart rightWingMiddle;
    private final @Nullable ModelPart leftWingOuter;
    private final @Nullable ModelPart rightWingOuter;
    private final @Nullable ModelPart leftButterflyWing;
    private final @Nullable ModelPart rightButterflyWing;

    public MoHorseModel(ModelPart root) {
        super(root);

        this.leftFrontLeg = root.getChild("left_front_leg");
        this.rightFrontLeg = root.getChild("right_front_leg");
        this.leftHindLeg = root.getChild("left_hind_leg");
        this.rightHindLeg = root.getChild("right_hind_leg");
        this.leftFrontBabyLeg = root.getChild("left_front_baby_leg");
        this.rightFrontBabyLeg = root.getChild("right_front_baby_leg");
        this.leftHindBabyLeg = root.getChild("left_hind_baby_leg");
        this.rightHindBabyLeg = root.getChild("right_hind_baby_leg");
        this.saddleParts = saddleParts(root);
        this.leftChest = optionalChild(this.body, "left_chest");
        this.rightChest = optionalChild(this.body, "right_chest");
        this.leftWing = optionalChild(this.body, "left_wing");
        this.rightWing = optionalChild(this.body, "right_wing");
        this.leftWingMiddle = this.leftWing == null ? null : this.leftWing.getChild("middle");
        this.rightWingMiddle = this.rightWing == null ? null : this.rightWing.getChild("middle");
        this.leftWingOuter = this.leftWingMiddle == null ? null : this.leftWingMiddle.getChild("outer");
        this.rightWingOuter = this.rightWingMiddle == null ? null : this.rightWingMiddle.getChild("outer");
        this.leftButterflyWing = optionalChild(this.body, "left_butterfly_wing");
        this.rightButterflyWing = optionalChild(this.body, "right_butterfly_wing");
    }

    /// The saddle, bridle and reins of the vanilla horse mesh
    public static List<ModelPart> saddleParts(ModelPart root) {
        ModelPart head = root.getChild("head_parts");

        return List.of(root.getChild("body").getChild("saddle"), head.getChild("left_saddle_mouth"), head.getChild("right_saddle_mouth"),
                head.getChild("left_saddle_line"), head.getChild("right_saddle_line"), head.getChild("head_saddle"), head.getChild("mouth_saddle_wrap"));
    }

    private static @Nullable ModelPart optionalChild(ModelPart parent, String name) {
        return parent.hasChild(name) ? parent.getChild(name) : null;
    }

    /// Vanilla animates the horse in prepareMobModel; this comes after it
    @Override
    public void setupAnim(MoHorse horse, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        super.setupAnim(horse, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);

        for (ModelPart part : this.saddleParts) {
            part.visible = false;
        }

        if (this.leftChest != null && this.rightChest != null) {
            this.leftChest.visible = this.state.hasChest;
            this.rightChest.visible = this.state.hasChest;
        }

        if (this.leftWing != null && this.rightWing != null && this.leftWingMiddle != null && this.rightWingMiddle != null
                && this.leftWingOuter != null && this.rightWingOuter != null)
            animateFeatheredWings(this.state);

        if (this.leftButterflyWing != null && this.rightButterflyWing != null)
            animateButterflyWings(this.state);

        applyPoses(this.state, this.headParts, this.leftFrontLeg, this.rightFrontLeg, this.leftHindLeg, this.rightHindLeg,
                this.leftFrontBabyLeg, this.rightFrontBabyLeg, this.leftHindBabyLeg, this.rightHindBabyLeg);
    }

    /// The poses of this mod on the legs of the adult and, the same, on the longer ones vanilla gives foals
    public static void applyPoses(MoHorseRenderState state, ModelPart head, ModelPart leftFront, ModelPart rightFront, ModelPart leftHind, ModelPart rightHind,
                                  ModelPart leftFrontBaby, ModelPart rightFrontBaby, ModelPart leftHindBaby, ModelPart rightHindBaby) {
        HorsePoses.apply(state, head, leftFront, rightFront, leftHind, rightHind);

        leftFrontBaby.xRot = leftFront.xRot;
        rightFrontBaby.xRot = rightFront.xRot;
        leftHindBaby.xRot = leftHind.xRot;
        rightHindBaby.xRot = rightHind.xRot;
    }

    /// Ghosts are as see-through as they are right now
    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int light, int overlay, int color) {
        int bodyColor = this.state.displayedKind.isGhost() ? Colors.multiplyAlpha(color, this.state.ghostOpacity) : color;

        if (this.leftButterflyWing == null || this.rightButterflyWing == null) {
            super.renderToBuffer(poseStack, buffer, light, overlay, bodyColor);
            return;
        }

        this.leftButterflyWing.visible = false;
        this.rightButterflyWing.visible = false;
        super.renderToBuffer(poseStack, buffer, light, overlay, bodyColor);
        this.leftButterflyWing.visible = true;
        this.rightButterflyWing.visible = true;

        // The butterfly wings on their own, fainter: this version lays see-through faces one over the other, where newer
        // ones mix them (order independent transparency), and the wings would look nearly solid
        poseStack.pushPose();

        // As vanilla draws the body of a foal
        if (this.young) {
            poseStack.scale(0.5F, 0.5F, 0.5F);
            poseStack.translate(0.0F, 20.0F / 16.0F, 0.0F);
        }

        this.body.translateAndRotate(poseStack);

        int wingColor = Colors.multiplyAlpha(bodyColor, BUTTERFLY_WING_OPACITY);

        this.leftButterflyWing.render(poseStack, buffer, light, overlay, wingColor);
        this.rightButterflyWing.render(poseStack, buffer, light, overlay, wingColor);
        poseStack.popPose();
    }

    /// On the ground the wings hang folded along the flanks. In the air they spread out and keep beating: slow and
    /// wide while gliding, much wider while climbing. Middle and outer feathers trail behind the inner part,
    /// so each beat whips through the wing instead of moving it as one stiff board.
    private void animateFeatheredWings(MoHorseRenderState state) {
        float spread = state.wingSpread;
        float beat = state.wingBeat;
        // A fixed beat rate: scaling ageInTicks by a changing factor would make the wings jump
        float phase = state.ageInTicks * 0.3F;
        float amplitude = Mth.lerp(beat, 0.55F, 1.0F) * spread;

        // Positive Z rotation lowers a left wing. Gliding, the beat is centred a bit above level; the wide beat of a climb
        // a bit below, so the wings swing up almost upright without clapping together over the back.
        float center = Mth.lerp(beat, -0.15F, 0.05F) * spread;
        float innerFlap = Mth.cos(phase) * amplitude + center;
        float middleFlap = Mth.cos(phase - 0.7F) * amplitude * 0.45F;
        float outerFlap = Mth.cos(phase - 1.4F) * amplitude * 0.35F;

        float innerZ = Mth.lerp(spread, 60.0F * DEG_TO_RAD, innerFlap);
        float outerY = Mth.lerp(spread, -90.0F * DEG_TO_RAD, -0.3228859F);

        this.leftWing.zRot = innerZ;
        this.rightWing.zRot = -innerZ;
        this.leftWingMiddle.zRot = middleFlap;
        this.rightWingMiddle.zRot = -middleFlap;
        this.leftWingOuter.zRot = outerFlap;
        this.rightWingOuter.zRot = -outerFlap;
        this.leftWingOuter.yRot = outerY;
        this.rightWingOuter.yRot = -outerY;
    }

    /// Butterfly wings stand up in a V and flutter now and then, faster when flying
    private void animateButterflyWings(MoHorseRenderState state) {
        float age = state.ageInTicks;

        // The three flutters are blended by how far the horse is into flying/climbing, so switching between them is smooth
        float cycle = age % 100.0F;
        float restingEnvelope = cycle > 40.0F && cycle < 60.0F ? Mth.sin((cycle - 40.0F) / 20.0F * (float)Math.PI) : 0.0F;
        // On the ground the wings never stand quite still: a slow, soft breathing, a little bob with every step,
        // and every few seconds a short flutter
        float breathing = Mth.sin(age * 0.07F) * 0.12F;
        float walking = Mth.cos(state.walkAnimationPos * 0.6662F) * 0.25F * Math.min(1.0F, state.walkAnimationSpeed);
        float resting = breathing + walking + Mth.cos(age * 0.15F) * 1.2F * restingEnvelope;
        float gliding = Mth.cos(age * 0.6662F) * 0.5F;
        float climbing = Mth.cos(age * 0.9F) * 0.9F;
        float flutter = Mth.lerp(state.wingSpread, resting, Mth.lerp(state.wingBeat, gliding, climbing));

        float baseAngle = 30.0F * DEG_TO_RAD;

        this.leftButterflyWing.zRot = -baseAngle + flutter;
        this.rightButterflyWing.zRot = baseAngle - flutter;
    }

    // ------------------------------------------------------------------------------------------------
    // Model layers
    // ------------------------------------------------------------------------------------------------

    /// The model layer of a shape
    public static ModelLayerLocation layer(HorseKind.Shape shape) {
        return new ModelLayerLocation(ModConstants.id("horse_" + shape.name().toLowerCase(Locale.ROOT)), "main");
    }

    /// Hands every shape's model layer to the loader's registration
    public static void registerLayers(BiConsumer<ModelLayerLocation, Supplier<LayerDefinition>> registrar) {
        for (HorseKind.Shape shape : HorseKind.Shape.values()) {
            registrar.accept(layer(shape), () -> createLayer(shape));
        }
    }

    public static LayerDefinition createLayer(HorseKind.Shape shape) {
        MeshDefinition mesh = HorseModel.createBodyMesh(CubeDeformation.NONE);
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.getChild("body");
        PartDefinition head = root.getChild("head_parts").getChild("head");

        addChests(body);
        addBabyLegs(root);

        switch (shape) {
            case DONKEY -> addDonkeyEars(head);
            case WINGED -> addFeatheredWings(body, PartPose.offset(5.0F, -7.5F, -13.0F), PartPose.offset(-5.0F, -7.5F, -13.0F));
            case UNICORN -> addHorn(head);
            case FAIRY -> {
                addHorn(head);
                addButterflyWings(body, PartPose.offset(5.0F, -8.0F, -6.0F), PartPose.offset(-5.0F, -8.0F, -6.0F));
            }
            default -> {}
        }

        return LayerDefinition.create(mesh, shape.textureSize(), shape.textureSize());
    }

    /// The long legs of the foals. Vanilla stretches the adult leg up and down alike, so its top half reaches up into the
    /// body, and the front legs, which stand a little in front of the chest, show it there. These start under the body
    /// like the adult legs and end at the same place
    private static void addBabyLegs(PartDefinition root) {
        // The 11 long leg stretched to 16.5: from -1.01 (as the adult leg) down to 15.49 (as the vanilla foal leg)
        CubeDeformation stretch = new CubeDeformation(0.0F, 2.75F, 0.0F);
        float top = 1.74F;

        root.addOrReplaceChild("left_hind_baby_leg", CubeListBuilder.create().texOffs(48, 21).mirror().addBox(-3.0F, top, -1.0F, 4.0F, 11.0F, 4.0F, stretch),
                PartPose.offset(4.0F, 14.0F, 7.0F));
        root.addOrReplaceChild("right_hind_baby_leg", CubeListBuilder.create().texOffs(48, 21).addBox(-1.0F, top, -1.0F, 4.0F, 11.0F, 4.0F, stretch),
                PartPose.offset(-4.0F, 14.0F, 7.0F));
        root.addOrReplaceChild("left_front_baby_leg", CubeListBuilder.create().texOffs(48, 21).mirror().addBox(-3.0F, top, -1.9F, 4.0F, 11.0F, 4.0F, stretch),
                PartPose.offset(4.0F, 14.0F, -12.0F));
        root.addOrReplaceChild("right_front_baby_leg", CubeListBuilder.create().texOffs(48, 21).addBox(-1.0F, top, -1.9F, 4.0F, 11.0F, 4.0F, stretch),
                PartPose.offset(-4.0F, 14.0F, -12.0F));
    }

    /// The vanilla donkey's saddle bags
    private static void addChests(PartDefinition body) {
        CubeListBuilder chest = CubeListBuilder.create().texOffs(26, 21).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 8.0F, 3.0F);

        body.addOrReplaceChild("left_chest", chest, PartPose.offsetAndRotation(6.0F, -8.0F, 0.0F, 0.0F, (float)(-Math.PI / 2), 0.0F));
        body.addOrReplaceChild("right_chest", chest, PartPose.offsetAndRotation(-6.0F, -8.0F, 0.0F, 0.0F, (float)(Math.PI / 2), 0.0F));
    }

    /// The vanilla donkey's long ears, replacing the horse ears
    private static void addDonkeyEars(PartDefinition head) {
        CubeListBuilder ear = CubeListBuilder.create().texOffs(0, 12).addBox(-1.0F, -7.0F, 0.0F, 2.0F, 7.0F, 1.0F);

        head.addOrReplaceChild("left_ear", ear, PartPose.offsetAndRotation(1.25F, -10.0F, 4.0F, (float)(Math.PI / 12), 0.0F, (float)(Math.PI / 12)));
        head.addOrReplaceChild("right_ear", ear, PartPose.offsetAndRotation(-1.25F, -10.0F, 4.0F, (float)(Math.PI / 12), 0.0F, (float)(-Math.PI / 12)));
    }

    private static void addHorn(PartDefinition head) {
        head.addOrReplaceChild("horn", CubeListBuilder.create().texOffs(0, 64).addBox(-0.5F, -19.0F, 1.5F, 1.0F, 8.0F, 1.0F), PartPose.ZERO);
    }

    /// Three-part wings on the shoulders: inner, middle and outer feathers, each hinged on the previous one
    private static void addFeatheredWings(PartDefinition body, PartPose leftShoulder, PartPose rightShoulder) {
        PartDefinition left = body.addOrReplaceChild("left_wing",
                CubeListBuilder.create().texOffs(36, 103).addBox(0.0F, -0.7F, 0.0F, 7.0F, 2.0F, 11.0F),
                leftShoulder);
        PartDefinition leftMiddle = left.addOrReplaceChild("middle",
                CubeListBuilder.create().texOffs(46, 90).addBox(0.0F, -0.7F, 0.0F, 12.0F, 2.0F, 11.0F),
                PartPose.offset(5.0F, 0.0F, 0.0F));
        leftMiddle.addOrReplaceChild("outer",
                CubeListBuilder.create().texOffs(0, 77).addBox(0.0F, -0.7F, 0.0F, 22.0F, 2.0F, 11.0F),
                PartPose.offset(12.0F, 0.0F, 0.0F));

        PartDefinition right = body.addOrReplaceChild("right_wing",
                CubeListBuilder.create().texOffs(0, 103).addBox(-7.0F, -0.7F, 0.0F, 7.0F, 2.0F, 11.0F),
                rightShoulder);
        PartDefinition rightMiddle = right.addOrReplaceChild("middle",
                CubeListBuilder.create().texOffs(0, 90).addBox(-12.0F, -0.7F, 0.0F, 12.0F, 2.0F, 11.0F),
                PartPose.offset(-5.0F, 0.0F, 0.0F));
        rightMiddle.addOrReplaceChild("outer",
                CubeListBuilder.create().texOffs(0, 64).addBox(-22.0F, -0.7F, 0.0F, 22.0F, 2.0F, 11.0F),
                PartPose.offset(-12.0F, 0.0F, 0.0F));
    }

    /// Two flat butterfly wings on the back
    private static void addButterflyWings(PartDefinition body, PartPose left, PartPose right) {
        body.addOrReplaceChild("left_butterfly_wing",
                CubeListBuilder.create().texOffs(27, 99).addBox(0.0F, 0.0F, -16.0F, 26.0F, 0.0F, 29.0F),
                left);
        body.addOrReplaceChild("right_butterfly_wing",
                CubeListBuilder.create().texOffs(27, 69).addBox(-26.0F, 0.0F, -16.0F, 26.0F, 0.0F, 29.0F),
                right);
    }
}
