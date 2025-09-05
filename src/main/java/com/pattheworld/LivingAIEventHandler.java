package com.pattheworld;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIWatchClosest;

import net.minecraft.entity.ai.EntityAIWatchClosest2;
import net.minecraftforge.event.entity.EntityJoinWorldEvent; // <-- 更改事件类型为 EntityJoinWorldEvent
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = PatTheWorld.MODID)
public class LivingAIEventHandler {

    @SubscribeEvent
    public static void onEntityJoinWorld(EntityJoinWorldEvent event) { // <-- 修改方法名和参数类型
        // 确保只在服务器端处理 AI 任务添加
        if (!event.getWorld().isRemote) {
            // 确保实体是 EntityLiving 类型（因为它有 AI 任务），并且尚未添加我们的 AI 任务，避免重复添加
            if (event.getEntity() instanceof EntityLiving) {
                EntityLiving living = (EntityLiving) event.getEntity();


                boolean hasPatAndNodAI = living.tasks.taskEntries.stream()
                        .anyMatch(taskEntry -> taskEntry.action instanceof EntityAIPatAndNod);

                if (!hasPatAndNodAI) { // 只有在未添加时才添加
                    // 移除一些默认的观察和闲置 AI 任务，以避免冲突
                    living.tasks.taskEntries.removeIf(taskEntry ->
                            taskEntry.action instanceof EntityAILookIdle ||
                                    taskEntry.action instanceof EntityAIWatchClosest ||
                                    taskEntry.action instanceof EntityAIWatchClosest2
                    );


                    living.tasks.addTask(0, new EntityAIPatAndNod(living, 8.0F)); // 8.0F 是最大查找距离


                }
            }
        }
    }
}