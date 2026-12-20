package com.dentomas.deathgoddess.entity;

import com.dentomas.deathgoddess.registry.ModEntities;
import com.dentomas.deathgoddess.registry.ModSounds;
import com.mojang.math.Vector3f;
import javax.annotation.Nullable;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

/**
 * The piece of the sky that she tears loose and lets fall in the Punishment of the Five. Like a
 * {@link Meteor} it only shows and sounds; the {@link DeathSigil} under it does the harm on the tick
 * it lands. The entity stays where it will land, and where the slab is at any moment is worked out
 * from its age on both sides alike: out of the rift into her hands, held there, then down.
 */
public class SkyShard extends Entity {
    /** How long what is left of it lies in the ground before it is gone. */
    public static final int REST_TICKS = 46;

    private static final DustParticleOptions EMBER = new DustParticleOptions(new Vector3f(0.8F, 0.06F, 0.1F), 3.2F);
    private static final DustParticleOptions SOOT = new DustParticleOptions(new Vector3f(0.06F, 0.04F, 0.07F), 3.6F);

    private static final EntityDataAccessor<Float> FROM_X = SynchedEntityData.defineId(SkyShard.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> FROM_Y = SynchedEntityData.defineId(SkyShard.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> FROM_Z = SynchedEntityData.defineId(SkyShard.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> HOLD_X = SynchedEntityData.defineId(SkyShard.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> HOLD_Y = SynchedEntityData.defineId(SkyShard.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> HOLD_Z = SynchedEntityData.defineId(SkyShard.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> HELD_AT = SynchedEntityData.defineId(SkyShard.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> THROWN_AT = SynchedEntityData.defineId(SkyShard.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> LANDS_AT = SynchedEntityData.defineId(SkyShard.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> SIZE = SynchedEntityData.defineId(SkyShard.class, EntityDataSerializers.FLOAT);

    @Nullable
    private LivingEntity owner;
    private boolean landed;

    public SkyShard(EntityType<? extends SkyShard> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.noCulling = true;
        this.setNoGravity(true);
    }

    /**
     * @param target where it will land
     * @param from   where in the sky it is torn from
     * @param hold   where she holds it before she lets it go
     * @param heldAt, thrownAt, landsAt ticks from now at which it reaches her hands, leaves them, and lands
     * @param size   half its width in blocks
     */
    public static SkyShard tear(Level level, @Nullable LivingEntity owner, Vec3 target, Vec3 from, Vec3 hold, int heldAt,
                                int thrownAt, int landsAt, float size) {
        SkyShard shard = new SkyShard(ModEntities.SKY_SHARD.get(), level);
        shard.setPos(target.x, target.y, target.z);
        shard.owner = owner;
        shard.entityData.set(FROM_X, (float) (from.x - target.x));
        shard.entityData.set(FROM_Y, (float) (from.y - target.y));
        shard.entityData.set(FROM_Z, (float) (from.z - target.z));
        shard.entityData.set(HOLD_X, (float) (hold.x - target.x));
        shard.entityData.set(HOLD_Y, (float) (hold.y - target.y));
        shard.entityData.set(HOLD_Z, (float) (hold.z - target.z));
        shard.entityData.set(HELD_AT, heldAt);
        shard.entityData.set(THROWN_AT, thrownAt);
        shard.entityData.set(LANDS_AT, landsAt);
        shard.entityData.set(SIZE, size);
        level.addFreshEntity(shard);
        return shard;
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(FROM_X, 0.0F);
        this.entityData.define(FROM_Y, 50.0F);
        this.entityData.define(FROM_Z, 0.0F);
        this.entityData.define(HOLD_X, 0.0F);
        this.entityData.define(HOLD_Y, 30.0F);
        this.entityData.define(HOLD_Z, 0.0F);
        this.entityData.define(HELD_AT, 30);
        this.entityData.define(THROWN_AT, 60);
        this.entityData.define(LANDS_AT, 90);
        this.entityData.define(SIZE, 8.0F);
    }

    public float getSize() {
        return this.entityData.get(SIZE);
    }

    public int landsAt() {
        return this.entityData.get(LANDS_AT);
    }

    /** Where the slab is, from the entity, at this age. */
    public Vec3 offset(float age) {
        Vec3 from = new Vec3(this.entityData.get(FROM_X), this.entityData.get(FROM_Y), this.entityData.get(FROM_Z));
        Vec3 hold = new Vec3(this.entityData.get(HOLD_X), this.entityData.get(HOLD_Y), this.entityData.get(HOLD_Z));
        int held = this.entityData.get(HELD_AT);
        int thrown = this.entityData.get(THROWN_AT);
        int lands = this.entityData.get(LANDS_AT);
        if (age < held) {
            return from.lerp(hold, ease(age / Math.max(1, held)));
        }
        if (age < thrown) {
            // Held: it is heavy, and she lifts it a little before she lets go.
            float wait = (age - held) / Math.max(1, thrown - held);
            return hold.add(0.0D, Mth.sin(age * 0.21F) * 0.35D + 3.0D * ease((wait - 0.7F) / 0.3F), 0.0D);
        }
        if (age < lands) {
            float s = (age - thrown) / Math.max(1, lands - thrown);
            Vec3 top = hold.add(0.0D, 3.0D, 0.0D);
            // Out over the field first, then straight down and faster all the way.
            double across = 1.0D - (1.0D - s) * (1.0D - s);
            return new Vec3(top.x * (1.0D - across), top.y * (1.0D - s * s) + 4.0D * Mth.sin(Mth.PI * s) * (1.0F - s),
                    top.z * (1.0D - across));
        }
        // What is left of it settles into the ground it broke.
        return new Vec3(0.0D, -Math.min(4.0D, (age - lands) * 0.09D), 0.0D);
    }

    /** How much of its full size it has: it grows as it comes free. */
    public float grown(float age) {
        return 0.25F + 0.75F * ease(age / Math.max(1, this.entityData.get(HELD_AT)));
    }

    /** 1 until it lands, then down to 0 as it crumbles. */
    public float whole(float age) {
        return 1.0F - Mth.clamp((age - this.landsAt() - REST_TICKS * 0.4F) / (REST_TICKS * 0.6F), 0.0F, 1.0F);
    }

    @Override
    public void tick() {
        super.tick();
        int age = this.tickCount;
        int lands = this.landsAt();
        if (this.level.isClientSide) {
            this.clientTick(age, lands);
            return;
        }
        if (age >= lands && !this.landed) {
            this.landed = true;
            this.land();
        }
        if (age >= lands + REST_TICKS || (this.owner != null && !this.owner.isAlive() && age < lands)) {
            this.discard();
        }
    }

    private void land() {
        float size = this.getSize();
        if (this.level instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.EXPLOSION_EMITTER, this.getX(), this.getY() + 1.0D, this.getZ(), 12, size * 0.7D,
                    0.5D, size * 0.7D, 0.0D);
            server.sendParticles(ParticleTypes.LAVA, this.getX(), this.getY() + 0.5D, this.getZ(), 90, size, 0.3D, size, 0.0D);
            server.sendParticles(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, this.getX(), this.getY() + 0.5D, this.getZ(), 80, size, 0.4D,
                    size, 0.02D);
        }
        this.level.playSound(null, this.getX(), this.getY(), this.getZ(), ModSounds.SHARD_IMPACT.get(), SoundSource.HOSTILE, 12.0F,
                1.0F);
    }

    private void clientTick(int age, int lands) {
        float size = this.getSize();
        Vec3 at = this.position().add(this.offset(age));
        if (age < lands) {
            // Embers and soot shed off its edges all the way down.
            for (int i = 0; i < 6; i++) {
                double angle = this.random.nextDouble() * Math.PI * 2.0D;
                double radius = size * this.grown(age) * (0.7D + this.random.nextDouble() * 0.4D);
                this.level.addParticle(i % 2 == 0 ? EMBER : SOOT, true, at.x + Math.cos(angle) * radius,
                        at.y + (this.random.nextDouble() - 0.5D) * 2.0D, at.z + Math.sin(angle) * radius, 0.0D, -0.02D, 0.0D);
            }
            if (age % 2 == 0) {
                this.level.addParticle(ParticleTypes.LARGE_SMOKE, true, at.x + (this.random.nextDouble() - 0.5D) * size,
                        at.y + 1.0D, at.z + (this.random.nextDouble() - 0.5D) * size, 0.0D, 0.05D, 0.0D);
            }
        } else if (age == lands) {
            Vec3 ground = this.position();
            // A wall of dust thrown outward from where it hit, and a column of it straight up.
            for (int i = 0; i < 240; i++) {
                double angle = this.random.nextDouble() * Math.PI * 2.0D;
                double radius = size * (0.3D + this.random.nextDouble() * 1.9D);
                double x = ground.x + Math.cos(angle) * radius;
                double z = ground.z + Math.sin(angle) * radius;
                double out = 0.15D + this.random.nextDouble() * 0.5D;
                switch (i % 4) {
                    case 0 -> this.level.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, true, x, ground.y + 0.3D, z,
                            Math.cos(angle) * out, 0.02D + this.random.nextDouble() * 0.08D, Math.sin(angle) * out);
                    case 1 -> this.level.addParticle(EMBER, true, x, ground.y + 0.3D + this.random.nextDouble() * 6.0D, z, 0.0D, 0.0D,
                            0.0D);
                    case 2 -> this.level.addParticle(ParticleTypes.LARGE_SMOKE, true, x, ground.y + 0.4D, z, Math.cos(angle) * out * 0.5D,
                            0.1D + this.random.nextDouble() * 0.3D, Math.sin(angle) * out * 0.5D);
                    default -> this.level.addParticle(ParticleTypes.FLAME, true, x, ground.y + 0.3D, z, Math.cos(angle) * out * 0.6D,
                            0.05D + this.random.nextDouble() * 0.25D, Math.sin(angle) * out * 0.6D);
                }
            }
            this.level.addParticle(ParticleTypes.FLASH, true, ground.x, ground.y + 2.0D, ground.z, 0.0D, 0.0D, 0.0D);
            Quake.at(this.level, ground, 4.5F, 110.0D);
        }
    }

    private static float ease(float x) {
        x = Mth.clamp(x, 0.0F, 1.0F);
        return x * x * (3.0F - 2.0F * x);
    }

    @Override
    public void lerpTo(double x, double y, double z, float yaw, float pitch, int steps, boolean teleport) {
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return this.getBoundingBox().inflate(96.0D, 96.0D, 96.0D);
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 256.0D * 256.0D;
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
