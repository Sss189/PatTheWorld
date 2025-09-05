package com.pattheworld;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.ai.EntityAIWatchClosest2;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import com.pattheworld.api.PatEvent;

@Mod.EventBusSubscriber(modid = PatTheWorld.MODID)
public class LivingAIEventHandler {

    @SubscribeEvent
    public static void onPatEvent(PatEvent event) {
        if (!event.getPlayer().world.isRemote) {
            if (event.getPattedEntity() instanceof EntityLiving) {
                EntityLiving living = (EntityLiving) event.getPattedEntity();

                boolean hasPatAndNodAI = living.tasks.taskEntries.stream()
                        .anyMatch(taskEntry -> taskEntry.action instanceof EntityAIPatAndNod);

                if (!hasPatAndNodAI) {
                    living.tasks.taskEntries.removeIf(taskEntry ->
                            taskEntry.action instanceof EntityAILookIdle ||
                                    taskEntry.action instanceof EntityAIWatchClosest ||
                                    taskEntry.action instanceof EntityAIWatchClosest2
                    );

                    living.tasks.addTask(0, new EntityAIPatAndNod(living, 8.0F));
                }
            }
        }
    }
}