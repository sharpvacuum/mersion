package com.dentomas.deathgoddess.client.render;

import com.dentomas.deathgoddess.DeathGoddessMod;
import com.dentomas.deathgoddess.client.model.GoddessModel;
import com.dentomas.deathgoddess.entity.GoddessOfDeath;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * Fullbright pupils, plus pulsing wounds of light across cloth and bone once she is enraged. In the third phase
 * the wounds are her cracks, the crown and the mandorla.
 */
public class GoddessGlowLayer extends RenderLayer<GoddessOfDeath, GoddessModel> {
    private static final ResourceLocation EYES = DeathGoddessMod.id("textures/entity/goddess_of_death_glow.png");
    private static final ResourceLocation ENRAGED = DeathGoddessMod.id("textures/entity/goddess_of_death_enraged.png");
    private static final ResourceLocation FINAL = DeathGoddessMod.id("textures/entity/goddess_of_death_final_glow.png");
    private static final ResourceLocation UNVEILED = DeathGoddessMod.id("textures/entity/goddess_of_death_unveiled_glow.png");
    private static final ResourceLocation ETERNAL = DeathGoddessMod.id("textures/entity/goddess_of_death_eternal_glow.png");

    private final GoddessRenderer renderer;

    public GoddessGlowLayer(GoddessRenderer parent) {
        super(parent);
        this.renderer = parent;
    }

    /** Where part of her is not there, what glows on her is not there either. */
    private RenderType type(ResourceLocation texture) {
        return this.renderer.fading() ? GoddessFade.glow(texture) : RenderType.eyes(texture);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, GoddessOfDeath entity, float limbSwing,
                       float limbSwingAmount, float partialTick, float age, float headYaw, float headPitch) {
        int collapse = entity.collapseTicks();
        float fade = 1.0F - Mth.clamp((collapse + partialTick) / (GoddessOfDeath.DEATH_TICKS * 0.7F), 0.0F, 1.0F);
        if (collapse == 0) {
            fade = 1.0F;
        } else if (entity.isEternal()) {
            // Her end in the last phase: every wound burns brighter and faster until the light takes her.
            float t = collapse + partialTick;
            float fever = Mth.clamp(t / GoddessRenderer.LAST_LIGHT_FROM, 0.0F, 1.0F);
            fade = 1.0F + fever * (0.35F + 0.35F * Mth.sin(t * (0.25F + 0.5F * fever)));
        }
if (fade <= 0.0F) {
            return;
        }
        boolean enraged = entity.isEnraged();
        float brightness = fade;
        if (enraged) {
            // The wounds beat faster and never quite go dark once the third phase has her.
            brightness *= entity.isFinalAct() ? 0.8F + 0.2F * Mth.sin(age * 0.45F) : 0.6F + 0.4F * Mth.sin(age * 0.18F);
        }
        RenderType wounds = this.type(entity.isEternal() ? ETERNAL : entity.isUnveiled() ? UNVEILED
                : entity.isFinalAct() ? FINAL : enraged ? ENRAGED : EYES);
this.getParentModel().renderToBuffer(pose, buffers.getBuffer(wounds), LightTexture.FULL_BRIGHT,
                OverlayTexture.NO_OVERLAY, brightness, brightness, brightness, 1.0F);
        if (enraged) {
            // Keep the pupils steady while the wounds pulse.
            this.getParentModel().renderToBuffer(pose, buffers.getBuffer(this.type(EYES)), LightTexture.FULL_BRIGHT,
                    OverlayTexture.NO_OVERLAY, fade, fade, fade, 1.0F);
        }
    }
}
