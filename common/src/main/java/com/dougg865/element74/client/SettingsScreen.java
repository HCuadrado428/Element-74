package com.dougg865.element74.client;

import com.dougg865.element74.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.Locale;

/** Una página de deslizadores. Se guarda al salir, y solo si ha cambiado algo. */
class SettingsScreen extends OptionsSubScreen {
    private final List<Setting> settings;
    private final Object draft;
    private final Object defaults;
    private final boolean editable;
    private final Runnable save;
    private boolean changed;

    SettingsScreen(Screen parent, Component title, List<Setting> settings, Object draft, Object defaults, boolean editable, Runnable save) {
        super(parent, Minecraft.getInstance().options, title);
        this.settings = settings;
        this.draft = draft;
        this.defaults = defaults;
        this.editable = editable;
        this.save = save;
    }

    @Override
    protected void addOptions() {
        OptionInstance<?>[] options = settings.stream().map(this::option).toArray(OptionInstance[]::new);
        list.addSmall(options);
        if (editable) return;
        for (OptionInstance<?> option : options) {
            AbstractWidget widget = list.findOption(option);
            if (widget != null) widget.active = false;
        }
    }

    private OptionInstance<?> option(Setting setting) {
        String key = "option.element74." + setting.name();
        float value = setting.get(draft);
        if (setting.isToggle(draft)) return OptionInstance.createBoolean(key, value > 0.5F, on -> put(setting, on ? 1 : 0));
        int steps = Math.round((setting.max() - setting.min()) / setting.step());
        int now = Math.max(0, Math.min(steps, Math.round((value - setting.min()) / setting.step())));
        return new OptionInstance<>(key, OptionInstance.noTooltip(),
                (caption, step) -> Options.genericValueLabel(caption, label(setting, setting.min() + step * setting.step())),
                new OptionInstance.IntRange(0, steps), now, step -> put(setting, setting.min() + step * setting.step()));
    }

    private void put(Setting setting, float value) {
        setting.set(draft, value);
        changed = true;
    }

    private static Component label(Setting setting, float value) {
        if (setting.name().endsWith("Factor")) return Component.literal(Math.round(value * 100) + "%");
        String number = value == Math.round(value) ? Integer.toString(Math.round(value)) : String.format(Locale.ROOT, "%.1f", value);
        return Component.literal(setting.name().endsWith("Seconds") ? number + " s" : number);
    }

    @Override
    protected void addFooter() {
        LinearLayout row = layout.addToFooter(LinearLayout.horizontal().spacing(8));
        Button reset = row.addChild(Button.builder(Component.translatable("controls.reset"), b -> {
            for (Setting setting : settings) put(setting, setting.get(defaults));
            SettingsScreen fresh = new SettingsScreen(lastScreen, title, settings, draft, defaults, editable, save);
            fresh.changed = true;
            minecraft.setScreen(fresh);
        }).width(150).build());
        reset.active = editable;
        row.addChild(Button.builder(CommonComponents.GUI_DONE, b -> onClose()).width(150).build());
    }

    @Override
    public void onClose() {
        if (changed && editable) save.run();
        changed = false;
        super.onClose();
    }
}
