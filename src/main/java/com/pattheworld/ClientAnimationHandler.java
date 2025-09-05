package com.pattheworld;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = PatTheWorld.MODID, value = net.minecraftforge.fml.relauncher.Side.CLIENT)
public class ClientAnimationHandler {

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            Map<UUID, PatEntity> activeAnimations = PatTheWorld.getActivePatAnimations();

            Iterator<Map.Entry<UUID, PatEntity>> iterator = activeAnimations.entrySet().iterator();

            while (iterator.hasNext()) {
                Map.Entry<UUID, PatEntity> entry = iterator.next();
                PatEntity patEntity = entry.getValue();

                if (patEntity.getEntity() != null && patEntity.getEntity().isEntityAlive()) {
                    patEntity.tick(); // 推进动画进度

                    // 检查动画是否播放完毕。直接使用 PatEntity 自身的判断逻辑。
                    if (patEntity.isAnimationFinished()) {
                        iterator.remove();
                        System.out.println("[PatTheWorld Debug - ClientAnimationHandler] Animation finished for " + patEntity.getEntity().getName() + " (UUID: " + patEntity.getEntity().getUniqueID() + ") on Client.");
                    }
                } else {
                    iterator.remove();
                    System.out.println("[PatTheWorld Debug - ClientAnimationHandler] Target entity for animation died or disappeared on Client: " + entry.getKey());
                }
            }
        }
    }
}