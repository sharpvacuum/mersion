package com.dentomas.deathgoddess.client.render;

import com.dentomas.deathgoddess.DeathGoddessMod;
import com.dentomas.deathgoddess.entity.Fissure;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Matrix3f;
import com.mojang.math.Matrix4f;
import com.mojang.math.Vector3f;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * Draws a {@link Fissure} flat on the ground, along +Z from the entity. While it warms up a thin
 * bright crack creeps out over the faint band it will open across; then it splits into a black
 * chasm with burning lips, and crimson light stands up out of it for as long as it is open.
 */
public class FissureRenderer extends EntityRenderer<Fissure> {
    /** Plain white; everything here is drawn in vertex colours. */
    private static final ResourceLocation TEXTURE = DeathGoddessMod.id("textures/entity/sigil_fill.png");
    private static final RenderType TYPE = RenderType.entityTranslucentEmissive(TEXTURE);
    private static final float STEP = 0.75F;
    private static final float CHASM = 0.42F;
    private static final float GLOW = Fissure.WIDTH * 0.5F;
    private static final float LIGHT_HEIGHT = 1.5F;

    private Matrix4f matrix;
    private Matrix3f normal;
    private VertexConsumer consumer;

    public FissureRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(Fissure fissure, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        float age = fissure.tickCount + partialTick;
        float warmup = Math.max(1, fissure.getWarmup());
        float length = fissure.getLength();
        float sinceSplit = age - warmup;
        float closing = Mth.clamp((sinceSplit - Fissure.OPEN_TICKS) / Fissure.CLOSE_TICKS, 0.0F, 1.0F);
        // It tears open in a fifth of a second and closes slowly.
        float open = sinceSplit < 0.0F ? 0.0F : Mth.clamp(sinceSplit / 4.0F, 0.0F, 1.0F) * (1.0F - closing);
        float reach = sinceSplit < 0.0F ? Mth.clamp(age / (warmup * 0.6F), 0.0F, 1.0F) : 1.0F;
        float throb = 0.8F + 0.2F * Mth.sin(age * (sinceSplit < 0.0F ? 0.3F + age / warmup * 0.9F : 0.25F));
        int seed = fissure.getId();
        int steps = Math.max(2, Mth.ceil(length / STEP));

        pose.pushPose();
        pose.translate(0.0D, 0.03D, 0.0D);
        pose.mulPose(Vector3f.YP.rotationDegrees(-fissure.getYaw()));
        this.matrix = pose.last().pose();
        this.normal = pose.last().normal();
        this.consumer = buffers.getBuffer(TYPE);

        for (int i = 0; i < steps; i++) {
            float t0 = i / (float) steps;
            float t1 = (i + 1) / (float) steps;
            if (t0 >= reach) {
                break;
            }
            t1 = Math.min(t1, reach);
            float z0 = t0 * length;
            float z1 = t1 * length;
            float x0 = wander(seed, i, t0);
            float x1 = wander(seed, i + 1, t1);
            float w0 = taper(t0);
            float w1 = taper(t1);

            if (sinceSplit < 0.0F) {
                // Where it will open, and the crack itself.
                this.band(x0, z0, x1, z1, GLOW * w0, GLOW * w1, 0.0F, 0.62F, 0.03F, 0.1F, 0.22F, 0.0F);
                this.band(x0, z0, x1, z1, 0.07F, 0.07F, 0.02F, 1.0F, 0.2F * throb, 0.18F * throb, 0.95F, 0.95F);
                continue;
            }
            float c0 = CHASM * w0 * open + 0.05F * (1.0F - closing);
            float c1 = CHASM * w1 * open + 0.05F * (1.0F - closing);
            float fade = 1.0F - closing;
            this.band(x0, z0, x1, z1, GLOW * w0, GLOW * w1, 0.0F, 0.75F * throb, 0.04F, 0.08F, 0.55F * fade, 0.0F);
            this.band(x0, z0, x1, z1, c0, c1, 0.015F, 0.01F, 0.0F, 0.0F, 0.96F * fade, 0.96F * fade);
            for (int side = -1; side <= 1; side += 2) {
                float e0 = x0 + side * c0;
                float e1 = x1 + side * c1;
                // The burning lip, and the light standing up from it.
                this.quad(e0 - 0.05F, 0.03F, z0, e0 + 0.05F, 0.03F, z0, e1 + 0.05F, 0.03F, z1, e1 - 0.05F, 0.03F, z1,
                        1.0F, 0.3F * throb, 0.22F * throb, fade, fade);
                float glare = 0.34F * open * throb;
                this.quad(e0, 0.03F, z0, e1, 0.03F, z1, e1, LIGHT_HEIGHT * w1, z1, e0, LIGHT_HEIGHT * w0, z0,
                        0.85F, 0.06F, 0.1F, glare, 0.0F);
            }
        }
        pose.popPose();
        super.render(fissure, yaw, partialTick, pose, buffers, light);
    }

    /** How far the crack strays from the straight line at a given joint: nothing at either end, so that segments meet. */
    private static float wander(int seed, int joint, float t) {
        float hash = Mth.frac(Mth.sin(seed * 12.9898F + joint * 78.233F) * 43758.547F);
        return (hash - 0.5F) * 1.3F * Mth.sin(t * Mth.PI);
    }

    /** Full width along the middle, drawn in to a point at both ends. */
    private static float taper(float t) {
        return 0.25F + 0.75F * Mth.sqrt(Mth.sin(t * Mth.PI));
    }

    /** A strip about a centre line: {@code inner} alpha along the line, {@code outer} at the edges. */
    private void band(float x0, float z0, float x1, float z1, float half0, float half1, float y, float red, float green,
                      float blue, float inner, float outer) {
        if (inner == outer) {
            this.quad(x0 - half0, y, z0, x0 + half0, y, z0, x1 + half1, y, z1, x1 - half1, y, z1, red, green, blue, inner, inner);
            return;
        }
        this.quad(x0 - half0, y, z0, x1 - half1, y, z1, x1, y, z1, x0, y, z0, red, green, blue, outer, inner);
        this.quad(x0 + half0, y, z0, x1 + half1, y, z1, x1, y, z1, x0, y, z0, red, green, blue, outer, inner);
    }

    /** The first two corners take {@code alphaA}, the last two {@code alphaB}. */
    private void quad(float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz, float dx,
                      float dy, float dz, float red, float green, float blue, float alphaA, float alphaB) {
        this.vertex(ax, ay, az, red, green, blue, alphaA);
        this.vertex(bx, by, bz, red, green, blue, alphaA);
        this.vertex(cx, cy, cz, red, green, blue, alphaB);
        this.vertex(dx, dy, dz, red, green, blue, alphaB);
    }

    private void vertex(float x, float y, float z, float red, float green, float blue, float alpha) {
        this.consumer.vertex(this.matrix, x, y, z).color(red, green, blue, alpha).uv(0.5F, 0.5F)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT)
                .normal(this.normal, 0.0F, 1.0F, 0.0F).endVertex();
    }

    @Override
    public ResourceLocation getTextureLocation(Fissure fissure) {
        return TEXTURE;
    }
}
