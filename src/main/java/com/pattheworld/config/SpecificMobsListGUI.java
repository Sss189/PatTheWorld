package com.pattheworld.config;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.resources.I18n;
import net.minecraftforge.fml.client.config.GuiButtonExt;
import org.lwjgl.input.Keyboard;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.LinkedHashMap; // 使用 LinkedHashMap 保持添加顺序

public class SpecificMobsListGUI extends GuiScreen {
    private final GuiScreen parentScreen;
    private final ModConfig.ItemPatConfig currentItemConfig;

    private Map<String, Integer> specificMobsData;
    private List<String> orderedMobIds; // To maintain display order

    private int scrollOffset = 0;
    private static final int ITEMS_PER_PAGE = 8; // Max items to display per page

    public SpecificMobsListGUI(GuiScreen parent, ModConfig.ItemPatConfig config) {
        this.parentScreen = parent;
        this.currentItemConfig = config;

        // Initialize specificMobsData from config, using LinkedHashMap for order
        this.specificMobsData = new LinkedHashMap<>();
        for (String mobId : currentItemConfig.patSpecificMobs) {
            this.specificMobsData.put(mobId, currentItemConfig.specificMobDurabilityCost.getOrDefault(mobId, 0));
        }
        this.orderedMobIds = new ArrayList<>(this.specificMobsData.keySet());
    }

    @Override
    public void initGui() {
        this.buttonList.clear();
        Keyboard.enableRepeatEvents(true);

        int startY = 40;
        int spacing = 24;
        int buttonWidth = 150;
        int smallButtonWidth = 45;

        // Display mobs with edit/delete buttons for the current page
        for (int i = 0; i < ITEMS_PER_PAGE; i++) {
            int mobIndex = i + scrollOffset;
            if (mobIndex < orderedMobIds.size()) {
                String mobId = orderedMobIds.get(mobIndex);
                // Truncate mob ID text if too long for the button
                String buttonText = "Edit: " + (mobId.length() > 20 ? mobId.substring(0, 17) + "..." : mobId);

                // Calculate button X-coordinates
                int totalButtonsWidth = buttonWidth + smallButtonWidth + 10; // Total width of two buttons + gap
                int buttonsStartX = this.width / 2 - totalButtonsWidth / 2;

                // Add Edit Button (ID 100-199)
                this.buttonList.add(new GuiButtonExt(100 + mobIndex, buttonsStartX, startY + i * spacing, buttonWidth, 20, buttonText));
                // Add Delete Button (ID 200-299)
                this.buttonList.add(new GuiButtonExt(200 + mobIndex, buttonsStartX + buttonWidth + 10, startY + i * spacing, smallButtonWidth, 20, "Delete"));
            }
        }

        // Action buttons
        int actionButtonY = this.height - 50;
        this.buttonList.add(new GuiButtonExt(300, this.width / 2 - 100, actionButtonY, 98, 20, "Add New Mob"));
        this.buttonList.add(new GuiButtonExt(301, this.width / 2 + 2, actionButtonY, 98, 20, I18n.format("gui.done")));

        // Scroll buttons (if needed)
        if (orderedMobIds.size() > ITEMS_PER_PAGE) {
            int rectWidth = buttonWidth * 2 + 10; // Approximate width of the button area
            int rectLeftEdge = this.width / 2 - rectWidth / 2;
            int rectRightEdge = this.width / 2 + rectWidth / 2;

            this.buttonList.add(new GuiButtonExt(302, rectLeftEdge - 25, this.height / 2 - 10, 20, 20, "<")); // Left arrow
            this.buttonList.add(new GuiButtonExt(303, rectRightEdge + 5, this.height / 2 - 10, 20, 20, ">")); // Right arrow
        }
    }

