package com.minimalmusic;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Saved settings. No Minecraft imports, so it can be reused by other versions and loaders. */
public class MinimalConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static final double DEFAULT_VOLUME = 0.25;

    public boolean enabled = true;
    /** Minutes from the start of one song to the start of the next. A Minecraft day is 20. */
    public int intervalMinutes = 20;
    /** How far each gap may drift from the interval, as a percentage. */
    public int variationPercent = 0;
    public int firstSongMinutes = 25;
    public boolean legacyOnly = false;
    public boolean legacyCreative = false;
    public boolean limitTitleMusic = false;
    /** Set once the 25% default has been applied, so the player's own volume is left alone. */
    public boolean defaultVolumeApplied = false;

    public static MinimalConfig load(Path file) {
        MinimalConfig config = null;
        if (Files.exists(file)) {
            try {
                config = GSON.fromJson(Files.readString(file, StandardCharsets.UTF_8), MinimalConfig.class);
            } catch (IOException | JsonParseException e) {
                System.err.println("[Minimal Music] Could not read config, using defaults: " + e.getMessage());
            }
        }
        if (config == null) {
            config = new MinimalConfig();
        }
        config.sanitize();
        return config;
    }

    public void save(Path file) {
        try {
            Files.createDirectories(file.toAbsolutePath().getParent());
            Files.writeString(file, GSON.toJson(this), StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("[Minimal Music] Could not save config: " + e.getMessage());
        }
    }

    public void sanitize() {
        intervalMinutes = clamp(intervalMinutes, 1, 120);
        variationPercent = clamp(variationPercent, 0, 50);
        firstSongMinutes = clamp(firstSongMinutes, 0, 60);
    }

    public void resetSettings() {
        MinimalConfig defaults = new MinimalConfig();
        enabled = defaults.enabled;
        intervalMinutes = defaults.intervalMinutes;
        variationPercent = defaults.variationPercent;
        firstSongMinutes = defaults.firstSongMinutes;
        legacyOnly = defaults.legacyOnly;
        legacyCreative = defaults.legacyCreative;
        limitTitleMusic = defaults.limitTitleMusic;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
