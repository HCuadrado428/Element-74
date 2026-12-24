package com.dougg865.element74.gametest;

import com.dougg865.element74.Setting;
import com.dougg865.element74.item.LeftClick;
import com.dougg865.element74.item.HarpoonGunItem;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import com.dougg865.element74.registry.ModBlocks;
import com.dougg865.element74.block.NapalmFireBlock;
import com.dougg865.element74.entity.RocketEntity;
import com.dougg865.element74.entity.HarpoonEntity;
import com.dougg865.element74.entity.GasCloudEntity;
import net.minecraft.world.level.GameType;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.core.Holder;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.core.component.DataComponents;
import com.dougg865.element74.combat.Rivals;
import com.dougg865.element74.combat.HotArmor;
import com.dougg865.element74.registry.ModSounds;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import net.minecraft.world.item.enchantment.Enchantment;
import com.dougg865.element74.registry.ModEnchantments;
import com.dougg865.element74.combat.RocketPunch;
import net.minecraft.world.entity.EquipmentSlot;
import com.dougg865.element74.item.JetpackItem;
import com.dougg865.element74.entity.ShieldEntity;
import com.dougg865.element74.item.TreeFeller;
import com.dougg865.element74.combat.NailPins;
import com.dougg865.element74.Feats;
import com.dougg865.element74.Config;
import com.dougg865.element74.Element74;
import com.dougg865.element74.entity.MineManager;
import com.dougg865.element74.entity.NailEntity;
import com.dougg865.element74.entity.SawDiscEntity;
import com.dougg865.element74.entity.StickyMineEntity;
import com.dougg865.element74.entity.TokenEntity;
import com.dougg865.element74.item.GauntletItem;
import com.dougg865.element74.registry.ModEffects;
import com.dougg865.element74.registry.ModEntities;
import com.dougg865.element74.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestFunction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

/** Pruebas dentro de un servidor real. No se incluyen en el jar final. */
public class ModGameTests {
    private static final String[] RECIPES = {"wolfram_ingot", "raw_wolfram", "wolfram_ingot_from_smelting", "wolfram_ingot_from_blasting", "wolfram_ingot_from_block",
            "wolfram_ingot_from_nuggets", "wolfram_block", "wolfram_nugget", "wolfram_plate", "wolfram_gear", "energy_core",
            "saw_blade", "saw_launcher", "sticky_mine", "nail", "nail_gun", "hydraulic_gauntlet", "wolfram_token", "shield_emitter", "jetpack",
            "wolfram_upgrade_smithing_template", "wolfram_helmet", "wolfram_chestplate", "wolfram_leggings", "wolfram_boots", "jet_chestplate",
            "harpoon_gun", "harpoon", "napalm_launcher"};

    /** Ticks que pasan con seguridad desde la orden hasta la explosión. */
    private static final int BLAST = StickyMineEntity.FUSE_TICKS + 2;

    @GameTestGenerator
    public Collection<TestFunction> tests() {
        return all();
    }

    public static Collection<TestFunction> all() {
        List<TestFunction> tests = new ArrayList<>();
        add(tests, "recipes_load", ModGameTests::recipesLoad);
        add(tests, "disc_bounces", ModGameTests::discBounces);
        add(tests, "disc_corner", ModGameTests::discCorner);
        add(tests, "disc_pierces", ModGameTests::discPierces);
        add(tests, "disc_sticks_after_last_bounce", ModGameTests::discSticks);
        add(tests, "disc_creative_gives_nothing", ModGameTests::discCreative);
        add(tests, "mine_sticks_to_wall", ModGameTests::mineSticksToWall);
        add(tests, "mine_explosion_keeps_blocks", ModGameTests::mineExplosion);
        add(tests, "mine_falls_when_host_dies", ModGameTests::mineHostDies);
        add(tests, "mine_drops_when_owner_leaves", ModGameTests::mineOwnerLeaves);
        add(tests, "extra_mine_drops_oldest", ModGameTests::extraMine);
        add(tests, "settings_are_kept_and_clamped", ModGameTests::settings);
        add(tests, "disc_orbits_own_mine", ModGameTests::discOrbits, SawDiscEntity.ORBIT_TICKS + 100);
        add(tests, "mine_pulls_nails", ModGameTests::mineNails);
        add(tests, "shield_holds_and_returns_shots", ModGameTests::shieldHolds);
        add(tests, "discs_tour_mine_group", ModGameTests::mineGroup);
        add(tests, "mine_tour_smooth_in_old_worlds", ModGameTests::tourOldWorld);
        add(tests, "only_owner_takes_mine", ModGameTests::mineOwnerTakes);
        add(tests, "coin_catches_near_misses", ModGameTests::coinAssist);
        add(tests, "magnet_pulls_stuck_discs", ModGameTests::magnetStuck);
        add(tests, "discs_cut_whoever_wears_the_mine", ModGameTests::discsOnHost);
        add(tests, "disc_ignores_other_mine", ModGameTests::discIgnoresOther);
        add(tests, "orbit_stays_out_of_wall", ModGameTests::orbitNearWall);
        add(tests, "mine_does_not_attract_through_wall", ModGameTests::attractThroughWall);
        add(tests, "three_nails_pin", ModGameTests::nailsPin);
        add(tests, "nail_sticks_in_block", ModGameTests::nailSticks);
        add(tests, "token_redirects_to_enemy", ModGameTests::tokenRedirects);
        add(tests, "tokens_chain", ModGameTests::tokensChain);
        add(tests, "token_spares_friends", ModGameTests::tokenSparesFriends);
        add(tests, "token_follows_moving_target", ModGameTests::tokenFollows);
        add(tests, "nail_gun_tosses_token", ModGameTests::nailGunToken);
        add(tests, "gauntlet_slams_into_wall", ModGameTests::gauntletWall);
        add(tests, "gauntlet_bowling", ModGameTests::gauntletBowling);
        add(tests, "gauntlet_parries_disc", ModGameTests::gauntletDisc);
        add(tests, "gauntlet_parries_arrow", ModGameTests::gauntletArrow);
        add(tests, "feats_exist", ModGameTests::featsExist);
        add(tests, "tree_falls_whole", ModGameTests::treeFalls);
        add(tests, "big_tree_wears_out_disc", ModGameTests::bigTree);
        add(tests, "log_house_is_safe", ModGameTests::logHouse);
        add(tests, "punched_mine_explodes_on_contact", ModGameTests::punchedMine);
        add(tests, "discs_clash", ModGameTests::discsClash);
        add(tests, "mine_jump", ModGameTests::mineJump);
        add(tests, "nailed_enemy_hangs_on_wall", ModGameTests::hangs);
        add(tests, "sounds_have_files", ModGameTests::soundsHaveFiles);
        add(tests, "mine_hops_before_exploding", ModGameTests::mineHops);
        add(tests, "hopping_mine_can_be_parried", ModGameTests::mineParry);
        add(tests, "placed_mine_cannot_be_parried", ModGameTests::minePlacedNoParry);
        add(tests, "mine_is_placed_in_reach", ModGameTests::minePlaced);
        add(tests, "mine_is_lobbed_out_of_reach", ModGameTests::mineLobbed);
        add(tests, "quick_punch_from_inventory", ModGameTests::quickPunch);
        add(tests, "mines_detonate_one_by_one", ModGameTests::chainDetonation);
        add(tests, "stuck_discs_stay_and_are_picked_up", ModGameTests::stuckDiscPickup);
        add(tests, "harpoon_aims_and_fires", ModGameTests::harpoonAim);
        add(tests, "missed_disc_comes_back", ModGameTests::missedDisc);
        add(tests, "shield_stops_arrow", ModGameTests::shieldArrow);
        add(tests, "shield_lets_own_nail_out", ModGameTests::shieldNail);
        add(tests, "shield_keeps_mobs_out", ModGameTests::shieldMobs);
        add(tests, "shield_stops_explosion", ModGameTests::shieldExplosion);
        add(tests, "shield_closes_and_returns", ModGameTests::shieldCloses);
        add(tests, "shield_rolls", ModGameTests::shieldRolls);
        add(tests, "shield_opens_in_mid_air", ModGameTests::shieldMidAir);
        add(tests, "jetpack_boosts_three_times", ModGameTests::jetpackBoosts);
        add(tests, "jetpack_glide_cancels_fall", ModGameTests::jetpackGlide);
        add(tests, "slam_hits_around", ModGameTests::slam);
        add(tests, "rocket_punch_carries_enemy", ModGameTests::rocketPunch);
        add(tests, "shield_cages_discs", ModGameTests::cagedDisc);
        add(tests, "pets_are_safe", ModGameTests::petsSafe);
        add(tests, "stepped_mine_explodes", ModGameTests::mineStepped);
        add(tests, "stepping_launches_owner", ModGameTests::mineStepJump);
        add(tests, "sneaking_owner_is_safe", ModGameTests::mineSneak);
        add(tests, "mine_with_discs_waits", ModGameTests::mineWithDiscs);
        add(tests, "hidden_mine_is_safe_to_step_on", ModGameTests::hiddenMineSteps);
        add(tests, "hidden_mine_ignored_by_disc", ModGameTests::hiddenMineIgnoredByDisc);
        add(tests, "armor_is_like_netherite", ModGameTests::armorStats);
        add(tests, "armor_heats_in_lava", ModGameTests::armorHeats);
        add(tests, "single_armor_piece_only_helps", ModGameTests::armorPiece);
        add(tests, "hot_armor_burns_attackers", ModGameTests::armorBurns);
        add(tests, "water_turns_heat_into_steam", ModGameTests::armorSteam);
        add(tests, "steam_spares_friends", ModGameTests::armorFriends);
        add(tests, "jetpack_joins_chestplate", ModGameTests::jetJoins);
        add(tests, "boosts_heat_and_burn_below", ModGameTests::jetBurns);
        add(tests, "hot_slam_makes_fire_ring", ModGameTests::jetRing);
        add(tests, "hot_dive_into_water_is_a_geyser", ModGameTests::jetGeyser);
        add(tests, "hidden_mines_have_no_limit", ModGameTests::hiddenMinesUnlimited);
        add(tests, "hidden_mine_stays_when_owner_leaves", ModGameTests::hiddenMineStays);
        add(tests, "orbiting_discs_spread_out", ModGameTests::discsSpread);
        add(tests, "enchantments_fit_their_items", ModGameTests::enchantmentsFit);
        add(tests, "bfs_disc_is_bigger", ModGameTests::bfs);
        add(tests, "rebound_adds_bounces", ModGameTests::rebound);
        add(tests, "conductor_shocks_pair", ModGameTests::conductor);
        add(tests, "conductor_gun_shocks_pair", ModGameTests::conductorGun);
        add(tests, "conductor_zaps_loose_enemy", ModGameTests::conductorTower);
        add(tests, "dive_needs_height", ModGameTests::diveHeight);
        add(tests, "slam_and_rocket_spare_team", ModGameTests::teamSpared);
        add(tests, "aftershock_hits_behind", ModGameTests::aftershock);
        add(tests, "reservoir_adds_boosts", ModGameTests::reservoir);
        add(tests, "detonation_flings_discs", ModGameTests::detonationFlings);
        add(tests, "harpoon_drags_to_wall", ModGameTests::harpoonWall);
        add(tests, "gas_fills_holes", ModGameTests::gasHoles);
        add(tests, "gas_confuses_mobs", ModGameTests::gasConfuses);
        add(tests, "gas_explodes_with_fire", ModGameTests::gasExplodes);
        add(tests, "punch_returns_foreign_harpoon", ModGameTests::returnHarpoon);
        add(tests, "punch_returns_foreign_disc", ModGameTests::returnDisc);
        add(tests, "fire_heats_discs", ModGameTests::fireHeatsDisc);
        add(tests, "hot_disc_ignites_gas", ModGameTests::hotDiscGas);
        add(tests, "punch_drives_harpoon_in", ModGameTests::driveHarpoon);
        add(tests, "gas_respects_shield", ModGameTests::gasShield);
        add(tests, "napalm_burns_people_not_blocks", ModGameTests::napalmBlocks);
        add(tests, "napalm_sticks_and_trails", ModGameTests::napalmTrail);
        add(tests, "disposable_breaks_after_shot", ModGameTests::disposable);
        return tests;
    }

    private static void add(List<TestFunction> tests, String name, Consumer<GameTestHelper> test) {
        add(tests, name, test, 200);
    }

    private static void add(List<TestFunction> tests, String name, Consumer<GameTestHelper> test, int timeout) {
        tests.add(new TestFunction("defaultBatch", Element74.MOD_ID + "." + name, Element74.MOD_ID + ":empty", Rotation.NONE, timeout, 0L, true, test));
    }

    // --- Material

    private static void recipesLoad(GameTestHelper helper) {
        for (String name : RECIPES) {
            helper.assertTrue(helper.getLevel().getRecipeManager().byKey(Element74.id(name)).isPresent(), "Falta la receta " + name);
            helper.assertTrue(helper.getLevel().getServer().getAdvancements().get(Element74.id("recipes/" + name)) != null, "No se desbloquea " + name);
        }
        helper.succeed();
    }

    // --- Disco

    private static SawDiscEntity disc(GameTestHelper helper, UUID owner, double x, double y, double z, Vec3 direction) {
        SawDiscEntity disc = new SawDiscEntity(ModEntities.SAW_DISC, helper.getLevel());
        ServerPlayer player = owner == null ? null : helper.getLevel().getServer().getPlayerList().getPlayer(owner);
        if (player != null) disc.setOwner(player);
        disc.setPos(helper.absoluteVec(new Vec3(x, y, z)));
        disc.launch(direction);
        helper.getLevel().addFreshEntity(disc);
        return disc;
    }

    private static void wall(GameTestHelper helper, int x) {
        for (int y = 1; y <= 4; y++) for (int z = 1; z <= 9; z++) helper.setBlock(x, y, z, Blocks.STONE);
    }

    private static void discBounces(GameTestHelper helper) {
        wall(helper, 9);
        SawDiscEntity disc = disc(helper, null, 4.5, 2.5, 5.5, new Vec3(1, 0, 0));
        helper.succeedWhen(() -> {
            helper.assertTrue(disc.bouncesLeft() == Config.get().discBounces - 1, "Aún no ha rebotado");
            helper.assertTrue(disc.getDeltaMovement().x < 0, "No vuelve hacia atrás");
        });
    }

