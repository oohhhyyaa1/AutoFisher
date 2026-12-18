package dev.autofisher;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.entity.projectile.EntityFishHook;
import net.minecraft.item.ItemFishingRod;
import net.minecraft.item.ItemStack;
import net.minecraft.client.entity.EntityPlayerSP;

//#if MC>=11202
import net.minecraft.util.text.TextComponentString;
//#else
//$$ import net.minecraft.util.ChatComponentText;
//#endif

/**
 * Every Minecraft API that differs between supported versions lives here, so the rest of the
 * mod is version-agnostic. To support a new version, only this file should need touching.
 */
public final class Compat {
    private Compat() {}

    public static Minecraft mc() {
        return Minecraft.getMinecraft();
    }

    public static EntityPlayerSP player() {
        //#if MC>=11202
        return mc().player;
        //#else
        //$$ return mc().thePlayer;
        //#endif
    }

    public static boolean inWorld() {
        //#if MC>=11202
        return mc().world != null && mc().player != null;
        //#else
        //$$ return mc().theWorld != null && mc().thePlayer != null;
        //#endif
    }

    public static FontRenderer font() {
        //#if MC>=11202
        return mc().fontRenderer;
        //#else
        //$$ return mc().fontRendererObj;
        //#endif
    }

    public static void chat(String message) {
        //#if MC>=11202
        player().sendMessage(new TextComponentString(message));
        //#else
        //$$ player().addChatMessage(new ChatComponentText(message));
        //#endif
    }

    public static ItemStack heldItem() {
        //#if MC>=11202
        return player().getHeldItemMainhand();
        //#else
        //$$ return player().getHeldItem();
        //#endif
    }

    public static boolean isRod(ItemStack stack) {
        return stack != null && stack.getItem() instanceof ItemFishingRod;
    }

    public static ItemStack hotbarStack(int slot) {
        return player().inventory.getStackInSlot(slot);
    }

    public static int selectedSlot() {
        return player().inventory.currentItem;
    }

    public static void selectSlot(int slot) {
        player().inventory.currentItem = slot;
    }

    public static int durabilityLeft(ItemStack stack) {
        return stack.getMaxDamage() - stack.getItemDamage();
    }

    public static EntityFishHook hook() {
        return player().fishEntity;
    }

    /** Simulates a right click, which casts or reels in the rod. */
    public static void useItem() {
        KeyBindingHelper.pressUse();
    }

    /** Horizontal/vertical distance squared between a point and the hook. */
    public static double distSqToHook(EntityFishHook hook, double x, double y, double z) {
        double dx = hook.posX - x;
        double dy = hook.posY - y;
        double dz = hook.posZ - z;
        return dx * dx + dy * dy + dz * dz;
    }

    public static void drawString(String text, int x, int y, int color) {
        font().drawStringWithShadow(text, x, y, color);
    }
}
