package com.example.autofish;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.projectile.EntityFishHook;
import net.minecraft.item.ItemFishingRod;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;

@Mod(
        modid = "autofish",
        name = "Auto Fish",
        version = "2.0"
)
public class AutoFish {

    public static boolean enabled = false;
    public static boolean chatAlert = true;
    public static boolean rodSaver = true;
    public static int catchDelay = 5;
    public static int totalCaught = 0;

    private static int waitTicks = 0;
    private static boolean bobberWasDown = false;
    private static int recastCooldown = 0;

    private KeyBinding guiKey;

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        guiKey = new KeyBinding("Open AutoFish GUI", Keyboard.KEY_V, "AutoFish");
        ClientRegistry.registerKeyBinding(guiKey);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onKey(InputEvent.KeyInputEvent event) {
        if (guiKey.isPressed()) {
            Minecraft.getMinecraft().displayGuiScreen(new AutoFishGui());
        }
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        Minecraft mc = Minecraft.getMinecraft();

        if (!enabled) {
            return;
        }
        if (mc.theWorld == null || mc.thePlayer == null) {
            return;
        }
        if (mc.currentScreen != null) {
            return;
        }

        if (rodSaver && isRodAboutToBreak(mc)) {
            enabled = false;
            mc.thePlayer.addChatMessage(new net.minecraft.util.ChatComponentText(
                    "§c[AutoFish] Rod about to break - disabled to save it!"));
            return;
        }

        if (!(mc.thePlayer.getHeldItem() != null &&
              mc.thePlayer.getHeldItem().getItem() instanceof ItemFishingRod)) {
            return;
        }

        if (recastCooldown > 0) {
            recastCooldown--;
            return;
        }

        EntityFishHook hook = mc.thePlayer.fishEntity;

        if (hook == null) {
            castRod(mc);
            bobberWasDown = false;
            waitTicks = 0;
        } else {
            boolean bobberIsDown = hook.motionY < -0.05;

            if (!bobberWasDown && bobberIsDown) {
                waitTicks = catchDelay;
            }

            if (waitTicks > 0) {
                waitTicks--;
                if (waitTicks == 0 && hook.motionY < -0.02) {
                    reelIn(mc);
                    totalCaught++;
                    recastCooldown = 10;

                    if (chatAlert) {
                        mc.thePlayer.addChatMessage(new net.minecraft.util.ChatComponentText(
                                "§a[AutoFish] §fCaught something! Total: §e" + totalCaught));
                    }
                }
            }

            bobberWasDown = bobberIsDown;
        }
    }

    private void castRod(Minecraft mc) {
        KeyBinding.onTick(mc.gameSettings.keyBindUseItem.getKeyCode());
    }

    private void reelIn(Minecraft mc) {
        KeyBinding.onTick(mc.gameSettings.keyBindUseItem.getKeyCode());
    }

    private boolean isRodAboutToBreak(Minecraft mc) {
        if (mc.thePlayer.getHeldItem() == null) {
            return false;
        }
        net.minecraft.item.ItemStack rod = mc.thePlayer.getHeldItem();
        if (!(rod.getItem() instanceof ItemFishingRod)) {
            return false;
        }
        int durabilityLeft = rod.getMaxDamage() - rod.getItemDamage();
        return durabilityLeft <= 5;
    }
}