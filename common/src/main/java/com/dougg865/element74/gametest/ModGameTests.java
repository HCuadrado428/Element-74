package com.dougg865.element74.gametest;

import com.dougg865.element74.Config;
import com.dougg865.element74.Element74;
import com.dougg865.element74.entity.MineManager;
import com.dougg865.element74.entity.SawDiscEntity;
import com.dougg865.element74.entity.StickyMineEntity;
import com.dougg865.element74.registry.ModBlocks;
import com.dougg865.element74.registry.ModEntities;
import com.dougg865.element74.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestFunction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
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
    private static final String[] RECIPES = {"wolfram_ingot_from_smelting", "wolfram_ingot_from_blasting", "wolfram_ingot_from_block",
            "wolfram_ingot_from_nuggets", "wolfram_block", "wolfram_nugget", "wolfram_plate", "wolfram_gear", "energy_core",
            "saw_blade", "saw_launcher", "sticky_mine"};

    @GameTestGenerator
    public Collection<TestFunction> tests() {
        return all();
    }

    public static Collection<TestFunction> all() {
        List<TestFunction> tests = new ArrayList<>();
        add(tests, "recipes_load", ModGameTests::recipesLoad);
        add(tests, "ore_drops_raw", ModGameTests::oreDropsRaw);
        add(tests, "ore_feature_loads", ModGameTests::oreFeatureLoads);
        add(tests, "disc_bounces", ModGameTests::discBounces);
        add(tests, "disc_corner", ModGameTests::discCorner);
        add(tests, "disc_pierces", ModGameTests::discPierces);
        add(tests, "disc_sticks_after_last_bounce", ModGameTests::discSticks);
        add(tests, "disc_creative_gives_nothing", ModGameTests::discCreative);
        add(tests, "mine_sticks_to_wall", ModGameTests::mineSticksToWall);
        add(tests, "mine_explosion_keeps_blocks", ModGameTests::mineExplosion);
        add(tests, "mine_falls_when_host_dies", ModGameTests::mineHostDies);
        add(tests, "mine_drops_when_owner_leaves", ModGameTests::mineOwnerLeaves);
        add(tests, "fourth_mine_drops_oldest", ModGameTests::fourthMine);
        add(tests, "disc_orbits_own_mine", ModGameTests::discOrbits);
        add(tests, "disc_ignores_other_mine", ModGameTests::discIgnoresOther);
        add(tests, "orbit_stays_out_of_wall", ModGameTests::orbitNearWall);
        add(tests, "mine_does_not_attract_through_wall", ModGameTests::attractThroughWall);
        add(tests, "detonation_flings_discs", ModGameTests::detonationFlings);
        return tests;
    }

    private static void add(List<TestFunction> tests, String name, Consumer<GameTestHelper> test) {
        tests.add(new TestFunction("defaultBatch", Element74.MOD_ID + "." + name, Element74.MOD_ID + ":empty", Rotation.NONE, 200, 0L, true, test));
    }

    // --- Material

    private static void recipesLoad(GameTestHelper helper) {
        for (String name : RECIPES) {
            helper.assertTrue(helper.getLevel().getRecipeManager().byKey(Element74.id(name)).isPresent(), "Falta la receta " + name);
            helper.assertTrue(helper.getLevel().getServer().getAdvancements().get(Element74.id("recipes/" + name)) != null, "No se desbloquea " + name);
        }
        helper.succeed();
    }

    private static void oreDropsRaw(GameTestHelper helper) {
        var ore = ModBlocks.DEEPSLATE_WOLFRAM_ORE.defaultBlockState();
        var pos = helper.absolutePos(new BlockPos(1, 1, 1));
        var drops = Block.getDrops(ore, helper.getLevel(), pos, null, null, new ItemStack(Items.DIAMOND_PICKAXE));
        helper.assertTrue(drops.size() == 1 && drops.get(0).is(ModItems.RAW_WOLFRAM), "La mena suelta " + drops);
        helper.assertTrue(new ItemStack(Items.DIAMOND_PICKAXE).isCorrectToolForDrops(ore), "El pico de diamante no vale");
        helper.assertFalse(new ItemStack(Items.IRON_PICKAXE).isCorrectToolForDrops(ore), "El pico de hierro vale y no debería");
        helper.succeed();
    }

    private static void oreFeatureLoads(GameTestHelper helper) {
        var key = ResourceKey.create(Registries.PLACED_FEATURE, Element74.id("wolfram_ore"));
        var feature = helper.getLevel().registryAccess().registryOrThrow(Registries.PLACED_FEATURE).getHolder(key);
        helper.assertTrue(feature.isPresent(), "Falta la generación de la mena");
        var biome = helper.getLevel().getServer().overworld().registryAccess().registryOrThrow(Registries.BIOME)
                .getOrThrow(net.minecraft.world.level.biome.Biomes.PLAINS);
        boolean found = biome.getGenerationSettings().features().stream().anyMatch(set -> set.contains(feature.get()));
        helper.assertTrue(found, "La mena no está en los biomas");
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

    private static void fourthMine(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        StickyMineEntity first = mineOnFloor(helper, player, 2, 2);
        helper.runAfterDelay(3, () -> {
            mineOnFloor(helper, player, 4, 2);
            mineOnFloor(helper, player, 6, 2);
        });
        helper.runAfterDelay(6, () -> {
            MineManager.makeRoom(player);
            helper.assertTrue(first.isRemoved(), "La más antigua sigue activa");
            helper.assertTrue(MineManager.minesOf(player).size() == 2, "Quedan " + MineManager.minesOf(player).size());
            finish(helper, player);
        });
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
        helper.runAfterDelay(130, () -> {
            helper.assertTrue(disc.isRemoved(), "Sigue orbitando");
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

    private static void detonationFlings(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        player.moveTo(helper.absoluteVec(new Vec3(1.5, 40, 1.5)));
        mineOnFloor(helper, player, 5, 5);
        SawDiscEntity disc = disc(helper, player.getUUID(), 2.5, 2.5, 5.5, new Vec3(1, 0, 0));
        helper.runAfterDelay(20, () -> {
            helper.assertTrue(disc.isOrbiting(), "No orbita");
            MineManager.detonateAll(player);
            helper.assertFalse(disc.isOrbiting(), "Sigue en órbita");
            helper.assertTrue(disc.isAlive() && disc.getDeltaMovement().length() > 1, "No sale despedido");
            finish(helper, player);
        });
    }
}
