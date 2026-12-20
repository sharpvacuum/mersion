package com.dentomas.deathgoddess.client;

import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.HumanoidArm;

/**
 * A player's model that takes its pose from the {@link Puppet} it is drawn for: the game poses it
 * first, as it would any player, and whatever share of the puppet is in a stance of its own is laid
 * over that. Armour, held items and the outer layer of the skin follow, as they follow any pose.
 */
final class PuppetModel extends PlayerModel<AbstractClientPlayer> {
    private final boolean slim;
    private final float[][] pose = new float[PuppetPose.PARTS][PuppetPose.VALUES];
    /** Set by {@link PuppetRenderer} before each draw. */
    float partial;

    PuppetModel(ModelPart root, boolean slim) {
        super(root, slim);
        this.slim = slim;
    }

    @Override
    public void setupAnim(AbstractClientPlayer player, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        // The game only sets what a player's own bearing uses. Whatever a stance moved besides (the trunk fore and
        // aft, the hips, every roll) would otherwise still be where the last frame, or the last puppet, left it.
        this.head.resetPose();
        this.body.resetPose();
        this.rightArm.resetPose();
        this.leftArm.resetPose();
        this.rightLeg.resetPose();
        this.leftLeg.resetPose();
        super.setupAnim(player, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        if (!(player instanceof Puppet puppet)) {
            return;
        }
        float share = puppet.pose(this.pose, this.partial, this.attackTime);
        if (share <= 0.0F) {
            return;
        }
        float rest = Math.max(0.0F, 1.0F - share);
        boolean mirrored = player.getMainArm() == HumanoidArm.LEFT;
        float armY = this.slim ? 0.5F * share : 0.0F;
        lay(this.head, this.pose[PuppetPose.HEAD], rest, mirrored, 0.0F);
        lay(this.body, this.pose[PuppetPose.BODY], rest, mirrored, 0.0F);
        lay(mirrored ? this.leftArm : this.rightArm, this.pose[PuppetPose.MAIN_ARM], rest, mirrored, armY);
        lay(mirrored ? this.rightArm : this.leftArm, this.pose[PuppetPose.OFF_ARM], rest, mirrored, armY);
        lay(mirrored ? this.leftLeg : this.rightLeg, this.pose[PuppetPose.MAIN_LEG], rest, mirrored, 0.0F);
        lay(mirrored ? this.rightLeg : this.leftLeg, this.pose[PuppetPose.OFF_LEG], rest, mirrored, 0.0F);
        // The game copied these from the limbs before the limbs were moved.
        this.hat.copyFrom(this.head);
        this.jacket.copyFrom(this.body);
        this.leftSleeve.copyFrom(this.leftArm);
        this.rightSleeve.copyFrom(this.rightArm);
        this.leftPants.copyFrom(this.leftLeg);
        this.rightPants.copyFrom(this.rightLeg);
    }

    /** {@code pose} is already scaled by its share; what the part had keeps the rest. Mirroring swaps left for right. */
    private static void lay(ModelPart part, float[] pose, float rest, boolean mirrored, float extraY) {
        float side = mirrored ? -1.0F : 1.0F;
        part.x = part.x * rest + side * pose[PuppetPose.X];
        part.y = part.y * rest + pose[PuppetPose.Y] + extraY;
        part.z = part.z * rest + pose[PuppetPose.Z];
        part.xRot = part.xRot * rest + pose[PuppetPose.XR];
        part.yRot = part.yRot * rest + side * pose[PuppetPose.YR];
        part.zRot = part.zRot * rest + side * pose[PuppetPose.ZR];
    }
}
