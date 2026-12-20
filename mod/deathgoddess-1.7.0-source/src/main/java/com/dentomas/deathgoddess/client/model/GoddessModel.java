package com.dentomas.deathgoddess.client.model;

import com.dentomas.deathgoddess.entity.GoddessAction;
import com.dentomas.deathgoddess.entity.GoddessOfDeath;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * Keyframed actions come from {@link GoddessAnimations}; everything that must never repeat exactly
 * (the eyes, the cloth, the twitching fingers, the hover) is layered on top procedurally.
 */
public class GoddessModel extends HierarchicalModel<GoddessOfDeath> {
    private static final float DEG = Mth.DEG_TO_RAD;
    private static final String[] PAIRS = {"top", "mid", "low"};
    private static final String[] SIDES = {"r", "l"};
    private static final String[] TRAINS = {"train_r", "train_l", "train_back", "train_front_r", "train_front_l",
            "train_back_r", "train_back_l"};

    private final ModelPart root;
    private final ModelPart all;
    private final ModelPart torso;
    private final ModelPart head;
    private final ModelPart skirt;
    private final ModelPart skirtMid;
    private final ModelPart skirtLow;
    private final ModelPart veilFront;
    private final ModelPart veilFront2;
    private final ModelPart veilBack;
    private final ModelPart veilSideR;
    private final ModelPart veilSideL;
    private final ModelPart crownRing;
    private final ModelPart halo;
    // Third-phase parts: hidden and unanimated until entity.isFinalAct().
    protected final ModelPart crownTall;
    protected final ModelPart mandorla;
private final List<ModelPart> crownBlades = new ArrayList<>();
    private final List<ModelPart> mandorlaBlades = new ArrayList<>();
    protected final List<ModelPart> wings = new ArrayList<>();
    private final List<ModelPart> shoulders = new ArrayList<>();
    private final List<ModelPart> wingSpines = new ArrayList<>();
    private final List<ModelPart> wingTips = new ArrayList<>();
    private final List<ModelPart> wingCloth = new ArrayList<>();
    /** +1 for left wing parts and -1 for right ones, parallel to the wing lists. */
    private final List<Float> wingSpineSide = new ArrayList<>();
    private final List<Float> wingClothSide = new ArrayList<>();
    private final ModelPart[] eyes = new ModelPart[GoddessModelLayer.EYE_COUNT];
    private final ModelPart[] pupils = new ModelPart[GoddessModelLayer.EYE_COUNT];
    private final List<ModelPart> panels = new ArrayList<>();
    private final List<ModelPart> trains = new ArrayList<>();
    private final List<ModelPart> arms = new ArrayList<>();
    private final List<ModelPart> fingers = new ArrayList<>();
    private final List<ModelPart> fingertips = new ArrayList<>();
    /** Root-to-hand chains, used to hang the marionette strings from each wrist. */
    private final ModelPart[][] handChains = new ModelPart[6][];
    protected float partialTick;

