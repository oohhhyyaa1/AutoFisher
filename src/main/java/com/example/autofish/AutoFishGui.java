package com.example.autofish;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiSlider;

public class AutoFishGui extends GuiScreen {

    private static final int BTN_TOGGLE = 0;
    private static final int BTN_CHAT = 1;
    private static final int BTN_ROD_SAVER = 2;
    private static final int BTN_RESET = 3;
    private static final int SLD_DELAY = 4;

    private GuiButton toggleButton;
    private GuiButton chatButton;
    private GuiButton rodSaverButton;
    private GuiSlider delaySlider;

    @Override
    public void initGui() {
        buttonList.clear();

        int cx = width / 2;
        int cy = height / 2;

        toggleButton = new GuiButton(BTN_TOGGLE, cx - 100, cy - 70, 200, 24, getToggleText());
        buttonList.add(toggleButton);

        chatButton = new GuiButton(BTN_CHAT, cx - 100, cy - 40, 200, 20, getChatText());
        buttonList.add(chatButton);

        rodSaverButton = new GuiButton(BTN_ROD_SAVER, cx - 100, cy - 15, 200, 20, getRodSaverText());
        buttonList.add(rodSaverButton);

        delaySlider = new GuiSlider(
                null,
                SLD_DELAY,
                cx - 100,
                cy + 12,
                "Catch Delay",
                0,
                20,
                AutoFish.catchDelay,
                new GuiSlider.FormatHelper() {
                    @Override
                    public String getText(int id, String name, float value) {
                        return name + ": " + (int) value + " ticks";
                    }
                }
        );
        buttonList.add(delaySlider);

        buttonList.add(new GuiButton(BTN_RESET, cx - 100, cy + 40, 200, 20, "Reset Catch Counter"));
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        switch (button.id) {
            case BTN_TOGGLE:
                AutoFish.enabled = !AutoFish.enabled;
                toggleButton.displayString = getToggleText();
                break;
            case BTN_CHAT:
                AutoFish.chatAlert = !AutoFish.chatAlert;
                chatButton.displayString = getChatText();
                break;
            case BTN_ROD_SAVER:
                AutoFish.rodSaver = !AutoFish.rodSaver;
                rodSaverButton.displayString = getRodSaverText();
                break;
            case BTN_RESET:
                AutoFish.totalCaught = 0;
                break;
        }
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
        if (delaySlider != null) {
            AutoFish.catchDelay = (int) delaySlider.func_175220_c();
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();

        int cx = width / 2;
        int cy = height / 2;

        drawCenteredString(fontRendererObj, "§6§lAutoFish §r§7v2.0", cx, cy - 100, 0xFFFFFF);
        drawCenteredString(fontRendererObj,
                "§7Caught this session: §e" + AutoFish.totalCaught,
                cx,
                cy - 82,
                0xFFFFFF);

        String status = AutoFish.enabled ? "§a● ACTIVE" : "§c● INACTIVE";
        drawCenteredString(fontRendererObj, status, cx, cy + 68, 0xFFFFFF);

        drawCenteredString(fontRendererObj,
                "§8Press §7V§8 to open/close this menu",
                cx,
                cy + 84,
                0x888888);

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    private String getToggleText() {
        return AutoFish.enabled ? "§a> AutoFish: ON" : "§c# AutoFish: OFF";
    }

    private String getChatText() {
        return "Chat Alerts: " + (AutoFish.chatAlert ? "§aON" : "§cOFF");
    }

    private String getRodSaverText() {
        return "Rod Saver: " + (AutoFish.rodSaver ? "§aON" : "§cOFF");
    }
}