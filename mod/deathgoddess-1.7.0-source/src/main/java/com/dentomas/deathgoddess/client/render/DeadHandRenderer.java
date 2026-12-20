package com.dentomas.deathgoddess.client.render;

import com.dentomas.deathgoddess.DeathGoddessMod;
import com.dentomas.deathgoddess.entity.DeadHand;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** A gaunt forearm and clawed hand, taller than a player, that pushes up out of the ground, gropes and clenches. */
public class DeadHandRenderer extends EntityRenderer<DeadHand> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(DeathGoddessMod.id("dead_hand"), "main");
    private static final ResourceLocation TEXTURE = DeathGoddessMod.id("textures/entity/dead_hand.png");
    private static final RenderType TYPE = RenderType.entityCutoutNoCull(TEXTURE);
    private static final float SCALE = 1.5F;
    /** Height of the whole arm in blocks, which is how far below ground it starts. */
    private static final float HEIGHT = 26.0F / 16.0F * SCALE;

    private final ModelPart arm;
    private final ModelPart palm;
    private final ModelPart[] fingers = new ModelPart[4];
    private final ModelPart[] tips = new ModelPart[4];
    private final ModelPart thumb;

    public DeadHandRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.arm = context.bakeLayer(LAYER).getChild("arm");
        this.palm = this.arm.getChild("palm");
        for (int i = 0; i < 4; i++) {
            this.fingers[i] = this.palm.getChild("finger_" + i);
            this.tips[i] = this.fingers[i].getChild("tip_" + i);
        }
        this.thumb = this.palm.getChild("thumb");
    }

    /** Built upwards from the ground at the origin; in model space that is towards negative y. */
    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition arm = mesh.getRoot().addOrReplaceChild("arm",
                CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -13.0F, -1.5F, 3.0F, 13.0F, 3.0F), PartPose.ZERO);
        PartDefinition palm = arm.addOrReplaceChild("palm",
                CubeListBuilder.create().texOffs(12, 0).addBox(-2.5F, -5.0F, -1.0F, 5.0F, 5.0F, 2.0F),
                PartPose.offset(0.0F, -13.0F, 0.0F));
        for (int i = 0; i < 4; i++) {
            PartDefinition finger = palm.addOrReplaceChild("finger_" + i,
                    CubeListBuilder.create().texOffs(0, 16).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 4.0F, 1.0F),
                    PartPose.offsetAndRotation(-1.875F + i * 1.25F, -5.0F, 0.0F, 0.0F, 0.0F, (i - 1.5F) * 0.14F));
            finger.addOrReplaceChild("tip_" + i,
                    CubeListBuilder.create().texOffs(4, 16).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 4.0F, 1.0F),
                    PartPose.offset(0.0F, -4.0F, 0.0F));
        }
        palm.addOrReplaceChild("thumb",
                CubeListBuilder.create().texOffs(8, 16).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(2.5F, -1.5F, 0.0F, 0.0F, 0.0F, 0.9F));
        return LayerDefinition.create(mesh, 32, 32);
    }

    @Override
    public void render(DeadHand hand, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        float risen = hand.risen(partialTick);
        if (risen <= 0.0F) {
            return;
        }
        float age = hand.age(partialTick);
        float clench = hand.clench(partialTick);
        // Each hand gropes to its own rhythm.
        float phase = hand.getId() * 1.7F;
        this.arm.xRot = 0.16F + Mth.sin(age * 0.19F + phase) * 0.12F - clench * 0.2F;
        this.arm.zRot = Mth.sin(age * 0.23F + phase * 0.6F) * 0.14F;
        this.palm.xRot = -0.35F + clench * 0.55F + Mth.sin(age * 0.31F + phase) * 0.1F;
        for (int i = 0; i < 4; i++) {
            float curl = 0.15F + clench * 1.1F + Mth.sin(age * 0.4F + phase + i * 0.9F) * 0.12F;
            this.fingers[i].xRot = curl;
            this.tips[i].xRot = curl * 1.1F;
        }
        this.thumb.xRot = 0.1F + clench * 0.9F;

        pose.pushPose();
        pose.translate(0.0D, (risen - 1.0F) * HEIGHT, 0.0D);
        pose.mulPose(Vector3f.YP.rotationDegrees(180.0F - hand.getYRot()));
        pose.scale(-SCALE, -SCALE, SCALE);
        this.arm.render(pose, buffers.getBuffer(TYPE), light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
        super.render(hand, yaw, partialTick, pose, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(DeadHand hand) {
        return TEXTURE;
    }
}
