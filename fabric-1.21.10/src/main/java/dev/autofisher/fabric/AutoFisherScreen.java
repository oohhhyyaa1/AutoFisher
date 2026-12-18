package dev.autofisher.fabric;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.Supplier;

public class AutoFisherScreen extends Screen {
    public AutoFisherScreen() {
        super(Component.literal("AutoFisher"));
    }

    private void toggleButton(int x, int y, int w, Supplier<String> label, Runnable action) {
        Button[] self = new Button[1];
        self[0] = Button.builder(Component.literal(label.get()), b -> {
            action.run();
            b.setMessage(Component.literal(label.get()));
            Config.save();
        }).bounds(x, y, w, 20).build();
        addRenderableWidget(self[0]);
    }

    private static String onOff(String name, boolean v) {
        return name + ": " + (v ? "§aON" : "§cOFF");
    }

    @Override
    protected void init() {
        Config c = Config.get();
        int cx = width / 2;
        int y = height / 2 - 90;

        toggleButton(cx - 100, y, 200,
                () -> FishingBot.enabled ? "§aAutoFisher: ON" : "§cAutoFisher: OFF", FishingBot::toggle);
        y += 24;
        toggleButton(cx - 100, y, 98, () -> onOff("Chat", c.chatAlert), () -> c.chatAlert = !c.chatAlert);
        toggleButton(cx + 2, y, 98, () -> onOff("Rod saver", c.rodSaver), () -> c.rodSaver = !c.rodSaver);
        y += 24;
        toggleButton(cx - 100, y, 98, () -> onOff("Auto switch", c.autoSwitchRod),
                () -> c.autoSwitchRod = !c.autoSwitchRod);
        toggleButton(cx + 2, y, 98, () -> onOff("Sound detect", c.useSound), () -> c.useSound = !c.useSound);
        y += 24;
        toggleButton(cx - 100, y, 200, () -> onOff("HUD", c.showHud), () -> c.showHud = !c.showHud);

        y += 30;
        stepper(cx, y, "Reaction", () -> c.reactionTicks, v -> c.reactionTicks = v, 0, 40);
        y += 24;
        stepper(cx, y, "Recast", () -> c.recastTicks, v -> c.recastTicks = v, 1, 100);

        addRenderableWidget(Button.builder(Component.literal("Reset stats"), b -> FishingBot.resetStats())
                .bounds(cx - 100, y + 28, 200, 20).build());
    }

    private void stepper(int cx, int y, String name, java.util.function.IntSupplier get,
                         java.util.function.IntConsumer set, int min, int max) {
        Button[] label = new Button[1];
        label[0] = Button.builder(Component.literal(name + ": " + get.getAsInt() + " ticks"), b -> {})
                .bounds(cx - 100, y, 120, 20).build();
        label[0].active = false;
        addRenderableWidget(label[0]);
        addRenderableWidget(Button.builder(Component.literal("-"), b -> {
            set.accept(Math.max(min, get.getAsInt() - 1));
            label[0].setMessage(Component.literal(name + ": " + get.getAsInt() + " ticks"));
            Config.save();
        }).bounds(cx + 30, y, 30, 20).build());
        addRenderableWidget(Button.builder(Component.literal("+"), b -> {
            set.accept(Math.min(max, get.getAsInt() + 1));
            label[0].setMessage(Component.literal(name + ": " + get.getAsInt() + " ticks"));
            Config.save();
        }).bounds(cx + 70, y, 30, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);
        graphics.drawCenteredString(font, "§6AutoFisher", width / 2, height / 2 - 108, 0xFFFFFFFF);
        graphics.drawCenteredString(font, "Caught: " + FishingBot.totalCaught
                + String.format(" (%.0f/h)", FishingBot.catchesPerHour()), width / 2, height / 2 + 86, 0xFFAAAAAA);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
