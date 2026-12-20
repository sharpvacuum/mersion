package com.dentomas.deathgoddess.client;

/**
 * How a {@link Puppet} holds itself in each thing a cinematic has it do. Plain arithmetic on the six
 * parts of a player model, in the model's own units and axes (sixteenths of a block, y down, facing
 * -z), so nothing here needs the game to be running.
 *
 * <p>Every stance is written for a right-handed player: {@code MAIN_*} is the weapon side.
 * {@link PuppetModel} mirrors it for the left-handed.
 */
final class PuppetPose {
    static final int HEAD = 0;
    static final int BODY = 1;
    static final int MAIN_ARM = 2;
    static final int OFF_ARM = 3;
    static final int MAIN_LEG = 4;
    static final int OFF_LEG = 5;
    static final int PARTS = 6;

    static final int X = 0;
    static final int Y = 1;
    static final int Z = 2;
    static final int XR = 3;
    static final int YR = 4;
    static final int ZR = 5;
    static final int VALUES = 6;

    enum Stance {
        /** Weapon levelled at her, feet apart, before the run. */
        READY,
        /** The sprint: thrown forward over the leading foot, weapon trailed behind, the free arm driving. */
        RUN,
        /** Knees to the chest, for a somersault. */
        TUCK,
        /** In the air with the weapon over the head in both hands. */
        LEAP,
        /** Hanging off her by the free hand, feet braced, weapon arm free to stab. */
        CLING,
        /** Down on one knee with a fist on the ground. */
        KNEEL,
        /** Folded round a blow, in the air. */
        THROWN,
        /** Sprawled; the puppet is turned onto its back by {@link Puppet}, not here. */
        DOWN
    }

    private static final float TORSO = 12.0F;
    private static final float LEG = 12.0F;
    private static final float SHOULDER_OUT = 5.0F;
    private static final float SHOULDER_DOWN = 2.0F;
    private static final float HIP_OUT = 1.9F;

    /** How far off the ground the sprint carries the body at the top of each stride, in blocks. */
    static final float STRIDE_LIFT = 0.13F;

    /**
     * @param stride the phase of the stride, a full turn for every two steps
     * @param age    ticks, for what breathes
     * @param strike 0 to 1 through a blow, 0 when there is none
     * @param fling  0 to 1: how far a clinging puppet has been swung out
     */
    static void fill(Stance stance, float[][] out, float stride, float age, float strike, float fling) {
        for (float[] part : out) {
            java.util.Arrays.fill(part, 0.0F);
        }
        switch (stance) {
            case READY -> ready(out, age);
            case RUN -> run(out, stride);
            case TUCK -> tuck(out);
            case LEAP -> leap(out, strike);
            case CLING -> cling(out, strike, fling, age);
            case KNEEL -> kneel(out, age);
            case THROWN -> thrown(out, age);
            case DOWN -> down(out);
        }
    }

    /** The height the sprint lifts the whole body by at this point of the stride: it leaves the ground twice a turn. */
    static float strideLift(float stride) {
        float split = Math.abs((float) Math.cos(stride));
        return STRIDE_LIFT * split * (float) Math.sqrt(split);
    }

    /**
     * Stands the trunk on its hips: puts the body, the head, both shoulders and both hips where a trunk
     * leaning and twisted this much has them.
     */
    private static void trunk(float[][] out, float hipY, float hipZ, float lean, float twist) {
        float neckY = hipY - TORSO * cos(lean);
        float neckZ = hipZ - TORSO * sin(lean);
        set(out[BODY], 0.0F, neckY, neckZ, lean, twist, 0.0F);
        set(out[HEAD], 0.0F, neckY, neckZ, 0.0F, 0.0F, 0.0F);
        float downY = SHOULDER_DOWN * cos(lean);
        float downZ = SHOULDER_DOWN * sin(lean);
        for (int side = -1; side <= 1; side += 2) {
            float[] arm = out[side < 0 ? MAIN_ARM : OFF_ARM];
            arm[X] = side * SHOULDER_OUT * cos(twist) + downZ * sin(twist);
            arm[Y] = neckY + downY;
            arm[Z] = neckZ - side * SHOULDER_OUT * sin(twist) + downZ * cos(twist);
            float[] leg = out[side < 0 ? MAIN_LEG : OFF_LEG];
            leg[X] = side * HIP_OUT;
            leg[Y] = hipY;
            leg[Z] = hipZ;
        }
    }

