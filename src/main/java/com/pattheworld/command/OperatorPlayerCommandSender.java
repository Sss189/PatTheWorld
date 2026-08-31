package com.pattheworld.command;

import net.minecraft.command.CommandResultStats;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/**
 * A one-command operator context that keeps the triggering player's identity.
 * The player's real operator status is never changed.
 */
public final class OperatorPlayerCommandSender implements ICommandSender {
    private final EntityPlayer player;
    private final MinecraftServer server;

    public OperatorPlayerCommandSender(EntityPlayer player, MinecraftServer server) {
        this.player = player;
        this.server = server;
    }

    @Override
    public String getName() {
        return player.getName();
    }

    @Override
    public ITextComponent getDisplayName() {
        return player.getDisplayName();
    }

    @Override
    public void sendMessage(ITextComponent component) {
        player.sendMessage(component);
    }

    @Override
    public boolean canUseCommand(int permissionLevel, String commandName) {
        return permissionLevel <= 4;
    }

    @Override
    public BlockPos getPosition() {
        return player.getPosition();
    }

    @Override
    public Vec3d getPositionVector() {
        return player.getPositionVector();
    }

    @Override
    public World getEntityWorld() {
        return player.getEntityWorld();
    }

    @Override
    @Nullable
    public Entity getCommandSenderEntity() {
        return player;
    }

    @Override
    public boolean sendCommandFeedback() {
        return player.sendCommandFeedback();
    }

    @Override
    public void setCommandStat(CommandResultStats.Type type, int amount) {
        player.setCommandStat(type, amount);
    }

    @Override
    @Nullable
    public MinecraftServer getServer() {
        return server;
    }
}