    public GoddessModel(ModelPart root) {
        this.root = root;
        this.all = root.getChild("all");
        this.torso = this.all.getChild("torso");
        ModelPart chest = this.torso.getChild("chest");
        this.head = chest.getChild("head");
        this.skirt = this.all.getChild("skirt");
        this.skirtMid = this.skirt.getChild("skirt_mid");
        this.skirtLow = this.skirtMid.getChild("skirt_low");
        this.veilFront = this.head.getChild("veil_front");
        this.veilFront2 = this.head.getChild("veil_front2");
        this.veilBack = this.head.getChild("veil_back");
        this.veilSideR = this.head.getChild("veil_side_r");
        this.veilSideL = this.head.getChild("veil_side_l");
        this.crownRing = this.head.getChild("crown").getChild("crown_ring");
        this.halo = this.all.getChild("halo");
        for (int i = 0; i < this.eyes.length; i++) {
            this.eyes[i] = this.halo.getChild("eye_" + i);
            this.pupils[i] = this.eyes[i].getChild("pupil_" + i);
        }
        this.crownTall = this.head.getChild("crown").getChild("crown_tall");
        for (int i = 0; this.crownTall.hasChild("crown_blade_" + i); i++) {
            this.crownBlades.add(this.crownTall.getChild("crown_blade_" + i));
        }
        this.mandorla = this.all.getChild("mandorla");
        for (int i = 0; this.mandorla.hasChild("mandorla_blade_" + i); i++) {
            this.mandorlaBlades.add(this.mandorla.getChild("mandorla_blade_" + i));
        }
        for (String side : SIDES) {
            float sign = side.equals("l") ? 1.0F : -1.0F;
            ModelPart wing = chest.getChild("wing_" + side);
            this.wings.add(wing);
            this.shoulders.add(chest.getChild("shoulder_" + side));
            for (int i = 0; wing.hasChild("wing_" + side + "_spine_" + i); i++) {
                ModelPart spine = wing.getChild("wing_" + side + "_spine_" + i);
                this.wingSpines.add(spine);
                this.wingTips.add(spine.getChild("wing_" + side + "_tip_" + i));
                this.wingSpineSide.add(sign);
            }
            for (int i = 0; wing.hasChild("wing_" + side + "_cloth_" + i); i++) {
                this.wingCloth.add(wing.getChild("wing_" + side + "_cloth_" + i));
                this.wingClothSide.add(sign);
            }
        }
        for (int i = 0; this.skirt.hasChild("panel_" + i); i++) {
            this.panels.add(this.skirt.getChild("panel_" + i));
        }
        for (String name : TRAINS) {
            this.trains.add(this.skirtLow.getChild(name));
        }
        int chain = 0;
        for (String pair : PAIRS) {
            for (String side : SIDES) {
                String key = pair + "_" + side;
                ModelPart arm = chest.getChild("arm_" + key);
                ModelPart forearm = arm.getChild("forearm_" + key);
                ModelPart hand = forearm.getChild("hand_" + key);
                this.arms.add(arm);
                this.handChains[chain++] = new ModelPart[]{this.all, this.torso, chest, arm, forearm, hand};
                for (int f = 0; f < 4; f++) {
                    ModelPart finger = hand.getChild("finger_" + key + "_" + f);
                    this.fingers.add(finger);
                    this.fingertips.add(finger.getChild("fingertip_" + key + "_" + f));
                }
                this.fingers.add(hand.getChild("thumb_" + key));
                this.fingertips.add(hand.getChild("thumb_" + key).getChild("thumbtip_" + key));
            }
        }
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    public ModelPart[][] handChains() {
        return this.handChains;
    }

    @Override
    public void prepareMobModel(GoddessOfDeath entity, float limbSwing, float limbSwingAmount, float partialTick) {
        this.partialTick = partialTick;
    }

    @Override
    public void setupAnim(GoddessOfDeath entity, float limbSwing, float limbSwingAmount, float age, float headYaw,
                          float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);

        float dying = dying(entity, this.partialTick);
// Fades all living motion out during the first fifth of the death animation.
        float life = 1.0F - Mth.clamp(dying * 5.0F, 0.0F, 1.0F);
        GoddessAction action = entity.getAction();
        // The halo stares, unblinking, for the two spells it powers.
        boolean gazing = action == GoddessAction.GAZE || action == GoddessAction.REQUIEM;
        boolean enraged = entity.isEnraged();

        this.animate(entity.idleAnim, GoddessAnimations.IDLE, age);
        for (GoddessAction each : GoddessAction.VALUES) {
            AnimationDefinition definition = GoddessAnimations.forAction(each);
            if (definition != null) {
                this.animate(entity.actionAnims[each.ordinal()], definition, age, entity.animationSpeed(each));
            }
        }
        // In the last phase she does not fall: see GoddessAnimations.LAST_LIGHT.
        this.animate(entity.deathAnim, entity.isEternal() ? GoddessAnimations.LAST_LIGHT : GoddessAnimations.DEATH, age);

        this.head.yRot += headYaw * DEG * life;
        this.head.xRot += headPitch * DEG * 0.7F * life;

        // She hovers; when she drifts forward everything loose trails behind her.
        float move = Math.min(limbSwingAmount, 1.0F) * life;
        this.all.y += (Mth.sin(age * 0.055F) * 0.7F - 0.6F) * life;
        this.torso.xRot += move * 0.16F;
        this.skirt.xRot += move * 0.08F;
        this.skirtMid.xRot += move * 0.12F + Mth.sin(age * 0.05F) * 0.012F;
        this.skirtLow.xRot += move * 0.14F + Mth.sin(age * 0.05F - 0.8F) * 0.016F;
        for (ModelPart arm : this.arms) {
            arm.xRot += move * 0.22F;
        }
        for (int i = 0; i < this.panels.size(); i++) {
            ModelPart panel = this.panels.get(i);
            panel.xRot += Mth.sin(age * 0.045F + i * 1.3F) * 0.035F - move * 0.07F;
            panel.zRot += Mth.sin(age * 0.031F + i * 2.1F) * 0.02F;
        }
        for (int i = 0; i < this.trains.size(); i++) {
            ModelPart train = this.trains.get(i);
            train.xRot += Mth.sin(age * 0.04F + i * 1.9F) * 0.05F;
            train.zRot += Mth.cos(age * 0.036F + i * 1.1F) * 0.04F;
        }
        float veil = Mth.sin(age * 0.06F);
        this.veilFront.xRot += veil * 0.03F + move * 0.03F;
        this.veilFront.zRot += Mth.sin(age * 0.043F) * 0.02F;
        this.veilFront2.xRot += Mth.sin(age * 0.06F - 0.7F) * 0.045F;
        this.veilBack.xRot += veil * 0.03F + move * 0.3F;
        this.veilSideR.zRot += Mth.sin(age * 0.05F) * 0.03F + move * 0.05F;
        this.veilSideL.zRot -= Mth.sin(age * 0.05F + 0.6F) * 0.03F + move * 0.05F;
        this.crownRing.zRot += Mth.sin(age * 0.02F) * 0.05F;

        if (entity.isFinalAct()) {
            // Third phase: she hangs a little higher from the threads, and now and then they jerk her.
            float tug = hash(Mth.floor(age / 5.0F), 77) > 0.7F ? Mth.sin(age * 2.1F) * life : 0.0F;
            this.all.y -= 2.0F * life;
            this.head.zRot += tug * 0.12F;
            this.torso.zRot += tug * 0.05F;
        }
        this.animateFinalAct(entity.isFinalAct(), entity.finalActTicks, age, life);

        this.animateFingers(age, life);
        this.animateEyes(age, headYaw, headPitch, dying, gazing, enraged);
    }

