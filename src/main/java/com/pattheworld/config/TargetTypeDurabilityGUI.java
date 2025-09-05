package com.pattheworld.config;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraftforge.fml.client.config.GuiButtonExt;
import net.minecraft.util.text.TextFormatting;

import java.io.IOException;

public class TargetTypeDurabilityGUI extends GuiScreen {
    private final GuiScreen parentScreen;
    private final ModConfig.ItemPatConfig currentItemConfig;

    // Toggle Buttons
    private GuiButtonExt toggleAllMobs;
    private GuiButtonExt toggleCreatureMobs;
    private GuiButtonExt toggleMonsterMobs;
    private GuiButtonExt toggleWaterCreatures;
    private GuiButtonExt toggleAmbientMobs;

    // Durability Input Fields
    private GuiTextField durabilityAllMobs;
    private GuiTextField durabilityCreatureMobs;
    private GuiTextField durabilityMonsterMobs;
    private GuiTextField durabilityWaterCreatures;
    private GuiTextField durabilityAmbientMobs;

    // Back Button
    private GuiButtonExt backButton;

    // Add these as member variables
    private int buttonWidth;
    private int fieldWidth;


    public TargetTypeDurabilityGUI(GuiScreen parent, ModConfig.ItemPatConfig config) {
        this.parentScreen = parent;
        this.currentItemConfig = config;
    }

    @Override
    public void initGui() {
        this.buttonList.clear();

        // Calculate center for horizontal positioning
        int centerX = this.width / 2;

        // Adjust startY to move everything down
        int startY = 60; // Increased from 40 to 60 to move elements down

        // Assign values to the member variables
        this.buttonWidth = 160; // Increased button width
        int buttonHeight = 20;
        this.fieldWidth = 25; // Decreased field width
        int spacing = 25;

        // 1. All Mobs Toggle
        int totalRowWidth = this.buttonWidth + 5 + this.fieldWidth; // 5 is the gap between button and field
        int leftColumnX = centerX - totalRowWidth / 2;
        int rightColumnX = leftColumnX + this.buttonWidth + 5;

        toggleAllMobs = new GuiButtonExt(0, leftColumnX, startY, this.buttonWidth, buttonHeight, "");
        this.buttonList.add(toggleAllMobs);
        durabilityAllMobs = new GuiTextField(1, fontRenderer, rightColumnX, startY, this.fieldWidth, buttonHeight);
        durabilityAllMobs.setText(String.valueOf(currentItemConfig.allMobsDurabilityCost.getOrDefault("default", 0)));
        durabilityAllMobs.setMaxStringLength(3);

        // 2. Passive Mobs Toggle
        toggleCreatureMobs = new GuiButtonExt(2, leftColumnX, startY + spacing, this.buttonWidth, buttonHeight, "");
        this.buttonList.add(toggleCreatureMobs);
        durabilityCreatureMobs = new GuiTextField(3, fontRenderer, rightColumnX, startY + spacing, this.fieldWidth, buttonHeight);
        durabilityCreatureMobs.setText(String.valueOf(currentItemConfig.creatureMobDurabilityCost.getOrDefault("default", 0)));
        durabilityCreatureMobs.setMaxStringLength(3);

        // 3. Monster Mobs Toggle
        toggleMonsterMobs = new GuiButtonExt(4, leftColumnX, startY + spacing*2, this.buttonWidth, buttonHeight, "");
        this.buttonList.add(toggleMonsterMobs);
        durabilityMonsterMobs = new GuiTextField(5, fontRenderer, rightColumnX, startY + spacing*2, this.fieldWidth, buttonHeight);
        durabilityMonsterMobs.setText(String.valueOf(currentItemConfig.monsterMobDurabilityCost.getOrDefault("default", 0)));
        durabilityMonsterMobs.setMaxStringLength(3);

        // 4. Water Creatures Toggle
        toggleWaterCreatures = new GuiButtonExt(6, leftColumnX, startY + spacing*3, this.buttonWidth, buttonHeight, "");
        this.buttonList.add(toggleWaterCreatures);
        durabilityWaterCreatures = new GuiTextField(7, fontRenderer, rightColumnX, startY + spacing*3, this.fieldWidth, buttonHeight);
        durabilityWaterCreatures.setText(String.valueOf(currentItemConfig.waterCreatureMobDurabilityCost.getOrDefault("default", 0)));
        durabilityWaterCreatures.setMaxStringLength(3);

        // 5. Ambient Mobs Toggle
        toggleAmbientMobs = new GuiButtonExt(8, leftColumnX, startY + spacing*4, this.buttonWidth, buttonHeight, "");
        this.buttonList.add(toggleAmbientMobs);
        durabilityAmbientMobs = new GuiTextField(9, fontRenderer, rightColumnX, startY + spacing*4, this.fieldWidth, buttonHeight);
        durabilityAmbientMobs.setText(String.valueOf(currentItemConfig.ambientMobDurabilityCost.getOrDefault("default", 0)));
        durabilityAmbientMobs.setMaxStringLength(3);

        // Back Button
        backButton = new GuiButtonExt(10, centerX - 50, startY + spacing*5 + 20, 100, 20, "Save and Return"); // Shifted down more
        this.buttonList.add(backButton);

        // Update Button States and Visibility
        updateAllElementStates();
    }

