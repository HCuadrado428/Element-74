package com.dougg865.element74.item;

import com.dougg865.element74.client.ClientTooltips;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;

/** Una línea por objeto; los controles, al pulsar Mayús. */
final class ItemTooltip {
    private ItemTooltip() {}

    static void append(Consumer<Component> lines, String item, Component... details) {
        lines.accept(Component.translatable("tooltip.element74." + item).withStyle(ChatFormatting.GRAY));
        // Solo se llama en el cliente.
        if (ClientTooltips.expanded()) {
            for (Component detail : details) lines.accept(detail.copy().withStyle(ChatFormatting.DARK_AQUA));
        } else {
            lines.accept(Component.translatable("tooltip.element74.more").withStyle(ChatFormatting.DARK_GRAY));
        }
    }

    static Component line(String item, String detail, Object... args) {
        return Component.translatable("tooltip.element74." + item + "." + detail, args);
    }
}
