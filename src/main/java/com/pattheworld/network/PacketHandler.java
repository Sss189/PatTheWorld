package com.pattheworld.network;

import com.pattheworld.PatTheWorld; // 确保导入你的主模组类
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

public class PacketHandler {

    // 创建一个 SimpleNetworkWrapper 实例，用你的 Mod ID 作为通道名称
    public static final SimpleNetworkWrapper INSTANCE = NetworkRegistry.INSTANCE.newSimpleChannel(PatTheWorld.MODID);

    private static int packetId = 0; // 用于给每个消息类型分配唯一的ID

    public static void registerMessages() {
        // 注册 MessagePatEntity 及其处理器
        // fromClient: 消息从客户端到服务器 (在这里不适用)
        // fromServer: 消息从服务器到客户端 (这就是我们需要注册的)
        INSTANCE.registerMessage(MessagePatEntityHandler.class, MessagePatEntity.class, packetId++, Side.CLIENT);

      //  System.out.println("[PatTheWorld Debug - PacketHandler] Registered MessagePatEntity.");
    }

    // 辅助方法，用于自动递增 packetId
    private static int nextPacketId() {
        return packetId++;
    }
}