    private static void discCorner(GameTestHelper helper) {
        wall(helper, 9);
        for (int x = 1; x <= 9; x++) for (int y = 1; y <= 4; y++) helper.setBlock(x, y, 9, Blocks.STONE);
        SawDiscEntity disc = disc(helper, null, 6.5, 2.5, 6.5, new Vec3(1, 0, 1));
        helper.runAfterDelay(4, () -> {
            Vec3 v = disc.getDeltaMovement();
            helper.assertTrue(v.x < 0 && v.z < 0, "No ha rebotado en las dos caras: " + v);
            helper.succeed();
        });
    }

    private static LivingEntity dummy(GameTestHelper helper, double x, double z) {
        helper.setBlock(BlockPos.containing(x, 1, z), Blocks.STONE);
        Mob mob = helper.spawnWithNoFreeWill(EntityType.IRON_GOLEM, new Vec3(x, 2, z));
        return mob;
    }

    private static void discPierces(GameTestHelper helper) {
        LivingEntity first = dummy(helper, 4.5, 5.5);
        LivingEntity second = dummy(helper, 7.5, 5.5);
        disc(helper, null, 1.5, 3, 5.5, new Vec3(1, 0, 0));
        helper.succeedWhen(() -> {
            helper.assertTrue(first.getMaxHealth() - first.getHealth() >= 6, "El primero no recibe daño");
            helper.assertTrue(second.getMaxHealth() - second.getHealth() >= 6, "No lo atraviesa");
        });
    }

    private static void discSticks(GameTestHelper helper) {
        wall(helper, 3);
        wall(helper, 8);
        SawDiscEntity disc = disc(helper, null, 5.5, 2.5, 5.5, new Vec3(1, 0, 0));
        helper.succeedWhen(() -> {
            helper.assertTrue(disc.isStuck(), "Aún no está clavado");
            helper.assertTrue(disc.bouncesLeft() == 0, "Le quedan rebotes");
        });
    }

    private static void discCreative(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        SawDiscEntity disc = new SawDiscEntity(ModEntities.SAW_DISC, helper.getLevel());
        disc.shootFrom(player, false);
        helper.getLevel().addFreshEntity(disc);
        disc.dropAsItem();
        helper.assertItemEntityNotPresent(ModItems.SAW_BLADE, new BlockPos(5, 2, 5), 10);
        finish(helper, player);
    }

    // --- Mina

    private static ServerPlayer player(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        player.moveTo(helper.absoluteVec(new Vec3(5.5, 2, 5.5)));
        player.setNoGravity(true);
        return player;
    }

    private static void leave(GameTestHelper helper, ServerPlayer... players) {
        for (ServerPlayer player : players) helper.getLevel().getServer().getPlayerList().remove(player);
    }

    private static void finish(GameTestHelper helper, ServerPlayer... players) {
        leave(helper, players);
        helper.succeed();
    }

    private static StickyMineEntity mineOnFloor(GameTestHelper helper, ServerPlayer owner, int x, int z) {
        BlockPos floor = new BlockPos(x, 1, z);
        helper.setBlock(floor, Blocks.STONE);
        StickyMineEntity mine = new StickyMineEntity(ModEntities.STICKY_MINE, helper.getLevel());
        mine.setOwner(owner);
        mine.attachTo(new BlockHitResult(helper.absoluteVec(new Vec3(x + 0.5, 2, z + 0.5)), Direction.UP, helper.absolutePos(floor), false));
        helper.getLevel().addFreshEntity(mine);
        return mine;
    }

    private static void mineSticksToWall(GameTestHelper helper) {
        wall(helper, 9);
        ServerPlayer player = player(helper);
        StickyMineEntity mine = new StickyMineEntity(ModEntities.STICKY_MINE, helper.getLevel());
        mine.setOwner(player);
        mine.setPos(helper.absoluteVec(new Vec3(7, 3, 5.5)));
        mine.setDeltaMovement(1, 0, 0);
        helper.getLevel().addFreshEntity(mine);
        helper.runAfterDelay(10, () -> {
            helper.assertTrue(mine.isAttached(), "No se ha pegado");
            helper.assertTrue(mine.face() == Direction.WEST, "Cara " + mine.face());
            finish(helper, player);
        });
    }

    private static void mineExplosion(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        player.moveTo(helper.absoluteVec(new Vec3(1.5, 40, 1.5)));
        LivingEntity target = dummy(helper, 6.5, 5.5);
        mineOnFloor(helper, player, 4, 5);
        helper.runAfterDelay(2, () -> {
            helper.assertTrue(MineManager.detonateAll(player) == 1, "No ha detonado");
        });
        helper.runAfterDelay(2 + BLAST, () -> {
            helper.assertTrue(target.getHealth() < target.getMaxHealth(), "No hace daño");
            helper.assertBlockPresent(Blocks.STONE, new BlockPos(4, 1, 5));
            finish(helper, player);
        });
    }

    private static void mineHostDies(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        LivingEntity host = dummy(helper, 3.5, 3.5);
        StickyMineEntity mine = new StickyMineEntity(ModEntities.STICKY_MINE, helper.getLevel());
        mine.setOwner(player);
        mine.setPos(host.position());
        mine.attachTo(host);
        helper.getLevel().addFreshEntity(mine);
        helper.runAfterDelay(3, () -> {
            helper.assertTrue(mine.host() == host, "No sigue al mob");
            host.discard();
        });
        helper.runAfterDelay(40, () -> {
            helper.assertTrue(mine.isAlive() && mine.isAttached() && mine.host() == null, "Debería estar en el suelo y activa");
            finish(helper, player);
        });
    }

    private static void mineOwnerLeaves(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        StickyMineEntity mine = mineOnFloor(helper, player, 5, 5);
        helper.runAfterDelay(2, () -> leave(helper, player));
        helper.runAfterDelay(45, () -> {
            helper.assertTrue(mine.isRemoved(), "La mina sigue ahí");
            helper.assertItemEntityPresent(ModItems.STICKY_MINE, new BlockPos(5, 2, 5), 2);
            helper.succeed();
        });
    }

    private static void extraMine(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        int max = Config.get().maxMinesPerPlayer;
        StickyMineEntity first = mineOnFloor(helper, player, 2, 2);
        helper.runAfterDelay(3, () -> {
            for (int i = 1; i < max; i++) mineOnFloor(helper, player, 2 + i % 3 * 2, 2 + i / 3 * 2);
        });
        helper.runAfterDelay(6, () -> {
            helper.assertTrue(first.isAlive(), "Sobra una antes de tiempo");
            MineManager.makeRoom(player);
            helper.assertTrue(first.isRemoved(), "La más antigua sigue activa");
            helper.assertTrue(MineManager.minesOf(player).size() == max - 1, "Quedan " + MineManager.minesOf(player).size());
            finish(helper, player);
        });
    }

    private static void settings(GameTestHelper helper) {
        Config config = new Config();
        for (Setting setting : Setting.SERVER) {
            float value = setting.get(config);
            helper.assertTrue(value >= setting.min() && value <= setting.max(), setting.name() + " de fábrica se sale: " + value);
            float steps = (value - setting.min()) / setting.step();
            helper.assertTrue(Math.abs(steps - Math.round(steps)) < 0.01F, setting.name() + " de fábrica no cae en el deslizador: " + value);
        }
        config.discDamage = 11.5F;
        config.mineDamage = 9999;
        config.maxMinesPerPlayer = -4;
        config.protectPets = false;
        Config read = Config.parse(config.toJson());
        helper.assertTrue(read.discDamage == 11.5F && !read.protectPets, "No se conserva lo que cambias");
        helper.assertTrue(read.mineDamage == 40 && read.maxMinesPerPlayer == 1, "No recorta lo absurdo: " + read.mineDamage + " " + read.maxMinesPerPlayer);
        helper.assertTrue(Config.parse("{") == null && Config.parse("[]") == null, "Se traga cualquier cosa");
        helper.succeed();
    }

    // --- Combo

    private static void discOrbits(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        player.moveTo(helper.absoluteVec(new Vec3(1.5, 40, 1.5)));
        StickyMineEntity mine = mineOnFloor(helper, player, 5, 5);
        SawDiscEntity disc = disc(helper, player.getUUID(), 1.5, 2.5, 5.5, new Vec3(1, 0, 0));
        helper.runAfterDelay(30, () -> {
            helper.assertTrue(disc.orbitedMine() == mine, "No orbita");
            double distance = disc.position().distanceTo(mine.center());
            helper.assertTrue(distance > 1.5 && distance < 3.5, "Distancia " + distance);
        });
        helper.runAfterDelay(SawDiscEntity.ORBIT_TICKS + 20, () -> {
            helper.assertFalse(disc.isAlive() && disc.isOrbiting(), "Sigue orbitando");
            disc.discard();
            finish(helper, player);
        });
    }

    private static void mineNails(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = distantPlayer(helper);
        StickyMineEntity mine = mineOnFloor(helper, player, 6, 5);
        Mob target = mob(helper, EntityType.HUSK, 6.5, 6.5);
        target.setNoAi(true);
        NailEntity[] nail = new NailEntity[1];
        helper.runAfterDelay(2, () -> nail[0] = nail(helper, player, 1.5, 3.2, 3.5, new Vec3(1, 0, 0)));
        helper.runAfterDelay(5, () -> helper.assertTrue(nail[0].isRemoved() || nail[0].spinner() == mine, "La mina no atrapa el clavo"));
        helper.runAfterDelay(20, () -> {
            helper.assertTrue(target.getHealth() < target.getMaxHealth(), "Girando no corta");
            finish(helper, player);
        });
    }

    private static void shieldHolds(GameTestHelper helper) {
        ServerPlayer player = distantPlayer(helper);
        ShieldEntity shield = shield(helper, player);
        LivingEntity shooter = dummy(helper, 11.5, 5.5);
        NailEntity nail = new NailEntity(ModEntities.NAIL, helper.getLevel());
        nail.setOwner(shooter);
        nail.setPos(helper.absoluteVec(new Vec3(10.6, 3, 5.5)));
        nail.launch(new Vec3(-1, 0, 0));
        helper.getLevel().addFreshEntity(nail);
        Vec3[] where = new Vec3[1];
        helper.runAfterDelay(6, () -> {
            helper.assertTrue(nail.isAlive() && !shield.contains(nail.position()), "Entra o desaparece");
            helper.assertTrue(nail.getDeltaMovement().lengthSqr() < 0.01, "No se queda quieto");
            where[0] = nail.position();
        });
        helper.runAfterDelay(26, () -> {
            helper.assertTrue(nail.position().distanceTo(where[0]) < 0.1, "Se mueve mientras lo tiene");
            ShieldEntity.closeOthers(player);
            helper.assertTrue(nail.isOwnedBy(player.getUUID()), "Sigue siendo del otro");
            helper.assertTrue(nail.getDeltaMovement().x > 1, "No sale hacia fuera: " + nail.getDeltaMovement());
        });
        helper.runAfterDelay(34, () -> {
            helper.assertTrue(shooter.getHealth() < shooter.getMaxHealth(), "No le da a quien lo lanzó: " + nail.position() + " " + shooter.position());
            finish(helper, player);
        });
    }

    /** En un mundo con muchas horas, la sierra no puede saltar de un lado a otro de la ruta. */
    private static void tourOldWorld(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = distantPlayer(helper);
        StickyMineEntity a = mineOnFloor(helper, player, 2, 5);
        // Lejos, cerca y casi pegadas: los campos se pisan y la ruta tiene que seguir siendo suave.
        int[] gaps = {8, 3, 1};
        StickyMineEntity[] others = new StickyMineEntity[gaps.length];
        for (int i = 0; i < gaps.length; i++) others[i] = mineOnFloor(helper, player, 2 + gaps[i], 5);
        for (int i = 0; i < gaps.length; i++) for (long start : new long[]{400, 2_000_000, 90_000_000}) {
            int gap = gaps[i];
            List<StickyMineEntity> group = List.of(a, others[i]);
            Vec3 last = SawDiscEntity.tourTarget(group, start, 0.25, false);
            for (long t = start + 1; t < start + 120; t++) {
                Vec3 at = SawDiscEntity.tourTarget(group, t, 0.25, false);
                double step = at.distanceTo(last);
                helper.assertTrue(step < 2, "Salta " + String.format("%.1f", step) + " bloques en el tick " + t + " con las minas a " + gap);
                last = at;
            }
        }
        helper.succeed();
    }

    private static void mineOwnerTakes(GameTestHelper helper) {
        floor(helper);
        ServerPlayer owner = distantPlayer(helper);
        ServerPlayer stranger = distantPlayer(helper);
        StickyMineEntity mine = mineOnFloor(helper, owner, 5, 5);
        mine.interact(stranger, InteractionHand.MAIN_HAND);
        helper.assertFalse(mine.isRemoved(), "Otro jugador ha quitado la mina");
        mine.interact(owner, InteractionHand.MAIN_HAND);
        helper.assertTrue(mine.isRemoved(), "El dueño no puede quitarla");
        helper.succeed();
    }

    private static void mineGroup(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = distantPlayer(helper);
        StickyMineEntity a = mineOnFloor(helper, player, 2, 5);
        StickyMineEntity b = mineOnFloor(helper, player, 10, 5);
        SawDiscEntity disc = disc(helper, player.getUUID(), 6.5, 3.5, 5.5, new Vec3(0, 0, 1));
        double[] closest = {99, 99};
        int[] seen = {-1, 0};
        helper.onEachTick(() -> {
            if (!disc.isOrbiting()) return;
            if (seen[0] < 0) seen[0] = (int) helper.getTick();
            seen[1] = Math.max(seen[1], disc.tourSize());
            closest[0] = Math.min(closest[0], disc.position().distanceTo(a.center()));
            closest[1] = Math.min(closest[1], disc.position().distanceTo(b.center()));
        });
        helper.runAfterDelay(120, () -> {
            helper.assertTrue(disc.isOrbiting(), "No orbita");
            helper.assertTrue(closest[0] < SawDiscEntity.ORBIT_RADIUS + 1 && closest[1] < SawDiscEntity.ORBIT_RADIUS + 1, "No pasa por las dos: " + closest[0] + " " + closest[1] + ", orbita desde " + seen[0] + ", minas " + seen[1]);
            disc.discard();
            finish(helper, player);
        });
    }

