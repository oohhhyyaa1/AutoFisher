package dev.autofisher.fabric.mixin;

import dev.autofisher.fabric.FishingBot;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;

/** Feeds every played sound to the fishing bot so it can hear the bobber splash. */
@Mixin(SoundManager.class)
public class SoundManagerMixin {
    @Inject(method = "play(Lnet/minecraft/client/resources/sounds/SoundInstance;)Lnet/minecraft/client/sounds/SoundEngine$PlayResult;",
            at = @At("HEAD"))
    private void autofisher$onPlay(SoundInstance sound, org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<?> ci) {
        String path = sound.getLocation().getPath();
        if (path.endsWith("bobber.splash")) {
            FishingBot.onSplash(sound.getX(), sound.getY(), sound.getZ());
        }
    }
}