    /** How far the hips come down when the lower of two straight legs is swung this far from upright. */
    private static float sink(float angle) {
        return LEG * (1.0F - cos(angle));
    }

    private static void ready(float[][] out, float age) {
        float breath = sin(age * 0.12F);
        trunk(out, LEG + sink(0.4F), 0.0F, 0.24F + 0.015F * breath, -0.38F);
        turn(out[HEAD], -0.06F, 0.0F, 0.0F);
        turn(out[MAIN_LEG], -0.38F, 0.0F, 0.1F);
        turn(out[OFF_LEG], 0.42F, 0.0F, -0.14F);
        // The point of the weapon at her face; the free hand back and out for balance.
        turn(out[MAIN_ARM], -1.2F + 0.025F * breath, -0.12F, 0.08F);
        turn(out[OFF_ARM], 0.6F, 0.0F, -0.38F);
    }

    private static void run(float[][] out, float stride) {
        float swing = cos(stride);
        float beat = cos(2.0F * stride);
        // Forward over the hips, and a little further each time a foot drives off; the shoulders answer the legs.
        trunk(out, LEG, 0.0F, 0.3F + 0.04F * beat, -0.2F * swing);
        turn(out[HEAD], -0.2F + 0.03F * beat, 0.14F * swing, 0.0F);
        turn(out[MAIN_LEG], 0.06F + 1.0F * swing, 0.0F, 0.03F);
        turn(out[OFF_LEG], 0.06F - 1.0F * swing, 0.0F, -0.03F);
        // Each arm against its own leg, as anyone runs. The weapon arm is held a little shorter and
        // lower, point forward, so the blade rides beside the hip instead of flailing or dragging.
        turn(out[MAIN_ARM], -0.42F - 0.62F * swing, -0.1F, 0.14F);
        turn(out[OFF_ARM], -0.2F + 1.05F * swing, 0.0F, -0.12F);
    }

    private static void tuck(float[][] out) {
        trunk(out, LEG, 0.0F, 0.78F, 0.0F);
        turn(out[HEAD], 0.5F, 0.0F, 0.0F);
        turn(out[MAIN_LEG], -1.5F, 0.0F, 0.08F);
        turn(out[OFF_LEG], -1.22F, 0.0F, -0.08F);
        // One arm round the knees, the weapon held out clear of them.
        turn(out[MAIN_ARM], -0.35F, 0.0F, 1.35F);
        turn(out[OFF_ARM], -1.15F, 0.0F, 0.22F);
    }

    private static void leap(float[][] out, float strike) {
        float slam = ease(Math.min(1.0F, strike * 2.0F));
        // Arched back under the weapon, then folded over it as it comes down.
        trunk(out, LEG, 0.0F, -0.24F + 0.8F * slam, 0.0F);
        turn(out[HEAD], 0.12F + 0.2F * slam, 0.0F, 0.0F);
        turn(out[MAIN_LEG], 0.95F - 0.5F * slam, 0.0F, 0.06F);
        turn(out[OFF_LEG], 0.3F - 0.9F * slam, 0.0F, -0.06F);
        float arms = -2.9F + 1.85F * slam;
        turn(out[MAIN_ARM], arms, 0.0F, 0.36F);
        turn(out[OFF_ARM], arms, 0.0F, -0.36F);
    }

