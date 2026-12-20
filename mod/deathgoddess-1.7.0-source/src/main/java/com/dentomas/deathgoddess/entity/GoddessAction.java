package com.dentomas.deathgoddess.entity;

import java.util.Locale;

/**
 * Everything the Goddess can be doing. The duration is in ticks and is also the length of the
 * matching keyframe animation, which is built from it in GoddessAnimations.
 */
public enum GoddessAction {
    NONE(0),
    SPAWN(70),
    PHASE(70),
    SWEEP(34),
    EYES(40),
    GAZE(60),
    STRINGS(38),
    VEIL_STEP(30),
    GRAVE_BLOOM(46),
    SEVERANCE(50),
    DEATH_KNELL(70),
    BLACK_RAIN(72),
    CROSS(52),
    MARK(56),
    LATTICE(66),
    CRESCENTS(44),
    SOUL_LANCES(58),
    DANSE_MACABRE(84),
    REQUIEM(84),
    // Third phase. Appended so the ordinals of the older actions, which are what gets synced, stay put.
    FINAL_ACT(90),
    HOIST(54),
    CURTAIN_CALL(110),
    GRASP_OF_THE_DEAD(130),
    FALLING_SKY(200),
    /** The shove that answers a few blows landed on her in the second phase. */
    REPEL(20),
    // Fourth phase. The unveiling is a cinematic: the whole stage holds still for it.
    UNVEILING(240),
    MIDNIGHT(150),
    UNBLINKING(170),
    LAST_BREATH(160),
    // Fifth phase, and its two ultimate attacks.
    APOTHEOSIS(110),
    ETERNITY(250),
    THOUSAND_DEATHS(280),
    // The phase before the last, between the unveiling and the apotheosis: the sky is torn and something looks in.
    // Appended, like the rest, so that the ordinals already synced stay put.
    SUNDERING(280),
    STRIKE_OF_LIFE_AND_DEATH(340),
    PUNISHMENT_OF_THE_FIVE(420),
    GAZE_OF_THE_BEYOND(380);

    public static final GoddessAction[] VALUES = values();

    public final int duration;

    GoddessAction(int duration) {
        this.duration = duration;
    }

    public float seconds() {
        return this.duration / 20.0F;
    }

    public String id() {
        return this.name().toLowerCase(Locale.ROOT);
    }

    public static GoddessAction byId(int id) {
        return id >= 0 && id < VALUES.length ? VALUES[id] : NONE;
    }

    public static GoddessAction byName(String name) {
        for (GoddessAction action : VALUES) {
            if (action.id().equals(name.toLowerCase(Locale.ROOT))) {
                return action;
            }
        }
        return NONE;
    }
}
