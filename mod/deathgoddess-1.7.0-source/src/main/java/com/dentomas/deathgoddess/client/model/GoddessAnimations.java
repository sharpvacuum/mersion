package com.dentomas.deathgoddess.client.model;

import com.dentomas.deathgoddess.entity.GoddessAction;
import com.dentomas.deathgoddess.entity.GoddessOfDeath;
import java.util.ArrayList;
import java.util.List;
import java.util.EnumMap;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

/**
 * Keyframe animations. Every channel is a flat list of {@code time, x, y, z} quadruples, and an
 * action's animation is exactly as long as the action (see {@link GoddessAction}); the comments mark
 * the seconds at which the server lands each effect.
 *
 * <p>Arms can be posed absolutely, which is far easier to choreograph than offsets from the rest
 * pose. For an upper arm {@code (x, 0, z)}: {@code z} swings it sideways from hanging (0) through
 * horizontal (90) to overhead (180), and negative {@code x} brings it forward, so {@code (-90, 0, z)}
 * points straight ahead. A forearm at {@code (0, 0, 0)} continues its arm in a straight line. Both
 * sides are written as the right arm; the left is mirrored. {@link #R} returns a joint to rest.
 */
public final class GoddessAnimations {
    /** Marks a keyframe that returns the joint to its rest pose. */
    private static final float R = Float.NaN;
    private static final String[] PAIRS = {"top", "mid", "low"};
    private static final Map<GoddessAction, AnimationDefinition> ACTIONS = new EnumMap<>(GoddessAction.class);

    /** A slow wave that travels down the three pairs of arms, like breath. */
    public static final AnimationDefinition IDLE = new Anim(8.0F).loop()
            .rot("torso", 0, 0, 0, 0, 2, 1.5F, 3, 1, 4, 0, 0, 0, 6, 1.5F, -3, -1, 8, 0, 0, 0)
            .rot("head", 0, 0, 0, 0, 2, -2, 4, 5, 4, 0, 0, 0, 6, -2, -4, -5, 8, 0, 0, 0)
            .rotBoth("arm_top", 0, 0, 0, 0, 2, -3, 0, 7, 4, 0, 0, 0, 6, 3, 0, -5, 8, 0, 0, 0)
            .rotBoth("arm_mid", 0, 0, 0, -4, 2, 0, 0, 0, 4, -3, 0, 6, 6, 0, 0, 0, 8, 0, 0, -4)
            .rotBoth("arm_low", 0, 2, 0, -3, 2, 0, 0, -5, 4, 0, 0, 0, 6, -3, 0, 5, 8, 2, 0, -3)
            .rotBoth("forearm_top", 0, 0, 0, 0, 2.5F, -4, 0, 8, 5, 0, 0, -3, 8, 0, 0, 0)
            .rotBoth("forearm_mid", 0, 0, 0, 0, 3, -8, 0, 5, 6, 2, 0, 0, 8, 0, 0, 0)
            .rotBoth("forearm_low", 0, 0, 0, 0, 3.5F, -9, 0, -4, 8, 0, 0, 0)
            .rotBoth("hand_top", 0, 0, 0, 0, 2, 10, 15, 0, 5, -8, -10, 0, 8, 0, 0, 0)
            .rotBoth("hand_mid", 0, 0, 0, 0, 3, -12, 0, 8, 6, 8, 0, -5, 8, 0, 0, 0)
            .build();

    /** Her strings are cut one arm at a time; then the head drops and the body folds and sinks. */
    public static final AnimationDefinition DEATH = new Anim(5.0F)
            .snap("arm_top_r", 0, 0, 0, 0, 0.25F, 0, 0, 15, 0.5F, 0, 0, 15, 0.65F, 15, 0, -102, 5, 15, 0, -102)
            .snap("forearm_top_r", 0.5F, 0, 0, 0, 0.7F, -10, 0, -36, 5, -10, 0, -36)
            .snap("arm_mid_l", 0, 0, 0, 0, 0.25F, 0, 0, -8, 0.9F, 0, 0, -8, 1.05F, 10, 0, 74, 5, 10, 0, 74)
            .snap("forearm_mid_l", 0.9F, 0, 0, 0, 1.1F, 20, 0, -20, 5, 20, 0, -20)
            .snap("arm_low_r", 0, 0, 0, 0, 0.25F, 0, 0, 12, 1.2F, 0, 0, 12, 1.35F, 5, 0, -26, 5, 5, 0, -26)
            .snap("arm_top_l", 0, 0, 0, 0, 0.25F, 0, 0, -15, 1.5F, 0, 0, -15, 1.65F, 15, 0, 102, 5, 15, 0, 102)
            .snap("forearm_top_l", 1.5F, 0, 0, 0, 1.7F, -10, 0, 36, 5, -10, 0, 36)
            .snap("arm_mid_r", 0, 0, 0, 0, 0.25F, 0, 0, 8, 1.8F, 0, 0, 8, 1.95F, 10, 0, -74, 5, 10, 0, -74)
            .snap("forearm_mid_r", 1.8F, 0, 0, 0, 2.0F, 20, 0, 20, 5, 20, 0, 20)
            .snap("arm_low_l", 0, 0, 0, 0, 0.25F, 0, 0, -12, 2.1F, 0, 0, -12, 2.25F, 5, 0, 26, 5, 5, 0, 26)
            .snap("head", 0, 0, 0, 0, 0.25F, -15, 0, 0, 2.3F, -15, 0, 5, 2.5F, 55, 0, 18, 5, 55, 0, 18)
            .rot("torso", 0, 0, 0, 0, 0.25F, -8, 0, 0, 2.5F, -4, 0, 3, 3.3F, 62, 0, 6, 5, 70, 0, 6)
            .rot("chest", 2.5F, 0, 0, 0, 3.4F, 25, 0, 0, 5, 25, 0, 0)
            .rot("skirt", 2.5F, 0, 0, 0, 3.5F, -8, 0, 0, 5, -8, 0, 0)
            .pos("all", 0, 0, 0, 0, 2.5F, 0, 0, 0, 3.5F, 0, -10, 0, 5, 0, -22, 0)
            .scale("all", 3.6F, 1, 1, 1, 5, 0.85F, 0.55F, 0.85F)
            .pos("halo", 0, 0, 0, 0, 2.5F, 0, 4, 0, 5, 0, 36, 0)
            .scale("halo", 0, 1, 1, 1, 3.5F, 1.1F, 1.1F, 1, 5, 0.5F, 0.5F, 1)
            .build();

