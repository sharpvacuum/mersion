package com.dentomas.deathgoddess.client;

import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;
import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.phys.Vec3;

/**
 * A player as a cinematic shows them: the same skin, armour and weapon, moved by the script instead
 * of by anyone's keys. It is never added to the level and nothing ticks it; {@link Cinematics}
 * places it every tick and draws it itself.
 *
 * <p>It does not move like a player either. The script names a {@link PuppetPose.Stance} and the
 * puppet eases into it; {@link PuppetModel} poses the limbs from that, and {@link #carry} turns,
 * banks and lifts the whole body.
 */
final class Puppet extends RemotePlayer {
    private static final int SWING_TICKS = 7;
    private static final PuppetPose.Stance[] STANCES = PuppetPose.Stance.values();
    /** Share of the way to the stance asked for that is covered each tick. */
    private static final float EASE = 0.4F;
    /** Blocks to a step. */
    private static final float STEP = 1.05F;
    /** The height above the feet that the body turns over about. */
    private static final float PIVOT = 0.92F;
    /** How high the middle of a body lying on its back is. */
    private static final float LYING = 0.14F;

    private final float[] weights = new float[STANCES.length];
    private final float[] weightsO = new float[STANCES.length];
    private final float[][] stance = new float[PuppetPose.PARTS][PuppetPose.VALUES];
    @Nullable
    private PuppetPose.Stance wanted;
    private boolean placed;
    private int swing;
    private float stride;
    private float strideO;
    private float flip;
    private float flipO;
    private float bank;
    private float bankO;
    private float fling;
    private float flingO;
    private boolean stepped;
    private float aloft;
    private float aloftO;

