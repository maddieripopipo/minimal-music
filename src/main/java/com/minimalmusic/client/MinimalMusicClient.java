package com.minimalmusic.client;

import com.minimalmusic.MinimalConfig;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Path;

public class MinimalMusicClient implements ClientModInitializer {
    private static MinimalConfig config;

    @Override
    public void onInitializeClient() {
        config();
    }

    public static MinimalConfig config() {
        if (config == null) {
            config = MinimalConfig.load(configFile());
        }
        return config;
    }

    public static void saveConfig() {
        config().save(configFile());
    }

    private static Path configFile() {
        return FabricLoader.getInstance().getConfigDir().resolve("minimalmusic.json");
    }
}