    static {
        // Rises out of the ground folded and bowed, then unfurls pair by pair as the halo opens.
        ACTIONS.put(GoddessAction.SPAWN, new Anim(GoddessAction.SPAWN)
                .pos("all", 0, 0, -46, 0, 1.2F, 0, -18, 0, 2.2F, 0, 0, 0, 3.5F, 0, 0, 0)
                .rot("torso", 0, 25, 0, 0, 2.3F, 25, 0, 0, 2.8F, -5, 0, 0, 3.3F, 0, 0, 0)
                .rot("head", 0, 40, 0, 0, 2.4F, 40, 0, 0, 2.7F, -12, 0, 6, 3.2F, 0, 0, 0, 3.5F, 0, 0, 0)
                .rotBoth("arm_low", 0, -15, 0, -25, 2.0F, -15, 0, -25, 2.4F, 0, 0, 0)
                .rotBoth("forearm_low", 0, -40, 0, 10, 2.0F, -40, 0, 10, 2.4F, 0, 0, 0)
                .rotBoth("arm_mid", 0, -20, 0, -75, 2.3F, -20, 0, -75, 2.7F, 0, 0, 6, 3.1F, 0, 0, 0)
                .rotBoth("forearm_mid", 0, -30, 0, 20, 2.3F, -30, 0, 20, 2.7F, 0, 0, 0)
                .rotBoth("arm_top", 0, -10, 0, -100, 2.6F, -10, 0, -100, 3.0F, 0, 0, 8, 3.4F, 0, 0, 0)
                .rotBoth("forearm_top", 0, -40, 0, -38, 2.6F, -40, 0, -38, 3.0F, 0, 0, 0)
                .scale("halo", 0, 0.02F, 0.02F, 1, 2.0F, 0.02F, 0.02F, 1, 2.9F, 1.2F, 1.2F, 1, 3.3F, 1, 1, 1)
                .build());

        // Hunches and shudders, then snaps open as the second phase bursts out at 1.5 s.
        ACTIONS.put(GoddessAction.PHASE, new Anim(GoddessAction.PHASE)
                .pos("all", 0, 0, 0, 0, 1.35F, 0, -3, 0, 1.5F, 0, 9, 0, 2.6F, 0, 7, 0, 3.5F, 0, 0, 0)
                .rot("torso", 0, 0, 0, 0, 0.6F, 30, 0, 0, 1.35F, 38, 0, 0, 1.5F, -22, 0, 0, 2.6F, -18, 0, 0, 3.5F, 0, 0, 0)
                .snap("chest", 0, 0, 0, 0, 0.3F, 0, 0, 3, 0.4F, 0, 0, -3, 0.5F, 0, 0, 3, 0.6F, 0, 0, -4, 0.7F, 0, 0, 4,
                        0.8F, 0, 0, -4, 0.9F, 0, 0, 5, 1.0F, 0, 0, -5, 1.1F, 0, 0, 5, 1.2F, 0, 0, -6, 1.3F, 0, 0, 6,
                        1.4F, 0, 0, -6, 1.5F, 0, 0, 0, 3.5F, 0, 0, 0)
                .rot("head", 0, 0, 0, 0, 0.6F, 32, 0, 0, 1.35F, 36, 0, 10, 1.5F, -38, 0, 0, 2.6F, -30, 0, -6, 3.5F, 0, 0, 0)
                .both("arm_top", 0, R, 0, 0, 0.6F, -62, 0, -28, 1.35F, -66, 0, -30, 1.5F, 8, 0, 160, 2.6F, 4, 0, 150, 3.5F, R, 0, 0)
                .both("forearm_top", 0, R, 0, 0, 0.6F, -60, 0, -20, 1.35F, -64, 0, -20, 1.5F, 0, 0, 5, 2.6F, 0, 0, 8, 3.5F, R, 0, 0)
                .both("arm_mid", 0, R, 0, 0, 0.6F, -58, 0, -24, 1.35F, -62, 0, -26, 1.5F, 10, 0, 100, 2.6F, 6, 0, 96, 3.5F, R, 0, 0)
                .both("forearm_mid", 0, R, 0, 0, 0.6F, -60, 0, -15, 1.35F, -64, 0, -15, 1.5F, 0, 0, 8, 2.6F, 0, 0, 8, 3.5F, R, 0, 0)
                .both("arm_low", 0, R, 0, 0, 0.6F, -50, 0, -18, 1.35F, -54, 0, -20, 1.5F, 6, 0, 62, 2.6F, 4, 0, 56, 3.5F, R, 0, 0)
                .both("forearm_low", 0, R, 0, 0, 0.6F, -50, 0, -10, 1.35F, -52, 0, -10, 1.5F, -5, 0, 5, 2.6F, -5, 0, 5, 3.5F, R, 0, 0)
                .scale("halo", 0, 1, 1, 1, 1.35F, 0.6F, 0.6F, 1, 1.5F, 1.9F, 1.9F, 1, 2.6F, 1.5F, 1.5F, 1, 3.5F, 1, 1, 1)
                .build());

        // She turns into the wind-up and lets the right arms fan across at 1.0 s; the left arms answer at 1.35 s.
        ACTIONS.put(GoddessAction.SWEEP, new Anim(GoddessAction.SWEEP)
                .rot("torso", 0, 0, 0, 0, 0.65F, -5, 34, -4, 1.0F, 12, -36, 4, 1.35F, 10, 30, -3, 1.7F, 0, 0, 0)
                .rot("head", 0, 0, 0, 0, 0.65F, 0, -22, 0, 1.0F, 6, 20, 0, 1.35F, 4, -16, 0, 1.7F, 0, 0, 0)
                .rot("skirt_low", 0, 0, 0, 0, 0.8F, 0, -14, 0, 1.2F, 0, 16, 0, 1.7F, 0, 0, 0)
                .fanRight("arm", 0.04F, 0, 40, 0, R, 0, 0, 0.65F, 25, 0, 105, 1.0F, -75, 0, 90, 1.18F, -60, 0, 30, 1.7F, R, 0, 0)
                .fanRight("forearm", 0.04F, 0, 0, 0, R, 0, 0, 0.65F, -35, 0, 20, 1.0F, 0, 0, 5, 1.7F, R, 0, 0)
                .fanLeft("arm", 0.04F, 0, 40, 0, R, 0, 0, 1.0F, 25, 0, 105, 1.35F, -75, 0, 90, 1.5F, -60, 0, 30, 1.7F, R, 0, 0)
                .fanLeft("forearm", 0.04F, 0, 0, 0, R, 0, 0, 1.0F, -35, 0, 20, 1.35F, 0, 0, 5, 1.7F, R, 0, 0)
                .build());

        // Every arm is thrown out at once, at 0.3 s, and whoever stood at her side is not there any more.
        ACTIONS.put(GoddessAction.REPEL, new Anim(GoddessAction.REPEL)
                .rot("torso", 0, 0, 0, 0, 0.18F, 14, 0, 0, 0.3F, -12, 0, 0, 0.6F, -8, 0, 0, 1, 0, 0, 0)
                .rot("head", 0, 0, 0, 0, 0.18F, 18, 0, 0, 0.3F, -14, 0, 0, 1, 0, 0, 0)
                .both("arm_top", 0, R, 0, 0, 0.18F, 20, 0, 30, 0.3F, -70, 0, 110, 0.6F, -64, 0, 104, 1, R, 0, 0)
                .both("arm_mid", 0, R, 0, 0, 0.18F, 24, 0, 24, 0.3F, -84, 0, 78, 0.6F, -78, 0, 74, 1, R, 0, 0)
                .both("arm_low", 0, R, 0, 0, 0.18F, 20, 0, 16, 0.3F, -62, 0, 50, 0.6F, -56, 0, 48, 1, R, 0, 0)
                .scale("halo", 0, 1, 1, 1, 0.18F, 0.8F, 0.8F, 1, 0.3F, 1.5F, 1.5F, 1, 1, 1, 1, 1)
                .build());

        // The upper arms frame the halo while the middle pair offers each eye forward (0.5 s onward).
        ACTIONS.put(GoddessAction.EYES, new Anim(GoddessAction.EYES)
                .rot("torso", 0, 0, 0, 0, 0.5F, -8, 0, 0, 1.5F, -6, 0, 0, 2, 0, 0, 0)
                .rot("head", 0, 0, 0, 0, 0.5F, -16, 0, 0, 1.5F, -14, 0, 4, 2, 0, 0, 0)
                .both("arm_top", 0, R, 0, 0, 0.5F, -12, 0, 152, 1.0F, -16, 0, 146, 1.5F, -12, 0, 152, 2, R, 0, 0)
                .both("forearm_top", 0, R, 0, 0, 0.5F, -10, 0, -30, 1.5F, -14, 0, -36, 2, R, 0, 0)
                .both("arm_mid", 0, R, 0, 0, 0.55F, -62, 0, 70, 1.05F, -68, 0, 80, 1.55F, -62, 0, 70, 2, R, 0, 0)
                .both("forearm_mid", 0, R, 0, 0, 0.55F, -20, 0, 10, 1.55F, -20, 0, 10, 2, R, 0, 0)
                .both("arm_low", 0, R, 0, 0, 0.6F, -10, 0, 48, 1.6F, -10, 0, 48, 2, R, 0, 0)
                .scale("halo", 0, 1, 1, 1, 0.5F, 1.12F, 1.12F, 1, 0.75F, 1.25F, 1.25F, 1, 1.0F, 1.12F, 1.12F, 1,
                        1.25F, 1.25F, 1.25F, 1, 1.5F, 1.12F, 1.12F, 1, 2, 1, 1, 1)
                .build());

        // A slow ascension with every arm opening like wings; the halo flares at 2.0 s.
        ACTIONS.put(GoddessAction.GAZE, new Anim(GoddessAction.GAZE)
                .pos("all", 0, 0, 0, 0, 1.9F, 0, 8, 0, 2.05F, 0, 6, 0, 2.5F, 0, 0, 0, 3, 0, 0, 0)
                .rot("torso", 0, 0, 0, 0, 1.9F, -10, 0, 0, 2.08F, 14, 0, 0, 3, 0, 0, 0)
                .rot("head", 0, 0, 0, 0, 1.9F, -30, 0, 0, 2.06F, 24, 0, 0, 2.6F, 8, 0, 0, 3, 0, 0, 0)
                .both("arm_top", 0, R, 0, 0, 1.9F, 10, 0, 158, 2.08F, -50, 0, 120, 3, R, 0, 0)
                .both("forearm_top", 0, R, 0, 0, 1.9F, 0, 0, 5, 2.08F, -10, 0, 10, 3, R, 0, 0)
                .both("arm_mid", 0, R, 0, 0, 1.9F, 12, 0, 96, 2.08F, -55, 0, 75, 3, R, 0, 0)
                .both("forearm_mid", 0, R, 0, 0, 1.9F, 0, 0, 8, 3, R, 0, 0)
                .both("arm_low", 0, R, 0, 0, 1.9F, 8, 0, 58, 2.08F, -45, 0, 40, 3, R, 0, 0)
                .both("forearm_low", 0, R, 0, 0, 1.9F, -5, 0, 5, 3, R, 0, 0)
                .rot("veil_front", 0, 0, 0, 0, 1.95F, 0, 0, 0, 2.08F, -38, 0, 0, 2.7F, 0, 0, 0, 3, 0, 0, 0)
                .scale("halo", 0, 1, 1, 1, 1.85F, 1.45F, 1.45F, 1, 1.97F, 1.5F, 1.5F, 1, 2.05F, 1.95F, 1.95F, 1,
                        2.6F, 1, 1, 1, 3, 1, 1, 1)
                .build());

        // Four hands reach out along the threads, then draw them in to her chest at 1.0 s.
        ACTIONS.put(GoddessAction.STRINGS, new Anim(GoddessAction.STRINGS)
                .rot("torso", 0, 0, 0, 0, 0.6F, 10, 0, 0, 1.05F, -14, 0, 0, 1.5F, -6, 0, 0, 1.9F, 0, 0, 0)
                .rot("head", 0, 0, 0, 0, 0.6F, 6, 0, -6, 1.05F, -10, 0, 6, 1.9F, 0, 0, 0)
                .both("arm_top", 0, R, 0, 0, 0.6F, -82, 0, 120, 0.9F, -80, 0, 120, 1.05F, -25, 0, 95, 1.5F, -30, 0, 100,
                        1.9F, R, 0, 0)
                .both("forearm_top", 0, R, 0, 0, 0.6F, 0, 0, 0, 0.9F, 0, 0, 0, 1.05F, -70, 0, -20, 1.5F, -55, 0, -10,
                        1.9F, R, 0, 0)
                .both("arm_mid", 0, R, 0, 0, 0.7F, -70, 0, 60, 0.95F, -70, 0, 60, 1.1F, -20, 0, 70, 1.9F, R, 0, 0)
                .both("forearm_mid", 0, R, 0, 0, 0.7F, -10, 0, 0, 0.95F, -10, 0, 0, 1.1F, -75, 0, -10, 1.9F, R, 0, 0)
                .rotBoth("hand_top", 0, 0, 0, 0, 0.6F, -30, 0, 0, 0.9F, -30, 0, 0, 1.02F, 45, 0, 0, 1.5F, 30, 0, 0, 1.9F, 0, 0, 0)
                .build());

        // Folds her arms in and thins to a thread; the server moves her at 0.7 s while nothing is visible.
        ACTIONS.put(GoddessAction.VEIL_STEP, new Anim(GoddessAction.VEIL_STEP)
                .snap("all", Target.SCALE, 0, 1, 1, 1, 0.45F, 0.55F, 1.1F, 0.55F, 0.6F, 0.03F, 1.3F, 0.03F,
                        0.8F, 0.03F, 1.3F, 0.03F, 0.95F, 1.1F, 0.95F, 1.1F, 1.15F, 1, 1, 1, 1.5F, 1, 1, 1)
                .rot("head", 0, 0, 0, 0, 0.45F, 28, 0, 0, 0.85F, 28, 0, 0, 1.2F, -8, 0, 0, 1.5F, 0, 0, 0)
                .both("arm_top", 0, R, 0, 0, 0.45F, -60, 0, -30, 0.85F, -60, 0, -30, 1.2F, 0, 0, 125, 1.5F, R, 0, 0)
                .both("arm_mid", 0, R, 0, 0, 0.45F, -55, 0, -25, 0.85F, -55, 0, -25, 1.2F, 0, 0, 95, 1.5F, R, 0, 0)
                .both("arm_low", 0, R, 0, 0, 0.45F, -40, 0, -15, 0.85F, -40, 0, -15, 1.2F, 0, 0, 40, 1.5F, R, 0, 0)
                .build());

        // Bows to the earth, then lifts what is buried there; the graves open at 1.8 s.
        ACTIONS.put(GoddessAction.GRAVE_BLOOM, new Anim(GoddessAction.GRAVE_BLOOM)
                .pos("all", 0, 0, 0, 0, 0.5F, 0, -3, 0, 1.7F, 0, 2, 0, 1.85F, 0, 4, 0, 2.3F, 0, 0, 0)
                .rot("torso", 0, 0, 0, 0, 0.5F, 26, 0, 0, 1.7F, 2, 0, 0, 1.85F, -10, 0, 0, 2.3F, 0, 0, 0)
                .rot("head", 0, 0, 0, 0, 0.5F, 18, 0, 0, 1.7F, -6, 0, 0, 1.85F, -20, 0, 0, 2.3F, 0, 0, 0)
                .fanBoth("arm", 0.05F, 0, 25, 0, R, 0, 0, 0.5F, -55, 0, 25, 1.7F, -45, 0, 95, 1.85F, -10, 0, 150, 2.3F, R, 0, 0)
                .fanBoth("forearm", 0.05F, 0, 0, 0, R, 0, 0, 0.5F, -10, 0, 0, 1.7F, -50, 0, 10, 1.85F, -5, 0, 0, 2.3F, R, 0, 0)
                .rotBoth("hand_top", 0, 0, 0, 0, 0.5F, 30, 0, 0, 1.7F, -40, 0, 0, 2.3F, 0, 0, 0)
                .build());

        // Two long diagonal cuts, right hand then left; they land at 1.6 s and 2.1 s.
        ACTIONS.put(GoddessAction.SEVERANCE, new Anim(GoddessAction.SEVERANCE)
                .rot("torso", 0, 0, 0, 0, 0.7F, -6, 28, 5, 1.45F, -8, 30, 5, 1.62F, 14, -24, -4, 1.95F, -4, -26, -5,
                        2.12F, 14, 22, 4, 2.5F, 0, 0, 0)
                .rot("head", 0, 0, 0, 0, 0.7F, -8, -16, 0, 1.62F, 10, 14, 0, 2.12F, 10, -12, 0, 2.5F, 0, 0, 0)
                .rot("skirt_low", 0, 0, 0, 0, 1.0F, 0, 10, 0, 1.7F, 0, -14, 0, 2.2F, 0, 12, 0, 2.5F, 0, 0, 0)
                .right("arm_top", 0, R, 0, 0, 0.7F, 15, 0, 165, 1.45F, 20, 0, 168, 1.62F, -70, 0, -15, 2.0F, -40, 0, 10,
                        2.5F, R, 0, 0)
                .right("forearm_top", 0, R, 0, 0, 0.7F, -20, 0, 15, 1.45F, -25, 0, 15, 1.62F, 0, 0, 0, 2.5F, R, 0, 0)
                .left("arm_top", 0, R, 0, 0, 1.2F, R, 0, 0, 1.75F, 15, 0, 165, 1.95F, 20, 0, 168, 2.12F, -70, 0, -15,
                        2.5F, R, 0, 0)
                .left("forearm_top", 0, R, 0, 0, 1.2F, R, 0, 0, 1.95F, -25, 0, 15, 2.12F, 0, 0, 0, 2.5F, R, 0, 0)
                .right("arm_mid", 0, R, 0, 0, 0.7F, 10, 0, 110, 1.45F, 10, 0, 112, 1.68F, -55, 0, 10, 2.5F, R, 0, 0)
                .left("arm_mid", 0, R, 0, 0, 1.3F, R, 0, 0, 1.95F, 10, 0, 112, 2.18F, -55, 0, 10, 2.5F, R, 0, 0)
                .build());

        // Lifts all six arms like a bell-ringer and beats them down on each toll: 1.5, 1.9, 2.3, 2.7 and 3.1 s.
        ACTIONS.put(GoddessAction.DEATH_KNELL, new Anim(GoddessAction.DEATH_KNELL)
                .pos("all", 0, 0, 0, 0, 1.2F, 0, 5, 0, 1.5F, 0, -1, 0, 1.7F, 0, 3, 0, 1.9F, 0, -1, 0, 2.1F, 0, 3, 0,
                        2.3F, 0, -1, 0, 2.5F, 0, 3, 0, 2.7F, 0, -1, 0, 2.9F, 0, 2, 0, 3.1F, 0, -1, 0, 3.5F, 0, 0, 0)
                .rot("torso", 0, 0, 0, 0, 1.2F, -8, 0, 0, 1.5F, 10, 0, 0, 1.7F, -4, 0, 0, 1.9F, 10, 0, 0, 2.1F, -4, 0, 0,
                        2.3F, 10, 0, 0, 2.5F, -4, 0, 0, 2.7F, 10, 0, 0, 2.9F, -3, 0, 0, 3.1F, 8, 0, 0, 3.5F, 0, 0, 0)
                .rot("head", 0, 0, 0, 0, 1.2F, -18, 0, 0, 1.5F, 14, 0, 0, 1.7F, -8, 0, 0, 1.9F, 14, 0, 0, 2.1F, -8, 0, 0,
                        2.3F, 14, 0, 0, 2.5F, -8, 0, 0, 2.7F, 14, 0, 0, 2.9F, -6, 0, 0, 3.1F, 12, 0, 0, 3.5F, 0, 0, 0)
                .fanBoth("arm", 0.03F, 0, 30, 0, R, 0, 0, 1.2F, 0, 0, 150, 1.5F, -20, 0, 75, 1.7F, -5, 0, 140,
                        1.9F, -20, 0, 75, 2.1F, -5, 0, 140, 2.3F, -20, 0, 75, 2.5F, -5, 0, 140, 2.7F, -20, 0, 75,
                        2.9F, -5, 0, 130, 3.1F, -20, 0, 75, 3.5F, R, 0, 0)
                .fanBoth("forearm", 0.03F, 0, 0, 0, R, 0, 0, 1.2F, -10, 0, 10, 3.1F, -10, 0, 10, 3.5F, R, 0, 0)
                .build());

        // Arms lifted to the sky, swaying, the fingers trickling the rain down (1.6 s to 3.8 s).
        ACTIONS.put(GoddessAction.BLACK_RAIN, new Anim(GoddessAction.BLACK_RAIN)
                .rot("torso", 0, 0, 0, 0, 0.5F, -10, 0, 0, 1.1F, -10, 0, 7, 1.9F, -10, 0, -7, 2.7F, -10, 0, 7,
                        3.2F, -8, 0, 0, 3.6F, 0, 0, 0)
                .rot("head", 0, 0, 0, 0, 0.5F, -28, 0, 0, 1.1F, -28, 0, -8, 1.9F, -28, 0, 8, 2.7F, -28, 0, -8,
                        3.2F, -20, 0, 0, 3.6F, 0, 0, 0)
                .both("arm_top", 0, R, 0, 0, 0.5F, -8, 0, 170, 1.1F, -14, 0, 160, 1.9F, -6, 0, 172, 2.7F, -14, 0, 160,
                        3.2F, -8, 0, 168, 3.6F, R, 0, 0)
                .both("forearm_top", 0, R, 0, 0, 0.5F, -10, 0, 0, 1.1F, -25, 0, -10, 1.9F, -5, 0, 5, 2.7F, -25, 0, -10,
                        3.6F, R, 0, 0)
                .right("arm_mid", 0, R, 0, 0, 0.6F, -30, 0, 110, 1.1F, -45, 0, 80, 1.9F, -25, 0, 125, 2.7F, -45, 0, 80,
                        3.6F, R, 0, 0)
                .left("arm_mid", 0, R, 0, 0, 0.6F, -30, 0, 110, 1.1F, -25, 0, 125, 1.9F, -45, 0, 80, 2.7F, -25, 0, 125,
                        3.6F, R, 0, 0)
                .both("forearm_mid", 0, R, 0, 0, 0.6F, -20, 0, 0, 3.2F, -20, 0, 0, 3.6F, R, 0, 0)
                .both("arm_low", 0, R, 0, 0, 0.7F, -15, 0, 55, 3.1F, -15, 0, 55, 3.6F, R, 0, 0)
                .rotBoth("hand_top", 0, 0, 0, 0, 0.7F, 25, 0, 0, 1.0F, -25, 0, 0, 1.3F, 25, 0, 0, 1.6F, -25, 0, 0,
                        1.9F, 25, 0, 0, 2.2F, -25, 0, 0, 2.5F, 25, 0, 0, 2.8F, -25, 0, 0, 3.6F, 0, 0, 0)
                .build());

        // The right hand draws the upright stroke and the left the crossbar; they part as it opens at 1.7 s and 2.3 s.
        ACTIONS.put(GoddessAction.CROSS, new Anim(GoddessAction.CROSS)
                .rot("torso", 0, 0, 0, 0, 0.4F, -4, 10, 0, 1.0F, -4, -10, 0, 1.55F, 6, 0, 0, 1.72F, -12, 0, 0,
                        2.2F, 2, 0, 0, 2.32F, -8, 0, 0, 2.6F, 0, 0, 0)
                .rot("head", 0, 0, 0, 0, 0.5F, 6, 0, 8, 1.1F, 6, 0, -8, 1.72F, -14, 0, 0, 2.6F, 0, 0, 0)
                .right("arm_top", 0, R, 0, 0, 0.3F, -50, 0, 170, 0.85F, -75, 0, 20, 1.55F, -60, 0, -30, 1.72F, 5, 0, 115,
                        2.2F, -30, 0, 90, 2.32F, 5, 0, 120, 2.6F, R, 0, 0)
                .left("arm_top", 0, R, 0, 0, 0.55F, -70, 0, -30, 1.1F, -70, 0, 95, 1.55F, -60, 0, -30, 1.72F, 5, 0, 115,
                        2.2F, -30, 0, 90, 2.32F, 5, 0, 120, 2.6F, R, 0, 0)
                .both("forearm_top", 0, R, 0, 0, 0.4F, -5, 0, 0, 1.5F, -25, 0, -10, 1.72F, 0, 0, 5, 2.6F, R, 0, 0)
                .both("arm_mid", 0, R, 0, 0, 0.5F, -40, 0, 60, 1.55F, -55, 0, -25, 1.75F, 8, 0, 95, 2.2F, -25, 0, 70,
                        2.35F, 8, 0, 98, 2.6F, R, 0, 0)
                .both("forearm_mid", 0, R, 0, 0, 0.5F, -30, 0, 0, 1.55F, -40, 0, -10, 1.75F, 0, 0, 5, 2.6F, R, 0, 0)
                .both("arm_low", 0, R, 0, 0, 1.55F, -30, 0, -10, 1.78F, 5, 0, 60, 2.6F, R, 0, 0)
                .build());

        // One long finger singles the victim out and follows them; the hand falls at 2.3 s.
        ACTIONS.put(GoddessAction.MARK, new Anim(GoddessAction.MARK)
                .rot("torso", 0, 0, 0, 0, 0.5F, 4, -12, 0, 2.15F, 4, -12, 0, 2.32F, 12, -6, 0, 2.8F, 0, 0, 0)
                .rot("head", 0, 0, 0, 0, 0.5F, 4, 0, 14, 1.3F, 4, 0, 16, 2.15F, 2, 0, 14, 2.32F, 14, 0, 0, 2.8F, 0, 0, 0)
                .right("arm_top", 0, R, 0, 0, 0.5F, -84, 0, 60, 1.3F, -88, 0, 70, 2.12F, -100, 0, 90, 2.32F, -35, 0, 5,
                        2.8F, R, 0, 0)
                .right("forearm_top", 0, R, 0, 0, 0.5F, 0, 0, 0, 2.12F, -8, 0, 0, 2.32F, -30, 0, 0, 2.8F, R, 0, 0)
                .rot("hand_top_r", 0, 0, 0, 0, 0.5F, 0, 40, 0, 1.3F, 0, -40, 0, 2.12F, 0, 40, 0, 2.32F, 50, 0, 0, 2.8F, 0, 0, 0)
                .left("arm_top", 0, R, 0, 0, 0.6F, -50, 0, -25, 2.2F, -50, 0, -25, 2.8F, R, 0, 0)
                .left("forearm_top", 0, R, 0, 0, 0.6F, -60, 0, -20, 2.2F, -60, 0, -20, 2.8F, R, 0, 0)
                .both("arm_mid", 0, R, 0, 0, 0.6F, -10, 0, 70, 2.15F, -12, 0, 72, 2.34F, -30, 0, 30, 2.8F, R, 0, 0)
                .both("arm_low", 0, R, 0, 0, 0.7F, -25, 0, 5, 2.2F, -25, 0, 5, 2.8F, R, 0, 0)
                .build());

        // A loom: right hands rise as the left fall, and each side pulls its threads down in turn (1.7 s, 2.5 s).
        ACTIONS.put(GoddessAction.LATTICE, new Anim(GoddessAction.LATTICE)
                .pos("all", 0, 0, 0, 0, 0.6F, 0, 3, 0, 2.6F, 0, 3, 0, 3.3F, 0, 0, 0)
                .rot("torso", 0, 0, 0, 0, 0.9F, 0, 0, 5, 1.7F, 0, 0, -6, 2.5F, 0, 0, 6, 3.3F, 0, 0, 0)
                .rot("head", 0, 0, 0, 0, 0.9F, -6, 0, -6, 1.7F, 4, 0, 8, 2.5F, 4, 0, -8, 3.3F, 0, 0, 0)
                .fanRight("arm", 0.05F, 0, 35, 0, R, 0, 0, 0.6F, -70, 0, 90, 1.5F, -55, 0, 120, 1.7F, -75, 0, 60,
                        2.3F, -70, 0, 95, 2.5F, -70, 0, 90, 3.3F, R, 0, 0)
                .fanLeft("arm", 0.05F, 0, 35, 0, R, 0, 0, 0.6F, -70, 0, 90, 1.5F, -75, 0, 65, 1.7F, -70, 0, 95,
                        2.3F, -55, 0, 120, 2.5F, -75, 0, 60, 3.3F, R, 0, 0)
                .fanBoth("forearm", 0.05F, 0, 0, 0, R, 0, 0, 0.6F, -10, 0, 0, 2.6F, -10, 0, 0, 3.3F, R, 0, 0)
                .rotBoth("hand_top", 0, 0, 0, 0, 0.6F, -20, 0, 0, 1.7F, 35, 0, 0, 2.3F, -20, 0, 0, 2.5F, 35, 0, 0, 3.3F, 0, 0, 0)
                .build());

        // Opens wide, then crosses the upper arms in an X at 1.0 s; the middle pair follows at 1.6 s.
        ACTIONS.put(GoddessAction.CRESCENTS, new Anim(GoddessAction.CRESCENTS)
                .pos("all", 0, 0, 0, 0, 0.8F, 0, 3, 0, 1.03F, 0, -1, 0, 1.4F, 0, 2, 0, 1.63F, 0, -1, 0, 2.2F, 0, 0, 0)
                .rot("torso", 0, 0, 0, 0, 0.8F, -14, 0, 0, 1.03F, 16, 0, 0, 1.4F, -8, 0, 0, 1.63F, 14, 0, 0, 2.2F, 0, 0, 0)
                .rot("head", 0, 0, 0, 0, 0.8F, -12, 0, 0, 1.03F, 12, 0, 0, 1.4F, -6, 0, 0, 1.63F, 10, 0, 0, 2.2F, 0, 0, 0)
                .rot("skirt_low", 0, 0, 0, 0, 0.8F, -6, 0, 0, 1.1F, 8, 0, 0, 1.7F, 6, 0, 0, 2.2F, 0, 0, 0)
                .both("arm_top", 0, R, 0, 0, 0.8F, 28, 0, 125, 1.03F, -78, 0, -22, 1.5F, -50, 0, 30, 2.2F, R, 0, 0)
                .both("forearm_top", 0, R, 0, 0, 0.8F, -20, 0, 15, 1.03F, 0, 0, 0, 2.2F, R, 0, 0)
                .both("arm_mid", 0, R, 0, 0, 0.9F, 10, 0, 95, 1.4F, 26, 0, 105, 1.63F, -78, 0, -18, 2.2F, R, 0, 0)
                .both("forearm_mid", 0, R, 0, 0, 1.4F, -20, 0, 10, 1.63F, 0, 0, 0, 2.2F, R, 0, 0)
                .both("arm_low", 0, R, 0, 0, 0.8F, 15, 0, 50, 1.06F, -40, 0, 5, 1.4F, 15, 0, 50, 1.66F, -40, 0, 5, 2.2F, R, 0, 0)
                .build());

        // Each pair lifts a lance out of the halo, then casts it forward in turn (from 1.6 s).
        ACTIONS.put(GoddessAction.SOUL_LANCES, new Anim(GoddessAction.SOUL_LANCES)
                .pos("all", 0, 0, 0, 0, 0.8F, 0, 4, 0, 2.3F, 0, 4, 0, 2.9F, 0, 0, 0)
                .rot("torso", 0, 0, 0, 0, 0.8F, -10, 0, 0, 1.5F, -12, 0, 0, 1.75F, 10, 0, 0, 2.4F, 6, 0, 0, 2.9F, 0, 0, 0)
                .rot("head", 0, 0, 0, 0, 0.8F, -14, 0, 0, 1.5F, -16, 0, 0, 1.75F, 8, 0, 0, 2.9F, 0, 0, 0)
                .fanBoth("arm", 0.14F, 0, 20, 0, R, 0, 0, 0.55F, 10, 0, 150, 1.4F, 14, 0, 154, 1.62F, -80, 0, 100,
                        2.2F, -70, 0, 95, 2.9F, R, 0, 0)
                .fanBoth("forearm", 0.14F, 0, 0, 0, R, 0, 0, 0.55F, -30, 0, -20, 1.4F, -35, 0, -20, 1.62F, 0, 0, 0,
                        2.9F, R, 0, 0)
                .build());

        // A waltz: two full turns with the gown flaring, scattering orbs from 1.0 s to 3.5 s.
        ACTIONS.put(GoddessAction.DANSE_MACABRE, new Anim(GoddessAction.DANSE_MACABRE)
                .rot("all", 0, 0, 0, 0, 0.6F, 0, -30, 0, 1.4F, 0, 180, 0, 2.2F, 0, 400, 0, 3.0F, 0, 620, 0,
                        3.7F, 0, 735, 0, 4.2F, 0, 720, 0)
                .pos("all", 0, 0, 0, 0, 0.6F, 0, -1, 0, 1.4F, 0, 5, 0, 3.0F, 0, 5, 0, 3.7F, 0, 1, 0, 4.2F, 0, 0, 0)
                .rot("torso", 0, 0, 0, 0, 0.6F, 8, 0, 0, 1.4F, -6, 0, 6, 3.0F, -6, 0, 6, 4.2F, 0, 0, 0)
                .rot("head", 0, 0, 0, 0, 0.6F, 10, 0, 0, 1.4F, -14, 0, 10, 3.0F, -14, 0, 10, 4.2F, 0, 0, 0)
                .right("arm_top", 0, R, 0, 0, 0.6F, -40, 0, 40, 1.4F, 0, 0, 165, 3.0F, 0, 0, 160, 3.7F, -20, 0, 120,
                        4.2F, R, 0, 0)
                .left("arm_top", 0, R, 0, 0, 0.6F, -40, 0, 40, 1.4F, -10, 0, 100, 3.0F, -10, 0, 105, 3.7F, -20, 0, 110,
                        4.2F, R, 0, 0)
                .both("arm_mid", 0, R, 0, 0, 0.6F, -40, 0, 20, 1.4F, 5, 0, 95, 2.2F, 5, 0, 80, 3.0F, 5, 0, 95, 4.2F, R, 0, 0)
                .both("forearm_mid", 0, R, 0, 0, 1.4F, -10, 0, 15, 3.0F, -10, 0, 15, 4.2F, R, 0, 0)
                .both("arm_low", 0, R, 0, 0, 0.6F, -30, 0, 5, 1.4F, 10, 0, 70, 3.0F, 10, 0, 65, 4.2F, R, 0, 0)
                .both("forearm_low", 0, R, 0, 0, 1.4F, -5, 0, 10, 3.0F, -5, 0, 10, 4.2F, R, 0, 0)
                .scale("skirt", 0, 1, 1, 1, 0.6F, 0.95F, 1.02F, 0.95F, 1.6F, 1.18F, 0.96F, 1.18F, 3.0F, 1.18F, 0.96F, 1.18F,
                        3.8F, 0.98F, 1.01F, 0.98F, 4.2F, 1, 1, 1)
                .build());

        // Hands gathered in prayer; each pair opens in turn as she rises, and all fall together at 2.5 s.
        ACTIONS.put(GoddessAction.REQUIEM, new Anim(GoddessAction.REQUIEM)
                .pos("all", 0, 0, 0, 0, 0.5F, 0, -2, 0, 2.3F, 0, 11, 0, 2.45F, 0, 12, 0, 2.62F, 0, -2, 0, 3.4F, 0, 0, 0,
                        4.2F, 0, 0, 0)
                .rot("torso", 0, 0, 0, 0, 0.5F, 22, 0, 0, 2.3F, -14, 0, 0, 2.45F, -16, 0, 0, 2.62F, 24, 0, 0, 3.4F, 10, 0, 0,
                        4.2F, 0, 0, 0)
                .rot("head", 0, 0, 0, 0, 0.5F, 30, 0, 0, 2.3F, -32, 0, 0, 2.45F, -34, 0, 0, 2.62F, 30, 0, 0, 3.4F, 12, 0, 0,
                        4.2F, 0, 0, 0)
                .both("arm_top", 0, R, 0, 0, 0.5F, -62, 0, -28, 0.8F, -62, 0, -28, 1.5F, 5, 0, 160, 2.45F, 8, 0, 164,
                        2.62F, -60, 0, 60, 3.4F, -30, 0, 80, 4.2F, R, 0, 0)
                .both("arm_mid", 0, R, 0, 0, 0.5F, -58, 0, -24, 1.1F, -58, 0, -24, 1.8F, 8, 0, 95, 2.45F, 10, 0, 98,
                        2.62F, -50, 0, 40, 3.4F, -25, 0, 60, 4.2F, R, 0, 0)
                .both("arm_low", 0, R, 0, 0, 0.5F, -50, 0, -18, 1.4F, -50, 0, -18, 2.1F, 5, 0, 50, 2.45F, 6, 0, 52,
                        2.62F, -40, 0, 15, 3.4F, -15, 0, 25, 4.2F, R, 0, 0)
                .both("forearm_top", 0, R, 0, 0, 0.5F, -70, 0, -25, 0.8F, -70, 0, -25, 1.5F, 0, 0, 5, 2.45F, 0, 0, 5,
                        2.62F, -15, 0, 0, 4.2F, R, 0, 0)
                .both("forearm_mid", 0, R, 0, 0, 0.5F, -70, 0, -20, 1.1F, -70, 0, -20, 1.8F, 0, 0, 8, 2.45F, 0, 0, 8,
                        2.62F, -15, 0, 0, 4.2F, R, 0, 0)
                .both("forearm_low", 0, R, 0, 0, 0.5F, -60, 0, -15, 1.4F, -60, 0, -15, 2.1F, -5, 0, 5, 2.45F, -5, 0, 5,
                        2.62F, -15, 0, 0, 4.2F, R, 0, 0)
                .rot("veil_front", 0, 0, 0, 0, 2.45F, 0, 0, 0, 2.6F, -40, 0, 0, 3.3F, 0, 0, 0, 4.2F, 0, 0, 0)
                .scale("halo", 0, 1, 1, 1, 0.5F, 0.9F, 0.9F, 1, 2.3F, 1.7F, 1.7F, 1, 2.45F, 1.75F, 1.75F, 1,
                        2.58F, 2.3F, 2.3F, 1, 3.3F, 1, 1, 1, 4.2F, 1, 1, 1)
                .build());

        // Third phase. She hangs limp while the threads come down for her, then is hauled up by all six
        // wrists at 2.0 s and held there, splayed, as the burst goes out.
        ACTIONS.put(GoddessAction.FINAL_ACT, new Anim(GoddessAction.FINAL_ACT)
                .pos("all", 0, 0, 0, 0, 0.8F, 0, -6, 0, 1.85F, 0, -7, 0, 2.0F, 0, 14, 0, 3.6F, 0, 11, 0, 4.5F, 0, 0, 0)
                .rot("torso", 0, 0, 0, 0, 0.8F, 40, 0, 4, 1.85F, 44, 0, -4, 2.0F, -26, 0, 0, 3.6F, -20, 0, 0, 4.5F, 0, 0, 0)
                .rot("head", 0, 0, 0, 0, 0.8F, 45, 0, 14, 1.85F, 48, 0, -12, 2.0F, -40, 0, 0, 2.15F, -34, 0, 10,
                        2.3F, -38, 0, -8, 3.6F, -30, 0, 0, 4.5F, 0, 0, 0)
                .both("arm_top", 0, R, 0, 0, 0.8F, 12, 0, 6, 1.85F, 14, 0, 4, 2.0F, 0, 0, 168, 3.6F, 4, 0, 160, 4.5F, R, 0, 0)
                .both("forearm_top", 0, R, 0, 0, 0.8F, -8, 0, 0, 1.85F, -10, 0, 0, 2.0F, 0, 0, 12, 3.6F, 0, 0, 8, 4.5F, R, 0, 0)
                .both("arm_mid", 0, R, 0, 0, 0.8F, 10, 0, 4, 1.85F, 12, 0, 2, 2.0F, 0, 0, 122, 3.6F, 4, 0, 114, 4.5F, R, 0, 0)
                .both("forearm_mid", 0, R, 0, 0, 0.8F, -6, 0, 0, 1.85F, -8, 0, 0, 2.0F, 0, 0, 14, 3.6F, 0, 0, 10, 4.5F, R, 0, 0)
                .both("arm_low", 0, R, 0, 0, 0.8F, 8, 0, 2, 1.85F, 10, 0, 0, 2.0F, 0, 0, 78, 3.6F, 4, 0, 70, 4.5F, R, 0, 0)
                .both("forearm_low", 0, R, 0, 0, 0.8F, -5, 0, 0, 1.85F, -6, 0, 0, 2.0F, 0, 0, 14, 3.6F, 0, 0, 10, 4.5F, R, 0, 0)
                .scale("halo", 0, 1, 1, 1, 1.85F, 0.5F, 0.5F, 1, 2.0F, 2.2F, 2.2F, 1, 3.6F, 1.4F, 1.4F, 1, 4.5F, 1, 1, 1)
                .build());

        // Hands held out over the marks like a puppeteer's (0.3 s), then every thread is snatched upward at 1.6 s.
        ACTIONS.put(GoddessAction.HOIST, new Anim(GoddessAction.HOIST)
                .pos("all", 0, 0, 0, 0, 0.4F, 0, 2, 0, 1.5F, 0, 3, 0, 1.6F, 0, 8, 0, 2.2F, 0, 5, 0, 2.7F, 0, 0, 0)
                .rot("torso", 0, 0, 0, 0, 0.4F, 10, 0, 0, 1.5F, 14, 0, 0, 1.6F, -16, 0, 0, 2.2F, -8, 0, 0, 2.7F, 0, 0, 0)
                .rot("head", 0, 0, 0, 0, 0.4F, 20, 0, 0, 1.5F, 24, 0, 0, 1.6F, -25, 0, 0, 2.2F, -12, 0, 0, 2.7F, 0, 0, 0)
                .both("arm_top", 0, R, 0, 0, 0.4F, -70, 0, 40, 1.5F, -80, 0, 30, 1.6F, 10, 0, 170, 2.2F, 5, 0, 160, 2.7F, R, 0, 0)
                .both("forearm_top", 0, R, 0, 0, 0.4F, -30, 0, 0, 1.5F, -40, 0, 0, 1.6F, 0, 0, 5, 2.2F, 0, 0, 5, 2.7F, R, 0, 0)
                .both("arm_mid", 0, R, 0, 0, 0.4F, -60, 0, 60, 1.5F, -66, 0, 56, 1.6F, -10, 0, 120, 2.2F, -8, 0, 110, 2.7F, R, 0, 0)
                .both("forearm_mid", 0, R, 0, 0, 0.4F, -20, 0, 0, 1.5F, -26, 0, 0, 1.6F, 0, 0, 8, 2.2F, 0, 0, 8, 2.7F, R, 0, 0)
                .both("arm_low", 0, R, 0, 0, 0.4F, -40, 0, 30, 1.5F, -44, 0, 28, 1.6F, 0, 0, 70, 2.2F, 0, 0, 62, 2.7F, R, 0, 0)
                .both("forearm_low", 0, R, 0, 0, 0.4F, -15, 0, 0, 1.5F, -18, 0, 0, 1.6F, 0, 0, 6, 2.2F, 0, 0, 6, 2.7F, R, 0, 0)
                .build());

        // Arms flung wide like a drawn curtain (0.5 s), lowered slowly as the strips fall, and a deep bow at 5.0 s.
        ACTIONS.put(GoddessAction.CURTAIN_CALL, new Anim(GoddessAction.CURTAIN_CALL)
                .pos("all", 0, 0, 0, 0, 0.5F, 0, 6, 0, 4.6F, 0, 6, 0, 5.0F, 0, -2, 0, 5.5F, 0, 0, 0)
                .rot("torso", 0, 0, 0, 0, 0.5F, -12, 0, 0, 1.8F, -10, 0, 0, 4.6F, -6, 0, 0, 5.0F, 36, 0, 0, 5.3F, 30, 0, 0,
                        5.5F, 0, 0, 0)
                .rot("head", 0, 0, 0, 0, 0.5F, -20, 0, 0, 4.6F, -10, 0, 0, 5.0F, 34, 0, 0, 5.3F, 28, 0, 0, 5.5F, 0, 0, 0)
                .both("arm_top", 0, R, 0, 0, 0.5F, 0, 0, 150, 1.8F, 0, 0, 140, 4.6F, -20, 0, 60, 5.0F, -60, 0, 30, 5.5F, R, 0, 0)
                .both("forearm_top", 0, R, 0, 0, 0.5F, 0, 0, 10, 4.6F, -10, 0, 0, 5.0F, -50, 0, -20, 5.5F, R, 0, 0)
                .both("arm_mid", 0, R, 0, 0, 0.5F, 0, 0, 105, 1.8F, 0, 0, 100, 4.6F, -15, 0, 45, 5.0F, -50, 0, 20, 5.5F, R, 0, 0)
                .both("forearm_mid", 0, R, 0, 0, 0.5F, 0, 0, 8, 4.6F, -10, 0, 0, 5.0F, -50, 0, -15, 5.5F, R, 0, 0)
                .both("arm_low", 0, R, 0, 0, 0.5F, 0, 0, 65, 1.8F, 0, 0, 60, 4.6F, -10, 0, 25, 5.0F, -40, 0, 10, 5.5F, R, 0, 0)
                .both("forearm_low", 0, R, 0, 0, 0.5F, 0, 0, 6, 4.6F, -8, 0, 0, 5.0F, -40, 0, -10, 5.5F, R, 0, 0)
                .scale("halo", 0, 1, 1, 1, 0.5F, 1.5F, 1.5F, 1, 4.6F, 1.2F, 1.2F, 1, 5.5F, 1, 1, 1)
                .build());

        // Every arm is raised (0.5 s) and driven into the ground at 0.6 s, where the cracks start. She stays
        // bowed over them until they split at 2.1 s, then slowly straightens, drawing the dead up after her.
        ACTIONS.put(GoddessAction.GRASP_OF_THE_DEAD, new Anim(GoddessAction.GRASP_OF_THE_DEAD)
                .pos("all", 0, 0, 0, 0, 0.5F, 0, 5, 0, 0.6F, 0, -5, 0, 2.1F, 0, -5, 0, 5.0F, 0, 6, 0, 6.5F, 0, 0, 0)
                .rot("torso", 0, 0, 0, 0, 0.5F, -16, 0, 0, 0.6F, 50, 0, 0, 2.1F, 46, 0, 0, 5.0F, -12, 0, 0, 6.5F, 0, 0, 0)
                .rot("head", 0, 0, 0, 0, 0.5F, -25, 0, 0, 0.6F, 35, 0, 0, 2.1F, 30, 0, 0, 5.0F, -28, 0, 0, 6.5F, 0, 0, 0)
                .both("arm_top", 0, R, 0, 0, 0.5F, 0, 0, 165, 0.6F, -30, 0, 25, 2.1F, -34, 0, 22, 5.0F, -20, 0, 140, 6.5F, R, 0, 0)
                .both("forearm_top", 0, R, 0, 0, 0.5F, 0, 0, 8, 0.6F, -20, 0, 0, 2.1F, -24, 0, 0, 5.0F, -40, 0, 0, 6.5F, R, 0, 0)
                .both("arm_mid", 0, R, 0, 0, 0.5F, 0, 0, 120, 0.6F, -24, 0, 20, 2.1F, -28, 0, 18, 5.0F, -30, 0, 95, 6.5F, R, 0, 0)
                .both("forearm_mid", 0, R, 0, 0, 0.5F, 0, 0, 10, 0.6F, -16, 0, 0, 2.1F, -20, 0, 0, 5.0F, -40, 0, 0, 6.5F, R, 0, 0)
                .both("arm_low", 0, R, 0, 0, 0.5F, 0, 0, 75, 0.6F, -16, 0, 14, 2.1F, -20, 0, 12, 5.0F, -40, 0, 55, 6.5F, R, 0, 0)
                .both("forearm_low", 0, R, 0, 0, 0.5F, 0, 0, 10, 0.6F, -12, 0, 0, 2.1F, -16, 0, 0, 5.0F, -40, 0, 0, 6.5F, R, 0, 0)
                .scale("halo", 0, 1, 1, 1, 0.6F, 0.7F, 0.7F, 1, 2.1F, 1.6F, 1.6F, 1, 5.0F, 1.3F, 1.3F, 1, 6.5F, 1, 1, 1)
                .build());

        // She is lifted bodily by the server; here she only reaches up into the gap, head thrown back, and
        // hangs like that, turning a little, until she is let down again at 8.8 s.
        ACTIONS.put(GoddessAction.FALLING_SKY, new Anim(GoddessAction.FALLING_SKY)
                .rot("torso", 0, 0, 0, 0, 1.5F, -20, 0, 0, 5.0F, -24, 0, 4, 8.6F, -20, 0, -4, 10, 0, 0, 0)
                .rot("head", 0, 0, 0, 0, 1.5F, -42, 0, 0, 5.0F, -46, 0, 6, 8.6F, -42, 0, -6, 10, 0, 0, 0)
                .both("arm_top", 0, R, 0, 0, 1.5F, 0, 0, 172, 5.0F, 6, 0, 166, 8.6F, 0, 0, 172, 10, R, 0, 0)
                .both("forearm_top", 0, R, 0, 0, 1.5F, 0, 0, 6, 8.6F, 0, 0, 6, 10, R, 0, 0)
                .both("arm_mid", 0, R, 0, 0, 1.5F, 0, 0, 128, 5.0F, 6, 0, 120, 8.6F, 0, 0, 128, 10, R, 0, 0)
                .both("forearm_mid", 0, R, 0, 0, 1.5F, 0, 0, 12, 8.6F, 0, 0, 12, 10, R, 0, 0)
                .both("arm_low", 0, R, 0, 0, 1.5F, 0, 0, 84, 5.0F, 6, 0, 76, 8.6F, 0, 0, 84, 10, R, 0, 0)
                .both("forearm_low", 0, R, 0, 0, 1.5F, 0, 0, 12, 8.6F, 0, 0, 12, 10, R, 0, 0)
                .scale("halo", 0, 1, 1, 1, 1.5F, 1.9F, 1.9F, 1, 8.6F, 1.7F, 1.7F, 1, 10, 1, 1, 1)
                .build());
        // Fourth phase. She sags, lifts her head, takes the veil in her two upper hands, strains at it and
        // tears it away at 6.0 s; then she opens every arm to show what was under it, and at 11.0 s lets the stage go.
        ACTIONS.put(GoddessAction.UNVEILING, new Anim(GoddessAction.UNVEILING)
                .pos("all", 0, 0, 0, 0, 0.9F, 0, -5, 0, 2.2F, 0, -6, 0, 3.8F, 0, 0, 0, 5.9F, 0, 1, 0, 6.05F, 0, 6, 0,
                        8.5F, 0, 9, 0, 10.8F, 0, 10, 0, 11.0F, 0, 2, 0, 12, 0, 0, 0)
                .rot("torso", 0, 0, 0, 0, 0.9F, 36, 0, 3, 2.2F, 40, 0, -3, 3.8F, 2, 0, 0, 5.2F, 8, 0, 2, 5.9F, 14, 0, -2,
                        6.05F, -22, 0, 0, 7.0F, -10, 0, 0, 10.8F, -6, 0, 0, 11.0F, 12, 0, 0, 12, 0, 0, 0)
                .rot("head", 0, 0, 0, 0, 0.9F, 42, 0, 6, 2.2F, 46, 0, -6, 3.8F, -4, 0, 0, 4.6F, 4, 0, 5, 5.2F, 8, 0, -6,
                        5.6F, 10, 0, 7, 5.9F, 16, 0, -8, 6.05F, -34, 0, 0, 6.6F, -8, 0, 0, 8.5F, 6, 0, 0, 10.8F, 8, 0, 0,
                        11.0F, -12, 0, 0, 12, 0, 0, 0)
                .both("arm_top", 0, R, 0, 0, 0.9F, 12, 0, 8, 2.2F, 14, 0, 6, 3.8F, -128, 0, 4, 5.9F, -124, 0, 8,
                        6.05F, -30, 0, 138, 8.5F, -10, 0, 150, 10.8F, -40, 0, 30, 11.0F, -10, 0, 160, 12, R, 0, 0)
                .both("forearm_top", 0, R, 0, 0, 0.9F, -6, 0, 0, 2.2F, -6, 0, 0, 3.8F, -112, 0, -34, 5.9F, -104, 0, -30,
                        6.05F, -8, 0, 6, 8.5F, 0, 0, 10, 10.8F, -80, 0, -20, 11.0F, 0, 0, 5, 12, R, 0, 0)
                .both("hand_top", 0, R, 0, 0, 3.8F, -40, 0, -20, 5.9F, -50, 0, -24, 6.05F, 10, 0, 0, 12, R, 0, 0)
                .both("arm_mid", 0, R, 0, 0, 0.9F, 10, 0, 12, 2.2F, 12, 0, 10, 3.8F, -20, 0, 70, 5.9F, -30, 0, 60,
                        6.05F, 6, 0, 104, 8.5F, 0, 0, 96, 10.8F, -50, 0, 20, 11.0F, 0, 0, 100, 12, R, 0, 0)
                .both("forearm_mid", 0, R, 0, 0, 0.9F, -8, 0, 0, 3.8F, -50, 0, -10, 5.9F, -70, 0, -14, 6.05F, 0, 0, 8,
                        10.8F, -70, 0, -20, 11.0F, 0, 0, 8, 12, R, 0, 0)
                .both("arm_low", 0, R, 0, 0, 0.9F, 8, 0, 6, 2.2F, 10, 0, 6, 3.8F, 10, 0, 24, 5.9F, 0, 0, 20,
                        6.05F, 8, 0, 58, 8.5F, 4, 0, 50, 10.8F, -40, 0, 12, 11.0F, 5, 0, 54, 12, R, 0, 0)
                .both("forearm_low", 0, R, 0, 0, 0.9F, -4, 0, 0, 3.8F, -20, 0, -8, 5.9F, -40, 0, -12, 6.05F, -4, 0, 4,
                        10.8F, -60, 0, -15, 11.0F, -5, 0, 5, 12, R, 0, 0)
                .snap("veil_front", 0, 0, 0, 0, 3.8F, 0, 0, 0, 4.6F, -14, 0, 3, 5.0F, -9, 0, -4, 5.4F, -20, 0, 4,
                        5.9F, -30, 0, -3, 6.0F, -85, 0, 0, 12, -85, 0, 0)
                .snap("veil_front", Target.SCALE, 0, 1, 1, 1, 3.8F, 1, 1, 1, 5.9F, 0.9F, 1.3F, 1, 6.0F, 0.6F, 1.6F, 1, 12, 1, 1, 1)
                .snap("veil_front2", 0, 0, 0, 0, 3.8F, 0, 0, 0, 5.4F, -16, 0, -3, 5.9F, -26, 0, 4, 6.0F, -80, 0, 0, 12, -80, 0, 0)
                .scale("halo", 0, 1, 1, 1, 0.9F, 0.8F, 0.8F, 1, 5.9F, 0.7F, 0.7F, 1, 6.05F, 2.4F, 2.4F, 1, 6.8F, 1.3F, 1.3F, 1,
                        10.8F, 1.5F, 1.5F, 1, 11.0F, 2.5F, 2.5F, 1, 12, 1, 1, 1)
                .build());

        // Fifth phase. She is drawn up into a knot of arms, and at 2.8 s is flung open, cruciform, and held so.
        ACTIONS.put(GoddessAction.APOTHEOSIS, new Anim(GoddessAction.APOTHEOSIS)
                .pos("all", 0, 0, 0, 0, 0.6F, 0, -3, 0, 2.6F, 0, 13, 0, 2.8F, 0, 15, 0, 4.4F, 0, 11, 0, 5.5F, 0, 0, 0)
                .rot("torso", 0, 0, 0, 0, 0.6F, 30, 0, 0, 2.6F, 46, 0, 0, 2.8F, -24, 0, 0, 4.4F, -16, 0, 0, 5.5F, 0, 0, 0)
                .rot("head", 0, 0, 0, 0, 0.6F, 34, 0, 0, 2.6F, 50, 0, 0, 2.8F, -36, 0, 0, 4.4F, -10, 0, 0, 5.5F, 0, 0, 0)
                .fanBoth("arm", 0.05F, 0, 0, 0, R, 0, 0, 0.6F, -62, 0, -26, 2.6F, -66, 0, -30, 2.8F, 0, 0, 100, 4.4F, 4, 0, 96,
                        5.5F, R, 0, 0)
                .fanBoth("forearm", 0.05F, 0, 0, 0, R, 0, 0, 0.6F, -70, 0, -24, 2.6F, -84, 0, -26, 2.8F, 0, 0, 4, 4.4F, 0, 0, 6,
                        5.5F, R, 0, 0)
                .scale("halo", 0, 1, 1, 1, 0.6F, 0.8F, 0.8F, 1, 2.6F, 0.5F, 0.5F, 1, 2.8F, 2.8F, 2.8F, 1, 4.4F, 1.4F, 1.4F, 1,
                        5.5F, 1, 1, 1)
                .build());

        // Midnight. One arm is the long hand and one the short; she turns once round with the first round of
        // strokes (1.5 s to 4.6 s) and back again with the second, and brings both hands down for the last at 5.6 s.
        ACTIONS.put(GoddessAction.MIDNIGHT, new Anim(GoddessAction.MIDNIGHT)
                .snap("all", 0, 0, 0, 0, 1.3F, 0, 0, 0, 2.4F, 0, -120, 0, 3.5F, 0, -240, 0, 4.6F, 0, -360, 0,
                        5.6F, 0, -180, 0, 6.6F, 0, 0, 0, 7.5F, 0, 0, 0)
                .pos("all", 0, 0, 0, 0, 1.3F, 0, 5, 0, 5.6F, 0, 6, 0, 6.0F, 0, -1, 0, 7.5F, 0, 0, 0)
                .rot("torso", 0, 0, 0, 0, 1.0F, -10, 0, 0, 5.6F, -8, 0, 0, 6.0F, 22, 0, 0, 7.5F, 0, 0, 0)
                .rot("head", 0, 0, 0, 0, 1.0F, -18, 0, 0, 5.6F, -14, 0, 0, 6.0F, 26, 0, 0, 7.5F, 0, 0, 0)
                .right("arm_top", 0, R, 0, 0, 1.2F, -88, 0, 8, 5.6F, -92, 0, 6, 6.0F, -40, 0, 20, 7.5F, R, 0, 0)
                .right("forearm_top", 0, R, 0, 0, 1.2F, 0, 0, 0, 5.6F, 0, 0, 0, 7.5F, R, 0, 0)
                .left("arm_top", 0, R, 0, 0, 1.2F, 0, 0, 176, 5.6F, 0, 0, 172, 6.0F, -40, 0, 20, 7.5F, R, 0, 0)
                .left("forearm_top", 0, R, 0, 0, 1.2F, 0, 0, 0, 5.6F, 0, 0, 0, 7.5F, R, 0, 0)
                .both("arm_mid", 0, R, 0, 0, 1.2F, -56, 0, -22, 5.6F, -56, 0, -22, 6.0F, -30, 0, 60, 7.5F, R, 0, 0)
                .both("forearm_mid", 0, R, 0, 0, 1.2F, -72, 0, -22, 5.6F, -72, 0, -22, 6.0F, -10, 0, 0, 7.5F, R, 0, 0)
                .both("arm_low", 0, R, 0, 0, 1.2F, 6, 0, 48, 5.6F, 6, 0, 52, 6.0F, -30, 0, 14, 7.5F, R, 0, 0)
                .scale("halo", 0, 1, 1, 1, 1.3F, 1.5F, 1.5F, 1, 5.6F, 1.4F, 1.4F, 1, 5.8F, 2.1F, 2.1F, 1, 7.5F, 1, 1, 1)
                .build());

        // Unblinking. The upper hands frame her face and the middle pair hold it out to whoever she is looking at;
        // the halo beats once for each eye that opens, and everything closes at 6.4 s.
        ACTIONS.put(GoddessAction.UNBLINKING, new Anim(GoddessAction.UNBLINKING)
                .pos("all", 0, 0, 0, 0, 1.2F, 0, 4, 0, 6.3F, 0, 5, 0, 6.5F, 0, 0, 0, 8.5F, 0, 0, 0)
                .rot("torso", 0, 0, 0, 0, 1.2F, 14, 0, 0, 6.3F, 16, 0, 0, 6.5F, -10, 0, 0, 8.5F, 0, 0, 0)
                .rot("head", 0, 0, 0, 0, 1.2F, -8, 0, 0, 2.3F, -6, 12, 4, 3.9F, -6, -12, -4, 5.5F, -6, 8, 4, 6.3F, -4, 0, 0,
                        6.5F, 14, 0, 0, 8.5F, 0, 0, 0)
                .both("arm_top", 0, R, 0, 0, 1.2F, -20, 0, 150, 6.3F, -24, 0, 154, 6.5F, -70, 0, 20, 8.5F, R, 0, 0)
                .both("forearm_top", 0, R, 0, 0, 1.2F, -20, 0, -70, 6.3F, -20, 0, -74, 6.5F, -40, 0, -10, 8.5F, R, 0, 0)
                .both("arm_mid", 0, R, 0, 0, 1.2F, -82, 0, 24, 6.3F, -86, 0, 28, 6.5F, -60, 0, -10, 8.5F, R, 0, 0)
                .both("forearm_mid", 0, R, 0, 0, 1.2F, -10, 0, -10, 6.3F, -10, 0, -10, 6.5F, -60, 0, -20, 8.5F, R, 0, 0)
                .both("arm_low", 0, R, 0, 0, 1.2F, -30, 0, 44, 6.3F, -30, 0, 48, 6.5F, -40, 0, 6, 8.5F, R, 0, 0)
                .scale("halo", 0, 1, 1, 1, 1.5F, 1.5F, 1.5F, 1, 1.9F, 1.1F, 1.1F, 1, 2.3F, 1.5F, 1.5F, 1, 2.7F, 1.1F, 1.1F, 1,
                        3.1F, 1.5F, 1.5F, 1, 3.5F, 1.1F, 1.1F, 1, 3.9F, 1.5F, 1.5F, 1, 4.3F, 1.1F, 1.1F, 1, 4.7F, 1.5F, 1.5F, 1,
                        5.1F, 1.1F, 1.1F, 1, 5.5F, 1.6F, 1.6F, 1, 6.4F, 2.2F, 2.2F, 1, 6.6F, 0.8F, 0.8F, 1, 8.5F, 1, 1, 1)
                .build());

        // The last breath. Every hand goes out and at 1.5 s hauls in; she bows over the ground that goes at 2.0 s,
        // throws everything out for the ring at 3.6 s and draws half in again for the last at 5.1 s.
        ACTIONS.put(GoddessAction.LAST_BREATH, new Anim(GoddessAction.LAST_BREATH)
                .pos("all", 0, 0, 0, 0, 1.4F, 0, 2, 0, 1.6F, 0, -3, 0, 3.5F, 0, -4, 0, 3.7F, 0, 6, 0, 5.1F, 0, 2, 0, 8, 0, 0, 0)
                .rot("torso", 0, 0, 0, 0, 1.4F, 16, 0, 0, 1.6F, -20, 0, 0, 2.1F, 30, 0, 0, 3.5F, 34, 0, 0, 3.7F, -18, 0, 0,
                        5.1F, 10, 0, 0, 6.4F, 4, 0, 0, 8, 0, 0, 0)
                .rot("head", 0, 0, 0, 0, 1.4F, -10, 0, 0, 1.6F, -26, 0, 0, 2.1F, 34, 0, 0, 3.5F, 36, 0, 0, 3.7F, -24, 0, 0,
                        5.1F, 12, 0, 0, 8, 0, 0, 0)
                .fanBoth("arm", 0.03F, 8, 10, 0, R, 0, 0, 1.4F, -84, 0, 40, 1.6F, -40, 0, -10, 2.1F, -20, 0, 18, 3.5F, -18, 0, 16,
                        3.7F, -6, 0, 108, 5.0F, -4, 0, 104, 5.2F, -60, 0, 50, 6.4F, -50, 0, 46, 8, R, 0, 0)
                .fanBoth("forearm", 0.03F, 0, 0, 0, R, 0, 0, 1.4F, -6, 0, 0, 1.6F, -96, 0, -24, 2.1F, -30, 0, 0, 3.5F, -30, 0, 0,
                        3.7F, 0, 0, 6, 5.0F, 0, 0, 6, 5.2F, -40, 0, -10, 6.4F, -36, 0, -10, 8, R, 0, 0)
                .scale("halo", 0, 1, 1, 1, 1.4F, 1.6F, 1.6F, 1, 1.6F, 0.6F, 0.6F, 1, 3.5F, 0.6F, 0.6F, 1, 3.7F, 2.2F, 2.2F, 1,
                        5.1F, 1.2F, 1.2F, 1, 6.4F, 1.8F, 1.8F, 1, 8, 1, 1, 1)
                .build());

        // Eternity. Hung in the air with every arm spread, she turns a quarter with each rule she lays (2.0 s,
        // 3.3 s, 4.6 s, 5.9 s), folds over the requiem from 7.5 s, and is let down at 10.3 s.
        ACTIONS.put(GoddessAction.ETERNITY, new Anim(GoddessAction.ETERNITY)
                .rot("torso", 0, 0, 0, 0, 1.5F, -16, 0, 0, 2.0F, -14, 20, 0, 3.3F, -14, -20, 0, 4.6F, -14, 20, 0,
                        5.9F, -14, -20, 0, 7.5F, 24, 0, 0, 9.4F, 30, 0, 0, 9.6F, -20, 0, 0, 10.3F, -8, 0, 0, 12.5F, 0, 0, 0)
                .rot("head", 0, 0, 0, 0, 1.5F, -30, 0, 0, 7.3F, -26, 0, 0, 7.5F, 30, 0, 0, 9.4F, 34, 0, 0, 9.6F, -30, 0, 0,
                        10.3F, 0, 0, 0, 12.5F, 0, 0, 0)
                .both("arm_top", 0, R, 0, 0, 1.5F, 5, 0, 166, 7.3F, 8, 0, 162, 7.5F, -64, 0, -26, 9.4F, -64, 0, -28,
                        9.6F, 0, 0, 150, 10.3F, 0, 0, 120, 12.5F, R, 0, 0)
                .both("forearm_top", 0, R, 0, 0, 1.5F, 0, 0, 5, 7.3F, 0, 0, 5, 7.5F, -74, 0, -24, 9.4F, -74, 0, -24,
                        9.6F, 0, 0, 5, 12.5F, R, 0, 0)
                .both("arm_mid", 0, R, 0, 0, 1.5F, 8, 0, 98, 2.0F, -40, 0, 96, 2.6F, 8, 0, 98, 3.3F, -40, 0, 96, 3.9F, 8, 0, 98,
                        4.6F, -40, 0, 96, 5.2F, 8, 0, 98, 5.9F, -40, 0, 96, 6.6F, 8, 0, 98, 7.5F, -58, 0, -22, 9.4F, -58, 0, -24,
                        9.6F, 4, 0, 100, 12.5F, R, 0, 0)
                .both("forearm_mid", 0, R, 0, 0, 1.5F, 0, 0, 8, 7.3F, 0, 0, 8, 7.5F, -70, 0, -20, 9.4F, -70, 0, -20,
                        9.6F, 0, 0, 8, 12.5F, R, 0, 0)
                .both("arm_low", 0, R, 0, 0, 1.5F, 5, 0, 52, 7.3F, 6, 0, 54, 7.5F, -50, 0, -16, 9.4F, -50, 0, -18,
                        9.6F, 4, 0, 56, 12.5F, R, 0, 0)
                .both("forearm_low", 0, R, 0, 0, 1.5F, -5, 0, 5, 7.3F, -5, 0, 5, 7.5F, -60, 0, -15, 9.4F, -60, 0, -15,
                        9.6F, -5, 0, 5, 12.5F, R, 0, 0)
                .scale("halo", 0, 1, 1, 1, 1.5F, 1.9F, 1.9F, 1, 7.3F, 1.7F, 1.7F, 1, 7.5F, 0.8F, 0.8F, 1, 9.4F, 0.6F, 0.6F, 1,
                        9.6F, 2.8F, 2.8F, 1, 10.3F, 1.4F, 1.4F, 1, 12.5F, 1, 1, 1)
                .build());

        // A thousand deaths. She spins with her arms out like the spokes of a wheel, one way until 5.9 s and back
        // until 10 s, lifts the upper pair for the lances at 7.5 s, and strikes the ground with all six at 10.3 s.
        ACTIONS.put(GoddessAction.THOUSAND_DEATHS, new Anim(GoddessAction.THOUSAND_DEATHS)
                .snap("all", 0, 0, 0, 0, 1.6F, 0, 0, 0, 3.0F, 0, 240, 0, 4.4F, 0, 480, 0, 5.9F, 0, 720, 0, 7.3F, 0, 480, 0,
                        8.7F, 0, 240, 0, 10.0F, 0, 0, 0, 14, 0, 0, 0)
                .pos("all", 0, 0, 0, 0, 1.6F, 0, 5, 0, 10.0F, 0, 6, 0, 10.3F, 0, -3, 0, 12.4F, 0, -3, 0, 14, 0, 0, 0)
                .rot("torso", 0, 0, 0, 0, 1.6F, -8, 0, 0, 10.0F, -10, 0, 0, 10.3F, 34, 0, 0, 12.4F, 30, 0, 0, 14, 0, 0, 0)
                .rot("head", 0, 0, 0, 0, 1.6F, -14, 0, 0, 10.0F, -18, 0, 0, 10.3F, 36, 0, 0, 12.4F, 20, 0, 0, 14, 0, 0, 0)
                .both("arm_top", 0, R, 0, 0, 1.6F, 0, 0, 124, 7.3F, 0, 0, 128, 7.6F, 4, 0, 168, 9.6F, 6, 0, 164,
                        10.0F, 10, 0, 170, 10.3F, -34, 0, 14, 12.4F, -30, 0, 16, 14, R, 0, 0)
                .both("forearm_top", 0, R, 0, 0, 1.6F, 0, 0, 6, 10.0F, 0, 0, 6, 10.3F, -20, 0, 0, 14, R, 0, 0)
                .both("arm_mid", 0, R, 0, 0, 1.6F, 0, 0, 92, 10.0F, 0, 0, 96, 10.3F, -30, 0, 22, 12.4F, -26, 0, 24, 14, R, 0, 0)
                .both("forearm_mid", 0, R, 0, 0, 1.6F, 0, 0, 6, 10.0F, 0, 0, 6, 10.3F, -24, 0, 0, 14, R, 0, 0)
                .both("arm_low", 0, R, 0, 0, 1.6F, 0, 0, 58, 10.0F, 0, 0, 62, 10.3F, -26, 0, 10, 12.4F, -22, 0, 12, 14, R, 0, 0)
                .both("forearm_low", 0, R, 0, 0, 1.6F, 0, 0, 6, 10.0F, 0, 0, 6, 10.3F, -26, 0, 0, 14, R, 0, 0)
                .scale("halo", 0, 1, 1, 1, 1.6F, 1.6F, 1.6F, 1, 5.9F, 1.3F, 1.3F, 1, 10.0F, 1.8F, 1.8F, 1, 10.3F, 0.7F, 0.7F, 1,
                        12.4F, 1.5F, 1.5F, 1, 14, 1, 1, 1)
                .build());
    }

