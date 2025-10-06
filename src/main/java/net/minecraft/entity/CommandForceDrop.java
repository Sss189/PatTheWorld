package net.minecraft.entity;

import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;



import java.util.UUID;

public class CommandForceDrop extends CommandBase {

    @Override
    public String getName() {
        return "forcedrop";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        // 更新用法：接受一个可选的数字参数
        return "/forcedrop [looting_level] - Force the last entity you patted to drop its loot with optional looting level.";
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {

        // 1. 检查参数数量：必须是 0 或 1
        if (args.length > 1) {
            throw new WrongUsageException(getUsage(sender));
        }

        // 2. 确定掠夺等级
        int lootingLevel = 0;
        if (args.length == 1) {
            // 尝试解析第一个参数为整数
            try {
                lootingLevel = parseInt(args[0]);
                if (lootingLevel < 0) {
                    throw new CommandException("Looting level must be zero or positive.");
                }
            } catch (Exception e) {
                // 如果解析失败 (不是数字)，则提示用法错误
                throw new WrongUsageException("Invalid looting level: must be a whole number.");
            }
        }

        // 3. 检查命令发送者：必须是玩家
        EntityPlayer player = sender.getCommandSenderEntity() instanceof EntityPlayer
                ? (EntityPlayer) sender.getCommandSenderEntity()
                : null;

        if (player == null) {
            throw new CommandException("This command can only be executed by a player.");
        }

        UUID playerUUID = player.getUniqueID();

        // 4. 获取最后拍打的实体ID
        int targetEntityId = PlayerEventHandler.getLastPattedEntityId(playerUUID);

        if (targetEntityId == -1) {
            sender.sendMessage(new TextComponentString(TextFormatting.YELLOW + "You haven't patted any entity yet."));
            return;
        }

        // 5. 通过ID获取实体并进行有效性检查
        World world = player.getEntityWorld();
        Entity target = world.getEntityByID(targetEntityId);

        if (target == null || target.isDead) {
            sender.sendMessage(new TextComponentString(TextFormatting.YELLOW + "The last patted entity has disappeared or died."));
            PlayerEventHandler.getLastPattedEntityIdMap().remove(playerUUID);
            return;
        }

        // 6. 检查实体类型并执行掉落
        if (target instanceof EntityLivingBase) {
            EntityLivingBase entityLiving = (EntityLivingBase) target;

            // ⭐️ 核心：使用解析出的 lootingLevel
            entityLiving.dropLoot(true, lootingLevel, null);

            // 7. 结果反馈
            String lootInfo = (lootingLevel > 0) ? " with Looting " + lootingLevel : "";
            String message = String.format("Successfully forced the last patted entity (%s) to drop its loot%s.", target.getName(), lootInfo);
            //sender.sendMessage(new TextComponentString(TextFormatting.GREEN + message));

        } else {
            sender.sendMessage(new TextComponentString(TextFormatting.YELLOW + "The last patted entity is not a living creature?"));
        }
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }
}