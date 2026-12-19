package com.dougg865.element74;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

/** Logros secretos: los concede el código cuando ocurre el combo. */
public final class Feats {
    public static final String VOLLEY = "volley", RETURN_TO_SENDER = "return_to_sender", CAROM = "carom", EXPRESS_DELIVERY = "express_delivery",
            CLASH = "clash", ELEVATOR = "elevator", WALL_ART = "wall_art", STRIKE = "strike", LUMBERJACK = "lumberjack", BLENDER = "blender",
            STEAMROLLER = "steamroller", AIR_DELIVERY = "air_delivery", METEOR = "meteor", ROCKET_PUNCH = "rocket_punch", SAUNA = "sauna", GEYSER = "geyser", GAS_LEAK = "gas_leak", NEW_HAT = "new_hat";
    public static final String[] ALL = {VOLLEY, RETURN_TO_SENDER, CAROM, EXPRESS_DELIVERY, CLASH, ELEVATOR, WALL_ART, STRIKE, LUMBERJACK, BLENDER, STEAMROLLER, AIR_DELIVERY, METEOR, ROCKET_PUNCH, SAUNA, GEYSER, GAS_LEAK, NEW_HAT};

    private Feats() {}

    public static void award(Entity entity, String feat) {
        if (!(entity instanceof ServerPlayer player)) return;
        AdvancementHolder holder = player.server.getAdvancements().get(Element74.id("feats/" + feat));
        if (holder != null) player.getAdvancements().award(holder, "done");
    }
}
