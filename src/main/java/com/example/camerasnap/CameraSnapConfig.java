package com.example.camerasnap;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Stores two predefined camera directions (yaw + pitch) plus which one is
 * currently "active". The snap keybind always applies whichever preset is
 * active; a separate keybind toggles which preset is active. Saved as JSON
 * under .minecraft/config/camerasnap.json so both presets survive between
 * game sessions.
 */
public class CameraSnapConfig {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("camerasnap.json");

    public float preset1Yaw = 0.0f;
    public float preset1Pitch = 0.0f;

    public float preset2Yaw = 0.0f;
    public float preset2Pitch = 0.0f;

    /** Either 1 or 2. Determines which preset the snap keybind applies. */
    public int activePreset = 1;

    public static CameraSnapConfig load() {
        if (Files.exists(FILE)) {
            try (var reader = Files.newBufferedReader(FILE, StandardCharsets.UTF_8)) {
                CameraSnapConfig loaded = GSON.fromJson(reader, CameraSnapConfig.class);
                if (loaded != null) {
                    return loaded;
                }
            } catch (IOException e) {
                CameraSnapClient.LOGGER.warn("Failed to read camerasnap.json, using defaults", e);
            }
        }
        CameraSnapConfig fresh = new CameraSnapConfig();
        fresh.save();
        return fresh;
    }

    public void save() {
        try {
            Files.createDirectories(FILE.getParent());
            try (var writer = Files.newBufferedWriter(FILE, StandardCharsets.UTF_8)) {
                GSON.toJson(this, writer);
            }
        } catch (IOException e) {
            CameraSnapClient.LOGGER.warn("Failed to save camerasnap.json", e);
        }
    }

    public float activeYaw() {
        return activePreset == 2 ? preset2Yaw : preset1Yaw;
    }

    public float activePitch() {
        return activePreset == 2 ? preset2Pitch : preset1Pitch;
    }

    /** Flips the active preset between 1 and 2, and persists the change. */
    public void toggleActivePreset() {
        activePreset = (activePreset == 1) ? 2 : 1;
        save();
    }
}

