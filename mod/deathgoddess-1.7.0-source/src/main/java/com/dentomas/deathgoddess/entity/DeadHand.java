package com.dentomas.deathgoddess.entity;

import com.dentomas.deathgoddess.registry.ModEntities;
import com.dentomas.deathgoddess.registry.ModSounds;
import javax.annotation.Nullable;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

/**
 * One of the hands of the dead. It claws its way up out of a {@link Fissure}, and every half second
 * or so it closes on whatever is within reach: that is struck, slowed and dragged towards the hand.
 * A single blow sends it back down.
 */
public class DeadHand extends Entity {
    public static final int RISE_TICKS = 8;
    public static final int GRASP_EVERY = 12;
    /** How long it stays up, not counting the rise and the sinking. */
    public static final int REACH_TICKS = 62;
    public static final int SINK_TICKS = 8;
    private static final double REACH = 1.9D;

    private static final EntityDataAccessor<Integer> DELAY = SynchedEntityData.defineId(DeadHand.class, EntityDataSerializers.INT);
    /** The tick on which it started to sink, or -1. */
    private static final EntityDataAccessor<Integer> SUNK_AT = SynchedEntityData.defineId(DeadHand.class, EntityDataSerializers.INT);

    @Nullable
    private LivingEntity owner;
    private float damage;

    public DeadHand(EntityType<? extends DeadHand> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    /** @param delay ticks it waits underground first, so that a row of them does not come up as one */
    public static DeadHand rise(Level level, @Nullable LivingEntity owner, Vec3 at, int delay, float damage) {
        DeadHand hand = new DeadHand(ModEntities.DEAD_HAND.get(), level);
        Vec3 ground = DeathMagic.ground(level, at);
        hand.setPos(ground.x, ground.y, ground.z);
        hand.setYRot(level.random.nextFloat() * 360.0F);
        hand.owner = owner;
        hand.damage = damage;
        hand.entityData.set(DELAY, delay);
        level.addFreshEntity(hand);
        return hand;
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(DELAY, 0);
        this.entityData.define(SUNK_AT, -1);
    }

    /** Ticks since it broke the surface; negative while it still waits below. */
    public float age(float partialTick) {
        return this.tickCount + partialTick - this.entityData.get(DELAY);
    }

    /** 0 below ground, 1 fully out. */
    public float risen(float partialTick) {
        float age = this.age(partialTick);
        int sunkAt = this.entityData.get(SUNK_AT);
        float up = Mth.clamp(age / RISE_TICKS, 0.0F, 1.0F);
        float down = sunkAt < 0 ? 0.0F : Mth.clamp((this.tickCount + partialTick - sunkAt) / SINK_TICKS, 0.0F, 1.0F);
        return up * (1.0F - down);
    }

    /** 0 open, 1 clenched: it snaps shut on every grasp and eases open again. */
    public float clench(float partialTick) {
        float age = this.age(partialTick) - RISE_TICKS;
        if (age < 0.0F || this.entityData.get(SUNK_AT) >= 0) {
            return 0.0F;
        }
        float since = age % GRASP_EVERY;
        return since < 2.0F ? since / 2.0F : Math.max(0.0F, 1.0F - (since - 2.0F) / 6.0F);
    }

    @Override
    public void tick() {
        super.tick();
        int age = this.tickCount - this.entityData.get(DELAY);
        int sunkAt = this.entityData.get(SUNK_AT);
        if (this.level.isClientSide) {
            if (age >= 0 && age < RISE_TICKS) {
                // Earth thrown up as it breaks through.
                for (int i = 0; i < 3; i++) {
                    this.level.addParticle(ParticleTypes.LARGE_SMOKE, this.getRandomX(0.6D), this.getY() + 0.1D, this.getRandomZ(0.6D),
                            0.0D, 0.05D, 0.0D);
                }
            }
            return;
        }
        if (sunkAt >= 0) {
            if (this.tickCount - sunkAt >= SINK_TICKS) {
                this.discard();
            }
            return;
        }
        if (age >= RISE_TICKS + REACH_TICKS) {
            this.sink();
        } else if (age >= RISE_TICKS && (age - RISE_TICKS) % GRASP_EVERY == 0) {
            this.grasp();
        }
    }

    private void grasp() {
        AABB box = this.getBoundingBox().inflate(REACH, 1.5D, REACH);
        boolean caught = false;
        for (LivingEntity victim : this.level.getEntitiesOfClass(LivingEntity.class, box, e -> e.isAlive() && e != this.owner)) {
            boolean exempt = victim instanceof Player player && (player.isCreative() || player.isSpectator());
            if (exempt || victim.distanceToSqr(this.getX(), victim.getY(), this.getZ()) > REACH * REACH) {
                continue;
            }
            if (DeathMagic.strike(this.owner, this, victim, this.damage) && victim.isAlive()) {
                victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 3), this.owner);
                Vec3 pull = this.position().subtract(victim.position()).multiply(1.0D, 0.0D, 1.0D).scale(0.25D);
                victim.setDeltaMovement(pull.x, Math.min(victim.getDeltaMovement().y, -0.1D), pull.z);
                victim.hurtMarked = true;
            }
            caught = true;
        }
        if (caught) {
            this.level.playSound(null, this.getX(), this.getY(), this.getZ(), ModSounds.HAND_GRAB.get(), SoundSource.HOSTILE, 1.2F,
                    0.85F + this.random.nextFloat() * 0.3F);
        }
    }

    private void sink() {
        this.entityData.set(SUNK_AT, this.tickCount);
    }

    @Override
    public boolean isPickable() {
        return this.risen(0.0F) > 0.5F;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.level.isClientSide || this.isRemoved() || this.entityData.get(SUNK_AT) >= 0 || source.getEntity() == this.owner
                || source.getDirectEntity() instanceof DeadHand) {
            return false;
        }
        if (this.level instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.SMOKE, this.getX(), this.getY() + 1.2D, this.getZ(), 12, 0.3D, 0.6D, 0.3D, 0.02D);
        }
        this.level.playSound(null, this.getX(), this.getY(), this.getZ(), ModSounds.EYE_HIT.get(), SoundSource.HOSTILE, 0.8F,
                0.6F + this.random.nextFloat() * 0.2F);
        this.sink();
        return true;
    }

    @Override
    public PushReaction getPistonPushReaction() {
        return PushReaction.IGNORE;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    public Packet<?> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
