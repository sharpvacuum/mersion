package com.dentomas.deathgoddess.client.render;

import com.dentomas.deathgoddess.DeathGoddessMod;
import com.dentomas.deathgoddess.client.ClientSetup;
import com.dentomas.deathgoddess.client.model.GoddessEternalModel;
import com.dentomas.deathgoddess.client.model.GoddessModel;
import com.dentomas.deathgoddess.client.model.GoddessUnveiledModel;
import com.dentomas.deathgoddess.entity.GoddessAction;
import com.dentomas.deathgoddess.entity.GoddessOfDeath;
import com.mojang.blaze3d.vertex.PoseStack;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * She has three models: the veiled one of her first three phases, one for the fourth and fifth, and
 * one for the last. In the Punishment of the Five the same model is drawn many times her size and
 * without its lower half, and wherever she comes apart or together she does it from one end to the
 * other; see {@link GoddessFade}.
 */
public class GoddessRenderer extends MobRenderer<GoddessOfDeath, GoddessModel> {
    private static final ResourceLocation TEXTURE = DeathGoddessMod.id("textures/entity/goddess_of_death.png");
    private static final ResourceLocation FINAL_TEXTURE =
            DeathGoddessMod.id("textures/entity/goddess_of_death_final.png");
    private static final ResourceLocation UNVEILED_TEXTURE =
            DeathGoddessMod.id("textures/entity/goddess_of_death_unveiled.png");
    private static final ResourceLocation ETERNAL_TEXTURE =
            DeathGoddessMod.id("textures/entity/goddess_of_death_eternal.png");

    private static final float SHADOW = 0.9F;
    /** How much of her, in blocks at her own size, is under the ground when she is the giant: all of her below the waist. */
    private static final float GIANT_SINK = 2.0F;
    /** In her end in the last phase, the ticks of her collapse between which she goes up in light from the feet. */
    public static final int LAST_LIGHT_FROM = 196;
    public static final int LAST_LIGHT_UNTIL = 300;

    private final GoddessModel veiled;
    private final GoddessModel unveiled;
    private final GoddessModel eternal;
    /** How many times her own size she is being drawn, and whether the line of {@link GoddessFade} is in use. */
    private float size = 1.0F;
    private boolean fading;

    public GoddessRenderer(EntityRendererProvider.Context context) {
        super(context, new GoddessModel(context.bakeLayer(ClientSetup.GODDESS_LAYER)), SHADOW);
        this.veiled = this.model;
        this.unveiled = new GoddessUnveiledModel(context.bakeLayer(ClientSetup.GODDESS_UNVEILED_LAYER));
        this.eternal = new GoddessEternalModel(context.bakeLayer(ClientSetup.GODDESS_ETERNAL_LAYER));
        this.addLayer(new GoddessGlowLayer(this));
        this.addLayer(new MarionetteStringsLayer(this));
    }

    /** True while whatever is being drawn of her should be drawn with {@link GoddessFade}; for her layers. */
    public boolean fading() {
        return this.fading;
    }