    /** The crown, mandorla, wings and shoulder blades grow in over the first second of the third phase. */
    private void animateFinalAct(boolean finalAct, int finalActTicks, float age, float life) {
        this.crownTall.visible = finalAct;
        this.mandorla.visible = finalAct;
        for (int i = 0; i < this.wings.size(); i++) {
            this.wings.get(i).visible = finalAct;
            this.shoulders.get(i).visible = finalAct;
        }
        if (!finalAct) {
            return;
        }
        float t = finalActTicks + this.partialTick;
        float crownGrow = growth(t / 14.0F);
        float mandorlaGrow = growth((t - 4.0F) / 18.0F);
        float wingGrow = growth((t - 8.0F) / 18.0F);
        float shoulderGrow = growth(t / 10.0F);

        scaleIn(this.crownTall, 0.4F + 0.6F * crownGrow, crownGrow);
        for (int i = 0; i < this.crownBlades.size(); i++) {
            ModelPart blade = this.crownBlades.get(i);
            blade.xRot += Mth.sin(age * 0.05F + i * 1.7F) * 0.02F * life;
            blade.zRot += Mth.sin(age * 0.043F + i * 2.3F) * 0.02F * life;
        }

        // Turns slowly behind the halo; it spins in fast while it grows.
        scaleIn(this.mandorla, mandorlaGrow, mandorlaGrow);
        this.mandorla.zRot += (age * 0.012F) % Mth.TWO_PI + (1.0F - mandorlaGrow) * (1.0F - mandorlaGrow) * 3.0F;
        for (int i = 0; i < this.mandorlaBlades.size(); i++) {
            this.mandorlaBlades.get(i).yScale *= 1.0F + 0.04F * Mth.sin(age * 0.09F + i * 0.9F) * life;
        }

        for (int i = 0; i < this.wings.size(); i++) {
            ModelPart wing = this.wings.get(i);
            float sign = i == 0 ? -1.0F : 1.0F;
            scaleIn(wing, wingGrow, wingGrow);
            wing.yRot -= sign * Mth.sin(age * 0.035F) * 0.05F * life;
            scaleIn(this.shoulders.get(i), shoulderGrow, shoulderGrow);
        }
        for (int i = 0; i < this.wingSpines.size(); i++) {
            ModelPart spine = this.wingSpines.get(i);
            float sign = this.wingSpineSide.get(i);
            // Folded against her back at first, then spread.
            spine.zRot *= 0.25F + 0.75F * wingGrow;
            spine.zRot += sign * Mth.sin(age * 0.07F + i * 0.35F) * 0.05F * life;
            this.wingTips.get(i).zRot += sign * Mth.sin(age * 0.09F + i * 0.8F - 0.9F) * 0.08F * life;
        }
        for (int i = 0; i < this.wingCloth.size(); i++) {
            ModelPart cloth = this.wingCloth.get(i);
            float sign = this.wingClothSide.get(i);
            cloth.zRot *= 0.25F + 0.75F * wingGrow;
            cloth.xRot += Mth.sin(age * 0.05F + i * 1.3F) * 0.06F * life;
            cloth.zRot += sign * Mth.sin(age * 0.07F + (i % 4) * 0.35F) * 0.05F * life;
        }
    }

