package com.pattheworld.network;

import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;

// 这是一个简单的消息，只包含被捏实体的ID
public class MessagePatEntity implements IMessage {

    private int entityId; // 被捏实体的ID

    // 必须有一个无参构造函数，用于消息的反序列化
    public MessagePatEntity() {}

    // 用于在服务器端创建消息并发送的构造函数
    public MessagePatEntity(int entityId) {
        this.entityId = entityId;
    }

    // 将消息数据写入 ByteBuf
    @Override
    public void fromBytes(ByteBuf buf) {
        this.entityId = buf.readInt(); // 从缓冲区读取整数（实体ID）
    }

    // 从 ByteBuf 读取消息数据
    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.entityId); // 将整数（实体ID）写入缓冲区
    }

    // Getter 方法
    public int getEntityId() {
        return entityId;
    }
}