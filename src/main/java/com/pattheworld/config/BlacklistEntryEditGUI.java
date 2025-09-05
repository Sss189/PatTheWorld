package com.pattheworld.config;


import com.pattheworld.config.ModConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraftforge.fml.client.config.GuiButtonExt;

import java.io.IOException;

public class BlacklistEntryEditGUI extends GuiScreen {
    private final GuiScreen parentScreen;
    private String originalEntry;

    private GuiTextField entryField;

    public BlacklistEntryEditGUI(GuiScreen parent, String entry) {
        this.parentScreen = parent;
        this.originalEntry = entry;
    }

    @Override
    public void initGui() {
        this.buttonList.clear();
        int startX = this.width / 2 - 100;
        int fieldWidth = 200;

        this.drawString(fontRenderer, "Mob Registry Name:", startX - fontRenderer.getStringWidth("Mob Registry Name:") - 5, 56, 0xFFFFFF);
        entryField = new GuiTextField(0, fontRenderer, startX, 50, fieldWidth, 20);
        entryField.setText(originalEntry);

        this.buttonList.add(new GuiButtonExt(0, this.width / 2 - 100, this.height - 30, 200, 20, "Save & Back"));
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        if (button.id == 0) { // Save & Back
            saveChanges();
            Minecraft.getMinecraft().displayGuiScreen(parentScreen);
        }
    }

    private void saveChanges() {
        // Remove original and add new. HashSet handles duplicates.
        ModConfig.getConfigData().pattingBlacklist.remove(originalEntry);
        ModConfig.getConfigData().pattingBlacklist.add(entryField.getText());
        ModConfig.saveConfig();
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        this.drawCenteredString(this.fontRenderer, "Edit Blacklist Entry", this.width / 2, 20, 0xFFFFFF);

        entryField.drawTextBox();

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        entryField.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        super.keyTyped(typedChar, keyCode);
        entryField.textboxKeyTyped(typedChar, keyCode);
    }
}