    // ------------------------------------------------------------------ the fifth phase and her last end

    /** Keyframes that are easier to count out than to write down: {@code time, x, y, z} again and again. */
    private static final class Keys {
        private final List<Float> values = new ArrayList<>();
        private float last = -1.0F;

        Keys at(float time, float x, float y, float z) {
            // Never out of order, whatever the arithmetic that placed them did.
            time = Math.max(time, this.last + 0.02F);
            this.last = time;
            this.values.add(time);
            this.values.add(x);
            this.values.add(y);
            this.values.add(z);
            return this;
        }

        /** Back to the rest pose; only for the absolute poses of the arms. */
        Keys rest(float time) {
            return this.at(time, R, 0.0F, 0.0F);
        }

        float[] done() {
            float[] out = new float[this.values.size()];
            for (int i = 0; i < out.length; i++) {
                out[i] = this.values.get(i);
            }
            return out;
        }
    }

    private static Anim arm(Anim anim, boolean left, String part, Keys keys) {
        return left ? anim.left(part, keys.done()) : anim.right(part, keys.done());
    }

    /** Her end in the last phase, in place of {@link #DEATH}; as long as {@code GoddessOfDeath.LAST_LIGHT_TICKS}. */
    public static final AnimationDefinition LAST_LIGHT;

