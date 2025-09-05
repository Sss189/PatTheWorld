package com.pattheworld.config;

import com.pattheworld.config.ModConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.fml.client.config.GuiButtonExt;

import java.io.IOException;
import java.util.ArrayList;

public class BlacklistGUI extends GuiScreen {
    private final GuiScreen parentScreen;
    private int scrollOffset = 0;
    private static final int ITEMS_PER_PAGE = 8;

    public BlacklistGUI(GuiScreen parent) {
        this.parentScreen = parent;
        // Ensure blacklist is a mutable Set
        if (ModConfig.getConfigData().pattingBlacklist == null) {
            ModConfig.getConfigData().pattingBlacklist = new java.util.HashSet<>();
        } else {
            ModConfig.getConfigData().pattingBlacklist = new java.util.HashSet<>(ModConfig.getConfigData().pattingBlacklist);
        }
    }

    @Override
    public void initGui() {
        this.buttonList.clear();
        int startY = 40;
        int spacing = 24;
        int buttonWidth = 150;
        int smallButtonWidth = 45;

        ArrayList<String> blacklist = new ArrayList<>(ModConfig.getConfigData().pattingBlacklist);

        // Display items with edit/delete buttons
        for (int i = 0; i < ITEMS_PER_PAGE; i++) {
            int entryIndex = i + scrollOffset;
            if (entryIndex < blacklist.size()) {
                String entry = blacklist.get(entryIndex);
                String buttonText = "Entry: " + entry.substring(entry.lastIndexOf(":") + 1);
                // 按钮的 X 坐标与背景框保持一致
                this.buttonList.add(new GuiButtonExt(100 + entryIndex, this.width / 2 - (buttonWidth + smallButtonWidth + 10) / 2, startY + i * spacing, buttonWidth, 20, buttonText));
                this.buttonList.add(new GuiButtonExt(200 + entryIndex, this.width / 2 - (buttonWidth + smallButtonWidth + 10) / 2 + buttonWidth + 10, startY + i * spacing, smallButtonWidth, 20, "Delete"));
            }
        }

        // Navigation buttons
        int navButtonY = this.height - 50;
        this.buttonList.add(new GuiButtonExt(300, this.width / 2 - 100, navButtonY, 98, 20, "Add New Entry"));
        this.buttonList.add(new GuiButtonExt(301, this.width / 2 + 2, navButtonY, 98, 20, "Back"));

        // Scroll buttons
        if (blacklist.size() > ITEMS_PER_PAGE) {
            // 滚动按钮的 X 坐标也需要与列表区域对齐
            this.buttonList.add(new GuiButtonExt(302, this.width / 2 - 120 - 25, this.height / 2 - 10, 20, 20, "<")); // 左箭头稍微偏左
            this.buttonList.add(new GuiButtonExt(303, this.width / 2 + 120 + 5, this.height / 2 - 10, 20, 20, ">")); // 右箭头稍微偏右
        }
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        ArrayList<String> blacklist = new ArrayList<>(ModConfig.getConfigData().pattingBlacklist); // Create a mutable copy

        if (button.id == 301) { // Back
            ModConfig.saveConfig();
            Minecraft.getMinecraft().displayGuiScreen(this.parentScreen);
        } else if (button.id == 300) { // Add New Entry
            ModConfig.getConfigData().pattingBlacklist.add("minecraft:creeper"); // Default entry
            ModConfig.saveConfig();
            initGui(); // Re-initialize to update the list
        } else if (button.id >= 100 && button.id < 200) { // Edit Entry (re-purposing edit button for blacklist)
            int index = button.id - 100;
            if (index < blacklist.size()) {
                Minecraft.getMinecraft().displayGuiScreen(new BlacklistEntryEditGUI(this, blacklist.get(index)));
            }
        } else if (button.id >= 200 && button.id < 300) { // Delete Entry
            int index = button.id - 200;
            if (index < blacklist.size()) {
                ModConfig.getConfigData().pattingBlacklist.remove(blacklist.get(index));
                ModConfig.saveConfig();
                // Adjust scroll offset if deleted item was before current view
                if (scrollOffset > 0 && scrollOffset >= ModConfig.getConfigData().pattingBlacklist.size() - ITEMS_PER_PAGE) {
                    scrollOffset = Math.max(0, ModConfig.getConfigData().pattingBlacklist.size() - ITEMS_PER_PAGE);
                }
                initGui(); // Re-initialize to update the list
            }
        } else if (button.id == 302) { // Scroll Left
            scrollOffset = Math.max(0, scrollOffset - ITEMS_PER_PAGE);
            initGui();
        } else if (button.id == 303) { // Scroll Right
            if (blacklist.size() > ITEMS_PER_PAGE) {
                scrollOffset = Math.min(blacklist.size() - ITEMS_PER_PAGE, scrollOffset + ITEMS_PER_PAGE);
            }
            initGui();
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        this.drawCenteredString(this.fontRenderer, "Patting Blacklist", this.width / 2, 20, 0xFFFFFF);

        // 移除了所有GuiUtils.drawGradientRect调用
        // 成功案例中移除了背景矩形绘制

        super.drawScreen(mouseX, mouseY, partialTicks);
    }
}