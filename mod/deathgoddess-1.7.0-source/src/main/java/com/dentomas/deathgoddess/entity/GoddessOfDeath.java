package com.dentomas.deathgoddess.entity;

import com.dentomas.deathgoddess.GoddessConfig;
import com.dentomas.deathgoddess.registry.ModSounds;
import com.dentomas.deathgoddess.world.StageGate;
import com.mojang.math.Vector3f;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The boss. Her fight is a small state machine: one action at a time, each with a fixed length that
 * matches a keyframe animation on the client, and effects that land on specific ticks of it.
 *
 * <p>Every attack gives at least a second of warning before it can hurt: ground magic is drawn as a
 * {@link DeathSigil} first, thrown magic is slow or hangs in the air before it flies.
 */
public class GoddessOfDeath extends Monster {
    public static final int DEATH_TICKS = 100;
    /** The tick of the unveiling on which the veil comes off, and the one on which the stage is let go again. */
    public static final int UNVEIL_TEAR = 120;
    public static final int UNVEIL_RELEASE = 216;
    private static final int UNVEIL_BURST = 220;
    private static final int APOTHEOSIS_BURST = 56;
    /**
        * A death in the fifth phase is a cinematic: this long in all, with the blow landing on the tick
        * given. What is left after it is exactly the collapse every other death of hers plays.
        */
    public static final int FINALE_KILL = 240;
    /** How long her end in the last phase takes once the blow has landed: she does not simply fall, see {@link #collapseLength}. */
    public static final int LAST_LIGHT_TICKS = 330;
    public static final int FINALE_TICKS = FINALE_KILL + LAST_LIGHT_TICKS;
    private static final int ETERNITY_DESCEND = 206;

    /** The sundering: the ticks on which the sky tears, the totems burn, her fingers snap, and the stage is let go. */
    public static final int SUNDER_TEAR = 60;
    public static final int SUNDER_TOTEMS = 112;
    public static final int SUNDER_SNAP = 170;
    public static final int SUNDER_RELEASE = 246;
    private static final int SUNDER_BURST = 250;
    /** The Strike of Life and Death: the first blow, the beat between blows, how many, and the warning each gets. */
    public static final int STRIKE_FIRST = 84;
    public static final int STRIKE_BEAT = 14;
    public static final int STRIKE_COUNT = 14;
    private static final int STRIKE_LEAD = 26;
    public static final int STRIKE_FINALE = 304;
    private static final int STRIKE_DESCEND = 316;
    /** The hands strike within this of where she cast it: a field sixty blocks across. */
    public static final double STRIKE_FIELD = 30.0D;
    /** The Punishment of the Five: between these ticks she is not herself but the size of the sky. */
    public static final int GIANT_FROM = 44;
    public static final int GIANT_UNTIL = 386;
    private static final int FIVE_VANISH = 30;
    private static final int FIVE_RETURN = 394;
    /** How far behind the middle of the field she rises, and how many times her own size. */
    public static final double GIANT_DISTANCE = 30.0D;
    public static final float GIANT_SCALE = 9.0F;
    public static final int FIVE_FIRST_BLOW = 126;
    public static final int FIVE_BLOW_EVERY = 20;
    public static final int FIVE_RAKE = 244;
    public static final int SHARD_TORN = 262;
    public static final int SHARD_HELD = 296;
    public static final int SHARD_THROWN = 330;
    public static final int SHARD_LANDS = 362;
    /** The piece of sky she drops flattens everything within this of the middle of the field. */
    public static final float SHARD_RADIUS = 24.0F;
    /** The Gaze of the Beyond. */
    private static final int BEYOND_BEAMS_END = 256;
    private static final int BEYOND_TEAR = 268;
    private static final int BEYOND_DESCEND = 344;
    /** Everything within this of her is held still while a cinematic of hers plays. */
    private static final double HOLD_RANGE = 72.0D;
    /** Every Goddess that is holding her stage still at the moment; server side only. */
    private static final Set<GoddessOfDeath> HOLDING = Collections.newSetFromMap(new WeakHashMap<>());

    private static final int SWEEP_HIT = 20;
    private static final int SWEEP_BACKSWING = 27;
    public static final int GAZE_RELEASE = 40;
    private static final int STRINGS_PULL = 20;
    private static final int VEIL_STEP_JUMP = 14;
    private static final int PHASE_BURST = 30;
    private static final int REPEL_HIT = 6;
    private static final double REPEL_REACH = 6.0D;
    /** Blows landed further apart than this are not counted together. */
    private static final int REPEL_MEMORY = 120;
    private static final int FINAL_ACT_BURST = 40;
    /** Fraction of her health at which the hand above stops pretending and the third phase begins. */
    private static final float FINAL_ACT_HEALTH = 0.25F;
    private static final int CURTAIN_STRIPS = 11;
    private static final int GRASP_SPLIT = 12;
    private static final int GRASP_WARMUP = 30;
    /** How high she rises while the sky falls, and how far above the ground it parts. */
    private static final double SKY_HEIGHT = 9.0D;
    public static final double SKY_CEILING = 46.0D;
    private static final int SKY_FIRST_METEOR = 50;
    private static final int SKY_LAST_METEOR = 168;
    private static final int SKY_DESCEND = 176;
    /** While she hangs in the gap she glides over the field between these ticks. */
    private static final int SKY_SWEEP_FROM = 34;
    private static final int SKY_SWEEP_UNTIL = 164;
    private static final int METEOR_FLIGHT = 34;
    /** How many of her last attacks she will not repeat. */
    private static final int MEMORY = 4;
    /**
     * In the third phase her whole performance runs a sixth faster: one tick in so many counts double
     * on the clock of her actions, and tells, thrown magic, animations and cast sounds keep step with it.
     */
    private static final int HASTE_EVERY = 6;
    public static final float HASTE = (HASTE_EVERY + 1.0F) / HASTE_EVERY;
    /** Blocks a tick at which she circles her mark while she casts, from the second phase on. */
    private static final double DRIFT_SPEED = 0.19D;

    private static final UUID RAGE_SPEED_ID =
            UUID.nameUUIDFromBytes("deathgoddess:rage_speed".getBytes(StandardCharsets.UTF_8));
    private static final UUID FINAL_SPEED_ID =
            UUID.nameUUIDFromBytes("deathgoddess:final_act_speed".getBytes(StandardCharsets.UTF_8));
    private static final DustParticleOptions CRIMSON = new DustParticleOptions(new Vector3f(0.44F, 0.05F, 0.12F), 1.3F);
    private static final DustParticleOptions THREAD = new DustParticleOptions(new Vector3f(0.05F, 0.03F, 0.04F), 0.6F);
    private static final DustParticleOptions TOTEM_FIRE = new DustParticleOptions(new Vector3f(1.0F, 0.08F, 0.05F), 1.25F);
    private static final DustParticleOptions TOTEM_CINDER = new DustParticleOptions(new Vector3f(0.45F, 0.02F, 0.04F), 0.8F);

