package com.dentomas.deathgoddess.client.render;

import com.dentomas.deathgoddess.DeathGoddessMod;
import com.dentomas.deathgoddess.entity.EyeBeam;
import com.dentomas.deathgoddess.entity.GoddessOfDeath;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Matrix3f;
import com.mojang.math.Matrix4f;
import com.mojang.math.Vector3f;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * The gaze of the eye beyond the sky: a column of light from the rift to the ground. A white core,
 * a sheath of red that turns about it the other way and pours downward, two ribbons wound round
 * the outside, and on the ground a turning mark with a ring that beats. During its warm-up there
 * is only a thread and the faint outline of the mark.
 */
public class EyeBeamRenderer extends EntityRenderer<EyeBeam> {
    private static final ResourceLocation TEXTURE = DeathGoddessMod.id("textures/entity/eye_beam.png");
    private static final RenderType LIGHT = RenderType.entityTranslucentEmissive(TEXTURE, false);
    private static final RenderType MARK =
            RenderType.entityTranslucentEmissive(DeathGoddessMod.id("textures/entity/sigil_mark.png"), false);
    private static final int SIDES = 14;
    private static final float HEIGHT = (float) GoddessOfDeath.SKY_CEILING + 8.0F;

    public EyeBeamRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(EyeBeam beam, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        float age = beam.tickCount + partialTick;
        float power = beam.intensity(partialTick);
        float radius = beam.getRadius();
        float warm = Mth.clamp(age / Math.max(1, beam.getWarmup()), 0.0F, 1.0F);
        boolean closing = age > beam.getWarmup() && power < 1.0F;
        // The thread of the warm-up thins away as the column opens, and is what is left last when it closes.
        float thread = (age < beam.getWarmup() ? 0.35F + 0.4F * warm : closing ? power : 0.0F);

        pose.pushPose();
        VertexConsumer consumer = buffers.getBuffer(LIGHT);
        if (thread > 0.01F && power < 0.6F) {
            column(pose, consumer, 0.11F + 0.05F * Mth.sin(age * 0.9F), HEIGHT, age * 6.0F, age * 0.05F, 1.0F, 0.75F, 0.6F,
                    thread, 1.0F);
        }
        if (power > 0.0F) {
            float swell = radius * power * (1.0F + 0.04F * Mth.sin(age * 0.8F));
            // Outside in, so that what is nearest the middle is drawn over what is round it.
            column(pose, consumer, swell, HEIGHT, -age * 2.2F, age * 0.055F, 0.72F, 0.03F, 0.07F, 0.34F * power, 3.0F);
            column(pose, consumer, swell * 0.72F, HEIGHT, age * 3.4F, age * 0.085F, 1.0F, 0.2F, 0.14F, 0.42F * power, 2.0F);
            column(pose, consumer, swell * 0.36F, HEIGHT, -age * 5.0F, age * 0.13F, 1.0F, 0.86F, 0.7F, 0.85F * power, 1.0F);
            ribbon(pose, consumer, swell * 1.12F, HEIGHT, age * 0.11F, 0.0F, 1.0F, 0.45F, 0.3F, 0.55F * power);
            ribbon(pose, consumer, swell * 1.12F, HEIGHT, age * 0.11F, Mth.PI, 1.0F, 0.45F, 0.3F, 0.55F * power);
        }
        // On the ground: the outline first, then the mark itself, turning, and a ring that beats outward from it.
        VertexConsumer mark = buffers.getBuffer(MARK);
        float shown = Math.max(0.3F * warm * (1.0F - power), power);
        disc(pose, mark, radius * (1.0F + 0.25F * power), 0.06F, age * 2.5F, 1.0F, 0.2F, 0.16F, shown);
        if (power > 0.0F) {
            float beat = (age * 0.05F) % 1.0F;
            disc(pose, mark, radius * (1.2F + 1.4F * beat), 0.09F, -age * 1.5F, 1.0F, 0.35F, 0.25F, power * (1.0F - beat) * 0.7F);
        }
        pose.popPose();
        super.render(beam, yaw, partialTick, pose, buffers, light);
    }

