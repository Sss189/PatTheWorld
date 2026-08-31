package net.minecraft.entity;

import baubles.api.cap.BaublesCapabilities;
import baubles.api.cap.IBaublesItemHandler;
import com.pattheworld.PatTheWorld;
import com.pattheworld.config.ModConfig;
import com.pattheworld.command.OperatorPlayerCommandSender;
import com.pattheworld.network.MessagePatEntity;
import com.pattheworld.network.PacketHandler;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraft.entity.EntityList;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.common.MinecraftForge; // 导入 MinecraftForge

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import com.pattheworld.api.PatEvent; // 导入你的 PatEvent
import com.pattheworld.api.PatRewardEvent;

@Mod.EventBusSubscriber(modid = PatTheWorld.MODID)
public class PlayerEventHandler {

    private static final Map<UUID, Map<String, Long>> cooldownMap = new HashMap<>();
    private static final Map<UUID, Map<String, Long>> rewardBoostCooldownMap = new HashMap<>();
    // 新增：用于存储玩家 UUID 和他们最后拍打的实体 ID
    private static final Map<UUID, Integer> lastPattedEntityIdMap = new HashMap<>();

    @SubscribeEvent
    public static void onPlayerRightClickEntity(PlayerInteractEvent.EntityInteractSpecific event) {
        if (event.getHand() == EnumHand.MAIN_HAND && !event.getWorld().isRemote) {
            EntityPlayer player = event.getEntityPlayer();
            Entity targetEntity = event.getTarget();
            World world = event.getWorld();

            ModConfig.ConfigData currentConfig = ModConfig.getConfigData();
            boolean enableDebugMessages = currentConfig.enablePlayerDebugMessages;

            ResourceLocation targetRegistryName = EntityList.getKey(targetEntity);
            if (targetRegistryName != null && currentConfig.pattingBlacklist.contains(targetRegistryName.toString())) {
                if (enableDebugMessages) {
                    player.sendMessage(new TextComponentString("This creature is in the patting blacklist."));
                }
                return;
            }

            if (player.isSneaking()) {
                if (targetEntity instanceof EntityLivingBase) {
                    EntityLivingBase livingTarget = (EntityLivingBase) targetEntity;

                    if (currentConfig.enableItemBoundPatting) {
                        handleItemBoundPatting(player, livingTarget, world, enableDebugMessages);
                    } else {
                        handleDefaultPatting(player, livingTarget, world, "default", enableDebugMessages);
                    }
                }
            }
        }
    }

    private static void handleDefaultPatting(EntityPlayer player, EntityLivingBase target, World world, String itemIdentifier, boolean enableDebugMessages) {
        PatTheWorld.activatePatAnimation(target, itemIdentifier);
        PacketHandler.INSTANCE.sendToAllAround(
                new MessagePatEntity(target.getEntityId(), itemIdentifier),
                new NetworkRegistry.TargetPoint(
                                world.provider.getDimension(),
                                target.posX,
                                target.posY,
                                target.posZ,
                                64.0D
                        )
                );

        if (target instanceof EntityLiving) {
            EntityLiving livingTarget = (EntityLiving) target;
            SoundEvent sound = livingTarget.getAmbientSound();

            if (sound != null) {
                world.playSound(null, target.posX, target.posY, target.posZ, sound, SoundCategory.NEUTRAL, 1.0F, 1.0F);
            }
        }
        // 记录玩家最后拍打的实体 ID
        if (!world.isRemote) { // 确保只在服务器端记录
            lastPattedEntityIdMap.put(player.getUniqueID(), target.getEntityId());
        }
        // 发布自定义事件
        MinecraftForge.EVENT_BUS.post(new PatEvent(player, target, itemIdentifier));
    }

