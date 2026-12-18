package dev.autofisher;

import net.minecraft.client.settings.KeyBinding;

final class KeyBindingHelper {
    private KeyBindingHelper() {}

    static void pressUse() {
        KeyBinding.onTick(Compat.mc().gameSettings.keyBindUseItem.getKeyCode());
    }
}