    static {
        // The sundering. One hand goes up and the sky gives at 3 s; she watches what looks through it.
        // At 5.6 s the other hand forbids, and the totems burn. At 8.5 s the raised hand snaps its
        // fingers. The stage is let go at 12.5 s.
        float tear = GoddessOfDeath.SUNDER_TEAR / 20.0F;
        float deny = GoddessOfDeath.SUNDER_TOTEMS / 20.0F;
        float snap = GoddessOfDeath.SUNDER_SNAP / 20.0F;
        ACTIONS.put(GoddessAction.SUNDERING, new Anim(GoddessAction.SUNDERING)
                .rot("torso", 0, 0, 0, 0, 1.2F, 8, 0, 0, tear - 0.2F, -14, 0, -4, tear, 16, 0, 5, tear + 0.5F, -12, 0, 0,
                        deny, -6, 0, 0, snap - 0.5F, -2, 0, 3, snap, 4, 0, 3, 12.3F, -4, 0, 0, 12.5F, -20, 0, 0, 14, 0, 0, 0)
                .rot("head", 0, 0, 0, 0, 1.2F, 12, 0, 0, tear - 0.2F, -38, 0, -8, tear, 10, 0, 6, tear + 0.6F, -44, 0, 0,
                        deny - 0.4F, -40, 0, 0, deny, 4, 0, 0, snap - 0.9F, 6, 0, 0, snap - 0.2F, 0, 0, 12, snap + 0.4F, 0, 0, 12,
                        12.3F, 10, 0, 0, 12.5F, -30, 0, 0, 14, 0, 0, 0)
                // The right upper arm: up along the seam, down through it, then raised beside her face for the snap.
                .right("arm_top", 0, R, 0, 0, 1.4F, -8, 0, 150, tear - 0.25F, -4, 0, 178, tear, -46, 0, 118, tear + 0.6F, -30, 0, 130,
                        deny, -14, 0, 146, snap - 1.1F, -40, 0, 142, snap - 0.15F, -52, 0, 150, snap, -56, 0, 146, snap + 0.5F, -50, 0, 150,
                        12.3F, -30, 0, 120, 12.5F, 8, 0, 160, 14, R, 0, 0)
                .right("forearm_top", 0, R, 0, 0, 1.4F, -10, 0, 20, tear - 0.25F, 0, 0, 4, tear, -30, 0, 30, deny, -14, 0, 18,
                        snap - 1.1F, -50, 0, 40, snap - 0.15F, -64, 0, 46, snap, -50, 0, 36, snap + 0.5F, -58, 0, 42, 12.3F, -30, 0, 30,
                        12.5F, 0, 0, 5, 14, R, 0, 0)
                .right("hand_top", 0, R, 0, 0, snap - 1.1F, -20, 0, 10, snap - 0.15F, -44, 30, 20, snap, 26, -20, -10,
                        snap + 0.5F, 10, 0, 0, 12.3F, R, 0, 0, 14, R, 0, 0)
                // The left upper arm: open while the sky opens, then thrust out, palm first, at whoever would not die.
                .left("arm_top", 0, R, 0, 0, 1.4F, -20, 0, 100, tear, 6, 0, 148, deny - 0.5F, 4, 0, 150, deny, -78, 0, 84,
                        deny + 1.6F, -74, 0, 86, snap - 0.5F, -20, 0, 104, 12.3F, -30, 0, 96, 12.5F, 8, 0, 160, 14, R, 0, 0)
                .left("forearm_top", 0, R, 0, 0, 1.4F, -24, 0, 24, tear, 0, 0, 6, deny - 0.5F, -6, 0, 10, deny, -6, 0, 4,
                        deny + 1.6F, -8, 0, 6, snap - 0.5F, -26, 0, 26, 12.3F, -30, 0, 24, 12.5F, 0, 0, 5, 14, R, 0, 0)
                .both("arm_mid", 0, R, 0, 0, 1.4F, -40, 0, 40, tear, 10, 0, 104, deny, 4, 0, 96, snap, -30, 0, 60, 12.3F, -50, 0, 30,
                        12.5F, 10, 0, 100, 14, R, 0, 0)
                .both("forearm_mid", 0, R, 0, 0, 1.4F, -50, 0, -10, tear, 0, 0, 8, snap, -40, 0, -10, 12.3F, -56, 0, -14, 12.5F, 0, 0, 8,
                        14, R, 0, 0)
                .both("arm_low", 0, R, 0, 0, 1.4F, -30, 0, 16, tear, 6, 0, 60, deny, 2, 0, 50, snap, -20, 0, 26, 12.3F, -40, 0, 14,
                        12.5F, 6, 0, 62, 14, R, 0, 0)
                .both("forearm_low", 0, R, 0, 0, 1.4F, -40, 0, -20, tear, -5, 0, 5, snap, -36, 0, -24, 12.3F, -46, 0, -20,
                        12.5F, -5, 0, 5, 14, R, 0, 0)
                .scale("halo", 0, 1, 1, 1, tear - 0.2F, 0.7F, 0.7F, 1, tear, 2.0F, 2.0F, 1, deny, 1.4F, 1.4F, 1, snap - 0.1F, 1.3F, 1.3F, 1,
                        snap, 2.1F, 2.1F, 1, snap + 0.8F, 1.3F, 1.3F, 1, 12.3F, 0.7F, 0.7F, 1, 12.5F, 2.0F, 2.0F, 1, 14, 1, 1, 1)
                .build());

        // The Strike of Life and Death. She gathers herself, throws both sets of arms up to call the
        // hands down, and then conducts: the left arms beat the even blows, the right arms the odd
        // ones, each coming down exactly as its palm does; at the end both come down together.
        float first = GoddessOfDeath.STRIKE_FIRST / 20.0F;
        float beat = GoddessOfDeath.STRIKE_BEAT / 20.0F;
        float both = GoddessOfDeath.STRIKE_FINALE / 20.0F;
        Anim strike = new Anim(GoddessAction.STRIKE_OF_LIFE_AND_DEATH);
        Keys sway = new Keys().at(0, 0, 0, 0).at(1.1F, 26, 0, 0).at(2.2F, -16, 0, 0).at(3.6F, -12, 0, 0);
        Keys nod = new Keys().at(0, 0, 0, 0).at(1.1F, 30, 0, 0).at(2.2F, -34, 0, 0).at(3.6F, -30, 0, 0);
        Keys ring = new Keys().at(0, 1, 1, 1).at(2.2F, 1.8F, 1.8F, 1).at(3.6F, 1.4F, 1.4F, 1);
        for (int count = 0; count < GoddessOfDeath.STRIKE_COUNT; count++) {
            float t = first + count * beat;
            float side = count % 2 == 0 ? 1.0F : -1.0F;
            // She leans into each blow and looks where it falls.
            sway.at(t - 0.3F, -4, 0, -side * 3).at(t, 12, side * 6, side * 9);
            nod.at(t - 0.3F, -12, 0, 0).at(t, 18, side * 20, side * 6);
            ring.at(t - 0.08F, 1.25F, 1.25F, 1).at(t, 1.7F, 1.7F, 1);
        }
        sway.at(both - 1.4F, -6, 0, 0).at(both - 0.5F, -24, 0, 0).at(both, 34, 0, 0).at(both + 0.8F, 28, 0, 0).at(17, 0, 0, 0);
        nod.at(both - 1.4F, -10, 0, 0).at(both - 0.5F, -40, 0, 0).at(both, 30, 0, 0).at(both + 0.8F, 20, 0, 0).at(17, 0, 0, 0);
        ring.at(both - 0.5F, 0.8F, 0.8F, 1).at(both, 2.4F, 2.4F, 1).at(both + 0.8F, 1.6F, 1.6F, 1).at(17, 1, 1, 1);
        strike.rot("torso", sway.done()).rot("head", nod.done()).scale("halo", ring.done());
        for (int side = 0; side < 2; side++) {
            boolean left = side == 0;
            for (int pair = 0; pair < PAIRS.length; pair++) {
                // Each pair a breath behind the one above it, and lower: the arms come down like a fan closing.
                float late = pair * 0.045F;
                float high = 170 - pair * 32;
                float low = 66 - pair * 15;
                Keys upper = new Keys().rest(0).at(1.1F, -62, 0, -24).at(2.2F + late, -6, 0, high).at(3.6F, -8, 0, high - 4);
                Keys lower = new Keys().rest(0).at(1.1F, -58, 0, -16).at(2.2F + late, 0, 0, 6).at(3.6F, -6, 0, 8);
                for (int count = side; count < GoddessOfDeath.STRIKE_COUNT; count += 2) {
                    float t = first + count * beat;
                    upper.at(t - 0.6F + late, 4, 0, high + 4).at(t - 0.03F + late * 0.4F, -60, 0, low).at(t + 0.17F, -56, 0, low + 5);
                    lower.at(t - 0.6F + late, -34, 0, 30).at(t - 0.03F + late * 0.4F, -4, 0, 4).at(t + 0.17F, -8, 0, 6);
                }
                upper.at(both - 1.4F, -6, 0, high).at(both - 0.5F + late, 14, 0, high + 6).at(both, -68, 0, low - 6)
                        .at(both + 0.8F, -62, 0, low).rest(17);
                lower.at(both - 1.4F, -10, 0, 10).at(both - 0.5F + late, -36, 0, 34).at(both, -2, 0, 4).at(both + 0.8F, -6, 0, 6).rest(17);
                arm(strike, left, "arm_" + PAIRS[pair], upper);
                arm(strike, left, "forearm_" + PAIRS[pair], lower);
            }
        }
        ACTIONS.put(GoddessAction.STRIKE_OF_LIFE_AND_DEATH, strike.build());

        // The Punishment of the Five, most of it played by the giant: she looms over the field with
        // one arm gone up into the rift, brings the other five down one after another and then all
        // at once, and takes what the sixth has torn loose in both upper hands to let it fall.
        float blow = GoddessOfDeath.FIVE_FIRST_BLOW / 20.0F;
        float every = GoddessOfDeath.FIVE_BLOW_EVERY / 20.0F;
        float rake = GoddessOfDeath.FIVE_RAKE / 20.0F;
        float torn = GoddessOfDeath.SHARD_TORN / 20.0F;
        float held = GoddessOfDeath.SHARD_HELD / 20.0F;
        float thrown = GoddessOfDeath.SHARD_THROWN / 20.0F;
        float lands = GoddessOfDeath.SHARD_LANDS / 20.0F;
        Anim five = new Anim(GoddessAction.PUNISHMENT_OF_THE_FIVE);
        Keys loom = new Keys().at(0, 0, 0, 0).at(1.2F, 20, 0, 0).at(2.6F, -10, 0, 0).at(4.4F, 16, 0, 0);
        Keys stare = new Keys().at(0, 0, 0, 0).at(1.2F, 24, 0, 0).at(2.6F, -30, 0, 0).at(4.4F, 22, 0, 0);
        // Which arm answers for each of the five: pair and side, in the order the server lays the blows.
        int[] pairOf = {2, 2, 1, 1, 0};
        boolean[] leftOf = {true, false, true, false, false};
        for (int i = 0; i < 5; i++) {
            float t = blow + i * every;
            float lean = leftOf[i] ? 8.0F : -8.0F;
            loom.at(t - 0.4F, 10, 0, 0).at(t, 26, lean * 0.6F, lean);
            stare.at(t - 0.4F, 14, 0, 0).at(t, 30, lean * 2.0F, 0);
        }
        loom.at(rake - 0.8F, -4, 0, 0).at(rake, 34, 0, 0).at(torn, 6, 0, 0).at(held, -4, 0, 0).at(thrown - 0.6F, -16, 0, 0)
                .at(thrown, 36, 0, 0).at(lands, 30, 0, 0).at(19.2F, 12, 0, 0).at(21, 0, 0, 0);
        stare.at(rake - 0.8F, -8, 0, 0).at(rake, 30, 0, 0).at(torn, -44, 0, 10).at(held, -40, 0, 0).at(thrown - 0.6F, -30, 0, 0)
                .at(thrown, 28, 0, 0).at(lands, 24, 0, 0).at(19.2F, 10, 0, 0).at(21, 0, 0, 0);
        five.rot("torso", loom.done()).rot("head", stare.done())
                .scale("halo", 0, 1, 1, 1, 2.6F, 1.5F, 1.5F, 1, rake, 1.8F, 1.8F, 1, held, 1.4F, 1.4F, 1, thrown, 2.2F, 2.2F, 1,
                        lands, 1.5F, 1.5F, 1, 21, 1, 1, 1);
        for (int side = 0; side < 2; side++) {
            boolean left = side == 0;
            for (int pair = 0; pair < PAIRS.length; pair++) {
                // Spread over the field like the legs of a spider: the higher the pair, the higher it is held.
                float open = 152 - pair * 38;
                float fold = -10 - pair * 10;
                Keys upper = new Keys().rest(0).at(1.2F, -58, 0, -20).at(2.6F, 10, 0, open + 10).at(4.4F, fold, 0, open);
                Keys lower = new Keys().rest(0).at(1.2F, -56, 0, -14).at(2.6F, 0, 0, 6).at(4.4F, -18, 0, 16);
                if (left && pair == 0) {
                    // The sixth: up into the rift from the start, and it does not come down until it has hold of something.
                    upper.at(5.4F, -6, 0, 177).at(torn - 0.5F, -4, 0, 178).at(torn, -8, 0, 172).at(torn + 0.5F, -26, 0, 160);
                    lower.at(5.4F, 0, 0, 4).at(torn - 0.5F, 0, 0, 4).at(torn, -10, 0, 14).at(torn + 0.5F, -24, 0, 26);
                } else {
                    for (int i = 0; i < 5; i++) {
                        if (pairOf[i] != pair || leftOf[i] != left) {
                            continue;
                        }
                        float t = blow + i * every;
                        upper.at(t - 1.0F, fold, 0, open).at(t - 0.42F, 16, 0, 160).at(t, -80, 0, 38).at(t + 0.45F, -76, 0, 41)
                                .at(t + 1.2F, fold, 0, open);
                        lower.at(t - 1.0F, -18, 0, 16).at(t - 0.42F, -30, 0, 30).at(t, -4, 0, 4).at(t + 0.45F, -6, 0, 5)
                                .at(t + 1.2F, -18, 0, 16);
                    }
                    upper.at(rake - 1.5F, fold, 0, open).at(rake - 0.5F, 18, 0, 164).at(rake, -82, 0, 36 + pair * 3)
                            .at(rake + 0.5F, -78, 0, 40 + pair * 3);
                    lower.at(rake - 1.5F, -18, 0, 16).at(rake - 0.5F, -32, 0, 30).at(rake, -4, 0, 4).at(rake + 0.5F, -6, 0, 5);
                }
                if (pair == 0) {
                    // Both upper hands under the piece of sky; back with it, and over.
                    upper.at(held - 0.3F, -16, 0, 170).at(held, -14, 0, 173).at(thrown - 0.6F, 12, 0, 177).at(thrown, -84, 0, 74)
                            .at(lands, -78, 0, 70).at(19.2F, fold, 0, open).rest(21);
                    lower.at(held - 0.3F, -16, 0, 14).at(held, -12, 0, 10).at(thrown - 0.6F, -20, 0, 16).at(thrown, -2, 0, 4)
                            .at(lands, -6, 0, 6).at(19.2F, -18, 0, 16).rest(21);
                } else {
                    // The other four braced wide on the ground while she lifts.
                    upper.at(torn, fold - 30, 0, open - 36).at(thrown - 0.6F, fold - 24, 0, open - 30).at(thrown, fold - 44, 0, open - 44)
                            .at(lands, fold - 40, 0, open - 40).at(19.2F, fold, 0, open).rest(21);
                    lower.at(torn, -10, 0, 10).at(thrown, -6, 0, 8).at(lands, -8, 0, 8).at(19.2F, -18, 0, 16).rest(21);
                }
                arm(five, left, "arm_" + PAIRS[pair], upper);
                arm(five, left, "forearm_" + PAIRS[pair], lower);
            }
        }
        ACTIONS.put(GoddessAction.PUNISHMENT_OF_THE_FIVE, five.build());

        // The Gaze of the Beyond. Hung under the rift with her upper arms lifted to the eye and the
        // others held out like a supplicant's; a hand comes down to show it where to look at 1.5,
        // 4.3 and 7.1 s. At 13.4 s it weeps, and she bows her head until the tear has landed.
        float weeps = 13.4F;
        Anim gaze = new Anim(GoddessAction.GAZE_OF_THE_BEYOND)
                .rot("torso", 0, 0, 0, 0, 1.0F, 14, 0, 0, 2.2F, -16, 0, 0, 12.6F, -14, 0, 0, weeps, 22, 0, 0, 15.6F, 26, 0, 0,
                        17.2F, -6, 0, 0, 19, 0, 0, 0)
                .rot("head", 0, 0, 0, 0, 1.0F, 18, 0, 0, 2.2F, -44, 0, 0, 5.0F, -40, 0, 6, 9.0F, -44, 0, -6, 12.6F, -42, 0, 0,
                        weeps, 34, 0, 0, 15.6F, 40, 0, 0, 17.2F, -8, 0, 0, 19, 0, 0, 0)
                .both("arm_mid", 0, R, 0, 0, 1.0F, -50, 0, 20, 2.2F, 6, 0, 98, 12.6F, 2, 0, 94, weeps, -44, 0, 30, 15.6F, -50, 0, 24,
                        17.2F, 6, 0, 96, 19, R, 0, 0)
                .both("forearm_mid", 0, R, 0, 0, 1.0F, -50, 0, -10, 2.2F, -30, 0, 30, 12.6F, -34, 0, 32, weeps, -60, 0, -16,
                        17.2F, 0, 0, 8, 19, R, 0, 0)
                .both("arm_low", 0, R, 0, 0, 1.0F, -40, 0, 10, 2.2F, -46, 0, 46, 12.6F, -50, 0, 44, weeps, -30, 0, 14, 15.6F, -34, 0, 12,
                        17.2F, 4, 0, 60, 19, R, 0, 0)
                .both("forearm_low", 0, R, 0, 0, 1.0F, -40, 0, -20, 2.2F, -50, 0, 20, 12.6F, -54, 0, 22, weeps, -44, 0, -24,
                        17.2F, -5, 0, 5, 19, R, 0, 0);
        Keys glare = new Keys().at(0, 1, 1, 1).at(2.2F, 1.7F, 1.7F, 1);
        for (int i = 0; i < 4; i++) {
            float t = 5.2F + i * 2.2F;
            glare.at(t - 0.2F, 1.6F, 1.6F, 1).at(t, 0.6F, 0.6F, 1).at(t + 0.25F, 2.0F, 2.0F, 1);
        }
        gaze.scale("halo", glare.at(weeps, 1.0F, 1.0F, 1).at(15.6F, 0.7F, 0.7F, 1).at(17.2F, 1.5F, 1.5F, 1).at(19, 1, 1, 1).done());
        for (int side = 0; side < 2; side++) {
            boolean left = side == 0;
            Keys upper = new Keys().rest(0).at(0.6F, -56, 0, -20).at(1.2F, -12, 0, 168);
            Keys lower = new Keys().rest(0).at(0.6F, -54, 0, -12).at(1.2F, -8, 0, 12);
            // Right, left, right: where each gaze is to fall.
            for (int i = left ? 1 : 0; i < 3; i += 2) {
                float t = 1.5F + i * 2.8F;
                float from = Math.max(t - 0.7F, 1.3F);
                upper.at(from, -12, 0, 168).at(t + 0.1F, -74, 0, 78).at(t + 1.0F, -70, 0, 82).at(t + 1.9F, -12, 0, 166);
                lower.at(from, -8, 0, 12).at(t + 0.1F, -2, 0, 4).at(t + 1.0F, -4, 0, 5).at(t + 1.9F, -8, 0, 12);
            }
            upper.at(12.6F, -10, 0, 170).at(weeps, -66, 0, -22).at(15.6F, -70, 0, -24).at(17.2F, 8, 0, 158).rest(19);
            lower.at(12.6F, -8, 0, 12).at(weeps, -62, 0, -18).at(15.6F, -64, 0, -20).at(17.2F, 0, 0, 5).rest(19);
            arm(gaze, left, "arm_top", upper);
            arm(gaze, left, "forearm_top", lower);
        }
        ACTIONS.put(GoddessAction.GAZE_OF_THE_BEYOND, gaze.build());

        // Her end. The blow throws her back; she folds over it and holds what is left of her face.
        // Then the threads haul her up for the last time and let go of her one arm after another,
        // all but the one she holds up to what is watching. Nothing takes it. She opens all six
        // to the sky, and from 10 s on (see GoddessRenderer) the light takes her from the feet.
        Anim last = new Anim(GoddessOfDeath.LAST_LIGHT_TICKS / 20.0F)
                .pos("all", 0, 0, 0, 0, 0.25F, 0, -3, -4, 1.2F, 0, -2, -2, 2.0F, 0, -8, 0, 4.2F, 0, -9, 0, 5.6F, 0, 12, 0,
                        8.0F, 0, 28, 0, 10.0F, 0, 34, 0, 13.0F, 0, 44, 0, 16.5F, 0, 54, 0)
                .rot("all", 0, 0, 0, 0, 8.0F, 0, 0, 0, 11.0F, 0, 40, 0, 16.5F, 0, 150, 0)
                .rot("torso", 0, 0, 0, 0, 0.25F, -30, 0, 6, 1.2F, 6, 0, -4, 2.0F, 38, 0, 0, 4.2F, 34, 0, 0, 5.6F, -6, 0, 0,
                        8.0F, -10, 0, 0, 9.6F, 4, 0, 0, 11.0F, -16, 0, 0, 16.5F, -20, 0, 0)
                .snap("chest", 2.0F, 0, 0, 0, 2.2F, 0, 0, 4, 2.4F, 0, 0, -4, 2.6F, 0, 0, 5, 2.8F, 0, 0, -5, 3.0F, 0, 0, 4,
                        3.2F, 0, 0, -6, 3.4F, 0, 0, 6, 3.6F, 0, 0, -4, 3.8F, 0, 0, 3, 4.0F, 0, 0, -2, 4.2F, 0, 0, 0, 16.5F, 0, 0, 0)
                .rot("head", 0, 0, 0, 0, 0.25F, -50, 0, 10, 1.2F, -20, 0, -6, 2.0F, 36, 0, 0, 4.2F, 40, 0, 4, 5.6F, 20, 0, 0,
                        6.6F, -36, 0, 0, 9.3F, -44, 0, 0, 9.9F, 30, 0, 0, 11.2F, -30, 0, 0, 16.5F, -46, 0, 0)
                .scale("halo", 0, 1, 1, 1, 0.25F, 2.2F, 2.2F, 1, 1.2F, 0.8F, 0.8F, 1, 4.2F, 0.9F, 0.9F, 1, 8.0F, 1.2F, 1.2F, 1,
                        11.0F, 1.6F, 1.6F, 1, 14.0F, 2.4F, 2.4F, 1, 15.4F, 3.2F, 3.2F, 1, 16.2F, 0.05F, 0.05F, 1, 16.5F, 0.05F, 0.05F, 1);
        // When each arm is let go, by pair and side; the left upper arm is the one that is not.
        float[][] dropped = {{6.4F, 5.2F, 4.6F}, {0.0F, 5.6F, 6.0F}};
        for (int side = 0; side < 2; side++) {
            boolean left = side == 1;
            for (int pair = 0; pair < PAIRS.length; pair++) {
                float wide = 160 - pair * 48;
                Keys upper = new Keys().rest(0).at(0.25F, 12, 0, wide).at(1.2F, -10, 0, wide - 30);
                Keys lower = new Keys().rest(0).at(0.25F, 0, 0, 5).at(1.2F, -20, 0, 20);
                // Folded in over the wound: the upper hands to the face, the others to the chest.
                if (pair == 0) {
                    upper.at(2.0F, -72, 0, -18).at(4.2F, -70, 0, -20);
                    lower.at(2.0F, -64, 0, -22).at(4.2F, -66, 0, -22);
                } else {
                    upper.at(2.0F, -56 + pair * 10, 0, -24 + pair * 6).at(4.2F, -54 + pair * 10, 0, -24 + pair * 6);
                    lower.at(2.0F, -58, 0, -14).at(4.2F, -60, 0, -14);
                }
                float drop = dropped[side][pair];
                if (drop > 0.0F) {
                    upper.at(drop - 0.3F, -30, 0, 30 + pair * 4).at(drop, 12, 0, 10).at(drop + 0.3F, 6, 0, 16).at(9.6F, 8, 0, 12);
                    lower.at(drop - 0.3F, -40, 0, -10).at(drop, -6, 0, -8).at(9.6F, -8, 0, -8);
                } else {
                    // Held up to the eye, and then that one is let fall too.
                    upper.at(5.6F, -30, 0, 120).at(6.6F, -8, 0, 176).at(9.2F, -6, 0, 178).at(9.6F, 10, 0, 14);
                    lower.at(5.6F, -30, 0, 30).at(6.6F, 0, 0, 4).at(9.2F, -2, 0, 6).at(9.6F, -6, 0, -8);
                }
                // And all of them opened, slowly, to what is above.
                upper.at(11.6F + pair * 0.25F, 6, 0, 150 - pair * 40).at(14.0F, 10, 0, 160 - pair * 40).at(16.5F, 14, 0, 166 - pair * 40);
                lower.at(11.6F + pair * 0.25F, -4, 0, 8).at(16.5F, 0, 0, 4);
                arm(last, left, "arm_" + PAIRS[pair], upper);
                arm(last, left, "forearm_" + PAIRS[pair], lower);
            }
        }
        LAST_LIGHT = last.build();
    }

