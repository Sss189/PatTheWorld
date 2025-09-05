package com.pattheworld.config;


import com.pattheworld.config.ModConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraftforge.fml.client.config.GuiButtonExt;

import java.io.IOException;

public class CommandEditGUI extends GuiScreen {
    private final GuiScreen parentScreen;
    private final ModConfig.ItemPatConfig itemConfig;
    private final int commandIndex;

    private GuiTextField commandField;

    public CommandEditGUI(GuiScreen parent, ModConfig.ItemPatConfig config, int index) {
        this.parentScreen = parent;
        this.itemConfig = config;
        this.commandIndex = index;
    }

    @Override
    public void initGui() {
        this.buttonList.clear();
        int startX = this.width / 2 - 150; // Wider field for commands
        int fieldWidth = 300;

        this.drawString(fontRenderer, "Command:", startX - fontRenderer.getStringWidth("Command:") - 5, 56, 0xFFFFFF);
        commandField = new GuiTextField(0, fontRenderer, startX, 50, fieldWidth, 20);
        commandField.setText(itemConfig.commandList.get(commandIndex));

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
        itemConfig.commandList.set(commandIndex, commandField.getText());
        ModConfig.saveConfig();
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        this.drawCenteredString(this.fontRenderer, "Edit Command", this.width / 2, 20, 0xFFFFFF);

        commandField.drawTextBox();

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        commandField.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        super.keyTyped(typedChar, keyCode);
        commandField.textboxKeyTyped(typedChar, keyCode);
    }
}