    /** A many-sided tube from the ground up; its texture turns about it and runs down it. */
    private static void column(PoseStack pose, VertexConsumer consumer, float radius, float height, float turnDegrees,
                               float scroll, float red, float green, float blue, float alpha, float wraps) {
        pose.pushPose();
        pose.mulPose(Vector3f.YP.rotationDegrees(turnDegrees));
        Matrix4f matrix = pose.last().pose();
        Matrix3f normal = pose.last().normal();
        float tall = height / 12.0F;
        for (int i = 0; i < SIDES; i++) {
            float a0 = Mth.TWO_PI * i / SIDES;
            float a1 = Mth.TWO_PI * (i + 1) / SIDES;
            float x0 = Mth.cos(a0) * radius;
            float z0 = Mth.sin(a0) * radius;
            float x1 = Mth.cos(a1) * radius;
            float z1 = Mth.sin(a1) * radius;
            float u0 = wraps * i / SIDES;
            float u1 = wraps * (i + 1) / SIDES;
            // It fades into the rift at the top rather than ending.
            vertex(consumer, matrix, normal, x0, 0.0F, z0, u0, scroll + tall, red, green, blue, alpha);
            vertex(consumer, matrix, normal, x1, 0.0F, z1, u1, scroll + tall, red, green, blue, alpha);
            vertex(consumer, matrix, normal, x1, height, z1, u1, scroll, red, green, blue, 0.0F);
            vertex(consumer, matrix, normal, x0, height, z0, u0, scroll, red, green, blue, 0.0F);
        }
        pose.popPose();
    }

    /** A band wound round the column like the thread of a screw, climbing as it turns. */
    private static void ribbon(PoseStack pose, VertexConsumer consumer, float radius, float height, float phase, float offset,
                               float red, float green, float blue, float alpha) {
        Matrix4f matrix = pose.last().pose();
        Matrix3f normal = pose.last().normal();
        int steps = 40;
        float width = 1.3F;
        for (int i = 0; i < steps; i++) {
            float y0 = height * i / steps;
            float y1 = height * (i + 1) / steps;
            float a0 = offset + phase + y0 * 0.33F;
            float a1 = offset + phase + y1 * 0.33F;
            float f0 = alpha * (1.0F - (float) i / steps);
            float f1 = alpha * (1.0F - (float) (i + 1) / steps);
            vertex(consumer, matrix, normal, Mth.cos(a0) * radius, y0, Mth.sin(a0) * radius, 0.0F, 0.0F, red, green, blue, f0);
            vertex(consumer, matrix, normal, Mth.cos(a1) * radius, y1, Mth.sin(a1) * radius, 0.25F, 0.0F, red, green, blue, f1);
            vertex(consumer, matrix, normal, Mth.cos(a1) * radius, y1 + width, Mth.sin(a1) * radius, 0.25F, 0.12F, red, green, blue, f1);
            vertex(consumer, matrix, normal, Mth.cos(a0) * radius, y0 + width, Mth.sin(a0) * radius, 0.0F, 0.12F, red, green, blue, f0);
        }
    }

    private static void disc(PoseStack pose, VertexConsumer consumer, float radius, float lift, float turnDegrees, float red,
                             float green, float blue, float alpha) {
        if (alpha <= 0.01F) {
            return;
        }
        pose.pushPose();
        pose.mulPose(Vector3f.YP.rotationDegrees(turnDegrees));
        Matrix4f matrix = pose.last().pose();
        Matrix3f normal = pose.last().normal();
        vertex(consumer, matrix, normal, -radius, lift, -radius, 0.0F, 0.0F, red, green, blue, alpha);
        vertex(consumer, matrix, normal, -radius, lift, radius, 0.0F, 1.0F, red, green, blue, alpha);
        vertex(consumer, matrix, normal, radius, lift, radius, 1.0F, 1.0F, red, green, blue, alpha);
        vertex(consumer, matrix, normal, radius, lift, -radius, 1.0F, 0.0F, red, green, blue, alpha);
        pose.popPose();
    }

    private static void vertex(VertexConsumer consumer, Matrix4f matrix, Matrix3f normal, float x, float y, float z, float u,
                               float v, float red, float green, float blue, float alpha) {
        consumer.vertex(matrix, x, y, z).color(red, green, blue, alpha).uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(LightTexture.FULL_BRIGHT).normal(normal, 0.0F, 1.0F, 0.0F).endVertex();
    }

    @Override
    public boolean shouldRender(EyeBeam beam, Frustum frustum, double x, double y, double z) {
        return true;
    }

    @Override
    public ResourceLocation getTextureLocation(EyeBeam beam) {
        return TEXTURE;
    }
}
