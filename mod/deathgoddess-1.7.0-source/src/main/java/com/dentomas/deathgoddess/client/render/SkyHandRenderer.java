package com.dentomas.deathgoddess.client.render;

import com.dentomas.deathgoddess.DeathGoddessMod;
import com.dentomas.deathgoddess.entity.SkyHand;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Quaternion;
import com.mojang.math.Vector3f;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * One of the two hands out of the sky: a palm some six blocks across with four fingers and a thumb,
 * each of three joints and a claw, on a forearm that goes up into the rift and out of sight. The
 * pale hand is cracked porcelain lit gold from inside; the black one is veined with red.
 */
public class SkyHandRenderer extends EntityRenderer<SkyHand> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(DeathGoddessMod.id("sky_hand"), "main");
    private static final ResourceLocation LIFE = DeathGoddessMod.id("textures/entity/sky_hand_life.png");
    private static final ResourceLocation DEATH = DeathGoddessMod.id("textures/entity/sky_hand_death.png");
    private static final RenderType LIFE_TYPE = RenderType.entityCutoutNoCull(LIFE);
    private static final RenderType DEATH_TYPE = RenderType.entityCutoutNoCull(DEATH);
    private static final RenderType LIFE_GLOW = RenderType.eyes(DeathGoddessMod.id("textures/entity/sky_hand_life_glow.png"));
    private static final RenderType DEATH_GLOW = RenderType.eyes(DeathGoddessMod.id("textures/entity/sky_hand_death_glow.png"));
    /** Blocks to a model unit: the palm is eight units across. */
    private static final float SCALE = 12.0F;
    private static final float ARM_UNITS = 16.0F;

    private final ModelPart palm;
    private final ModelPart arm;
    private final ModelPart[][] fingers = new ModelPart[4][3];
    private final ModelPart[] thumb = new ModelPart[2];

    public SkyHandRenderer(EntityRendererProvider.Context context) {
        super(context);
        ModelPart root = context.bakeLayer(LAYER);
        this.palm = root.getChild("palm");
        this.arm = root.getChild("arm");
        for (int i = 0; i < 4; i++) {
            ModelPart joint = this.palm;
            for (int j = 0; j < 3; j++) {
                joint = joint.getChild("finger_" + i + "_" + j);
                this.fingers[i][j] = joint;
            }
        }
        this.thumb[0] = this.palm.getChild("thumb_0");
        this.thumb[1] = this.thumb[0].getChild("thumb_1");
    }

    /** The palm lies flat, its back upward and its fingers along +z; the forearm is built straight up from the wrist. */
    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition palm = mesh.getRoot().addOrReplaceChild("palm", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, -1.4F, 0.0F, 8.0F, 2.8F, 8.0F)
                // The heel of the hand and the knuckles stand a little proud of it.
                .texOffs(0, 12).addBox(-3.4F, -1.7F, -1.6F, 6.8F, 3.2F, 2.2F)
                .texOffs(0, 18).addBox(-4.1F, 0.6F, 6.4F, 8.2F, 1.2F, 1.8F), PartPose.ZERO);
        float[] reach = {7.4F, 8.0F, 7.8F, 6.9F};
        float[] length = {0.92F, 1.0F, 0.96F, 0.78F};
        for (int i = 0; i < 4; i++) {
            float scale = length[i];
            PartDefinition first = palm.addOrReplaceChild("finger_" + i + "_0", CubeListBuilder.create()
                            .texOffs(34, 0).addBox(-0.85F, -1.0F, 0.0F, 1.7F, 2.0F, 3.4F * scale),
                    PartPose.offset(-3.05F + i * 2.03F, 0.0F, reach[i]));
            PartDefinition second = first.addOrReplaceChild("finger_" + i + "_1", CubeListBuilder.create()
                            .texOffs(34, 8).addBox(-0.78F, -0.9F, 0.0F, 1.56F, 1.8F, 2.8F * scale),
                    PartPose.offset(0.0F, 0.0F, 3.4F * scale));
            second.addOrReplaceChild("finger_" + i + "_2", CubeListBuilder.create()
                            .texOffs(34, 15).addBox(-0.7F, -0.8F, 0.0F, 1.4F, 1.6F, 2.2F * scale)
                            // The nail: long, and darker than the rest.
                            .texOffs(48, 0).addBox(-0.45F, -0.95F, 1.5F * scale, 0.9F, 0.7F, 2.2F),
                    PartPose.offset(0.0F, 0.0F, 2.8F * scale));
        }
        PartDefinition thumb = palm.addOrReplaceChild("thumb_0", CubeListBuilder.create()
                        .texOffs(34, 22).addBox(-0.95F, -1.05F, 0.0F, 1.9F, 2.1F, 3.3F),
                PartPose.offsetAndRotation(-3.8F, -0.2F, 2.0F, 0.0F, -0.95F, 0.0F));
        thumb.addOrReplaceChild("thumb_1", CubeListBuilder.create()
                        .texOffs(34, 30).addBox(-0.85F, -0.95F, 0.0F, 1.7F, 1.9F, 2.8F)
                        .texOffs(48, 6).addBox(-0.5F, -1.05F, 2.1F, 1.0F, 0.7F, 2.2F),
                PartPose.offset(0.0F, 0.0F, 3.3F));
        mesh.getRoot().addOrReplaceChild("arm", CubeListBuilder.create()
                .texOffs(0, 24).addBox(-2.7F, 0.0F, -1.9F, 5.4F, ARM_UNITS, 3.8F), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void render(SkyHand hand, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        boolean life = hand.getKind() == SkyHand.LIFE;
        float age = hand.tickCount + partialTick;
        Vec3 wrist = hand.reach(partialTick);
        float spread = hand.spread(partialTick);
        float tilt = hand.tilt(partialTick);

        // Fingers: a loose claw at rest, a flat splayed palm to strike with.
        float curl = 1.0F - spread;
        for (int i = 0; i < 4; i++) {
            float own = Mth.sin(age * 0.11F + i * 1.3F + (life ? 0.0F : 2.0F)) * 0.05F * curl;
            this.fingers[i][0].xRot = 0.5F * curl - 0.1F * spread + own;
            this.fingers[i][1].xRot = 0.72F * curl + 0.03F + own;
            this.fingers[i][2].xRot = 0.62F * curl + 0.03F;
            this.fingers[i][0].yRot = (i - 1.5F) * (0.05F + 0.19F * spread);
        }
        this.thumb[0].yRot = -0.75F - 0.45F * spread;
        this.thumb[0].xRot = 0.3F * curl;
        this.thumb[1].xRot = 0.5F * curl;
        this.thumb[1].yRot = 0.3F * curl;

        // The forearm runs from the wrist to where it came through the sky, a little towards the middle of the field.
        Vec3 gate = new Vec3(wrist.x * 0.35D, SkyHand.SKY + 26.0D, wrist.z * 0.35D);
        Vec3 up = gate.subtract(wrist);
        float reach = (float) up.length();
        Vec3 along = up.scale(1.0D / reach);
        // Fingers away from the middle of the field, so the forearm comes down behind them.
        float flat = (float) Math.sqrt(wrist.x * wrist.x + wrist.z * wrist.z);
        float facing = flat > 1.5F ? (float) Mth.atan2(wrist.x, wrist.z) : -hand.getYRot() * Mth.DEG_TO_RAD;

        RenderType skin = life ? LIFE_TYPE : DEATH_TYPE;
        RenderType glow = life ? LIFE_GLOW : DEATH_GLOW;
        float pulse = 0.55F + 0.45F * Mth.sin(age * (life ? 0.16F : 0.23F)) * (0.6F + 0.4F * spread);
        // The hand of death is the mirror of the hand of life: a left and a right.
        float mirror = life ? 1.0F : -1.0F;

        pose.pushPose();
        pose.translate(wrist.x, wrist.y, wrist.z);

        pose.pushPose();
        Vector3f axis = new Vector3f((float) along.z, 0.0F, (float) -along.x);
        if (axis.normalize()) {
            pose.mulPose(new Quaternion(axis, (float) Math.acos(Mth.clamp(along.y, -1.0D, 1.0D)), false));
        }
        pose.scale(SCALE, SCALE, SCALE);
        this.arm.yScale = reach / SCALE * 16.0F / ARM_UNITS;
        this.arm.render(pose, buffers.getBuffer(skin), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        this.arm.render(pose, buffers.getBuffer(glow), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, pulse, pulse, pulse, 1.0F);
        pose.popPose();

        pose.mulPose(Vector3f.YP.rotation(facing));
        pose.mulPose(Vector3f.XP.rotationDegrees(-tilt));
        pose.scale(SCALE * mirror, SCALE, SCALE);
        this.palm.render(pose, buffers.getBuffer(skin), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        this.palm.render(pose, buffers.getBuffer(glow), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, pulse, pulse, pulse, 1.0F);
        pose.popPose();
        super.render(hand, yaw, partialTick, pose, buffers, light);
    }

    @Override
    public boolean shouldRender(SkyHand hand, Frustum frustum, double x, double y, double z) {
        return true;
    }

    @Override
    public ResourceLocation getTextureLocation(SkyHand hand) {
        return hand.getKind() == SkyHand.LIFE ? LIFE : DEATH;
    }
}
