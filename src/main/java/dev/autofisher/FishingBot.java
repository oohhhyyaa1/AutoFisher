package dev.autofisher;

import net.minecraft.entity.projectile.EntityFishHook;
import net.minecraft.item.ItemStack;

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

    public static void toggle() {
        setEnabled(!enabled);
    }

    public static void setEnabled(boolean on) {
        enabled = on;
        reset();
        if (on && startedAt == 0L) {
            startedAt = System.currentTimeMillis();
        }
        if (Compat.inWorld() && Config.chatAlert) {
            Compat.chat("§6[AutoFisher] §f" + (on ? "§aEnabled" : "§cDisabled"));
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

    /** Called from the sound handler when a splash sound plays at (x, y, z). */
    public static void onSplash(double x, double y, double z) {
        if (!enabled || !Config.useSound || !Compat.inWorld()) {
            return;
        }
        EntityFishHook hook = Compat.hook();
        if (hook != null && Compat.distSqToHook(hook, x, y, z) <= SPLASH_RADIUS_SQ) {
            bitePending = true;
        }
    }

    public static void tick() {
        if (!enabled || !Compat.inWorld() || Compat.mc().currentScreen != null) {
            return;
        }

        if (!ensureRodInHand()) {
            return;
        }

        EntityFishHook hook = Compat.hook();
        if (hook == null) {
            hookAge = 0;
            bitePending = false;
            motionArmed = false;
            if (reelWait >= 0) {
                reelWait = -1;
            }
            if (recastWait > 0) {
                recastWait--;
                return;
            }
            Compat.useItem();
            recastWait = Config.recastTicks + RANDOM.nextInt(Config.jitterTicks + 1);
            return;
        }

        hookAge++;

        if (!Config.useSound) {
            detectByMotion(hook);
        }

        if (bitePending && reelWait < 0) {
            reelWait = Config.reactionTicks + RANDOM.nextInt(Config.jitterTicks + 1);
        }
        if (reelWait >= 0) {
            if (reelWait-- == 0) {
                catchFish();
            }
            return;
        }

        boolean stuck = hookAge > 100 && !hook.isInWater();
        boolean timedOut = hookAge > Config.timeoutSeconds * 20;
        if (stuck || timedOut) {
            Compat.useItem(); // reel in without counting a catch, the next tick recasts
            recastWait = Config.recastTicks;
        }
    }

    private static void detectByMotion(EntityFishHook hook) {
        if (hookAge < 30) {
            return;
        }
        if (hook.motionY > -0.01) {
            motionArmed = true;
        } else if (motionArmed && hook.motionY < -0.07) {
            bitePending = true;
        }
    }

    private static void catchFish() {
        Compat.useItem();
        totalCaught++;
        bitePending = false;
        reelWait = -1;
        recastWait = Config.recastTicks + RANDOM.nextInt(Config.jitterTicks + 1);
        if (Config.chatAlert) {
            Compat.chat("§6[AutoFisher] §fCatch §e#" + totalCaught);
        }
    }

    /** Returns true when a usable rod is selected. May switch slots or disable the bot. */
    private static boolean ensureRodInHand() {
        ItemStack held = Compat.heldItem();
        boolean holdingRod = Compat.isRod(held);
        boolean heldLow = holdingRod && Config.rodSaver && Compat.durabilityLeft(held) <= LOW_DURABILITY;

        if (holdingRod && !heldLow) {
            return true;
        }
        if (Config.autoSwitchRod) {
            int slot = findRodSlot(Compat.selectedSlot());
            if (slot >= 0) {
                if (Compat.hook() != null) {
                    Compat.useItem(); // reel the old rod in before swapping
                }
                Compat.selectSlot(slot);
                reset();
                recastWait = Config.recastTicks;
                return false;
            }
        }
        if (heldLow) {
            setEnabled(false);
            Compat.chat("§c[AutoFisher] Rod is about to break, stopped to save it.");
        }
        return false;
    }

    private static int findRodSlot(int skip) {
        for (int i = 0; i < 9; i++) {
            if (i == skip) {
                continue;
            }
            ItemStack stack = Compat.hotbarStack(i);
            if (Compat.isRod(stack) && (!Config.rodSaver || Compat.durabilityLeft(stack) > LOW_DURABILITY)) {
                return i;
            }
        }
        return -1;
    }
}
