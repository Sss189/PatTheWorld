package com.pattheworld.config;

import com.pattheworld.config.ModConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.fml.client.config.GuiButtonExt;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class PattingItemListGUI extends GuiScreen {
    private final GuiScreen parentScreen;
    private int scrollOffset = 0;
    private static final int ITEMS_PER_PAGE = 8;

    public PattingItemListGUI(GuiScreen parent) {
        this.parentScreen = parent;
    }

    @Override
    public void initGui() {
        this.buttonList.clear();
        int startY = 40;
        int spacing = 24;
        int buttonWidth = 150;
        int smallButtonWidth = 45;

        ArrayList<ModConfig.ItemPatConfig> patConfigs = new ArrayList<>(ModConfig.getConfigData().itemPatConfigs);

        for (int i = 0; i < ITEMS_PER_PAGE; i++) {
            int configIndex = i + scrollOffset;
            if (configIndex < patConfigs.size()) {
                ModConfig.ItemPatConfig config = patConfigs.get(configIndex);
                String buttonText = "Edit: " + config.itemId.substring(config.itemId.lastIndexOf(":") + 1);

                int totalButtonsWidth = buttonWidth + smallButtonWidth + 10;
                int buttonsStartX = this.width / 2 - totalButtonsWidth / 2;

                this.buttonList.add(new GuiButtonExt(100 + configIndex, buttonsStartX, startY + i * spacing, buttonWidth, 20, buttonText));
                this.buttonList.add(new GuiButtonExt(200 + configIndex, buttonsStartX + buttonWidth + 10, startY + i * spacing, smallButtonWidth, 20, "Delete"));
            }
        }

        int navButtonY = this.height - 50;
        this.buttonList.add(new GuiButtonExt(300, this.width / 2 - 100, navButtonY, 98, 20, "Add New Item"));
        this.buttonList.add(new GuiButtonExt(301, this.width / 2 + 2, navButtonY, 98, 20, "Back"));

        if (patConfigs.size() > ITEMS_PER_PAGE) {
            int rectWidth = 240;
            int rectLeftEdge = this.width / 2 - rectWidth / 2;
            int rectRightEdge = this.width / 2 + rectWidth / 2;

            this.buttonList.add(new GuiButtonExt(302, rectLeftEdge - 25, this.height / 2 - 10, 20, 20, "<"));
            this.buttonList.add(new GuiButtonExt(303, rectRightEdge + 5, this.height / 2 - 10, 20, 20, ">"));
        }
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        if (button.id == 301) {
            ModConfig.saveConfig();
            Minecraft.getMinecraft().displayGuiScreen(this.parentScreen);
        } else if (button.id == 300) {
            // Define default values for the new ItemPatConfig
            Set<String> defaultPatSpecificMobs = new HashSet<>();
            Map<String, Integer> defaultSpecificMobDurabilityCost = new HashMap<>();

            // Default durability costs for different creature types
            // Using "default" key for general cost for that type
            Map<String, Integer> defaultCreatureMobDurability = new HashMap<>();
            defaultCreatureMobDurability.put("default", 1);

            Map<String, Integer> defaultMonsterMobDurability = new HashMap<>();
            defaultMonsterMobDurability.put("default", 3);

            Map<String, Integer> defaultWaterCreatureMobDurability = new HashMap<>();
            defaultWaterCreatureMobDurability.put("default", 2);

            Map<String, Integer> defaultAmbientMobDurability = new HashMap<>();
            defaultAmbientMobDurability.put("default", 1);

            Map<String, Integer> defaultAllMobsDurability = new HashMap<>();
            defaultAllMobsDurability.put("default", 0); // If 'patAllMobs' is true, default to 0 durability cost

            ModConfig.ItemPatConfig newItem = new ModConfig.ItemPatConfig(
                    "minecraft:wooden_hoe", // Default item ID
                    1.0,                    // commandTriggerChance
                    5,                      // commandCooldownSeconds
                    1.0,                    // rewardMultiplier
                    60,                     // rewardBoostCooldownSeconds
                    new ArrayList<>(),      // commandList (empty by default)
                    defaultPatSpecificMobs,
                    defaultSpecificMobDurabilityCost,
                    // New boolean flags for creature types and their respective durability maps
                    true,  // patCreatureMobs (can pat passive mobs by default)
                    defaultCreatureMobDurability,
                    true,  // patMonsterMobs (can pat hostile mobs by default)
                    defaultMonsterMobDurability,
                    false, // patWaterCreatureMobs
                    defaultWaterCreatureMobDurability,
                    false, // patAmbientMobs
                    defaultAmbientMobDurability,
                    false, // patAllMobs (setting to false by default, to allow individual type control)
                    defaultAllMobsDurability,
                    // ⭐ 新增：为新物品配置设置默认手部贴图缩放比例 ⭐
                    1.0F // Default handTextureScale
            );

            ModConfig.getConfigData().itemPatConfigs.add(newItem);
            ModConfig.saveConfig();
            Minecraft.getMinecraft().displayGuiScreen(new PattingItemConfigGUI(this, newItem));
        } else if (button.id >= 100 && button.id < 200) {
            int index = button.id - 100;
            List<ModConfig.ItemPatConfig> currentConfigs = ModConfig.getConfigData().itemPatConfigs;
            if (index < currentConfigs.size()) {
                Minecraft.getMinecraft().displayGuiScreen(new PattingItemConfigGUI(this, currentConfigs.get(index)));
            }
        } else if (button.id >= 200 && button.id < 300) {
            int index = button.id - 200;
            List<ModConfig.ItemPatConfig> currentConfigs = ModConfig.getConfigData().itemPatConfigs;
            if (index < currentConfigs.size()) {
                currentConfigs.remove(index);
                ModConfig.saveConfig();

                if (scrollOffset > 0 && scrollOffset >= currentConfigs.size()) {
                    scrollOffset = Math.max(0, currentConfigs.size() - ITEMS_PER_PAGE);
                }
                initGui(); // Re-initialize GUI to refresh list
            }
        } else if (button.id == 302) { // Previous page button
            scrollOffset = Math.max(0, scrollOffset - ITEMS_PER_PAGE);
            initGui();
        } else if (button.id == 303) { // Next page button
            int totalSize = ModConfig.getConfigData().itemPatConfigs.size();
            if (totalSize > scrollOffset + ITEMS_PER_PAGE) {
                scrollOffset += ITEMS_PER_PAGE;
            }
            initGui();
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        this.drawCenteredString(this.fontRenderer, "Manage Patting Items", this.width / 2, 20, 0xFFFFFF);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }
}