    private void updateButtonTexts() {
        toggleAllMobs.displayString = getToggleText("All Mobs", currentItemConfig.patAllMobs);
        toggleCreatureMobs.displayString = getToggleText("Passive Mobs", currentItemConfig.patCreatureMobs);
        toggleMonsterMobs.displayString = getToggleText("Monster Mobs", currentItemConfig.patMonsterMobs);
        toggleWaterCreatures.displayString = getToggleText("Water Creatures", currentItemConfig.patWaterCreatureMobs);
        toggleAmbientMobs.displayString = getToggleText("Ambient Mobs", currentItemConfig.patAmbientMobs);
    }

    private String getToggleText(String label, boolean enabled) {
        return label + ": " + (enabled ? TextFormatting.GREEN + "true" : TextFormatting.RED + "false");
    }

    // New method to handle visibility of other elements
    private void updateOtherElementsVisibility() {
        boolean allMobsEnabled = currentItemConfig.patAllMobs;

        // Set visibility for Creature Mobs
        toggleCreatureMobs.visible = !allMobsEnabled;
        durabilityCreatureMobs.setVisible(!allMobsEnabled);

        // Set visibility for Monster Mobs
        toggleMonsterMobs.visible = !allMobsEnabled;
        durabilityMonsterMobs.setVisible(!allMobsEnabled);

        // Set visibility for Water Creatures
        toggleWaterCreatures.visible = !allMobsEnabled;
        durabilityWaterCreatures.setVisible(!allMobsEnabled);

        // Set visibility for Ambient Mobs
        toggleAmbientMobs.visible = !allMobsEnabled;
        durabilityAmbientMobs.setVisible(!allMobsEnabled);
    }

    // Call this after any change that might affect visibility
    private void updateAllElementStates() {
        updateButtonTexts();
        updateOtherElementsVisibility();
    }


    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        if (button == backButton) {
            saveChanges();
            Minecraft.getMinecraft().displayGuiScreen(parentScreen);
            return;
        }

        // Toggle Switch States
        if (button == toggleAllMobs) {
            currentItemConfig.patAllMobs = !currentItemConfig.patAllMobs;
        } else if (button == toggleCreatureMobs) {
            // Only allow toggling if All Mobs is NOT enabled
            if (!currentItemConfig.patAllMobs) {
                currentItemConfig.patCreatureMobs = !currentItemConfig.patCreatureMobs;
            }
        } else if (button == toggleMonsterMobs) {
            if (!currentItemConfig.patAllMobs) {
                currentItemConfig.patMonsterMobs = !currentItemConfig.patMonsterMobs;
            }
        } else if (button == toggleWaterCreatures) {
            if (!currentItemConfig.patAllMobs) {
                currentItemConfig.patWaterCreatureMobs = !currentItemConfig.patWaterCreatureMobs;
            }
        } else if (button == toggleAmbientMobs) {
            if (!currentItemConfig.patAllMobs) {
                currentItemConfig.patAmbientMobs = !currentItemConfig.patAmbientMobs;
            }
        }

