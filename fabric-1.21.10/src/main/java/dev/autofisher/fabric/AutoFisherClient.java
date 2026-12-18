package dev.autofisher.fabric;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import org.lwjgl.glfw.GLFW;

public class AutoFisherClient implements ClientModInitializer {
    private static KeyMapping toggleKey;
    private static KeyMapping guiKey;

    @Override
    public void onInitializeClient() {
        Config.load();

        KeyMapping.Category category = KeyMapping.Category.register(
                ResourceLocation.fromNamespaceAndPath("autofisher", "main"));
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.autofisher.toggle", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, category));
        guiKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.autofisher.gui", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, category));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (toggleKey.consumeClick()) {
                if (mc.player != null) {
                    FishingBot.toggle();
                }
            }
            while (guiKey.consumeClick()) {
                mc.setScreen(new AutoFisherScreen());
            }
            FishingBot.tick();
        });

        HudRenderCallback.EVENT.register((graphics, tickCounter) -> {
            Minecraft mc = Minecraft.getInstance();
            if (!Config.get().showHud || mc.player == null || mc.options.hideGui) {
                return;
            }
            String state = FishingBot.enabled ? "§aON" : "§cOFF";
            String text = "§6AutoFisher §7[" + state + "§7]  §fCaught: §e" + FishingBot.totalCaught
                    + String.format("  §7(%.0f/h)", FishingBot.catchesPerHour());
            graphics.drawString(mc.font, text, 4, 4, 0xFFFFFFFF, true);
        });
    }
}
