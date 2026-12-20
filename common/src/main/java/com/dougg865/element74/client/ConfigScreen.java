package com.dougg865.element74.client;

import com.dougg865.element74.Config;
import com.dougg865.element74.Setting;
import com.dougg865.element74.network.ConfigEditPayload;
import com.dougg865.element74.platform.Platform;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.util.List;

/** Menú de ajustes: daños y reglas de la partida, y lo que cada uno ve en su pantalla. */
public class ConfigScreen extends Screen {
    private static final List<Setting> DISPLAY = List.of(Setting.toggle("ammoCounter"), Setting.toggle("boostDots"), Setting.toggle("parryCue"), Setting.toggle("outlines"), Setting.toggle("hums"));
    private final Screen parent;

    public ConfigScreen(Screen parent) {
        super(Component.literal("Element 74"));
        this.parent = parent;
    }

    /** En un servidor, solo los operadores. El servidor lo vuelve a comprobar. */
    private static boolean canEdit() {
        Minecraft mc = Minecraft.getInstance();
        return mc.player == null || mc.hasSingleplayerServer() || mc.player.hasPermissions(2);
    }

    public static Screen damage(Screen parent) {
        return server(parent, "element74.settings.damage", Setting.DAMAGE);
    }

    public static Screen rules(Screen parent) {
        return server(parent, "element74.settings.rules", Setting.RULES);
    }

    private static Screen server(Screen parent, String title, List<Setting> settings) {
        Config draft = Config.parse(Config.get().toJson());
        return new SettingsScreen(parent, Component.translatable(title), settings, draft, new Config(), canEdit(), () -> {
            if (Minecraft.getInstance().getConnection() != null) Platform.INSTANCE.sendToServer(new ConfigEditPayload(draft.toJson()));
            else Config.change(draft);
        });
    }

    public static Screen display(Screen parent) {
        return new SettingsScreen(parent, Component.translatable("element74.settings.display"), DISPLAY, ClientConfig.get(), new ClientConfig(), true, ClientConfig::save);
    }

    @Override
    protected void init() {
        LinearLayout column = LinearLayout.vertical().spacing(6);
        column.defaultCellSetting().alignHorizontallyCenter();
        column.addChild(new StringWidget(title, font));
        column.addChild(button("element74.settings.damage", () -> damage(this)));
        column.addChild(button("element74.settings.rules", () -> rules(this)));
        column.addChild(button("element74.settings.display", () -> display(this)));
        if (!canEdit()) column.addChild(new StringWidget(Component.translatable("element74.settings.locked").withStyle(ChatFormatting.GRAY), font));
        column.addChild(Button.builder(CommonComponents.GUI_DONE, b -> onClose()).width(200).build(), settings -> settings.alignHorizontallyCenter().paddingTop(12));
        column.arrangeElements();
        FrameLayout.centerInRectangle(column, 0, 0, width, height);
        column.visitWidgets(this::addRenderableWidget);
    }

    private Button button(String title, java.util.function.Supplier<Screen> next) {
        return Button.builder(Component.translatable(title), b -> minecraft.setScreen(next.get())).width(200).build();
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }
}