        updateAllElementStates(); // Re-evaluate all states after any button action
    }

    private void saveChanges() {
        try {
            currentItemConfig.allMobsDurabilityCost.put("default", Integer.parseInt(durabilityAllMobs.getText()));

            // Only save durability for other types if All Mobs is NOT enabled
            if (!currentItemConfig.patAllMobs) {
                currentItemConfig.creatureMobDurabilityCost.put("default", Integer.parseInt(durabilityCreatureMobs.getText()));
                currentItemConfig.monsterMobDurabilityCost.put("default", Integer.parseInt(durabilityMonsterMobs.getText()));
                currentItemConfig.waterCreatureMobDurabilityCost.put("default", Integer.parseInt(durabilityWaterCreatures.getText()));
                currentItemConfig.ambientMobDurabilityCost.put("default", Integer.parseInt(durabilityAmbientMobs.getText()));
            } else {
                // If All Mobs is enabled, ensure other durability costs are reset/ignored
                currentItemConfig.creatureMobDurabilityCost.put("default", 0);
                currentItemConfig.monsterMobDurabilityCost.put("default", 0);
                currentItemConfig.waterCreatureMobDurabilityCost.put("default", 0);
                currentItemConfig.ambientMobDurabilityCost.put("default", 0);
            }
        } catch (NumberFormatException e) {
            // Ignore invalid input, values will remain as they were before parse attempt
        }
        ModConfig.saveConfig();
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();

        // Title
        // Re-calculate centerX as 'this.width' might change due to window resizing if not done in initGui
        int centerX = this.width / 2;
        this.drawCenteredString(fontRenderer, "Mob Patting Configuration", centerX, 30, 0xFFFFFF); // Adjust title Y to be fixed

        super.drawScreen(mouseX, mouseY, partialTicks); // Draws buttons that are visible

        // Draw Durability Labels and Text Fields ONLY if they are visible
        if (durabilityAllMobs.getVisible()) { // Check visibility for drawing the label too
            this.drawString(fontRenderer, "DurabilityCost:", durabilityAllMobs.x, durabilityAllMobs.y - 10, 0xFFFFFF); // Place above the first durability field
            durabilityAllMobs.drawTextBox();
        }

        // Draw other text fields only if they are visible
        if (durabilityCreatureMobs.getVisible()) {
            durabilityCreatureMobs.drawTextBox();
        }
        if (durabilityMonsterMobs.getVisible()) {
            durabilityMonsterMobs.drawTextBox();
        }
        if (durabilityWaterCreatures.getVisible()) {
            durabilityWaterCreatures.drawTextBox();
        }
        if (durabilityAmbientMobs.getVisible()) {
            durabilityAmbientMobs.drawTextBox();
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        super.mouseClicked(mouseX, mouseY, mouseButton);

        // Only process clicks for visible text fields
        if (durabilityAllMobs.getVisible()) {
            durabilityAllMobs.mouseClicked(mouseX, mouseY, mouseButton);
        }
        if (durabilityCreatureMobs.getVisible()) {
            durabilityCreatureMobs.mouseClicked(mouseX, mouseY, mouseButton);
        }
        if (durabilityMonsterMobs.getVisible()) {
            durabilityMonsterMobs.mouseClicked(mouseX, mouseY, mouseButton);
        }
        if (durabilityWaterCreatures.getVisible()) {
            durabilityWaterCreatures.mouseClicked(mouseX, mouseY, mouseButton);
        }
        if (durabilityAmbientMobs.getVisible()) {
            durabilityAmbientMobs.mouseClicked(mouseX, mouseY, mouseButton);
        }
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (keyCode == 1) { // ESC key
            saveChanges();
            Minecraft.getMinecraft().displayGuiScreen(parentScreen);
            return;
        }

        // Handle numerical input ONLY if the field is focused and visible
        if (durabilityAllMobs.isFocused() && durabilityAllMobs.getVisible()) {
            if (Character.isDigit(typedChar) || keyCode == 14) { // Allow only digits and backspace
                durabilityAllMobs.textboxKeyTyped(typedChar, keyCode);
            }
        } else if (durabilityCreatureMobs.isFocused() && durabilityCreatureMobs.getVisible()) {
            if (Character.isDigit(typedChar) || keyCode == 14) {
                durabilityCreatureMobs.textboxKeyTyped(typedChar, keyCode);
            }
        } else if (durabilityMonsterMobs.isFocused() && durabilityMonsterMobs.getVisible()) {
            if (Character.isDigit(typedChar) || keyCode == 14) {
                durabilityMonsterMobs.textboxKeyTyped(typedChar, keyCode);
            }
        } else if (durabilityWaterCreatures.isFocused() && durabilityWaterCreatures.getVisible()) {
            if (Character.isDigit(typedChar) || keyCode == 14) {
                durabilityWaterCreatures.textboxKeyTyped(typedChar, keyCode);
            }
        } else if (durabilityAmbientMobs.isFocused() && durabilityAmbientMobs.getVisible()) {
            if (Character.isDigit(typedChar) || keyCode == 14) {
                durabilityAmbientMobs.textboxKeyTyped(typedChar, keyCode);
            }
        } else {
            super.keyTyped(typedChar, keyCode);
        }
    }

    @Override
    public void updateScreen() {
        // Update cursor for visible text fields only
        if (durabilityAllMobs.getVisible()) {
            durabilityAllMobs.updateCursorCounter();
        }
        if (durabilityCreatureMobs.getVisible()) {
            durabilityCreatureMobs.updateCursorCounter();
        }
        if (durabilityMonsterMobs.getVisible()) {
            durabilityMonsterMobs.updateCursorCounter();
        }
        if (durabilityWaterCreatures.getVisible()) {
            durabilityWaterCreatures.updateCursorCounter();
        }
        if (durabilityAmbientMobs.getVisible()) {
            durabilityAmbientMobs.updateCursorCounter();
        }
    }

    @Override
    public void onGuiClosed() {
        saveChanges();
        super.onGuiClosed();
    }
}