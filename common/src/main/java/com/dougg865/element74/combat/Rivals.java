package com.dougg865.element74.combat;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;

/** Con quién está peleando un jugador. Sirve para que un golpe en área no alcance a los compañeros. */
public final class Rivals {
    /** Lo que tarda en olvidarse una pelea entre jugadores. */
    private static final int MEMORY = 200;

    private Rivals() {}

    public static boolean isFriend(Player player, LivingEntity other) {
        return other == player || player.isAlliedTo(other) || Friendly.isPetOf(player.getUUID(), other);
    }

    public static boolean isFighting(Player player, LivingEntity other) {
        if (isFriend(player, other) || !other.isAlive() || other.isSpectator()) return false;
        if (other instanceof Player rival) return player.canHarmPlayer(rival) && (hasHit(rival, player) || hasHit(player, rival));
        return other instanceof Enemy || other instanceof Mob mob && mob.getTarget() == player;
    }

    private static boolean hasHit(LivingEntity attacker, LivingEntity victim) {
        return attacker.getLastHurtMob() == victim && attacker.tickCount - attacker.getLastHurtMobTimestamp() < MEMORY;
    }
}
