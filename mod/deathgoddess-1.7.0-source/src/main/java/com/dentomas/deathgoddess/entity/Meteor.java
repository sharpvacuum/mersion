package com.dentomas.deathgoddess.entity;

import com.dentomas.deathgoddess.registry.ModEntities;
import com.dentomas.deathgoddess.registry.ModSounds;
import com.mojang.math.Vector3f;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

/**
 * A stone falling out of the parted sky. The meteor itself is only what is seen and heard: the harm
 * is done by the {@link DeathSigil} drawn where it will land, which goes off on the tick it arrives.
 */
public class Meteor extends Entity {
    private static final DustParticleOptions EMBER = new DustParticleOptions(new Vector3f(0.75F, 0.08F, 0.1F), 2.2F);
    private static final EntityDataAccessor<Float> SIZE = SynchedEntityData.defineId(Meteor.class, EntityDataSerializers.FLOAT);

    private int flight = 32;

    public Meteor(EntityType<? extends Meteor> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    /**
     * Falls from {@code from} and lands on {@code target} exactly {@code flight} ticks later, where a
     * sigil of the given radius strikes at that same moment.
     */
    public static Meteor fall(Level level, LivingEntity owner, Vec3 from, Vec3 target, int flight, float radius, float damage) {
        Vec3 ground = DeathMagic.ground(level, target);
        DeathSigil.disc(level, owner, ground, radius, flight, damage, DeathSigil.PILLAR).quiet();
        Meteor meteor = new Meteor(ModEntities.METEOR.get(), level);
        meteor.setPos(from.x, from.y, from.z);
        meteor.setDeltaMovement(ground.subtract(from).scale(1.0D / flight));
        meteor.flight = flight;
        meteor.entityData.set(SIZE, radius * 0.45F);
        level.addFreshEntity(meteor);
        // The sound of the fall is as long as the longest fall; a shorter fall plays it faster, to end on the impact.
        level.playSound(null, ground.x, ground.y, ground.z, ModSounds.METEOR_FALL.get(), SoundSource.HOSTILE, 2.0F,
                (0.85F + level.random.nextFloat() * 0.3F) * 34.0F / Math.max(1, flight));
        return meteor;
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(SIZE, 1.5F);
    }

    public float getSize() {
        return this.entityData.get(SIZE);
    }

    @Override
    public void tick() {
        super.tick();
        Vec3 motion = this.getDeltaMovement();
        this.setPos(this.getX() + motion.x, this.getY() + motion.y, this.getZ() + motion.z);
        if (this.level.isClientSide) {
            float size = this.getSize();
            for (int i = 0; i < 4; i++) {
                double back = this.random.nextDouble();
                double x = this.getX() - motion.x * back + (this.random.nextDouble() - 0.5D) * size;
                double y = this.getY() - motion.y * back + (this.random.nextDouble() - 0.5D) * size;
                double z = this.getZ() - motion.z * back + (this.random.nextDouble() - 0.5D) * size;
                this.level.addParticle(i == 0 ? ParticleTypes.LARGE_SMOKE : EMBER, true, x, y, z, 0.0D, 0.02D, 0.0D);
            }
        } else if (this.tickCount >= this.flight) {
            this.land();
        }
    }

    private void land() {
        if (this.level instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.EXPLOSION, this.getX(), this.getY() + 0.5D, this.getZ(), 4, 1.2D, 0.4D, 1.2D, 0.0D);
            server.sendParticles(ParticleTypes.LAVA, this.getX(), this.getY() + 0.3D, this.getZ(), 14, 1.0D, 0.2D, 1.0D, 0.0D);
            server.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 0.5D, this.getZ(), 24, 1.6D, 0.6D, 1.6D, 0.04D);
        }
        this.level.playSound(null, this.getX(), this.getY(), this.getZ(), ModSounds.METEOR_IMPACT.get(), SoundSource.HOSTILE, 4.0F,
                0.85F + this.random.nextFloat() * 0.3F);
        this.discard();
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        // The stone is drawn far larger than the box it flies in.
        return this.getBoundingBox().inflate(this.getSize() * 1.5D + 0.5D);
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 200.0D * 200.0D;
    }

    @Override
    public boolean isAttackable() {
        return false;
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
