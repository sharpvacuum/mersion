package com.dentomas.deathgoddess.entity;

import com.dentomas.deathgoddess.registry.ModEntities;
import com.dentomas.deathgoddess.registry.ModSounds;
import com.mojang.math.Vector3f;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

/**
 * One of the two hands that come down out of the torn sky for the Strike of Life and Death: the
 * pale one that gives, the black one that takes. Like a {@link Meteor} it is only what is seen and
 * heard. The harm is done by the {@link DeathSigil} drawn where the palm will land, which goes off
 * on the tick it arrives.
 *
 * <p>The entity itself stays on the ground in the middle of the field; where the hand is at any
 * moment is worked out on each client from the orders the server syncs, so that it moves smoothly
 * however the two clocks drift.
 */
public class SkyHand extends Entity {
    public static final int LIFE = 0;
    public static final int DEATH = 1;
    /** How long it takes to come down out of the rift, and to go back into it. */
    public static final int EMERGE_TICKS = 44;
    public static final int WITHDRAW_TICKS = 36;
    /** The radius its palm strikes: ten blocks across. */
    public static final float RADIUS = 5.0F;
    /** How high above the ground it comes out of the sky, where it waits, and where the palm lies once it is down. */
    public static final double SKY = GoddessOfDeath.SKY_CEILING + 10.0D;
    private static final double HOVER = 17.0D;
    private static final double PALM = 0.7D;
    private static final double APART = 13.0D;

    private static final DustParticleOptions PALE = new DustParticleOptions(new Vector3f(0.95F, 0.88F, 0.72F), 2.6F);
    private static final DustParticleOptions BLOOD = new DustParticleOptions(new Vector3f(0.62F, 0.04F, 0.1F), 2.6F);