    Puppet(ClientLevel level, GameProfile profile, @Nullable AbstractClientPlayer real) {
        super(level, profile, null);
        this.setSilent(true);
        if (real == null) {
            // Every layer of the skin, for someone too far away to copy the setting from.
            this.entityData.set(DATA_PLAYER_MODE_CUSTOMISATION, (byte) 0x7F);
            return;
        }
        this.entityData.set(DATA_PLAYER_MODE_CUSTOMISATION, real.getEntityData().get(DATA_PLAYER_MODE_CUSTOMISATION));
        this.setMainArm(real.getMainArm());
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            this.setItemSlot(slot, real.getItemBySlot(slot).copy());
        }
    }

    /**
     * Moves the puppet for this tick and keeps its stride, its stance, its swing and its flinch running.
     *
     * @param up how far off the ground this puts it, for the shadow it leaves there
     */
    void place(Vec3 pos, double up, float yaw, float pitch) {
        if (!this.placed) {
            this.placed = true;
            this.setPos(pos.x, pos.y, pos.z);
            this.setYRot(yaw);
            this.setXRot(pitch);
            this.yBodyRot = yaw;
            this.yHeadRot = yaw;
            this.xCloak = pos.x;
            this.yCloak = pos.y;
            this.zCloak = pos.z;
        }
        this.xo = this.getX();
        this.yo = this.getY();
        this.zo = this.getZ();
        this.xOld = this.xo;
        this.yOld = this.yo;
        this.zOld = this.zo;
        this.yRotO = this.getYRot();
        this.xRotO = this.getXRot();
        this.yBodyRotO = this.yBodyRot;
        this.yHeadRotO = this.yHeadRot;
        this.setPos(pos.x, pos.y, pos.z);
        this.setYRot(yaw);
        this.setXRot(pitch);
        this.yBodyRot = yaw;
        this.yHeadRot = yaw;

        double dx = this.getX() - this.xo;
        double dz = this.getZ() - this.zo;
        float moved = (float) Math.sqrt(dx * dx + dz * dz);
        float custom = this.custom(1.0F);
        // Whatever is not in a stance of its own still walks as a player does.
        float walk = Math.min(1.0F, moved * 4.0F) * (1.0F - custom);
        this.animationSpeedOld = this.animationSpeed;
        this.animationSpeed += (walk - this.animationSpeed) * 0.4F;
        this.animationPosition += this.animationSpeed;
        this.tickCount++;

        this.oAttackAnim = this.attackAnim;
        if (this.swing > 0) {
            this.swing--;
            this.attackAnim = 1.0F - (float) this.swing / SWING_TICKS;
        } else {
            this.attackAnim = 0.0F;
        }
        if (this.hurtTime > 0) {
            this.hurtTime--;
        }

        for (int i = 0; i < STANCES.length; i++) {
            this.weightsO[i] = this.weights[i];
            float target = STANCES[i] == this.wanted ? 1.0F : 0.0F;
            this.weights[i] += (target - this.weights[i]) * EASE;
            if (Math.abs(target - this.weights[i]) < 0.004F) {
                this.weights[i] = target;
            }
        }
        // The stride is paid out by the ground covered, so the feet do not skate; a sidestep is one long step.
        this.strideO = this.stride;
        float before = this.stride;
        this.stride += Math.min(moved / STEP, 0.19F) * Mth.PI;
        this.stepped = this.weights[PuppetPose.Stance.RUN.ordinal()] > 0.6F
                && Mth.floor(before / Mth.PI - 0.5F) != Mth.floor(this.stride / Mth.PI - 0.5F);

        // Banks into whatever carries it sideways.
        float rad = yaw * Mth.DEG_TO_RAD;
        float aside = (float) (-dx * Mth.cos(rad) - dz * Mth.sin(rad));
        this.bankO = this.bank;
        this.bank += (Mth.clamp(-aside * 30.0F, -13.0F, 13.0F) - this.bank) * 0.35F;
        this.flingO = this.fling;
        this.aloftO = this.aloft;
        this.aloft = (float) up;
        this.flipO = this.flip;

        // What the cape hangs from: it trails after the body as a player's does.
        this.xCloakO = this.xCloak;
        this.yCloakO = this.yCloak;
        this.zCloakO = this.zCloak;
        this.xCloak += (this.getX() - this.xCloak) * 0.25D;
        this.yCloak += (this.getY() - this.yCloak) * 0.25D;
        this.zCloak += (this.getZ() - this.zCloak) * 0.25D;
    }

    /** The stance to ease into from now on; none is a player's own bearing. */
    void act(@Nullable PuppetPose.Stance stance) {
        this.wanted = stance;
    }

    /** Head over heels, in degrees: forwards is negative. Call after {@link #place}. */
    void flip(float degrees) {
        // A whole turn more or less is the same bearing, and is not to be played backwards in one tick.
        this.flipO += Math.round((degrees - this.flipO) / 360.0F) * 360.0F;
        this.flip = degrees;
    }

    /** How far a clinging puppet is swung out, 0 to 1. Call after {@link #place}. */
    void fling(float amount) {
        this.fling = amount;
    }

    float aloft(float partial) {
        return Mth.lerp(partial, this.aloftO, this.aloft);
    }

    /** True on the tick a foot comes down in the sprint. */
    boolean stepped() {
        return this.stepped;
    }

    void strike() {
        this.swingingArm = InteractionHand.MAIN_HAND;
        this.swing = SWING_TICKS;
        this.attackAnim = 0.0F;
        this.oAttackAnim = 0.0F;
    }

    void flinch() {
        this.hurtDuration = 10;
        this.hurtTime = 10;
    }

    /** How much of the puppet is in stances of its own rather than a player's bearing, 0 to 1. */
    float custom(float partial) {
        float sum = 0.0F;
        for (int i = 0; i < STANCES.length; i++) {
            sum += Mth.lerp(partial, this.weightsO[i], this.weights[i]);
        }
        return Mth.clamp(sum, 0.0F, 1.0F);
    }

    /**
     * Adds up the stances the puppet is in or between, each by its share, into {@code out}, and returns
     * the sum of the shares: what is left of 1 belongs to the pose the game gave it.
     */
    float pose(float[][] out, float partial, float strike) {
        for (float[] part : out) {
            java.util.Arrays.fill(part, 0.0F);
        }
        float age = this.tickCount + partial;
        float phase = Mth.lerp(partial, this.strideO, this.stride);
        float swung = Mth.lerp(partial, this.flingO, this.fling);
        float sum = 0.0F;
        for (int i = 0; i < STANCES.length; i++) {
            float weight = Mth.lerp(partial, this.weightsO[i], this.weights[i]);
            if (weight <= 0.0F) {
                continue;
            }
            PuppetPose.fill(STANCES[i], this.stance, phase, age, strike, swung);
            for (int part = 0; part < PuppetPose.PARTS; part++) {
                for (int value = 0; value < PuppetPose.VALUES; value++) {
                    out[part][value] += weight * this.stance[part][value];
                }
            }
            sum += weight;
        }
        return sum;
    }

    /** Lifts, banks and turns the whole body over. The stack is at the feet, turned to face the way the puppet does. */
    void carry(PoseStack pose, float partial) {
        float run = Mth.lerp(partial, this.weightsO[PuppetPose.Stance.RUN.ordinal()], this.weights[PuppetPose.Stance.RUN.ordinal()]);
        float down = Mth.lerp(partial, this.weightsO[PuppetPose.Stance.DOWN.ordinal()], this.weights[PuppetPose.Stance.DOWN.ordinal()]);
        float phase = Mth.lerp(partial, this.strideO, this.stride);
        float lift = run * PuppetPose.strideLift(phase) + down * (LYING - PIVOT);
        float turned = Mth.lerp(partial, this.flipO, this.flip);
        float banked = Mth.lerp(partial, this.bankO, this.bank) + run * 3.0F * Mth.sin(phase);
        if (lift == 0.0F && turned == 0.0F && banked == 0.0F) {
            return;
        }
        pose.translate(0.0D, lift + PIVOT, 0.0D);
        pose.mulPose(Vector3f.XP.rotationDegrees(turned));
        pose.mulPose(Vector3f.ZP.rotationDegrees(banked));
        pose.translate(0.0D, -PIVOT, 0.0D);
    }

    @Override
    public boolean isSpectator() {
        return false;
    }

    @Override
    public boolean isCreative() {
        return false;
    }
}
