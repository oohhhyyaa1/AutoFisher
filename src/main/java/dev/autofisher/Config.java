package dev.autofisher;

import net.minecraftforge.common.config.Configuration;

import java.io.File;

/** Persistent settings, stored in config/autofisher.cfg. */
public final class Config {
    private Config() {}

    public static boolean chatAlert = true;
    public static boolean rodSaver = true;
    public static boolean autoSwitchRod = true;
    public static boolean useSound = true;
    public static boolean showHud = true;
    /** Ticks to wait after a bite before reeling in. */
    public static int reactionTicks = 4;
    /** Random extra ticks added to the reaction delay so timing is not robotic. */
    public static int jitterTicks = 3;
    /** Ticks to wait before recasting. */
    public static int recastTicks = 12;
    /** Reel in and recast if nothing bites for this many seconds. */
    public static int timeoutSeconds = 45;

    private static Configuration cfg;

    public static void load(File file) {
        cfg = new Configuration(file);
        cfg.load();
        chatAlert = cfg.getBoolean("chatAlert", "general", chatAlert, "Print a chat message on every catch.");
        rodSaver = cfg.getBoolean("rodSaver", "general", rodSaver, "Stop before the rod breaks.");
        autoSwitchRod = cfg.getBoolean("autoSwitchRod", "general", autoSwitchRod,
                "Switch to a fishing rod in the hotbar automatically.");
        useSound = cfg.getBoolean("useSound", "detection", useSound,
                "Detect bites with the splash sound (works on servers). Off = bobber motion (singleplayer).");
        showHud = cfg.getBoolean("showHud", "general", showHud, "Show the status overlay.");
        reactionTicks = cfg.getInt("reactionTicks", "timing", reactionTicks, 0, 40, "Delay before reeling in.");
        jitterTicks = cfg.getInt("jitterTicks", "timing", jitterTicks, 0, 20, "Random extra reaction delay.");
        recastTicks = cfg.getInt("recastTicks", "timing", recastTicks, 1, 100, "Delay before recasting.");
        timeoutSeconds = cfg.getInt("timeoutSeconds", "timing", timeoutSeconds, 10, 600,
                "Recast if nothing bites for this long.");
        save();
    }

    public static void save() {
        if (cfg == null) {
            return;
        }
        cfg.get("general", "chatAlert", true).set(chatAlert);
        cfg.get("general", "rodSaver", true).set(rodSaver);
        cfg.get("general", "autoSwitchRod", true).set(autoSwitchRod);
        cfg.get("detection", "useSound", true).set(useSound);
        cfg.get("general", "showHud", true).set(showHud);
        cfg.get("timing", "reactionTicks", 4).set(reactionTicks);
        cfg.get("timing", "jitterTicks", 3).set(jitterTicks);
        cfg.get("timing", "recastTicks", 12).set(recastTicks);
        cfg.get("timing", "timeoutSeconds", 45).set(timeoutSeconds);
        if (cfg.hasChanged()) {
            cfg.save();
        }
    }
}
