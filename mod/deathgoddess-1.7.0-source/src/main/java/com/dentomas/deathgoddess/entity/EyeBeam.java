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
 * Where the eye beyond the sky is looking, in the Gaze of the Beyond: a column of light from the
 * rift to the ground. For its warm-up it is a thin, harmless thread that shows where the gaze will
 * fall; then it opens, and whatever stands in it is struck again and again until it steps out.
 * It either follows someone, a little slower than they can run, or walks a circle round the field.
 */
public class EyeBeam extends Entity {
    /** How long it takes to open to its full width, and to close again at the end. */
    public static final int OPEN_TICKS = 6;
    public static final int FADE_TICKS = 12;
    private static final int STRIKE_EVERY = 5;

    private static final DustParticleOptions GLARE = new DustParticleOptions(new Vector3f(1.0F, 0.32F, 0.22F), 2.4F);
    private static final DustParticleOptions CINDER = new DustParticleOptions(new Vector3f(0.5F, 0.03F, 0.08F), 1.6F);

    private static final EntityDataAccessor<Float> RADIUS = SynchedEntityData.defineId(EyeBeam.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> WARMUP = SynchedEntityData.defineId(EyeBeam.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> LIFE = SynchedEntityData.defineId(EyeBeam.class, EntityDataSerializers.INT);

    @Nullable
    private LivingEntity owner;
    @Nullable
    private LivingEntity hunted;
    private Vec3 center = Vec3.ZERO;
    private double orbit;
    private float angle;
    private float turn;
    private double speed;
    private float damage;

    public EyeBeam(EntityType<? extends EyeBeam> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    private static EyeBeam open(Level level, @Nullable LivingEntity owner, Vec3 at, int warmup, int life, float radius, float damage) {
        EyeBeam beam = new EyeBeam(ModEntities.EYE_BEAM.get(), level);
        Vec3 ground = DeathMagic.ground(level, at);
        beam.setPos(ground.x, ground.y, ground.z);
        beam.owner = owner;
        beam.damage = damage;
        beam.entityData.set(RADIUS, radius);
        beam.entityData.set(WARMUP, warmup);
        beam.entityData.set(LIFE, Math.max(life, warmup + FADE_TICKS));
        level.addFreshEntity(beam);
        level.playSound(null, ground.x, ground.y, ground.z, ModSounds.BEAM_OPEN.get(), SoundSource.HOSTILE, 5.0F,
                0.9F + level.random.nextFloat() * 0.2F);
        return beam;
    }

    /**
     * A gaze made only to be seen: it is not put into the level, strikes nothing and makes no sound.
     * For the cinematic of her death, where the eye looks at her one last time.
     */
    public static EyeBeam show(Level level, Vec3 at, int warmup, int life, float radius) {
        EyeBeam beam = new EyeBeam(ModEntities.EYE_BEAM.get(), level);
        beam.setPos(at.x, at.y, at.z);
        beam.entityData.set(RADIUS, radius);
        beam.entityData.set(WARMUP, warmup);
        beam.entityData.set(LIFE, Math.max(life, warmup + FADE_TICKS));
        return beam;
    }

    /** A gaze that follows {@code hunted} at {@code speed} blocks a tick. */
    public static EyeBeam hunt(Level level, @Nullable LivingEntity owner, Vec3 at, LivingEntity hunted, int warmup, int life,
                               float radius, double speed, float damage) {
        EyeBeam beam = open(level, owner, at, warmup, life, radius, damage);
        beam.hunted = hunted;
        beam.speed = speed;
        return beam;
    }

    /** A gaze that walks a circle of the given radius round {@code center}, {@code turn} degrees a tick. */
    public static EyeBeam orbit(Level level, @Nullable LivingEntity owner, Vec3 center, double orbit, float angle, float turn,
                                int warmup, int life, float radius, float damage) {
        float rad = angle * Mth.DEG_TO_RAD;
        EyeBeam beam = open(level, owner, center.add(-Mth.sin(rad) * orbit, 0.0D, Mth.cos(rad) * orbit), warmup, life, radius,
                damage);
        beam.center = center;
        beam.orbit = orbit;
        beam.angle = angle;
        beam.turn = turn;
        return beam;
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(RADIUS, 3.0F);
        this.entityData.define(WARMUP, 30);
        this.entityData.define(LIFE, 200);
    }

    public float getRadius() {
        return this.entityData.get(RADIUS);
    }

    public int getWarmup() {
        return this.entityData.get(WARMUP);
    }

    /** 0 while it is only a thread, up to 1 while it burns, and back to 0 as it closes. */
    public float intensity(float partialTick) {
        float age = this.tickCount + partialTick;
        float open = Mth.clamp((age - this.getWarmup()) / OPEN_TICKS, 0.0F, 1.0F);
        float close = Mth.clamp((this.entityData.get(LIFE) - age) / FADE_TICKS, 0.0F, 1.0F);
        return open * close;
    }

    /** True while standing in it hurts. */
    public boolean burning() {
        return this.tickCount >= this.getWarmup() && this.tickCount < this.entityData.get(LIFE) - FADE_TICKS;
    }

    /** Ends it early: it closes from now. */
    public void close() {
        this.entityData.set(LIFE, Math.min(this.entityData.get(LIFE), this.tickCount + FADE_TICKS));
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level.isClientSide) {
            this.clientTick();
            return;
        }
        int age = this.tickCount;
        if (age >= this.entityData.get(LIFE)) {
            this.discard();
            return;
        }
        if (this.owner != null && (!this.owner.isAlive() || this.owner.isRemoved())) {
            this.close();
        }
        this.move(age);
        if (!this.burning()) {
            return;
        }
        if (age % 30 == 0) {
            this.level.playSound(null, this.getX(), this.getY(), this.getZ(), ModSounds.BEAM_HUM.get(), SoundSource.HOSTILE, 3.0F,
                    0.95F + this.random.nextFloat() * 0.1F);
        }
        if ((age - this.getWarmup()) % STRIKE_EVERY != 0) {
            return;
        }
        float radius = this.getRadius();
        AABB box = new AABB(this.getX() - radius, this.getY() - 3.0D, this.getZ() - radius, this.getX() + radius,
                this.getY() + GoddessOfDeath.SKY_CEILING, this.getZ() + radius);
        for (LivingEntity victim : this.level.getEntitiesOfClass(LivingEntity.class, box, e -> e.isAlive() && e != this.owner)) {
            double dx = victim.getX() - this.getX();
            double dz = victim.getZ() - this.getZ();
            if (dx * dx + dz * dz <= radius * radius) {
                DeathMagic.strike(this.owner, this, victim, this.damage);
            }
        }
        if ((age - this.getWarmup()) % (STRIKE_EVERY * 4) == 0) {
            DeathMagic.blightDisc(this.level, this.owner, this.position(), radius);
        }
    }

    private void move(int age) {
        Vec3 next;
        if (this.hunted != null) {
            if (!this.hunted.isAlive() || this.hunted.level != this.level) {
                return;
            }
            Vec3 to = this.hunted.position().subtract(this.position()).multiply(1.0D, 0.0D, 1.0D);
            double dist = to.length();
            // The thread only drifts after them; the gaze itself comes on at its full pace.
            double pace = age < this.getWarmup() ? this.speed * 0.35D : this.speed;
            if (dist < 0.05D) {
                return;
            }
            next = this.position().add(to.scale(Math.min(pace, dist) / dist));
        } else if (this.orbit > 0.0D) {
            if (age >= this.getWarmup()) {
                this.angle += this.turn;
            }
            float rad = this.angle * Mth.DEG_TO_RAD;
            next = this.center.add(-Mth.sin(rad) * this.orbit, 0.0D, Mth.cos(rad) * this.orbit);
        } else {
            return;
        }
        Vec3 ground = DeathMagic.ground(this.level, new Vec3(next.x, this.getY() + 1.5D, next.z));
        // A step up or down is followed; a pit or a wall is looked across.
        double y = Math.abs(ground.y - this.getY()) < 2.5D ? ground.y : this.getY();
        this.setPos(next.x, y, next.z);
    }

    private void clientTick() {
        float radius = this.getRadius();
        float power = this.intensity(1.0F);
        if (power <= 0.0F) {
            if (this.tickCount < this.getWarmup() && this.random.nextInt(2) == 0) {
                // Ash stirring on the spot the thread touches.
                this.level.addParticle(ParticleTypes.SMOKE, this.getX() + (this.random.nextDouble() - 0.5D) * radius,
                        this.getY() + 0.1D, this.getZ() + (this.random.nextDouble() - 0.5D) * radius, 0.0D, 0.04D, 0.0D);
            }
            return;
        }
        for (int i = 0; i < 5; i++) {
            double angle = this.random.nextDouble() * Math.PI * 2.0D;
            double at = radius * Math.sqrt(this.random.nextDouble());
            double x = this.getX() + Math.cos(angle) * at;
            double z = this.getZ() + Math.sin(angle) * at;
            switch (i) {
                case 0 -> this.level.addParticle(ParticleTypes.LARGE_SMOKE, true, x, this.getY() + 0.2D, z, 0.0D, 0.08D, 0.0D);
                case 1 -> this.level.addParticle(ParticleTypes.FLAME, true, x, this.getY() + 0.1D, z, Math.cos(angle) * 0.05D,
                        0.08D + this.random.nextDouble() * 0.12D, Math.sin(angle) * 0.05D);
                case 2 -> this.level.addParticle(CINDER, true, this.getX() + Math.cos(angle) * radius,
                        this.getY() + this.random.nextDouble() * 1.5D, this.getZ() + Math.sin(angle) * radius, 0.0D, 0.0D, 0.0D);
                default -> this.level.addParticle(GLARE, true, x, this.getY() + this.random.nextDouble() * 24.0D, z, 0.0D, 0.0D,
                        0.0D);
            }
        }
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        float radius = this.getRadius() + 1.0F;
        return new AABB(this.getX() - radius, this.getY() - 1.0D, this.getZ() - radius, this.getX() + radius,
                this.getY() + GoddessOfDeath.SKY_CEILING + 24.0D, this.getZ() + radius);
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
