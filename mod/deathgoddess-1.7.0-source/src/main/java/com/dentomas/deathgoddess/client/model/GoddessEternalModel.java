package com.dentomas.deathgoddess.client.model;

import com.dentomas.deathgoddess.entity.GoddessOfDeath;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * Fifth phase. The hood is gone and the dark looks out of every side of her head; an eye stands
 * open over her heart, and a wheel of eyes goes round her. The mesh is {@link GoddessPhaseLayers#createEternal()}.
 */
public class GoddessEternalModel extends GoddessUnveiledModel {
    private final ModelPart[] sideEyes = new ModelPart[GoddessPhaseLayers.SIDE_EYES];
    private final ModelPart[] sidePupils = new ModelPart[GoddessPhaseLayers.SIDE_EYES];
    private final ModelPart chestEye;
    private final ModelPart chestPupil;
    private final ModelPart orbit;
    private final ModelPart[] orbitEyes = new ModelPart[GoddessPhaseLayers.ORBIT_EYES];
    private final ModelPart[] orbitPupils = new ModelPart[GoddessPhaseLayers.ORBIT_EYES];
    private final ModelPart wheel;

    public GoddessEternalModel(ModelPart root) {
        super(root);
        for (int i = 0; i < this.sideEyes.length; i++) {
            this.sideEyes[i] = this.head.getChild("side_eye_" + i);
            this.sidePupils[i] = this.sideEyes[i].getChild("side_pupil_" + i);
        }
        this.chestEye = this.chest.getChild("chest_eye");
        this.chestPupil = this.chestEye.getChild("chest_pupil");
        ModelPart all = root.getChild("all");
        this.orbit = all.getChild("orbit");
        for (int i = 0; i < this.orbitEyes.length; i++) {
            this.orbitEyes[i] = this.orbit.getChild("orbit_eye_" + i);
            this.orbitPupils[i] = this.orbitEyes[i].getChild("orbit_pupil_" + i);
        }
        this.wheel = all.getChild("wheel");
    }

    @Override
    public void setupAnim(GoddessOfDeath entity, float limbSwing, float limbSwingAmount, float age, float headYaw,
                          float headPitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, age, headYaw, headPitch);
        float since = entity.eternalTicks + this.partialTick;
        float dying = dying(entity, this.partialTick);
        float life = 1.0F - Mth.clamp(dying * 2.5F, 0.0F, 1.0F);
        // Everything of this phase grows in over its first second and a half, and goes first when she dies.
        float grown = growth((since - 2.0F) / 28.0F) * life;

        animateVoidEyes(this.sideEyes, this.sidePupils, GoddessPhaseLayers.SIDE_EYE_WIDTH, age, since, dying, false, true, 31);

        // The eye over her heart opens sideways, like a wound, and follows whoever her head is turned to.
        float lids = grown * (0.85F + 0.15F * Mth.sin(age * 0.11F));
        float blink = (age + 17.0F) % 97.0F;
        if (blink < 6.0F) {
            lids *= Math.abs(blink - 3.0F) / 3.0F;
        }
        this.chestEye.visible = lids > 0.03F;
        this.chestEye.xScale = Math.max(lids, 0.03F);
        this.chestPupil.x += Mth.clamp(headYaw / 50.0F, -1.0F, 1.0F) * 0.9F;
        this.chestPupil.y += Mth.clamp(headPitch / 40.0F, -1.0F, 1.0F) * 0.8F;

        this.orbit.visible = grown > 0.02F;
        this.orbit.xScale = Math.max(grown, 0.02F);
        this.orbit.zScale = Math.max(grown, 0.02F);
        this.orbit.yRot += (age * 0.045F) % Mth.TWO_PI;
        this.orbit.y += Mth.sin(age * 0.05F) * 1.6F;
        for (int i = 0; i < this.orbitEyes.length; i++) {
            ModelPart eye = this.orbitEyes[i];
            float period = 60.0F + (i * 37 % 50);
            float shut = (age + i * 23.0F) % period;
            eye.yScale *= shut < 6.0F ? Math.max(0.05F, Math.abs(shut - 3.0F) / 3.0F) : 1.0F;
            eye.y += Mth.sin(age * 0.08F + i * 1.7F) * 1.2F;
            int step = Mth.floor(age / (18.0F + i % 3 * 6.0F));
            this.orbitPupils[i].x += (hash(step, i + 211) * 2.0F - 1.0F) * 1.7F;
            this.orbitPupils[i].y += (hash(step, i + 307) * 2.0F - 1.0F) * 0.8F;
        }

        // The rim the eyes run on turns the other way, low about her skirts.
        float rim = grown * 0.82F;
        this.wheel.visible = rim > 0.02F;
        this.wheel.xScale = Math.max(rim, 0.02F);
        this.wheel.yScale = Math.max(rim, 0.02F);
        this.wheel.yRot -= (age * 0.02F) % Mth.TWO_PI;
        this.wheel.xRot += Mth.sin(age * 0.03F) * 0.06F;

        // What the third phase gave her is larger now.
        float more = 1.0F + 0.25F * grown;
        this.mandorla.xScale *= more;
        this.mandorla.yScale *= more;
        this.crownTall.yScale *= 1.0F + 0.35F * grown;
        for (ModelPart wing : this.wings) {
            wing.xScale *= more;
            wing.yScale *= more;
            wing.zScale *= more;
        }
    }
}
