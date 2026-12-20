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
 * A crack in the ground. It is drawn first as a thin line that runs out along its length, then
 * splits open: whoever stands on it is struck, the hands of the dead climb out of it, and it stays
 * open, burning those who linger in it, until it closes again.
 */
public class Fissure extends Entity {
    /** How long it stays open. */
    public static final int OPEN_TICKS = 80;
    public static final int CLOSE_TICKS = 14;
    public static final float WIDTH = 2.4F;

    private static final DustParticleOptions CRIMSON = new DustParticleOptions(new Vector3f(0.6F, 0.04F, 0.1F), 1.5F);
    private static final EntityDataAccessor<Integer> WARMUP = SynchedEntityData.defineId(Fissure.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> LENGTH = SynchedEntityData.defineId(Fissure.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> YAW = SynchedEntityData.defineId(Fissure.class, EntityDataSerializers.FLOAT);

    @Nullable
    private LivingEntity owner;
    private float damage;
    private boolean quiet;

    public Fissure(EntityType<? extends Fissure> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    /** A crack starting at {@code from} and running {@code length} blocks along {@code yaw}. */
    public static Fissure open(Level level, @Nullable LivingEntity owner, Vec3 from, float yaw, float length, int warmup,
                               float damage) {
        Fissure fissure = new Fissure(ModEntities.FISSURE.get(), level);
        Vec3 ground = DeathMagic.ground(level, from);
        fissure.setPos(ground.x, ground.y, ground.z);
        fissure.owner = owner;
        fissure.damage = damage;
        fissure.entityData.set(WARMUP, warmup);
        fissure.entityData.set(LENGTH, length);
        fissure.entityData.set(YAW, yaw);
        level.addFreshEntity(fissure);
        return fissure;
    }

    /** No sound of its own; used for all but one crack of a batch that opens together. */
    public Fissure quiet() {
        this.quiet = true;
        return this;
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(WARMUP, 30);
        this.entityData.define(LENGTH, 9.0F);
        this.entityData.define(YAW, 0.0F);
    }

    public int getWarmup() {
        return this.entityData.get(WARMUP);
    }

    public float getLength() {
        return this.entityData.get(LENGTH);
    }

    public float getYaw() {
        return this.entityData.get(YAW);
    }

    private Vec3 along() {
        float yaw = this.getYaw() * Mth.DEG_TO_RAD;
        return new Vec3(-Mth.sin(yaw), 0.0D, Mth.cos(yaw));
    }

    public Vec3 end() {
        return this.position().add(this.along().scale(this.getLength()));
    }

    public boolean contains(double x, double z) {
        Vec3 dir = this.along();
        double dx = x - this.getX();
        double dz = z - this.getZ();
        double along = dx * dir.x + dz * dir.z;
        double across = dx * dir.z - dz * dir.x;
        return along >= 0.0D && along <= this.getLength() && Math.abs(across) <= WIDTH * 0.5D;
    }

    public AABB shapeBounds() {
        Vec3 end = this.end();
        return new AABB(this.getX(), this.getY(), this.getZ(), end.x, this.getY(), end.z).inflate(WIDTH * 0.5D, 0.0D, WIDTH * 0.5D);
    }

    @Override
    public void tick() {
        super.tick();
        int age = this.tickCount;
        int warmup = this.getWarmup();
        if (this.level.isClientSide) {
            this.clientTick(age, warmup);
            return;
        }
        if (age == warmup) {
            this.split();
        } else if (age > warmup && age < warmup + OPEN_TICKS && (age - warmup) % 10 == 0) {
            // It does not have to be crossed, but it cannot be stood in.
            DeathMagic.strikeArea(this.level, this.owner, this, this.shapeBounds(), this.getY(), this::contains, this.damage * 0.35F);
        } else if (age >= warmup + OPEN_TICKS + CLOSE_TICKS) {
            this.discard();
        }
    }

    private void split() {
        AABB bounds = this.shapeBounds();
        DeathMagic.strikeArea(this.level, this.owner, this, bounds, this.getY(), this::contains, this.damage);
        DeathMagic.blight(this.level, this.owner, bounds, this.getY(), this::contains);
        Vec3 dir = this.along();
        Vec3 side = new Vec3(dir.z, 0.0D, -dir.x);
        for (double at = 1.5D + this.random.nextDouble() * 2.0D; at < this.getLength(); at += 3.5D + this.random.nextDouble() * 2.0D) {
            Vec3 spot = this.position().add(dir.scale(at)).add(side.scale((this.random.nextDouble() - 0.5D) * 1.6D));
            DeadHand.rise(this.level, this.owner, spot, this.random.nextInt(36), this.damage * 0.45F);
        }
        if (!this.quiet) {
            Vec3 center = bounds.getCenter();
            this.level.playSound(null, center.x, this.getY(), center.z, ModSounds.FISSURE_CRACK.get(), SoundSource.HOSTILE, 3.0F,
                    0.9F + this.random.nextFloat() * 0.2F);
            this.level.playSound(null, center.x, this.getY(), center.z, ModSounds.HANDS_RISE.get(), SoundSource.HOSTILE, 2.5F,
                    0.9F + this.random.nextFloat() * 0.2F);
        }
    }

    private void clientTick(int age, int warmup) {
        Vec3 dir = this.along();
        float length = this.getLength();
        if (age < warmup) {
            // Dust shaken up where the crack has reached so far.
            if (this.random.nextInt(2) == 0) {
                double at = this.random.nextDouble() * length * Mth.clamp(age / (warmup * 0.6F), 0.0F, 1.0F);
                this.level.addParticle(ParticleTypes.SMOKE, this.getX() + dir.x * at, this.getY() + 0.1D, this.getZ() + dir.z * at,
                        0.0D, 0.03D, 0.0D);
            }
        } else if (age < warmup + OPEN_TICKS) {
            int count = age == warmup ? (int) (length * 5.0F) : 2;
            for (int i = 0; i < count; i++) {
                double at = this.random.nextDouble() * length;
                double across = (this.random.nextDouble() - 0.5D) * WIDTH * 0.6D;
                double x = this.getX() + dir.x * at + dir.z * across;
                double z = this.getZ() + dir.z * at - dir.x * across;
                if (i % 3 == 0) {
                    this.level.addParticle(ParticleTypes.LARGE_SMOKE, x, this.getY() + 0.1D, z, 0.0D, 0.06D, 0.0D);
                } else {
                    this.level.addParticle(CRIMSON, x, this.getY() + 0.2D + this.random.nextDouble() * 1.6D, z, 0.0D, 0.0D, 0.0D);
                }
            }
        }
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return this.shapeBounds().expandTowards(0.0D, 4.0D, 0.0D).inflate(0.5D);
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 160.0D * 160.0D;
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