    @Nullable
    public static AnimationDefinition forAction(GoddessAction action) {
        return ACTIONS.get(action);
    }

    enum Target {
        ROTATION, POSITION, SCALE
    }

    private static final class Anim {
        private final AnimationDefinition.Builder builder;

        Anim(float seconds) {
            this.builder = AnimationDefinition.Builder.withLength(seconds);
        }

        Anim(GoddessAction action) {
            this(action.seconds());
        }

        Anim loop() {
            this.builder.looping();
            return this;
        }

        /** Smooth rotation, in degrees added to the rest pose. */
        Anim rot(String part, float... keys) {
            return this.add(part, Target.ROTATION, AnimationChannel.Interpolations.CATMULLROM, false, keys);
        }

        /** Linear rotation: only the death animation still moves like a cut puppet. */
        Anim snap(String part, float... keys) {
            return this.add(part, Target.ROTATION, AnimationChannel.Interpolations.LINEAR, false, keys);
        }

        Anim snap(String part, Target target, float... keys) {
            return this.add(part, target, AnimationChannel.Interpolations.LINEAR, false, keys);
        }

        /** Same relative motion on both sides; values are written for the right side and mirrored for the left. */
        Anim rotBoth(String part, float... keys) {
            this.add(part + "_r", Target.ROTATION, AnimationChannel.Interpolations.CATMULLROM, false, keys);
            return this.add(part + "_l", Target.ROTATION, AnimationChannel.Interpolations.CATMULLROM, true, keys);
        }

