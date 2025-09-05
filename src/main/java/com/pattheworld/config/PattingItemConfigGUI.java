package com.pattheworld.config;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraftforge.fml.client.config.GuiButtonExt;

import java.io.IOException;

public class PattingItemConfigGUI extends GuiScreen {
    private final GuiScreen parentScreen;
    private final ModConfig.ItemPatConfig currentConfig;

    private GuiTextField itemIdField;
    private GuiTextField commandChanceField;
    private GuiTextField commandCooldownField;
    private GuiTextField rewardMultiplierField;
    private GuiTextField rewardBoostCooldownField;
    private GuiTextField handTextureScaleField;

    private GuiButtonExt manageTargetTypesDurabilityButton;
    private GuiButtonExt manageSpecificMobsButton;

    public PattingItemConfigGUI(GuiScreen parent, ModConfig.ItemPatConfig config) {
        this.parentScreen = parent;
        this.currentConfig = config;
    }

    @Override
    public void initGui() {
        this.buttonList.clear();

        // UI整体上移的偏移量，根据需要调整
        int verticalOffset = -20; // 向上移动20像素

        int startX = this.width / 2 - 100;
        int currentY = 40 + verticalOffset; // 应用整体上移
        int spacing = 24;
        int fieldHeight = 20;

        int fullWidthField = 200;
        int halfWidthField = (fullWidthField - 10) / 2;
        int horizontalGap = 10;
        int labelWidth = this.fontRenderer.getStringWidth("Item ID:") + 5; // 标签宽度，用于定位

        // Row 1: Item ID (标签在左边，输入框在右边)
        itemIdField = new GuiTextField(0, fontRenderer, startX + labelWidth, currentY + 12, fullWidthField - labelWidth, fieldHeight);
        itemIdField.setText(currentConfig.itemId);
        currentY += spacing + 12;

        // Row 2: Trigger Chance (left) and Command Cooldown (right)
        commandChanceField = new GuiTextField(1, fontRenderer, startX, currentY + 12, halfWidthField, fieldHeight);
        commandChanceField.setText(String.valueOf(currentConfig.commandTriggerChance));

        commandCooldownField = new GuiTextField(2, fontRenderer, startX + halfWidthField + horizontalGap, currentY + 12, halfWidthField, fieldHeight);
        commandCooldownField.setText(String.valueOf(currentConfig.commandCooldownSeconds));
        currentY += spacing + 12;

        // Row 3: Reward Multiplier (left) and Reward Cooldown (right)
        rewardMultiplierField = new GuiTextField(3, fontRenderer, startX, currentY + 12, halfWidthField, fieldHeight);
        rewardMultiplierField.setText(String.valueOf(currentConfig.rewardMultiplier));

        rewardBoostCooldownField = new GuiTextField(4, fontRenderer, startX + halfWidthField + horizontalGap, currentY + 12, halfWidthField, fieldHeight);
        rewardBoostCooldownField.setText(String.valueOf(currentConfig.rewardBoostCooldownSeconds));
        currentY += spacing + 12;

        // Row 4: Manage Commands (Half-width Button) and Hand Texture Scale (Half-width Text Field)
        this.buttonList.add(new GuiButtonExt(5, startX, currentY + 12, halfWidthField, fieldHeight, "Manage Commands"));

        handTextureScaleField = new GuiTextField(8, fontRenderer, startX + halfWidthField + horizontalGap, currentY + 12, halfWidthField, fieldHeight);
        handTextureScaleField.setText(String.valueOf(currentConfig.handTextureScale));
        currentY += spacing + 12;

        // Row 5: Manage Target Types & Durability Button
        manageTargetTypesDurabilityButton = new GuiButtonExt(6, startX, currentY, fullWidthField, fieldHeight, "Manage Target Types & Durability");
        this.buttonList.add(manageTargetTypesDurabilityButton);
        currentY += spacing;

        // Row 6: Manage Specific Mobs Button
        manageSpecificMobsButton = new GuiButtonExt(7, startX, currentY, fullWidthField, fieldHeight, "Manage Specific Mobs (White List)");
        this.buttonList.add(manageSpecificMobsButton);
        currentY += spacing;

        // Row 7: Save Button - 确保这个按钮足够靠下，且不会被遮挡
        this.buttonList.add(new GuiButtonExt(0, startX, currentY, fullWidthField, fieldHeight, "Save & Back"));
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        if (button.id == 0) { // Save & Back
            saveChanges();
            Minecraft.getMinecraft().displayGuiScreen(parentScreen);
        } else if (button.id == 5) { // Manage Commands
            saveChanges();
            Minecraft.getMinecraft().displayGuiScreen(new CommandListGUI(this, currentConfig));
        } else if (button.id == 6) { // Manage Target Types & Durability
            saveChanges();
            Minecraft.getMinecraft().displayGuiScreen(new TargetTypeDurabilityGUI(this, currentConfig));
        } else if (button.id == 7) { // Manage Specific Mobs
            saveChanges();
            Minecraft.getMinecraft().displayGuiScreen(new SpecificMobsListGUI(this, currentConfig));
        }
    }

