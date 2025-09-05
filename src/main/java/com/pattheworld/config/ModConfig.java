package com.pattheworld.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.client.event.ConfigChangedEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import com.pattheworld.PatTheWorld;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;

public class ModConfig {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String CONFIG_FILE_PATH = "config/" + PatTheWorld.MODID + "_config.json";

    private static ConfigData configData;

    public static void loadConfig() {
        File configFile = new File(CONFIG_FILE_PATH);

        if (!configFile.exists()) {
            configData = createDefaultConfig();
            saveConfig();
        } else {
            try (FileReader reader = new FileReader(configFile)) {
                configData = GSON.fromJson(reader, ConfigData.class);
                if (configData == null) {
                    System.err.println("[" + PatTheWorld.MODID + " ModConfig] Config file was empty or invalid, creating default config.");
                    configData = createDefaultConfig();
                }
            } catch (Exception e) {
                System.err.println("[" + PatTheWorld.MODID + " ModConfig] Error loading config file: " + e.getMessage());
                e.printStackTrace();
                configData = createDefaultConfig();
            }
            saveConfig();
        }
    }

    public static void saveConfig() {
        File configFile = new File(CONFIG_FILE_PATH);
        File parentDir = configFile.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            parentDir.mkdirs();
        }

        try (FileWriter writer = new FileWriter(configFile)) {
            GSON.toJson(configData, writer);
        } catch (IOException e) {
            System.err.println("[" + PatTheWorld.MODID + " ModConfig] Error saving config file: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static ConfigData getConfigData() {
        if (configData == null) {
            loadConfig();
        }
        return configData;
    }

    private static ConfigData createDefaultConfig() {
        ConfigData defaultConfig = new ConfigData();

        defaultConfig.enableItemBoundPatting = true;
        defaultConfig.pattingBlacklist = new HashSet<>();
        defaultConfig.enablePlayerDebugMessages = false;
        defaultConfig.handTextureScale = 1.0F;

        defaultConfig.itemPatConfigs = new ArrayList<>();

        return defaultConfig;
    }

    @Mod.EventBusSubscriber(modid = PatTheWorld.MODID)
    public static class EventHandler {
        @SubscribeEvent
        public static void onConfigChanged(ConfigChangedEvent.OnConfigChangedEvent event) {
            if (event.getModID().equals(PatTheWorld.MODID)) {
                System.out.println("[" + PatTheWorld.MODID + " ModConfig] Caught ConfigChangedEvent, reloading JSON config.");
                loadConfig();
            }
        }
    }

    public static class ConfigData {
        public boolean enableItemBoundPatting;
        public Set<String> pattingBlacklist;
        public List<ItemPatConfig> itemPatConfigs;
        public boolean enablePlayerDebugMessages;
        public float handTextureScale;

        public ConfigData() {
            this.pattingBlacklist = new HashSet<>();
            this.itemPatConfigs = new ArrayList<>();
            this.enablePlayerDebugMessages = true;
            this.handTextureScale = 1.0F;
        }
    }

    public static class ItemPatConfig {
        public String itemId;
        public double commandTriggerChance;
        public int commandCooldownSeconds;
        public double rewardMultiplier;
        public int rewardBoostCooldownSeconds;
        public List<String> commandList;

        public Set<String> patSpecificMobs;

        public boolean patCreatureMobs;
        public boolean patMonsterMobs;
        public boolean patWaterCreatureMobs;
        public boolean patAmbientMobs;
        public boolean patAllMobs;

        public Map<String, Integer> creatureMobDurabilityCost;
        public Map<String, Integer> monsterMobDurabilityCost;
        public Map<String, Integer> waterCreatureMobDurabilityCost;
        public Map<String, Integer> ambientMobDurabilityCost;
        public Map<String, Integer> allMobsDurabilityCost;

        public Map<String, Integer> specificMobDurabilityCost;

        public float handTextureScale;

        public ItemPatConfig() {
            this.commandList = new ArrayList<>();
            this.patSpecificMobs = new HashSet<>();
            this.creatureMobDurabilityCost = new HashMap<>();
            this.monsterMobDurabilityCost = new HashMap<>();
            this.waterCreatureMobDurabilityCost = new HashMap<>();
            this.ambientMobDurabilityCost = new HashMap<>();
            this.allMobsDurabilityCost = new HashMap<>();
            this.specificMobDurabilityCost = new HashMap<>();
            this.handTextureScale = 1.0F;
        }

        public ItemPatConfig(String itemId, double commandTriggerChance, int commandCooldownSeconds,
                             double rewardMultiplier, int rewardBoostCooldownSeconds, List<String> commandList,
                             Set<String> patSpecificMobs,
                             Map<String, Integer> specificMobDurabilityCost,
                             boolean patCreatureMobs, Map<String, Integer> creatureMobDurabilityCost,
                             boolean patMonsterMobs, Map<String, Integer> monsterMobDurabilityCost,
                             boolean patWaterCreatureMobs, Map<String, Integer> waterCreatureMobDurabilityCost,
                             boolean patAmbientMobs, Map<String, Integer> ambientMobDurabilityCost,
                             boolean patAllMobs, Map<String, Integer> allMobsDurabilityCost,
                             float handTextureScale) {
            this.itemId = itemId;
            this.commandTriggerChance = commandTriggerChance;
            this.commandCooldownSeconds = commandCooldownSeconds;
            this.rewardMultiplier = rewardMultiplier;
            this.rewardBoostCooldownSeconds = rewardBoostCooldownSeconds;
            this.commandList = commandList != null ? new ArrayList<>(commandList) : new ArrayList<>();

            this.patSpecificMobs = patSpecificMobs != null ? new HashSet<>(patSpecificMobs) : new HashSet<>();
            this.specificMobDurabilityCost = specificMobDurabilityCost != null ?
                    new HashMap<>(specificMobDurabilityCost) : new HashMap<>();

            this.patCreatureMobs = patCreatureMobs;
            this.creatureMobDurabilityCost = creatureMobDurabilityCost != null ? new HashMap<>(creatureMobDurabilityCost) : new HashMap<>();
            this.patMonsterMobs = patMonsterMobs;
            this.monsterMobDurabilityCost = monsterMobDurabilityCost != null ? new HashMap<>(monsterMobDurabilityCost) : new HashMap<>();
            this.patWaterCreatureMobs = patWaterCreatureMobs;
            this.waterCreatureMobDurabilityCost = waterCreatureMobDurabilityCost != null ? new HashMap<>(waterCreatureMobDurabilityCost) : new HashMap<>();
            this.patAmbientMobs = patAmbientMobs;
            this.ambientMobDurabilityCost = ambientMobDurabilityCost != null ? new HashMap<>(ambientMobDurabilityCost) : new HashMap<>();
            this.patAllMobs = patAllMobs;
            this.allMobsDurabilityCost = allMobsDurabilityCost != null ? new HashMap<>(allMobsDurabilityCost) : new HashMap<>();

            this.handTextureScale = handTextureScale;
        }
    }

    public static boolean getEnableItemBoundPatting() {
        return getConfigData().enableItemBoundPatting;
    }

    public static Set<String> getPattingBlacklist() {
        return getConfigData().pattingBlacklist;
    }

    public static boolean getEnablePlayerDebugMessages() {
        return getConfigData().enablePlayerDebugMessages;
    }


    public static float getHandTextureScale() {
        return Math.max(1.0F, Math.min(5.0F, getConfigData().handTextureScale));
    }

    public static ItemPatConfig getItemConfig(ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        String registryName = stack.getItem().getRegistryName() != null ? stack.getItem().getRegistryName().toString() : "";
        int itemDamage = stack.getItemDamage();

        for (ItemPatConfig config : getConfigData().itemPatConfigs) {
            String configItemId = config.itemId;
            String[] parts = configItemId.split(":");
            String configRegistryName = parts[0] + ":" + parts[1];
            int configItemDamage = -1;

            if (parts.length > 2) {
                try {
                    configItemDamage = Integer.parseInt(parts[2]);
                } catch (NumberFormatException e) {
                    System.err.println("[" + PatTheWorld.MODID + " ModConfig] Invalid item damage value in config for " + configItemId);
                    continue;
                }
            }

            if (registryName.equals(configRegistryName)) {
                if (configItemDamage == -1 || itemDamage == configItemDamage) {
                    return config;
                }
            }
        }
        return null;
    }
}