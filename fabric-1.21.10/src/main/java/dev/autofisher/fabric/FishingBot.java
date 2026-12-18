package dev.autofisher.fabric;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.ItemStack;

import java.util.Random;

/** The fishing state machine. Ticked once per client tick while enabled. */
public final class FishingBot {
    private static final int LOW_DURABILITY = 5;
    private static final double SPLASH_RADIUS_SQ = 2.5 * 2.5;
    private static final Random RANDOM = new Random();

    public static boolean enabled = false;
    public static int totalCaught = 0;
    public static long startedAt = 0L;

    private static int hookAge = 0;
    private static int recastWait = 0;
    private static int reelWait = -1;
    private static boolean bitePending = false;
    private static boolean motionArmed = false;

    private FishingBot() {}

    private static Minecraft mc() {
        return Minecraft.getInstance();
    }

    private static boolean inWorld() {
        return mc().player != null && mc().level != null && mc().gameMode != null;
    }

    private static void chat(String message) {
        if (mc().player != null) {
            mc().player.displayClientMessage(Component.literal(message), false);
        }
    }

    private static void useItem() {
        mc().gameMode.useItem(mc().player, InteractionHand.MAIN_HAND);
    }

    public static void toggle() {
        setEnabled(!enabled);
    }

    public static void setEnabled(boolean on) {
        enabled = on;
        reset();
        if (on && startedAt == 0L) {
            startedAt = System.currentTimeMillis();
        }
        if (inWorld() && Config.get().chatAlert) {
            chat("§6[AutoFisher] §f" + (on ? "§aEnabled" : "§cDisabled"));
        }
    }

    public static void resetStats() {
        totalCaught = 0;
        startedAt = enabled ? System.currentTimeMillis() : 0L;
    }

    public static double catchesPerHour() {
        if (startedAt == 0L || totalCaught == 0) {
            return 0;
        }
        double hours = (System.currentTimeMillis() - startedAt) / 3_600_000.0;
        return hours <= 0 ? 0 : totalCaught / hours;
    }

    private static void reset() {
        hookAge = 0;
        recastWait = 0;
        reelWait = -1;
        bitePending = false;
        motionArmed = false;
    }

    /** Called by the sound mixin when a bobber splash plays at (x, y, z). */
    public static void onSplash(double x, double y, double z) {
        if (!enabled || !Config.get().useSound || !inWorld()) {
            return;
        }
        FishingHook hook = mc().player.fishing;
        if (hook != null && hook.distanceToSqr(x, y, z) <= SPLASH_RADIUS_SQ) {
            bitePending = true;
        }
    }

    public static void tick() {
        if (!enabled || !inWorld() || mc().screen != null) {
            return;
        }
        Config cfg = Config.get();
        if (!ensureRodInHand(cfg)) {
            return;
        }

        FishingHook hook = mc().player.fishing;
        if (hook == null) {
            hookAge = 0;
            bitePending = false;
            motionArmed = false;
            reelWait = -1;
            if (recastWait > 0) {
                recastWait--;
                return;
            }
            useItem();
            recastWait = cfg.recastTicks + RANDOM.nextInt(cfg.jitterTicks + 1);
            return;
        }

        hookAge++;
        if (!cfg.useSound) {
            detectByMotion(hook);
        }

        if (bitePending && reelWait < 0) {
            reelWait = cfg.reactionTicks + RANDOM.nextInt(cfg.jitterTicks + 1);
        }
        if (reelWait >= 0) {
            if (reelWait-- == 0) {
                catchFish(cfg);
            }
            return;
        }

        boolean stuck = hookAge > 100 && !hook.isInWater();
        boolean timedOut = hookAge > cfg.timeoutSeconds * 20;
        if (stuck || timedOut) {
            useItem(); // reel in without counting a catch, the next tick recasts
            recastWait = cfg.recastTicks;
        }
    }

    private static void detectByMotion(FishingHook hook) {
        if (hookAge < 30) {
            return;
        }
        double my = hook.getDeltaMovement().y;
        if (my > -0.01) {
            motionArmed = true;
        } else if (motionArmed && my < -0.07) {
            bitePending = true;
        }
    }

    private static void catchFish(Config cfg) {
        useItem();
        totalCaught++;
        bitePending = false;
        reelWait = -1;
        recastWait = cfg.recastTicks + RANDOM.nextInt(cfg.jitterTicks + 1);
        if (cfg.chatAlert) {
            chat("§6[AutoFisher] §fCatch §e#" + totalCaught);
        }
    }

    private static boolean isRod(ItemStack stack) {
        return stack != null && stack.getItem() instanceof FishingRodItem;
    }

    private static int durabilityLeft(ItemStack stack) {
        return stack.getMaxDamage() - stack.getDamageValue();
    }

    /** Returns true when a usable rod is selected. May switch slots or disable the bot. */
    private static boolean ensureRodInHand(Config cfg) {
        LocalPlayer player = mc().player;
        ItemStack held = player.getMainHandItem();
        boolean holdingRod = isRod(held);
        boolean heldLow = holdingRod && cfg.rodSaver && durabilityLeft(held) <= LOW_DURABILITY;

        if (holdingRod && !heldLow) {
            return true;
        }
        if (cfg.autoSwitchRod) {
            int slot = findRodSlot(cfg, player.getInventory().getSelectedSlot());
            if (slot >= 0) {
                if (player.fishing != null) {
                    useItem(); // reel the old rod in before swapping
                }
                player.getInventory().setSelectedSlot(slot);
                reset();
                recastWait = cfg.recastTicks;
                return false;
            }
        }
        if (heldLow) {
            setEnabled(false);
            chat("§c[AutoFisher] Rod is about to break, stopped to save it.");
        }
        return false;
    }

    private static int findRodSlot(Config cfg, int skip) {
        for (int i = 0; i < 9; i++) {
            if (i == skip) {
                continue;
            }
            ItemStack stack = mc().player.getInventory().getItem(i);
            if (isRod(stack) && (!cfg.rodSaver || durabilityLeft(stack) > LOW_DURABILITY)) {
                return i;
            }
        }
        return -1;
    }
}
