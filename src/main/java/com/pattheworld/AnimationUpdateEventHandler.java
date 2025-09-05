// AnimationUpdateEventHandler.java (新增文件)
package com.pattheworld;

import net.minecraft.entity.EntityLivingBase;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

/**
 * 负责在每游戏刻更新 PatEntity 动画进度，并在动画结束后移除 PatEntity 实例。
 * 这个事件处理器需要在服务器端和客户端都注册，以确保同步。
 */
@Mod.EventBusSubscriber(modid = PatTheWorld.MODID)
public class AnimationUpdateEventHandler {

    @SubscribeEvent
    public static void onLivingUpdate(LivingEvent.LivingUpdateEvent event) {
        EntityLivingBase entity = event.getEntityLiving();
        if (entity == null) {
            return;
        }


        Map<UUID, PatEntity> activeAnimations = PatTheWorld.getActivePatAnimations();


        Iterator<Map.Entry<UUID, PatEntity>> iterator = activeAnimations.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, PatEntity> entry = iterator.next();
            PatEntity patEntity = entry.getValue();

            // 确保 PatEntity 对应的是当前正在更新的实体
            if (patEntity.getEntity().getUniqueID().equals(entity.getUniqueID())) {

                patEntity.tick();

                // 如果动画完成，从 Map 中移除它
                if (patEntity.isAnimationFinished()) {
                    iterator.remove();

                    if (!entity.world.isRemote) {
                        PatTheWorld.deactivatePatAnimation(entity);
                    }
                    System.out.println("[PatTheWorld Debug] Animation finished for " + entity.getName() + " on " + (entity.world.isRemote ? "Client" : "Server") + ", removed from active animations.");
                }
                // 找到并处理了当前实体，可以跳出循环（因为一个实体只会有一个 PatEntity）
                break;
            }
        }
    }
}