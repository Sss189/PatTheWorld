package com.pattheworld;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class EntityAIPatAndNod extends EntityAIBase {

    private final EntityLiving theEntity;
    private EntityLivingBase lookTarget;
    private final float maxLookDistance;

    private int nodAnimationTickCounter;
    private boolean isFinished = false;

    private static final int AI_NOD_CYCLE_DURATION_TICKS = 3;
    private static final int AI_NOD_REPEAT_COUNT = 2;
    private static final int AI_NOD_TOTAL_DURATION_TICKS = AI_NOD_CYCLE_DURATION_TICKS * AI_NOD_REPEAT_COUNT * 2;

    private boolean lookingAtHead = true;

    public EntityAIPatAndNod(EntityLiving entityIn, float maxDistance) {
        this.theEntity = entityIn;
        this.maxLookDistance = maxDistance;
        this.setMutexBits(3);
    }

    @Override
    public boolean shouldExecute() {
        this.lookTarget = this.theEntity.world.getClosestPlayerToEntity(this.theEntity, (double) this.maxLookDistance);
        return this.lookTarget != null;
    }

    @Override
    public boolean shouldContinueExecuting() {
        return !this.isFinished && this.lookTarget != null && this.lookTarget.isEntityAlive()
                && this.theEntity.getDistanceSq(this.lookTarget) <= (double)(this.maxLookDistance * this.maxLookDistance);
    }

    @Override
    public void startExecuting() {
        this.nodAnimationTickCounter = 0;
        this.isFinished = false;
        this.lookingAtHead = true;
        this.theEntity.getNavigator().clearPath();
    }

    @Override
    public void resetTask() {
        this.lookTarget = null;
        this.nodAnimationTickCounter = 0;
        this.isFinished = false;
        this.theEntity.getLookHelper().setLookPosition(
                this.theEntity.posX,
                this.theEntity.posY + this.theEntity.getEyeHeight(),
                this.theEntity.posZ,
                0.0F, 0.0F
        );
    }

    @Override
    public void updateTask() {
        if (this.lookTarget != null) {
            double deltaX_player = this.lookTarget.posX - this.theEntity.posX;
            double deltaZ_player = this.lookTarget.posZ - this.theEntity.posZ;
            float targetYawToPlayer = (float)(MathHelper.atan2(deltaZ_player, deltaX_player) * (180D / Math.PI)) - 90.0F;

            this.theEntity.rotationYaw = this.theEntity.rotationYawHead = this.theEntity.renderYawOffset =
                    this.updateRotation(this.theEntity.rotationYaw, targetYawToPlayer, 180.0F);

            this.theEntity.getNavigator().clearPath();
            this.theEntity.getMoveHelper().strafe(0, 0);

            if (this.nodAnimationTickCounter < AI_NOD_TOTAL_DURATION_TICKS) {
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
                        30.0F,
                        30.0F
                );

                this.nodAnimationTickCounter++;

                if (this.nodAnimationTickCounter % AI_NOD_CYCLE_DURATION_TICKS == 0) {
                    this.lookingAtHead = !this.lookingAtHead;
                }
            } else {
                this.isFinished = true;
                this.theEntity.tasks.removeTask(this);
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