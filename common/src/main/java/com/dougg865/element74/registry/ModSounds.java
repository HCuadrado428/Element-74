package com.dougg865.element74.registry;

import com.dougg865.element74.Element74;
import net.minecraft.sounds.SoundEvent;

import java.util.LinkedHashMap;
import java.util.Map;

public final class ModSounds {
    /** Va antes que los sonidos: cada uno se apunta aquí al crearse. */
    private static final Map<String, SoundEvent> ALL = new LinkedHashMap<>();

    public static final SoundEvent SAW_SHOOT = add("saw_shoot");
    public static final SoundEvent SAW_SHOOT_BIG = add("saw_shoot_big");
    public static final SoundEvent SAW_GRIND = add("saw_grind");
    public static final SoundEvent SAW_CUT = add("saw_cut");
    public static final SoundEvent SAW_BOUNCE = add("saw_bounce");
    public static final SoundEvent SAW_STICK = add("saw_stick");
    public static final SoundEvent SAW_RETURN = add("saw_return");
    public static final SoundEvent SAW_CLASH = add("saw_clash");
    public static final SoundEvent SAW_BREAK = add("saw_break");
    public static final SoundEvent NAIL_SHOOT = add("nail_shoot");
    public static final SoundEvent NAIL_HIT = add("nail_hit");
    public static final SoundEvent NAILED = add("nailed");
    public static final SoundEvent EMPTY = add("empty");
    public static final SoundEvent SHOCK = add("shock");
    public static final SoundEvent GAUNTLET_CHARGE = add("gauntlet_charge");
    public static final SoundEvent GAUNTLET_READY = add("gauntlet_ready");
    public static final SoundEvent GAUNTLET_PUNCH = add("gauntlet_punch");
    public static final SoundEvent GAUNTLET_HIT = add("gauntlet_hit");
    public static final SoundEvent PARRY = add("parry");
    public static final SoundEvent MINE_STICK = add("mine_stick");
    public static final SoundEvent MINE_ARM = add("mine_arm");
    public static final SoundEvent MINE_HOP = add("mine_hop");
    public static final SoundEvent MINE_BEEP = add("mine_beep");
    public static final SoundEvent MINE_EXPLODE = add("mine_explode");
    public static final SoundEvent TOKEN_TOSS = add("token_toss");
    public static final SoundEvent RELAY = add("relay");
    public static final SoundEvent SHIELD_ON = add("shield_on");
    public static final SoundEvent SHIELD_HIT = add("shield_hit");
    public static final SoundEvent SHIELD_WARN = add("shield_warn");
    public static final SoundEvent SHIELD_ROLL = add("shield_roll");
    public static final SoundEvent SHIELD_OFF = add("shield_off");
    public static final SoundEvent JET_BOOST = add("jet_boost");
    public static final SoundEvent JET_DIVE = add("jet_dive");
    public static final SoundEvent JET_DASH = add("jet_dash");
    public static final SoundEvent SLAM_LAND = add("slam_land");
    public static final SoundEvent DRONE_ON = add("drone_on");
    public static final SoundEvent DRONE_OFF = add("drone_off");
    public static final SoundEvent DRONE_ORDER = add("drone_order");
    public static final SoundEvent DRONE_HURT = add("drone_hurt");
    public static final SoundEvent DRONE_BREAK = add("drone_break");
    public static final SoundEvent SAW_SPIN = add("saw_spin");
    public static final SoundEvent SAW_FLY = add("saw_fly");
    public static final SoundEvent SHIELD_HUM = add("shield_hum");
    public static final SoundEvent JET_GLIDE = add("jet_glide");
    public static final SoundEvent HARPOON_SHOOT = add("harpoon_shoot");
    public static final SoundEvent HARPOON_HIT = add("harpoon_hit");
    public static final SoundEvent HARPOON_PIN = add("harpoon_pin");
    public static final SoundEvent GAS_RELEASE = add("gas_release");
    public static final SoundEvent GAS_BLAST = add("gas_blast");
    public static final SoundEvent TUBE_DEPLOY = add("tube_deploy");
    public static final SoundEvent ROCKET_SHOOT = add("rocket_shoot");
    public static final SoundEvent NAPALM_BURST = add("napalm_burst");
    public static final SoundEvent FOAM_BURST = add("foam_burst");
    public static final SoundEvent TUBE_BONK = add("tube_bonk");
    public static final SoundEvent TUBE_POP = add("tube_pop");

    private ModSounds() {}

    private static SoundEvent add(String name) {
        SoundEvent sound = SoundEvent.createVariableRangeEvent(Element74.id(name));
        ALL.put(name, sound);
        return sound;
    }

    public static Map<String, SoundEvent> all() {
        return ALL;
    }

    public static void register(Registrar<SoundEvent> r) {
        ALL.forEach(r::register);
    }
}
