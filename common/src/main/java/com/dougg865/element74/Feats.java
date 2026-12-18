package com.dougg865.element74;

import net.minecraft.advancements.Advancement;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

/** Logros secretos: los concede el código cuando ocurre el combo. */
public final class Feats {
    public static final String VOLLEY = "volley", RETURN_TO_SENDER = "return_to_sender", CAROM = "carom", EXPRESS_DELIVERY = "express_delivery",
            CLASH = "clash", ELEVATOR = "elevator", WALL_ART = "wall_art", STRIKE = "strike", LUMBERJACK = "lumberjack", BLENDER = "blender",
            STEAMROLLER = "steamroller", AIR_DELIVERY = "air_delivery", METEOR = "meteor", ROCKET_PUNCH = "rocket_punch";
    public static final String[] ALL = {VOLLEY, RETURN_TO_SENDER, CAROM, EXPRESS_DELIVERY, CLASH, ELEVATOR, WALL_ART, STRIKE, LUMBERJACK, BLENDER, STEAMROLLER, AIR_DELIVERY, METEOR, ROCKET_PUNCH};

    private Feats() {}

    public static void award(Entity entity, String feat) {
        if (!(entity instanceof ServerPlayer player)) return;
        Advancement advancement = player.server.getAdvancements().getAdvancement(Element74.id("feats/" + feat));
        if (advancement != null) player.getAdvancements().award(advancement, "done");
    }
}
