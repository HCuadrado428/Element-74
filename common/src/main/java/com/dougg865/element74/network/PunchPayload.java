package com.dougg865.element74.network;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.FriendlyByteBuf;
import com.dougg865.element74.Element74;

/** Tecla del guantelete: pulsada (empieza a cargar) o soltada (golpea). */
public record PunchPayload(boolean pressed) implements Payload {
    public static final ResourceLocation ID = Element74.id("punch");

    public static PunchPayload read(FriendlyByteBuf in) {
        return new PunchPayload(in.readBoolean());
    }

    @Override
    public ResourceLocation id() {
        return ID;
    }

    @Override
    public void write(FriendlyByteBuf out) {
        out.writeBoolean(pressed);
    }
}
