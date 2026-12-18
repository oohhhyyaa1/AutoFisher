package dev.autofisher;

import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;

@Mod(modid = AutoFisher.MODID, name = "AutoFisher", version = "1.0.3",
        clientSideOnly = true, acceptableRemoteVersions = "*")
public class AutoFisher {
    public static final String MODID = "autofisher";

    private KeyBinding toggleKey;
    private KeyBinding guiKey;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        Config.load(event.getSuggestedConfigurationFile());
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        toggleKey = new KeyBinding("Toggle AutoFisher", Keyboard.KEY_G, "AutoFisher");
        guiKey = new KeyBinding("Open AutoFisher menu", Keyboard.KEY_V, "AutoFisher");
        ClientRegistry.registerKeyBinding(toggleKey);
        ClientRegistry.registerKeyBinding(guiKey);
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onKey(InputEvent.KeyInputEvent event) {
        if (toggleKey.isPressed() && Compat.inWorld()) {
            FishingBot.toggle();
        }
        if (guiKey.isPressed()) {
            Compat.mc().displayGuiScreen(new AutoFisherGui());
        }
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            FishingBot.tick();
        }
    }

    @SubscribeEvent
    public void onSound(PlaySoundEvent event) {
        //#if MC>=11202
        String name = event.getName();
        net.minecraft.client.audio.ISound sound = event.getSound();
        //#else
        //$$ String name = event.name;
        //$$ net.minecraft.client.audio.ISound sound = event.sound;
        //#endif
        if (name == null || sound == null) {
            return;
        }
        // 1.8.9: "random.splash", 1.9+: "entity.bobber.splash"
        if (name.equals("random.splash") || name.endsWith("bobber.splash")) {
            FishingBot.onSplash(sound.getXPosF(), sound.getYPosF(), sound.getZPosF());
        }
    }

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Post event) {
        //#if MC>=11202
        RenderGameOverlayEvent.ElementType type = event.getType();
        //#else
        //$$ RenderGameOverlayEvent.ElementType type = event.type;
        //#endif
        if (type != RenderGameOverlayEvent.ElementType.TEXT || !Config.showHud || !Compat.inWorld()) {
            return;
        }
        String state = FishingBot.enabled ? "§aON" : "§cOFF";
        Compat.drawString("§6AutoFisher §7[" + state + "§7]  §fCaught: §e" + FishingBot.totalCaught
                + String.format("  §7(%.0f/h)", FishingBot.catchesPerHour()), 4, 4, 0xFFFFFF);
    }
}
