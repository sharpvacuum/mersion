package com.dentomas.deathgoddess.client.model;

import com.dentomas.deathgoddess.entity.GoddessAction;
import com.dentomas.deathgoddess.entity.GoddessOfDeath;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * Fourth phase. The veil is gone from her face and there is no face: a dark with eyes in it, each
 * of which blinks and looks about on its own. The mesh is {@link GoddessPhaseLayers#createUnveiled()}.
 */
public class GoddessUnveiledModel extends GoddessModel {
    /** Ticks after the veil comes off at which the first eye opens, and how long after it each of the others does. */
    private static final float FIRST_EYE = 5.0F;
    private static final float EYE_EVERY = 3.4F;
    /** How long the veil she tore off lasts in her hand. */
    private static final float VEIL_LASTS = 46.0F;

    protected final ModelPart chest;
    protected final ModelPart head;
    private final ModelPart[] voidEyes = new ModelPart[GoddessPhaseLayers.VOID_EYES];
    private final ModelPart[] voidPupils = new ModelPart[GoddessPhaseLayers.VOID_EYES];
    private final ModelPart tornRight;
    private final ModelPart tornLeft;
    private final ModelPart tears;
    private final ModelPart veilHeld;

    public GoddessUnveiledModel(ModelPart root) {
        super(root);
        this.chest = root.getChild("all").getChild("torso").getChild("chest");
        this.head = this.chest.getChild("head");
        for (int i = 0; i < this.voidEyes.length; i++) {
            this.voidEyes[i] = this.head.getChild("void_eye_" + i);
            this.voidPupils[i] = this.voidEyes[i].getChild("void_pupil_" + i);
        }
        this.tornRight = this.head.getChild("veil_torn_r");
        this.tornLeft = this.head.getChild("veil_torn_l");
        this.tears = this.head.getChild("void_tears");
        this.veilHeld = this.chest.getChild("arm_top_r").getChild("forearm_top_r").getChild("hand_top_r").getChild("veil_held");
    }

    @Override
    public void setupAnim(GoddessOfDeath entity, float limbSwing, float limbSwingAmount, float age, float headYaw,
                          float headPitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, age, headYaw, headPitch);
        float since = entity.unveiledTicks + this.partialTick;
        float dying = dying(entity, this.partialTick);
        GoddessAction action = entity.getAction();
        // Every eye on whoever is in front of her: while they first open, and for the attack that is nothing but looking.
        boolean staring = action == GoddessAction.UNVEILING || action == GoddessAction.UNBLINKING;
        animateVoidEyes(this.voidEyes, this.voidPupils, GoddessPhaseLayers.VOID_EYE_WIDTH, age, since, dying, staring,
                entity.isEternal(), 0);

        this.tornRight.zRot += Mth.sin(age * 0.07F) * 0.07F;
        this.tornRight.xRot += Mth.sin(age * 0.05F + 0.4F) * 0.05F;
        this.tornLeft.zRot -= Mth.sin(age * 0.07F + 0.9F) * 0.07F;
        this.tornLeft.xRot += Mth.sin(age * 0.05F + 1.7F) * 0.05F;

        // The dark takes a few seconds to run down her front.
        float run = growth((since - 16.0F) / 70.0F);
        this.tears.visible = run > 0.01F;
        this.tears.yScale = Math.max(run, 0.01F);

        // The veil itself hangs from the hand that tore it off, and comes apart there.
        boolean holding = action == GoddessAction.UNVEILING && since < VEIL_LASTS;
        this.veilHeld.visible = holding;
        if (holding) {
            float left = 1.0F - since / VEIL_LASTS;
            this.veilHeld.yScale = Math.max(left, 0.01F);
            this.veilHeld.xScale = 0.35F + 0.65F * left;
            this.veilHeld.zRot += Mth.sin(age * 0.6F) * 0.25F * left;
            this.veilHeld.xRot += Mth.cos(age * 0.45F) * 0.2F;
        }
    }

    /**
     * Eyes set in the dark. They open one after another once it is uncovered, then each keeps its own
     * time: blinking, holding a direction, snapping to the next. In death they shut in the same order.
     */
    protected static void animateVoidEyes(ModelPart[] eyes, ModelPart[] pupils, float[] widths, float age, float since,
                                          float dying, boolean staring, boolean restless, int salt) {
        float speed = restless ? 1.9F : 1.2F;
        for (int i = 0; i < eyes.length; i++) {
            ModelPart eye = eyes[i];
            ModelPart pupil = pupils[i];
            int id = i + salt;
            float opened = Mth.clamp((since - FIRST_EYE - i * EYE_EVERY) / 4.0F, 0.0F, 1.0F);
            float period = 46.0F + (id * 29 % 70);
            float blink = (age + id * 41.0F) % period;
            float open = blink < 5.0F ? Math.abs(blink - 2.5F) / 2.5F : 1.0F;
            if (staring) {
                open = 1.3F;
            }
            // Thrown wide for an instant as each one first opens.
            open *= opened * (1.0F + 0.45F * Mth.sin(opened * Mth.PI));
            open *= 1.0F - Mth.clamp((dying * 1.6F - (float) i / eyes.length) * 6.0F, 0.0F, 1.0F);
            eye.visible = open > 0.03F;
            eye.yScale *= Math.max(0.04F, open);
            eye.zRot += Mth.sin(age * 0.04F + id * 1.3F) * 0.1F;

            if (staring) {
                pupil.xScale *= 1.35F;
                pupil.yScale *= 1.35F;
                continue;
            }
            float segment = age * speed / (16.0F + (id % 5) * 7.0F) + id * 0.41F;
            int step = Mth.floor(segment);
            float snap = Mth.clamp((segment - step) * 6.0F, 0.0F, 1.0F);
            float wanderX = Mth.lerp(snap, hash(step - 1, id), hash(step, id)) * 2.0F - 1.0F;
            float wanderY = Mth.lerp(snap, hash(step - 1, id + 97), hash(step, id + 97)) * 2.0F - 1.0F;
            pupil.x += wanderX * widths[i] * 0.24F;
            pupil.y += wanderY * widths[i] * 0.1F;
        }
    }
}
