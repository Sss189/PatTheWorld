package com.pattheworld.config;

import com.pattheworld.config.ModConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.fml.client.config.GuiButtonExt;

import java.io.IOException;

public class CommandListGUI extends GuiScreen {
    private final GuiScreen parentScreen;
    private final ModConfig.ItemPatConfig itemConfig;
    private int scrollOffset = 0;
    private static final int ITEMS_PER_PAGE = 8;

    public CommandListGUI(GuiScreen parent, ModConfig.ItemPatConfig config) {
        this.parentScreen = parent;
        this.itemConfig = config;
    }

    @Override
    public void initGui() {
        this.buttonList.clear();
        int startY = 40;
        int spacing = 24;
        int buttonWidth = 150;
        int smallButtonWidth = 45;

        // Display commands with edit/delete buttons
        for (int i = 0; i < ITEMS_PER_PAGE; i++) {
            int commandIndex = i + scrollOffset;
            if (commandIndex < itemConfig.commandList.size()) {
                String command = itemConfig.commandList.get(commandIndex);
                // Truncate command text if too long
                String buttonText = "Edit: " + (command.length() > 20 ? command.substring(0, 17) + "..." : command);

                // --- Corrected button X-coordinate calculation ---
                int totalButtonsWidth = buttonWidth + smallButtonWidth + 10; // Total width of two buttons + gap
                int buttonsStartX = this.width / 2 - totalButtonsWidth / 2;

                this.buttonList.add(new GuiButtonExt(100 + commandIndex, buttonsStartX, startY + i * spacing, buttonWidth, 20, buttonText));
                this.buttonList.add(new GuiButtonExt(200 + commandIndex, buttonsStartX + buttonWidth + 10, startY + i * spacing, smallButtonWidth, 20, "Delete"));
            }
        }

        // Navigation buttons
        int navButtonY = this.height - 50;
        this.buttonList.add(new GuiButtonExt(300, this.width / 2 - 100, navButtonY, 98, 20, "Add New Command"));
        this.buttonList.add(new GuiButtonExt(301, this.width / 2 + 2, navButtonY, 98, 20, "Back"));

        // Scroll buttons
        if (itemConfig.commandList.size() > ITEMS_PER_PAGE) {
            // --- Corrected scroll button X-coordinates ---
            int rectWidth = 240; // Derived from rectX2 - rectX1 in drawScreen
            int rectLeftEdge = this.width / 2 - rectWidth / 2;
            int rectRightEdge = this.width / 2 + rectWidth / 2;

            this.buttonList.add(new GuiButtonExt(302, rectLeftEdge - 25, this.height / 2 - 10, 20, 20, "<")); // Left arrow slightly to the left
            this.buttonList.add(new GuiButtonExt(303, rectRightEdge + 5, this.height / 2 - 10, 20, 20, ">")); // Right arrow slightly to the right
        }
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        if (button.id == 301) { // Back
            ModConfig.saveConfig();
            Minecraft.getMinecraft().displayGuiScreen(this.parentScreen);
        } else if (button.id == 300) { // Add New Command
            itemConfig.commandList.add("/say Hello, {player}!"); // Default command
            ModConfig.saveConfig();
            initGui(); // Re-initialize to update the list
        } else if (button.id >= 100 && button.id < 200) { // Edit Command
            int index = button.id - 100;
            if (index < itemConfig.commandList.size()) {
                Minecraft.getMinecraft().displayGuiScreen(new CommandEditGUI(this, itemConfig, index));
            }
        } else if (button.id >= 200 && button.id < 300) { // Delete Command
            int index = button.id - 200;
            if (index < itemConfig.commandList.size()) {
                itemConfig.commandList.remove(index);
                ModConfig.saveConfig();
                // Adjust scroll offset if deleted item was before current view
                if (scrollOffset > 0 && scrollOffset >= itemConfig.commandList.size() - ITEMS_PER_PAGE) {
                    scrollOffset = Math.max(0, itemConfig.commandList.size() - ITEMS_PER_PAGE);
                }
                initGui(); // Re-initialize to update the list
            }
        } else if (button.id == 302) { // Scroll Left
            scrollOffset = Math.max(0, scrollOffset - ITEMS_PER_PAGE);
            initGui();
        } else if (button.id == 303) { // Scroll Right
            if (itemConfig.commandList.size() > ITEMS_PER_PAGE) {
                scrollOffset = Math.min(itemConfig.commandList.size() - ITEMS_PER_PAGE, scrollOffset + ITEMS_PER_PAGE);
            }
            initGui();
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        this.drawCenteredString(this.fontRenderer, "Manage Commands for " + itemConfig.itemId.substring(itemConfig.itemId.lastIndexOf(":") + 1), this.width / 2, 20, 0xFFFFFF);

        // 移除了导致奇怪矩形的背景绘制代码
        // 成功案例(SpecificMobsListGUI)中移除了所有GuiUtils.drawGradientRect调用

        super.drawScreen(mouseX, mouseY, partialTicks);
    }
}