package one.syx.mohorses.client.model;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import one.syx.mohorses.ModConstants;
import one.syx.mohorses.entity.MaggotEntity;

/// The maggot: head, body and a tail with a tip. It crawls like an inchworm, humping up and pulling the tail after it,
/// and standing still it now and then wiggles from side to side, head first and the tail last.
public class MaggotModel extends HierarchicalModel<MaggotEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(ModConstants.id("maggot"), "main");

    /// One crawl: 1.5 seconds
    private static final float CRAWL_TICKS = 30.0F;
    /// One wiggle: 2 seconds
    private static final float WIGGLE_TICKS = 40.0F;
    /// How far head, body and tail swing aside in a wiggle
    private static final float WIGGLE_DEGREES = 6.0F;
    private static final float DEG = Mth.DEG_TO_RAD;

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart body;
    private final ModelPart tail;
    private final ModelPart tip;

    public MaggotModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.body = root.getChild("body");
        this.tail = root.getChild("back").getChild("tail");
        this.tip = root.getChild("back").getChild("tip");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 22).addBox(-2.0F, -2.0F, -4.0F, 4.0F, 4.0F, 4.0F),
                PartPose.offset(0.0F, 22.0F, -5.0F));
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -3.0F, -4.0F, 6.0F, 6.0F, 8.0F),
                PartPose.offset(0.0F, 21.0F, -1.0F));

        PartDefinition back = root.addOrReplaceChild("back", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

        back.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(0, 14).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 4.0F),
                PartPose.offset(0.0F, -2.0F, 3.0F));
        back.addOrReplaceChild("tip", CubeListBuilder.create().texOffs(16, 14).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 2.0F),
                PartPose.offset(0.0F, -1.0F, 7.0F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(MaggotEntity maggot, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root.getAllParts().forEach(ModelPart::resetPose);

        float partialTick = ageInTicks - Mth.floor(ageInTicks);
        // Crawls as soon as it moves at all (the walk amount eases in and out by itself), and then does not wiggle
        float crawling = Mth.clamp((limbSwingAmount - 0.05F) / 0.1F, 0.0F, 1.0F);

        crawl(ageInTicks, crawling);
        wiggle(maggot.wiggleTicks() - partialTick, 1.0F - crawling);
    }

    /// The hump: the body rises, the tail is pulled forward, and head and tail tip bend down to the ground
    private void crawl(float ageInTicks, float amount) {
        if (amount <= 0.0F)
            return;

        float time = (ageInTicks % CRAWL_TICKS) / CRAWL_TICKS * 2.0F;
        // Eases out to the top of the hump and back in, as a sine
        float hump = amount * (time < 1.0F ? Mth.sin(time * Mth.HALF_PI) : Mth.cos((time - 1.0F) * Mth.HALF_PI));

        bend(this.head, 27.5F * hump, 1.0F * hump, 0.0F);
        bend(this.body, 10.0F * hump, 1.0F * hump, -1.0F * hump);
        bend(this.tail, -15.0F * hump, 2.0F * hump, -2.0F * hump);
        bend(this.tip, -25.0F * hump, 1.0F * hump, -3.0F * hump);
    }

    /// Pitches a part and moves it up and forward (in pixels)
    private static void bend(ModelPart part, float degrees, float up, float forward) {
        part.xRot += degrees * DEG;
        part.y -= up;
        part.z += forward;
    }

    /// Swings head, body and tail to one side and the other, each a little later than the one before
    /// @param ticksLeft the ticks the wiggle still has to run; at 0 or less it is over
    private void wiggle(float ticksLeft, float amount) {
        if (ticksLeft <= 0.0F || amount <= 0.0F)
            return;

        float time = (WIGGLE_TICKS - ticksLeft) / 20.0F;
        float angle = WIGGLE_DEGREES * DEG * amount;

        this.head.yRot += angle * swing(time, 0.25F, 1.25F);
        this.body.yRot += angle * swing(time, 0.5F, 1.5F);
        float tailSwing = angle * swing(time, 0.75F, 1.75F);
        this.tail.yRot += tailSwing;
        this.tip.yRot += tailSwing;
    }

    /// Over two seconds: from 0 out to 1 at `left`, back to 0 at one second, out to -1 at `right`, back to 0 at two
    /// seconds, all in straight lines
    private static float swing(float time, float left, float right) {
        if (time < left)
            return time / left;
        if (time < 1.0F)
            return 1.0F - (time - left) / (1.0F - left);
        if (time < right)
            return -(time - 1.0F) / (right - 1.0F);
        if (time < 2.0F)
            return -1.0F + (time - right) / (2.0F - right);

        return 0.0F;
    }
}
