package com.dentomas.deathgoddess.client;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * What the game looks through while a cinematic plays. It is never added to the level: the client
 * is only told to use it as its camera, which also takes the player's hands off the controls, the
 * way watching through a mob in spectator mode does.
 */
final class CinematicCamera extends Entity {
    CinematicCamera(Level level) {
        super(EntityType.MARKER, level);
        this.noPhysics = true;
    }

    /** Moves the camera for this tick; a cut leaves nothing to glide from. */
    void place(Vec3 pos, float yaw, float pitch, boolean cut) {
        // Kept continuous, so that a turn through north is not played back the long way round.
        yaw = this.getYRot() + Mth.wrapDegrees(yaw - this.getYRot());
        this.xo = cut ? pos.x : this.getX();
        this.yo = cut ? pos.y : this.getY();
        this.zo = cut ? pos.z : this.getZ();
        this.yRotO = cut ? yaw : this.getYRot();
        this.xRotO = cut ? pitch : this.getXRot();
        this.xOld = this.xo;
        this.yOld = this.yo;
        this.zOld = this.zo;
        this.setPos(pos.x, pos.y, pos.z);
        this.setYRot(yaw);
        this.setXRot(pitch);
    }

    /** Nothing is ever in reach of it, so a click during a cinematic lands on nothing. */
    @Override
    public HitResult pick(double range, float partialTick, boolean fluids) {
        Vec3 eye = this.getEyePosition(partialTick);
        return BlockHitResult.miss(eye, Direction.UP, new BlockPos(eye));
    }

    @Override
    protected void defineSynchedData() {
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    public Packet<?> getAddEntityPacket() {
        return new ClientboundAddEntityPacket(this);
    }
}
