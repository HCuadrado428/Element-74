package com.dougg865.element74.fabric;

import com.dougg865.element74.client.ConfigScreen;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

/** Botón de ajustes en la lista de mods, para quien tenga Mod Menu. */
public class ModMenuPage implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return ConfigScreen::new;
    }
}