        /** Absolute pose of a right arm joint, e.g. {@code "arm_top"}. */
        Anim right(String part, float... keys) {
            return this.pose(part, false, 0.0F, 0.0F, 0.0F, keys);
        }

        /** Absolute pose of a left arm joint, written as if it were the right one. */
        Anim left(String part, float... keys) {
            return this.pose(part, true, 0.0F, 0.0F, 0.0F, keys);
        }

        Anim both(String part, float... keys) {
            return this.right(part, keys).left(part, keys);
        }

        /**
         * One absolute pose for all three right joints of a kind ({@code "arm"} or {@code "forearm"}):
         * each pair starts {@code delay} seconds after the one above it, and the pairs are spread
         * apart by {@code spreadX} and {@code spreadZ} degrees so they open like a fan.
         */
        Anim fanRight(String joint, float delay, float spreadX, float spreadZ, float... keys) {
            return this.fan(joint, false, delay, spreadX, spreadZ, keys);
        }

        Anim fanLeft(String joint, float delay, float spreadX, float spreadZ, float... keys) {
            return this.fan(joint, true, delay, spreadX, spreadZ, keys);
        }

        Anim fanBoth(String joint, float delay, float spreadX, float spreadZ, float... keys) {
            return this.fan(joint, false, delay, spreadX, spreadZ, keys).fan(joint, true, delay, spreadX, spreadZ, keys);
        }

