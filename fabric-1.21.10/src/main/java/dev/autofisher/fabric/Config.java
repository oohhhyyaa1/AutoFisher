package dev.autofisher.fabric;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Persistent settings, stored in config/autofisher.json. */
public final class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("autofisher.json");

    public boolean chatAlert = true;
    public boolean rodSaver = true;
    public boolean autoSwitchRod = true;
    public boolean useSound = true;
    public boolean showHud = true;
    public int reactionTicks = 4;
    public int jitterTicks = 3;
    public int recastTicks = 12;
    public int timeoutSeconds = 45;

    private static Config instance = new Config();

    public static Config get() {
        return instance;
    }

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                Config loaded = GSON.fromJson(Files.readString(FILE), Config.class);
                if (loaded != null) {
                    instance = loaded;
                }
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("[AutoFisher] Could not read config, using defaults: " + e);
        }
        save();
    }

    public static void save() {
        try {
            Files.writeString(FILE, GSON.toJson(instance));
        } catch (IOException e) {
            System.err.println("[AutoFisher] Could not save config: " + e);
        }
    }
}
