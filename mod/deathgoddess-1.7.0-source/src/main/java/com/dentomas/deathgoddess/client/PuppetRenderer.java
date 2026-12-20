package com.dentomas.deathgoddess.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Matrix3f;
import com.mojang.math.Matrix4f;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.CapeLayer;
import net.minecraft.client.renderer.entity.layers.ElytraLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * Draws a {@link Puppet}: a player's renderer with a {@link PuppetModel} in place of the player's
 * own, so the puppet can be posed, and the whole body turned over, as no player is.
 */
final class PuppetRenderer extends PlayerRenderer {
    private static final RenderType SHADOW = RenderType.entityShadow(new ResourceLocation("textures/misc/shadow.png"));

    @Nullable
    private static PuppetRenderer wide;
    @Nullable
    private static PuppetRenderer slim;

    private PuppetRenderer(EntityRendererProvider.Context context, boolean slim) {
        super(context, slim);
        this.model = new PuppetModel(context.bakeLayer(slim ? ModelLayers.PLAYER_SLIM : ModelLayers.PLAYER), slim);
        // These two hang where a standing player's back is; here they have to go where the back goes.
        this.layers.replaceAll(layer -> layer instanceof CapeLayer || layer instanceof ElytraLayer ? new OnTheBack(this, layer) : layer);
    }

    static PuppetRenderer of(Puppet puppet) {
        boolean narrow = "slim".equals(puppet.getModelName());
        PuppetRenderer renderer = narrow ? slim : wide;
        if (renderer == null) {
            Minecraft minecraft = Minecraft.getInstance();
            renderer = new PuppetRenderer(new EntityRendererProvider.Context(minecraft.getEntityRenderDispatcher(),
                    minecraft.getItemRenderer(), minecraft.getBlockRenderer(),
                    minecraft.getEntityRenderDispatcher().getItemInHandRenderer(), minecraft.getResourceManager(),
                    minecraft.getEntityModels(), minecraft.font), narrow);
            if (narrow) {
                slim = renderer;
            } else {
                wide = renderer;
            }
        }
        return renderer;
    }

    /** The models were baked again; whatever was built from the old ones is thrown away. */
    static void forget() {
        wide = null;
        slim = null;
    }

    @Override
    public void render(AbstractClientPlayer player, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        if (this.model instanceof PuppetModel puppetModel) {
            puppetModel.partial = partial;
        }
        super.render(player, yaw, partial, pose, buffers, light);
        if (player instanceof Puppet puppet && Minecraft.getInstance().options.entityShadows().get() && !player.isInvisible()) {
            shadow(pose, buffers, puppet.aloft(partial));
        }
    }

    @Override
    protected void setupRotations(AbstractClientPlayer player, PoseStack pose, float age, float yaw, float partial) {
        super.setupRotations(player, pose, age, yaw, partial);
        if (player instanceof Puppet puppet) {
            puppet.carry(pose, partial);
        }
    }

    /** The puppet is in no level, so the game casts no shadow for it: one on the ground under it, fainter the higher it is. */
    private static void shadow(PoseStack pose, MultiBufferSource buffers, float aloft) {
        float alpha = Mth.clamp(1.0F - aloft / 5.0F, 0.0F, 1.0F) * 0.85F;
        if (alpha <= 0.0F) {
            return;
        }
        float radius = 0.5F + Math.min(aloft, 5.0F) * 0.04F;
        float y = -aloft + 0.02F;
        Matrix4f matrix = pose.last().pose();
        Matrix3f normal = pose.last().normal();
        VertexConsumer consumer = buffers.getBuffer(SHADOW);
        corner(consumer, matrix, normal, -radius, y, -radius, 0.0F, 0.0F, alpha);
        corner(consumer, matrix, normal, -radius, y, radius, 0.0F, 1.0F, alpha);
        corner(consumer, matrix, normal, radius, y, radius, 1.0F, 1.0F, alpha);
        corner(consumer, matrix, normal, radius, y, -radius, 1.0F, 0.0F, alpha);
    }

    private static void corner(VertexConsumer consumer, Matrix4f matrix, Matrix3f normal, float x, float y, float z,
                               float u, float v, float alpha) {
        consumer.vertex(matrix, x, y, z).color(1.0F, 1.0F, 1.0F, alpha).uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(LightTexture.FULL_BRIGHT).normal(normal, 0.0F, 1.0F, 0.0F).endVertex();
    }

    /** Draws another layer from where the body is now instead of from where a standing player's would be. */
    private static final class OnTheBack extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
        private final RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> worn;

        OnTheBack(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent,
                  RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> worn) {
            super(parent);
            this.worn = worn;
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, float limbSwing,
                           float limbSwingAmount, float partial, float age, float headYaw, float headPitch) {
            pose.pushPose();
            this.getParentModel().body.translateAndRotate(pose);
            this.worn.render(pose, buffers, light, player, limbSwing, limbSwingAmount, partial, age, headYaw, headPitch);
            pose.popPose();
        }
    }
}
