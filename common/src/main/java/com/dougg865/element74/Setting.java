package com.dougg865.element74;

import java.lang.reflect.Field;
import java.util.List;
import java.util.stream.Stream;

/** Un ajuste que se puede tocar en el menú, con sus límites. El nombre es el del campo. */
public record Setting(String name, float min, float max, float step) {
    public static final List<Setting> DAMAGE = List.of(
            damage("discDamage"), damage("discOrbitDamage"), damage("discGrindDamage"), part("discSelfDamageFactor"),
            damage("nailDamage"), damage("mineDamage"), part("mineSelfDamageFactor"),
            damage("gauntletMinDamage"), damage("gauntletMaxDamage"), damage("gauntletWallDamage"), damage("gauntletBowlingDamage"), damage("rocketPunchDamage"),
            damage("slamMinDamage"), damage("slamMaxDamage"), damage("shieldRollDamage"),
            damage("harpoonDamage"), damage("harpoonWallDamage"), damage("gasBlastDamage"), part("gasBlastSelfFactor"), damage("napalmDamage"));
    public static final List<Setting> RULES = List.of(
            whole("maxDiscsPerPlayer", 1, 40), whole("discBounces", 0, 20), whole("maxMinesPerPlayer", 1, 20), new Setting("mineRadius", 1, 10, 0.5F),
            new Setting("shieldHealth", 10, 300, 10), whole("shieldSeconds", 3, 60), whole("shieldCooldownSeconds", 0, 120),
            new Setting("gasCloudBlocks", 20, 400, 10), whole("gasCloudSeconds", 2, 60), whole("napalmGlobs", 4, 40), whole("napalmStickSeconds", 0, 20),
            whole("armorHeatSeconds", 5, 60), whole("armorBurnSeconds", 0, 20), new Setting("steamRadius", 1, 12, 0.5F), whole("steamBlindSeconds", 0, 15),
            new Setting("maxTreeLogs", 0, 1024, 32), new Setting("logsPerDisc", 8, 256, 8), toggle("protectPets"));
    public static final List<Setting> SERVER = Stream.concat(DAMAGE.stream(), RULES.stream()).toList();

    private static Setting damage(String name) {
        return new Setting(name, 0, 40, 0.5F);
    }

    /** De nada a todo, en tanto por uno. */
    private static Setting part(String name) {
        return new Setting(name, 0, 1, 0.05F);
    }

    private static Setting whole(String name, int min, int max) {
        return new Setting(name, min, max, 1);
    }

    public static Setting toggle(String name) {
        return new Setting(name, 0, 1, 1);
    }

    private static Field field(Object config, String name) {
        try {
            return config.getClass().getField(name);
        } catch (NoSuchFieldException e) {
            throw new IllegalStateException(e);
        }
    }

    public boolean isToggle(Object config) {
        return field(config, name).getType() == boolean.class;
    }

    public float get(Object config) {
        try {
            Object value = field(config, name).get(config);
            return value instanceof Boolean on ? on ? 1 : 0 : ((Number) value).floatValue();
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    public void set(Object config, float value) {
        float kept = Float.isFinite(value) ? Math.max(min, Math.min(max, value)) : min;
        try {
            Field field = field(config, name);
            Class<?> type = field.getType();
            if (type == boolean.class) field.setBoolean(config, kept > 0.5F);
            else if (type == int.class) field.setInt(config, Math.round(kept));
            else if (type == double.class) field.setDouble(config, kept);
            else field.setFloat(config, kept);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }
}
