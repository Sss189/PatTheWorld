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

    // --- 配置加载与保存 ---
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
                // TODO: 在这里添加版本检测逻辑，例如处理旧配置的兼容性
                // For example, if you add a new field, you might want to add it to existing configs:
                // if (configData.someNewField == null) {
                //     configData.someNewField = defaultValue;
                // }
            } catch (Exception e) {
                System.err.println("[" + PatTheWorld.MODID + " ModConfig] Error loading config file: " + e.getMessage());
                e.printStackTrace();
                configData = createDefaultConfig();
            }
            // Always save after loading to ensure the file format is up-to-date
            // and potentially new default fields are written.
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

    // --- 默认配置创建 ---
    // ModConfig.java - createDefaultConfig() 方法中

    private static ConfigData createDefaultConfig() {
        ConfigData defaultConfig = new ConfigData();

        defaultConfig.enableItemBoundPatting = true;
        defaultConfig.pattingBlacklist = new HashSet<>(Arrays.asList("minecraft:zombie", "minecraft:skeleton"));
        defaultConfig.enablePlayerDebugMessages = false;
        defaultConfig.handTextureScale = 1.0F;

        List<ItemPatConfig> defaultItemPatConfigs = new ArrayList<>();

        // 示例 1: "minecraft:stick" - 可以拍打被动生物和环境生物，并对特定生物有特殊耐久消耗
        Map<String, Integer> stickSpecificMobDurability = new HashMap<>();
        stickSpecificMobDurability.put("minecraft:magma_cube", 10);
        stickSpecificMobDurability.put("minecraft:bat", 0);
        stickSpecificMobDurability.put("minecraft:cow", 1);

        Map<String, Integer> stickCreatureMobDurability = new HashMap<>();
        stickCreatureMobDurability.put("default", 1);

        Map<String, Integer> stickAmbientMobDurability = new HashMap<>();
        stickAmbientMobDurability.put("default", 2);

        Map<String, Integer> stickWaterCreatureMobDurability = new HashMap<>();
        stickWaterCreatureMobDurability.put("default", 3);

        Map<String, Integer> stickMonsterMobDurability = new HashMap<>();
        stickMonsterMobDurability.put("default", 5);

        // ⭐ 修改这里的 itemId 以包含数据值 ⭐
        // 例如：如果你想让 "minecraft:stick" 匹配所有数据值的木棍，就只写 "minecraft:stick"
        defaultItemPatConfigs.add(new ItemPatConfig(
                "minecraft:stick", // 匹配任何数据值的 minecraft:stick
                1.0, 5, 100.0, 60,
                Arrays.asList("give @p minecraft:apple", "give @p minecraft:diamond"),
                new HashSet<>(Arrays.asList("minecraft:sheep", "minecraft:cow", "minecraft:bat", "minecraft:zombie")),
                stickSpecificMobDurability,
                true, stickCreatureMobDurability,
                true, stickMonsterMobDurability,
                true, stickWaterCreatureMobDurability,
                true, stickAmbientMobDurability,
                false, new HashMap<>(),
                1.0F
        ));





        // 示例 2: "minecraft:golden_sword" - 可以拍打所有生物，通用耐久消耗为0
        Map<String, Integer> goldenSwordAllMobsDurability = new HashMap<>();
        goldenSwordAllMobsDurability.put("default", 0);

        defaultItemPatConfigs.add(new ItemPatConfig(
                "minecraft:golden_sword", // 匹配任何数据值的金剑
                100.0, 30, 1.5, 600,
                Arrays.asList("effect @p strength 10 0", "summon lightning_bolt ~ ~ ~"),
                new HashSet<>(),
                new HashMap<>(),
                false, new HashMap<>(),
                false, new HashMap<>(),
                false, new HashMap<>(),
                false, new HashMap<>(),
                true, goldenSwordAllMobsDurability,
                1.5F
        ));

        // 示例 3: "minecraft:iron_sword" - 仅拍打敌对生物，且对僵尸有额外消耗
        Map<String, Integer> ironSwordMonsterMobDurability = new HashMap<>();
        ironSwordMonsterMobDurability.put("default", 3);

        Map<String, Integer> ironSwordSpecificMobDurability = new HashMap<>();
        ironSwordSpecificMobDurability.put("minecraft:zombie", 5);

        defaultItemPatConfigs.add(new ItemPatConfig(
                "minecraft:iron_sword", // 匹配任何数据值的铁剑
                50.0, 15, 1.2, 300,
                Arrays.asList("xp 10 @p"),
                new HashSet<>(Arrays.asList("minecraft:spider")),
                ironSwordSpecificMobDurability,
                false, new HashMap<>(),
                true, ironSwordMonsterMobDurability,
                false, new HashMap<>(),
                false, new HashMap<>(),
                false, new HashMap<>(),
                0.8F
        ));

        defaultConfig.itemPatConfigs = defaultItemPatConfigs;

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

    // --- ConfigData 内部类 ---
    public static class ConfigData {
        public boolean enableItemBoundPatting;
        public Set<String> pattingBlacklist;
        public List<ItemPatConfig> itemPatConfigs;
        public boolean enablePlayerDebugMessages;
        public float handTextureScale; // ⭐ NEW FIELD ⭐

        public ConfigData() {
            this.pattingBlacklist = new HashSet<>();
            this.itemPatConfigs = new ArrayList<>();
            this.enablePlayerDebugMessages = true;
            this.handTextureScale = 1.0F; // ⭐ DEFAULT VALUE SET HERE ⭐
        }
    }

    // --- ItemPatConfig 类 (修改以支持多类型和分级耐久度) ---
    public static class ItemPatConfig {
        public String itemId;
        public double commandTriggerChance;
        public int commandCooldownSeconds;
        public double rewardMultiplier;
        public int rewardBoostCooldownSeconds;
        public List<String> commandList;

        // SPECIFIC_MOBS 现在是单独的列表
        public Set<String> patSpecificMobs;

        // 新增的布尔开关，用于启用/禁用对特定生物类型的拍打
        public boolean patCreatureMobs;
        public boolean patMonsterMobs;
        public boolean patWaterCreatureMobs;
        public boolean patAmbientMobs;
        public boolean patAllMobs; // 作为一个"覆盖所有"的选项

        // 各自生物类型的耐久消耗映射，"default"键用于通用消耗
        public Map<String, Integer> creatureMobDurabilityCost;
        public Map<String, Integer> monsterMobDurabilityCost;
        public Map<String, Integer> waterCreatureMobDurabilityCost;
        public Map<String, Integer> ambientMobDurabilityCost;
        public Map<String, Integer> allMobsDurabilityCost; // 用于 patAllMobs

        // SPECIFIC_MOBS 的耐久消耗
        // Key: 生物注册名，Value: 对应的耐久消耗
        public Map<String, Integer> specificMobDurabilityCost;

        public float handTextureScale; // ⭐ 新增字段：手部贴图缩放比例 ⭐

        public ItemPatConfig() {
            this.commandList = new ArrayList<>();
            this.patSpecificMobs = new HashSet<>();
            this.creatureMobDurabilityCost = new HashMap<>();
            this.monsterMobDurabilityCost = new HashMap<>();
            this.waterCreatureMobDurabilityCost = new HashMap<>();
            this.ambientMobDurabilityCost = new HashMap<>();
            this.allMobsDurabilityCost = new HashMap<>();
            this.specificMobDurabilityCost = new HashMap<>();
            this.handTextureScale = 1.0F; // 默认值
        }

        public ItemPatConfig(String itemId, double commandTriggerChance, int commandCooldownSeconds,
                             double rewardMultiplier, int rewardBoostCooldownSeconds, List<String> commandList,
                             Set<String> patSpecificMobs,
                             Map<String, Integer> specificMobDurabilityCost,
                             // 新增参数用于布尔开关和各自的耐久映射
                             boolean patCreatureMobs, Map<String, Integer> creatureMobDurabilityCost,
                             boolean patMonsterMobs, Map<String, Integer> monsterMobDurabilityCost,
                             boolean patWaterCreatureMobs, Map<String, Integer> waterCreatureMobDurabilityCost,
                             boolean patAmbientMobs, Map<String, Integer> ambientMobDurabilityCost,
                             boolean patAllMobs, Map<String, Integer> allMobsDurabilityCost,
                             float handTextureScale) { // ⭐ 新增构造函数参数 ⭐
            this.itemId = itemId;
            this.commandTriggerChance = commandTriggerChance;
            this.commandCooldownSeconds = commandCooldownSeconds;
            this.rewardMultiplier = rewardMultiplier;
            this.rewardBoostCooldownSeconds = rewardBoostCooldownSeconds;
            this.commandList = commandList != null ? new ArrayList<>(commandList) : new ArrayList<>();

            this.patSpecificMobs = patSpecificMobs != null ? new HashSet<>(patSpecificMobs) : new HashSet<>();
            this.specificMobDurabilityCost = specificMobDurabilityCost != null ?
                    new HashMap<>(specificMobDurabilityCost) : new HashMap<>();

            // 初始化新的布尔开关和各自的映射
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

            this.handTextureScale = handTextureScale; // ⭐ 赋值新字段 ⭐
        }
    }

    // --- 公共 Getter 方法 ---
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
         // Ensure the scale is between 1.0F and 5.0F
         return Math.max(1.0F, Math.min(5.0F, getConfigData().handTextureScale));
     }