    @Override
    public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);
        saveChanges(); // Ensure changes are saved when closing
        super.onGuiClosed();
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        if (button.id == 301) { // Done / Back Button
            saveChanges();
            this.mc.displayGuiScreen(parentScreen);
        } else if (button.id == 300) { // Add New Mob Button
            // Change 1: Default new mob to minecraft:creeper
            String defaultMobId = "minecraft:creeper"; // <--- CHANGE THIS LINE
            int defaultDurability = 0;

            // Add a temporary new mob entry and immediately go to its edit screen
            // The actual saving and integration into the orderedMobIds happens when returning from edit screen
            this.mc.displayGuiScreen(new SpecificMobEditGUI(this, defaultMobId, defaultDurability, -1)); // -1 indicates a new item
        } else if (button.id >= 100 && button.id < 200) { // Edit Mob Button
            int index = button.id - 100;
            if (index < orderedMobIds.size()) {
                String mobIdToEdit = orderedMobIds.get(index);
                int durabilityToEdit = specificMobsData.getOrDefault(mobIdToEdit, 0);
                // Navigate to a new screen for editing a single mob
                this.mc.displayGuiScreen(new SpecificMobEditGUI(this, mobIdToEdit, durabilityToEdit, index));
            }
        } else if (button.id >= 200 && button.id < 300) { // Delete Mob Button
            int index = button.id - 200;
            if (index < orderedMobIds.size()) {
                String mobIdToRemove = orderedMobIds.get(index);
                specificMobsData.remove(mobIdToRemove); // Remove from map
                orderedMobIds.remove(index); // Remove from ordered list

                // Adjust scroll offset if deleted item affects current view
                if (scrollOffset > 0 && scrollOffset >= orderedMobIds.size() - ITEMS_PER_PAGE) {
                    scrollOffset = Math.max(0, orderedMobIds.size() - ITEMS_PER_PAGE);
                }
                saveChanges(); // Save to config
                initGui(); // Re-initialize to refresh the list
            }
        } else if (button.id == 302) { // Scroll Left (Previous Page)
            scrollOffset = Math.max(0, scrollOffset - ITEMS_PER_PAGE);
            initGui();
        } else if (button.id == 303) { // Scroll Right (Next Page)
            if (orderedMobIds.size() > ITEMS_PER_PAGE) {
                scrollOffset = Math.min(orderedMobIds.size() - ITEMS_PER_PAGE, scrollOffset + ITEMS_PER_PAGE);
            }
            initGui();
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        this.drawCenteredString(this.fontRenderer, "Manage Specific Mobs & Durability", this.width / 2, 15, 0xFFFFFF);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    /**
     * This method is called by SpecificMobEditGUI to update or add a mob entry.
     * It intelligently handles both editing existing mobs and adding new ones.
     * @param oldMobId The original mob ID (used to identify if it's an edit or new)
     * @param newMobId The new mob ID from the edit screen
     * @param newDurability The new durability from the edit screen
     * @param originalIndex The original index in the list (if editing an existing item)
     */
    public void updateMobEntry(String oldMobId, String newMobId, int newDurability, int originalIndex) {
        // If the mob ID has changed, or if it's a new entry (originalIndex == -1)
        if (!oldMobId.equals(newMobId) || originalIndex == -1) {
            // Remove the old entry if it exists and the ID changed
            if (specificMobsData.containsKey(oldMobId) && !oldMobId.equals(newMobId)) {
                specificMobsData.remove(oldMobId);
            }
            // Add or update with the new mob ID and durability
            specificMobsData.put(newMobId, newDurability);
        } else {
            // If mob ID didn't change, just update its durability
            specificMobsData.put(newMobId, newDurability);
        }

        // Rebuild the ordered list to reflect any ID changes or new additions,
        // ensuring consistency with the LinkedHashMap's order.
        this.orderedMobIds = new ArrayList<>(this.specificMobsData.keySet());
        saveChanges(); // Save changes to the config
    }


    // Saves the current state of specificMobsData to the config
    private void saveChanges() {
        currentItemConfig.patSpecificMobs.clear();
        currentItemConfig.specificMobDurabilityCost.clear();

        for (Map.Entry<String, Integer> entry : specificMobsData.entrySet()) {
            currentItemConfig.patSpecificMobs.add(entry.getKey());
            currentItemConfig.specificMobDurabilityCost.put(entry.getKey(), entry.getValue());
        }
        ModConfig.saveConfig();
    }

    // --- NEW Inner Class for Editing a Single Mob Entry ---
    public static class SpecificMobEditGUI extends GuiScreen {
        private final SpecificMobsListGUI parentScreen; // Reference back to the list GUI
        private String originalMobId; // The mob ID before editing (used for identifying in parent's map)

        private GuiTextField mobIdField;
        private GuiTextField durabilityField;
        private GuiButtonExt saveAndBackButton;

        public SpecificMobEditGUI(SpecificMobsListGUI parent, String mobId, int durability, int index) {
            this.parentScreen = parent;
            this.originalMobId = mobId; // Keep the original ID to identify the item in the parent list later
            // The 'index' parameter is largely informational for new items or specific sorting if needed,
            // but the `updateMobEntry` method in parent primarily relies on originalMobId and newMobId.
        }

        @Override
        public void initGui() {
            this.buttonList.clear();
            Keyboard.enableRepeatEvents(true);

            int centerX = this.width / 2;
            int startY = this.height / 4 + 20;

            mobIdField = new GuiTextField(0, fontRenderer, centerX - 100, startY, 200, 20);
            mobIdField.setMaxStringLength(128);
            mobIdField.setFocused(true);
            mobIdField.setText(originalMobId);

            // Change 2: Increased vertical spacing for durability field and label
            // Original: startY + 50 for durabilityField, startY + 40 for its label
            // New: startY + 60 for durabilityField, startY + 50 for its label (increased by 10 pixels)
            durabilityField = new GuiTextField(1, fontRenderer, centerX - 100, startY + 60, 200, 20);
            durabilityField.setMaxStringLength(5);
            // Get current durability from parent's data map (handles new mobs defaulting to 0)
            durabilityField.setText(String.valueOf(parentScreen.specificMobsData.getOrDefault(originalMobId, 0)));


            // Adjusted button Y position to accommodate increased spacing
            // Original: startY + 80
            // New: startY + 90 (increased by 10 pixels to match)
            saveAndBackButton = new GuiButtonExt(2, centerX - 100, startY + 90, 200, 20, I18n.format("gui.done"));
            this.buttonList.add(saveAndBackButton);
        }

        @Override
        public void onGuiClosed() {
            Keyboard.enableRepeatEvents(false);
            super.onGuiClosed();
        }

        @Override
        protected void actionPerformed(GuiButton button) throws IOException {
            if (button.id == 2) { // Save & Back Button
                saveChanges();
                this.mc.displayGuiScreen(parentScreen); // Go back to the list GUI
            }
        }

        private void saveChanges() {
            String newMobId = mobIdField.getText().trim();
            int newDurability = 0;
            try {
                newDurability = Integer.parseInt(durabilityField.getText());
            } catch (NumberFormatException e) {
                // If invalid, revert to 0 for simplicity
                newDurability = 0;
            }

            // Call parent's method to handle update/add logic
            parentScreen.updateMobEntry(originalMobId, newMobId, newDurability, -1); // -1 as originalIndex is not strictly needed here
            parentScreen.initGui(); // Force parent GUI to re-initialize and refresh buttons
        }

        @Override
        public void drawScreen(int mouseX, int mouseY, float partialTicks) {
            this.drawDefaultBackground();
            this.drawCenteredString(this.fontRenderer, "Edit Mob Entry", this.width / 2, 15, 0xFFFFFF);

            // Adjusted label Y positions to match input fields
            this.drawString(fontRenderer, "Mob ID:", this.width / 2 - 100, this.height / 4 + 10, 0xFFFFFF);
            // Change 2: Adjusted label Y position for durability cost
            this.drawString(fontRenderer, "Durability Cost:", this.width / 2 - 100, this.height / 4 + 55, 0xFFFFFF);

            mobIdField.drawTextBox();
            durabilityField.drawTextBox();
            super.drawScreen(mouseX, mouseY, partialTicks);
        }

        @Override
        protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
            super.mouseClicked(mouseX, mouseY, mouseButton);
            mobIdField.mouseClicked(mouseX, mouseY, mouseButton);
            durabilityField.mouseClicked(mouseX, mouseY, mouseButton);
        }

        @Override
        protected void keyTyped(char typedChar, int keyCode) throws IOException {
            if (keyCode == Keyboard.KEY_ESCAPE) {
                this.mc.displayGuiScreen(this.parentScreen);
                return;
            }

            mobIdField.textboxKeyTyped(typedChar, keyCode);
            durabilityField.textboxKeyTyped(typedChar, keyCode);
        }
    }
}