        private Anim fan(String joint, boolean left, float delay, float spreadX, float spreadZ, float... keys) {
            for (int i = 0; i < PAIRS.length; i++) {
                this.pose(joint + "_" + PAIRS[i], left, i * delay, (i - 1) * spreadX, (1 - i) * spreadZ, keys);
            }
            return this;
        }

        private Anim pose(String part, boolean left, float shift, float addX, float addZ, float... keys) {
            float[] rest = GoddessModelLayer.REST_DEGREES.get(part);
            if (rest == null) {
                throw new IllegalArgumentException("No rest pose known for " + part);
            }
            float[] offsets = keys.clone();
            int count = keys.length / 4;
            for (int i = 0; i < count; i++) {
                // The first and last keys stay put so every pair leaves and returns to rest together.
                if (i > 0 && i < count - 1) {
                    offsets[i * 4] += shift;
                }
                boolean toRest = Float.isNaN(keys[i * 4 + 1]);
                offsets[i * 4 + 1] = toRest ? 0.0F : keys[i * 4 + 1] + addX - rest[0];
                offsets[i * 4 + 2] = toRest ? 0.0F : keys[i * 4 + 2] - rest[1];
                offsets[i * 4 + 3] = toRest ? 0.0F : keys[i * 4 + 3] + addZ - rest[2];
            }
            return this.add(part + (left ? "_l" : "_r"), Target.ROTATION, AnimationChannel.Interpolations.CATMULLROM, left,
                    offsets);
        }

