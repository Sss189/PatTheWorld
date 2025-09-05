package com.pattheworld.config;

import com.pattheworld.PatTheWorld;
import com.pattheworld.config.ModConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField; // ⭐ Import GuiTextField ⭐
import net.minecraftforge.fml.client.config.GuiButtonExt;
import org.lwjgl.input.Keyboard; // ⭐ Import Keyboard ⭐

import java.io.IOException;

public class MainMenuGUI extends GuiScreen {
    private final GuiScreen parentScreen;
    private GuiButtonExt enablePattingButton;
    private GuiButtonExt enablePlayerDebugMessagesButton;

    // ⭐ NEW GUI ELEMENTS FOR HAND TEXTURE SCALE ⭐
    private GuiTextField handTextureScaleField;
    private GuiButtonExt applyHandTextureScaleButton;

    // For displaying validation hints for the scale field
    private String scaleHint = "";
    private long hintDisplayStartTime = 0;
    private static final long HINT_DURATION_MS = 3000; // 3 seconds

    public MainMenuGUI(GuiScreen parentScreen) {
        this.parentScreen = parentScreen;
    }

    @Override
    public void initGui() {
        this.buttonList.clear();
        Keyboard.enableRepeatEvents(true); // ⭐ Enable repeating events for text field input ⭐

        int buttonWidth = 200;
        int buttonHeight = 20;
        int startY = this.height / 4 + 20;
        int spacing = 24;

        // Button 1: Enable Item Bound Patting
        enablePattingButton = new GuiButtonExt(1, this.width / 2 - buttonWidth / 2, startY, buttonWidth, buttonHeight,
                "Enable Item Bound Patting: " + (ModConfig.getConfigData().enableItemBoundPatting ? "ON" : "OFF"));
        this.buttonList.add(enablePattingButton);

        // Button 2: Manage Patting Items
        this.buttonList.add(new GuiButtonExt(2, this.width / 2 - buttonWidth / 2, startY + spacing, buttonWidth, buttonHeight,
                "Manage Patting Items"));

        // Button 3: Patting Blacklist
        this.buttonList.add(new GuiButtonExt(3, this.width / 2 - buttonWidth / 2, startY + spacing * 2, buttonWidth, buttonHeight,
                "Patting Blacklist"));

        // Button 4: Enable Player Debug Messages
        enablePlayerDebugMessagesButton = new GuiButtonExt(4, this.width / 2 - buttonWidth / 2, startY + spacing * 3, buttonWidth, buttonHeight,
                "Player Debug Messages: " + (ModConfig.getConfigData().enablePlayerDebugMessages ? "ON" : "OFF"));
        this.buttonList.add(enablePlayerDebugMessagesButton);

        // ⭐ NEW: Hand Texture Scale Text Field and Apply Button ⭐
        String scaleLabel = "Hand Texture Scale (1.0-5.0):";
        int labelWidth = this.fontRenderer.getStringWidth(scaleLabel);
        int fieldWidth = 60; // Width for the input number
        int applyButtonWidth = 60; // Width for the "Apply" button

        // Calculate total width of the label, text field, and apply button
        int totalControlWidth = labelWidth + 5 + fieldWidth + 5 + applyButtonWidth;

        // Calculate X position to center the group of controls
        int baseX = this.width / 2 - totalControlWidth / 2;
        int fieldY = startY + spacing * 4; // Position below previous buttons

        // Initialize GuiTextField
        int fieldX = baseX + labelWidth + 5;
        handTextureScaleField = new GuiTextField(5, this.fontRenderer, fieldX, fieldY, fieldWidth, buttonHeight);
        handTextureScaleField.setMaxStringLength(5); // e.g., "5.0" or "1.5"
        handTextureScaleField.setEnableBackgroundDrawing(true);
        handTextureScaleField.setVisible(true);
        handTextureScaleField.setTextColor(0xFFFFFF); // White text

        // Initialize Apply Button
        int applyButtonX = fieldX + fieldWidth + 5;
        applyHandTextureScaleButton = new GuiButtonExt(6, applyButtonX, fieldY, applyButtonWidth, buttonHeight, "Apply");
        this.buttonList.add(applyHandTextureScaleButton);

        // Back button (ID 0) - Adjusted Y position to be consistently near the bottom
        this.buttonList.add(new GuiButtonExt(0, this.width / 2 - buttonWidth / 2, this.height - 30, buttonWidth, buttonHeight,
                "Back"));

        updateGUIElements(); // ⭐ Initial update of all button and text field states ⭐
    }

    @Override
    public void onGuiClosed() {
        super.onGuiClosed();
        Keyboard.enableRepeatEvents(false); // ⭐ Disable repeating events when GUI is closed ⭐
    }

