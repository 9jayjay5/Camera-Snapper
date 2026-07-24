package com.example.camerasnap;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;

/**
 * Lets the player type in (or capture from their current view) the yaw/pitch
 * for both Camera Snap presets, instead of using chat commands.
 */
public class CameraSnapScreen extends Screen {

    private static final int BOX_WIDTH = 70;
    private static final int BOX_HEIGHT = 20;
    private static final int FIELD_FILTER_MAX_LEN = 12;

    private final Screen parent;
    private final CameraSnapConfig config;

    private EditBox yaw1Box;
    private EditBox pitch1Box;
    private EditBox yaw2Box;
    private EditBox pitch2Box;

    public CameraSnapScreen(Screen parent, CameraSnapConfig config) {
        super(Component.literal("Camera Snapper Settings"));
        this.parent = parent;
        this.config = config;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int preset1Y = 70;
        int preset2Y = 155;

        yaw1Box = makeNumberBox(centerX - BOX_WIDTH - 10, preset1Y, String.valueOf(config.preset1Yaw));
        pitch1Box = makeNumberBox(centerX + 10, preset1Y, String.valueOf(config.preset1Pitch));

        yaw2Box = makeNumberBox(centerX - BOX_WIDTH - 10, preset2Y, String.valueOf(config.preset2Yaw));
        pitch2Box = makeNumberBox(centerX + 10, preset2Y, String.valueOf(config.preset2Pitch));

        this.addRenderableWidget(Button.builder(Component.literal("Use Current View"), btn -> {
                    LocalPlayer player = Minecraft.getInstance().player;
                    if (player != null) {
                        yaw1Box.setValue(String.valueOf(player.getYRot()));
                        pitch1Box.setValue(String.valueOf(player.getXRot()));
                    }
                })
                .bounds(centerX - 100, preset1Y + BOX_HEIGHT + 6, 200, BOX_HEIGHT)
                .build());

        this.addRenderableWidget(Button.builder(Component.literal("Use Current View"), btn -> {
                    LocalPlayer player = Minecraft.getInstance().player;
                    if (player != null) {
                        yaw2Box.setValue(String.valueOf(player.getYRot()));
                        pitch2Box.setValue(String.valueOf(player.getXRot()));
                    }
                })
                .bounds(centerX - 100, preset2Y + BOX_HEIGHT + 6, 200, BOX_HEIGHT)
                .build());

        this.addRenderableWidget(Button.builder(Component.literal("Save"), btn -> save())
                .bounds(centerX - 105, this.height - 30, 100, BOX_HEIGHT)
                .build());

        this.addRenderableWidget(Button.builder(Component.literal("Cancel"), btn -> this.onClose())
                .bounds(centerX + 5, this.height - 30, 100, BOX_HEIGHT)
                .build());
    }

    private EditBox makeNumberBox(int x, int y, String initialValue) {
        EditBox box = new EditBox(this.font, x, y, BOX_WIDTH, BOX_HEIGHT, Component.empty());
        box.setMaxLength(FIELD_FILTER_MAX_LEN);
        box.setValue(initialValue);
        this.addRenderableWidget(box);
        return box;
    }

    private void save() {
        config.preset1Yaw = parseOrKeep(yaw1Box.getValue(), config.preset1Yaw);
        config.preset1Pitch = parseOrKeep(pitch1Box.getValue(), config.preset1Pitch);
        config.preset2Yaw = parseOrKeep(yaw2Box.getValue(), config.preset2Yaw);
        config.preset2Pitch = parseOrKeep(pitch2Box.getValue(), config.preset2Pitch);
        config.save();
        this.onClose();
    }

    private static float parseOrKeep(String text, float fallback) {
        try {
            return Float.parseFloat(text);
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(parent);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);

        int centerX = this.width / 2;

        graphics.text(this.font, "Camera Snapper Settings", centerX - this.font.width("Camera Snapper Settings") / 2, 20, 0xFFFFFFFF, true);

        drawPresetLabels(graphics, centerX, 70, 1);
        drawPresetLabels(graphics, centerX, 155, 2);
    }

    private void drawPresetLabels(GuiGraphicsExtractor graphics, int centerX, int rowY, int presetNumber) {
        String title = "Preset " + presetNumber;
        graphics.text(this.font, title, centerX - this.font.width(title) / 2, rowY - 24, 0xFFFFAA00, true);
        graphics.text(this.font, "Yaw", centerX - BOX_WIDTH - 10, rowY - 10, 0xFFAAAAAA, false);
        graphics.text(this.font, "Pitch", centerX + 10, rowY - 10, 0xFFAAAAAA, false);
    }
}