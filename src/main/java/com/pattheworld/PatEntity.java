package com.pattheworld;

import net.minecraft.entity.EntityLivingBase;
import java.util.Objects;
import java.util.UUID;

public class PatEntity {

    private final EntityLivingBase entity;
    private int currentFrame;
    private int tickProgress;

    // --- 动画参数 (硬编码) ---
    private static final int ANIMATION_TOTAL_FRAMES = 5;
    private static final int TICKS_PER_FRAME = 2; // 可以调整此值以缩短整体动画时间，例如改为 2

    private static final int ANIMATION_TOTAL_TICKS = ANIMATION_TOTAL_FRAMES * TICKS_PER_FRAME;
    public static final float ANIMATION_SPEED_MS_PER_FRAME = TICKS_PER_FRAME * 50F;

    // --- 挤压动画参数 ---
    private static final float MAX_SQUASH_SCALE_Y = 0.75F; // Y轴最大缩放比例（例如，缩到原高的 70%）
    private static final float MIN_SQUASH_SCALE_Y = 1.0F; // Y轴最小缩放比例（正常大小）
    private static final int SQUASH_ANIM_START_TICK = 0;
    private static final int SQUASH_ANIM_PEAK_TICK = 5;
    private static final int SQUASH_ANIM_END_TICK = 10;

    // --- 修改后的点头动画参数 (已移除，或注释掉) ---
    // private static final float MAX_NOD_ANGLE = 60.0F;
    // private static final int NOD_CYCLE_DURATION_TICKS = 10;
    // private static final int NOD_REPEAT_COUNT = 2;
    // private static final int NOD_TOTAL_DURATION_TICKS = NOD_CYCLE_DURATION_TICKS * NOD_REPEAT_COUNT;


    public PatEntity(EntityLivingBase entity) {
        this.entity = entity;
        this.currentFrame = 0;
        this.tickProgress = -1;
    }

    public void resetAnimation() {
        this.currentFrame = 0;
        this.tickProgress = -1;
        System.out.println("[PatTheWorld Debug] PatEntity for " + this.entity.getName() + " 动画已重置。");
    }

    public void tick() {
        this.tickProgress += 1;
        // 限制tickProgress在总动画时长内，否则动画会一直持续下去
        // 注意：这里现在只考虑手部和挤压动画的总时长
        if (this.tickProgress > ANIMATION_TOTAL_TICKS) {
            this.tickProgress = ANIMATION_TOTAL_TICKS;
        }
    }

    public float getProgress(float tickDelta) {
        float progressMillis = Math.max(this.tickProgress, 0) * 50F;
        float partialMillis = tickDelta * 50F;
        return progressMillis + partialMillis;
    }

    /**
     * 计算当前游戏刻下生物模型在Y轴的缩放比例。
     * @param partialTicks 渲染用的部分刻，用于平滑过渡。
     * @return Y轴缩放比例 (0.0F - 1.0F)。
     */
    public float getSquashScaleY(float partialTicks) {
        float currentTick = Math.max(0, this.tickProgress) + partialTicks;

        if (currentTick < SQUASH_ANIM_START_TICK) {
            return MIN_SQUASH_SCALE_Y;
        } else if (currentTick <= SQUASH_ANIM_PEAK_TICK) {
            float progress = (currentTick - SQUASH_ANIM_START_TICK) / (float)(SQUASH_ANIM_PEAK_TICK - SQUASH_ANIM_START_TICK);
            return MIN_SQUASH_SCALE_Y - (MIN_SQUASH_SCALE_Y - MAX_SQUASH_SCALE_Y) * progress;
        } else if (currentTick <= SQUASH_ANIM_END_TICK) {
            float progress = (currentTick - SQUASH_ANIM_PEAK_TICK) / (float)(SQUASH_ANIM_END_TICK - SQUASH_ANIM_PEAK_TICK);
            return MAX_SQUASH_SCALE_Y + (MIN_SQUASH_SCALE_Y - MAX_SQUASH_SCALE_Y) * progress;
        } else {
            return MIN_SQUASH_SCALE_Y;
        }
    }

    /**
     * 计算当前游戏刻下生物模型点头的角度，实现多次点头。
     * 此方法在仅AI Task控制点头时，已不再用于客户端渲染。
     */
    // public float getNodAngle(float partialTicks) { ... (已移除或注释掉) ... }

    // --- 其他方法（equals, hashCode, toString, getters）保持不变 ---

    public boolean is(EntityLivingBase entity) { return this.entity.getUniqueID().equals(entity.getUniqueID()); }
    private boolean is(UUID uuid) { return this.entity.getUniqueID().equals(uuid); }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PatEntity patEntity = (PatEntity) o;
        return this.is(patEntity.getEntity());
    }

    @Override
    public int hashCode() { return Objects.hash(this.entity.getUniqueID()); }

    @Override
    public String toString() {
        return "PatEntity{" + "entity=" + this.entity.getName() + ", currentFrame=" + this.currentFrame + ", tickProgress=" + this.tickProgress + '}';
    }
    public boolean isAnimationFinished() {
        // 动画完成判断，现在只基于手部和挤压动画的时长
        return this.tickProgress >= ANIMATION_TOTAL_TICKS;
    }
    public EntityLivingBase getEntity() { return entity; }
    public int getCurrentFrame() { return currentFrame; }
    public void setCurrentFrame(int currentFrame) { this.currentFrame = currentFrame; }
    public int getTickProgress() { return tickProgress; }

    public int getAnimationTotalTicks() { return ANIMATION_TOTAL_TICKS; }
    public int getAnimationTotalFrames() { return ANIMATION_TOTAL_FRAMES; }
    public int getTicksPerFrame() { return TICKS_PER_FRAME; }
}