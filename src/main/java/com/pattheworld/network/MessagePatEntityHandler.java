package com.pattheworld.network;

import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.relauncher.Side;

/**
 * Common-side packet entry point. It deliberately contains no references to
 * Minecraft client classes so a dedicated server can instantiate it safely.
 */
public class MessagePatEntityHandler implements IMessageHandler<MessagePatEntity, IMessage> {
    @Override
    public IMessage onMessage(MessagePatEntity message, MessageContext context) {
        if (context.side == Side.CLIENT) {
            try {
                Class<?> handler = Class.forName("com.pattheworld.network.ClientPatMessageHandler");
                handler.getMethod("handle", MessagePatEntity.class).invoke(null, message);
            } catch (ReflectiveOperationException error) {
                throw new RuntimeException("Could not dispatch PAT animation packet on the client", error);
            }
        }
        return null;
    }
}
