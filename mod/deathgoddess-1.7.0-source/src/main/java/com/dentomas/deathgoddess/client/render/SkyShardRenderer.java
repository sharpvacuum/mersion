package com.dentomas.deathgoddess.client.render;

import com.dentomas.deathgoddess.DeathGoddessMod;
import com.dentomas.deathgoddess.entity.SkyShard;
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
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * The piece of the sky: a ragged slab of the cloud that lies over the arena, dark above, and on the
 * side that was torn away lit with what is behind the sky.
 */
public class SkyShardRenderer extends EntityRenderer<SkyShard> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(DeathGoddessMod.id("sky_shard"), "main");
    private static final ResourceLocation TEXTURE = DeathGoddessMod.id("textures/entity/sky_shard.png");
    private static final RenderType SLAB = RenderType.entityCutoutNoCull(TEXTURE);
    private static final RenderType WOUND = RenderType.eyes(DeathGoddessMod.id("textures/entity/sky_shard_glow.png"));

    private final ModelPart slab;

    public SkyShardRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.slab = context.bakeLayer(LAYER).getChild("slab");
    }

    /** Two blocks across at a scale of one; the renderer scales it to the size the shard was given. */
    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition slab = mesh.getRoot().addOrReplaceChild("slab", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-13.0F, -2.5F, -11.0F, 26.0F, 5.0F, 22.0F), PartPose.ZERO);
        // Nothing torn is square: slabs laid across the first at odd angles, and splinters hanging off its edges.
        float[][] pieces = {
                {9.0F, 0.6F, 8.0F, 16.0F, 4.0F, 14.0F, 0.10F, 0.7F, -0.06F},
                {-10.0F, -0.4F, -7.0F, 15.0F, 4.4F, 13.0F, -0.08F, -0.5F, 0.07F},
                {-8.0F, 0.9F, 10.0F, 12.0F, 3.4F, 12.0F, 0.12F, 1.1F, 0.1F},
                {11.0F, -0.8F, -9.0F, 11.0F, 3.6F, 12.0F, -0.1F, -1.0F, -0.08F},
                {0.0F, 2.6F, 0.0F, 14.0F, 3.0F, 12.0F, 0.05F, 0.35F, 0.04F},
                {15.5F, -1.5F, 1.0F, 6.0F, 2.4F, 9.0F, 0.3F, 0.2F, 0.5F},
                {-16.0F, -1.2F, 2.0F, 6.0F, 2.2F, 8.0F, -0.2F, -0.3F, -0.55F},
                {2.0F, -3.4F, 13.5F, 8.0F, 6.0F, 3.0F, 0.5F, 0.1F, 0.1F},
                {-3.0F, -3.0F, -13.0F, 9.0F, 5.0F, 3.0F, -0.45F, -0.2F, 0.05F},
        };
        for (int i = 0; i < pieces.length; i++) {
            float[] p = pieces[i];
            slab.addOrReplaceChild("piece_" + i, CubeListBuilder.create().texOffs(i * 7 % 40, 30 + i * 5 % 30)
                            .addBox(-p[3] / 2.0F, -p[4] / 2.0F, -p[5] / 2.0F, p[3], p[4], p[5]),
                    PartPose.offsetAndRotation(p[0], p[1], p[2], p[6], p[7], p[8]));
        }
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void render(SkyShard shard, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        float age = shard.tickCount + partialTick;
        Vec3 at = shard.offset(age);
        float whole = shard.whole(age);
        if (whole <= 0.0F) {
            return;
        }
        float scale = shard.getSize() * shard.grown(age) * 16.0F / 13.0F;
        int lands = shard.landsAt();
        // It hangs level while she holds it and turns over once on the way down; where it lands it lies tilted.
        float falling = Mth.clamp((age - (lands - 34.0F)) / 34.0F, 0.0F, 1.0F);
        float settle = Mth.clamp((age - lands) / 6.0F, 0.0F, 1.0F);
        float wobble = (1.0F - falling) * Mth.sin(age * 0.13F) * 5.0F;
        float glow = 0.6F + 0.4F * Mth.sin(age * 0.3F);

        pose.pushPose();
        pose.translate(at.x, at.y + 1.0D, at.z);
        pose.mulPose(Vector3f.YP.rotationDegrees(shard.getId() * 37.0F + age * 0.9F * (1.0F - settle)));
        pose.mulPose(Vector3f.XP.rotationDegrees(wobble + falling * 180.0F + settle * 14.0F));
        pose.mulPose(Vector3f.ZP.rotationDegrees(wobble * 0.7F + settle * 9.0F));
        // It crumbles downward into the ground rather than shrinking in the air.
        pose.scale(scale, scale * whole, scale);
        this.slab.render(pose, buffers.getBuffer(SLAB), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        this.slab.render(pose, buffers.getBuffer(WOUND), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, glow * whole,
                glow * whole, glow * whole, 1.0F);
        pose.popPose();
        super.render(shard, yaw, partialTick, pose, buffers, light);
    }

    @Override
    public boolean shouldRender(SkyShard shard, Frustum frustum, double x, double y, double z) {
        return true;
    }

    @Override
    public ResourceLocation getTextureLocation(SkyShard shard) {
        return TEXTURE;
    }
}
