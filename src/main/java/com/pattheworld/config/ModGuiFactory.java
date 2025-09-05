package com.pattheworld.config;


import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.fml.client.IModGuiFactory;

import java.util.Set;

public class ModGuiFactory implements IModGuiFactory {

    @Override
    public void initialize(Minecraft minecraftInstance) {
        // No specific initialization needed here for this factory
    }

    @Override
    public boolean hasConfigGui() {
        return true; // Indicate that this mod provides a configuration GUI
    }

    @Override
    public GuiScreen createConfigGui(GuiScreen parentScreen) {
        // Return the main menu GUI for the mod
        return new MainMenuGUI(parentScreen);
    }

    @Override
    public Set<RuntimeOptionCategoryElement> runtimeGuiCategories() {
        return null; // Not typically used for simple config GUIs
    }
}