    private static void cling(float[][] out, float strike, float fling, float age) {
        // The grip is the fixed point: the trunk hangs from the neck, and the legs go where the hips swing to.
        float lean = 0.3F + 0.8F * fling + 0.02F * sin(age * 0.3F);
        trunk(out, TORSO * cos(lean), TORSO * sin(lean), lean, 0.32F);
        turn(out[HEAD], 0.1F - 0.3F * fling, 0.0F, 0.0F);
        turn(out[MAIN_LEG], -1.0F + 2.0F * fling, 0.0F, 0.22F);
        turn(out[OFF_LEG], -0.55F + 1.8F * fling, 0.0F, -0.22F);
        turn(out[OFF_ARM], -2.0F + 0.15F * fling, 0.0F, 0.2F);
        // Drawn back over the shoulder; a blow goes in fast and comes out slowly.
        float plunge = strike <= 0.0F ? 0.0F
                : strike < 0.3F ? ease(strike / 0.3F) : 1.0F - ease((strike - 0.3F) / 0.7F);
        turn(out[MAIN_ARM], -2.6F + 1.6F * plunge, 0.0F, 0.15F - 0.1F * plunge);
        out[BODY][YR] -= 0.25F * plunge;
    }

    private static void kneel(float[][] out, float age) {
        float forward = 1.15F;
        trunk(out, LEG + sink(forward), 0.0F, 0.62F + 0.012F * sin(age * 0.1F), 0.25F);
        turn(out[HEAD], 0.32F, 0.0F, 0.0F);
        turn(out[OFF_LEG], -forward, 0.0F, -0.05F);
        turn(out[MAIN_LEG], 1.2F, 0.0F, 0.05F);
        // A fist on the ground, and the weapon swept out to the side.
        turn(out[OFF_ARM], -0.15F, 0.0F, -0.05F);
        turn(out[MAIN_ARM], 0.7F, 0.0F, 1.0F);
    }

    private static void thrown(float[][] out, float age) {
        float flail = sin(age * 0.9F);
        trunk(out, LEG, 0.0F, 0.45F, 0.2F);
        turn(out[HEAD], 0.45F, 0.0F, 0.0F);
        turn(out[MAIN_LEG], -0.75F + 0.15F * flail, 0.0F, 0.2F);
        turn(out[OFF_LEG], -0.35F - 0.15F * flail, 0.0F, -0.2F);
        turn(out[MAIN_ARM], -1.9F - 0.2F * flail, 0.0F, 0.5F);
        turn(out[OFF_ARM], -1.3F + 0.2F * flail, 0.0F, -0.7F);
    }

    private static void down(float[][] out) {
        trunk(out, LEG, 0.0F, 0.0F, 0.0F);
        turn(out[HEAD], 0.0F, 0.5F, 0.0F);
        turn(out[MAIN_LEG], 0.0F, 0.0F, 0.24F);
        turn(out[OFF_LEG], 0.0F, 0.0F, -0.16F);
        turn(out[MAIN_ARM], 0.0F, 0.0F, 1.25F);
        turn(out[OFF_ARM], -0.2F, 0.0F, -0.9F);
    }

    private static void set(float[] part, float x, float y, float z, float xRot, float yRot, float zRot) {
        part[X] = x;
        part[Y] = y;
        part[Z] = z;
        part[XR] = xRot;
        part[YR] = yRot;
        part[ZR] = zRot;
    }

    private static void turn(float[] part, float xRot, float yRot, float zRot) {
        part[XR] = xRot;
        part[YR] = yRot;
        part[ZR] = zRot;
    }

    private static float ease(float x) {
        x = Math.max(0.0F, Math.min(1.0F, x));
        return x * x * (3.0F - 2.0F * x);
    }

    private static float sin(float x) {
        return (float) Math.sin(x);
    }

    private static float cos(float x) {
        return (float) Math.cos(x);
    }

    private PuppetPose() {
    }
}