        /** Position in model pixels, +y up. */
        Anim pos(String part, float... keys) {
            return this.add(part, Target.POSITION, AnimationChannel.Interpolations.CATMULLROM, false, keys);
        }

        Anim scale(String part, float... keys) {
            return this.add(part, Target.SCALE, AnimationChannel.Interpolations.CATMULLROM, false, keys);
        }

        private Anim add(String part, Target target, AnimationChannel.Interpolation interpolation, boolean mirror,
                         float... keys) {
            if (keys.length % 4 != 0) {
                throw new IllegalArgumentException("Keyframes for " + part + " must be time, x, y, z");
            }
            Keyframe[] frames = new Keyframe[keys.length / 4];
            float side = mirror ? -1.0F : 1.0F;
            for (int i = 0; i < frames.length; i++) {
                float x = keys[i * 4 + 1];
                float y = keys[i * 4 + 2];
                float z = keys[i * 4 + 3];
                frames[i] = new Keyframe(keys[i * 4], switch (target) {
                    case ROTATION -> KeyframeAnimations.degreeVec(x, y * side, z * side);
                    case POSITION -> KeyframeAnimations.posVec(x, y, z);
                    case SCALE -> KeyframeAnimations.scaleVec(x, y, z);
                }, interpolation);
            }
            AnimationChannel.Target channelTarget = switch (target) {
                case ROTATION -> AnimationChannel.Targets.ROTATION;
                case POSITION -> AnimationChannel.Targets.POSITION;
                case SCALE -> AnimationChannel.Targets.SCALE;
            };
            this.builder.addAnimation(part, new AnimationChannel(channelTarget, frames));
            return this;
        }

        AnimationDefinition build() {
            return this.builder.build();
        }
    }

    private GoddessAnimations() {
    }
}
