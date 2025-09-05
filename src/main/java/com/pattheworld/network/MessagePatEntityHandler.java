package com.pattheworld.network;

import com.pattheworld.PatEntity; // 确保导入你的 PatEntity 类
import com.pattheworld.PatTheWorld; // 确保导入你的主模组类

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

import java.util.UUID; // 用于获取实体的唯一ID

// 这是一个处理 MessagePatEntity 消息的处理器
// 它处理的是从服务器发给客户端的消息 (IMessage<MessagePatEntity>, MessageContext)
public class MessagePatEntityHandler implements IMessageHandler<MessagePatEntity, IMessage> {

    @Override
    public IMessage onMessage(final MessagePatEntity message, final MessageContext ctx) {
        // 确保是在客户端线程中执行任务
        // MinecraftForge 网络消息通常不在主线程中处理，需要调度到主线程
        Minecraft.getMinecraft().addScheduledTask(() -> {
            World world = Minecraft.getMinecraft().world; // 获取客户端世界
            if (world != null) {
                // 根据接收到的实体ID查找目标实体
                Entity targetEntity = world.getEntityByID(message.getEntityId());

                if (targetEntity instanceof EntityLivingBase) {
                    EntityLivingBase livingTarget = (EntityLivingBase) targetEntity;
                    UUID targetUUID = livingTarget.getUniqueID();

                    // 在 PatTheWorld 中存储的 Map 里查找或创建 PatEntity 实例
                    PatEntity patAnimation = PatTheWorld.getActivePatAnimations().computeIfAbsent(targetUUID, uuid -> {
                        // 如果 Map 中不存在，则创建新的 PatEntity 实例
                        // 这里的 PatEntity 构造函数不再需要 PlayerConfig 了
                        return new PatEntity(livingTarget); // 使用新的简化构造函数
                    });

                    // 无论如何，重置动画，确保从头开始播放
                    patAnimation.resetAnimation();

                   // System.out.println("[PatTheWorld Debug - Client - PacketHandler] Received PatEntity message for: " + livingTarget.getName() + " (ID: " + message.getEntityId() + ", UUID: " + targetUUID + ")");
                } else {
                 //   System.out.println("[PatTheWorld Debug - Client - PacketHandler] Received PatEntity message for non-LivingBase entity or null entity ID: " + message.getEntityId());
                }
            }
        });
        return null; // 我们不发送回复消息
    }
}