package dev.autofisher;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

public class AutoFisherGui extends GuiScreen {
    private static final int TOGGLE = 0, CHAT = 1, ROD_SAVER = 2, SWITCH = 3, SOUND = 4, HUD = 5, RESET = 6;
    private static final int REACT_DOWN = 10, REACT_UP = 11, RECAST_DOWN = 12, RECAST_UP = 13;

    private GuiButton toggle, chat, rodSaver, autoSwitch, sound, hud;

    @Override
    public void initGui() {
        buttonList.clear();
        int cx = width / 2;
        int y = height / 2 - 90;

        toggle = add(new GuiButton(TOGGLE, cx - 100, y, 200, 20, ""));
        chat = add(new GuiButton(CHAT, cx - 100, y += 24, 98, 20, ""));
        rodSaver = add(new GuiButton(ROD_SAVER, cx + 2, y, 98, 20, ""));
        autoSwitch = add(new GuiButton(SWITCH, cx - 100, y += 24, 98, 20, ""));
        sound = add(new GuiButton(SOUND, cx + 2, y, 98, 20, ""));
        hud = add(new GuiButton(HUD, cx - 100, y += 24, 200, 20, ""));

        y += 30; // reaction delay row
        add(new GuiButton(REACT_DOWN, cx + 30, y, 20, 20, "-"));
        add(new GuiButton(REACT_UP, cx + 80, y, 20, 20, "+"));
        y += 24; // recast delay row
        add(new GuiButton(RECAST_DOWN, cx + 30, y, 20, 20, "-"));
        add(new GuiButton(RECAST_UP, cx + 80, y, 20, 20, "+"));

        add(new GuiButton(RESET, cx - 100, y + 28, 200, 20, "Reset stats"));
        refresh();
    }

    private GuiButton add(GuiButton b) {
        buttonList.add(b);
        return b;
    }

    private static String onOff(String label, boolean v) {
        return label + ": " + (v ? "§aON" : "§cOFF");
    }

    private void refresh() {
        toggle.displayString = FishingBot.enabled ? "§aAutoFisher: ON" : "§cAutoFisher: OFF";
        chat.displayString = onOff("Chat", Config.chatAlert);
        rodSaver.displayString = onOff("Rod saver", Config.rodSaver);
        autoSwitch.displayString = onOff("Auto switch", Config.autoSwitchRod);
        sound.displayString = onOff("Sound detect", Config.useSound);
        hud.displayString = onOff("HUD", Config.showHud);
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        switch (button.id) {
            case TOGGLE: FishingBot.toggle(); break;
            case CHAT: Config.chatAlert = !Config.chatAlert; break;
            case ROD_SAVER: Config.rodSaver = !Config.rodSaver; break;
            case SWITCH: Config.autoSwitchRod = !Config.autoSwitchRod; break;
            case SOUND: Config.useSound = !Config.useSound; break;
            case HUD: Config.showHud = !Config.showHud; break;
            case RESET: FishingBot.resetStats(); break;
            case REACT_DOWN: Config.reactionTicks = Math.max(0, Config.reactionTicks - 1); break;
            case REACT_UP: Config.reactionTicks = Math.min(40, Config.reactionTicks + 1); break;
            case RECAST_DOWN: Config.recastTicks = Math.max(1, Config.recastTicks - 1); break;
            case RECAST_UP: Config.recastTicks = Math.min(100, Config.recastTicks + 1); break;
            default: break;
        }
        refresh();
        Config.save();
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        int cx = width / 2;
        int top = height / 2 - 90;
        drawCenteredString(Compat.font(), "§6AutoFisher", cx, top - 14, 0xFFFFFF);
        drawString(Compat.font(), "Reaction delay: " + Config.reactionTicks + " ticks", cx - 100, top + 100 + 6, 0xFFFFFF);
        drawString(Compat.font(), "Recast delay: " + Config.recastTicks + " ticks", cx - 100, top + 124 + 6, 0xFFFFFF);
        drawCenteredString(Compat.font(), "Caught: " + FishingBot.totalCaught
                + String.format(" (%.0f/h)", FishingBot.catchesPerHour()), cx, top + 176, 0xAAAAAA);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
