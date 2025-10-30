package com.tomw.storagesense.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public final class ModConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = Paths.get("config", "storagesense.json");

    private static ModConfig INSTANCE = new ModConfig();

    public boolean showInventoryFullAlert = true;
    public boolean showChestFullAlert = true;

    public static ModConfig get() {
        return INSTANCE;
    }

    public static void load() {
        try {
            if (Files.exists(CONFIG_PATH)) {
                byte[] bytes = Files.readAllBytes(CONFIG_PATH);
                String json = new String(bytes);
                INSTANCE = GSON.fromJson(json, ModConfig.class);
                if (INSTANCE == null) INSTANCE = new ModConfig();
            } else {
                save();
            }
        } catch (IOException e) {
            // keep defaults on error
        }
    }

    public static void save() {
        try {
            if (!Files.exists(CONFIG_PATH.getParent())) {
                Files.createDirectories(CONFIG_PATH.getParent());
            }
            Files.writeString(CONFIG_PATH, GSON.toJson(INSTANCE));
        } catch (IOException e) {
            // ignore
        }
    }

    public static void setShowInventoryFullAlert(boolean value) {
        INSTANCE.showInventoryFullAlert = value;
        save();
    }

    public static void setShowChestFullAlert(boolean value) {
        INSTANCE.showChestFullAlert = value;
        save();
    }
}