    // ⭐ Helper method to update all GUI elements based on current config state ⭐
    private void updateGUIElements() {
        ModConfig.ConfigData config = ModConfig.getConfigData();

        enablePattingButton.displayString = "Enable Item Bound Patting: " + (config.enableItemBoundPatting ? "ON" : "OFF");
        enablePlayerDebugMessagesButton.displayString = "Player Debug Messages: " + (config.enablePlayerDebugMessages ? "ON" : "OFF");

        // Set hand texture scale field to current value
        handTextureScaleField.setText(String.format("%.1f", config.handTextureScale));
    }


    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        ModConfig.ConfigData config = ModConfig.getConfigData(); // Get current config data

        if (button.id == 0) { // Back button
            ModConfig.saveConfig(); // Save any changes made before leaving
            Minecraft.getMinecraft().displayGuiScreen(this.parentScreen);
        } else if (button.id == 1) { // Toggle Enable Item Bound Patting
            config.enableItemBoundPatting = !config.enableItemBoundPatting;
            ModConfig.saveConfig();
        } else if (button.id == 2) { // Manage Patting Items
            Minecraft.getMinecraft().displayGuiScreen(new PattingItemListGUI(this));
        } else if (button.id == 3) { // Patting Blacklist
            Minecraft.getMinecraft().displayGuiScreen(new BlacklistGUI(this));
        } else if (button.id == 4) { // Toggle Player Debug Messages
            config.enablePlayerDebugMessages = !config.enablePlayerDebugMessages;
            ModConfig.saveConfig();
        } else if (button.id == 6) { // ⭐ Apply Hand Texture Scale Button ⭐
            try {
                float newScale = Float.parseFloat(handTextureScaleField.getText());
                // Validate newScale against the allowed range (1.0F to 5.0F)
                if (newScale >= 1.0F && newScale <= 5.0F) {
                    config.handTextureScale = newScale;
                    scaleHint = "Scale Saved!";
                    hintDisplayStartTime = System.currentTimeMillis();
                } else {
                    scaleHint = "Invalid Scale! Must be between 1.0 and 5.0.";
                    hintDisplayStartTime = System.currentTimeMillis();
                }
            } catch (NumberFormatException e) {
                scaleHint = "Please enter a valid number!";
                hintDisplayStartTime = System.currentTimeMillis();
            }
            ModConfig.saveConfig(); // Save immediately
        }
        updateGUIElements(); // ⭐ Update GUI after any action ⭐
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        // ⭐ Allow GuiTextField to handle key input if it's focused ⭐
        if (this.handTextureScaleField.isFocused()) {
            this.handTextureScaleField.textboxKeyTyped(typedChar, keyCode);
            // Clear previous hint upon new input
            scaleHint = "";
        }

        // Close GUI on escape key, but only if text field is not focused
        if (keyCode == Keyboard.KEY_ESCAPE && !this.handTextureScaleField.isFocused()) {
            ModConfig.saveConfig(); // Save config on exit
            Minecraft.getMinecraft().displayGuiScreen(this.parentScreen);
        }
        super.keyTyped(typedChar, keyCode); // Call super to allow buttons to handle escape key if not handled by text field
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        super.mouseClicked(mouseX, mouseY, mouseButton); // Handle button clicks

        // ⭐ Allow GuiTextField to handle mouse clicks for focus ⭐
        this.handTextureScaleField.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        this.drawCenteredString(this.fontRenderer, PatTheWorld.NAME + " Configuration", this.width / 2, 20, 0xFFFFFF);

        // ⭐ Draw the label for the hand texture scale field ⭐
        String scaleLabel = "Hand Texture Scale (1.0-5.0):";
        int labelWidth = this.fontRenderer.getStringWidth(scaleLabel);
        int labelX = this.handTextureScaleField.x - labelWidth - 5; // Position label to the left of the field
        this.drawString(this.fontRenderer, scaleLabel, labelX, this.handTextureScaleField.y + (this.handTextureScaleField.height - this.fontRenderer.FONT_HEIGHT) / 2, 0xFFFFFF);

        // ⭐ Draw the hand texture scale text field itself ⭐
        this.handTextureScaleField.drawTextBox();

        // ⭐ Draw scale validation hint ⭐
        if (!scaleHint.isEmpty() && System.currentTimeMillis() - hintDisplayStartTime < HINT_DURATION_MS) {
            this.drawCenteredString(this.fontRenderer, scaleHint, this.width / 2,
                    this.handTextureScaleField.y + this.handTextureScaleField.height + 5,
                    0xFFFF00); // Yellow hint text
        }

        super.drawScreen(mouseX, mouseY, partialTicks);
    }
}