    private void saveChanges() {
        if (!itemIdField.getText().trim().isEmpty()) {
            currentConfig.itemId = itemIdField.getText().trim();
        }

        try {
            currentConfig.commandTriggerChance = Double.parseDouble(commandChanceField.getText());
        } catch (NumberFormatException e) { /* Keep current value */ }
        try {
            currentConfig.commandCooldownSeconds = Integer.parseInt(commandCooldownField.getText());
        } catch (NumberFormatException e) { /* Keep current value */ }
        try {
            currentConfig.rewardMultiplier = Double.parseDouble(rewardMultiplierField.getText());
        } catch (NumberFormatException e) { /* Keep current value */ }
        try {
            currentConfig.rewardBoostCooldownSeconds = Integer.parseInt(rewardBoostCooldownField.getText());
        } catch (NumberFormatException e) { /* Keep current value */ }
        try {
            currentConfig.handTextureScale = Float.parseFloat(handTextureScaleField.getText());
            currentConfig.handTextureScale = Math.max(0.1F, Math.min(10.0F, currentConfig.handTextureScale));
        } catch (NumberFormatException e) { /* Keep current value or set a default/fallback */ }

        ModConfig.saveConfig();
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        this.drawCenteredString(this.fontRenderer, "Configure Patting Item", this.width / 2, 20, 0xFFFFFF); // 顶部标题不变

        // UI整体上移的偏移量，与initGui保持一致
        int verticalOffset = -20;

        int startX = this.width / 2 - 100;
        int currentY = 40 + verticalOffset; // 应用整体上移
        int spacing = 24;
        int halfWidthField = (200 - 10) / 2;
        int horizontalGap = 10;
        int labelWidth = this.fontRenderer.getStringWidth("Item ID:") + 5;

        // Row 1: Item ID (标签在左边，输入框在右边)
        this.drawString(fontRenderer, "Item ID:", startX, currentY + 17, 0xFFFFFF);
        currentY += spacing + 12;

        // Row 2: Trigger Chance (left) and Command Cooldown (right)
        this.drawString(fontRenderer, "Trigger Chance (%):", startX, currentY, 0xFFFFFF);
        this.drawString(fontRenderer, "Command Cooldown (s):", startX + halfWidthField + horizontalGap, currentY, 0xFFFFFF);
        currentY += spacing + 12;

        // Row 3: Reward Multiplier (left) and Reward Cooldown (right)
        this.drawString(fontRenderer, "Reward Multiplier:", startX, currentY, 0xFFFFFF);
        this.drawString(fontRenderer, "Reward Cooldown (s):", startX + halfWidthField + horizontalGap, currentY, 0xFFFFFF);
        currentY += spacing + 12;

        // Row 4: Hand Texture Scale (标签在输入框上方)
        // "Manage Commands" 是按钮，其文本包含在按钮上。这里只为手部缩放输入框绘制标签。
        this.drawString(fontRenderer, "Hand Texture Scale:", startX + halfWidthField + horizontalGap, currentY, 0xFFFFFF);


        // 绘制文本框
        itemIdField.drawTextBox();
        commandChanceField.drawTextBox();
        commandCooldownField.drawTextBox();
        rewardMultiplierField.drawTextBox();
        rewardBoostCooldownField.drawTextBox();
        handTextureScaleField.drawTextBox();

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        itemIdField.mouseClicked(mouseX, mouseY, mouseButton);
        commandChanceField.mouseClicked(mouseX, mouseY, mouseButton);
        commandCooldownField.mouseClicked(mouseX, mouseY, mouseButton);
        rewardMultiplierField.mouseClicked(mouseX, mouseY, mouseButton);
        rewardBoostCooldownField.mouseClicked(mouseX, mouseY, mouseButton);
        handTextureScaleField.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (keyCode == 1) { // ESC key
            this.mc.displayGuiScreen(this.parentScreen);
            return;
        }

        itemIdField.textboxKeyTyped(typedChar, keyCode);
        commandChanceField.textboxKeyTyped(typedChar, keyCode);
        commandCooldownField.textboxKeyTyped(typedChar, keyCode);
        rewardMultiplierField.textboxKeyTyped(typedChar, keyCode);
        rewardBoostCooldownField.textboxKeyTyped(typedChar, keyCode);
        handTextureScaleField.textboxKeyTyped(typedChar, keyCode);
    }

    @Override
    public void onGuiClosed() {
        saveChanges();
        super.onGuiClosed();
    }
}