    @Override
    public void render(GoddessOfDeath entity, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers,
                       int light) {
        // The layers ask the renderer for its model, so they follow the change with it.
        this.model = entity.isEternal() ? this.eternal : entity.isUnveiled() ? this.unveiled : this.veiled;
        this.size = 1.0F;
        this.fading = false;
        float sink = 0.0F;
        if (GoddessFade.ready()) {
            // Everything of hers already collected is drawn first, with whatever line it was given.
            GoddessFade.flush(buffers);
            float feet = (float) (Mth.lerp(partialTick, entity.yOld, entity.getY())
                    - this.entityRenderDispatcher.camera.getPosition().y);
            GoddessAction action = entity.getAction();
            int collapse = entity.collapseTicks();
            if (action == GoddessAction.PUNISHMENT_OF_THE_FIVE && entity.isAlive()) {
                float t = entity.clientActionTicks() + partialTick;
                this.fading = true;
                if (t < GoddessOfDeath.GIANT_FROM) {
                    // She comes apart from the ground up, and there is a while when there is none of her anywhere.
                    float gone = t / (GoddessOfDeath.GIANT_FROM - 16.0F);
                    GoddessFade.set(feet + Mth.lerp(gone, -1.2F, 6.4F), 1.1F, 0.9F, gone >= 1.0F ? 0.0F : 1.0F, 0.75F, 0.05F,
                            0.1F, 1.0F);
                } else if (t < GoddessOfDeath.GIANT_UNTIL) {
                    float risen = ease((t - GoddessOfDeath.GIANT_FROM) / 46.0F);
                    float leaving = ease((GoddessOfDeath.GIANT_UNTIL - t) / 22.0F);
                    this.size = GoddessOfDeath.GIANT_SCALE;
                    // Up out of the ground as she takes shape, and back into it at the end.
                    sink = (GIANT_SINK + (1.0F - risen) * 1.5F + (1.0F - leaving) * 0.6F) * this.size;
                    GoddessFade.set(feet + 0.5F, 12.0F, 0.0F, Math.min(ease((t - GoddessOfDeath.GIANT_FROM) / 26.0F), leaving),
                            0.0F, 0.0F, 0.0F, 0.0F);
                } else {
                    // Together again from the head down, where she first stood.
                    float back = (t - GoddessOfDeath.GIANT_UNTIL - 9.0F) / 20.0F;
                    GoddessFade.set(feet + Mth.lerp(Mth.clamp(back, 0.0F, 1.0F), 6.4F, -1.2F), 1.1F, 0.9F, back <= 0.0F ? 0.0F : 1.0F,
                            0.75F, 0.05F, 0.1F, 1.0F);
                }
            } else if (entity.isEternal() && collapse >= LAST_LIGHT_FROM) {
                // Her end: the light takes her from the feet up, and what it has taken is gone.
                float taken = (collapse + partialTick - LAST_LIGHT_FROM) / (LAST_LIGHT_UNTIL - LAST_LIGHT_FROM);
                this.fading = true;
                GoddessFade.set(feet + Mth.lerp(Mth.clamp(taken, 0.0F, 1.0F), 0.5F, 12.5F), 1.6F, 1.5F, taken >= 1.0F ? 0.0F : 1.0F,
                        1.0F, 0.86F, 0.6F, 1.0F);
            }
        }
        this.shadowRadius = this.fading ? 0.0F : SHADOW;
        pose.pushPose();
        pose.translate(0.0D, -sink, 0.0D);
        super.render(entity, yaw, partialTick, pose, buffers, light);
        pose.popPose();
        if (this.fading) {
            GoddessFade.flush(buffers);
            this.fading = false;
        }
    }

    private static float ease(float x) {
        x = Mth.clamp(x, 0.0F, 1.0F);
        return x * x * (3.0F - 2.0F * x);
    }

    @Override
    protected void scale(GoddessOfDeath entity, PoseStack pose, float partialTick) {
        pose.scale(this.size, this.size, this.size);
    }

    @Nullable
    @Override
    protected RenderType getRenderType(GoddessOfDeath entity, boolean bodyVisible, boolean translucent, boolean glowing) {
        if (this.fading && bodyVisible) {
            return GoddessFade.body(this.getTextureLocation(entity));
        }
        return super.getRenderType(entity, bodyVisible, translucent, glowing);
    }

    @Override
    public boolean shouldRender(GoddessOfDeath entity, Frustum frustum, double x, double y, double z) {
        // The giant is drawn far from where she stands and far larger than any box she is given.
        return entity.getAction() == GoddessAction.PUNISHMENT_OF_THE_FIVE || super.shouldRender(entity, frustum, x, y, z);
    }

    @Override
    public ResourceLocation getTextureLocation(GoddessOfDeath entity) {
        if (entity.isEternal()) {
            return ETERNAL_TEXTURE;
        }
        if (entity.isUnveiled()) {
            return UNVEILED_TEXTURE;
        }
        return entity.isFinalAct() ? FINAL_TEXTURE : TEXTURE;
    }

    @Override
    protected float getFlipDegrees(GoddessOfDeath entity) {
        // The death animation does its own collapsing.
        return 0.0F;
    }
}
