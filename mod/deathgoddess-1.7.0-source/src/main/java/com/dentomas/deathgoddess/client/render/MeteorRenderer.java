package com.dentomas.deathgoddess.client.render;

import com.dentomas.deathgoddess.DeathGoddessMod;
import com.dentomas.deathgoddess.entity.Meteor;
import com.mojang.blaze3d.vertex.PoseStack;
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
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/** A tumbling lump of black stone, split through and lit crimson from inside. */
public class MeteorRenderer extends EntityRenderer<Meteor> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(DeathGoddessMod.id("meteor"), "main");
    private static final ResourceLocation TEXTURE = DeathGoddessMod.id("textures/entity/meteor.png");
    private static final RenderType ROCK = RenderType.entityCutoutNoCull(TEXTURE);
    private static final RenderType HEAT = RenderType.eyes(DeathGoddessMod.id("textures/entity/meteor_glow.png"));

    private final ModelPart rock;

    public MeteorRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.rock = context.bakeLayer(LAYER).getChild("rock");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition rock = mesh.getRoot().addOrReplaceChild("rock",
                CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -6.0F, -6.0F, 12.0F, 12.0F, 12.0F), PartPose.ZERO);
        // Two lumps knock the cube out of true.
        rock.addOrReplaceChild("lump_a", CubeListBuilder.create().texOffs(0, 24).addBox(-3.5F, -3.5F, -3.5F, 7.0F, 7.0F, 7.0F),
                PartPose.offsetAndRotation(4.0F, -4.0F, 3.0F, 0.5F, 0.6F, 0.3F));
        rock.addOrReplaceChild("lump_b", CubeListBuilder.create().texOffs(28, 24).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                PartPose.offsetAndRotation(-3.5F, 4.0F, -3.0F, 0.9F, 0.2F, 0.7F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void render(Meteor meteor, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        float age = meteor.tickCount + partialTick;
        float scale = meteor.getSize() * 2.0F;
        pose.pushPose();
        pose.translate(0.0D, 0.5D, 0.0D);
        pose.mulPose(Vector3f.YP.rotationDegrees(age * 9.0F + meteor.getId() * 40.0F));
        pose.mulPose(Vector3f.XP.rotationDegrees(age * 13.0F));
        pose.scale(scale, scale, scale);
        this.rock.render(pose, buffers.getBuffer(ROCK), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        this.rock.render(pose, buffers.getBuffer(HEAT), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        pose.popPose();
        super.render(meteor, yaw, partialTick, pose, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(Meteor meteor) {
        return TEXTURE;
    }
}
