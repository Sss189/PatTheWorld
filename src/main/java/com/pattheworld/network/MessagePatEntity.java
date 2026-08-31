package com.pattheworld.network;

import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;

/** Identifies the patted entity and the texture/config identity used to pat it. */
public class MessagePatEntity implements IMessage {
    private int entityId;
    private String itemIdentifier;

    public MessagePatEntity() {
    }

    public MessagePatEntity(int entityId, String itemIdentifier) {
        this.entityId = entityId;
        this.itemIdentifier = itemIdentifier == null ? "default" : itemIdentifier;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        entityId = buf.readInt();
        itemIdentifier = ByteBufUtils.readUTF8String(buf);
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(entityId);
        ByteBufUtils.writeUTF8String(buf, itemIdentifier == null ? "default" : itemIdentifier);
    }

    public int getEntityId() {
        return entityId;
    }

    public String getItemIdentifier() {
        return itemIdentifier;
    }
}