    private static final EntityDataAccessor<Integer> ACTION =
            SynchedEntityData.defineId(GoddessOfDeath.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> ENRAGED =
            SynchedEntityData.defineId(GoddessOfDeath.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> FINAL_ACT =
            SynchedEntityData.defineId(GoddessOfDeath.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> UNVEILED =
            SynchedEntityData.defineId(GoddessOfDeath.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> ETERNAL =
            SynchedEntityData.defineId(GoddessOfDeath.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> SUNDERED =
            SynchedEntityData.defineId(GoddessOfDeath.class, EntityDataSerializers.BOOLEAN);
    /** The id of her boss bar, so that a client can tell which bar on its screen is hers. */
    private static final EntityDataAccessor<Optional<UUID>> BAR_ID =
            SynchedEntityData.defineId(GoddessOfDeath.class, EntityDataSerializers.OPTIONAL_UUID);
    /** Who is in the cinematic of her death: {@code Finisher}, {@code Others} and the {@code Bearing} they come from. */
    private static final EntityDataAccessor<CompoundTag> FINALE =
            SynchedEntityData.defineId(GoddessOfDeath.class, EntityDataSerializers.COMPOUND_TAG);

    public final AnimationState idleAnim = new AnimationState();
    public final AnimationState deathAnim = new AnimationState();
    /** One per action, indexed by ordinal. */
    public final AnimationState[] actionAnims = new AnimationState[GoddessAction.VALUES.length];

    /** Runs on both sides; replaces deathTime so the renderer does not tint or topple her. */
    public int dyingTicks;
    /** Client-side tick counter of the current action, for particles. */
    private int clientActionTicks;
    /** Client-side: ticks since the third phase began, for the parts of her that only show then. */
    public int finalActTicks;
    /** Client-side: the same for the fourth, the fifth and the last phase. */
    public int unveiledTicks;
    public int sunderedTicks;
    public int eternalTicks;

    private final ServerBossEvent bossEvent = (ServerBossEvent) new ServerBossEvent(this.getDisplayName(),
            BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.NOTCHED_10).setDarkenScreen(true);
    private final int[] actionCooldowns = new int[GoddessAction.VALUES.length];
    private final ArrayDeque<GoddessAction> recent = new ArrayDeque<>();
    private int actionTicks;
    private int cooldown = 30;
    private float castYaw;
    /** Whom the current action was begun at. */
    @Nullable
    private LivingEntity lead;
    /** Everyone the current action is pressed on: the lead, and from the second phase others beside. */
    private final List<LivingEntity> prey = new ArrayList<>();
    /** Set while one cast of an action is being aimed at one of the prey in particular. */
    @Nullable
    private LivingEntity aim;
    /** The tick on which she last began an action at each player, so that she can turn to the others. */
    private final Map<UUID, Integer> lastLed = new HashMap<>();
    /** The tick on which each player was last among those she pressed, so that the places beside the lead go round. */
    private final Map<UUID, Integer> lastPressed = new HashMap<>();
    /** The action she is really about to perform while she winds up for another, and when she breaks off. */
    @Nullable
    private GoddessAction feint;
    private int feintAt;
    /** An action that goes ahead of the usual choice. */
    @Nullable
    private GoddessAction encore;
    private Vec3 skyBase = Vec3.ZERO;
    /** The two hands of the Strike of Life and Death, the gazes of the Gaze of the Beyond, and where the Five are aimed. */
    private final SkyHand[] skyHands = new SkyHand[2];
    private final List<EyeBeam> eyeBeams = new ArrayList<>();
    private Vec3 fiveCenter = Vec3.ZERO;
    /** Whose totems are burning, and how many each had; never saved. */
    private final Map<UUID, Integer> burning = new HashMap<>();
    /** Where she stood when the action began, for magic that must stay centred while she moves on. */
    private Vec3 castPos = Vec3.ZERO;
    /** Which way round she is circling (1 or -1), how far out, and how far she has eased into the glide. */
    private int strafe = 1;
    private double driftRange = 11.0D;
    private float glide;
    /** The marks of the hoist in progress, so their threads can be drawn; never saved. */
    private final List<DeathSigil> hoistSigils = new ArrayList<>();
    /** What each player has taken off her, to choose who strikes the last blow in the cinematic of her death. */
    private final Map<UUID, Float> damageBy = new HashMap<>();
    /** The loot of a death in the fifth phase is not dropped until its cinematic is over. */
    @Nullable
    private DamageSource heldLoot;
    private boolean lootHeld;
    private boolean lootDue;

    public GoddessOfDeath(EntityType<? extends GoddessOfDeath> type, Level level) {
        super(type, level);
        for (int i = 0; i < this.actionAnims.length; i++) {
            this.actionAnims[i] = new AnimationState();
        }
        this.xpReward = 800;
        this.maxUpStep = 1.25F;
        this.setPersistenceRequired();
        if (!level.isClientSide) {
            this.applyConfig();
            this.entityData.set(BAR_ID, Optional.of(this.bossEvent.getId()));
        }
}

    /** The registered attributes are only defaults; the config has the last word on how tough she is. */
    private void applyConfig() {
        this.setBase(Attributes.MAX_HEALTH, GoddessConfig.MAX_HEALTH.get());
        this.setBase(Attributes.ARMOR, GoddessConfig.ARMOR.get());
        this.setBase(Attributes.ARMOR_TOUGHNESS, GoddessConfig.ARMOR_TOUGHNESS.get());
        this.setHealth(this.getMaxHealth());
    }

    private void setBase(Attribute attribute, double value) {
        AttributeInstance instance = this.getAttribute(attribute);
        if (instance != null) {
            instance.setBaseValue(value);
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 900.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.28D)
                .add(Attributes.ATTACK_DAMAGE, 11.0D)
                .add(Attributes.ARMOR, 12.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 6.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.FOLLOW_RANGE, 48.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(ACTION, 0);
        this.entityData.define(ENRAGED, false);
        this.entityData.define(FINAL_ACT, false);
        this.entityData.define(UNVEILED, false);
        this.entityData.define(ETERNAL, false);
        this.entityData.define(SUNDERED, false);
        this.entityData.define(BAR_ID, Optional.empty());
        this.entityData.define(FINALE, new CompoundTag());
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new ApproachGoal(this));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 16.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        // No line-of-sight requirement: the eyes are always watching.
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    public GoddessAction getAction() {
        return GoddessAction.byId(this.entityData.get(ACTION));
    }

    public boolean isEnraged() {
        return this.entityData.get(ENRAGED);
    }

    /** Third phase: whatever holds her threads has pulled them taut and plays her itself. */
    public boolean isFinalAct() {
        return this.entityData.get(FINAL_ACT);
    }

    /** Fourth phase: the veil is off, and what was behind it is looking. */
    public boolean isUnveiled() {
        return this.entityData.get(UNVEILED);
    }

    /** Fifth phase, the one before the last: she has torn the sky open, and what is beyond it is looking in. */
    public boolean isSundered() {
        return this.entityData.get(SUNDERED);
    }

    /** Sixth and last phase. */
    public boolean isEternal() {
        return this.entityData.get(ETERNAL);
    }

    /** 1 to 6. */
    public int phase() {
        return this.isEternal() ? 6 : this.isSundered() ? 5 : this.isUnveiled() ? 4 : this.isFinalAct() ? 3
                : this.isEnraged() ? 2 : 1;
    }

    /** True while she is the giant of the Punishment of the Five; the same on both sides, each by its own clock. */
    public boolean isGiant() {
        if (this.getAction() != GoddessAction.PUNISHMENT_OF_THE_FIVE) {
            return false;
        }
        int tick = this.level.isClientSide ? this.clientActionTicks : this.actionTicks;
        return tick >= GIANT_FROM && tick < GIANT_UNTIL;
    }

    public Optional<UUID> barId() {
        return this.entityData.get(BAR_ID);
    }

    /** The cast of the cinematic of her death; empty until she dies in the fifth phase. */
    public CompoundTag finale() {
        return this.entityData.get(FINALE);
    }

    /** True while her death is still the cinematic of the fifth phase and not yet the collapse. */
    public boolean inFinale() {
        return this.isEternal() && this.dyingTicks > 0 && this.dyingTicks < FINALE_KILL;
    }

    /** Client-side: the way she is turned once the server's last word on it has been played out. */
    public float settledYaw() {
        return this.lerpSteps > 0 ? (float) this.lerpYRot : this.getYRot();
    }

    /** Alive, or still on her feet in the cinematic of her death. */
    public boolean isPerforming() {
        return this.isAlive() || this.inFinale();
    }

    /** How long she has been collapsing: her death, less the cinematic that goes before it in the last phase. */
    public int collapseTicks() {
        return this.isEternal() ? Math.max(0, this.dyingTicks - FINALE_KILL) : this.dyingTicks;
    }

    /** How long the collapse takes in all: in the last phase it is not a fall but a long going out. */
    public int collapseLength() {
        return this.isEternal() ? LAST_LIGHT_TICKS : DEATH_TICKS;
    }

    /** Client-side: plays the animation of an action without her doing it, for the cinematic of her death. */
    public void perform(GoddessAction action) {
        this.stopActionAnimations();
        if (action != GoddessAction.NONE) {
            this.actionAnims[action.ordinal()].start(this.tickCount);
        }
    }

    /** Client-side: how many ticks the current action has been running. */
    public int clientActionTicks() {
        return this.clientActionTicks;
    }

    /** How fast the animation of an action has to be played to end with it: faster in the third phase. */
    public float animationSpeed(GoddessAction action) {
        return this.hastened(action) ? HASTE : 1.0F;
    }

    // ------------------------------------------------------------------ fight

    private int meleeHits;
    private int meleeLimit;
    private int lastMeleeHit;

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
        for (int i = 0; i < this.actionCooldowns.length; i++) {
            if (this.actionCooldowns[i] > 0) {
                this.actionCooldowns[i]--;
            }
        }
        if (this.tickCount % 5 == 0) {
            // Nothing lives where she passes.
            DeathMagic.blightDisc(this.level, this, this.position(), 2.6D);
            DeathMagic.reapNear(this, 2.5D);
        }

        GoddessAction action = this.getAction();
        LivingEntity target = this.getTarget();
        if (target == null && this.tickCount % 20 == 0 && this.getHealth() < this.getMaxHealth()
                && this.tickCount - this.getLastHurtByMobTimestamp() > 300) {
            // Left alone, she mends: a fight abandoned is a fight started over.
            this.heal(this.getMaxHealth() * 0.01F);
        }
        if (action != GoddessAction.NONE) {
            if (this.lead != null && this.lead.isAlive() && this.lead.level == this.level) {
                // Whoever the action was begun at stays its mark, whoever has her attention by now.
                target = this.lead;
            }
            this.getNavigation().stop();
            if (target != null && action != GoddessAction.SPAWN && action != GoddessAction.PHASE
                    && action != GoddessAction.FINAL_ACT && action != GoddessAction.DANSE_MACABRE
                    && action != GoddessAction.UNVEILING && action != GoddessAction.APOTHEOSIS
                    && action != GoddessAction.MIDNIGHT && action != GoddessAction.THOUSAND_DEATHS
                    && action != GoddessAction.SUNDERING && action != GoddessAction.PUNISHMENT_OF_THE_FIVE) {
this.getLookControl().setLookAt(target, 30.0F, 30.0F);
            }
            if (target != null && this.drifts(action)) {
                this.drift(target, action != GoddessAction.DANSE_MACABRE);
            } else {
                this.glide = 0.0F;
            }
            int steps = this.hastened(action) && this.tickCount % HASTE_EVERY == 0 ? 2 : 1;
            for (int step = 0; step < steps; step++) {
                this.actionTicks++;
                if (this.feint != null && this.actionTicks >= this.feintAt) {
                    this.breakOff(action);
                    return;
                }
                this.tickAction(action, this.actionTicks, target);
                if (this.actionTicks >= action.duration) {
                    this.endAction();
                    return;
                }
            }
            return;
        }

        if (!this.isEnraged() && this.getHealth() <= this.getMaxHealth() * 0.5F) {
            this.startAction(GoddessAction.PHASE);
            return;
        }
        if (this.isEnraged() && !this.isFinalAct() && this.getHealth() <= this.getMaxHealth() * FINAL_ACT_HEALTH) {
            this.startAction(GoddessAction.FINAL_ACT);
            return;
        }
                if (this.isFinalAct() && !this.isUnveiled()
                && this.getHealth() <= this.getMaxHealth() * GoddessConfig.PHASE_4_HEALTH.get().floatValue()) {
            this.startAction(GoddessAction.UNVEILING);
            return;
        }
        if (this.isUnveiled() && !this.isSundered()
                && this.getHealth() <= this.getMaxHealth() * GoddessConfig.SUNDERED_HEALTH.get().floatValue()) {
            this.startAction(GoddessAction.SUNDERING);
            return;
        }
        if (this.isSundered() && !this.isEternal()
                && this.getHealth() <= this.getMaxHealth() * GoddessConfig.PHASE_5_HEALTH.get().floatValue()) {
            this.startAction(GoddessAction.APOTHEOSIS);
            return;
        }
if (this.cooldown > 0) {
            this.cooldown--;
            // She does not stop for the breath between two attacks either.
            if (target != null && target.isAlive() && this.isEnraged() && this.hasLineOfSight(target)
                    && this.distanceToSqr(target) < 16.0D * 16.0D) {
                this.drift(target, true);
            } else {
                this.glide = 0.0F;
            }
        } else if (target != null && target.isAlive()) {
            this.chooseAction(target);
        }
    }

    private void startAction(GoddessAction action) {
        this.feint = null;
        this.setNoGravity(false);
        this.actionTicks = 0;
        this.castYaw = this.aimYaw();
        this.castPos = this.position();
        if (this.random.nextInt(3) == 0) {
            this.strafe = -this.strafe;
        }
        this.driftRange = 8.0D + this.random.nextDouble() * 5.0D;
        this.entityData.set(ACTION, action.ordinal());
        // Played faster by as much as the action runs faster, so that every cue in the sound still lands.
        float haste = this.hastened(action) ? HASTE : 1.0F;
        switch (action) {
            case SPAWN -> this.playSound(ModSounds.SPAWN.get(), 3.0F, 1.0F);
            case PHASE -> this.playSound(ModSounds.PHASE.get(), 4.0F, 1.0F);
            case FINAL_ACT -> this.playSound(ModSounds.FINAL_ACT.get(), 5.0F, 1.0F);
            case HOIST -> this.playSound(ModSounds.THREADS_DESCEND.get(), 3.0F, haste);
            case CURTAIN_CALL -> this.playSound(ModSounds.CURTAIN_CALL.get(), 5.0F, haste);
            case GRASP_OF_THE_DEAD -> this.playSound(ModSounds.CAST_SIGIL.get(), 4.0F, 0.6F * haste);
            case FALLING_SKY -> this.playSound(ModSounds.SKY_PART.get(), 6.0F, haste);
            case GAZE -> this.playSound(ModSounds.GAZE_CHARGE.get(), 3.0F, haste);
            case VEIL_STEP -> this.playSound(ModSounds.VEIL_STEP.get(), 1.5F, haste);
            case GRAVE_BLOOM, CROSS, MARK, LATTICE, BLACK_RAIN -> this.playSound(ModSounds.CAST_SIGIL.get(), 2.5F, haste);
            case DEATH_KNELL -> this.playSound(ModSounds.CAST_SIGIL.get(), 2.5F, 0.75F * haste);
            case SEVERANCE, CRESCENTS -> this.playSound(ModSounds.CAST_BLADE.get(), 2.5F, haste);
            case DANSE_MACABRE -> this.playSound(ModSounds.DANSE.get(), 3.0F, haste);
            case REQUIEM -> this.playSound(ModSounds.REQUIEM_CHARGE.get(), 5.0F, haste);
            case UNVEILING -> this.playSound(ModSounds.PHASE.get(), 5.0F, 0.6F);
            case APOTHEOSIS -> this.playSound(ModSounds.FINAL_ACT.get(), 6.0F, 0.8F);
            case MIDNIGHT -> this.playSound(ModSounds.KNELL.get(), 5.0F, 0.6F * haste);
            case UNBLINKING -> this.playSound(ModSounds.GAZE_CHARGE.get(), 4.0F, 0.8F * haste);
            case LAST_BREATH -> this.playSound(ModSounds.REQUIEM_CHARGE.get(), 5.0F, 1.1F * haste);
            case ETERNITY -> this.playSound(ModSounds.SKY_PART.get(), 6.0F, 0.85F * haste);
            case THOUSAND_DEATHS -> this.playSound(ModSounds.DANSE.get(), 5.0F, 0.8F * haste);
            case SUNDERING -> this.playSound(ModSounds.FINAL_ACT.get(), 6.0F, 0.6F);
            case STRIKE_OF_LIFE_AND_DEATH -> this.playSound(ModSounds.SKY_HANDS.get(), 8.0F, haste);
            case PUNISHMENT_OF_THE_FIVE -> this.playSound(ModSounds.VEIL_STEP.get(), 4.0F, 0.6F * haste);
            case GAZE_OF_THE_BEYOND -> this.playSound(ModSounds.GAZE_CHARGE.get(), 6.0F, 0.6F * haste);
            default -> {
            }
        }
    }

    // ---- tempo and movement

    /** True for everything she does in the third phase except the changes of phase themselves. */
    private boolean hastened(GoddessAction action) {
        return this.isFinalAct() && action != GoddessAction.NONE && action != GoddessAction.SPAWN
                && action != GoddessAction.PHASE && action != GoddessAction.FINAL_ACT
                && action != GoddessAction.UNVEILING && action != GoddessAction.APOTHEOSIS
                && action != GoddessAction.SUNDERING;
    }

    /** So many ticks of an action, in ticks of the world: fewer in the third phase and after, when her clock runs fast. */
    private int pace(int ticks) {
        return this.isFinalAct() ? Math.max(1, Math.round(ticks / HASTE)) : ticks;
    }

    /** A warning of so many ticks: shorter in the third phase with everything else, but never cut to under a second. */
    private int tell(int ticks) {
        return this.isFinalAct() ? Math.max(Math.min(ticks, 20), Math.round(ticks / HASTE)) : ticks;
    }

    /** The speed of thrown magic, which quickens with her in the third phase. */
    private float swift(float speed) {
        return this.isFinalAct() ? speed * HASTE : speed;
    }

    /** The actions she casts on the move, and the part of the others for which she is not rooted to the spot. */
    private boolean drifts(GoddessAction action) {
        if (!this.isEnraged()) {
            return false;
        }
        return switch (action) {
            case NONE, SPAWN, PHASE, FINAL_ACT, SWEEP, VEIL_STEP, UNVEILING, APOTHEOSIS, SUNDERING -> false;
            // Under the eye she conducts from where she hangs, or is not there at all.
            case STRIKE_OF_LIFE_AND_DEATH, PUNISHMENT_OF_THE_FIVE, GAZE_OF_THE_BEYOND -> false;
            // The clock, the breath and the dance are all counted from where she stands; from the sky she rules, she does not wander.
            case MIDNIGHT, LAST_BREATH, ETERNITY, THOUSAND_DEATHS -> false;
// The halo has to hold still to see; once it has struck she is free again.
            case GAZE -> this.actionTicks > GAZE_RELEASE;
            // Bowed over the cracks until they split, then she draws the dead up after her as she goes.
            case GRASP_OF_THE_DEAD -> this.actionTicks > GRASP_SPLIT + GRASP_WARMUP;
            // Hung in the gap, she sweeps over the field while the stones fall.
            case FALLING_SKY -> this.actionTicks >= SKY_SWEEP_FROM && this.actionTicks < SKY_SWEEP_UNTIL;
            default -> true;
        };
    }

    /**
     * From the second phase on she does not stand still to cast: she circles whoever the action was
     * begun at, a little nearer or farther with each action, and turns back from walls and drops.
     */
    private void drift(LivingEntity target, boolean face) {
        Vec3 to = target.position().subtract(this.position()).multiply(1.0D, 0.0D, 1.0D);
        double dist = to.length();
        if (dist < 0.5D) {
            return;
        }
        Vec3 toward = to.scale(1.0D / dist);
        if (this.horizontalCollision) {
            this.strafe = -this.strafe;
        }
        // Along the circle, and gently back onto it when her mark has stepped in or out.
        double radial = Mth.clamp((dist - this.driftRange) * 0.2D, -0.7D, 0.7D);
        Vec3 heading = new Vec3(-toward.z, 0.0D, toward.x).scale(this.strafe).add(toward.scale(radial)).normalize();
        if (!this.hasFooting(heading)) {
            this.strafe = -this.strafe;
            heading = new Vec3(-toward.z, 0.0D, toward.x).scale(this.strafe);
            if (!this.hasFooting(heading)) {
                this.glide = 0.0F;
                return;
            }
        }
        this.glide = Math.min(1.0F, this.glide + 0.125F);
        Vec3 step = heading.scale(DRIFT_SPEED * this.glide);
        this.setDeltaMovement(step.x, this.getDeltaMovement().y, step.z);
        if (face) {
            // She moves sideways: her body stays turned to her mark, not to where she is going.
            this.setYRot(Mth.approachDegrees(this.getYRot(), (float) (Mth.atan2(-to.x, to.z) * Mth.RAD_TO_DEG), 20.0F));
            this.yBodyRot = this.getYRot();
        }
    }

    /** Ground within a few blocks below the spot two blocks ahead, and nothing there that would burn or drown her. */
    private boolean hasFooting(Vec3 heading) {
        // Hung in the sky she is measured from the ground she left, where she will be let down again.
        double feet = this.isNoGravity() ? this.skyBase.y : this.getY();
        Vec3 ahead = new Vec3(this.getX() + heading.x * 2.0D, feet, this.getZ() + heading.z * 2.0D);
        Vec3 floor = DeathMagic.ground(this.level, ahead);
        return floor != ahead && feet - floor.y < 3.5D
                && this.level.getFluidState(new BlockPos(ahead.x, floor.y + 0.2D, ahead.z)).isEmpty();
    }

    private void endAction() {
        this.entityData.set(ACTION, GoddessAction.NONE.ordinal());
        this.actionTicks = 0;
        this.setNoGravity(false);
        this.lead = null;
        this.prey.clear();
        // Just long enough to read as a breath between two phrases of the same dance.
        if (this.isFinalAct()) {
            // No breath at all: a puppet does not tire.
            this.cooldown = 1 + this.random.nextInt(6);
        } else {
            this.cooldown = (this.isEnraged() ? 4 : 10) + this.random.nextInt(10);
        }
    }

    private void chooseAction(LivingEntity target) {
        if (this.isFinalAct()) {
            target = this.shiftFocus(target);
        }
        this.choosePrey(target);
        double dist = this.distanceTo(target);
        boolean sees = this.hasLineOfSight(target);
        boolean rage = this.isEnraged();
        Map<GoddessAction, Integer> weights = new EnumMap<>(GoddessAction.class);
        weights.put(GoddessAction.SWEEP, dist < 5.5D ? 6 : 0);
        weights.put(GoddessAction.EYES, sees ? 2 : 0);
        weights.put(GoddessAction.GAZE, dist < 22.0D ? 2 : 0);
        weights.put(GoddessAction.STRINGS, sees && dist > 9.0D && dist < 28.0D ? 2 : 0);
        weights.put(GoddessAction.GRAVE_BLOOM, 3);
        weights.put(GoddessAction.SEVERANCE, dist < 26.0D ? 3 : 0);
        weights.put(GoddessAction.DEATH_KNELL, dist < 20.0D ? 2 : 0);
        weights.put(GoddessAction.BLACK_RAIN, 3);
        weights.put(GoddessAction.CROSS, 3);
        weights.put(GoddessAction.MARK, 3);
        weights.put(GoddessAction.CRESCENTS, sees && dist < 34.0D ? 3 : 0);
        weights.put(GoddessAction.SOUL_LANCES, sees ? 3 : 0);
        // Her answer to a target that runs or hides: step through the veil to casting range behind them.
        weights.put(GoddessAction.VEIL_STEP, dist > 20.0D || !sees ? 9 : rage ? 1 : 0);
        if (rage) {
            weights.put(GoddessAction.LATTICE, 3);
            weights.put(GoddessAction.DANSE_MACABRE, dist < 26.0D ? 2 : 0);
            weights.put(GoddessAction.REQUIEM, dist < 20.0D ? 4 : 0);
        }
        if (this.isFinalAct()) {
            weights.put(GoddessAction.HOIST, 4);
            weights.put(GoddessAction.CURTAIN_CALL, dist < 26.0D ? 4 : 0);
            weights.put(GoddessAction.GRASP_OF_THE_DEAD, 3);
            weights.put(GoddessAction.FALLING_SKY, 4);
        }
        if (this.isUnveiled()) {
            weights.put(GoddessAction.MIDNIGHT, 5);
            weights.put(GoddessAction.UNBLINKING, 5);
            weights.put(GoddessAction.LAST_BREATH, dist < 34.0D ? 5 : 0);
        }
        if (this.isSundered()) {
            // What the torn sky gave her. In the last phase she still has it, but her own two last attacks come first.
            int beyond = this.isEternal() ? 4 : 9;
            weights.put(GoddessAction.STRIKE_OF_LIFE_AND_DEATH, beyond);
            weights.put(GoddessAction.PUNISHMENT_OF_THE_FIVE, beyond);
            weights.put(GoddessAction.GAZE_OF_THE_BEYOND, beyond);
        }
        if (this.isEternal()) {
            weights.put(GoddessAction.ETERNITY, 7);
            weights.put(GoddessAction.THOUSAND_DEATHS, 7);
        }
weights.replaceAll((action, weight) -> this.actionCooldowns[action.ordinal()] > 0 ? 0 : weight);
        GoddessAction picked = pick(weights, this.recent, this.random.nextInt(1 << 16));
        if (this.encore != null) {
            picked = this.encore;
            this.encore = null;
        }
        if (picked == GoddessAction.NONE) {
            return;
        }
        this.recent.addLast(picked);
        if (this.recent.size() > MEMORY) {
            this.recent.removeFirst();
        }
        this.actionCooldowns[picked.ordinal()] = switch (picked) {
            case GAZE -> 240;
            case STRINGS, BLACK_RAIN -> 160;
            case DEATH_KNELL, LATTICE -> 200;
            case DANSE_MACABRE -> 300;
            case REQUIEM -> 500;
            case HOIST -> 140;
            case CURTAIN_CALL -> 360;
            case GRASP_OF_THE_DEAD -> 520;
            case FALLING_SKY -> 640;
            case MIDNIGHT -> 320;
            case UNBLINKING -> 300;
            case LAST_BREATH -> 340;
            case ETERNITY -> 700;
            case THOUSAND_DEATHS -> 620;
            case STRIKE_OF_LIFE_AND_DEATH -> 520;
            case PUNISHMENT_OF_THE_FIVE -> 760;
            case GAZE_OF_THE_BEYOND -> 600;
            case VEIL_STEP -> 120;
default -> 0;
        };
        GoddessAction bait = this.bait(picked, dist);
        if (bait == null) {
            this.startAction(picked);
        } else {
            this.startAction(bait);
            this.feint = picked;
            this.feintAt = bait == GoddessAction.GAZE ? 18 : bait == GoddessAction.DANSE_MACABRE ? 16 : 14;
        }
    }

    // ---- whom she fights

    /** How many players she presses at once: one, two from the second phase on, three in the third, four in the last. */
    private int reach() {
        return this.isEternal() ? 4 : this.isFinalAct() ? 3 : this.isEnraged() ? 2 : 1;
    }

    private static boolean isFair(Player player) {
        return player.isAlive() && !player.isCreative() && !player.isSpectator();
    }

    /**
     * Third phase: she stops hunting one player down. Each new action is begun at whichever player
     * she has left alone longest, whoever is nearest or struck her last.
     */
    private LivingEntity shiftFocus(LivingEntity current) {
        LivingEntity next = current;
        int oldest = Integer.MAX_VALUE;
        for (Player player : this.level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(48.0D), GoddessOfDeath::isFair)) {
            int led = this.lastLed.getOrDefault(player.getUUID(), 0);
            if (led < oldest) {
                oldest = led;
                next = player;
            }
        }
        if (next != current) {
            this.setTarget(next);
        }
        return next;
    }

    private void choosePrey(LivingEntity target) {
        this.lead = target;
        this.prey.clear();
        this.prey.add(target);
        int reach = this.reach();
        if (reach > 1) {
            List<Player> others = this.level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(40.0D),
                    player -> player != target && isFair(player));
            others.sort(Comparator.comparingInt(player -> this.lastPressed.getOrDefault(player.getUUID(), 0)));
            this.prey.addAll(others.subList(0, Math.min(reach - 1, others.size())));
        }
        if (this.lastLed.size() > 64) {
            this.lastLed.clear();
        }
        if (this.lastPressed.size() > 64) {
            this.lastPressed.clear();
        }
        this.lastLed.put(target.getUUID(), this.tickCount);
        for (LivingEntity each : this.prey) {
            this.lastPressed.put(each.getUUID(), this.tickCount);
        }
    }

    /** Runs one cast for each of the players she is pressing, aimed at each in turn. */
    private void atEach(@Nullable LivingEntity target, Consumer<LivingEntity> cast) {
        List<LivingEntity> marks = new ArrayList<>();
        for (LivingEntity each : this.prey) {
            if (each.isAlive() && each.level == this.level) {
                marks.add(each);
            }
        }
        if (marks.isEmpty()) {
            cast.accept(target);
            return;
        }
        for (LivingEntity each : marks) {
            this.aim = each;
            cast.accept(each);
        }
        this.aim = null;
    }

    /** The prey whose turn it is, for casts that come one after another. */
    @Nullable
    private LivingEntity preyAt(int turn, @Nullable LivingEntity target) {
        for (int i = 0; i < this.prey.size(); i++) {
            LivingEntity each = this.prey.get((turn + i) % this.prey.size());
            if (each.isAlive() && each.level == this.level) {
                return each;
            }
        }
        return target;
    }

    // ---- feints

    /**
     * From the second phase on she sometimes winds up for one attack and is yanked into another.
     * Only attacks with a long, harmless wind-up serve as bait, and the real attack that follows
     * still gives its full warning.
     */
    @Nullable
    private GoddessAction bait(GoddessAction real, double dist) {
        float chance = this.isFinalAct() ? 0.38F : this.isEnraged() ? 0.22F : 0.0F;
        if (this.random.nextFloat() >= chance) {
            return null;
        }
        List<GoddessAction> baits = new ArrayList<>(List.of(GoddessAction.GAZE, GoddessAction.CRESCENTS,
                GoddessAction.DANSE_MACABRE, GoddessAction.STRINGS));
        if (dist < 8.0D) {
            baits.add(GoddessAction.SWEEP);
        }
        baits.remove(real);
        return baits.get(this.random.nextInt(baits.size()));
    }

    private void breakOff(GoddessAction bait) {
        GoddessAction real = this.feint;
        switch (bait) {
            case GAZE -> this.hush(ModSounds.GAZE_CHARGE.get());
            case CRESCENTS -> this.hush(ModSounds.CAST_BLADE.get());
            case DANSE_MACABRE -> this.hush(ModSounds.DANSE.get());
            case STRINGS -> this.hush(ModSounds.STRINGS.get());
            default -> {
            }
        }
        // The hand above changes its mind.
        this.particles(THREAD, this.position().add(0.0D, 4.5D, 0.0D), 40, 0.5D, 2.0D, 0.0D);
        this.playSound(ModSounds.THREAD_YANK.get(), 1.5F, 1.3F);
        this.startAction(real == null ? GoddessAction.NONE : real);
    }

    /** Cuts a sound of hers short for everyone in earshot. */
    private void hush(SoundEvent sound) {
        if (this.level instanceof ServerLevel server) {
            ClientboundStopSoundPacket packet = new ClientboundStopSoundPacket(sound.getLocation(), SoundSource.HOSTILE);
            for (ServerPlayer player : server.players()) {
                if (player.distanceToSqr(this) < 96.0D * 96.0D) {
                    player.connection.send(packet);
                }
            }
        }
    }

    /** Weighted pick that never returns one of the recent actions unless nothing else is possible. */
    private static GoddessAction pick(Map<GoddessAction, Integer> weights, ArrayDeque<GoddessAction> recent, int roll) {
        for (int pass = 0; pass < 2; pass++) {
            int total = 0;
            for (Map.Entry<GoddessAction, Integer> entry : weights.entrySet()) {
                if (pass == 1 || !recent.contains(entry.getKey())) {
                    total += entry.getValue();
                }
            }
            if (total == 0) {
                continue;
            }
            int left = roll % total;
            for (Map.Entry<GoddessAction, Integer> entry : weights.entrySet()) {
                if (pass == 1 || !recent.contains(entry.getKey())) {
                    left -= entry.getValue();
                    if (left < 0) {
                        return entry.getKey();
                    }
                }
            }
        }
        return GoddessAction.NONE;
    }

    private void tickAction(GoddessAction action, int tick, @Nullable LivingEntity target) {
        boolean rage = this.isEnraged();
        boolean finale = this.isFinalAct();
        switch (action) {
            case SPAWN -> {
                this.particles(ParticleTypes.LARGE_SMOKE, this.position().add(0.0D, 0.3D, 0.0D), 3, 0.5D, 0.2D, 0.01D);
                if (tick == 44) {
                    this.witherAround(7.0D);
                }
            }
            case PHASE -> {
                if (tick < PHASE_BURST) {
                    this.particles(CRIMSON, this.position().add(0.0D, 2.2D, 0.0D), 4, 0.5D, 1.0D, 0.0D);
                } else if (tick == PHASE_BURST) {
                    this.phaseBurst();
                }
            }
            case FINAL_ACT -> {
                if (tick < FINAL_ACT_BURST) {
                    // She hangs limp while the threads come down for her, one to each wrist.
                    if (tick % 3 == 0) {
                        this.threadsFromAbove(this.position(), 1.6D);
                    }
                    this.particles(ParticleTypes.LARGE_SMOKE, this.position().add(0.0D, 0.4D, 0.0D), 2, 0.8D, 0.2D, 0.01D);
                } else if (tick == FINAL_ACT_BURST) {
                    this.finalActBurst();
                }
            }
            case REPEL -> {
                if (tick == REPEL_HIT) {
                    this.repelHit();
                }
            }
            case SWEEP -> {
                if (tick >= 5 && tick < SWEEP_HIT - 2 && target != null) {
                    // Glide into reach while the arms draw back.
                    Vec3 to = target.position().subtract(this.position()).multiply(1.0D, 0.0D, 1.0D);
                    if (to.length() > 3.0D) {
                        Vec3 glide = to.normalize().scale(0.42D);
                        this.setDeltaMovement(glide.x, this.getDeltaMovement().y, glide.z);
                    }
                }
                if (tick == SWEEP_HIT - 2 || (tick == SWEEP_BACKSWING - 2 && rage)) {
                    this.playSound(ModSounds.SWEEP.get(), 1.4F, 0.9F + this.random.nextFloat() * 0.2F);
                }
                if (tick == SWEEP_HIT) {
                    this.sweepHit(1.0F);
                } else if (tick == SWEEP_BACKSWING && rage) {
                    this.sweepHit(0.7F);
                }
            }
            case EYES -> {
                if (tick >= 10 && tick <= (finale ? 38 : rage ? 34 : 22) && tick % 4 == 2) {
                    this.atEach(target, victim -> {
                        if (victim != null) {
                            this.launchEye(victim);
                        }
                    });
                }
            }
            case GAZE -> {
                if (tick == GAZE_RELEASE) {
                    this.gazeRelease();
                }
            }
            case STRINGS -> {
                if (tick == 4) {
                    this.playSound(ModSounds.STRINGS.get(), 1.6F, 1.0F);
                }
                if (tick >= 4 && tick < STRINGS_PULL && tick % 4 == 0) {
                    // The threads are visible on their way out, before they tighten.
                    this.atEach(target, victim -> {
                        if (victim != null) {
                            this.particleLine(THREAD, this.position().add(0.0D, 2.6D, 0.0D),
                                    victim.position().add(0.0D, 1.0D, 0.0D), 0.4D);
                        }
                    });
                }
                if (tick == STRINGS_PULL) {
                    this.atEach(target, victim -> {
                        if (victim != null) {
                            this.pull(victim);
                        }
                    });
                }
            }
            case VEIL_STEP -> {
                if (tick < VEIL_STEP_JUMP + 6) {
                    this.particles(ParticleTypes.LARGE_SMOKE, this.position().add(0.0D, 1.8D, 0.0D), 6, 0.3D, 1.2D, 0.01D);
                }
                if (tick == VEIL_STEP_JUMP && target != null) {
                    this.veilStep(target);
                }
            }
            case GRAVE_BLOOM -> {
                if (tick == 8) {
                    this.atEach(target, victim -> this.graveBloom(rage ? 8 : 5));
                }
            }
            case SEVERANCE -> {
                if (tick == 6) {
                    this.atEach(target, victim -> this.sever(rage ? new float[]{0.0F, -24.0F, 24.0F} : new float[]{0.0F}));
                } else if (tick == 16) {
                    this.atEach(target, victim -> this.sever(rage ? new float[]{-12.0F, 12.0F, -36.0F, 36.0F} : new float[]{0.0F}));
                }
            }
            case DEATH_KNELL -> {
                int wave = (tick - 6) / 8;
                if (tick >= 6 && (tick - 6) % 8 == 0 && wave < (rage ? 5 : 4)) {
                    float inner = wave * 5.0F;
                    if (wave == 0) {
                        DeathSigil.disc(this.level, this, this.castPos, 5.0F, this.tell(24), this.power(10.0F), DeathSigil.TOLL);
                    } else {
                        DeathSigil.ring(this.level, this, this.castPos, inner, inner + 5.0F, this.tell(24), this.power(10.0F),
                                DeathSigil.TOLL);
                    }
                }
            }
            case BLACK_RAIN -> {
                int every = rage ? 2 : 3;
                if (tick >= 8 && tick <= 52 && (tick - 8) % every == 0) {
                    int drop = (tick - 8) / every;
                    // Each of the prey in turn gets a share of the rain, and the drops that lead.
                    this.aim = this.preyAt(drop, target);
                    this.rainDrop(drop, this.aim);
                    this.aim = null;
                }
            }
            case CROSS -> {
                if (tick == 6) {
                    this.atEach(target, victim -> this.cross(0.0F));
                } else if (tick == 18 && rage) {
                    this.atEach(target, victim -> this.cross(45.0F));
                }
            }
            case MARK -> {
                if (tick == 6 || (tick == 18 && rage)) {
                    this.markTargets(target);
                }
            }
            case LATTICE -> {
                if (tick == 6) {
                    this.lattice(0.0F);
                } else if (tick == 22) {
                    this.lattice(3.0F);
                }
            }
            case CRESCENTS -> {
                if (tick == 20) {
                    this.atEach(target, victim -> this.crescents(rage ? new float[]{0.0F, -14.0F, 14.0F, -28.0F, 28.0F} : new float[]{0.0F, -16.0F, 16.0F}));
                } else if (tick == 32) {
                    this.atEach(target, victim -> this.crescents(rage ? new float[]{-7.0F, 7.0F, -21.0F, 21.0F} : new float[]{-8.0F, 8.0F}));
                }
            }
            case SOUL_LANCES -> {
                // Three more for each further player, so that nobody's share is thinner for the company.
                int count = (finale ? 10 : rage ? 8 : 5) + 3 * Math.max(0, this.prey.size() - 1);
                int index = (tick - 6) / 4;
                if (tick >= 6 && (tick - 6) % 4 == 0 && index < count) {
                    this.formLance(index, count, this.preyAt(index, target));
                }
            }
            case DANSE_MACABRE -> {
                if (tick >= 20 && tick <= 70 && tick % 2 == 0) {
                    this.danseStep(tick - 20, finale ? 5 : rage ? 4 : 3);
                }
            }
            case REQUIEM -> {
                if (tick == 10) {
                    this.requiem(target);
                }
            }
            case HOIST -> {
                if (tick == 6) {
                    this.hoist(target);
                }
                if (tick >= 6 && tick < 32 && tick % 2 == 0) {
                    // Each mark has its thread, visible on the way down.
                    for (Vec3 mark : this.hoistMarks()) {
                        this.threadsFromAbove(mark, 0.3D);
                    }
                }
            }
            case CURTAIN_CALL -> {
                if (tick == 10) {
                    this.curtain(this.random.nextBoolean());
                }
            }
            case GRASP_OF_THE_DEAD -> {
                if (tick == GRASP_SPLIT) {
                    this.fissures(target);
                }
            }
            case FALLING_SKY -> this.fallingSky(tick, target);
            case UNVEILING -> this.unveiling(tick);
            case APOTHEOSIS -> this.apotheosis(tick);
            case MIDNIGHT -> this.midnight(tick);
            case UNBLINKING -> this.unblinking(tick, target);
            case LAST_BREATH -> this.lastBreath(tick);
            case ETERNITY -> this.eternity(tick, target);
            case THOUSAND_DEATHS -> this.thousandDeaths(tick, target);
            case SUNDERING -> this.sundering(tick);
            case STRIKE_OF_LIFE_AND_DEATH -> this.strikeOfLifeAndDeath(tick, target);
            case PUNISHMENT_OF_THE_FIVE -> this.punishmentOfTheFive(tick);
            case GAZE_OF_THE_BEYOND -> this.gazeOfTheBeyond(tick, target);
            default -> {
            }
        }
    }

    private float power(float damage) {
        float scaled = damage * GoddessConfig.DAMAGE_MULTIPLIER.get().floatValue();
        if (this.isEternal()) {
            return scaled * 1.8F;
        }
        if (this.isSundered()) {
            return scaled * 1.7F;
        }
        if (this.isUnveiled()) {
            return scaled * 1.6F;
        }
        if (this.isFinalAct()) {
            return scaled * 1.45F;
        }
return this.isEnraged() ? scaled * 1.2F : scaled;
    }

    /** Where her magic is aimed: the target, or straight ahead when she has none (previews). */
    private Vec3 aimPoint() {
        LivingEntity target = this.aim != null ? this.aim : this.lead != null ? this.lead : this.getTarget();
        if (target != null && target.isAlive()) {
            return target.position();
        }
        return this.position().add(Vec3.directionFromRotation(0.0F, this.yBodyRot).scale(9.0D));
    }

    private float aimYaw() {
        Vec3 to = this.aimPoint().subtract(this.position());
        return (float) (Mth.atan2(-to.x, to.z) * Mth.RAD_TO_DEG);
    }

    private static Vec3 direction(float yaw) {
        return Vec3.directionFromRotation(0.0F, yaw);
    }

    private void witherAround(double radius) {
        if (DeathMagic.blightDisc(this.level, this, this.position(), radius) > 6) {
            this.playSound(ModSounds.WITHER.get(), 1.5F, 1.0F);
        }
        DeathMagic.reapNear(this, radius);
    }

    // ---- close range

    private void sweepHit(float scale) {
        Vec3 facing = direction(this.yBodyRot);
        float damage = this.power((float) this.getAttributeValue(Attributes.ATTACK_DAMAGE)) * scale;
        AABB area = this.getBoundingBox().inflate(5.4D, 1.5D, 5.4D);
        for (LivingEntity victim : this.level.getEntitiesOfClass(LivingEntity.class, area, e -> e != this && e.isAlive())) {
            Vec3 to = victim.position().subtract(this.position());
            double flat = to.horizontalDistance();
            // Six arms cover almost a half circle in front of her.
            boolean inArc = flat < 1.2D || to.multiply(1.0D, 0.0D, 1.0D).normalize().dot(facing) > 0.1D;
            if (flat <= 5.4D && inArc && DeathMagic.strike(this, this, victim, damage) && victim.isAlive()) {
                // Set outright and synced: knockback() is eaten by armour with knockback resistance.
                Vec3 away = flat < 1.0E-2D ? facing : to.multiply(1.0D, 0.0D, 1.0D).normalize();
                victim.setDeltaMovement(away.x * 1.25D, 0.42D, away.z * 1.25D);
                victim.hasImpulse = true;
                victim.hurtMarked = true;
            }
        }
        this.particles(ParticleTypes.SWEEP_ATTACK, this.position().add(facing.scale(2.4D)).add(0.0D, 1.6D, 0.0D), 6, 1.4D, 0.6D, 0.0D);
        DeathMagic.blightDisc(this.level, this, this.position().add(facing.scale(2.5D)), 4.0D);
    }

    /**
     * Counts the blows struck on her by hand before the final act and answers with a shove: the fourth or
     * fifth in the first phase, the third or fourth once she is enraged.
     */
    private void countMeleeHit(DamageSource source) {
        if (this.level.isClientSide || this.isFinalAct() || !this.isAlive()
                || !(source.getDirectEntity() instanceof Player player) || source.isProjectile() || source.isMagic()
                || player.distanceToSqr(this) > REPEL_REACH * REPEL_REACH) {
            return;
        }
        if (this.tickCount - this.lastMeleeHit > REPEL_MEMORY) {
            this.meleeHits = 0;
        }
        this.lastMeleeHit = this.tickCount;
        if (this.meleeHits == 0) {
            this.meleeLimit = (this.isEnraged() ? 3 : 4) + this.random.nextInt(2);
        }
        if (++this.meleeHits < this.meleeLimit) {
            return;
        }
        this.meleeHits = 0;
        GoddessAction action = this.getAction();
        if (action == GoddessAction.NONE) {
            this.startAction(GoddessAction.REPEL);
        } else if (action != GoddessAction.REPEL) {
            // Mid-spell she does not stop for it: the shove comes without the gesture.
            this.repelHit();
        }
    }

    /** Throws everyone within arm's reach away from her. */
    private void repelHit() {
        float damage = this.power((float) this.getAttributeValue(Attributes.ATTACK_DAMAGE)) * 0.5F;
        AABB area = this.getBoundingBox().inflate(REPEL_REACH, 2.0D, REPEL_REACH);
        for (LivingEntity victim : this.level.getEntitiesOfClass(LivingEntity.class, area, e -> e != this && e.isAlive())) {
            Vec3 to = victim.position().subtract(this.position()).multiply(1.0D, 0.0D, 1.0D);
            if (to.length() > REPEL_REACH) {
                continue;
            }
            if (to.lengthSqr() < 1.0E-4D) {
                to = direction(this.yBodyRot);
            }
            DeathMagic.strike(this, this, victim, damage);
            if (victim.isAlive()) {
                Vec3 away = to.normalize();
                // Set outright, so that armour and knockback resistance do not keep anyone at her side.
                victim.setDeltaMovement(away.x * 2.1D, 0.55D, away.z * 2.1D);
                victim.hasImpulse = true;
                victim.hurtMarked = true;
            }
        }
        Vec3 chest = this.position().add(0.0D, 1.6D, 0.0D);
        this.particles(ParticleTypes.SWEEP_ATTACK, chest, 14, 2.4D, 0.5D, 0.0D);
        this.particles(CRIMSON, chest, 60, 2.6D, 0.8D, 0.0D);
        this.particles(ParticleTypes.POOF, this.position().add(0.0D, 0.3D, 0.0D), 24, 2.2D, 0.1D, 0.08D);
        this.playSound(ModSounds.SWEEP.get(), 2.2F, 0.6F);
    }

    private void pull(LivingEntity target) {
        if (!this.hasLineOfSight(target) || this.distanceTo(target) > 30.0F) {
            return;
        }
        Vec3 to = this.position().subtract(target.position());
        double flat = to.horizontalDistance();
        Vec3 dir = to.multiply(1.0D, 0.0D, 1.0D).normalize();
        double strength = Math.min(2.6D, 0.4D + flat * 0.12D);
        if (DeathMagic.strike(this, this, target, this.power(4.0F)) && target.isAlive()) {
            target.setDeltaMovement(dir.x * strength, 0.45D, dir.z * strength);
            target.hurtMarked = true;
        }
        this.particleLine(THREAD, this.position().add(0.0D, 2.6D, 0.0D), target.position().add(0.0D, 1.0D, 0.0D), 0.25D);
    }

    private void veilStep(LivingEntity target) {
        // Reappear at casting distance, behind the target's back.
        Vec3 behind = direction(target.getYRot()).scale(-9.0D);
        for (int attempt = 0; attempt < 10; attempt++) {
            double spread = attempt == 0 ? 0.0D : 6.0D;
            double x = target.getX() + behind.x + (this.random.nextDouble() - 0.5D) * spread;
            double z = target.getZ() + behind.z + (this.random.nextDouble() - 0.5D) * spread;
            if (this.randomTeleport(x, target.getY(), z, false)) {
                break;
            }
        }
        this.lookAt(target, 180.0F, 30.0F);
        this.yBodyRot = this.getYRot();
        this.playSound(ModSounds.VEIL_STEP.get(), 1.5F, 1.25F);
    }

    // ---- the eyes

    private Vec3 haloCenter() {
        Vec3 back = direction(this.yBodyRot).scale(-0.4D);
        return this.position().add(back.x, 3.55D, back.z);
    }

    private void launchEye(LivingEntity target) {
        Vec3 right = direction(this.yBodyRot + 90.0F);
        double side = (this.random.nextDouble() - 0.5D) * 2.8D;
        Vec3 from = this.haloCenter().add(right.scale(side)).add(0.0D, this.random.nextDouble() * 1.3D - 0.2D, 0.0D);
        WatchingEye eye = new WatchingEye(this.level, this, target, this.isFinalAct() ? 1.05F : this.isEnraged() ? 0.95F : 0.8F);
        eye.damage = this.power(7.0F);
        eye.setPos(from.x, from.y, from.z);
        eye.setDeltaMovement(right.scale(side * 0.1D).add(0.0D, 0.12D, 0.0D));
        this.level.addFreshEntity(eye);
        this.playSound(ModSounds.EYE_CAST.get(), 1.2F, 0.85F + this.random.nextFloat() * 0.3F);
    }

    /** Everything the halo can see is punished; breaking line of sight is the only defence. */
    private void gazeRelease() {
        this.playSound(ModSounds.GAZE_RELEASE.get(), 3.0F, 1.0F);
        Vec3 halo = this.haloCenter();
        this.particles(CRIMSON, halo, 60, 1.4D, 1.0D, 0.0D);
        float damage = this.power(14.0F);
        AABB area = this.getBoundingBox().inflate(24.0D);
        for (LivingEntity victim : this.level.getEntitiesOfClass(LivingEntity.class, area, e -> e != this && e.isAlive())) {
            if (!this.hasLineOfSight(victim)) {
                continue;
            }
            boolean player = victim instanceof Player;
            if (DeathMagic.strike(this, this, victim, damage) && player) {
                victim.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 160), this);
                victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1), this);
                this.particleLine(CRIMSON, halo, victim.getEyePosition(), 0.5D);
            }
        }
        this.witherAround(10.0D);
    }

    // ---- ground magic

    private void graveBloom(int satellites) {
        Vec3 center = this.aimPoint();
        DeathSigil.disc(this.level, this, center, 3.2F, this.tell(28), this.power(10.0F), DeathSigil.PILLAR);
        for (int i = 0; i < satellites; i++) {
            double angle = (i + this.random.nextDouble()) / satellites * Math.PI * 2.0D;
            double distance = 4.5D + this.random.nextDouble() * 5.5D;
            Vec3 at = center.add(Math.cos(angle) * distance, 0.0D, Math.sin(angle) * distance);
            DeathSigil sigil = DeathSigil.disc(this.level, this, at, 2.4F, this.tell(30 + i * 2), this.power(10.0F), DeathSigil.PILLAR);
            if (i % 3 != 0) {
                sigil.quiet();
            }
        }
    }

    private void sever(float[] offsets) {
        float yaw = this.aimYaw();
        for (int i = 0; i < offsets.length; i++) {
            DeathSigil sigil = DeathSigil.line(this.level, this, this.position(), yaw + offsets[i], 28.0F, 2.6F, this.tell(26),
                    this.power(12.0F), DeathSigil.BLADE);
            if (i > 0) {
                sigil.quiet();
            }
        }
    }

    private void rainDrop(int index, @Nullable LivingEntity target) {
        Vec3 at;
        if (target != null && index % 4 == 0) {
            // Lead the target slightly so standing still or running straight are both punished.
            at = target.position().add(target.getDeltaMovement().multiply(8.0D, 0.0D, 8.0D));
        } else {
            double angle = this.random.nextDouble() * Math.PI * 2.0D;
            double distance = Math.sqrt(this.random.nextDouble()) * 10.0D;
            at = this.aimPoint().add(Math.cos(angle) * distance, 0.0D, Math.sin(angle) * distance);
        }
        DeathSigil sigil = DeathSigil.disc(this.level, this, at, 2.2F, this.tell(24), this.power(7.0F), DeathSigil.RAIN);
        if (index % 2 != 0) {
            sigil.quiet();
        }
    }

    private void cross(float turn) {
        Vec3 center = this.aimPoint();
        float yaw = this.castYaw + turn;
        for (int i = 0; i < 2; i++) {
            float lineYaw = yaw + i * 90.0F;
            Vec3 from = center.subtract(direction(lineYaw).scale(16.0D));
            DeathSigil sigil = DeathSigil.line(this.level, this, new Vec3(from.x, center.y, from.z), lineYaw, 32.0F, 3.0F, this.tell(28),
                    this.power(11.0F), DeathSigil.PILLAR);
            if (i > 0) {
                sigil.quiet();
            }
        }
    }

    private void markTargets(@Nullable LivingEntity target) {
        List<LivingEntity> marked = new ArrayList<>();
        for (Player player : this.level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(40.0D),
                p -> p.isAlive() && !p.isCreative() && !p.isSpectator())) {
            marked.add(player);
        }
        if (target != null && target.isAlive() && !marked.contains(target)) {
            marked.add(target);
        }
        if (marked.isEmpty()) {
            DeathSigil.disc(this.level, this, this.aimPoint(), 2.6F, this.tell(40), this.power(12.0F), DeathSigil.MARK);
        }
        for (LivingEntity victim : marked) {
            // Follows for a second, then stays put for the last one.
            DeathSigil.disc(this.level, this, victim.position(), 2.6F, this.tell(40), this.power(12.0F), DeathSigil.MARK).track(victim, 20);
        }
    }

    /** Parallel walls with gaps exactly as wide as the walls; the second set fills the gaps. */
    private void lattice(float shift) {
        Vec3 center = this.aimPoint();
        Vec3 along = direction(this.castYaw);
        Vec3 across = direction(this.castYaw + 90.0F);
        for (int k = -3; k <= 3; k++) {
            Vec3 from = center.add(across.scale(k * 6.0D + shift)).subtract(along.scale(20.0D));
            DeathSigil sigil = DeathSigil.line(this.level, this, new Vec3(from.x, center.y, from.z), this.castYaw, 40.0F, 3.0F,
                    this.tell(28), this.power(10.0F), DeathSigil.PILLAR);
            if (k != 0) {
                sigil.quiet();
            }
        }
    }

    private void requiem(@Nullable LivingEntity target) {
        List<Vec3> refuges = new ArrayList<>();
        // One refuge within a short run of the target, one elsewhere.
        Vec3 near = target != null ? target.position() : this.aimPoint();
        for (int i = 0; i < 2; i++) {
            Vec3 spot = this.position();
            for (int attempt = 0; attempt < 12; attempt++) {
                double angle = this.random.nextDouble() * Math.PI * 2.0D;
                double distance = i == 0 ? 3.5D + this.random.nextDouble() * 3.0D : 8.0D + this.random.nextDouble() * 8.0D;
                Vec3 origin = i == 0 ? near : this.position();
                spot = origin.add(Math.cos(angle) * distance, 0.0D, Math.sin(angle) * distance);
                double fromHer = spot.subtract(this.position()).horizontalDistance();
                if (fromHer > 5.0D && fromHer < 17.0D && (refuges.isEmpty() || refuges.get(0).distanceTo(spot) > 8.0D)) {
                    break;
                }
            }
            refuges.add(DeathMagic.ground(this.level, spot));
        }
        for (Vec3 refuge : refuges) {
            DeathSigil.disc(this.level, this, refuge, 3.2F, this.tell(40), 0.0F, DeathSigil.SAFE);
        }
        DeathSigil.disc(this.level, this, this.position(), 22.0F, this.tell(40), this.power(22.0F), DeathSigil.REQUIEM).spare(refuges, 3.2F);
    }

    // ---- third phase

    /**
     * A thread comes down for every player in reach. Whoever is still standing on their mark when it
     * lands is struck and jerked into the air, and a second sigil is already opening where they will fall.
     */
    private void hoist(@Nullable LivingEntity target) {
        this.hoistSigils.clear();
        List<LivingEntity> marked = new ArrayList<>();
        for (Player player : this.level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(40.0D),
                p -> p.isAlive() && !p.isCreative() && !p.isSpectator())) {
            marked.add(player);
        }
        if (target != null && target.isAlive() && !marked.contains(target)) {
            marked.add(target);
        }
        if (marked.isEmpty()) {
            this.hoistSigils.add(DeathSigil.disc(this.level, this, this.aimPoint(), 2.4F, this.tell(26), this.power(8.0F), DeathSigil.MARK)
                    .hoist(1.0D));
        }
        for (LivingEntity victim : marked) {
            // Follows for most of a second, then holds still for the last half.
            this.hoistSigils.add(DeathSigil.disc(this.level, this, victim.position(), 2.4F, this.tell(26), this.power(8.0F),
                    DeathSigil.MARK).track(victim, 10).hoist(1.0D));
        }
    }

    private List<Vec3> hoistMarks() {
        List<Vec3> marks = new ArrayList<>();
        for (DeathSigil sigil : this.hoistSigils) {
            if (sigil.isAlive()) {
                marks.add(sigil.position());
            }
        }
        return marks;
    }

    /** Dark threads dropping out of the sky onto a spot. */
    private void threadsFromAbove(Vec3 at, double spread) {
        double x = at.x + (this.random.nextDouble() - 0.5D) * 2.0D * spread;
        double z = at.z + (this.random.nextDouble() - 0.5D) * 2.0D * spread;
        this.particleLine(THREAD, new Vec3(x, at.y + 14.0D, z), new Vec3(x, at.y + 0.2D, z), 0.5D);
    }

    /**
     * The curtain falls: strips side by side across the stage, each striking a moment after its
     * neighbour. It cannot be outrun; the way through is to step into the strip that has just fallen.
     */
    private void curtain(boolean fromLeft) {
        Vec3 center = this.aimPoint();
        Vec3 along = direction(this.castYaw);
        Vec3 across = direction(this.castYaw + 90.0F);
        int half = CURTAIN_STRIPS / 2;
        for (int k = 0; k < CURTAIN_STRIPS; k++) {
            int slot = fromLeft ? k - half : half - k;
            Vec3 from = center.add(across.scale(slot * 4.0D)).subtract(along.scale(22.0D));
            DeathSigil sigil = DeathSigil.line(this.level, this, new Vec3(from.x, center.y, from.z), this.castYaw, 44.0F, 4.0F,
                    this.tell(26 + k * 6), this.power(12.0F), DeathSigil.BLADE);
            if (k % 3 != 0) {
                sigil.quiet();
            }
        }
    }

    // ---- the great attacks of the third phase

    /**
     * The ground splits. Cracks run out from her in every direction, and one straight at each of the
     * players she is pressing; each wanders as it goes, opens a moment after the one before it, and
     * lets the hands of the dead out.
     */
    private void fissures(@Nullable LivingEntity target) {
        List<Float> bearings = new ArrayList<>();
        float turn = this.random.nextFloat() * 360.0F;
        for (int i = 0; i < 7; i++) {
            bearings.add(turn + i * 360.0F / 7.0F + (this.random.nextFloat() - 0.5F) * 16.0F);
        }
        this.atEach(target, victim -> bearings.add(this.aimYaw()));
        boolean first = true;
        for (float bearing : bearings) {
            Vec3 from = this.position().add(direction(bearing).scale(2.5D));
            for (int segment = 0; segment < 3; segment++) {
                Fissure fissure = Fissure.open(this.level, this, from, bearing, 9.0F, this.tell(GRASP_WARMUP + segment * 4),
                        this.power(12.0F));
                if (!first) {
                    fissure.quiet();
                }
                first = false;
                from = fissure.end();
                bearing += (this.random.nextFloat() - 0.5F) * 44.0F;
            }
        }
        this.witherAround(8.0D);
    }

    /**
     * The sky parts above her and she rises into it. While she hangs there, stones fall through the
     * gap: one at each of the players she is pressing, the rest wherever they will.
     */
    private void fallingSky(int tick, @Nullable LivingEntity target) {
        if (tick == 1) {
            this.skyBase = DeathMagic.ground(this.level, this.position());
        }
        if (tick < SKY_DESCEND) {
            this.setNoGravity(true);
            double lift = Mth.clamp((this.skyBase.y + SKY_HEIGHT - this.getY()) * 0.15D, -0.4D, 0.4D);
            // Sideways she keeps whatever glide she has while she sweeps the field, and none before or after.
            boolean sweeping = tick >= SKY_SWEEP_FROM && tick < SKY_SWEEP_UNTIL;
            Vec3 motion = this.getDeltaMovement();
            this.setDeltaMovement(sweeping ? motion.x : 0.0D, lift, sweeping ? motion.z : 0.0D);
        } else {
            this.setNoGravity(false);
        }
        if (tick < SKY_FIRST_METEOR || tick > SKY_LAST_METEOR || (tick - SKY_FIRST_METEOR) % 6 != 0) {
            return;
        }
        Vec3 gap = this.skyBase.add(0.0D, SKY_CEILING, 0.0D);
        int wave = (tick - SKY_FIRST_METEOR) / 6;
        if (wave % 2 == 0) {
            this.atEach(target, victim -> {
                if (victim != null) {
                    this.meteor(gap, victim.position(), 3.4F);
                }
            });
        }
        for (int i = 0; i < 2; i++) {
            double angle = this.random.nextDouble() * Math.PI * 2.0D;
            double distance = Math.sqrt(this.random.nextDouble()) * 24.0D;
            this.meteor(gap, this.skyBase.add(Math.cos(angle) * distance, 0.0D, Math.sin(angle) * distance),
                    2.4F + this.random.nextFloat() * 1.6F);
        }
    }

    private void meteor(Vec3 gap, Vec3 at, float radius) {
        Vec3 from = gap.add((this.random.nextDouble() - 0.5D) * 12.0D, 0.0D, (this.random.nextDouble() - 0.5D) * 12.0D);
        Meteor.fall(this.level, this, from, at, this.tell(METEOR_FLIGHT), radius, this.power(14.0F));
    }

    // ---- holding the stage still

    /** True for anyone a cinematic of hers is holding still at the moment: nothing may hurt them until it is over. */
    public static boolean holds(Entity entity) {
        if (entity.level.isClientSide) {
            return false;
        }
        synchronized (HOLDING) {
            for (GoddessOfDeath goddess : HOLDING) {
                if (!goddess.isRemoved() && goddess.level == entity.level && goddess.isHolding()
                        && goddess.distanceToSqr(entity) < HOLD_RANGE * HOLD_RANGE) {
                    return true;
                }
            }
        }
        return false;
    }

    /** While the veil comes off, while the sky is torn, and while the cinematic of her death plays. */
    public boolean isHolding() {
        if (this.isEternal() && this.dyingTicks > 0) {
            return this.dyingTicks < FINALE_TICKS;
        }
        if (!this.isAlive()) {
            return false;
        }
        GoddessAction action = this.getAction();
        return action == GoddessAction.UNVEILING && this.actionTicks <= UNVEIL_RELEASE
                || action == GoddessAction.SUNDERING && this.actionTicks <= SUNDER_RELEASE;
    }

    /**
        * Everything stops for her. The players are held by their own clients, which take their hands off
        * the controls for the length of the cinematic; here nothing is allowed to move on them meanwhile.
        */
    private void holdStage() {
        synchronized (HOLDING) {
            HOLDING.add(this);
        }
        if (this.tickCount % 5 != 0) {
            return;
        }
        for (LivingEntity each : this.level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(HOLD_RANGE),
                e -> e != this && e.isAlive())) {
            if (each instanceof Player) {
                each.clearFire();
                each.fallDistance = 0.0F;
                continue;
            }
            each.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 12, 9, false, false, false));
            each.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 12, 9, false, false, false));
            if (each instanceof Mob mob) {
                mob.getNavigation().stop();
                mob.setTarget(null);
            }
        }
    }

    /** Unmakes every spell of hers still in the air or on the ground. */
    private void clearMagic() {
        for (Entity each : this.level.getEntities(this, this.getBoundingBox().inflate(96.0D),
                e -> e instanceof DeathSigil || e instanceof DeathBolt || e instanceof WatchingEye || e instanceof Meteor
                        || e instanceof Fissure || e instanceof DeadHand || e instanceof SkyHand || e instanceof SkyShard
                        || e instanceof EyeBeam)) {
            each.discard();
        }
        this.hoistSigils.clear();
        this.eyeBeams.clear();
    }

    /** Every player she could reach, and whoever has her attention besides. */
    private List<LivingEntity> everyone(@Nullable LivingEntity target) {
        List<LivingEntity> all = new ArrayList<>();
        for (Player player : this.level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(40.0D), GoddessOfDeath::isFair)) {
            all.add(player);
        }
        if (target != null && target.isAlive() && !all.contains(target)) {
            all.add(target);
        }
        return all;
    }

    // ---- fourth phase

    /**
        * She takes her veil in both hands and tears it off. There was never a face under it: only a dark
        * with eyes in it, and all of them open. Nobody moves while it happens, and when it is over she is
        * most of the way back from the death the fight had brought her to.
        */
    private void unveiling(int tick) {
        if (tick <= UNVEIL_RELEASE) {
            this.holdStage();
        }
        if (tick == 1) {
            this.clearMagic();
        }
        // She does not look about while it happens: every camera on the stage is on her face.
        this.setYRot(this.castYaw);
        this.setXRot(0.0F);
        this.yBodyRot = this.castYaw;
        this.yHeadRot = this.castYaw;
Vec3 face = this.position().add(direction(this.yBodyRot).scale(0.3D)).add(0.0D, 3.3D, 0.0D);
        if (tick < UNVEIL_TEAR) {
            if (tick > 40 && tick % 4 == 0) {
                this.particles(ParticleTypes.SMOKE, face, 2, 0.15D, 0.2D, 0.0D);
            }
            if (tick == UNVEIL_TEAR - 40) {
                this.playSound(ModSounds.GAZE_CHARGE.get(), 5.0F, 1.0F);
            }
        } else if (tick == UNVEIL_TEAR) {
            this.entityData.set(UNVEILED, true);
            this.applyUnveiled();
            // The fourth phase always opens with the clock.
            this.encore = GoddessAction.MIDNIGHT;
            this.playSound(ModSounds.THREAD_YANK.get(), 4.0F, 0.7F);
            this.playSound(ModSounds.GAZE_RELEASE.get(), 6.0F, 0.7F);
            this.particles(ParticleTypes.LARGE_SMOKE, face, 40, 0.3D, 0.3D, 0.05D);
            this.particles(CRIMSON, face, 60, 0.6D, 0.6D, 0.0D);
        } else if (tick < UNVEIL_BURST) {
            // Death does not run out: what the fight took from her comes back while the eyes open.
            float goal = this.getMaxHealth() * GoddessConfig.PHASE_4_RESTORE.get().floatValue();
            if (this.getHealth() < goal) {
                this.setHealth(Math.min(goal, this.getHealth() + goal / 60.0F));
            }
        } else if (tick == UNVEIL_BURST) {
            this.unveilBurst();
        }
    }

    /** The stage is let go with a shove that harms nobody, and a toll for those it throws clear to outrun. */
    private void unveilBurst() {
        Vec3 chest = this.position().add(0.0D, 2.0D, 0.0D);
        this.particles(ParticleTypes.LARGE_SMOKE, chest, 140, 2.5D, 2.0D, 0.2D);
        this.particles(CRIMSON, chest, 200, 5.0D, 2.0D, 0.0D);
        this.playSound(ModSounds.REQUIEM_RELEASE.get(), 6.0F, 0.8F);
        for (LivingEntity victim : this.level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(12.0D),
                e -> e != this && e.isAlive())) {
            Vec3 away = victim.position().subtract(this.position()).multiply(1.0D, 0.0D, 1.0D);
            if (away.lengthSqr() < 1.0E-4D) {
                away = direction(this.yBodyRot);
            }
            away = away.normalize();
            victim.setDeltaMovement(away.x * 1.8D, 0.5D, away.z * 1.8D);
            victim.hasImpulse = true;
            victim.hurtMarked = true;
        }
        DeathSigil.ring(this.level, this, this.position(), 9.0F, 18.0F, 34, this.power(11.0F), DeathSigil.TOLL);
        this.witherAround(18.0D);
    }

    /**
        * Midnight. Twelve strokes run out from her like the hands of a clock and strike one after another
        * round the face of it, two hands at once; then the clock runs backwards between them. The last
        * stroke falls on everyone who kept their distance.
        */
    private void midnight(int tick) {
        if (tick == 30 || tick == 70) {
            boolean back = tick == 70;
            float turn = this.castYaw + (back ? 15.0F : 0.0F);
            for (int k = 0; k < 12; k++) {
                int order = back ? (12 - k) % 6 : k % 6;
                DeathSigil sigil = DeathSigil.line(this.level, this, this.castPos, turn + k * 30.0F, 30.0F, 3.4F,
                        this.tell(26 + order * 7), this.power(12.0F), DeathSigil.BLADE);
                if (k >= 6 || order % 2 != 0) {
                    sigil.quiet();
                }
            }
        } else if (tick == 112) {
            DeathSigil.ring(this.level, this, this.castPos, 11.0F, 30.0F, this.tell(30), this.power(14.0F), DeathSigil.TOLL);
        }
    }

    /**
        * Unblinking. An eye opens under every player at once, follows, and shuts on them; then another,
        * and another, while the eyes she throws hunt them one by one. It ends in a star of blades
        * through each of them. There is no standing still anywhere in it.
        */
    private void unblinking(int tick, @Nullable LivingEntity target) {
        if (tick >= 30 && tick <= 110 && (tick - 30) % 16 == 0) {
            List<LivingEntity> seen = this.everyone(target);
            if (seen.isEmpty()) {
                DeathSigil.disc(this.level, this, this.aimPoint(), 2.8F, this.tell(22), this.power(11.0F), DeathSigil.MARK);
            }
            for (LivingEntity victim : seen) {
                DeathSigil.disc(this.level, this, victim.position(), 2.8F, this.tell(22), this.power(11.0F), DeathSigil.MARK)
                        .track(victim, 9);
            }
        }
        if (tick >= 36 && tick <= 116 && (tick - 36) % 10 == 0) {
            LivingEntity victim = this.preyAt((tick - 36) / 10, target);
            if (victim != null) {
                this.launchEye(victim);
            }
        }
        if (tick == 128) {
            List<LivingEntity> seen = this.everyone(target);
            if (seen.isEmpty()) {
                this.star(this.aimPoint(), true);
            }
            for (int i = 0; i < seen.size(); i++) {
                this.star(seen.get(i).position(), i == 0);
            }
        }
    }

    private void star(Vec3 center, boolean loud) {
        for (int i = 0; i < 4; i++) {
            float yaw = this.castYaw + i * 45.0F;
            Vec3 from = center.subtract(direction(yaw).scale(15.0D));
            DeathSigil sigil = DeathSigil.line(this.level, this, new Vec3(from.x, center.y, from.z), yaw, 30.0F, 2.6F,
                    this.tell(28), this.power(12.0F), DeathSigil.BLADE);
            if (i > 0 || !loud) {
                sigil.quiet();
            }
        }
    }

    /**
        * The last breath. In: every thread she has is pulled at once and everyone lands at her feet, where
        * the ground is about to go. Out: it goes everywhere else instead. In again: only a ring between
        * the two is left to stand on.
        */
    private void lastBreath(int tick) {
        if (tick == 22) {
            this.playSound(ModSounds.STRINGS.get(), 3.0F, 0.8F);
        }
        if (tick >= 22 && tick < 30 && tick % 2 == 0) {
            for (LivingEntity victim : this.everyone(null)) {
                this.particleLine(THREAD, this.position().add(0.0D, 2.6D, 0.0D), victim.position().add(0.0D, 1.0D, 0.0D), 0.4D);
            }
        }
        if (tick == 30) {
            for (LivingEntity victim : this.everyone(null)) {
                this.drawIn(victim);
            }
            this.playSound(ModSounds.THREAD_YANK.get(), 3.0F, 0.9F);
        } else if (tick == 40) {
            DeathSigil.disc(this.level, this, this.castPos, 10.0F, this.tell(32), this.power(14.0F), DeathSigil.TOLL);
        } else if (tick == 72) {
            DeathSigil.ring(this.level, this, this.castPos, 10.0F, 32.0F, this.tell(30), this.power(14.0F), DeathSigil.TOLL);
        } else if (tick == 102) {
            DeathSigil.disc(this.level, this, this.castPos, 6.0F, this.tell(28), this.power(14.0F), DeathSigil.TOLL);
            DeathSigil.ring(this.level, this, this.castPos, 14.0F, 32.0F, this.tell(28), this.power(14.0F), DeathSigil.TOLL).quiet();
        }
    }

    /** Hauls someone in to her feet, whatever they wear; it does not hurt, what follows does. */
    private void drawIn(LivingEntity victim) {
        Vec3 to = this.position().subtract(victim.position()).multiply(1.0D, 0.0D, 1.0D);
        double flat = to.length();
        if (flat < 7.0D || flat > 36.0D) {
            return;
        }
        Vec3 dir = to.scale(1.0D / flat);
        double strength = Math.min(3.2D, 0.5D + (flat - 6.0D) * 0.14D);
        victim.setDeltaMovement(dir.x * strength, 0.42D, dir.z * strength);
        victim.hasImpulse = true;
        victim.hurtMarked = true;
        this.particleLine(THREAD, this.position().add(0.0D, 2.6D, 0.0D), victim.position().add(0.0D, 1.0D, 0.0D), 0.25D);
    }

    // ---- fifth phase

    /** The last change: she is hauled up once more, and what the veil hid is no longer only in her face. */
    private void apotheosis(int tick) {
        Vec3 chest = this.position().add(0.0D, 2.0D, 0.0D);
        if (tick < APOTHEOSIS_BURST) {
            if (tick % 3 == 0) {
                this.threadsFromAbove(this.position(), 2.0D);
            }
            this.particles(CRIMSON, chest, 3, 1.0D, 1.5D, 0.0D);
            return;
        }
        if (tick != APOTHEOSIS_BURST) {
            return;
        }
        this.entityData.set(SUNDERED, true);
        this.entityData.set(ETERNAL, true);
        this.applyEternal();
        // The last phase always opens with eternity.
        this.encore = GoddessAction.ETERNITY;
        this.playSound(ModSounds.REQUIEM_RELEASE.get(), 6.0F, 0.7F);
        this.particles(ParticleTypes.LARGE_SMOKE, chest, 160, 2.5D, 2.5D, 0.25D);
        this.particles(CRIMSON, chest, 220, 5.0D, 2.5D, 0.0D);
        this.particles(THREAD, chest.add(0.0D, 5.0D, 0.0D), 160, 0.8D, 5.0D, 0.0D);
        for (LivingEntity victim : this.level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(10.0D),
                e -> e != this && e.isAlive())) {
            Vec3 away = victim.position().subtract(this.position());
            if (DeathMagic.strike(this, this, victim, this.power(8.0F)) && victim.isAlive()) {
                victim.knockback(2.8D, -away.x, -away.z);
                victim.hurtMarked = true;
            }
        }
        DeathSigil.ring(this.level, this, this.position(), 8.0F, 17.0F, 28, this.power(11.0F), DeathSigil.TOLL);
        this.witherAround(18.0D);
    }

    /**
        * Eternity, the first of her two last attacks. She rises, and the whole stage is ruled into bars
        * four times over, each rule laid across the gaps of the one before, while stones fall on whoever
        * she is pressing. Then the requiem: everything, except two lights.
        */
    private void eternity(int tick, @Nullable LivingEntity target) {
        if (tick == 1) {
            this.skyBase = DeathMagic.ground(this.level, this.position());
        }
        if (tick < ETERNITY_DESCEND) {
            this.setNoGravity(true);
            double lift = Mth.clamp((this.skyBase.y + SKY_HEIGHT - this.getY()) * 0.15D, -0.4D, 0.4D);
            this.setDeltaMovement(0.0D, lift, 0.0D);
        } else {
            this.setNoGravity(false);
        }
        switch (tick) {
            case 40 -> this.bars(0.0F, 0.0F);
            case 66 -> this.bars(90.0F, 3.0F);
            case 92 -> this.bars(45.0F, 0.0F);
            case 118 -> this.bars(135.0F, 3.0F);
            case 150 -> {
                this.playSound(ModSounds.REQUIEM_CHARGE.get(), 6.0F, HASTE);
                this.requiem(target);
            }
            default -> {
            }
        }
        // The stones stop before the requiem: its two lights are the only ground left, and must stay ground.
        if (tick >= 46 && tick <= 144 && (tick - 46) % 14 == 0) {
            Vec3 gap = this.skyBase.add(0.0D, SKY_CEILING, 0.0D);
            this.atEach(target, victim -> {
                if (victim != null) {
                    this.meteor(gap, victim.position(), 3.0F);
                }
            });
        }
    }

    /** Nine walls across the whole stage, with gaps as wide as the walls. */
    private void bars(float turn, float shift) {
        float yaw = this.castYaw + turn;
        Vec3 along = direction(yaw);
        Vec3 across = direction(yaw + 90.0F);
        for (int k = -4; k <= 4; k++) {
            Vec3 from = this.skyBase.add(across.scale(k * 6.0D + shift)).subtract(along.scale(27.0D));
            DeathSigil sigil = DeathSigil.line(this.level, this, new Vec3(from.x, this.skyBase.y, from.z), yaw, 54.0F, 3.0F,
                    this.tell(28), this.power(12.0F), DeathSigil.PILLAR);
            if (k != 0) {
                sigil.quiet();
            }
        }
    }

    /**
        * A thousand deaths, the second. Everything she has, at once: the orbs of the dance wheeling one
        * way and then the other, the tolls rolling out from her and back in, a volley of lances for each
        * player, and the dead under it all at the end.
        */
    private void thousandDeaths(int tick, @Nullable LivingEntity target) {
        if (tick >= 36 && tick <= 200 && tick % 4 == 0) {
            // Out for the first half, back for the second.
            float swept = tick < 118 ? (tick - 36) * 3.0F : 246.0F - (tick - 118) * 3.0F;
            Vec3 from = this.position().add(0.0D, 1.3D, 0.0D);
            for (int arm = 0; arm < 5; arm++) {
                Vec3 dir = direction(this.castYaw + swept + arm * 72.0F);
                DeathBolt.orb(this.level, this, from.add(dir.scale(1.2D)), dir, this.swift(0.4F), this.power(6.0F));
            }
        }
        for (int pass = 0; pass < 2; pass++) {
            int first = pass == 0 ? 40 : 120;
            int wave = (tick - first) / 10;
            if (tick >= first && (tick - first) % 10 == 0 && wave < 5) {
                // The second time the rings close in instead.
                float inner = (pass == 0 ? wave : 4 - wave) * 5.0F;
                if (inner == 0.0F) {
                    DeathSigil.disc(this.level, this, this.castPos, 5.0F, this.tell(24), this.power(10.0F), DeathSigil.TOLL);
                } else {
                    DeathSigil.ring(this.level, this, this.castPos, inner, inner + 5.0F, this.tell(24), this.power(10.0F), DeathSigil.TOLL);
                }
            }
        }
        int count = 8 + 3 * Math.max(0, this.prey.size() - 1);
        int index = (tick - 150) / 4;
        if (tick >= 150 && (tick - 150) % 4 == 0 && index < count) {
            this.formLance(index, count, this.preyAt(index, target));
        }
        if (tick == 206) {
            this.fissures(target);
        }
    }

    // ---- fifth phase: the sky torn open

    /** Hangs her so far above the ground she left, or lets her down again. */
    private void hang(boolean up, double height) {
        if (!up) {
            this.setNoGravity(false);
            return;
        }
        this.setNoGravity(true);
        double lift = Mth.clamp((this.skyBase.y + height - this.getY()) * 0.15D, -0.4D, 0.4D);
        this.setDeltaMovement(0.0D, lift, 0.0D);
    }

    private void faceCast() {
        this.setYRot(this.castYaw);
        this.setXRot(0.0F);
        this.yBodyRot = this.castYaw;
        this.yHeadRot = this.castYaw;
    }

    /**
     * The sundering. She lifts one hand and the sky comes apart along it, and there is an eye behind
     * the sky. Under it nothing that cheats death is allowed: every totem burns. Then she snaps her
     * fingers, and half of every heart on the stage is stone.
     */
    private void sundering(int tick) {
        if (tick <= SUNDER_RELEASE) {
            this.holdStage();
        }
        if (tick == 1) {
            this.clearMagic();
            this.skyBase = DeathMagic.ground(this.level, this.position());
            this.burning.clear();
        }
        this.hang(tick < SUNDER_BURST, 2.6D);
        this.faceCast();
        Vec3 hand = this.position().add(direction(this.yBodyRot + 90.0F).scale(-0.9D)).add(0.0D, 5.3D, 0.0D);
        if (tick < SUNDER_TEAR) {
            if (tick % 3 == 0) {
                this.threadsFromAbove(this.position(), 2.2D);
            }
            // A seam of light climbing from her hand to where the sky will give.
            if (tick > 16 && tick % 2 == 0) {
                double reach = (tick - 16) / (double) (SUNDER_TEAR - 16) * SKY_CEILING;
                this.particleLine(CRIMSON, hand, hand.add(0.0D, reach, 0.0D), 1.1D);
            }
        } else if (tick == SUNDER_TEAR) {
            this.entityData.set(SUNDERED, true);
            this.applySundered();
            // The fifth phase always opens with the hands.
            this.encore = GoddessAction.STRIKE_OF_LIFE_AND_DEATH;
            this.playSound(ModSounds.SKY_TEAR.get(), 12.0F, 1.0F);
            this.particles(ParticleTypes.LARGE_SMOKE, hand, 60, 0.5D, 0.5D, 0.1D);
            this.particles(CRIMSON, hand.add(0.0D, SKY_CEILING * 0.5D, 0.0D), 260, 1.2D, SKY_CEILING * 0.5D, 0.0D);
        }
        if (tick == SUNDER_TOTEMS) {
            this.burnTotems();
        } else if (tick > SUNDER_TOTEMS && tick <= SUNDER_TOTEMS + 44) {
            this.totemFire(tick - SUNDER_TOTEMS);
        }
        if (tick == SUNDER_SNAP) {
            this.snap(hand);
        } else if (tick == SUNDER_BURST) {
            this.sunderBurst();
        }
    }

    /** Every Totem of Undying carried by anyone on the stage is taken at once. */
    private void burnTotems() {
        if (!GoddessConfig.SUNDERED_BURNS_TOTEMS.get()) {
            return;
        }
        for (Player player : this.level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(HOLD_RANGE),
                GoddessOfDeath::isFair)) {
            int burnt = HeartToll.burnTotems(player);
            if (burnt <= 0) {
                continue;
            }
            this.burning.put(player.getUUID(), burnt);
            this.level.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.TOTEM_BURN.get(),
                    SoundSource.HOSTILE, 2.5F, 1.0F);
            player.displayClientMessage(Component.translatable("message.deathgoddess.totems_burnt")
                    .withStyle(ChatFormatting.DARK_RED), true);
            this.particles(TOTEM_FIRE, player.position().add(0.0D, 1.0D, 0.0D), 40, 0.35D, 0.5D, 0.0D);
        }
    }

    /** What is left of them goes up in red: three threads of it wound round each player, closing as they rise. */
    private void totemFire(int step) {
        for (UUID id : this.burning.keySet()) {
            Player player = this.level.getPlayerByUUID(id);
            if (player == null) {
                continue;
            }
            double radius = 1.1D - step * 0.02D;
            double height = 0.1D + step * 0.062D;
            for (int strand = 0; strand < 3; strand++) {
                double angle = step * 0.42D + strand * Math.PI * 2.0D / 3.0D;
                Vec3 at = player.position().add(Math.cos(angle) * radius, height, Math.sin(angle) * radius);
                this.particles(TOTEM_FIRE, at, 2, 0.03D, 0.03D, 0.0D);
                if (step % 3 == strand) {
                    this.particles(TOTEM_CINDER, at, 1, 0.05D, 0.05D, 0.0D);
                }
            }
            if (step % 5 == 0) {
                this.particles(ParticleTypes.SMOKE, player.position().add(0.0D, height, 0.0D), 3, 0.2D, 0.1D, 0.01D);
            }
            if (step == 44) {
                // Gone: a last breath of it overhead.
                Vec3 crown = player.position().add(0.0D, 2.9D, 0.0D);
                this.particles(TOTEM_FIRE, crown, 50, 0.4D, 0.3D, 0.0D);
                this.particles(TOTEM_CINDER, crown, 30, 0.7D, 0.5D, 0.0D);
                this.particles(ParticleTypes.LARGE_SMOKE, crown, 8, 0.3D, 0.2D, 0.02D);
            }
        }
        if (step >= 44) {
            this.burning.clear();
        }
    }

    /** One snap of her fingers, and a share of every heart on the stage is burnt to stone. */
    private void snap(Vec3 hand) {
        this.playSound(ModSounds.FINGER_SNAP.get(), 12.0F, 1.0F);
        this.particles(CRIMSON, hand, 40, 0.25D, 0.25D, 0.0D);
        this.particles(ParticleTypes.FLASH, hand, 1, 0.0D, 0.0D, 0.0D);
        float share = GoddessConfig.SUNDERED_HEART_LOSS.get().floatValue();
        for (Player player : this.level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(HOLD_RANGE),
                GoddessOfDeath::isFair)) {
            if (player instanceof ServerPlayer server && HeartToll.burn(server, share)) {
                Vec3 chest = player.position().add(0.0D, 1.1D, 0.0D);
                this.particles(TOTEM_FIRE, chest, 26, 0.3D, 0.35D, 0.0D);
                this.particles(ParticleTypes.SMOKE, chest, 10, 0.2D, 0.3D, 0.02D);
            }
        }
    }

    /** The stage is let go as at the unveiling: a shove that harms nobody, and a toll to outrun. */
    private void sunderBurst() {
        Vec3 chest = this.position().add(0.0D, 2.0D, 0.0D);
        this.particles(ParticleTypes.LARGE_SMOKE, chest, 160, 2.5D, 2.0D, 0.2D);
        this.particles(CRIMSON, chest, 240, 5.0D, 2.5D, 0.0D);
        this.playSound(ModSounds.REQUIEM_RELEASE.get(), 6.0F, 0.75F);
        for (LivingEntity victim : this.level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(12.0D),
                e -> e != this && e.isAlive())) {
            Vec3 away = victim.position().subtract(this.position()).multiply(1.0D, 0.0D, 1.0D);
            if (away.lengthSqr() < 1.0E-4D) {
                away = direction(this.yBodyRot);
            }
            away = away.normalize();
            victim.setDeltaMovement(away.x * 1.8D, 0.5D, away.z * 1.8D);
            victim.hasImpulse = true;
            victim.hurtMarked = true;
        }
        DeathSigil.ring(this.level, this, this.skyBase, 9.0F, 19.0F, 36, this.power(11.0F), DeathSigil.TOLL);
        this.witherAround(19.0D);
    }

    /**
     * The Strike of Life and Death. Two hands come down out of the torn sky, the pale one and the
     * black one, and she rises between them and conducts: every beat of her own hands is a palm on
     * the ground somewhere on the field, the left hand's wherever it falls, the right hand's on someone.
     * At the end both come down together.
     */
    private void strikeOfLifeAndDeath(int tick, @Nullable LivingEntity target) {
        if (tick == 1) {
            this.skyBase = DeathMagic.ground(this.level, this.position());
            for (int kind = 0; kind < this.skyHands.length; kind++) {
                this.skyHands[kind] = SkyHand.descend(this.level, this, this.skyBase, this.castYaw, kind);
            }
        }
        this.hang(tick < STRIKE_DESCEND, SKY_HEIGHT + 2.0D);
        int beat = tick + STRIKE_LEAD - STRIKE_FIRST;
        if (beat >= 0 && beat % STRIKE_BEAT == 0 && beat / STRIKE_BEAT < STRIKE_COUNT) {
            int count = beat / STRIKE_BEAT;
            int kind = count % 2;
            LivingEntity victim = kind == SkyHand.DEATH ? this.preyAt(count / 2, target) : null;
            this.strikeWith(kind, victim != null ? victim.position() : this.somewhere(STRIKE_FIELD - SkyHand.RADIUS));
        } else if (tick == STRIKE_FINALE - STRIKE_LEAD) {
            // Both at once: one on whoever she is pressing, the other on whoever is next, or close beside.
            LivingEntity first = this.preyAt(0, target);
            LivingEntity second = this.preyAt(1, target);
            Vec3 one = first != null ? first.position() : this.aimPoint();
            Vec3 other = second != null && second != first ? second.position()
                    : one.add(direction(this.random.nextFloat() * 360.0F).scale(SkyHand.RADIUS * 1.7D));
            this.strikeWith(SkyHand.DEATH, one);
            this.strikeWith(SkyHand.LIFE, other);
        } else if (tick == STRIKE_FINALE + 10) {
            for (SkyHand hand : this.skyHands) {
                if (hand != null) {
                    hand.leave();
                }
            }
        }
    }

    /** A point on the field within so far of its middle, anywhere at all. */
    private Vec3 somewhere(double radius) {
        double angle = this.random.nextDouble() * Math.PI * 2.0D;
        double distance = Math.sqrt(this.random.nextDouble()) * radius;
        return this.skyBase.add(Math.cos(angle) * distance, 0.0D, Math.sin(angle) * distance);
    }

    private void strikeWith(int kind, Vec3 at) {
        // Never beyond the field: sixty blocks across, and each palm ten.
        Vec3 from = at.subtract(this.skyBase).multiply(1.0D, 0.0D, 1.0D);
        double limit = STRIKE_FIELD - SkyHand.RADIUS;
        if (from.lengthSqr() > limit * limit) {
            from = from.normalize().scale(limit);
        }
        Vec3 ground = DeathMagic.ground(this.level, new Vec3(this.skyBase.x + from.x, at.y, this.skyBase.z + from.z));
        int lead = this.pace(STRIKE_LEAD);
        DeathSigil.disc(this.level, this, ground, SkyHand.RADIUS, lead, this.power(13.0F), DeathSigil.PILLAR).quiet();
        SkyHand hand = this.skyHands[kind];
        if (hand != null && !hand.isRemoved()) {
            hand.strike(ground, lead);
        }
    }

    /**
     * The Punishment of the Five. She comes apart, and stands up again behind the field the size of
     * the sky, from the waist up; below that there is nothing to her. Five of her arms come down
     * across the field one after another, then all five together. The sixth has gone up into the
     * rift, and what it brings back is a piece of the sky, which she lets fall in the middle.
     */
    private void punishmentOfTheFive(int tick) {
        if (tick == 1) {
            this.fiveCenter = DeathMagic.ground(this.level, this.castPos);
        }
        this.faceCast();
        Vec3 ahead = direction(this.castYaw);
        Vec3 seat = this.fiveCenter.subtract(ahead.scale(GIANT_DISTANCE));
        if (tick < FIVE_VANISH) {
            this.particles(ParticleTypes.LARGE_SMOKE, this.position().add(0.0D, 1.8D, 0.0D), 8, 0.4D, 1.3D, 0.02D);
            this.particles(CRIMSON, this.position().add(0.0D, 2.0D + tick * 0.2D, 0.0D), 6, 0.5D, 1.0D, 0.0D);
        } else if (tick == FIVE_VANISH) {
            Vec3 floor = DeathMagic.ground(this.level, seat);
            this.teleportTo(floor.x, floor.y, floor.z);
            this.setDeltaMovement(Vec3.ZERO);
        } else if (tick == GIANT_FROM) {
            this.playSound(ModSounds.GIANT_RISE.get(), 12.0F, 1.0F);
        } else if (tick == FIVE_RETURN) {
            this.teleportTo(this.castPos.x, this.castPos.y, this.castPos.z);
            this.setDeltaMovement(Vec3.ZERO);
            this.playSound(ModSounds.VEIL_STEP.get(), 3.0F, 0.8F);
            this.particles(ParticleTypes.LARGE_SMOKE, this.castPos.add(0.0D, 1.8D, 0.0D), 40, 0.5D, 1.3D, 0.03D);
        }
        if (tick > GIANT_FROM && tick < GIANT_UNTIL && tick % 2 == 0) {
            // Where the rest of her ought to be: smoke, pouring off the edge of what there is.
            this.particles(ParticleTypes.CAMPFIRE_COSY_SMOKE, seat.add(0.0D, 1.0D, 0.0D), 3, 6.0D, 0.6D, 0.01D);
        }
        // The five, outermost first, each across the whole field; the gaps between them are the only ground.
        int blow = tick + 30 - FIVE_FIRST_BLOW;
        if (blow >= 0 && blow % FIVE_BLOW_EVERY == 0 && blow / FIVE_BLOW_EVERY < 5) {
            int[] order = {-2, 2, -1, 1, 0};
            this.fiveBlow(seat, order[blow / FIVE_BLOW_EVERY] * 18.0F, 30, true);
        } else if (tick == FIVE_RAKE - 36) {
            // And once more with all five at once, laid across the gaps of the first.
            float side = this.random.nextBoolean() ? 1.0F : -1.0F;
            for (int i = -2; i <= 2; i++) {
                this.fiveBlow(seat, side * (i * 18.0F + 9.0F), 36, i == 0);
            }
        }
        if (tick == SHARD_TORN) {
            int lands = this.pace(SHARD_LANDS - SHARD_TORN);
            Vec3 from = seat.add(ahead.scale(3.0D)).add(0.0D, SKY_CEILING + 4.0D, 0.0D);
            Vec3 hold = seat.add(ahead.scale(9.0D)).add(0.0D, 33.0D, 0.0D);
            SkyShard.tear(this.level, this, this.fiveCenter, from, hold, this.pace(SHARD_HELD - SHARD_TORN),
                    this.pace(SHARD_THROWN - SHARD_TORN), lands, 11.0F);
            DeathSigil.disc(this.level, this, this.fiveCenter, SHARD_RADIUS, lands, this.power(26.0F), DeathSigil.TOLL).quiet();
            this.level.playSound(null, from.x, from.y - 12.0D, from.z, ModSounds.SHARD_TEAR.get(), SoundSource.HOSTILE, 14.0F, 1.0F);
        } else if (tick == SHARD_LANDS - 12) {
            // What it throws up when it lands rolls on outward, for whoever thought the edge of it was far enough.
            DeathSigil.ring(this.level, this, this.fiveCenter, SHARD_RADIUS, SHARD_RADIUS + 11.0F, this.pace(34),
                    this.power(13.0F), DeathSigil.TOLL);
        } else if (tick == SHARD_LANDS) {
            DeathMagic.blightDisc(this.level, this, this.fiveCenter, SHARD_RADIUS);
            for (LivingEntity victim : this.level.getEntitiesOfClass(LivingEntity.class,
                    new AABB(this.fiveCenter, this.fiveCenter).inflate(SHARD_RADIUS + 14.0D, 8.0D, SHARD_RADIUS + 14.0D),
                    e -> e != this && e.isAlive())) {
                // Even those it missed are thrown off their feet.
                Vec3 away = victim.position().subtract(this.fiveCenter).multiply(1.0D, 0.0D, 1.0D);
                double flat = away.length();
                if (flat > SHARD_RADIUS + 14.0D || victim instanceof Player player && !isFair(player)) {
                    continue;
                }
                away = flat < 0.1D ? ahead : away.scale(1.0D / flat);
                victim.setDeltaMovement(away.x * 1.3D, 0.62D, away.z * 1.3D);
                victim.hasImpulse = true;
                victim.hurtMarked = true;
            }
        }
    }

    /** One arm: a strip seven blocks wide from where she rises to the far edge of the field. */
    private void fiveBlow(Vec3 seat, float turn, int warning, boolean loud) {
        float yaw = this.castYaw + turn;
        Vec3 from = seat.add(direction(yaw).scale(8.0D));
        DeathSigil sigil = DeathSigil.line(this.level, this, new Vec3(from.x, this.fiveCenter.y, from.z), yaw, 56.0F, 7.0F,
                this.pace(warning), this.power(15.0F), DeathSigil.BLADE);
        if (!loud) {
            sigil.quiet();
        }
    }

    /**
     * The Gaze of the Beyond. She goes up to the rift and asks, and the eye looks down: where it
     * looks there is a column of light, and nothing lives in it. It follows whoever she is pressing,
     * and then there are two of them, and three. Every so often it blinks, and the ground round each
     * gaze answers. When it has seen enough it weeps, once, and what it weeps is a stone.
     */
    private void gazeOfTheBeyond(int tick, @Nullable LivingEntity target) {
        if (tick == 1) {
            this.skyBase = DeathMagic.ground(this.level, this.position());
            this.eyeBeams.clear();
        }
        this.hang(tick < BEYOND_DESCEND, SKY_HEIGHT + 4.0D);
        if (tick == 30 || tick == 86 || tick == 142) {
            this.openGaze((tick - 30) / 56, target, this.pace(BEYOND_BEAMS_END - tick));
        }
        if (tick >= 104 && tick <= 236 && (tick - 104) % 44 == 0) {
            // The blink.
            boolean first = true;
            for (EyeBeam beam : this.eyeBeams) {
                if (beam.isRemoved() || !beam.burning()) {
                    continue;
                }
                DeathSigil sigil = DeathSigil.ring(this.level, this, beam.position(), 4.0F, 10.0F, this.tell(26),
                        this.power(10.0F), DeathSigil.TOLL);
                if (!first) {
                    sigil.quiet();
                }
                first = false;
            }
        }
        if (tick == BEYOND_TEAR) {
            int fall = this.pace(44);
            Vec3 gap = this.skyBase.add(0.0D, SKY_CEILING, 0.0D);
            Meteor.fall(this.level, this, gap, this.skyBase, fall, 9.0F, this.power(16.0F));
            for (int wave = 0; wave < 3; wave++) {
                DeathSigil sigil = DeathSigil.ring(this.level, this, this.skyBase, 9.0F + wave * 8.0F, 17.0F + wave * 8.0F,
                        fall + (wave + 1) * 8, this.power(12.0F), DeathSigil.TOLL);
                if (wave > 0) {
                    sigil.quiet();
                }
            }
        }
    }

    private void openGaze(int index, @Nullable LivingEntity target, int life) {
        int warmup = this.tell(30);
        float damage = this.power(8.0F);
        LivingEntity victim = index == 0 || index < this.prey.size() ? this.preyAt(index, target) : null;
        EyeBeam beam;
        if (victim != null) {
            // It opens a little way off, so that nobody is standing in it when it does.
            Vec3 at = victim.position().add(direction(this.random.nextFloat() * 360.0F).scale(7.0D));
            beam = EyeBeam.hunt(this.level, this, at, victim, warmup, life, 3.0F, 0.225D, damage);
        } else {
            // Nobody else to look at: it walks the field instead, one way near the middle, the other way further out.
            beam = EyeBeam.orbit(this.level, this, this.skyBase, index == 1 ? 12.0D : 22.0D, this.castYaw + index * 137.0F,
                    index == 1 ? 1.05F : -0.6F, warmup, life, 3.0F, damage);
        }
        this.eyeBeams.add(beam);
    }

    // ---- thrown magic

    private void crescents(float[] offsets) {
        float yaw = this.aimYaw();
        Vec3 from = this.position().add(0.0D, 0.4D, 0.0D);
        for (float offset : offsets) {
            Vec3 dir = direction(yaw + offset);
            DeathBolt.crescent(this.level, this, from.add(dir.scale(1.4D)), dir, this.swift(0.85F), this.power(9.0F));
        }
        this.playSound(ModSounds.BLADE_WAVE.get(), 2.0F, 1.1F);
    }

    private void formLance(int index, int count, @Nullable LivingEntity target) {
        Vec3 right = direction(this.yBodyRot + 90.0F);
        double side = index - (count - 1) / 2.0D;
        Vec3 at = this.haloCenter().add(right.scale(side * 1.15D)).add(0.0D, 1.5D - Math.abs(side) * 0.3D, 0.0D);
        Vec3 fallback = this.aimPoint().add(0.0D, 1.0D, 0.0D).subtract(at);
        DeathBolt.lance(this.level, this, at, target, fallback, this.tell(26), this.swift(2.2F), this.power(7.0F));
        this.playSound(ModSounds.LANCE_FORM.get(), 1.2F, 0.8F + index * 0.06F);
    }

    private void danseStep(int step, int arms) {
        Vec3 from = this.position().add(0.0D, 1.3D, 0.0D);
        for (int arm = 0; arm < arms; arm++) {
            Vec3 dir = direction(this.castYaw + step * 7.0F + arm * 360.0F / arms);
            DeathBolt.orb(this.level, this, from.add(dir.scale(1.2D)), dir, this.swift(0.4F), this.power(6.0F));
        }
    }

    // ---- phase change

    private void phaseBurst() {
        this.entityData.set(ENRAGED, true);
        this.applyRage();
        this.particles(ParticleTypes.LARGE_SMOKE, this.position().add(0.0D, 2.0D, 0.0D), 80, 1.5D, 1.5D, 0.15D);
        this.particles(CRIMSON, this.position().add(0.0D, 2.0D, 0.0D), 120, 3.0D, 1.5D, 0.0D);
        for (LivingEntity victim : this.level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(8.0D),
                e -> e != this && e.isAlive())) {
            Vec3 away = victim.position().subtract(this.position());
            if (DeathMagic.strike(this, this, victim, this.power(6.0F)) && victim.isAlive()) {
                victim.knockback(2.0D, -away.x, -away.z);
                victim.hurtMarked = true;
            }
        }
        this.witherAround(12.0D);
    }

    private void finalActBurst() {
        this.entityData.set(FINAL_ACT, true);
        // The third phase always opens with the ground.
        this.encore = GoddessAction.GRASP_OF_THE_DEAD;
        this.applyFinalAct();
        Vec3 chest = this.position().add(0.0D, 2.0D, 0.0D);
        this.particles(ParticleTypes.LARGE_SMOKE, chest, 120, 2.0D, 2.0D, 0.2D);
        this.particles(CRIMSON, chest, 160, 4.0D, 2.0D, 0.0D);
        this.particles(THREAD, chest.add(0.0D, 5.0D, 0.0D), 120, 0.6D, 5.0D, 0.0D);
        for (LivingEntity victim : this.level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(10.0D),
                e -> e != this && e.isAlive())) {
            Vec3 away = victim.position().subtract(this.position());
            if (DeathMagic.strike(this, this, victim, this.power(8.0F)) && victim.isAlive()) {
                victim.knockback(2.6D, -away.x, -away.z);
                victim.hurtMarked = true;
            }
        }
        // Those thrown clear still have the toll to outrun.
        DeathSigil.ring(this.level, this, this.position(), 8.0F, 15.0F, 28, this.power(10.0F), DeathSigil.TOLL);
        this.witherAround(16.0D);
    }

    /** The colours only matter to a client that draws the vanilla bar; hers is drawn by {@code GoddessBossBar}. */
    private void applyUnveiled() {
        this.bossEvent.setColor(BossEvent.BossBarColor.WHITE);
    }

    private void applySundered() {
        this.bossEvent.setColor(BossEvent.BossBarColor.BLUE);
    }

    private void applyEternal() {
        this.bossEvent.setColor(BossEvent.BossBarColor.YELLOW);
    }

    private void applyFinalAct() {
        this.bossEvent.setColor(BossEvent.BossBarColor.PURPLE);
AttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null && speed.getModifier(FINAL_SPEED_ID) == null) {
            speed.addPermanentModifier(new AttributeModifier(FINAL_SPEED_ID, "Goddess final act", 0.2D,
                    AttributeModifier.Operation.MULTIPLY_BASE));
        }
    }

    private void applyRage() {
        // On her Stage the air is her own colour already, and the world around it is there to be seen.
        this.bossEvent.setCreateWorldFog(!StageGate.isStage(this.level));
        AttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null && speed.getModifier(RAGE_SPEED_ID) == null) {
            speed.addPermanentModifier(new AttributeModifier(RAGE_SPEED_ID, "Goddess rage", 0.3D,
                    AttributeModifier.Operation.MULTIPLY_BASE));
        }
    }

    private void particles(ParticleOptions type, Vec3 at, int count, double spreadXZ, double spreadY, double speed) {
        if (this.level instanceof ServerLevel server) {
            server.sendParticles(type, at.x, at.y, at.z, count, spreadXZ, spreadY, spreadXZ, speed);
        }
    }

    private void particleLine(ParticleOptions type, Vec3 from, Vec3 to, double step) {
        if (this.level instanceof ServerLevel server) {
            Vec3 delta = to.subtract(from);
            int count = Math.min(120, (int) (delta.length() / step));
            for (int i = 0; i <= count; i++) {
                Vec3 p = from.add(delta.scale(i / (double) Math.max(1, count)));
                server.sendParticles(type, p.x, p.y, p.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            }
        }
    }

    // ------------------------------------------------------------------ ticking

    @Override
    public void tick() {
        super.tick();
        if (this.level.isClientSide) {
            if (this.isAlive()) {
                this.idleAnim.startIfStopped(this.tickCount);
            }
            if (this.getAction() != GoddessAction.NONE) {
                // The same clock as on the server, which in the third phase counts one tick in six double.
                this.clientActionTicks += this.hastened(this.getAction()) && this.tickCount % HASTE_EVERY == 0 ? 2 : 1;
            }
            if (this.tickCount < 3 && this.isFinalAct() && this.getAction() != GoddessAction.FINAL_ACT) {
                // Already transformed when this client first saw her: nothing grows in a second time.
                this.finalActTicks = 10000;
            }
            this.finalActTicks = this.isFinalAct() ? Math.min(this.finalActTicks + 1, 10000) : 0;
            if (this.tickCount < 3 && this.getAction() != GoddessAction.UNVEILING && this.getAction() != GoddessAction.APOTHEOSIS
                    && this.getAction() != GoddessAction.SUNDERING) {
                this.unveiledTicks = this.isUnveiled() ? 10000 : 0;
                this.sunderedTicks = this.isSundered() ? 10000 : 0;
                this.eternalTicks = this.isEternal() ? 10000 : 0;
            }
            this.unveiledTicks = this.isUnveiled() ? Math.min(this.unveiledTicks + 1, 10000) : 0;
            this.sunderedTicks = this.isSundered() ? Math.min(this.sunderedTicks + 1, 10000) : 0;
            this.eternalTicks = this.isEternal() ? Math.min(this.eternalTicks + 1, 10000) : 0;
this.clientEffects();
        } else if (this.isAlive() && this.tickCount % 34 == 0 && this.getDeltaMovement().horizontalDistanceSqr() > 0.001D) {
            this.playSound(ModSounds.GLIDE.get(), 0.5F, 0.9F + this.random.nextFloat() * 0.2F);
        }
    }

    private void clientEffects() {
        Vec3 back = direction(this.yBodyRot).scale(-0.45D);
        Vec3 right = direction(this.yBodyRot + 90.0F);
        double hx = this.getX() + back.x;
        double hy = this.getY() + 3.55D;
        double hz = this.getZ() + back.z;
        GoddessAction action = this.getAction();
        if (this.isAlive() && this.tickCount % (this.isEnraged() ? 2 : 4) == 0) {
            // Smoke curling between the eyes.
            double side = (this.random.nextDouble() - 0.5D) * 3.0D;
            this.level.addParticle(ParticleTypes.SMOKE, hx + right.x * side, hy + this.random.nextDouble() * 1.4D - 0.4D,
                    hz + right.z * side, 0.0D, 0.01D, 0.0D);
        }
        if (this.isAlive() && this.isFinalAct()) {
            // Dust shaken loose from the threads now that they are taut.
            this.level.addParticle(THREAD, this.getRandomX(1.2D), this.getY() + 4.0D + this.random.nextDouble() * 5.0D,
                    this.getRandomZ(1.2D), 0.0D, -0.05D, 0.0D);
        }
        if (action == GoddessAction.FALLING_SKY && this.clientActionTicks > 20) {
            // What holds her up: light drawn out of her into the gap above.
            for (int i = 0; i < 3; i++) {
                this.level.addParticle(CRIMSON, this.getRandomX(0.9D), this.getY() + 3.0D + this.random.nextDouble() * 30.0D,
                        this.getRandomZ(0.9D), 0.0D, 0.0D, 0.0D);
            }
        }
        boolean gazing = action == GoddessAction.GAZE && this.clientActionTicks < GAZE_RELEASE;
        boolean requiem = action == GoddessAction.REQUIEM && this.clientActionTicks < 50;
        if (gazing || requiem) {
            // Light being drawn into the halo while the spell builds.
            for (int i = 0; i < 2; i++) {
                double angle = this.random.nextDouble() * Math.PI * 2.0D;
                double radius = 2.5D + this.random.nextDouble() * 1.5D;
                double px = hx + right.x * Math.cos(angle) * radius;
                double py = hy + Math.sin(angle) * radius;
                double pz = hz + right.z * Math.cos(angle) * radius;
                this.level.addParticle(CRIMSON, px, py, pz, 0.0D, 0.0D, 0.0D);
            }
        } else if (action != GoddessAction.NONE && action != GoddessAction.SWEEP && action != GoddessAction.SPAWN) {
            // Ash and embers lifting off the ground around her while she casts.
            boolean ember = this.random.nextBoolean();
            this.level.addParticle(ember ? CRIMSON : ParticleTypes.SMOKE, this.getRandomX(1.8D),
                    this.getY() + this.random.nextDouble() * (ember ? 2.5D : 0.6D), this.getRandomZ(1.8D), 0.0D, 0.05D, 0.0D);
        }
        if (this.isAlive() && this.isUnveiled() && this.tickCount % (this.isEternal() ? 2 : 4) == 0) {
            // What is behind the veil leaks.
            Vec3 face = direction(this.yBodyRot).scale(0.25D);
            this.level.addParticle(ParticleTypes.SMOKE, this.getX() + face.x + (this.random.nextDouble() - 0.5D) * 0.3D,
                    this.getY() + 3.15D + this.random.nextDouble() * 0.4D, this.getZ() + face.z + (this.random.nextDouble() - 0.5D) * 0.3D,
                    0.0D, -0.02D, 0.0D);
        }
        if (this.collapseTicks() > 0 && this.dyingTicks % 2 == 0) {
            this.level.addParticle(ParticleTypes.LARGE_SMOKE, this.getRandomX(0.8D), this.getY() + this.random.nextDouble() * 2.5D,
                    this.getRandomZ(0.8D), 0.0D, 0.03D, 0.0D);
        }
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (ACTION.equals(key) && this.level.isClientSide) {
            this.clientActionTicks = 0;
            this.stopActionAnimations();
            GoddessAction action = this.getAction();
            if (action != GoddessAction.NONE) {
                this.actionAnims[action.ordinal()].start(this.tickCount);
            }
        }
    }

    private void stopActionAnimations() {
        for (AnimationState state : this.actionAnims) {
            state.stop();
        }
    }

    @Override
    protected void tickDeath() {
        this.dyingTicks++;
        // In the fifth phase the collapse waits for the cinematic: she is still on her feet until the blow lands.
        boolean finale = this.isEternal();
        if (this.level.isClientSide) {
            if (this.dyingTicks == 1) {
                this.stopActionAnimations();
            }
            if (this.dyingTicks == (finale ? FINALE_KILL : 1)) {
                this.stopActionAnimations();
                this.idleAnim.stop();
                this.deathAnim.start(this.tickCount);
            }
            return;
        }
        if (finale && this.dyingTicks < FINALE_TICKS) {
            this.holdStage();
            if (this.dyingTicks == FINALE_KILL) {
                this.playSound(ModSounds.DEATH.get(), 4.0F, 1.0F);
                this.playSound(ModSounds.LAST_LIGHT.get(), 10.0F, 1.0F);
            }
        }
        if (this.dyingTicks >= (finale ? FINALE_TICKS : DEATH_TICKS) && !this.isRemoved()) {
            HOLDING.remove(this);
            this.releaseLoot();
            this.level.broadcastEntityEvent(this, (byte) 60);
            this.remove(RemovalReason.KILLED);
        }
    }

    @Override
    public void die(DamageSource source) {
        if (!this.level.isClientSide) {
            this.entityData.set(ACTION, GoddessAction.NONE.ordinal());
            this.setNoGravity(false);
            if (this.isEternal() && this.dyingTicks == 0) {
                this.beginFinale(source);
            }
        }
        super.die(source);
    }

    /** Casts the cinematic of her death: whoever took the most off her strikes the blow, the rest run with them. */
    private void beginFinale(DamageSource source) {
        this.clearMagic();
        List<Player> near = this.level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(64.0D),
                player -> player.isAlive() && !player.isSpectator());
        near.sort(Comparator.comparingDouble(player -> -this.damageBy.getOrDefault(player.getUUID(), 0.0F)));
        Player finisher = near.isEmpty() ? null : near.get(0);
        if (source.getEntity() instanceof Player killer
                && (finisher == null || this.damageBy.getOrDefault(finisher.getUUID(), 0.0F) <= 0.0F)) {
            finisher = killer;
        }
        CompoundTag tag = new CompoundTag();
        float bearing = this.yBodyRot;
        if (finisher != null) {
            tag.putUUID("Finisher", finisher.getUUID());
            Vec3 to = finisher.position().subtract(this.position());
            if (to.horizontalDistanceSqr() > 1.0D) {
                bearing = (float) (Mth.atan2(-to.x, to.z) * Mth.RAD_TO_DEG);
            }
        }
        tag.putFloat("Bearing", bearing);
        ListTag others = new ListTag();
        for (Player player : near) {
            if (player != finisher && others.size() < 5) {
                others.add(NbtUtils.createUUID(player.getUUID()));
            }
        }
        tag.put("Others", others);
        this.entityData.set(FINALE, tag);
        // She turns to face them for it.
        this.setYRot(bearing);
        this.yBodyRot = bearing;
        this.yHeadRot = bearing;
        this.lootHeld = true;
    }

    @Override
    protected void dropAllDeathLoot(DamageSource source) {
        if (this.lootHeld && !this.lootDue) {
            this.heldLoot = source;
            return;
        }
        super.dropAllDeathLoot(source);
    }

    /** Drops what a death in the fifth phase held back, to the credit of whoever struck the last blow. */
    private void releaseLoot() {
        if (!this.lootHeld || this.lootDue) {
            return;
        }
        this.lootDue = true;
        DamageSource source = this.heldLoot != null ? this.heldLoot : DamageSource.GENERIC;
        CompoundTag finale = this.finale();
        Player finisher = finale.hasUUID("Finisher") ? this.level.getPlayerByUUID(finale.getUUID("Finisher")) : null;
        if (finisher != null) {
            this.lastHurtByPlayer = finisher;
            if (this.heldLoot == null) {
                source = DamageSource.playerAttack(finisher);
            }
        }
        if (this.lastHurtByPlayer != null) {
            // The cinematic outlasts the memory of who hurt her; without this she would drop nothing.
            this.lastHurtByPlayerTime = 100;
        }
        this.dropAllDeathLoot(source);
    }

    @Override
    public void remove(RemovalReason reason) {
        HOLDING.remove(this);
        super.remove(reason);
    }

    // ------------------------------------------------------------------ boss plumbing

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason,
                                        @Nullable SpawnGroupData data, @Nullable CompoundTag tag) {
        this.startAction(GoddessAction.SPAWN);
        return super.finalizeSpawn(level, difficulty, reason, data, tag);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        float cap = GoddessConfig.DAMAGE_CAP.get().floatValue();
        // No weapon, however absurd, takes more than the cap out of her in one blow.
        float taken = cap > 0.0F && !source.isBypassInvul() ? Math.min(amount, cap) : amount;
        if (!source.isBypassInvul() && !this.level.isClientSide) {
            taken *= 1.0F - this.resistance();
            if (!this.isEternal()) {
                // Nothing kills her before her last phase: the blow that would have leaves her a breath, and the next phase.
                taken = Math.min(taken, this.getHealth() - 1.0F);
                if (taken <= 0.0F) {
                    return false;
                }
            }
        }
        float before = this.getHealth();
        boolean hurt = super.hurt(source, taken);
        if (hurt) {
            this.countMeleeHit(source);
            if (source.getEntity() instanceof Player player && !this.level.isClientSide) {
                if (this.damageBy.size() > 64) {
                    this.damageBy.clear();
                }
                this.damageBy.merge(player.getUUID(), Math.max(0.0F, before - this.getHealth()), Float::sum);
            }
        }
        return hurt;
    }

    /** The share of every hit she shrugs off, after the cap: more with each of her last three phases. */
    private float resistance() {
        if (this.isEternal()) {
            return GoddessConfig.PHASE_5_RESISTANCE.get().floatValue();
        }
        if (this.isSundered()) {
            // Under the eye she is harder to harm than at any other time, whatever it is done with.
            return GoddessConfig.SUNDERED_RESISTANCE.get().floatValue();
        }
        if (this.isUnveiled()) {
            return GoddessConfig.PHASE_4_RESISTANCE.get().floatValue();
        }
        return this.isFinalAct() ? GoddessConfig.FINAL_ACT_RESISTANCE.get().floatValue() : 0.0F;
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        if (source == DamageSource.IN_WALL || source == DamageSource.DROWN || source == DamageSource.CRAMMING
                || source == DamageSource.CACTUS || source == DamageSource.SWEET_BERRY_BUSH) {
            return true;
        }
        if (!source.isBypassInvul()) {
            GoddessAction action = this.getAction();
            boolean vanished = action == GoddessAction.VEIL_STEP && this.actionTicks >= 6 && this.actionTicks <= 20
                    // As the giant there is nothing of her on the stage to strike.
                    || action == GoddessAction.PUNISHMENT_OF_THE_FIVE && this.actionTicks >= 14 && this.actionTicks <= FIVE_RETURN + 8;
            if (action == GoddessAction.SPAWN || action == GoddessAction.PHASE || action == GoddessAction.FINAL_ACT
                    || action == GoddessAction.UNVEILING || action == GoddessAction.APOTHEOSIS
                    || action == GoddessAction.SUNDERING || vanished) {
return true;
            }
        }
        return super.isInvulnerableTo(source);
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return effect.getEffect() != MobEffects.WITHER && effect.getEffect() != MobEffects.POISON && super.canBeAffected(effect);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Enraged", this.isEnraged());
        tag.putBoolean("FinalAct", this.isFinalAct());
        tag.putBoolean("Unveiled", this.isUnveiled());
        tag.putBoolean("Sundered", this.isSundered());
        tag.putBoolean("Eternal", this.isEternal());
        ListTag dealt = new ListTag();
        for (Map.Entry<UUID, Float> entry : this.damageBy.entrySet()) {
            CompoundTag each = new CompoundTag();
            each.putUUID("Player", entry.getKey());
            each.putFloat("Damage", entry.getValue());
            dealt.add(each);
        }
        tag.put("DamageBy", dealt);
        if (this.lootHeld && !this.lootDue) {
            // Saved in the middle of the cinematic of her death: the loot is still owed, and to whom.
            tag.put("Finale", this.finale().copy());
        }
// Read-only: what she is doing right now, for /data get and datapacks.
        tag.putString("CurrentAction", this.getAction().id());
        // Likewise read-only: whom the action is pressed on, and what a feint is about to turn into.
        StringBuilder pressed = new StringBuilder();
        for (LivingEntity each : this.prey) {
            pressed.append(pressed.length() == 0 ? "" : ", ").append(each.getScoreboardName());
        }
        tag.putString("Prey", pressed.toString());
        tag.putString("FeintInto", this.feint == null ? "" : this.feint.id());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        // Saved in the middle of the falling sky, she would otherwise hang there for good.
        this.setNoGravity(false);
        if (tag.getBoolean("Enraged")) {
            this.entityData.set(ENRAGED, true);
            this.applyRage();
        }
        if (tag.getBoolean("FinalAct")) {
            this.entityData.set(FINAL_ACT, true);
            this.applyFinalAct();
        }
        if (tag.getBoolean("Unveiled")) {
            this.entityData.set(UNVEILED, true);
            this.applyUnveiled();
        }
        // A last phase saved before there was a fifth had the sky still whole; it does not get it back.
        if (tag.getBoolean("Sundered") || tag.getBoolean("Eternal")) {
            this.entityData.set(SUNDERED, true);
            this.applySundered();
        }
        if (tag.getBoolean("Eternal")) {
            this.entityData.set(ETERNAL, true);
            this.applyEternal();
        }
        this.damageBy.clear();
        ListTag dealt = tag.getList("DamageBy", Tag.TAG_COMPOUND);
        for (int i = 0; i < dealt.size(); i++) {
            CompoundTag each = dealt.getCompound(i);
            if (each.hasUUID("Player")) {
                this.damageBy.put(each.getUUID("Player"), each.getFloat("Damage"));
            }
        }
        if (tag.contains("Finale", Tag.TAG_COMPOUND)) {
            this.entityData.set(FINALE, tag.getCompound("Finale").copy());
            this.lootHeld = true;
        }
if (this.hasCustomName()) {
            this.bossEvent.setName(this.getDisplayName());
        }
        // Never saved; lets /data merge trigger an action by name, e.g. {Action:"requiem"}, to preview or script her.
        if (tag.contains("Action") && !this.level.isClientSide && this.isAlive()) {
            GoddessAction action = tag.contains("Action", Tag.TAG_STRING) ? GoddessAction.byName(tag.getString("Action"))
                    : GoddessAction.byId(tag.getInt("Action"));
            this.startAction(action);
        }
    }

    @Override
    public void setCustomName(@Nullable Component name) {
        super.setCustomName(name);
        this.bossEvent.setName(this.getDisplayName());
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        this.bossEvent.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossEvent.removePlayer(player);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.getAction() == GoddessAction.NONE ? ModSounds.AMBIENT.get() : null;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 140;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        // In the fifth phase it is kept for the moment the blow lands.
        return this.isEternal() ? null : ModSounds.DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return 2.0F;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
    }

    @Override
    protected float getStandingEyeHeight(Pose pose, EntityDimensions dimensions) {
        return 3.45F;
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        if (this.getAction() == GoddessAction.PUNISHMENT_OF_THE_FIVE) {
            return this.getBoundingBox().inflate(48.0D, 64.0D, 48.0D);
        }
        if (this.isEternal()) {
            return this.getBoundingBox().inflate(7.0D, 6.0D, 7.0D);
        }
        if (this.isFinalAct()) {
            // The mandorla and the crown of the third phase reach further still.
            return this.getBoundingBox().inflate(5.5D, 5.0D, 5.5D);
        }
// The halo, arms and train reach well past the hitbox.
        return this.getBoundingBox().inflate(2.6D, 1.0D, 2.6D);
    }

    @Override
    public MobType getMobType() {
        return MobType.UNDEAD;
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean canChangeDimensions() {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    /** She is a caster now: drifts to mid range with a clear view, and holds there. */
    private static class ApproachGoal extends Goal {
        private static final double HOLD_RANGE = 12.0D;
        private final GoddessOfDeath goddess;
        private int repath;

        ApproachGoal(GoddessOfDeath goddess) {
            this.goddess = goddess;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.goddess.getTarget();
            return target != null && target.isAlive() && this.goddess.getAction() == GoddessAction.NONE;
        }

        @Override
        public void stop() {
            this.goddess.getNavigation().stop();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            LivingEntity target = this.goddess.getTarget();
            if (target == null) {
                return;
            }
            this.goddess.getLookControl().setLookAt(target, 30.0F, 30.0F);
            boolean inPlace = this.goddess.distanceToSqr(target) < HOLD_RANGE * HOLD_RANGE && this.goddess.hasLineOfSight(target);
            if (inPlace) {
                this.goddess.getNavigation().stop();
            } else if (--this.repath <= 0) {
                this.repath = 8 + this.goddess.getRandom().nextInt(6);
                this.goddess.getNavigation().moveTo(target, 1.0D);
            }
        }
    }
}