    /** How far through her collapse she is, from 0 to 1; in the fifth phase that begins only when the blow lands. */
    protected static float dying(GoddessOfDeath entity, float partialTick) {
        int collapse = entity.collapseTicks();
        return collapse > 0 ? Mth.clamp((collapse + partialTick) / entity.collapseLength(), 0.0F, 1.0F) : 0.0F;
    }

    /** Ease-out growth from 0 to 1. */
    protected static float growth(float x) {
        float rest = 1.0F - Mth.clamp(x, 0.0F, 1.0F);
        return 1.0F - rest * rest * rest;
    }

    protected static void scaleIn(ModelPart part, float width, float length) {
        // A part scaled to exactly zero would feed infinities to the normal matrix.
        part.visible = length > 0.01F;
        part.xScale = Math.max(width, 0.01F);
        part.zScale = Math.max(width, 0.01F);
        part.yScale = Math.max(length, 0.01F);
    }

    private void animateFingers(float age, float life) {
        for (int i = 0; i < this.fingers.size(); i++) {
            // A slow curl plus the odd sudden jerk, as if something tugged the string.
            float jerk = hash(Mth.floor(age / 6.0F), i) > 0.9F ? 0.3F : 0.0F;
            float curl = (Mth.sin(age * 0.08F + i * 0.9F) * 0.08F - jerk) * life;
            this.fingers.get(i).xRot += curl;
            this.fingertips.get(i).xRot += curl * 1.4F - Mth.sin(age * 0.08F + i * 0.9F - 0.6F) * 0.05F * life;
        }
    }

    private void animateEyes(float age, float headYaw, float headPitch, float dying, boolean gazing, boolean enraged) {
        float speed = enraged ? 1.8F : 1.0F;
        float lookX = Mth.clamp(headYaw / 50.0F, -1.0F, 1.0F);
        float lookY = Mth.clamp(headPitch / 40.0F, -1.0F, 1.0F);
        int count = this.eyes.length;
        for (int i = 0; i < count; i++) {
            ModelPart eye = this.eyes[i];
            ModelPart pupil = this.pupils[i];
            float phase = i * 2.399F;
            eye.x += Mth.cos(age * 0.043F * speed + phase) * 0.45F;
            eye.y += Mth.sin(age * 0.061F * speed + phase * 1.7F) * 0.6F;
            eye.zRot += Mth.sin(age * 0.03F + phase) * 0.12F;

            float period = 70.0F + (i * 37 % 90);
            float blink = (age + i * 53.0F) % period;
            float open = blink < 6.0F ? Math.abs(blink - 3.0F) / 3.0F : 1.0F;
            if (gazing) {
                open = 1.25F;
            }
            // In death the eyes shut one after another.
            open *= 1.0F - Mth.clamp((dying * 1.7F - (float) i / count) * 6.0F, 0.0F, 1.0F);
            eye.yScale *= Math.max(0.04F, open);

            // Saccades: hold a direction, then snap to the next one.
            float segment = age * speed / (22.0F + (i % 5) * 9.0F) + i * 0.37F;
            int step = Mth.floor(segment);
            float snap = Mth.clamp((segment - step) * 6.0F, 0.0F, 1.0F);
            float wanderX = Mth.lerp(snap, hash(step - 1, i), hash(step, i)) * 2.0F - 1.0F;
            float wanderY = Mth.lerp(snap, hash(step - 1, i + 97), hash(step, i + 97)) * 2.0F - 1.0F;
            float rangeX = GoddessModelLayer.EYE_WIDTH[i] * 0.24F;
            float rangeY = GoddessModelLayer.EYE_HEIGHT[i] * 0.16F;
            if (gazing) {
                pupil.xScale *= 1.5F;
                pupil.yScale *= 1.5F;
            } else {
                pupil.x += (wanderX * 0.7F + lookX * 0.3F) * rangeX;
                pupil.y += (wanderY * 0.7F + lookY * 0.3F) * rangeY;
                if (enraged) {
                    pupil.xScale *= 1.25F;
                    pupil.yScale *= 1.25F;
                }
            }
        }
    }

    protected static float hash(int a, int b) {
        return Mth.frac(Mth.sin(a * 127.1F + b * 311.7F) * 43758.547F);
    }
}
