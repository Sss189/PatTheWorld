package com.pattheworld.network;

import com.pattheworld.PatTheWorld;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** Client-only implementation for PAT animation packets. */
@SideOnly(Side.CLIENT)
public final class ClientPatMessageHandler {
    private ClientPatMessageHandler() {
    }

    public static void handle(MessagePatEntity message) {
        Minecraft.getMinecraft().addScheduledTask(() -> {
            World world = Minecraft.getMinecraft().world;
            if (world == null) {
                return;
            }
            Entity target = world.getEntityByID(message.getEntityId());
            if (target instanceof EntityLivingBase) {
                PatTheWorld.activatePatAnimation(
                        (EntityLivingBase) target, message.getItemIdentifier());
            }
        });
    }
}
