package com.example.camerasnap;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CameraSnapClient implements ClientModInitializer {

    public static final String MOD_ID = "camerasnap";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    // How long the "Preset X selected" notice stays on screen after switching.
    private static final long NOTIFICATION_DURATION_MILLIS = 1500;

    private static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "main"));

    private static KeyMapping snapKey;
    private static KeyMapping switchPresetKey;
    private static KeyMapping openMenuKey;
    private static CameraSnapConfig config;

    /** Exposes the shared config instance so the ModMenu integration can reuse it. */
    public static CameraSnapConfig getConfig() {
        return config;
    }

    private static String notificationText = "";
    private static long notificationExpiresAtMillis = 0;

    @Override
    public void onInitializeClient() {
        config = CameraSnapConfig.load();

        // Snaps the camera to whichever preset is currently active.
        // Defaults to V; players can rebind it in Controls settings.
        snapKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.camerasnap.snap",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_V,
                CATEGORY
        ));

        // Toggles which of the two presets is active, and shows a brief on-screen notice.
        switchPresetKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.camerasnap.switch_preset",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_B,
                CATEGORY
        ));

        // Opens the settings screen where both presets can be edited.
        openMenuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.camerasnap.open_menu",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_N,
                CATEGORY
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (snapKey.consumeClick()) {
                applySnap(client);
            }
            while (switchPresetKey.consumeClick()) {
                switchPreset();
            }
            while (openMenuKey.consumeClick()) {
                client.gui.setScreen(new CameraSnapScreen(null, config));
            }
        });

        HudElementRegistry.attachElementBefore(
                VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath(MOD_ID, "preset_notification"),
                CameraSnapClient::renderNotification
        );

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> dispatcher.register(
                ClientCommands.literal("camerasnap").executes(ctx -> {
                    Minecraft.getInstance().execute(() ->
                            Minecraft.getInstance().gui.setScreen(new CameraSnapScreen(null, config)));
                    return 1;
                })
        ));
    }

    private static void applySnap(Minecraft client) {
        LocalPlayer player = client.player;
        if (player == null) {
            return;
        }
        player.setYRot(config.activeYaw());
        player.setXRot(config.activePitch());
    }

    private static void switchPreset() {
        config.toggleActivePreset();
        showNotification("Camera Snap: Preset " + config.activePreset + " selected");
    }

    private static void showNotification(String text) {
        notificationText = text;
        notificationExpiresAtMillis = Util.getMillis() + NOTIFICATION_DURATION_MILLIS;
    }

    private static void renderNotification(GuiGraphicsExtractor graphics, DeltaTracker tickCounter) {
        if (notificationText.isEmpty() || Util.getMillis() >= notificationExpiresAtMillis) {
            return;
        }
        Minecraft client = Minecraft.getInstance();
        int textWidth = client.font.width(notificationText);
        int x = (client.getWindow().getGuiScaledWidth() - textWidth) / 2;
        int y = 40;
        graphics.text(client.font, notificationText, x, y, 0xFFFFFF55, true);
    }
}