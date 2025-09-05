package com.pattheworld;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.TextComponentString;
import java.util.Map;
import java.util.UUID;

public class EntityAIPatAndNod extends net.minecraft.entity.ai.EntityAIBase {

    private final EntityLiving theEntity;
    private EntityLivingBase lookTarget;
    private final float maxLookDistance;

    // AI Task 内部的点头动画计数器
    private int nodAnimationTickCounter;

    // AI Task 控制的点头动画参数
    // 单次看头/看脚的持续时长
    private static final int AI_NOD_CYCLE_DURATION_TICKS = 3;
    // 点头重复次数 (一个来回算一次点头)
    private static final int AI_NOD_REPEAT_COUNT = 2; // 调整这个值来改变点头次数
    // 总时长，因为看头和看脚是两个阶段，一个完整的点头需要两次切换
    private static final int AI_NOD_TOTAL_DURATION_TICKS = AI_NOD_CYCLE_DURATION_TICKS * AI_NOD_REPEAT_COUNT * 2;

    // 控制当前看头还是看脚
    private boolean lookingAtHead = true;

    public EntityAIPatAndNod(EntityLiving entityIn, float maxDistance) {
        this.theEntity = entityIn;
        this.maxLookDistance = maxDistance;
        this.setMutexBits(3); // 同时阻止移动 (1) 和观察 (2) 任务
    }

    @Override
    public boolean shouldExecute() {
        Map<UUID, PatEntity> activeAnimations = PatTheWorld.getActivePatAnimations();
        PatEntity patEntity = activeAnimations.get(this.theEntity.getUniqueID());

        if (patEntity != null) {
            this.lookTarget = this.theEntity.world.getClosestPlayerToEntity(this.theEntity, (double) this.maxLookDistance);
            return this.lookTarget != null;
        }
        return false;
    }

    @Override
    public boolean shouldContinueExecuting() {
        if (this.lookTarget == null || !this.lookTarget.isEntityAlive()) {
            return false;
        }
        // If the player is too far, the task ends
        if (this.theEntity.getDistanceSq(this.lookTarget) > (double)(this.maxLookDistance * this.maxLookDistance)) {
            return false;
        }

        // Continue if patting animation is active, or nodding animation is still in progress
        boolean pattingActive = PatTheWorld.getActivePatAnimations().containsKey(this.theEntity.getUniqueID());
        return pattingActive || this.nodAnimationTickCounter < AI_NOD_TOTAL_DURATION_TICKS;
    }

    @Override
    public void startExecuting() {
        this.nodAnimationTickCounter = 0;
        this.lookingAtHead = true; // Start by looking at the "upper" point
        // Immediately stop navigation when the task starts
        this.theEntity.getNavigator().clearPath();
       // System.out.println("[PatTheWorld Debug - AI] EntityAIPatAndNod started for " + this.theEntity.getName());
    }

    @Override
    public void resetTask() {
        this.lookTarget = null;
        this.nodAnimationTickCounter = 0;
        // Ensure LookHelper stops controlling the head when the task ends
        this.theEntity.getLookHelper().setLookPosition(
                this.theEntity.posX,
                this.theEntity.posY + this.theEntity.getEyeHeight(),
                this.theEntity.posZ,
                0.0F, 0.0F
        );
      //  System.out.println("[PatTheWorld Debug - AI] EntityAIPatAndNod reset for " + this.theEntity.getName());
    }

    @Override
    public void updateTask() {
        if (this.lookTarget != null) {
            // Calculate the player's horizontal orientation for forced body rotation
            double deltaX_player = this.lookTarget.posX - this.theEntity.posX;
            double deltaZ_player = this.lookTarget.posZ - this.theEntity.posZ;
            float targetYawToPlayer = (float)(MathHelper.atan2(deltaZ_player, deltaX_player) * (180D / Math.PI)) - 90.0F;

            // Force the entity's body horizontal orientation
            this.theEntity.rotationYaw = this.theEntity.rotationYawHead = this.theEntity.renderYawOffset =
                    this.updateRotation(this.theEntity.rotationYaw, targetYawToPlayer, 180.0F); // Use large speed for immediate turning

            Vec3d targetPoint;


            double headNodHeightOffset = this.lookTarget.getEyeHeight() * 0.75;
            double feetNodHeightOffset = this.lookTarget.getEyeHeight() * 0.6;


            if (lookingAtHead) {
                targetPoint = new Vec3d(this.lookTarget.posX, this.lookTarget.posY + headNodHeightOffset, this.lookTarget.posZ);
            } else {
                targetPoint = new Vec3d(this.lookTarget.posX, this.lookTarget.posY + feetNodHeightOffset, this.lookTarget.posZ);
            }


            this.theEntity.getLookHelper().setLookPosition(
                    targetPoint.x,
                    targetPoint.y,
                    targetPoint.z,
                    30.0F, // Horizontal turn speed (Yaw speed) - LookHelper will try to control, but forced rotationYaw above will take precedence
                    30.0F
            );


            this.theEntity.getNavigator().clearPath();
            this.theEntity.getMoveHelper().strafe(0, 0); // Stop any potential inertia movement


            if (this.nodAnimationTickCounter < AI_NOD_TOTAL_DURATION_TICKS) {
                this.nodAnimationTickCounter++;

                // Switch between looking at "upper" or "lower" points
                if (this.nodAnimationTickCounter % AI_NOD_CYCLE_DURATION_TICKS == 0) {
                    this.lookingAtHead = !this.lookingAtHead; // Toggle every cycle duration
                    // Debug message: confirm toggle
                    if (!this.theEntity.world.isRemote && this.lookTarget instanceof EntityPlayer) {
                        EntityPlayer player = (EntityPlayer)this.lookTarget;
                      //  player.sendMessage(new TextComponentString("[PatTheWorld Debug] " + this.theEntity.getName() + " now looking at " + (lookingAtHead ? "UPPER" : "LOWER") + " point."));
                    }
                }

                // Send a message every few ticks to avoid spam
                if (this.nodAnimationTickCounter % 5 == 0) {
                    if (!this.theEntity.world.isRemote && this.lookTarget instanceof EntityPlayer) {
                        EntityPlayer player = (EntityPlayer)this.lookTarget;
                      //  player.sendMessage(new TextComponentString("[PatTheWorld Debug] " + this.theEntity.getName() + " current pitch: " + String.format("%.2f", this.theEntity.rotationPitch) + ", looking at: " + (lookingAtHead ? "Upper" : "Lower")));
                    }
                }
            } else {
                // After animation finishes, ensure LookHelper stops controlling or returns to default
                this.nodAnimationTickCounter = AI_NOD_TOTAL_DURATION_TICKS;
                // Keep looking at the player's head, or completely stop LookHelper control
                this.theEntity.getLookHelper().setLookPosition(
                        this.lookTarget.getPositionEyes(1.0F).x,
                        this.lookTarget.getPositionEyes(1.0F).y,
                        this.lookTarget.getPositionEyes(1.0F).z,
                        30.0F, 30.0F // Maintain looking at the head
                );
            }
        }
    }


    private float updateRotation(float currentRotation, float targetRotation, float maxChange) {
        float delta = MathHelper.wrapDegrees(targetRotation - currentRotation);
        if (delta > maxChange) {
            delta = maxChange;
        }
        if (delta < -maxChange) {
            delta = -maxChange;
        }
        return currentRotation + delta;
    }
}