    private static void handleItemBoundPatting(EntityPlayer player, EntityLivingBase target, World world, boolean enableDebugMessages) {
        ModConfig.ConfigData currentModConfig = ModConfig.getConfigData();

        ModConfig.ItemPatConfig currentItemConfig = null;
        String itemIdentifier = null;

        ItemStack foundPatItemStack = findPatItemStack(player, "");
        if (foundPatItemStack != null) {
            currentItemConfig = ModConfig.getItemConfig(foundPatItemStack);
            if (currentItemConfig != null) {
                String registryName = foundPatItemStack.getItem().getRegistryName().toString();
                int itemDamage = foundPatItemStack.getItemDamage();
                itemIdentifier = registryName + (itemDamage > 0 ? ":" + itemDamage : "");
            }
        }

        if (currentItemConfig != null && itemIdentifier != null) {
            long currentTime = System.currentTimeMillis();
            long lastTriggerTime = cooldownMap.getOrDefault(player.getUniqueID(), new HashMap<>())
                    .getOrDefault(itemIdentifier, 0L);

            if (currentTime - lastTriggerTime < (long) currentItemConfig.commandCooldownSeconds * 1000) {
                if (enableDebugMessages) {
                    long remainingTime = ((long) currentItemConfig.commandCooldownSeconds * 1000 - (currentTime - lastTriggerTime)) / 1000 + 1;
                    player.sendMessage(new TextComponentString("This item's command is still on cooldown. Please wait " + remainingTime + " seconds."));
                }
            }

            boolean canPatTarget = false;
            int durabilityCost = 0;

            ResourceLocation targetRegistryName = EntityList.getKey(target);
            String mobId = targetRegistryName != null ? targetRegistryName.toString() : "";

            if (currentItemConfig.patAllMobs) {
                canPatTarget = true;
                durabilityCost = currentItemConfig.allMobsDurabilityCost.getOrDefault("default", 0);
            } else if (!mobId.isEmpty() && currentItemConfig.patSpecificMobs.contains(mobId)) {
                canPatTarget = true;
                durabilityCost = currentItemConfig.specificMobDurabilityCost.getOrDefault(mobId, 0);
            } else if (target instanceof EntityLiving) {
                EntityLiving livingTarget = (EntityLiving) target;

                if (currentItemConfig.patCreatureMobs && livingTarget.isCreatureType(EnumCreatureType.CREATURE, false)) {
                    canPatTarget = true;
                    durabilityCost = currentItemConfig.creatureMobDurabilityCost.getOrDefault("default", 0);
                } else if (currentItemConfig.patMonsterMobs && livingTarget.isCreatureType(EnumCreatureType.MONSTER, false)) {
                    canPatTarget = true;
                    durabilityCost = currentItemConfig.monsterMobDurabilityCost.getOrDefault("default", 0);
                } else if (currentItemConfig.patWaterCreatureMobs && livingTarget.isCreatureType(EnumCreatureType.WATER_CREATURE, false)) {
                    canPatTarget = true;
                    durabilityCost = currentItemConfig.waterCreatureMobDurabilityCost.getOrDefault("default", 0);
                } else if (currentItemConfig.patAmbientMobs && livingTarget.isCreatureType(EnumCreatureType.AMBIENT, false)) {
                    canPatTarget = true;
                    durabilityCost = currentItemConfig.ambientMobDurabilityCost.getOrDefault("default", 0);
                }
            }

            if (canPatTarget) {
                PatTheWorld.activatePatAnimation(target, itemIdentifier);
                PacketHandler.INSTANCE.sendToAllAround(
                        new MessagePatEntity(target.getEntityId(), itemIdentifier),
                        new NetworkRegistry.TargetPoint(
                                                world.provider.getDimension(),
                                                target.posX, target.posY, target.posZ, 64.0D)
                                );

                if (target instanceof EntityLiving) {
                    EntityLiving livingTarget = (EntityLiving) target;
                    SoundEvent sound = livingTarget.getAmbientSound();

                    if (sound != null) {
                        world.playSound(null, target.posX, target.posY, target.posZ, sound, SoundCategory.NEUTRAL, 1.0F, 1.0F);
                    }
                }

                if (foundPatItemStack != null && !world.isRemote && durabilityCost > 0) {
                    if (foundPatItemStack.isItemStackDamageable()) {
                        int currentDamage = foundPatItemStack.getItemDamage();
                        int maxDamage = foundPatItemStack.getMaxDamage();
                        int newDamage = currentDamage + durabilityCost;

                        if (newDamage >= maxDamage) {
                            foundPatItemStack.shrink(1);
                            if (enableDebugMessages) {
                                player.sendMessage(new TextComponentString("Item " + foundPatItemStack.getDisplayName() + " has been completely consumed!"));
                            }
                        } else {
                            foundPatItemStack.setItemDamage(newDamage);
                            if (enableDebugMessages) {
                                player.sendMessage(new TextComponentString(
                                        "Item " + foundPatItemStack.getDisplayName() + " durability consumed: " + durabilityCost +
                                                " | Remaining: " + (maxDamage - newDamage) + "/" + maxDamage
                                ));
                            }
                        }
                        player.inventory.markDirty();
                    }
                }

                // 发布自定义事件
                MinecraftForge.EVENT_BUS.post(new PatEvent(player, target, itemIdentifier));

                double triggerChance = currentItemConfig.commandTriggerChance;
                long lastRewardBoostTime = rewardBoostCooldownMap.getOrDefault(player.getUniqueID(), new HashMap<>())
                        .getOrDefault(itemIdentifier, 0L);

                if (currentTime - lastRewardBoostTime >= (long) currentItemConfig.rewardBoostCooldownSeconds * 1000) {
                    triggerChance *= currentItemConfig.rewardMultiplier;
                    rewardBoostCooldownMap.computeIfAbsent(player.getUniqueID(), k -> new HashMap<>())
                            .put(itemIdentifier, currentTime);
                    if (enableDebugMessages) {
                        player.sendMessage(new TextComponentString("Patting reward multiplier activated!"));
                    }
                }

                if (currentTime - lastTriggerTime < (long) currentItemConfig.commandCooldownSeconds * 1000) {
                } else {
                    if (ThreadLocalRandom.current().nextDouble(0, 100) < triggerChance) {
                        OperatorPlayerCommandSender commandSender = new OperatorPlayerCommandSender(
                                player, world.getMinecraftServer());
                        for (String command : currentItemConfig.commandList) {
                            world.getMinecraftServer().getCommandManager().executeCommand(commandSender, command
                                    .replace("{player}", player.getName())
                                    .replace("{targetX}", String.valueOf(target.posX))
                                    .replace("{targetY}", String.valueOf(target.posY))
                                    .replace("{targetZ}", String.valueOf(target.posZ)));
                        }

                        // Dedicated post-reward signal for optional integrations.
                        MinecraftForge.EVENT_BUS.post(new PatRewardEvent(player, target, itemIdentifier));

                        cooldownMap.computeIfAbsent(player.getUniqueID(), k -> new HashMap<>())
                                .put(itemIdentifier, currentTime);
                        if (enableDebugMessages) {
                            player.sendMessage(new TextComponentString("Command successfully triggered!"));
                        }
                    } else {
                        if (enableDebugMessages) {
                            player.sendMessage(new TextComponentString("Patting succeeded, but command was not triggered."));
                        }
                    }
                }
                if (!world.isRemote) { // 确保只在服务器端记录
                    lastPattedEntityIdMap.put(player.getUniqueID(), target.getEntityId());
                }

            } else {
                if (enableDebugMessages) {
                    player.sendMessage(new TextComponentString("You cannot pat this creature with this item."));
                }
            }
        } else {
            if (enableDebugMessages) {
                player.sendMessage(new TextComponentString("You don't have a suitable item to pat this creature."));
            }
        }
    }

