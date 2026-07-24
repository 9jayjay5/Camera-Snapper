package com.example.camerasnap;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

/**
 * Lets ModMenu open our existing settings screen from its "Config" button,
 * instead of players needing to know the keybind or /camerasnap command.
 * This class is only ever loaded if ModMenu is actually installed.
 */
public class CameraSnapModMenuIntegration implements ModMenuApi {

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> new CameraSnapScreen(parent, CameraSnapClient.getConfig());
    }
}