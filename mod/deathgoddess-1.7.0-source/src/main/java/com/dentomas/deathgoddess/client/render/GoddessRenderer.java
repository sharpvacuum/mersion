package com.dentomas.deathgoddess.client.render;

import com.dentomas.deathgoddess.DeathGoddessMod;
import com.dentomas.deathgoddess.client.ClientSetup;
import com.dentomas.deathgoddess.client.model.GoddessEternalModel;
import com.dentomas.deathgoddess.client.model.GoddessModel;
import com.dentomas.deathgoddess.client.model.GoddessUnveiledModel;
import com.dentomas.deathgoddess.entity.GoddessOfDeath;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/** She has three models: the veiled one of her first three phases, and one each for the fourth and the fifth. */
public class GoddessRenderer extends MobRenderer<GoddessOfDeath, GoddessModel> {
    private static final ResourceLocation TEXTURE = DeathGoddessMod.id("textures/entity/goddess_of_death.png");
    private static final ResourceLocation FINAL_TEXTURE =
            DeathGoddessMod.id("textures/entity/goddess_of_death_final.png");
    private static final ResourceLocation UNVEILED_TEXTURE =
            DeathGoddessMod.id("textures/entity/goddess_of_death_unveiled.png");
    private static final ResourceLocation ETERNAL_TEXTURE =
            DeathGoddessMod.id("textures/entity/goddess_of_death_eternal.png");

    private final GoddessModel veiled;
    private final GoddessModel unveiled;
    private final GoddessModel eternal;

    public GoddessRenderer(EntityRendererProvider.Context context) {
        super(context, new GoddessModel(context.bakeLayer(ClientSetup.GODDESS_LAYER)), 0.9F);
        this.veiled = this.model;
        this.unveiled = new GoddessUnveiledModel(context.bakeLayer(ClientSetup.GODDESS_UNVEILED_LAYER));
        this.eternal = new GoddessEternalModel(context.bakeLayer(ClientSetup.GODDESS_ETERNAL_LAYER));
        this.addLayer(new GoddessGlowLayer(this));
        this.addLayer(new MarionetteStringsLayer(this));
    }

    @Override
    public void render(GoddessOfDeath entity, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers,
                       int light) {
        // The layers ask the renderer for its model, so they follow the change with it.
        this.model = entity.isEternal() ? this.eternal : entity.isUnveiled() ? this.unveiled : this.veiled;
        super.render(entity, yaw, partialTick, pose, buffers, light);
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