// ModConfig.java

    public static ItemPatConfig getItemConfig(ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        String registryName = stack.getItem().getRegistryName() != null ? stack.getItem().getRegistryName().toString() : "";
        int itemDamage = stack.getItemDamage(); // 获取物品的数据值/耐久值

        for (ItemPatConfig config : getConfigData().itemPatConfigs) {
            // 解析配置中的 itemId 字符串
            String configItemId = config.itemId;
            String[] parts = configItemId.split(":");
            String configRegistryName = parts[0] + ":" + parts[1]; // 假设格式为 modid:itemname
            int configItemDamage = -1; // 默认-1表示匹配所有数据值

            if (parts.length > 2) {
                try {
                    configItemDamage = Integer.parseInt(parts[2]);
                } catch (NumberFormatException e) {
                    System.err.println("[" + PatTheWorld.MODID + " ModConfig] Invalid item damage value in config for " + configItemId);
                    // 异常处理：如果数据值无效，可以跳过此配置或记录错误
                    continue;
                }
            }

            // 检查注册名是否匹配
            if (registryName.equals(configRegistryName)) {
                // 如果配置中指定了数据值，则必须完全匹配
                // 如果配置中数据值为 -1 (通过配置字符串未指定数据值)，则匹配该物品的所有数据值
                if (configItemDamage == -1 || itemDamage == configItemDamage) {
                    return config;
                }
            }
        }
        return null;
    }
}