    private static ItemStack findPatItemStack(EntityPlayer player, String itemId) {
        if (itemId != null && !itemId.isEmpty()) {
            ItemStack mainHand = player.getHeldItem(EnumHand.MAIN_HAND);
            if (isMatchingItem(mainHand, itemId)) {
                return mainHand;
            }

            ItemStack offHand = player.getHeldItem(EnumHand.OFF_HAND);
            if (isMatchingItem(offHand, itemId)) {
                return offHand;
            }

            for (ItemStack armor : player.inventory.armorInventory) {
                if (isMatchingItem(armor, itemId)) {
                    return armor;
                }
            }

            for (int i = 0; i < player.inventory.getSizeInventory(); i++) {
                ItemStack stack = player.inventory.getStackInSlot(i);
                if (isMatchingItem(stack, itemId)) {
                    return stack;
                }
            }
        } else {
            ItemStack mainHand = player.getHeldItem(EnumHand.MAIN_HAND);
            if (ModConfig.getItemConfig(mainHand) != null) {
                return mainHand;
            }

            ItemStack offHand = player.getHeldItem(EnumHand.OFF_HAND);
            if (ModConfig.getItemConfig(offHand) != null) {
                return offHand;
            }

            for (ItemStack armor : player.inventory.armorInventory) {
                if (ModConfig.getItemConfig(armor) != null) {
                    return armor;
                }
            }

            if (player.hasCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null)) {
                IItemHandler inv = player.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
                for (int i = 0; i < inv.getSlots(); i++) {
                    ItemStack stackInInv = inv.getStackInSlot(i);
                    if (!stackInInv.isEmpty() && ModConfig.getItemConfig(stackInInv) != null) {
                        return stackInInv;
                    }
                }
            }
            if (Loader.isModLoaded("baubles")) {
                if (player.hasCapability(BaublesCapabilities.CAPABILITY_BAUBLES, null)) {
                    IBaublesItemHandler baublesHandler = player.getCapability(BaublesCapabilities.CAPABILITY_BAUBLES, null);
                    for (int i = 0; i < baublesHandler.getSlots(); i++) {
                        ItemStack baubleStack = baublesHandler.getStackInSlot(i);
                        if (!baubleStack.isEmpty() && ModConfig.getItemConfig(baubleStack) != null) {
                            return baubleStack;
                        }
                    }
                }
            }
        }
        return null;
    }

    private static boolean isMatchingItem(ItemStack stack, String itemId) {
        if (stack.isEmpty() || stack.getItem().getRegistryName() == null) {
            return false;
        }

        String actualRegistryName = stack.getItem().getRegistryName().toString();
        int actualItemDamage = stack.getItemDamage();

        String[] parts = itemId.split(":");
        String configRegistryName = parts[0] + ":" + parts[1];

        int configItemDamage = -1;

        if (parts.length > 2) {
            try {
                configItemDamage = Integer.parseInt(parts[2]);
            } catch (NumberFormatException e) {
                System.err.println("[" + PatTheWorld.MODID + " PlayerEventHandler] Invalid item data value in comparison string: " + itemId + ". Skipping this match.");
                return false;
            }
        }

        if (actualRegistryName.equals(configRegistryName)) {
            return configItemDamage == -1 || actualItemDamage == configItemDamage;
        }
        return false;
    }

    public static int getLastPattedEntityId(UUID playerUUID) {
        return lastPattedEntityIdMap.getOrDefault(playerUUID, -1);
    }

    public static Map<UUID, Integer> getLastPattedEntityIdMap() {
        return lastPattedEntityIdMap;
    }
}