    private static void coinAssist(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper);
        player.moveTo(helper.absoluteVec(new Vec3(1.5, 2, 1.5)));
        Mob target = mob(helper, EntityType.HUSK, 6.5, 9.5);
        TokenEntity token = token(helper, player, 5.5, 4.6, 1.5);
        // Mira un poco al lado de la moneda: sin ayuda el clavo pasaría de largo.
        Vec3 eye = player.getEyePosition();
        Vec3 to = token.position().add(0, 0.6, 0.35).subtract(eye);
        player.setYRot((float) (Math.toDegrees(Math.atan2(-to.x, to.z))));
        player.setXRot((float) (-Math.toDegrees(Math.atan2(to.y, Math.sqrt(to.x * to.x + to.z * to.z)))));
        player.setYHeadRot(player.getYRot());
        NailEntity nail = new NailEntity(ModEntities.NAIL, helper.getLevel());
        nail.shootFrom(player, false);
        helper.getLevel().addFreshEntity(nail);
        helper.runAfterDelay(14, () -> {
            helper.assertTrue(token.isRemoved(), "El clavo no va a la moneda");
            helper.assertTrue(target.getHealth() < target.getMaxHealth(), "No rebota al enemigo");
            finish(helper, player);
        });
    }

    private static void magnetStuck(GameTestHelper helper) {
        wall(helper, 9);
        ServerPlayer player = distantPlayer(helper);
        SawDiscEntity disc = disc(helper, player.getUUID(), 6.5, 2.5, 5.5, new Vec3(1, 0, 0));
        disc.setBouncesLeft(0);
        StickyMineEntity[] mine = new StickyMineEntity[1];
        helper.runAfterDelay(6, () -> {
            helper.assertTrue(disc.isStuck(), "No está clavado");
            mine[0] = mineOnFloor(helper, player, 5, 5);
        });
        helper.runAfterDelay(30, () -> {
            helper.assertTrue(disc.orbitedMine() == mine[0], "El imán no lo arranca");
            disc.discard();
            finish(helper, player);
        });
    }

    private static void discsOnHost(GameTestHelper helper) {
        ServerPlayer player = distantPlayer(helper);
        LivingEntity host = dummy(helper, 5.5, 5.5);
        StickyMineEntity mine = new StickyMineEntity(ModEntities.STICKY_MINE, helper.getLevel());
        mine.setOwner(player);
        mine.attachTo(host);
        helper.getLevel().addFreshEntity(mine);
        SawDiscEntity disc = disc(helper, player.getUUID(), 1.5, 5.5, 5.5, new Vec3(0, 0, 1));
        helper.runAfterDelay(60, () -> {
            helper.assertTrue(disc.orbitedMine() == mine, "No orbita");
            float damage = host.getMaxHealth() - host.getHealth();
            helper.assertTrue(damage >= Config.get().discOrbitDamage * 3, "Da vueltas sin cortarlo: " + damage);
            disc.discard();
            finish(helper, player);
        });
    }

    private static void discIgnoresOther(GameTestHelper helper) {
        ServerPlayer owner = player(helper);
        mineOnFloor(helper, owner, 5, 5);
        SawDiscEntity disc = disc(helper, null, 1.5, 3.5, 5.5, new Vec3(1, 0, 0));
        disc.setOwner(dummy(helper, 2.5, 9.5));
        helper.runAfterDelay(5, () -> {
            helper.assertFalse(disc.isOrbiting(), "Le ha robado el disco");
            disc.discard();
            finish(helper, owner);
        });
    }

    private static void orbitNearWall(GameTestHelper helper) {
        wall(helper, 7);
        LivingEntity behind = dummy(helper, 8.9, 5.5);
        ServerPlayer player = player(helper);
        player.moveTo(helper.absoluteVec(new Vec3(1.5, 40, 1.5)));
        mineOnFloor(helper, player, 5, 5);
        SawDiscEntity disc = disc(helper, player.getUUID(), 2.5, 2.5, 5.5, new Vec3(1, 0, 0));
        double limit = helper.absoluteVec(new Vec3(7, 0, 0)).x;
        double[] closest = {Double.NEGATIVE_INFINITY};
        helper.onEachTick(() -> {
            if (disc.isRemoved()) return;
            helper.assertTrue(disc.getX() < limit, "El disco se mete en la pared: " + (disc.getX() - limit));
            closest[0] = Math.max(closest[0], disc.getX());
        });
        helper.runAfterDelay(80, () -> {
            helper.assertTrue(disc.isOrbiting(), "No orbita");
            helper.assertTrue(limit - closest[0] < 0.7, "No llega a rozar la pared: " + (limit - closest[0]));
            helper.assertTrue(behind.getHealth() == behind.getMaxHealth(), "Daña a través de la pared");
            finish(helper, player);
        });
    }

    private static void attractThroughWall(GameTestHelper helper) {
        wall(helper, 5);
        ServerPlayer player = player(helper);
        player.moveTo(helper.absoluteVec(new Vec3(1.5, 40, 1.5)));
        mineOnFloor(helper, player, 7, 5);
        SawDiscEntity disc = disc(helper, player.getUUID(), 3.5, 2.5, 3.5, new Vec3(0, 0, 1));
        helper.runAfterDelay(4, () -> {
            helper.assertFalse(disc.isOrbiting(), "Lo atrae a través de la pared");
            disc.discard();
            finish(helper, player);
        });
    }

    // --- Clavos y monedas

    private static Mob mob(GameTestHelper helper, EntityType<? extends Mob> type, double x, double z) {
        helper.setBlock(BlockPos.containing(x, 1, z), Blocks.STONE);
        return helper.spawnWithNoFreeWill(type, new Vec3(x, 2, z));
    }

    private static NailEntity nail(GameTestHelper helper, ServerPlayer owner, double x, double y, double z, Vec3 direction) {
        NailEntity nail = new NailEntity(ModEntities.NAIL, helper.getLevel());
        nail.setOwner(owner);
        nail.setPos(helper.absoluteVec(new Vec3(x, y, z)));
        nail.launch(direction);
        helper.getLevel().addFreshEntity(nail);
        return nail;
    }

    private static TokenEntity token(GameTestHelper helper, ServerPlayer owner, double x, double y, double z) {
        TokenEntity token = new TokenEntity(ModEntities.TOKEN, helper.getLevel());
        token.setOwner(owner);
        token.setPos(helper.absoluteVec(new Vec3(x, y, z)));
        token.setDeltaMovement(0, 0.1, 0);
        helper.getLevel().addFreshEntity(token);
        return token;
    }

    /** Aparta al jugador para que no estorbe en la escena. */
    private static ServerPlayer distantPlayer(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        player.moveTo(helper.absoluteVec(new Vec3(1.5, 40, 1.5)));
        return player;
    }

    private static void nailsPin(GameTestHelper helper) {
        ServerPlayer player = distantPlayer(helper);
        Mob target = mob(helper, EntityType.HUSK, 7.5, 5.5);
        var nailed = BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.NAILED);
        for (int i = 0; i < 2; i++) helper.runAfterDelay(1 + i * 5, () -> nail(helper, player, 2.5, 3, 5.5, new Vec3(1, 0, 0)));
        helper.runAfterDelay(10, () -> {
            helper.assertTrue(target.getHealth() <= 17, "Dos clavos hacen " + (20 - target.getHealth()));
            helper.assertFalse(target.hasEffect(nailed), "Se clava con dos");
            nail(helper, player, 2.5, 3, 5.5, new Vec3(1, 0, 0));
        });
        helper.runAfterDelay(15, () -> {
            helper.assertTrue(target.hasEffect(nailed), "No se clava con tres");
            helper.assertTrue(target.getAttributeValue(Attributes.MOVEMENT_SPEED) == 0, "Todavía puede andar");
            finish(helper, player);
        });
    }

    private static void nailSticks(GameTestHelper helper) {
        wall(helper, 9);
        ServerPlayer player = distantPlayer(helper);
        NailEntity nail = nail(helper, player, 2.5, 2.5, 5.5, new Vec3(1, 0, 0));
        helper.runAfterDelay(8, () -> {
            helper.assertTrue(nail.isStuck() && nail.isAlive(), "No se queda en el bloque");
            finish(helper, player);
        });
    }

    private static void tokenRedirects(GameTestHelper helper) {
        ServerPlayer player = distantPlayer(helper);
        Mob target = mob(helper, EntityType.HUSK, 5.5, 8.5);
        token(helper, player, 5.5, 4, 2.5);
        nail(helper, player, 1.5, 4.2, 2.5, new Vec3(1, 0, 0));
        helper.runAfterDelay(8, () -> {
            float damage = target.getMaxHealth() - target.getHealth();
            helper.assertTrue(damage > Config.get().nailDamage, "Daño " + damage);
            finish(helper, player);
        });
    }

    private static void tokensChain(GameTestHelper helper) {
        ServerPlayer player = distantPlayer(helper);
        Mob target = mob(helper, EntityType.HUSK, 8.5, 8.5);
        token(helper, player, 5.5, 4, 2.5);
        token(helper, player, 2.5, 4, 7.5);
        nail(helper, player, 1.5, 4.2, 2.5, new Vec3(1, 0, 0));
        helper.runAfterDelay(10, () -> {
            float damage = target.getMaxHealth() - target.getHealth();
            helper.assertTrue(damage > Config.get().nailDamage * 2, "No encadena las dos monedas, daño " + damage);
            finish(helper, player);
        });
    }

    private static void tokenSparesFriends(GameTestHelper helper) {
        ServerPlayer player = distantPlayer(helper);
        Mob villager = mob(helper, EntityType.VILLAGER, 3.5, 4.5);
        Mob cow = mob(helper, EntityType.COW, 5.5, 9.5);
        TokenEntity token = token(helper, player, 5.5, 4, 2.5);
        nail(helper, player, 1.5, 4.2, 2.5, new Vec3(1, 0, 0));
        helper.runAfterDelay(8, () -> {
            helper.assertTrue(token.isRemoved(), "El tiro atraviesa la moneda");
            helper.assertTrue(villager.getHealth() == villager.getMaxHealth(), "Dispara a un aldeano");
            helper.assertTrue(cow.isDeadOrDying() || cow.getHealth() < cow.getMaxHealth(), "Sin enemigos no va a nadie");
            finish(helper, player);
        });
    }

    private static void tokenFollows(GameTestHelper helper) {
        ServerPlayer player = distantPlayer(helper);
        Mob target = mob(helper, EntityType.HUSK, 8.5, 9.5);
        target.setNoGravity(true);
        token(helper, player, 5.5, 4, 1.5);
        nail(helper, player, 3.5, 4.1, 1.5, new Vec3(1, 0, 0));
        // De lado y deprisa: apuntando a donde estaba, fallaría.
        helper.onEachTick(() -> {
            if (helper.getTick() <= 6) target.setPos(target.position().subtract(0.8, 0, 0));
        });
        helper.runAfterDelay(14, () -> {
            helper.assertTrue(target.getHealth() < target.getMaxHealth(), "Falla a quien se mueve");
            finish(helper, player);
        });
    }

    private static void nailGunToken(GameTestHelper helper) {
        ServerPlayer player = boxer(helper, 2.5);
        player.setGameMode(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.NAIL_GUN));
        helper.assertTrue(LeftClick.isOwned(player), "El clic izquierdo sigue pegando");
        LeftClick.press(player);
        AABB around = player.getBoundingBox().inflate(4);
        helper.assertTrue(helper.getLevel().getEntitiesOfClass(TokenEntity.class, around).isEmpty(), "Lanza sin tener");
        player.getCooldowns().removeCooldown(ModItems.WOLFRAM_TOKEN);
        player.getInventory().add(new ItemStack(ModItems.WOLFRAM_TOKEN, 2));
        helper.assertTrue(LeftClick.press(player), "No la lanza");
        List<TokenEntity> tokens = helper.getLevel().getEntitiesOfClass(TokenEntity.class, around);
        helper.assertTrue(tokens.size() == 1 && player.getInventory().countItem(ModItems.WOLFRAM_TOKEN) == 1, "Monedas: " + tokens.size());
        tokens.forEach(TokenEntity::discard);
        finish(helper, player);
    }

    // --- Guantelete

    /** Jugador en el suelo mirando hacia +X, con el guantelete en la mano. */
    private static ServerPlayer boxer(GameTestHelper helper, double x) {
        for (int i = 1; i <= 9; i++) for (int z = 4; z <= 6; z++) helper.setBlock(i, 1, z, Blocks.STONE);
        ServerPlayer player = player(helper);
        Vec3 at = helper.absoluteVec(new Vec3(x, 2, 5.5));
        player.moveTo(at.x, at.y, at.z, -90, 0);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.HYDRAULIC_GAUNTLET));
        return player;
    }

    private static void keepTicking(GameTestHelper helper, ServerPlayer player) {
        ItemStack stack = player.getMainHandItem();
        helper.onEachTick(() -> stack.getItem().inventoryTick(stack, helper.getLevel(), player, 0, true));
    }

    private static void gauntletWall(GameTestHelper helper) {
        wall(helper, 8);
        ServerPlayer player = boxer(helper, 2.5);
        Mob target = mob(helper, EntityType.HUSK, 4.5, 5.5);
        keepTicking(helper, player);
        helper.runAfterDelay(5, () -> helper.assertTrue(GauntletItem.punch(player, 1), "No golpea"));
        helper.runAfterDelay(30, () -> {
            float damage = target.getMaxHealth() - target.getHealth();
            helper.assertTrue(damage > 11, "No cuenta el golpe contra la pared, daño " + damage);
            finish(helper, player);
        });
    }

    private static void gauntletBowling(GameTestHelper helper) {
        ServerPlayer player = boxer(helper, 1.5);
        mob(helper, EntityType.HUSK, 3.5, 5.5);
        Mob second = mob(helper, EntityType.HUSK, 6.5, 5.5);
        keepTicking(helper, player);
        helper.runAfterDelay(5, () -> GauntletItem.punch(player, 1));
        helper.runAfterDelay(25, () -> {
            helper.assertTrue(second.getHealth() < second.getMaxHealth(), "El segundo no se entera");
            finish(helper, player);
        });
    }

    private static void gauntletDisc(GameTestHelper helper) {
        ServerPlayer player = boxer(helper, 2.5);
        keepTicking(helper, player);
        SawDiscEntity disc = disc(helper, player.getUUID(), 9.5, 3.5, 5.5, new Vec3(-1, 0, 0));
        // El puñetazo sale un poco antes de que llegue: cuenta el margen.
        helper.runAfterDelay(2, () -> GauntletItem.punch(player, 0));
        helper.runAfterDelay(8, () -> {
            helper.assertTrue(disc.isHot(), "No lo devuelve");
            helper.assertTrue(disc.getDeltaMovement().x > 2, "No sale lanzado: " + disc.getDeltaMovement());
            disc.discard();
            finish(helper, player);
        });
    }

    private static void gauntletArrow(GameTestHelper helper) {
        ServerPlayer player = boxer(helper, 2.5);
        keepTicking(helper, player);
        Arrow arrow = new Arrow(EntityType.ARROW, helper.getLevel());
        arrow.setPos(helper.absoluteVec(new Vec3(8.5, 3.6, 5.5)));
        arrow.setDeltaMovement(-1, 0, 0);
        helper.getLevel().addFreshEntity(arrow);
        helper.runAfterDelay(2, () -> GauntletItem.punch(player, 0));
        helper.runAfterDelay(6, () -> {
            helper.assertTrue(arrow.getOwner() == player, "No la devuelve");
            arrow.discard();
            finish(helper, player);
        });
    }

    private static StickyMineEntity useMine(GameTestHelper helper, ServerPlayer player) {
        ItemStack stack = new ItemStack(ModItems.STICKY_MINE, 4);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        stack.use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        List<StickyMineEntity> mines = helper.getLevel().getEntitiesOfClass(StickyMineEntity.class, player.getBoundingBox().inflate(8), m -> m.isOwnedBy(player.getUUID()));
        helper.assertTrue(mines.size() == 1, "Minas: " + mines.size());
        return mines.get(0);
    }

    private static void minePlaced(GameTestHelper helper) {
        ServerPlayer player = boxer(helper, 2.5);
        helper.runAfterDelay(2, () -> {
            player.setXRot(45);
            StickyMineEntity mine = useMine(helper, player);
            helper.assertTrue(mine.isAttached() && mine.face() == Direction.UP, "No se coloca al momento");
            finish(helper, player);
        });
    }

    private static void mineLobbed(GameTestHelper helper) {
        ServerPlayer player = boxer(helper, 1.5);
        StickyMineEntity mine = useMine(helper, player);
        double start = mine.getY();
        double[] top = {start};
        helper.assertFalse(mine.isAttached(), "Se pega sin tener nada delante");
        helper.onEachTick(() -> top[0] = Math.max(top[0], mine.getY()));
        helper.runAfterDelay(30, () -> {
            helper.assertTrue(top[0] - start > 0.4, "No hace arco, sube " + (top[0] - start));
            helper.assertTrue(mine.isAttached(), "No llega a pegarse");
            finish(helper, player);
        });
    }

    private static void quickPunch(GameTestHelper helper) {
        ServerPlayer player = boxer(helper, 2.5);
        player.getInventory().setItem(20, player.getMainHandItem().copy());
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.SAW_LAUNCHER));
        Mob target = mob(helper, EntityType.HUSK, 4.5, 5.5);
        helper.runAfterDelay(2, () -> GauntletItem.quickPunch(player, true));
        helper.runAfterDelay(24, () -> {
            GauntletItem.quickPunch(player, false);
            float damage = target.getMaxHealth() - target.getHealth();
            helper.assertTrue(damage > 8, "Cargado hace " + damage);
            float health = target.getHealth();
            GauntletItem.quickPunch(player, true);
            GauntletItem.quickPunch(player, false);
            helper.assertTrue(target.getHealth() == health, "Se salta la recarga");
            finish(helper, player);
        });
    }

    private static void chainDetonation(GameTestHelper helper) {
        ServerPlayer player = distantPlayer(helper);
        StickyMineEntity first = mineOnFloor(helper, player, 3, 5);
        StickyMineEntity[] second = new StickyMineEntity[1];
        helper.runAfterDelay(3, () -> second[0] = mineOnFloor(helper, player, 8, 5));
        helper.runAfterDelay(6, () -> {
            helper.assertTrue(MineManager.detonateNext(player), "No detona");
            helper.assertTrue(first.isPrimed() && second[0].isAttached(), "No empieza por la más antigua");
            helper.assertTrue(MineManager.detonateNext(player) && second[0].isPrimed(), "No sigue con la segunda");
            finish(helper, player);
        });
    }

    private static void stuckDiscPickup(GameTestHelper helper) {
        wall(helper, 9);
        ServerPlayer player = boxer(helper, 2.5);
        player.setGameMode(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.SAW_LAUNCHER));
        SawDiscEntity disc = disc(helper, player.getUUID(), 6.5, 2.5, 5.5, new Vec3(1, 0, 0));
        disc.setBouncesLeft(0);
        helper.runAfterDelay(6, () -> {
            helper.assertTrue(disc.isStuck(), "No está clavado");
            player.setShiftKeyDown(true);
            player.getMainHandItem().use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
            helper.assertTrue(disc.isStuck(), "Vuelve solo");
            player.setShiftKeyDown(false);
        });
        helper.runAfterDelay(20, () -> {
            helper.assertTrue(disc.isStuck() && player.getInventory().countItem(ModItems.SAW_BLADE) == 0, "Se recoge de lejos");
            player.moveTo(helper.absoluteVec(new Vec3(7.2, 2, 5.5)));
        });
        helper.runAfterDelay(30, () -> {
            helper.assertTrue(disc.isRemoved() && player.getInventory().countItem(ModItems.SAW_BLADE) == 1, "No se recoge al pasar cerca");
            finish(helper, player);
        });
    }

    private static void harpoonAim(GameTestHelper helper) {
        ServerPlayer player = boxer(helper, 2.5);
        player.setGameMode(GameType.SURVIVAL);
        player.setXRot(-80);
        ItemStack gun = new ItemStack(ModItems.HARPOON_GUN);
        player.setItemInHand(InteractionHand.MAIN_HAND, gun);
        player.getInventory().add(new ItemStack(ModItems.HARPOON, 2));
        gun.use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        helper.assertTrue(player.isScoping(), "No apunta");
        AABB around = player.getBoundingBox().inflate(6);
        helper.assertTrue(helper.getLevel().getEntitiesOfClass(HarpoonEntity.class, around).isEmpty(), "Dispara al apuntar");
        helper.assertTrue(HarpoonGunItem.shoot(player), "No dispara apuntando");
        helper.assertFalse(HarpoonGunItem.shoot(player), "Dispara sin recargar");
        List<HarpoonEntity> harpoons = helper.getLevel().getEntitiesOfClass(HarpoonEntity.class, around);
        helper.assertTrue(harpoons.size() == 1 && player.getInventory().countItem(ModItems.HARPOON) == 1, "Arpones: " + harpoons.size());
        helper.assertTrue(player.isScoping(), "Disparar le quita la mira");
        harpoons.forEach(HarpoonEntity::discard);
        finish(helper, player);
    }

    // --- Escudo y mochila

    private static void missedDisc(GameTestHelper helper) {
        ServerPlayer player = boxer(helper, 2.5);
        player.setGameMode(GameType.SURVIVAL);
        // Hacia arriba: no hay nada con lo que chocar hasta que cae.
        SawDiscEntity disc = disc(helper, player.getUUID(), 7.5, 3, 5.5, new Vec3(0, 1, 0));
        helper.runAfterDelay(20, () -> helper.assertTrue(disc.getDeltaMovement().y > 1, "Cae demasiado pronto"));
        helper.runAfterDelay(150, () -> {
            helper.assertTrue(disc.isAlive() && disc.isStuck(), "No se ha clavado: " + disc.position() + " " + disc.getDeltaMovement());
            helper.assertTrue(player.getInventory().countItem(ModItems.SAW_BLADE) == 0, "Ha vuelto solo");
            disc.discard();
            finish(helper, player);
        });
    }

    private static ShieldEntity shield(GameTestHelper helper, ServerPlayer owner) {
        ShieldEntity shield = new ShieldEntity(ModEntities.SHIELD, helper.getLevel());
        shield.deploy(owner, helper.absoluteVec(new Vec3(5.5, 2, 5.5)), true);
        helper.getLevel().addFreshEntity(shield);
        return shield;
    }

    private static void shieldArrow(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        ShieldEntity shield = shield(helper, player);
        Arrow arrow = new Arrow(EntityType.ARROW, helper.getLevel());
        arrow.setPos(helper.absoluteVec(new Vec3(5.5, 7.6, 5.5)));
        arrow.setDeltaMovement(0, -2, 0);
        helper.runAfterDelay(3, () -> helper.getLevel().addFreshEntity(arrow));
        helper.runAfterDelay(7, () -> {
            helper.assertFalse(shield.contains(arrow.position()), "La flecha entra");
            helper.assertTrue(shield.health() < 1, "El escudo no nota el golpe");
            shield.discard();
            arrow.discard();
            finish(helper, player);
        });
    }

    private static void shieldNail(GameTestHelper helper) {
        wall(helper, 10);
        ServerPlayer player = distantPlayer(helper);
        ShieldEntity shield = shield(helper, player);
        NailEntity nail = nail(helper, player, 5.5, 3, 5.5, new Vec3(1, 0, 0));
        helper.runAfterDelay(5, () -> {
            helper.assertTrue(nail.isStuck() && !shield.contains(nail.position()), "Tu clavo no sale");
            helper.assertTrue(shield.health() == 1, "Tu clavo gasta el escudo");
            shield.discard();
            finish(helper, player);
        });
    }

    private static void shieldMobs(GameTestHelper helper) {
        ServerPlayer player = boxer(helper, 5.5);
        ShieldEntity shield = shield(helper, player);
        Mob husk = mob(helper, EntityType.HUSK, 7.5, 5.5);
        helper.runAfterDelay(30, () -> {
            helper.assertFalse(shield.contains(husk.getBoundingBox().getCenter()), "Sigue dentro");
            shield.discard();
            finish(helper, player);
        });
    }

    private static void shieldExplosion(GameTestHelper helper) {
        ServerPlayer player = distantPlayer(helper);
        ShieldEntity shield = shield(helper, player);
        LivingEntity inside = dummy(helper, 5.5, 5.5);
        var level = helper.getLevel();
        var tnt = level.damageSources().explosion(null, null);
        var outside = new net.minecraft.world.damagesource.DamageSource(tnt.typeHolder(), helper.absoluteVec(new Vec3(10.4, 3, 5.5)));
        var within = new net.minecraft.world.damagesource.DamageSource(tnt.typeHolder(), helper.absoluteVec(new Vec3(6.5, 3, 5.5)));
        helper.runAfterDelay(2, () -> {
            helper.assertFalse(inside.hurt(outside, 10), "Deja pasar la explosión de fuera");
            helper.assertTrue(shield.health() < 1, "El escudo no nota la explosión");
            helper.assertTrue(inside.hurt(within, 10), "Para también la de dentro");
            shield.discard();
            finish(helper, player);
        });
    }

    private static void shieldCloses(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        player.getAbilities().instabuild = false;
        ShieldEntity shield = shield(helper, player);
        helper.runAfterDelay(5, () -> {
            ShieldEntity.closeOthers(player);
            helper.assertTrue(shield.isRemoved(), "No se cierra");
            helper.assertTrue(player.getInventory().countItem(ModItems.SHIELD_EMITTER) == 1, "No devuelve el emisor");
            helper.assertTrue(player.getCooldowns().isOnCooldown(ModItems.SHIELD_EMITTER), "No tiene recarga");
            finish(helper, player);
        });
    }

    private static void shieldMidAir(GameTestHelper helper) {
        ServerPlayer player = boxer(helper, 5.5);
        player.setXRot(-60);
        helper.runAfterDelay(2, () -> {
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.SHIELD_EMITTER));
            player.getMainHandItem().use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
            Vec3 aimed = player.getEyePosition().add(player.getLookAngle().scale(6));
            ShieldEntity shield = helper.getLevel().getEntitiesOfClass(ShieldEntity.class, player.getBoundingBox().inflate(12), s -> s.isOwnedBy(player.getUUID())).get(0);
            helper.assertTrue(shield.center().distanceTo(aimed) < 0.1, "No se abre donde miras: " + shield.center() + " " + aimed);
            helper.assertTrue(shield.isFloating(), "No flota");
            helper.runAfterDelay(20, () -> {
                helper.assertTrue(shield.center().distanceTo(aimed) < 0.1, "Se cae");
                player.setShiftKeyDown(true);
                player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.SHIELD_EMITTER));
                player.getMainHandItem().use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
                helper.assertTrue(shield.isRemoved(), "No cierra el anterior");
                ShieldEntity around = helper.getLevel().getEntitiesOfClass(ShieldEntity.class, player.getBoundingBox().inflate(12), s -> s.isAlive() && s.isOwnedBy(player.getUUID())).get(0);
                helper.assertTrue(around.contains(player.getEyePosition()), "Agachado no te rodea");
                around.discard();
                finish(helper, player);
            });
        });
    }

    private static void shieldRolls(GameTestHelper helper) {
        ServerPlayer player = boxer(helper, 2.5);
        ShieldEntity shield = new ShieldEntity(ModEntities.SHIELD, helper.getLevel());
        shield.deploy(player, helper.absoluteVec(new Vec3(2.5, 2, 5.5)), true);
        helper.getLevel().addFreshEntity(shield);
        Mob husk = mob(helper, EntityType.HUSK, 8.5, 5.5);
        helper.runAfterDelay(3, () -> {
            helper.assertFalse(GauntletItem.punch(player, 0.5F), "Rueda sin cargar el golpe");
            helper.assertTrue(GauntletItem.punch(player, 1), "No rueda");
        });
        helper.runAfterDelay(8, () -> {
            helper.assertTrue(husk.getHealth() < husk.getMaxHealth(), "No arrolla");
            finish(helper, player);
        });
    }

    private static ServerPlayer pilot(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        player.setOnGround(false);
        player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ModItems.JETPACK));
        return player;
    }

    private static void jetpackBoosts(GameTestHelper helper) {
        ServerPlayer player = pilot(helper);
        helper.assertTrue(JetpackItem.isWearing(player), "No se puede llevar puesta");
        for (int i = 0; i < JetpackItem.BOOSTS; i++) helper.assertTrue(JetpackItem.boost(player), "Falla el impulso " + (i + 1));
        helper.assertFalse(JetpackItem.boost(player), "Da impulsos de más");
        player.setOnGround(true);
        ItemStack pack = player.getItemBySlot(EquipmentSlot.CHEST);
        pack.getItem().inventoryTick(pack, helper.getLevel(), player, 38, false);
        player.setOnGround(false);
        helper.assertTrue(JetpackItem.boost(player), "No recupera los impulsos en el suelo");
        finish(helper, player);
    }

    private static void jetpackGlide(GameTestHelper helper) {
        ServerPlayer player = pilot(helper);
        ItemStack pack = player.getItemBySlot(EquipmentSlot.CHEST);
        player.fallDistance = 20;
        JetpackItem.setGliding(player, true);
        pack.getItem().inventoryTick(pack, helper.getLevel(), player, 38, false);
        helper.assertTrue(player.fallDistance == 0, "Planear no quita el daño de caída");
        finish(helper, player);
    }

    private static void petsSafe(GameTestHelper helper) {
        ServerPlayer player = boxer(helper, 1.5);
        Mob wolf = mob(helper, EntityType.WOLF, 4.5, 5.5);
        ((net.minecraft.world.entity.TamableAnimal) wolf).setOwnerUUID(player.getUUID());
        Mob stray = mob(helper, EntityType.WOLF, 6.5, 5.5);
        disc(helper, player.getUUID(), 2.5, 2.4, 5.5, new Vec3(1, 0, 0));
        nail(helper, player, 2.5, 2.5, 5.5, new Vec3(1, 0, 0));
        helper.runAfterDelay(8, () -> {
            helper.assertTrue(wolf.getHealth() == wolf.getMaxHealth(), "Daña a tu mascota");
            helper.assertTrue(stray.isDeadOrDying() || stray.getHealth() < stray.getMaxHealth(), "Tampoco daña a un lobo salvaje");
            finish(helper, player);
        });
    }

    private static void slam(GameTestHelper helper) {
        ServerPlayer player = boxer(helper, 5.5);
        player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ModItems.JETPACK));
        Mob husk = mob(helper, EntityType.HUSK, 7.5, 5.5);
        ItemStack pack = player.getItemBySlot(EquipmentSlot.CHEST);
        Vec3 ground = player.position();
        helper.runAfterDelay(3, () -> {
            player.setOnGround(false);
            player.setPos(ground.add(0, 15, 0));
            JetpackItem.slam(player);
            player.setPos(ground);
            float health = player.getHealth();
            player.causeFallDamage(15, 1, helper.getLevel().damageSources().fall());
            helper.assertTrue(player.getHealth() == health, "Se hace daño al caer");
            player.setOnGround(true);
            pack.getItem().inventoryTick(pack, helper.getLevel(), player, 38, false);
            helper.assertTrue(husk.getHealth() < husk.getMaxHealth() - 5, "La onda hace poco: " + (husk.getMaxHealth() - husk.getHealth()));
            helper.assertTrue(husk.getDeltaMovement().y > 0.4, "No lo levanta");
            finish(helper, player);
        });
    }

    private static void rocketPunch(GameTestHelper helper) {
        ServerPlayer player = boxer(helper, 1.5);
        player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ModItems.JETPACK));
        Mob husk = mob(helper, EntityType.HUSK, 3.5, 5.5);
        double start = husk.getX();
        keepTicking(helper, player);
        helper.runAfterDelay(3, () -> {
            player.setOnGround(false);
            helper.assertTrue(JetpackItem.boost(player), "No hay impulso");
            helper.assertTrue(GauntletItem.punch(player, 0), "No golpea");
            helper.assertTrue(RocketPunch.isDashing(player), "No sale disparado");
            helper.assertTrue(player.getDeltaMovement().x > 1, "No avanza");
        });
        helper.runAfterDelay(8, () -> {
            helper.assertTrue(husk.isDeadOrDying() || husk.getHealth() < 12, "Poco daño: " + husk.getHealth());
            helper.assertTrue(husk.getX() - start > 2, "No se lo lleva, avanza " + (husk.getX() - start));
            finish(helper, player);
        });
    }

    private static void cagedDisc(GameTestHelper helper) {
        ServerPlayer player = distantPlayer(helper);
        ShieldEntity shield = shield(helper, player);
        SawDiscEntity disc = disc(helper, player.getUUID(), 0.7, 3.5, 5.5, new Vec3(1, 0, 0));
        helper.runAfterDelay(50, () -> {
            helper.assertTrue(disc.isAlive() && disc.cage() == shield, "No se queda atrapado");
            helper.assertTrue(disc.bouncesLeft() >= Config.get().discBounces - 1, "Gasta rebotes: " + disc.bouncesLeft());
            helper.assertTrue(disc.position().distanceTo(shield.center()) <= ShieldEntity.RADIUS + 0.2, "Se sale");
            shield.discard();
        });
        helper.runAfterDelay(53, () -> {
            helper.assertTrue(disc.isRemoved() || disc.cage() == null, "Sigue atrapado sin escudo");
            disc.discard();
            finish(helper, player);
        });
    }

    // --- Reacciones

    private static void mineStepped(GameTestHelper helper) {
        ServerPlayer player = distantPlayer(helper);
        StickyMineEntity mine = mineOnFloor(helper, player, 5, 5);
        Mob husk = mob(helper, EntityType.HUSK, 5.5, 5.5);
        helper.runAfterDelay(5, () -> helper.assertTrue(mine.isAlive(), "Estalla sin dar tiempo a colocarla"));
        helper.runAfterDelay(StickyMineEntity.ARM_TICKS + 4, () -> {
            helper.assertTrue(mine.isRemoved(), "No estalla al pisarla");
            helper.assertTrue(husk.isDeadOrDying() || husk.getHealth() < 10, "Poco daño");
            finish(helper, player);
        });
    }

    private static void mineStepJump(GameTestHelper helper) {
        ServerPlayer player = boxer(helper, 5.5);
        player.setOnGround(true);
        StickyMineEntity mine = mineOnFloor(helper, player, 5, 5);
        helper.runAfterDelay(StickyMineEntity.ARM_TICKS + 4, () -> {
            helper.assertTrue(mine.isRemoved(), "No estalla");
            helper.assertTrue(has(helper, player, Feats.ELEVATOR), "No te lanza");
            finish(helper, player);
        });
    }

    private static void mineSneak(GameTestHelper helper) {
        ServerPlayer player = boxer(helper, 5.5);
        player.setOnGround(true);
        player.setShiftKeyDown(true);
        StickyMineEntity mine = mineOnFloor(helper, player, 5, 5);
        helper.runAfterDelay(StickyMineEntity.ARM_TICKS + 15, () -> {
            helper.assertTrue(mine.isAlive() && mine.isAttached(), "Estalla aunque vayas agachado");
            finish(helper, player);
        });
    }

    private static void mineWithDiscs(GameTestHelper helper) {
        ServerPlayer player = distantPlayer(helper);
        StickyMineEntity mine = mineOnFloor(helper, player, 5, 5);
        disc(helper, player.getUUID(), 2.5, 2.5, 5.5, new Vec3(1, 0, 0));
        helper.runAfterDelay(6, () -> dummy(helper, 5.5, 5.5));
        helper.runAfterDelay(StickyMineEntity.ARM_TICKS + 20, () -> {
            helper.assertTrue(mine.isAlive() && mine.isAttached(), "Estalla con discos girando");
            helper.assertTrue(MineManager.detonateAll(player) == 1 && mine.isPrimed(), "No se puede detonar a mano");
            finish(helper, player);
        });
    }

    private static void discsSpread(GameTestHelper helper) {
        ServerPlayer player = distantPlayer(helper);
        StickyMineEntity mine = mineOnFloor(helper, player, 5, 5);
        SawDiscEntity first = disc(helper, player.getUUID(), 2.5, 2.5, 5.5, new Vec3(1, 0, 0));
        SawDiscEntity second = disc(helper, player.getUUID(), 2.5, 2.7, 5.2, new Vec3(1, 0, 0));
        helper.runAfterDelay(80, () -> {
            helper.assertTrue(first.orbitedMine() == mine && second.orbitedMine() == mine, "No orbitan los dos");
            double apart = first.position().distanceTo(second.position());
            helper.assertTrue(apart > SawDiscEntity.ORBIT_RADIUS * 1.2, "Van pegados: " + apart);
            finish(helper, player);
        });
    }

    // --- Encantamientos

    private static ItemStack enchanted(GameTestHelper helper, net.minecraft.world.item.Item item, ResourceKey<Enchantment> key, int level) {
        ItemStack stack = new ItemStack(item);
        stack.enchant(helper.getLevel().registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(key), level);
        return stack;
    }

    private static void enchantmentsFit(GameTestHelper helper) {
        var registry = helper.getLevel().registryAccess().registryOrThrow(Registries.ENCHANTMENT);
        var rebound = registry.getHolderOrThrow(ModEnchantments.REBOUND);
        var bfs = registry.getHolderOrThrow(ModEnchantments.BFS);
        helper.assertTrue(bfs.value().canEnchant(new ItemStack(ModItems.SAW_LAUNCHER)), "BFS no va en el lanzasierras");
        helper.assertFalse(bfs.value().canEnchant(new ItemStack(ModItems.NAIL_GUN)), "BFS va en la pistola");
        helper.assertFalse(Enchantment.areCompatible(rebound, bfs), "Rebote y BFS se pueden juntar");
        helper.assertTrue(bfs.is(net.minecraft.tags.EnchantmentTags.IN_ENCHANTING_TABLE), "No sale en la mesa");
        for (var item : List.of(ModItems.SAW_LAUNCHER, ModItems.NAIL_GUN, ModItems.HYDRAULIC_GAUNTLET, ModItems.JETPACK)) {
            helper.assertTrue(new ItemStack(item).isEnchantable(), item + " no se puede encantar");
        }
        helper.succeed();
    }

    private static void bfs(GameTestHelper helper) {
        ServerPlayer player = distantPlayer(helper);
        // Fuera del alcance de un disco normal, dentro del de la BFS.
        Mob near = mob(helper, EntityType.HUSK, 5.5, 5.5);
        SawDiscEntity disc = new SawDiscEntity(ModEntities.SAW_DISC, helper.getLevel());
        disc.setOwner(player);
        disc.applyEnchantments(enchanted(helper, ModItems.SAW_LAUNCHER, ModEnchantments.BFS, 1));
        disc.setPos(helper.absoluteVec(new Vec3(1.5, 3, 6.5)));
        disc.launch(new Vec3(1, 0, 0));
        helper.getLevel().addFreshEntity(disc);
        helper.assertTrue(disc.isBig() && disc.bouncesLeft() == Config.get().discBounces - 2, "No es un disco grande");
        helper.runAfterDelay(5, () -> {
            float damage = near.getMaxHealth() - near.getHealth();
            helper.assertTrue(damage > 9, "Daño " + damage);
            disc.discard();
            finish(helper, player);
        });
    }

    private static void rebound(GameTestHelper helper) {
        SawDiscEntity disc = new SawDiscEntity(ModEntities.SAW_DISC, helper.getLevel());
        disc.applyEnchantments(enchanted(helper, ModItems.SAW_LAUNCHER, ModEnchantments.REBOUND, 3));
        helper.assertTrue(disc.bouncesLeft() == Config.get().discBounces + 6, "Rebotes " + disc.bouncesLeft());
        helper.succeed();
    }

    private static void conductor(GameTestHelper helper) {
        Mob first = mob(helper, EntityType.HUSK, 3.5, 5.5);
        Mob second = mob(helper, EntityType.HUSK, 7.5, 5.5);
        helper.runAfterDelay(3, () -> {
            for (int i = 0; i < NailPins.NAILS; i++) {
                NailPins.hit(first, true);
                NailPins.hit(second, true);
            }
        });
        helper.runAfterDelay(30, () -> {
            helper.assertTrue(first.getHealth() < 18 && second.getHealth() < 18, "No se pasan descargas: " + first.getHealth() + ", " + second.getHealth());
            helper.assertTrue(first.getHealth() > 8, "Demasiado daño: " + first.getHealth());
            helper.succeed();
        });
    }

    /** Con la pistola encantada en la mano, no llamando al efecto a mano. */
    private static void conductorGun(GameTestHelper helper) {
        ServerPlayer player = boxer(helper, 2.5);
        ItemStack gun = enchanted(helper, ModItems.NAIL_GUN, ModEnchantments.CONDUCTOR, 1);
        player.setItemInHand(InteractionHand.MAIN_HAND, gun);
        Mob left = mob(helper, EntityType.HUSK, 7.5, 3.5);
        Mob right = mob(helper, EntityType.HUSK, 7.5, 7.5);
        StringBuilder log = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            Mob target = i < 3 ? left : right;
            helper.runAfterDelay(3 + i * 4, () -> {
                player.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, target.getBoundingBox().getCenter());
                player.getCooldowns().removeCooldown(ModItems.NAIL_GUN);
                gun.getItem().use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
            });
        }
        for (int t = 25; t <= 90; t += 5) {
            int tick = t;
            helper.runAfterDelay(t, () -> log.append(tick).append(": ").append(left.getHealth()).append("/").append(right.getHealth()).append("  "));
        }
        helper.runAfterDelay(92, () -> {
            Element74.LOG.info("CONDUCTOR {}", log);
            helper.assertTrue(left.getHealth() < 13 && right.getHealth() < 13, "No hay descargas: " + log);
            finish(helper, player);
        });
    }

    private static void conductorTower(GameTestHelper helper) {
        ServerPlayer player = boxer(helper, 1.5);
        Mob pinned = mob(helper, EntityType.HUSK, 4.5, 5.5);
        Mob loose = mob(helper, EntityType.HUSK, 7.5, 5.5);
        Mob cow = mob(helper, EntityType.COW, 4.5, 7.5);
        helper.runAfterDelay(3, () -> {
            pinned.setLastHurtByMob(player);
            for (int i = 0; i < NailPins.NAILS; i++) NailPins.hit(pinned, true);
        });
        helper.runAfterDelay(40, () -> {
            helper.assertTrue(loose.getHealth() < 16, "No alcanza al suelto: " + loose.getHealth());
            helper.assertTrue(cow.getHealth() == cow.getMaxHealth(), "Alcanza a una vaca");
            finish(helper, player);
        });
    }

    private static void diveHeight(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = boxer(helper, 5.5);
        player.moveTo(helper.absoluteVec(new Vec3(5.5, 3.2, 5.5)));
        helper.assertFalse(JetpackItem.canDive(player), "Agacharse en un salto te lanza en picado");
        player.moveTo(helper.absoluteVec(new Vec3(5.5, 5.5, 5.5)));
        helper.assertTrue(JetpackItem.canDive(player), "No deja caer en picado desde arriba");
        finish(helper, player);
    }

    private static void teamSpared(GameTestHelper helper) {
        ServerPlayer player = boxer(helper, 5.5);
        player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ModItems.JETPACK));
        Mob friend = mob(helper, EntityType.HUSK, 7.5, 5.5);
        Mob enemy = mob(helper, EntityType.HUSK, 3.5, 5.5);
        ItemStack pack = player.getItemBySlot(EquipmentSlot.CHEST);
        helper.runAfterDelay(3, () -> {
            // Aquí y no antes: todos los jugadores de prueba se llaman igual, y otra prueba se lo podría llevar a su equipo.
            var board = helper.getLevel().getScoreboard();
            var team = board.addPlayerTeam("e74_equipo");
            board.addPlayerToTeam(player.getScoreboardName(), team);
            board.addPlayerToTeam(friend.getScoreboardName(), team);
            dive(player, 15);
            player.setOnGround(true);
            pack.getItem().inventoryTick(pack, helper.getLevel(), player, 38, false);
            RocketPunch.start(player);
            boolean spared = friend.getHealth() == friend.getMaxHealth();
            boolean hit = enemy.getHealth() < enemy.getMaxHealth();
            board.removePlayerTeam(team);
            helper.assertTrue(spared, "Daña a su equipo: " + friend.getHealth());
            helper.assertTrue(hit, "No daña al enemigo");
            finish(helper, player);
        });
    }

    private static void aftershock(GameTestHelper helper) {
        ServerPlayer player = boxer(helper, 2.5);
        player.setItemInHand(InteractionHand.MAIN_HAND, enchanted(helper, ModItems.HYDRAULIC_GAUNTLET, ModEnchantments.AFTERSHOCK, 1));
        mob(helper, EntityType.HUSK, 4.5, 5.5);
        Mob behind = mob(helper, EntityType.HUSK, 7.5, 5.5);
        helper.runAfterDelay(3, () -> {
            GauntletItem.punch(player, 1);
            float damage = behind.getMaxHealth() - behind.getHealth();
            helper.assertTrue(damage > 3 && damage < 5, "Daño al de detrás: " + damage);
            finish(helper, player);
        });
    }

    private static void reservoir(GameTestHelper helper) {
        ServerPlayer player = pilot(helper);
        player.setItemSlot(EquipmentSlot.CHEST, enchanted(helper, ModItems.JETPACK, ModEnchantments.RESERVOIR, 2));
        for (int i = 0; i < JetpackItem.BOOSTS + 2; i++) helper.assertTrue(JetpackItem.boost(player), "Falla el impulso " + (i + 1));
        helper.assertFalse(JetpackItem.boost(player), "Da impulsos de más");
        finish(helper, player);
    }

    private static void mineHops(GameTestHelper helper) {
        ServerPlayer player = distantPlayer(helper);
        StickyMineEntity mine = mineOnFloor(helper, player, 5, 5);
        double ground = mine.getY();
        helper.runAfterDelay(3, () -> MineManager.detonateAll(player));
        helper.runAfterDelay(10, () -> {
            helper.assertTrue(mine.isAlive() && mine.isPrimed(), "Explota sin avisar");
            helper.assertTrue(mine.getY() - ground > 1, "Salta solo " + (mine.getY() - ground));
        });
        helper.runAfterDelay(3 + BLAST, () -> {
            helper.assertTrue(mine.isRemoved(), "No llega a explotar");
            finish(helper, player);
        });
    }

    private static void minePlacedNoParry(GameTestHelper helper) {
        ServerPlayer player = boxer(helper, 2.5);
        player.setXRot(45);
        StickyMineEntity mine = mineOnFloor(helper, player, 4, 5);
        helper.runAfterDelay(5, () -> {
            Vec3 at = mine.position();
            helper.assertFalse(GauntletItem.punch(player, 1), "La golpea puesta en el suelo");
            helper.assertTrue(mine.isAttached() && mine.position().equals(at), "La mueve");
            mine.discard();
            finish(helper, player);
        });
    }

    private static void mineParry(GameTestHelper helper) {
        ServerPlayer player = boxer(helper, 2.5);
        Mob target = mob(helper, EntityType.HUSK, 8.5, 5.5);
        StickyMineEntity mine = mineOnFloor(helper, player, 4, 5);
        helper.runAfterDelay(3, () -> MineManager.detonateAll(player));
        helper.runAfterDelay(9, () -> {
            helper.assertTrue(GauntletItem.punch(player, 0), "No la alcanza");
            helper.assertFalse(mine.isPrimed(), "Sigue con la mecha");
        });
        helper.runAfterDelay(16, () -> {
            helper.assertTrue(mine.isRemoved(), "No explota al chocar");
            helper.assertTrue(target.isDeadOrDying() || target.getHealth() < 6, "Vida del objetivo " + target.getHealth());
            helper.assertTrue(has(helper, player, Feats.EXPRESS_DELIVERY), "No da el logro");
            finish(helper, player);
        });
    }

    private static void featsExist(GameTestHelper helper) {
        for (String feat : Feats.ALL) {
            helper.assertTrue(helper.getLevel().getServer().getAdvancements().get(Element74.id("feats/" + feat)) != null, "Falta el logro " + feat);
        }
        helper.succeed();
    }

    private static boolean has(GameTestHelper helper, ServerPlayer player, String feat) {
        return player.getAdvancements().getOrStartProgress(helper.getLevel().getServer().getAdvancements().get(Element74.id("feats/" + feat))).isDone();
    }

    private static ServerPlayer lumberjack(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        player.getAbilities().instabuild = false;
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.SAW_LAUNCHER));
        player.getInventory().setItem(9, new ItemStack(ModItems.SAW_BLADE, 3));
        ItemStack stack = player.getMainHandItem();
        helper.onEachTick(() -> stack.getItem().inventoryTick(stack, helper.getLevel(), player, 0, true));
        return player;
    }

    private static void fell(GameTestHelper helper, int width, int discsLeft) {
        ServerPlayer player = lumberjack(helper);
        int logs = 0;
        for (int x = 2; x < 2 + width; x++) for (int z = 2; z < 2 + width; z++) {
            for (int y = 2; y <= 5; y++, logs++) helper.setBlock(x, y, z, Blocks.OAK_LOG);
            helper.setBlock(x, 6, z, Blocks.OAK_LEAVES);
            helper.setBlock(x, 7, z, Blocks.OAK_LEAVES);
        }
        for (int i = 0; i < 4; i++) helper.setBlock(1, 3 + i, 2, Blocks.OAK_LEAVES);
        TreeFeller.fell(player, helper.absolutePos(new BlockPos(2, 2, 2)));
        helper.runAfterDelay(30, () -> {
            for (int x = 2; x < 2 + width; x++) for (int z = 2; z < 2 + width; z++) for (int y = 2; y <= 5; y++) helper.assertBlockNotPresent(Blocks.OAK_LOG, new BlockPos(x, y, z));
            int left = player.getInventory().countItem(ModItems.SAW_BLADE);
            helper.assertTrue(left == discsLeft, "Quedan " + left + " discos");
            finish(helper, player);
        });
    }

    private static void treeFalls(GameTestHelper helper) {
        fell(helper, 1, 3);
    }

    private static void bigTree(GameTestHelper helper) {
        fell(helper, 3, 2);
    }

    private static void logHouse(GameTestHelper helper) {
        ServerPlayer player = lumberjack(helper);
        for (int y = 2; y <= 5; y++) helper.setBlock(3, y, 3, Blocks.OAK_LOG);
        TreeFeller.fell(player, helper.absolutePos(new BlockPos(3, 2, 3)));
        helper.runAfterDelay(10, () -> {
            helper.assertBlockNotPresent(Blocks.OAK_LOG, new BlockPos(3, 2, 3));
            helper.assertBlockPresent(Blocks.OAK_LOG, new BlockPos(3, 3, 3));
            finish(helper, player);
        });
    }

    private static void punchedMine(GameTestHelper helper) {
        ServerPlayer player = boxer(helper, 1.5);
        Mob target = mob(helper, EntityType.HUSK, 8.5, 5.5);
        StickyMineEntity mine = mineOnFloor(helper, player, 3, 5);
        helper.runAfterDelay(3, () -> {
            player.setXRot(30);
            mine.punch(player);
            player.setXRot(0);
            mine.setDeltaMovement(2, 0, 0);
            helper.assertTrue(mine.isNoGravity(), "No va en línea recta");
        });
        helper.runAfterDelay(12, () -> {
            helper.assertTrue(mine.isRemoved(), "No explota");
            helper.assertTrue(target.getHealth() < target.getMaxHealth(), "No daña al objetivo");
            helper.assertTrue(has(helper, player, Feats.EXPRESS_DELIVERY), "No da el logro");
            finish(helper, player);
        });
    }

    private static void discsClash(GameTestHelper helper) {
        ServerPlayer player = distantPlayer(helper);
        wall(helper, 1);
        wall(helper, 9);
        disc(helper, player.getUUID(), 3.5, 3.5, 5.5, new Vec3(1, 0, 0));
        disc(helper, player.getUUID(), 7.5, 3.5, 5.5, new Vec3(-1, 0, 0));
        helper.runAfterDelay(25, () -> {
            helper.assertTrue(has(helper, player, Feats.CLASH), "No chocan");
            finish(helper, player);
        });
    }

    private static void mineJump(GameTestHelper helper) {
        ServerPlayer player = boxer(helper, 5.5);
        mineOnFloor(helper, player, 5, 5);
        helper.runAfterDelay(3, () -> {
            MineManager.detonateAll(player);
        });
        helper.runAfterDelay(3 + BLAST, () -> {
            helper.assertTrue(has(helper, player, Feats.ELEVATOR), "No da el logro");
            finish(helper, player);
        });
    }

    private static void soundsHaveFiles(GameTestHelper helper) {
        String assets = "/assets/element74/";
        try (var in = ModSounds.class.getResourceAsStream(assets + "sounds.json")) {
            helper.assertTrue(in != null, "Falta sounds.json");
            var json = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            helper.assertTrue(json.keySet().equals(ModSounds.all().keySet()), "sounds.json y ModSounds no coinciden");
            for (String name : json.keySet()) {
                helper.assertTrue(BuiltInRegistries.SOUND_EVENT.containsKey(Element74.id(name)), "Sin registrar: " + name);
                for (var file : json.getAsJsonObject(name).getAsJsonArray("sounds")) {
                    ResourceLocation sound = ResourceLocation.parse((file.isJsonObject() ? file.getAsJsonObject().get("name") : file).getAsString());
                    boolean vanilla = sound.getNamespace().equals("minecraft");
                    String path = assets + "sounds/" + sound.getPath() + ".ogg";
                    helper.assertTrue(vanilla ? BuiltInRegistries.SOUND_EVENT.containsKey(sound) : ModSounds.class.getResource(path) != null, "Falta " + sound);
                }
            }
        } catch (IOException e) {
            helper.fail(e.toString());
        }
        helper.succeed();
    }

    // --- Armadura

    private static ServerPlayer armored(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        helper.setBlock(5, 1, 5, Blocks.STONE);
        player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModItems.WOLFRAM_HELMET));
        player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ModItems.WOLFRAM_CHESTPLATE));
        player.setItemSlot(EquipmentSlot.LEGS, new ItemStack(ModItems.WOLFRAM_LEGGINGS));
        player.setItemSlot(EquipmentSlot.FEET, new ItemStack(ModItems.WOLFRAM_BOOTS));
        return player;
    }

    private static void wearTicks(GameTestHelper helper, ServerPlayer player) {
        helper.onEachTick(() -> {
            for (ItemStack stack : player.getInventory().armor) if (!stack.isEmpty()) stack.getItem().inventoryTick(stack, helper.getLevel(), player, 0, false);
        });
    }

    private static void armorStats(GameTestHelper helper) {
        Item[][] pairs = {{ModItems.WOLFRAM_HELMET, Items.NETHERITE_HELMET}, {ModItems.WOLFRAM_CHESTPLATE, Items.NETHERITE_CHESTPLATE},
                {ModItems.WOLFRAM_LEGGINGS, Items.NETHERITE_LEGGINGS}, {ModItems.WOLFRAM_BOOTS, Items.NETHERITE_BOOTS}};
        for (Item[] pair : pairs) {
            ArmorItem ours = (ArmorItem) pair[0];
            ArmorItem netherite = (ArmorItem) pair[1];
            helper.assertTrue(ours.getDefense() == netherite.getDefense() && ours.getToughness() == netherite.getToughness(), ours + " no protege igual");
            helper.assertTrue(new ItemStack(ours).getMaxDamage() == new ItemStack(netherite).getMaxDamage(), ours + " no dura igual");
            helper.assertTrue(new ItemStack(ours).has(DataComponents.FIRE_RESISTANT), ours + " arde");
        }
        ItemStack worn = new ItemStack(Items.NETHERITE_HELMET);
        worn.setDamageValue(100);
        SmithingRecipeInput input = new SmithingRecipeInput(new ItemStack(ModItems.WOLFRAM_TEMPLATE), worn, new ItemStack(ModItems.WOLFRAM_INGOT));
        ItemStack made = helper.getLevel().getRecipeManager().getRecipeFor(RecipeType.SMITHING, input, helper.getLevel()).orElseThrow().value().assemble(input, helper.getLevel().registryAccess());
        helper.assertTrue(made.is(ModItems.WOLFRAM_HELMET) && made.getDamageValue() == 100, "La mesa de herrería no lo mejora");
        helper.succeed();
    }

    private static void armorHeats(GameTestHelper helper) {
        ServerPlayer player = armored(helper);
        wearTicks(helper, player);
        player.igniteForSeconds(30);
        DamageSource lava = helper.getLevel().damageSources().lava();
        helper.assertFalse(player.hurt(lava, 4), "La lava le hace daño");
        helper.runAfterDelay(20, () -> helper.assertTrue(HotArmor.heat(player) > 0 && !HotArmor.isHot(player), "Se calienta demasiado rápido: " + HotArmor.heat(player)));
        helper.runAfterDelay(110, () -> {
            helper.assertTrue(HotArmor.heat(player) >= HotArmor.max() - 5, "No llega a tope: " + HotArmor.heat(player));
            player.clearFire();
        });
        helper.runAfterDelay(160, () -> {
            helper.assertTrue(HotArmor.heat(player) < HotArmor.max() - 30 && HotArmor.isHot(player), "No se enfría poco a poco: " + HotArmor.heat(player));
            finish(helper, player);
        });
    }

    private static void armorPiece(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        DamageSource fire = helper.getLevel().damageSources().inFire();
        helper.assertTrue(HotArmor.absorb(player, fire, 10) == 10, "Sin armadura también absorbe");
        player.setItemSlot(EquipmentSlot.FEET, new ItemStack(ModItems.WOLFRAM_BOOTS));
        helper.assertFalse(HotArmor.isFireproof(player), "Basta con las botas");
        helper.assertTrue(Math.abs(HotArmor.absorb(player, fire, 10) - 8) < 0.01, "Las botas no quitan una quinta parte");
        helper.assertTrue(HotArmor.absorb(player, helper.getLevel().damageSources().generic(), 10) == 10, "Absorbe otros daños");
        finish(helper, player);
    }

    private static void armorBurns(GameTestHelper helper) {
        ServerPlayer player = armored(helper);
        Mob attacker = mob(helper, EntityType.PIG, 3.5, 5.5);
        Mob victim = mob(helper, EntityType.PIG, 7.5, 5.5);
        HotArmor.afterHit(player, helper.getLevel().damageSources().mobAttack(attacker));
        helper.assertFalse(attacker.isOnFire(), "Quema estando fría");
        HotArmor.setHeat(player, HotArmor.max());
        HotArmor.afterHit(player, helper.getLevel().damageSources().mobAttack(attacker));
        helper.assertTrue(attacker.isOnFire(), "No quema a quien le pega");
        victim.hurt(helper.getLevel().damageSources().playerAttack(player), 1);
        helper.assertTrue(victim.isOnFire(), "Sus golpes no prenden");
        finish(helper, player);
    }

    private static void armorSteam(GameTestHelper helper) {
        ServerPlayer player = armored(helper);
        wearTicks(helper, player);
        Mob husk = mob(helper, EntityType.HUSK, 7.5, 5.5);
        Mob cow = mob(helper, EntityType.COW, 5.5, 7.5);
        double start = husk.getX();
        HotArmor.setHeat(player, HotArmor.max());
        for (int x = 4; x <= 6; x++) for (int z = 4; z <= 6; z++) if (x != 5 || z != 5) helper.setBlock(x, 2, z, Blocks.GLASS);
        helper.setBlock(5, 2, 5, Blocks.WATER);
        player.moveTo(helper.absoluteVec(new Vec3(5.5, 2, 5.5)));
        helper.onEachTick(player::baseTick);
        helper.runAfterDelay(12, () -> {
            helper.assertTrue(HotArmor.heat(player) == 0, "El agua no la enfría: " + HotArmor.heat(player));
            helper.assertTrue(husk.hasEffect(MobEffects.BLINDNESS), "No ciega");
            helper.assertTrue(husk.getX() - start > 0.5, "No empuja: " + (husk.getX() - start));
            helper.assertFalse(cow.hasEffect(MobEffects.BLINDNESS), "Alcanza a los animales");
            finish(helper, player);
        });
    }

    private static void armorFriends(GameTestHelper helper) {
        ServerPlayer player = armored(helper);
        ServerPlayer other = player(helper);
        Wolf wolf = helper.spawnWithNoFreeWill(EntityType.WOLF, new Vec3(3.5, 2, 5.5));
        helper.assertFalse(Rivals.isFighting(player, other), "Cuenta como enemigo a quien no ha peleado");
        wolf.setTarget(player);
        wolf.tame(player);
        helper.assertTrue(Rivals.isFriend(player, wolf) && !Rivals.isFighting(player, wolf), "No reconoce a su lobo");
        helper.assertTrue(Rivals.isFighting(player, helper.spawnWithNoFreeWill(EntityType.HUSK, new Vec3(7.5, 2, 5.5))), "No reconoce a un monstruo");
        other.setLastHurtMob(player);
        var team = helper.getLevel().getScoreboard().addPlayerTeam("e74_prueba");
        helper.getLevel().getScoreboard().addPlayerToTeam(player.getScoreboardName(), team);
        helper.getLevel().getScoreboard().addPlayerToTeam(other.getScoreboardName(), team);
        helper.assertFalse(Rivals.isFighting(player, other), "Ataca a su equipo");
        helper.getLevel().getScoreboard().removePlayerTeam(team);
        finish(helper, player, other);
    }

    private static ServerPlayer jetArmored(GameTestHelper helper) {
        ServerPlayer player = armored(helper);
        player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ModItems.WOLFRAM_JET_CHESTPLATE));
        return player;
    }

    private static void jetJoins(GameTestHelper helper) {
        Holder<Enchantment> protection = enchantment(helper, Enchantments.PROTECTION);
        Holder<Enchantment> unbreaking = enchantment(helper, Enchantments.UNBREAKING);
        Holder<Enchantment> reservoir = enchantment(helper, ModEnchantments.RESERVOIR);
        ItemStack chest = new ItemStack(ModItems.WOLFRAM_CHESTPLATE);
        chest.enchant(protection, 4);
        chest.setDamageValue(50);
        ItemStack pack = new ItemStack(ModItems.JETPACK);
        pack.enchant(reservoir, 2);
        pack.enchant(unbreaking, 3);
        pack.setDamageValue(7);
        CraftingInput input = CraftingInput.of(2, 1, List.of(chest, pack));
        var recipe = helper.getLevel().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, helper.getLevel()).orElseThrow().value();
        ItemStack joined = recipe.assemble(input, helper.getLevel().registryAccess());
        helper.assertTrue(joined.is(ModItems.WOLFRAM_JET_CHESTPLATE) && joined.getDamageValue() == 50, "No se enganchan");
        helper.assertTrue(joined.getEnchantments().getLevel(protection) == 4 && joined.getEnchantments().getLevel(reservoir) == 2, "Pierde encantamientos");
        joined.setDamageValue(80);
        CraftingInput back = CraftingInput.of(1, 1, List.of(joined));
        recipe = helper.getLevel().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, back, helper.getLevel()).orElseThrow().value();
        ItemStack chestBack = recipe.assemble(back, helper.getLevel().registryAccess());
        ItemStack packBack = recipe.getRemainingItems(back).get(0);
        helper.assertTrue(chestBack.is(ModItems.WOLFRAM_CHESTPLATE) && chestBack.getDamageValue() == 80, "No vuelve el peto");
        helper.assertTrue(chestBack.getEnchantments().getLevel(protection) == 4, "El peto pierde lo suyo");
        helper.assertTrue(chestBack.getEnchantments().getLevel(reservoir) == 0 && chestBack.getEnchantments().getLevel(unbreaking) == 0, "El peto se queda lo de la mochila");
        helper.assertTrue(ItemStack.isSameItemSameComponents(packBack, pack), "La mochila no vuelve igual");
        ServerPlayer player = jetArmored(helper);
        helper.assertTrue(JetpackItem.isWearing(player) && HotArmor.isFireproof(player), "No hace de mochila y de peto");
        finish(helper, player);
    }

    private static Holder<Enchantment> enchantment(GameTestHelper helper, ResourceKey<Enchantment> key) {
        return helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(key);
    }

    private static void jetBurns(GameTestHelper helper) {
        ServerPlayer player = jetArmored(helper);
        Mob husk = mob(helper, EntityType.HUSK, 5.5, 5.5);
        Mob cow = mob(helper, EntityType.COW, 6.5, 5.5);
        player.setOnGround(false);
        player.setPos(helper.absoluteVec(new Vec3(5.5, 7, 5.5)));
        JetpackItem.boost(player);
        helper.assertTrue(HotArmor.heat(player) > 0, "Los impulsos no calientan");
        helper.assertFalse(husk.isOnFire(), "Quema estando fría");
        JetpackItem.boost(player);
        JetpackItem.boost(player);
        helper.assertTrue(HotArmor.isHot(player), "Tres impulsos no la ponen al rojo: " + HotArmor.heat(player));
        HotArmor.boost(player);
        helper.assertTrue(husk.isOnFire(), "No quema a los de debajo");
        helper.assertFalse(cow.isOnFire(), "Quema a una vaca");
        finish(helper, player);
    }

    private static void dive(ServerPlayer player, double height) {
        Vec3 ground = player.position();
        player.setOnGround(false);
        player.setPos(ground.add(0, height, 0));
        JetpackItem.slam(player);
        player.setPos(ground);
    }

    private static void jetRing(GameTestHelper helper) {
        ServerPlayer player = jetArmored(helper);
        Mob husk = mob(helper, EntityType.HUSK, 9.5, 5.5);
        ItemStack worn = player.getItemBySlot(EquipmentSlot.CHEST);
        HotArmor.setHeat(player, HotArmor.max());
        helper.runAfterDelay(3, () -> {
            dive(player, 15);
            player.setOnGround(true);
            worn.getItem().inventoryTick(worn, helper.getLevel(), player, 38, false);
            helper.assertTrue(husk.isOnFire(), "El anillo no llega");
            finish(helper, player);
        });
    }

    private static void jetGeyser(GameTestHelper helper) {
        ServerPlayer player = jetArmored(helper);
        Mob husk = mob(helper, EntityType.HUSK, 8.5, 5.5);
        for (int x = 4; x <= 6; x++) for (int z = 4; z <= 6; z++) if (x != 5 || z != 5) helper.setBlock(x, 2, z, Blocks.GLASS);
        helper.setBlock(5, 2, 5, Blocks.WATER);
        ItemStack worn = player.getItemBySlot(EquipmentSlot.CHEST);
        HotArmor.setHeat(player, HotArmor.max());
        helper.runAfterDelay(5, () -> {
            dive(player, 15);
            player.baseTick();
            helper.assertTrue(player.isInWater(), "La prueba no lo moja");
            worn.getItem().inventoryTick(worn, helper.getLevel(), player, 38, false);
            helper.assertTrue(player.getDeltaMovement().y > 1, "No lo lanza: " + player.getDeltaMovement().y);
            helper.assertTrue(HotArmor.heat(player) == 0, "No gasta el calor");
            helper.assertTrue(husk.hasEffect(MobEffects.BLINDNESS), "No hay vapor");
            float health = player.getHealth();
            player.causeFallDamage(12, 1, helper.getLevel().damageSources().fall());
            helper.assertTrue(player.getHealth() == health, "Se hace daño al bajar del géiser");
            finish(helper, player);
        });
    }

    private static StickyMineEntity hiddenMine(GameTestHelper helper, ServerPlayer owner, int x, int z) {
        StickyMineEntity mine = mineOnFloor(helper, owner, x, z);
        mine.setHidden(true);
        return mine;
    }

    private static void hiddenMineSteps(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        player.moveTo(helper.absoluteVec(new Vec3(1.5, 40, 1.5)));
        StickyMineEntity mine = hiddenMine(helper, player, 5, 5);
        Mob walker = mob(helper, EntityType.HUSK, 5.5, 5.5);
        helper.runAfterDelay(40, () -> {
            helper.assertTrue(mine.isAlive(), "Estalla al pisarla");
            helper.assertTrue(walker.getHealth() == walker.getMaxHealth(), "Le ha hecho daño");
            helper.assertFalse(mine.isPickable(), "Se puede apuntar a ella");
            helper.assertTrue(MineManager.detonateAll(player) == 0 && !MineManager.detonateNext(player), "La orden normal la detona");
            helper.assertTrue(MineManager.detonateHidden(player) == 1, "Su orden no la detona");
        });
        helper.runAfterDelay(43, () -> {
            helper.assertTrue(mine.isRemoved(), "No estalla");
            helper.assertTrue(walker.getHealth() < walker.getMaxHealth(), "No hace daño");
            finish(helper, player);
        });
    }

    private static void hiddenMineIgnoredByDisc(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        player.moveTo(helper.absoluteVec(new Vec3(1.5, 40, 1.5)));
        StickyMineEntity mine = hiddenMine(helper, player, 5, 5);
        SawDiscEntity disc = disc(helper, player.getUUID(), 1.5, 2.5, 5.5, new Vec3(1, 0, 0));
        helper.runAfterDelay(30, () -> {
            helper.assertFalse(disc.isOrbiting(), "Un disco la descubre");
            helper.assertTrue(mine.isAlive(), "El disco la detona");
            disc.discard();
            finish(helper, player);
        });
    }

    private static void hiddenMinesUnlimited(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        player.moveTo(helper.absoluteVec(new Vec3(1.5, 40, 1.5)));
        List<StickyMineEntity> hidden = new ArrayList<>();
        for (int i = 0; i < 2000; i++) hidden.add(hiddenMine(helper, player, 1 + i % 9, 1 + i / 9 % 9));
        StickyMineEntity normal = mineOnFloor(helper, player, 9, 9);
        MineManager.makeRoom(player);
        helper.assertTrue(normal.isAlive() && hidden.stream().allMatch(StickyMineEntity::isAlive), "Las ocultas cuentan para el límite");
        helper.runAfterDelay(5, () -> {
            long start = System.nanoTime();
            helper.assertTrue(MineManager.detonateHidden(player) == 2000, "No están todas");
            Element74.LOG.info("Orden a 2000 minas: {} ms", (System.nanoTime() - start) / 1_000_000);
        });
        helper.runAfterDelay(20, () -> {
            helper.assertTrue(hidden.stream().allMatch(StickyMineEntity::isRemoved), "Quedan sin estallar");
            helper.assertTrue(normal.isAlive(), "Se lleva por delante la normal");
            normal.discard();
            finish(helper, player);
        });
    }

    private static void hiddenMineStays(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        StickyMineEntity mine = hiddenMine(helper, player, 5, 5);
        helper.runAfterDelay(2, () -> leave(helper, player));
        helper.runAfterDelay(45, () -> {
            helper.assertTrue(mine.isAlive() && mine.isAttached(), "Desaparece al irse su dueño");
            mine.discard();
            helper.succeed();
        });
    }

    private static void hangs(GameTestHelper helper) {
        wall(helper, 8);
        ServerPlayer player = boxer(helper, 2.5);
        Mob target = mob(helper, EntityType.HUSK, 4.5, 5.5);
        keepTicking(helper, player);
        helper.runAfterDelay(5, () -> {
            for (int i = 0; i < NailPins.NAILS; i++) NailPins.hit(target, false);
            GauntletItem.punch(player, 1);
        });
        helper.runAfterDelay(25, () -> {
            var hung = BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.HUNG);
            helper.assertTrue(target.hasEffect(hung), "No se queda colgado");
            double height = target.getY() - helper.absoluteVec(new Vec3(0, 2, 0)).y;
            helper.assertTrue(height > 0.1, "Está en el suelo, altura " + height);
            finish(helper, player);
        });
    }

    private static void detonationFlings(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        player.moveTo(helper.absoluteVec(new Vec3(1.5, 40, 1.5)));
        mineOnFloor(helper, player, 5, 5);
        SawDiscEntity disc = disc(helper, player.getUUID(), 2.5, 2.5, 5.5, new Vec3(1, 0, 0));
        helper.runAfterDelay(20, () -> {
            helper.assertTrue(disc.isOrbiting(), "No orbita");
            MineManager.detonateAll(player);
        });
        helper.runAfterDelay(20 + BLAST, () -> {
            helper.assertFalse(disc.isOrbiting(), "Sigue en órbita");
            helper.assertTrue(disc.isAlive() && (disc.isStuck() || disc.getDeltaMovement().length() > 1), "No sale despedido");
            finish(helper, player);
        });
    }

    // --- Arpón y napalm

    private static void floor(GameTestHelper helper) {
        for (int x = 1; x <= 9; x++) for (int z = 1; z <= 9; z++) helper.setBlock(x, 1, z, Blocks.STONE);
    }

    private static List<GasCloudEntity> clouds(GameTestHelper helper) {
        return helper.getLevel().getEntitiesOfClass(GasCloudEntity.class, new AABB(helper.absolutePos(new BlockPos(5, 3, 5))).inflate(7));
    }

    private static RocketEntity rocket(GameTestHelper helper, ServerPlayer player, Vec3 from, Vec3 direction) {
        RocketEntity rocket = new RocketEntity(ModEntities.ROCKET, helper.getLevel());
        rocket.shootFrom(player);
        rocket.setPos(helper.absoluteVec(from));
        rocket.launch(direction);
        helper.getLevel().addFreshEntity(rocket);
        return rocket;
    }

    private static int count(GameTestHelper helper, Block block) {
        int count = 0;
        BlockPos center = helper.absolutePos(new BlockPos(5, 4, 5));
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-7, -5, -7), center.offset(7, 6, 7))) if (helper.getLevel().getBlockState(pos).is(block)) count++;
        return count;
    }

    private static void returnHarpoon(GameTestHelper helper) {
        ServerPlayer player = boxer(helper, 2.5);
        LivingEntity shooter = dummy(helper, 8.5, 5.5);
        HarpoonEntity harpoon = new HarpoonEntity(ModEntities.HARPOON, helper.getLevel());
        harpoon.setOwner(shooter);
        harpoon.setPos(helper.absoluteVec(new Vec3(4.2, 3.5, 5.5)));
        harpoon.launch(new Vec3(-1, 0, 0));
        helper.getLevel().addFreshEntity(harpoon);
        helper.assertTrue(GauntletItem.hasParryTarget(player), "No avisa");
        helper.assertTrue(GauntletItem.parry(player), "No lo devuelve");
        helper.assertTrue(harpoon.isOwnedBy(player.getUUID()) && harpoon.getDeltaMovement().x > 1, "No vuelve: " + harpoon.getDeltaMovement());
        helper.runAfterDelay(8, () -> {
            float damage = shooter.getMaxHealth() - shooter.getHealth();
            helper.assertTrue(damage > Config.get().harpoonDamage, "A quien lo lanzó le hace " + damage);
            helper.getLevel().getEntitiesOfClass(GasCloudEntity.class, player.getBoundingBox().inflate(12)).forEach(GasCloudEntity::discard);
            finish(helper, player);
        });
    }

    private static void returnDisc(GameTestHelper helper) {
        ServerPlayer player = boxer(helper, 2.5);
        LivingEntity shooter = dummy(helper, 8.5, 5.5);
        SawDiscEntity disc = disc(helper, shooter.getUUID(), 4.2, 3.5, 5.5, new Vec3(-1, 0, 0));
        helper.assertTrue(GauntletItem.parry(player), "No la devuelve");
        helper.runAfterDelay(10, () -> {
            helper.assertTrue(disc.isOwnedBy(player.getUUID()) && disc.isHot(), "Sigue siendo del otro");
            helper.assertTrue(shooter.getHealth() < shooter.getMaxHealth(), "No le da");
            disc.discard();
            finish(helper, player);
        });
    }

    private static void fireHeatsDisc(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = distantPlayer(helper);
        helper.setBlock(5, 2, 5, Blocks.FIRE);
        SawDiscEntity disc = disc(helper, player.getUUID(), 2.5, 2.4, 5.5, new Vec3(1, 0, 0));
        helper.assertFalse(disc.isHot(), "Sale ya al rojo");
        helper.runAfterDelay(6, () -> {
            helper.assertTrue(disc.isHot(), "El fuego no la calienta");
            helper.assertTrue(disc.getDeltaMovement().length() > SawDiscEntity.SPEED * 1.5, "No acelera");
            disc.discard();
            helper.setBlock(5, 2, 5, Blocks.AIR);
            finish(helper, player);
        });
    }

    private static void hotDiscGas(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = distantPlayer(helper);
        GasCloudEntity.release(helper.getLevel(), helper.absoluteVec(new Vec3(6.5, 2.5, 5.5)), player);
        GasCloudEntity[] cloud = new GasCloudEntity[1];
        SawDiscEntity[] cold = new SawDiscEntity[1];
        helper.runAfterDelay(15, () -> {
            cloud[0] = helper.getLevel().getEntitiesOfClass(GasCloudEntity.class, new AABB(helper.absolutePos(new BlockPos(6, 2, 5))).inflate(3)).get(0);
            cold[0] = disc(helper, player.getUUID(), 2.5, 2.5, 5.5, new Vec3(1, 0, 0));
        });
        helper.runAfterDelay(20, () -> {
            helper.assertFalse(cloud[0].isBurning(), "Prende con una fría");
            cold[0].discard();
            helper.setBlock(3, 4, 5, Blocks.STONE);
            helper.setBlock(3, 5, 5, Blocks.FIRE);
            disc(helper, player.getUUID(), 3.5, 6.5, 5.5, new Vec3(0.35, -1, 0));
        });
        helper.runAfterDelay(26, () -> {
            helper.assertTrue(cloud[0].isRemoved() || cloud[0].isBurning(), "No prende con una al rojo");
            helper.getLevel().getEntities(ModEntities.SAW_DISC, d -> d.isOwnedBy(player.getUUID())).forEach(SawDiscEntity::discard);
            helper.setBlock(3, 5, 5, Blocks.AIR);
            helper.setBlock(3, 4, 5, Blocks.AIR);
            finish(helper, player);
        });
    }

    private static void driveHarpoon(GameTestHelper helper) {
        floor(helper);
        wall(helper, 7);
        ServerPlayer player = boxer(helper, 3.5);
        Mob target = mob(helper, EntityType.HUSK, 5.5, 5.5);
        HarpoonEntity harpoon = new HarpoonEntity(ModEntities.HARPOON, helper.getLevel());
        harpoon.shootFrom(player, true);
        helper.getLevel().addFreshEntity(harpoon);
        float[] health = new float[1];
        helper.runAfterDelay(15, () -> {
            helper.assertTrue(HarpoonEntity.holding(target) == harpoon, "No lo tiene clavado");
            target.heal(20);
            target.clearFire();
            health[0] = target.getHealth();
            helper.assertTrue(harpoon.drive(1), "No entra");
            float hurt = health[0] - target.getHealth();
            helper.assertTrue(hurt > Config.get().harpoonWallDamage * 0.8, "Hundirlo hace " + hurt);
            target.heal(20);
            helper.assertTrue(harpoon.drive(1) && harpoon.drive(0) && !harpoon.drive(1), "Entra sin fin");
            helper.getLevel().getEntitiesOfClass(GasCloudEntity.class, player.getBoundingBox().inflate(12)).forEach(GasCloudEntity::discard);
            harpoon.discard();
            finish(helper, player);
        });
    }

    private static void harpoonWall(GameTestHelper helper) {
        floor(helper);
        wall(helper, 9);
        ServerPlayer player = boxer(helper, 1.5);
        Mob target = mob(helper, EntityType.HUSK, 4.5, 5.5);
        HarpoonEntity harpoon = new HarpoonEntity(ModEntities.HARPOON, helper.getLevel());
        harpoon.shootFrom(player, true);
        helper.getLevel().addFreshEntity(harpoon);
        helper.runAfterDelay(20, () -> {
            double x = target.getX() - helper.absoluteVec(Vec3.ZERO).x;
            helper.assertTrue(x > 7.8, "No lo lleva hasta la pared: " + x);
            helper.assertTrue(harpoon.isStuck(), "El arpón no se clava");
            helper.assertTrue(target.hasEffect(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.HUNG)), "No queda colgado");
            helper.assertTrue(clouds(helper).size() == 1, "Nubes: " + clouds(helper).size());
            harpoon.playerTouch(player);
            helper.assertTrue(player.getInventory().countItem(ModItems.HARPOON) == 1, "No se recupera");
            clouds(helper).forEach(GasCloudEntity::discard);
            finish(helper, player);
        });
    }

    private static void gasHoles(GameTestHelper helper) {
        for (int x = 0; x <= 10; x++) for (int z = 0; z <= 10; z++) for (int y = 1; y <= 3; y++) if (x != 5 || z != 5 || y == 1) helper.setBlock(x, y, z, Blocks.STONE);
        GasCloudEntity.release(helper.getLevel(), helper.absoluteVec(new Vec3(6.5, 4.5, 5.5)), null);
        helper.runAfterDelay(30, () -> {
            GasCloudEntity cloud = clouds(helper).get(0);
            helper.assertTrue(cloud.cells().contains(helper.absolutePos(new BlockPos(5, 2, 5))), "No baja al agujero");
            helper.assertTrue(cloud.cells().size() <= Config.get().gasCloudBlocks, "Se pasa de tamaño");
            for (BlockPos cell : cloud.cells()) helper.assertTrue(helper.getLevel().getBlockState(cell).isAir(), "Atraviesa la piedra");
            cloud.discard();
            helper.succeed();
        });
    }

    private static void gasConfuses(GameTestHelper helper) {
        floor(helper);
        Mob first = mob(helper, EntityType.HUSK, 4.5, 5.5);
        Mob second = mob(helper, EntityType.HUSK, 6.5, 5.5);
        GasCloudEntity.release(helper.getLevel(), helper.absoluteVec(new Vec3(5.5, 2.5, 5.5)), null);
        helper.runAfterDelay(30, () -> {
            helper.assertTrue(first.getTarget() == second && second.getTarget() == first, "No se atacan: " + first.getTarget() + " " + second.getTarget());
            helper.assertTrue(first.getHealth() < first.getMaxHealth(), "El gas no hace daño");
            clouds(helper).forEach(GasCloudEntity::discard);
            helper.succeed();
        });
    }

    private static void gasExplodes(GameTestHelper helper) {
        floor(helper);
        LivingEntity target = dummy(helper, 5.5, 5.5);
        GasCloudEntity.release(helper.getLevel(), helper.absoluteVec(new Vec3(3.5, 2.5, 5.5)), null);
        helper.runAfterDelay(20, () -> {
            helper.assertTrue(target.getMaxHealth() - target.getHealth() < 5, "Explota solo");
            NapalmFireBlock.place(helper.getLevel(), helper.absolutePos(new BlockPos(3, 2, 5)), Direction.DOWN, ModBlocks.NAPALM_FIRE);
        });
        helper.runAfterDelay(40, () -> {
            helper.assertTrue(target.getMaxHealth() - target.getHealth() >= 10, "No explota");
            helper.assertTrue(clouds(helper).isEmpty(), "La nube sigue ahí");
            helper.assertBlockPresent(Blocks.STONE, new BlockPos(5, 1, 5));
            helper.succeed();
        });
    }

    private static void gasShield(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper);
        ShieldEntity shield = new ShieldEntity(ModEntities.SHIELD, helper.getLevel());
        shield.deploy(player, helper.absoluteVec(new Vec3(3.5, 2, 5.5)), false);
        helper.getLevel().addFreshEntity(shield);
        GasCloudEntity.release(helper.getLevel(), helper.absoluteVec(new Vec3(9.5, 2.5, 5.5)), null);
        helper.runAfterDelay(25, () -> {
            for (BlockPos cell : clouds(helper).get(0).cells()) helper.assertTrue(!shield.contains(cell.getCenter()), "El gas entra en la bola");
            shield.discard();
            clouds(helper).forEach(GasCloudEntity::discard);
            finish(helper, player);
        });
    }

    private static void napalmBlocks(GameTestHelper helper) {
        for (int x = 1; x <= 9; x++) for (int z = 1; z <= 9; z++) helper.setBlock(x, 1, z, Blocks.OAK_PLANKS);
        for (int y = 2; y <= 4; y++) for (int z = 1; z <= 9; z++) helper.setBlock(9, y, z, Blocks.OAK_PLANKS);
        int wood = count(helper, Blocks.OAK_PLANKS);
        ServerPlayer player = player(helper);
        player.moveTo(helper.absoluteVec(new Vec3(1.5, 30, 1.5)));
        rocket(helper, player, new Vec3(3.5, 3, 5.5), new Vec3(1, -0.1, 0));
        helper.runAfterDelay(40, () -> helper.assertTrue(count(helper, ModBlocks.NAPALM_FIRE) >= 5, "Poco fuego: " + count(helper, ModBlocks.NAPALM_FIRE)));
        helper.runAfterDelay(150, () -> {
            helper.assertTrue(count(helper, Blocks.OAK_PLANKS) == wood, "Ha quemado madera");
            helper.assertTrue(count(helper, Blocks.FIRE) == 0, "Se ha propagado");
            BlockPos at = new BlockPos(5, 2, 5);
            helper.setBlock(at, ModBlocks.NAPALM_FIRE);
            helper.getLevel().getBlockState(helper.absolutePos(at)).tick(helper.getLevel(), helper.absolutePos(at), helper.getLevel().random);
            helper.assertBlockNotPresent(ModBlocks.NAPALM_FIRE, at);
            finish(helper, player);
        });
    }

    private static void napalmTrail(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper);
        player.moveTo(helper.absoluteVec(new Vec3(1.5, 30, 1.5)));
        LivingEntity target = dummy(helper, 5.5, 5.5);
        rocket(helper, player, new Vec3(2.5, 3, 5.5), new Vec3(1, 0, 0));
        helper.runAfterDelay(15, () -> {
            helper.assertTrue(target.isOnFire(), "No arde");
            helper.assertTrue(target.hasEffect(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.NAPALM)), "No se le pega");
            helper.assertBlockPresent(ModBlocks.NAPALM_FIRE, new BlockPos(5, 2, 5));
            finish(helper, player);
        });
    }

    private static void disposable(GameTestHelper helper) {
        ServerPlayer player = boxer(helper, 2.5);
        player.setGameMode(GameType.SURVIVAL);
        player.setXRot(-80);
        ItemStack stack = new ItemStack(ModItems.NAPALM_LAUNCHER, 2);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        player.startUsingItem(InteractionHand.MAIN_HAND);
        stack.getItem().releaseUsing(stack, helper.getLevel(), player, 72000 - 4);
        helper.assertTrue(player.getMainHandItem().is(ModItems.NAPALM_LAUNCHER), "Dispara sin desplegar");
        stack.getItem().releaseUsing(stack, helper.getLevel(), player, 72000 - 20);
        helper.assertTrue(player.getMainHandItem().is(ModItems.NAPALM_LAUNCHER) && player.getMainHandItem().getCount() == 1, "No gasta uno: " + player.getMainHandItem());
        stack.getItem().releaseUsing(stack, helper.getLevel(), player, 72000 - 20);
        helper.assertTrue(player.getMainHandItem().isEmpty(), "No se rompe: " + player.getMainHandItem());
        List<RocketEntity> rockets = helper.getLevel().getEntitiesOfClass(RocketEntity.class, player.getBoundingBox().inflate(4));
        helper.assertTrue(rockets.size() == 2, "Cohetes: " + rockets.size());
        rockets.forEach(RocketEntity::discard);
        finish(helper, player);
    }
}