    private static final EntityDataAccessor<Integer> KIND = SynchedEntityData.defineId(SkyHand.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> TARGET_X = SynchedEntityData.defineId(SkyHand.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> TARGET_Y = SynchedEntityData.defineId(SkyHand.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> TARGET_Z = SynchedEntityData.defineId(SkyHand.class, EntityDataSerializers.FLOAT);
    /** Ticks from the order to the blow, and how many orders there have been: a new count is a new order. */
    private static final EntityDataAccessor<Integer> LEAD = SynchedEntityData.defineId(SkyHand.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ORDERS = SynchedEntityData.defineId(SkyHand.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> LEAVING = SynchedEntityData.defineId(SkyHand.class, EntityDataSerializers.BOOLEAN);

    @Nullable
    private GoddessOfDeath owner;
    /** Server-side: the tick on which the blow in progress lands, and the one on which the hand began to leave. */
    private int landsAt = -1;
    private int leftAt = -1;

    // Client-side: the order being carried out, and where the hand is.
    private int seenOrders;
    private int orderedAt;
    private int strikesAt = -1;
    private int withdrawnAt = -1;
    private Vec3 from = Vec3.ZERO;
    private Vec3 reach = new Vec3(0.0D, SKY, 0.0D);
    private Vec3 reachO = this.reach;
    private float spread;
    private float spreadO;
    private float tilt;
    private float tiltO;

    public SkyHand(EntityType<? extends SkyHand> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.noCulling = true;
        this.setNoGravity(true);
    }

    /** Brings a hand down out of the sky over {@code center}; it waits there for its first order. */
    public static SkyHand descend(Level level, GoddessOfDeath owner, Vec3 center, float yaw, int kind) {
        SkyHand hand = new SkyHand(ModEntities.SKY_HAND.get(), level);
        hand.setPos(center.x, center.y, center.z);
        hand.setYRot(yaw);
        hand.owner = owner;
        hand.entityData.set(KIND, kind);
        level.addFreshEntity(hand);
        return hand;
    }

    /** Sends the palm down on {@code at}, to land exactly {@code lead} ticks from now. */
    public void strike(Vec3 at, int lead) {
        this.entityData.set(TARGET_X, (float) (at.x - this.getX()));
        this.entityData.set(TARGET_Y, (float) (at.y - this.getY()));
        this.entityData.set(TARGET_Z, (float) (at.z - this.getZ()));
        this.entityData.set(LEAD, lead);
        this.entityData.set(ORDERS, this.entityData.get(ORDERS) + 1);
        this.landsAt = this.tickCount + lead;
    }

    /** Draws it back up into the rift; it is gone once it is through. */
    public void leave() {
        if (this.leftAt < 0) {
            this.leftAt = this.tickCount;
            this.entityData.set(LEAVING, true);
        }
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(KIND, LIFE);
        this.entityData.define(TARGET_X, 0.0F);
        this.entityData.define(TARGET_Y, 0.0F);
        this.entityData.define(TARGET_Z, 0.0F);
        this.entityData.define(LEAD, 20);
        this.entityData.define(ORDERS, 0);
        this.entityData.define(LEAVING, false);
    }

    public int getKind() {
        return this.entityData.get(KIND);
    }

    private Vec3 target() {
        return new Vec3(this.entityData.get(TARGET_X), this.entityData.get(TARGET_Y), this.entityData.get(TARGET_Z));
    }

    /** Client-side: where the wrist is, from the entity. */
    public Vec3 reach(float partialTick) {
        return this.reachO.lerp(this.reach, partialTick);
    }

    /** Client-side: how far the fingers are splayed, 0 for a loose claw to 1 for a flat palm. */
    public float spread(float partialTick) {
        return Mth.lerp(partialTick, this.spreadO, this.spread);
    }

    /** Client-side: how far the palm is tipped back at the wrist, in degrees. */
    public float tilt(float partialTick) {
        return Mth.lerp(partialTick, this.tiltO, this.tilt);
    }

    /** Where it waits between blows: to her left for the hand of life, to her right for the hand of death. */
    private Vec3 home() {
        float yaw = (this.getYRot() + (this.getKind() == LIFE ? -90.0F : 90.0F)) * Mth.DEG_TO_RAD;
        return new Vec3(-Mth.sin(yaw) * APART, HOVER, Mth.cos(yaw) * APART);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level.isClientSide) {
            this.clientTick();
            return;
        }
        if (this.landsAt >= 0 && this.tickCount == this.landsAt) {
            Vec3 at = this.position().add(this.target());
            this.level.playSound(null, at.x, at.y, at.z, ModSounds.HAND_SLAM.get(), SoundSource.HOSTILE, 6.0F,
                    (this.getKind() == LIFE ? 1.08F : 0.86F) + this.random.nextFloat() * 0.08F);
        }
        if (this.leftAt >= 0) {
            if (this.tickCount >= this.leftAt + WITHDRAW_TICKS) {
                this.discard();
            }
        } else if (this.owner == null || !this.owner.isAlive() || this.owner.isRemoved()
                || this.owner.getAction() != GoddessAction.STRIKE_OF_LIFE_AND_DEATH || this.tickCount > 1200) {
            // Whatever moved them has stopped.
            this.leave();
        }
    }

    private void clientTick() {
        int age = this.tickCount;
        int orders = this.entityData.get(ORDERS);
        if (orders != this.seenOrders) {
            this.seenOrders = orders;
            this.from = this.reach;
            this.orderedAt = age;
            this.strikesAt = age + Math.max(4, this.entityData.get(LEAD));
        }
        if (this.entityData.get(LEAVING) && this.withdrawnAt < 0) {
            this.withdrawnAt = age;
            this.from = this.reach;
        }
        this.reachO = this.reach;
        this.spreadO = this.spread;
        this.tiltO = this.tilt;
        Vec3 home = this.home();
        Vec3 gate = new Vec3(home.x * 0.45D, SKY, home.z * 0.45D);
        float wantSpread;
        float wantTilt;
        if (this.withdrawnAt >= 0) {
            this.reach = this.from.lerp(gate, ease((age - this.withdrawnAt) / (float) WITHDRAW_TICKS));
            wantSpread = 0.1F;
            wantTilt = -30.0F;
        } else if (this.strikesAt < 0) {
            this.reach = gate.lerp(home, ease(age / (float) EMERGE_TICKS));
            wantSpread = 0.25F;
            wantTilt = -18.0F;
        } else {
            Vec3 target = this.target();
            Vec3 above = target.add(0.0D, HOVER - 2.0D, 0.0D);
            Vec3 down = target.add(0.0D, PALM, 0.0D);
            float s = (age - this.orderedAt) / (float) Math.max(1, this.strikesAt - this.orderedAt);
            if (s < 0.6F) {
                // Across to the place, unhurried.
                this.reach = this.from.lerp(above, ease(s / 0.6F));
                wantSpread = 0.3F;
                wantTilt = -14.0F;
            } else if (s < 0.84F) {
                // Drawn back and opened wide: the moment before.
                this.reach = above.add(0.0D, 4.5D * ease((s - 0.6F) / 0.24F), 0.0D);
                wantSpread = 1.0F;
                wantTilt = 38.0F;
            } else if (s < 1.0F) {
                float fall = (s - 0.84F) / 0.16F;
                this.reach = above.add(0.0D, 4.5D, 0.0D).lerp(down, fall * fall);
                wantSpread = 1.0F;
                wantTilt = 38.0F * (1.0F - fall);
            } else {
                int since = age - this.strikesAt;
                // It lies where it fell a moment, then lifts off the ground it broke.
                this.reach = since < 7 ? down : down.lerp(target.add(0.0D, 10.0D, 0.0D), ease((since - 7) / 26.0F));
                wantSpread = since < 7 ? 1.0F : 0.35F;
                wantTilt = since < 7 ? 0.0F : -12.0F;
            }
            if (age == this.strikesAt) {
                this.spread = 1.0F;
                this.tilt = 0.0F;
                this.impact(this.position().add(target));
            }
        }
        this.spread += (wantSpread - this.spread) * 0.45F;
        this.tilt += (wantTilt - this.tilt) * 0.5F;
        // Something that size drags the air with it.
        if (this.random.nextInt(2) == 0) {
            Vec3 at = this.position().add(this.reach);
            this.level.addParticle(this.getKind() == LIFE ? ParticleTypes.WHITE_ASH : ParticleTypes.ASH, true,
                    at.x + (this.random.nextDouble() - 0.5D) * 8.0D, at.y + this.random.nextDouble() * 3.0D,
                    at.z + (this.random.nextDouble() - 0.5D) * 8.0D, 0.0D, -0.02D, 0.0D);
        }
    }

    /** Client-side: the palm lands. Dust and broken ground thrown out in a ring, and the screen of whoever is near shakes. */
    private void impact(Vec3 at) {
        boolean life = this.getKind() == LIFE;
        BlockPos under = new BlockPos(at.x, at.y - 0.5D, at.z);
        BlockState ground = this.level.getBlockState(under);
        for (int i = 0; i < 70; i++) {
            double angle = this.random.nextDouble() * Math.PI * 2.0D;
            double radius = RADIUS * (0.55D + this.random.nextDouble() * 0.5D);
            double x = at.x + Math.cos(angle) * radius;
            double z = at.z + Math.sin(angle) * radius;
            double out = 0.25D + this.random.nextDouble() * 0.35D;
            if (i % 3 == 0 && !ground.isAir()) {
                this.level.addParticle(new BlockParticleOption(ParticleTypes.BLOCK, ground).setPos(under), true, x, at.y + 0.2D, z,
                        Math.cos(angle) * out * 4.0D, 2.0D + this.random.nextDouble() * 4.0D, Math.sin(angle) * out * 4.0D);
            } else if (i % 3 == 1) {
                this.level.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, true, x, at.y + 0.2D, z, Math.cos(angle) * out * 0.3D,
                        0.03D + this.random.nextDouble() * 0.05D, Math.sin(angle) * out * 0.3D);
            } else {
                this.level.addParticle(life ? PALE : BLOOD, true, x, at.y + 0.3D + this.random.nextDouble() * 2.5D, z, 0.0D, 0.0D,
                        0.0D);
            }
        }
        for (int i = 0; i < 5; i++) {
            this.level.addParticle(ParticleTypes.EXPLOSION, true, at.x + (this.random.nextDouble() - 0.5D) * 6.0D, at.y + 0.6D,
                    at.z + (this.random.nextDouble() - 0.5D) * 6.0D, 0.0D, 0.0D, 0.0D);
        }
        Quake.at(this.level, at, 1.6F, 40.0D);
    }

    private static float ease(float x) {
        x = Mth.clamp(x, 0.0F, 1.0F);
        return x * x * (3.0F - 2.0F * x);
    }

    @Override
    public void lerpTo(double x, double y, double z, float yaw, float pitch, int steps, boolean teleport) {
        // It never moves; the hand does, and that is not the server's to say.
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return this.getBoundingBox().inflate(64.0D, 80.0D, 64.0D);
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
