package com.dougg865.element74.devtools;

import net.minecraft.client.KeyMapping;
import com.dougg865.element74.network.ShotPayload;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.network.protocol.game.ClientboundSetEquipmentPacket;
import com.mojang.datafixers.util.Pair;
import java.util.UUID;
import com.dougg865.element74.combat.HotArmor;
import com.dougg865.element74.item.JetpackItem;
import com.dougg865.element74.network.FistPayload;
import com.dougg865.element74.registry.ModItems;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.EquipmentSlot;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.Connection;
import com.mojang.authlib.GameProfile;
import com.dougg865.element74.entity.ShieldEntity;
import com.dougg865.element74.Config;
import com.dougg865.element74.Element74;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.CreativeModeTab;
import com.dougg865.element74.client.ClientHooks;
import com.dougg865.element74.client.GauntletArm;
import com.dougg865.element74.client.GauntletLayer;
import com.dougg865.element74.client.Hums;
import com.dougg865.element74.entity.MineManager;
import com.dougg865.element74.entity.NailEntity;
import com.dougg865.element74.entity.SawDiscEntity;
import com.dougg865.element74.entity.StickyMineEntity;
import com.dougg865.element74.entity.TokenEntity;
import com.dougg865.element74.client.ConfigScreen;
import com.dougg865.element74.registry.ModEntities;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/** Crea un mundo plano, prepara escenas y guarda una captura de cada una. */
public class ScreenshotBot {
    /** Cada cargador reparte las pestañas a su manera. */
    public interface TabOpener {
        void open(CreativeModeInventoryScreen screen, CreativeModeTab tab);
    }

    private record Step(int delay, Runnable action) {}

    private final Minecraft mc = Minecraft.getInstance();
    private final List<Step> steps = new ArrayList<>();
    private boolean creating;
    private int index, waited;

    private final TabOpener tabs;
    private ServerPlayer friend;

    public ScreenshotBot(TabOpener tabs) {
        this.tabs = tabs;
        script();
    }

    public void tick() {
        if (mc.level == null || mc.player == null) {
            if (!creating && mc.getOverlay() == null && mc.screen != null && ++waited > 40) {
                creating = true;
                waited = 0;
                mc.createWorldOpenFlows().createFreshLevel("capturas",
                        new LevelSettings("capturas", GameType.CREATIVE, false, Difficulty.PEACEFUL, true, new GameRules(), WorldDataConfiguration.DEFAULT),
                        new WorldOptions(74, false, false),
                        access -> access.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT).value().createWorldDimensions(),
                        new TitleScreen());
            }
            return;
        }
        if (index >= steps.size()) {
            mc.stop();
            return;
        }
        if (++waited < steps.get(index).delay()) return;
        waited = 0;
        steps.get(index++).action().run();
    }

    private void script() {
        step(80, () -> {
            command("gamerule sendCommandFeedback false");
            command("time set 4000");
            command("gamerule doDaylightCycle false");
            command("gamerule doMobSpawning false");
            command("fill -12 -61 -12 12 -61 12 minecraft:smooth_stone");
            command("fill -6 -60 7 6 -55 7 minecraft:stone_bricks");
            command("tp @p 0.5 -60 0.5 0 10");
            command("item replace entity @p weapon.mainhand with element74:saw_launcher");
        });
        shot(40, "01_primera_persona");
        step(2, () -> {
            mc.gui.getChat().clearMessages(false);
            mc.options.fov().set(40);
            camera(CameraType.THIRD_PERSON_FRONT);
        });
        shot(20, "02_tercera_delante");
        step(2, () -> camera(CameraType.THIRD_PERSON_BACK));
        step(2, () -> command("tp @p 0.5 -60 0.5 0 0"));
        // Cuerpo mirando al frente y cabeza girada: se ve el arma de perfil.
        step(10, () -> {
            camera(CameraType.THIRD_PERSON_FRONT);
            mc.player.setYRot(45);
            mc.player.yBodyRot = 0;
        });
        shot(3, "03_tercera_lado");
        step(2, () -> {
            mc.options.fov().set(70);
            camera(CameraType.FIRST_PERSON);
            command("tp @p 0.5 -60 0.5 0 10");
            command("item replace entity @p weapon.mainhand with element74:sticky_mine");
        });
        shot(20, "04_mina_en_mano");
        step(2, () -> {
            command("item replace entity @p weapon.mainhand with minecraft:air");
            command("tp @p 0.5 -58 -3.5 0 20");
            server((level, player) -> {
                orbit(level, player, new Vec3(-2.5, -60, 5.8), Direction.UP, new BlockPos(-3, -61, 5));
                orbit(level, player, new Vec3(3.5, -57.5, 7), Direction.NORTH, new BlockPos(3, -58, 7));
            });
        });
        shot(30, "05_orbita");
        // Misma escena en tres sitios: delante, detrás y vista desde arriba.
        String[][] places = {{"delante", "4", "0.5 -57 -6 0 22"}, {"detras", "-14", "0.5 -57 -24 0 22"}, {"arriba", "4", "0.5 -50 8.5 0 89"}};
        for (String[] place : places) {
            int z = Integer.parseInt(place[1]);
            step(2, () -> {
                command("kill @e[type=!player]");
                camera(CameraType.FIRST_PERSON);
                command("tp @p " + place[2]);
                server((level, player) -> {
                    orbit(level, player, new Vec3(-4.5, -60, z + 0.5), Direction.UP, new BlockPos(-5, -61, z));
                    orbit(level, player, new Vec3(5.5, -60, z + 2.5), Direction.UP, new BlockPos(5, -61, z + 2));
                    orbit(level, player, new Vec3(0.5, -60, z + 8.5), Direction.UP, new BlockPos(0, -61, z + 8));
                });
            });
            step(40, () -> {});
            shot(1, "05b_ruta_" + place[0]);
        }
        // Dos minas juntas: ¿la sierra va igual en el servidor que en pantalla?
        step(2, () -> {
            command("kill @e[type=!player]");
            command("tp @p 0.5 -60 -3 0 30");
            server((level, player) -> {
                orbit(level, player, new Vec3(-2.5, -60, 4.5), Direction.UP, new BlockPos(-3, -61, 4));
                orbit(level, player, new Vec3(3.5, -60, 4.5), Direction.UP, new BlockPos(3, -61, 4));
            });
        });
        for (int t = 0; t < 60; t++) {
            step(1, () -> {});
            if (t % 20 == 19) shot(0, "05c_dos_minas_" + t);
        }
        // Muy juntas, y una en el suelo con otra en la pared al lado.
        step(2, () -> {
            command("kill @e[type=!player]");
            command("fill -1 -60 8 3 -57 8 stone_bricks");
            server((level, player) -> {
                orbit(level, player, new Vec3(-0.5, -60, 4.5), Direction.UP, new BlockPos(-1, -61, 4));
                orbit(level, player, new Vec3(1.5, -60, 4.5), Direction.UP, new BlockPos(1, -61, 4));
                orbit(level, player, new Vec3(1.5, -58.5, 7.9), Direction.NORTH, new BlockPos(1, -59, 8));
            });
        });
        for (int t = 0; t < 60; t++) {
            step(1, () -> {});
            if (t % 15 == 14) shot(0, "05d_juntas_" + t);
        }
        step(90, () -> {
            command("kill @e[type=!player]");
            command("tp @p 0.5 -60 0.5 0 10");
            command("item replace entity @p weapon.mainhand with element74:nail_gun");
        });
        shot(20, "07_clavos_primera");
        step(2, () -> thirdPerson());
        shot(20, "08_clavos_tercera");
        step(2, () -> {
            firstPerson();
            command("item replace entity @p weapon.mainhand with element74:hydraulic_gauntlet");
        });
        shot(20, "09_guantelete_primera");
        step(2, () -> mc.options.keyUse.setDown(true));
        shot(30, "10_guantelete_cargando");
        step(2, () -> thirdPerson());
        shot(10, "11_guantelete_tercera");
        step(2, () -> mc.options.keyUse.setDown(false));
        shot(3, "50_golpe_mano");
        step(20, () -> {
            command("item replace entity @p hotbar.5 with element74:hydraulic_gauntlet");
            command("item replace entity @p weapon.mainhand with element74:nail_gun");
        });
        step(25, () -> ClientHooks.PUNCH.setDown(true));
        shot(25, "51_tecla_cargando");
        step(1, () -> ClientHooks.PUNCH.setDown(false));
        shot(3, "52_tecla_golpe");
        // Guantelete en el inventario y un tótem en la mano libre: se ve puesto, con el tótem en pequeño.
        step(20, () -> command("item replace entity @p weapon.offhand with minecraft:totem_of_undying"));
        step(2, () -> {
            thirdPerson();
            mc.options.fov().set(20);
        });
        float[][] third = {{0.45F, 0, 0}, {0.6F, 0, -0.12F}, {0.6F, 0.1F, -0.2F}, {0.8F, 0, -0.25F}};
        for (int i = 0; i < third.length; i++) {
            float[] v = third[i];
            step(2, () -> {
                GauntletLayer.mini = v[0];
                GauntletLayer.miniUp = v[1];
                GauntletLayer.miniForward = v[2];
            });
            shot(4, "58_puesto_" + i);
        }
        step(2, () -> camera(CameraType.THIRD_PERSON_BACK));
        shot(5, "58b_puesto_detras");
        step(2, () -> {
            firstPerson();
            ClientHooks.PUNCH.setDown(true);
        });
        float[][] first = {{0.6F, -0.05F, -0.25F}, {0.9F, 0.3F, -0.3F}, {0.9F, 0.1F, -0.65F}, {1.2F, 0.35F, -0.45F}};
        for (int i = 0; i < first.length; i++) {
            float[] v = first[i];
            step(2, () -> {
                GauntletArm.heldScale = v[0];
                GauntletArm.heldUp = v[1];
                GauntletArm.heldForward = v[2];
            });
            shot(i == 0 ? 25 : 4, "59_tecla_" + i);
        }
        step(1, () -> ClientHooks.PUNCH.setDown(false));
        shot(3, "59b_golpe_totem");
        step(20, () -> command("item replace entity @p weapon.offhand with minecraft:air"));
        step(20, () -> {
            command("item replace entity @p hotbar.5 with minecraft:air");
            firstPerson();
            command("item replace entity @p weapon.mainhand with element74:shield_emitter");
            command("tp @p 0.5 -60 -5.5 0 -30");
        });
        step(10, () -> mc.options.keyUse.setDown(true));
        step(2, () -> mc.options.keyUse.setDown(false));
        shot(25, "53_escudo_aire");
        step(2, () -> {
            command("kill @e[type=element74:shield]");
            command("tp @p 0.5 -60 0.5 0 10");
            firstPerson();
            command("item replace entity @p weapon.mainhand with minecraft:air");
            server((level, player) -> {
                for (int i = 0; i < 4; i++) {
                    TokenEntity token = new TokenEntity(ModEntities.TOKEN, level);
                    token.setOwner(player);
                    token.setPos(-1 + i * 0.7, -58.6, 3);
                    token.setDeltaMovement(0, 0.2, 0);
                    level.addFreshEntity(token);
                    NailEntity nail = new NailEntity(ModEntities.NAIL, level);
                    nail.setPos(1.2 + i * 0.4, -58.5, 4);
                    nail.launch(new Vec3(0.1 * i, 0, 1));
                    level.addFreshEntity(nail);
                }
            });
        });
        shot(6, "12_fichas_y_clavos");
        step(20, () -> {
            command("kill @e[type=!player]");
            command("tp @p 0.5 -60 -3.5 0 0");
            command("item replace entity @p weapon.mainhand with element74:nail_gun");
            command("summon minecraft:husk 4.5 -60 4.5 {NoAI:1b,Silent:1b}");
        });
        step(30, () -> KeyMapping.click(mc.options.keyAttack.getDefaultKey()));
        shot(5, "12b_moneda_0");
        shot(5, "12b_moneda_1");
        step(3, () -> mc.options.keyUse.setDown(true));
        shot(1, "12b_moneda_2");
        shot(1, "12b_moneda_3");
        shot(1, "12b_moneda_4");
        step(1, () -> mc.options.keyUse.setDown(false));
        step(5, () -> {
            command("kill @e[type=!player]");
            command("item replace entity @p weapon.mainhand with minecraft:air");
        });
        step(40, () -> {
            command("kill @e[type=!player]");
            command("item replace entity @p weapon.mainhand with element74:hydraulic_gauntlet");
            server((level, player) -> {
                StickyMineEntity mine = new StickyMineEntity(ModEntities.STICKY_MINE, level);
                mine.setOwner(player);
                mine.attachTo(new BlockHitResult(new Vec3(0.5, -60, 3), Direction.UP, new BlockPos(0, -61, 3), false));
                level.addFreshEntity(mine);
            });
        });
        step(15, () -> server((level, player) -> MineManager.detonateAll(player)));
        shot(8, "13_mina_saltando");
        step(20, () -> {
            command("item replace entity @p weapon.mainhand with element74:saw_launcher");
            command("item replace entity @p inventory.10 with element74:hydraulic_gauntlet");
        });
        step(20, () -> ClientHooks.PUNCH.setDown(true));
        shot(25, "14_tecla_cargando");
        step(2, () -> ClientHooks.PUNCH.setDown(false));
        shot(3, "15_tecla_golpe");
        step(20, () -> mc.options.keyAttack.setDown(true));
        shot(100, "17_sierra_girando");
        step(2, () -> mc.options.keyAttack.setDown(false));
        step(10, () -> {
            command("tp @p 0.5 -60 -9.5 0 5");
            command("item replace entity @p weapon.mainhand with element74:shield_emitter");
            server((level, player) -> {
                ShieldEntity shield = new ShieldEntity(ModEntities.SHIELD, level);
                shield.deploy(player, new Vec3(0.5, -60, 0.5), false);
                level.addFreshEntity(shield);
            });
        });
        shot(25, "18_escudo_fuera");
        step(2, () -> command("tp @p 0.5 -60 -0.5 0 0"));
        shot(15, "19_escudo_dentro");
        step(10, () -> {
            command("kill @e[type=!player]");
            command("item replace entity @p weapon.mainhand with minecraft:air");
            command("item replace entity @p armor.chest with element74:jetpack");
            command("tp @p 0.5 -60 0.5 180 0");
        });
        step(10, () -> {
            mc.options.fov().set(40);
            camera(CameraType.THIRD_PERSON_BACK);
        });
        shot(15, "20_mochila");
        step(2, this::firstPerson);
        step(2, () -> {
            command("kill @e[type=!player]");
            command("tp @p 0.5 -60 -9.5 0 5");
            server((level, player) -> {
                ShieldEntity shield = new ShieldEntity(ModEntities.SHIELD, level);
                shield.deploy(player, new Vec3(0.5, -60, 0.5), false);
                level.addFreshEntity(shield);
                for (int i = 0; i < 4; i++) {
                    SawDiscEntity disc = new SawDiscEntity(ModEntities.SAW_DISC, level);
                    disc.setOwner(player);
                    disc.setPos(-2 + i * 1.3, -58.8 + i * 0.5, -5);
                    disc.launch(new Vec3(0.2 * i, 0, 1));
                    level.addFreshEntity(disc);
                }
            });
        });
        shot(30, "23_discos_atrapados");
        step(2, () -> {
            command("kill @e[type=!player]");
            command("clear @p");
            command("gamemode survival @p");
            command("tp @p 0.5 -60 0.5 0 5");
            command("item replace entity @p weapon.mainhand with element74:saw_launcher");
            command("item replace entity @p inventory.3 with element74:saw_blade 12");
            command("item replace entity @p inventory.4 with element74:hydraulic_gauntlet");
            command("fill 2 -60 4 4 -58 4 minecraft:oak_planks");
            server((level, player) -> {
                for (int i = 0; i < 2; i++) {
                    SawDiscEntity disc = new SawDiscEntity(ModEntities.SAW_DISC, level);
                    disc.setOwner(player);
                    disc.setBouncesLeft(0);
                    disc.setPos(3 - i * 5, -58.8, 5.5);
                    disc.launch(new Vec3(0, 0, 1));
                    level.addFreshEntity(disc);
                }
            });
        });
        shot(25, "24_contorno_y_municion");
        step(2, () -> {
            command("item replace entity @p armor.chest with element74:jetpack");
            command("effect give @p minecraft:slow_falling 30 0 true");
            command("tp @p 0.5 -52 0.5 0 20");
        });
        shot(14, "25_impulsos");
        step(2, () -> {
            command("tp @p 0.5 -60 0.5 0 0");
            command("effect clear @p");
            command("item replace entity @p weapon.mainhand with element74:nail_gun");
            server((level, player) -> {
                SawDiscEntity disc = new SawDiscEntity(ModEntities.SAW_DISC, level);
                disc.setOwner(player);
                disc.setPos(0.5, -58.4, 6);
                disc.setDeltaMovement(0, 0, -0.2);
                level.addFreshEntity(disc);
            });
        });
        shot(14, "26_aviso_devolver");
        step(2, () -> {
            command("kill @e[type=!player]");
            command("item replace entity @p weapon.mainhand with element74:saw_launcher[minecraft:enchantments={levels:{'element74:bfs':1}}]");
            server((level, player) -> {
                StickyMineEntity mine = new StickyMineEntity(ModEntities.STICKY_MINE, level);
                mine.setOwner(player);
                mine.attachTo(new BlockHitResult(new Vec3(-0.5, -60, 5.5), Direction.UP, new BlockPos(-1, -61, 5), false));
                level.addFreshEntity(mine);
                for (int i = 0; i < 2; i++) {
                    SawDiscEntity disc = new SawDiscEntity(ModEntities.SAW_DISC, level);
                    disc.setOwner(player);
                    disc.applyEnchantments(player.getMainHandItem());
                    disc.setPos(-1.5 + i * 2, -59, 4);
                    disc.launch(new Vec3(1, 0, 0));
                    level.addFreshEntity(disc);
                }
            });
        });
        shot(30, "27_bfs");
        step(2, () -> {
            firstPerson();
            command("gamemode creative @p");
            command("kill @e[type=!player]");
            command("item replace entity @p armor.chest with minecraft:air");
            command("item replace entity @p weapon.offhand with minecraft:air");
            command("fill 2 -60 4 4 -58 4 minecraft:air");
            command("tp @p 0.5 -57 -4.5 0 20");
        });
        step(5, () -> server((level, player) -> {
            player.getAbilities().flying = true;
            player.onUpdateAbilities();
            for (int x = -12; x <= 12; x++) for (int z = 0; z < 24; z++) {
                StickyMineEntity mine = new StickyMineEntity(ModEntities.STICKY_MINE, level);
                mine.setOwner(player);
                mine.setHidden(true);
                mine.attachTo(new BlockHitResult(new Vec3(x + 0.5, -60, z + 0.5), Direction.UP, new BlockPos(x, -61, z), false));
                level.addFreshEntity(mine);
            }
        }));
        step(2, () -> command("item replace entity @p weapon.mainhand with element74:sticky_mine"));
        shot(15, "32_ocultas_con_mina");
        step(2, () -> command("item replace entity @p weapon.mainhand with minecraft:stick"));
        shot(15, "33_ocultas_sin_mina");
        step(2, () -> mc.options.keyShift.setDown(true));
        step(6, () -> ClientHooks.DETONATE.setDown(true));
        shot(5, "34_ocultas_estallan");
        step(2, () -> {
            ClientHooks.DETONATE.setDown(false);
            mc.options.keyShift.setDown(false);
        });
        step(20, () -> {
            thirdPerson();
            command("kill @e[type=!player]");
            command("tp @p 0.5 -60 0.5 0 8");
            server((level, player) -> {
                player.getAbilities().flying = false;
                player.onUpdateAbilities();
            });
            for (String slot : new String[] {"head helmet", "chest chestplate", "legs leggings", "feet boots"}) {
                command("item replace entity @p armor." + slot.split(" ")[0] + " with element74:wolfram_" + slot.split(" ")[1]);
            }
            command("item replace entity @p weapon.mainhand with minecraft:air");
        });
        shot(30, "35_armadura_fria");
        step(2, () -> camera(CameraType.THIRD_PERSON_BACK));
        shot(8, "36_armadura_detras");
        for (int i = 0; i < 3; i++) {
            int n = i;
            step(2, () -> {
                command("tp @p 0.5 -60 -9.5 0 " + (n == 1 ? 45 : 8));
                camera(n == 2 ? CameraType.THIRD_PERSON_FRONT : CameraType.THIRD_PERSON_BACK);
            });
            step(3, () -> {
                mc.options.keyUp.setDown(true);
                mc.options.keySprint.setDown(true);
            });
            shot(13, "36b_andando_" + i + "a");
            shot(3, "36b_andando_" + i + "b");
            step(1, () -> {
                mc.options.keyUp.setDown(false);
                mc.options.keySprint.setDown(false);
            });
        }
        step(2, () -> command("tp @p 0.5 -60 0.5 0 8"));
        step(2, () -> {
            camera(CameraType.THIRD_PERSON_FRONT);
            server((level, player) -> HotArmor.setHeat(player, HotArmor.max()));
        });
        shot(10, "37_armadura_al_rojo");
        step(2, () -> {
            camera(CameraType.FIRST_PERSON);
            command("gamemode survival @p");
        });
        step(3, () -> server((level, player) -> player.setRemainingFireTicks(200)));
        shot(8, "37b_ardiendo_completa");
        step(1, () -> command("item replace entity @p armor.feet with minecraft:air"));
        shot(5, "37c_ardiendo_sin_botas");
        step(2, () -> {
            command("item replace entity @p armor.feet with element74:wolfram_boots");
            server((level, player) -> player.clearFire());
            command("gamemode creative @p");
            camera(CameraType.THIRD_PERSON_FRONT);
        });
        step(3, () -> server((level, player) -> HotArmor.setHeat(player, HotArmor.max())));
        step(2, () -> command("setblock 0 -60 0 minecraft:water"));
        shot(6, "38_armadura_vapor");
        step(2, () -> {
            command("setblock 0 -60 0 minecraft:air");
            command("fill -7 -60 -7 7 -60 7 minecraft:air replace minecraft:water");
            command("item replace entity @p armor.chest with element74:wolfram_jet_chestplate");
            command("tp @p 0.5 -60 0.5 180 8");
            camera(CameraType.THIRD_PERSON_BACK);
        });
        shot(20, "39_peto_propulsor");
        step(2, () -> {
            camera(CameraType.THIRD_PERSON_FRONT);
            mc.options.fov().set(80);
            command("tp @p 0.5 -57 0.5 20 -10");
            server((level, player) -> {
                player.getAbilities().flying = true;
                player.onUpdateAbilities();
                player.setOnGround(false);
                HotArmor.setHeat(player, HotArmor.max());
                HotArmor.boost(player);
            });
        });
        shot(3, "40_llamarada");
        // Caída en picado de verdad a un estanque, con la armadura al rojo.
        step(20, () -> {
            command("fill -4 -63 -4 4 -61 4 minecraft:water");
            command("summon minecraft:husk 5.5 -60 0.5 {NoAI:1b}");
            command("tp @p 0.5 -44 0.5 20 10");
            server((level, player) -> {
                player.getAbilities().flying = false;
                player.onUpdateAbilities();
            });
        });
        step(6, () -> {
            server((level, player) -> HotArmor.setHeat(player, HotArmor.max()));
            mc.options.keyShift.setDown(true);
        });
        for (int i = 0; i < 60; i++) {
            int tick = i;
            step(1, () -> Element74.LOG.info("GEISER {} y={} vy={} agua={} vida={}", tick, mc.player.getY(), mc.player.getDeltaMovement().y, mc.player.isInWater(), mc.player.getHealth()));
            if (i == 14) step(0, () -> mc.options.keyShift.setDown(false));
            if (i == 13 || i == 17 || i == 25) shot(0, "4" + (i == 13 ? 1 : i == 17 ? 2 : 3) + "_geiser");
        }
        step(2, () -> command("fill -4 -63 -4 4 -61 4 minecraft:stone"));
        step(10, () -> {
            for (String slot : new String[] {"head", "chest", "legs", "feet"}) command("item replace entity @p armor." + slot + " with minecraft:air");
            firstPerson();
        });
        step(2, () -> {
            command("item replace entity @p armor.chest with minecraft:air");
            command("gamemode creative @p");
            command("fill 2 -60 4 4 -58 4 minecraft:air");
            command("kill @e[type=!player]");
        });
        step(2, () -> {
            firstPerson();
            command("kill @e[type=!player]");
            command("item replace entity @p armor.chest with minecraft:air");
        });
        step(40, () -> {
            command("kill @e[type=!player]");
            String[] items = {"saw_launcher", "saw_blade", "sticky_mine", "raw_wolfram", "wolfram_ingot", "wolfram_nugget",
                    "wolfram_plate", "wolfram_gear", "energy_core"};
            String[] more = {"nail_gun", "nail", "hydraulic_gauntlet", "wolfram_token"};
            for (int i = 0; i < more.length; i++) command("item replace entity @p inventory." + (i + 2) + " with element74:" + more[i]);
            for (int i = 0; i < items.length; i++) command("item replace entity @p hotbar." + i + " with element74:" + items[i]);
            command("item replace entity @p inventory.0 with element74:wolfram_block");
            command("setblock 2 -60 5 element74:wolfram_block");
            command("gamemode survival @p");
        });
        step(20, () -> mc.setScreen(new InventoryScreen(mc.player)));
        shot(10, "06_inventario");
        step(2, () -> {
            mc.setScreen(null);
            command("gamemode creative @p");
        });
        step(10, () -> mc.setScreen(new CreativeModeInventoryScreen(mc.player, mc.player.connection.enabledFeatures(), false)));
        step(5, () -> {
            CreativeModeTab tab = BuiltInRegistries.CREATIVE_MODE_TAB.get(Element74.id("main"));
            tabs.open((CreativeModeInventoryScreen) mc.screen, tab);
        });
        shot(5, "16_pestana_creativo");
        step(2, () -> {
            mc.screen.onClose();
            command("gamemode survival @p");
        });
        step(10, () -> {
            command("item replace entity @p armor.chest with element74:jetpack");
            command("tp @p 0.5 60 0.5 0 20");
        });
        for (int i = 0; i < 4; i++) {
            step(6, () -> {
                flight();
                mc.options.keyJump.setDown(true);
            });
            step(2, () -> {
                flight();
                mc.options.keyJump.setDown(false);
            });
        }
        step(2, () -> mc.options.keyJump.setDown(true));
        for (int i = 0; i < 5; i++) step(4, this::flight);
        shot(5, "28_planeo");
        step(2, () -> mc.options.keyJump.setDown(false));
        shot(20, "29_fin_planeo");
        // Otro jugador que planea cerca: se le tiene que oír.
        step(2, () -> {
            command("gamemode creative @p");
            command("item replace entity @p armor.chest with minecraft:air");
            command("tp @p 0.5 -60 0.5 0 -10");
        });
        step(60, () -> server((level, player) -> {
            CommonListenerCookie cookie = CommonListenerCookie.createInitial(new GameProfile(UUID.randomUUID(), "Amigo"), false);
            friend = new ServerPlayer(level.getServer(), level, cookie.gameProfile(), cookie.clientInformation());
            Connection connection = new Connection(PacketFlow.SERVERBOUND);
            new EmbeddedChannel(connection);
            level.getServer().getPlayerList().placeNewPlayer(connection, friend, cookie);
            friend.connection.teleport(1.5, -58, 5.5, 150, 0);
            friend.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ModItems.JETPACK));
        }));
        step(20, () -> server((level, player) -> JetpackItem.setGliding(friend, true)));
        shot(15, "30_planeo_ajeno");
        step(1, () -> server((level, player) -> JetpackItem.setGliding(friend, false)));
        shot(15, "31_fin_planeo_ajeno");
        // El puñetazo de otro jugador, de lado: llega por la red y se ve si el guantelete envuelve el brazo.
        step(5, () -> {
            firstPerson();
            mc.options.fov().set(45);
            command("item replace entity @p weapon.mainhand with minecraft:air");
            command("tp @p[name=!Amigo] 0.5 -60 -0.5 0 8");
            server((level, player) -> {
                wear(level, EquipmentSlot.CHEST, ItemStack.EMPTY);
                friend.setNoGravity(true);
                friend.connection.teleport(0.5, -60, 3.5, 90, 0);
                friend.setYHeadRot(90);
            });
        });
        step(20, () -> server((level, player) -> FistPayload.charge(friend)));
        shot(25, "54_lado_cargando");
        step(1, () -> server((level, player) -> FistPayload.swing(friend, true)));
        shot(3, "55_lado_golpe");
        shot(4, "56_lado_recoge");
        step(10, () -> server((level, player) -> wear(level, EquipmentSlot.MAINHAND, new ItemStack(ModItems.HYDRAULIC_GAUNTLET))));
        step(20, () -> server((level, player) -> FistPayload.swing(friend, false)));
        shot(3, "57_lado_mano");
        // Otro jugador con el guantelete guardado y una antorcha en la mano libre: también se le ve puesto.
        step(10, () -> server((level, player) -> {
            wear(level, EquipmentSlot.MAINHAND, ItemStack.EMPTY);
            wear(level, EquipmentSlot.OFFHAND, new ItemStack(Items.TORCH));
            friend.getInventory().setItem(9, new ItemStack(ModItems.HYDRAULIC_GAUNTLET));
        }));
        for (int t = 0; t < 40; t++) step(1, () -> server((level, player) -> friend.getInventory().tick()));
        shot(2, "5a_amigo_puesto");
        step(2, () -> server((level, player) -> {
            wear(level, EquipmentSlot.OFFHAND, ItemStack.EMPTY);
            friend.getInventory().setItem(9, ItemStack.EMPTY);
        }));
        poses();
        disposables();
    }

    /** Cada arma en las manos de otro, de cerca: de lado, de frente y apuntando. */
    private void poses() {
        step(2, () -> {
            mc.options.fov().set(30);
            command("tp @p[name=!Amigo] 0.5 -60 -0.7 0 8");
        });
        Item[] held = {ModItems.HARPOON_GUN, ModItems.NAPALM_LAUNCHER, ModItems.SAW_LAUNCHER, ModItems.NAIL_GUN, ModItems.HYDRAULIC_GAUNTLET,
                ModItems.STICKY_MINE, ModItems.SHIELD_EMITTER, ModItems.HARPOON, ModItems.JETPACK};
        for (Item item : held) {
            String name = BuiltInRegistries.ITEM.getKey(item).getPath();
            for (int yaw : new int[]{90, 145, 270}) {
                step(4, () -> server((level, player) -> {
                    wear(level, EquipmentSlot.MAINHAND, new ItemStack(item));
                    friend.connection.teleport(0.5, -60, 3.5, yaw, 0);
                    friend.setYRot(yaw);
                    friend.setYBodyRot(yaw);
                    friend.setYHeadRot(yaw);
                }));
                shot(22, "80_" + name + "_" + yaw);
                if (item != ModItems.NAPALM_LAUNCHER && item != ModItems.HYDRAULIC_GAUNTLET && item != ModItems.HARPOON_GUN) continue;
                step(1, () -> server((level, player) -> friend.startUsingItem(InteractionHand.MAIN_HAND)));
                shot(24, "80_" + name + "_usando_" + yaw);
                step(1, () -> server((level, player) -> friend.stopUsingItem()));
            }
        }
        for (Item item : new Item[]{ModItems.HARPOON_GUN, ModItems.NAPALM_LAUNCHER, ModItems.SAW_LAUNCHER}) {
            String name = BuiltInRegistries.ITEM.getKey(item).getPath();
            step(4, () -> server((level, player) -> {
                wear(level, EquipmentSlot.MAINHAND, new ItemStack(item));
                friend.connection.teleport(0.5, -60, 3.5, 90, 0);
                friend.setYHeadRot(90);
                friend.setPose(Pose.CROUCHING);
            }));
            shot(22, "82_" + name + "_agachado");
            step(2, () -> server((level, player) -> {
                friend.setPose(Pose.SWIMMING);
                friend.connection.teleport(0.5, -58.6, 3.5, 90, 0);
            }));
            shot(22, "82_" + name + "_nadando");
            step(2, () -> server((level, player) -> {
                friend.setPose(Pose.STANDING);
                friend.setMainArm(HumanoidArm.LEFT);
                friend.connection.teleport(0.5, -60, 3.5, 215, 0);
                friend.setYHeadRot(215);
            }));
            shot(22, "82_" + name + "_zurdo");
            step(2, () -> server((level, player) -> {
                friend.setMainArm(HumanoidArm.RIGHT);
                friend.connection.teleport(0.5, -60, 3.5, 90, 0);
                friend.setYHeadRot(90);
            }));
            step(22, () -> server((level, player) -> ShotPayload.fired(friend, item == ModItems.HARPOON_GUN ? ShotPayload.HARPOON : item == ModItems.SAW_LAUNCHER ? ShotPayload.SAW : ShotPayload.ROCKET, InteractionHand.MAIN_HAND)));
            shot(3, "82_" + name + "_dispara");
            shot(item == ModItems.SAW_LAUNCHER ? 9 : 22, "82_" + name + "_recarga");
        }
        for (Item item : new Item[]{ModItems.HARPOON_GUN, ModItems.NAPALM_LAUNCHER, ModItems.SAW_LAUNCHER, ModItems.NAIL_GUN}) {
            for (int pitch : new int[]{-50, 45}) {
                step(4, () -> server((level, player) -> {
                    wear(level, EquipmentSlot.MAINHAND, new ItemStack(item));
                    friend.connection.teleport(0.5, -60, 3.5, 90, pitch);
                    friend.setYHeadRot(90);
                }));
                shot(22, "81_" + BuiltInRegistries.ITEM.getKey(item).getPath() + "_" + pitch);
            }
        }
        step(2, () -> {});
    }

    /** Lo que se mueve al disparar y al recargar, en primera persona. */
    private void motion() {
        Item[] guns = {ModItems.HARPOON_GUN, ModItems.SAW_LAUNCHER, ModItems.NAIL_GUN};
        int[][] when = {{1, 6, 14, 12}, {1, 4, 6, 5}, {1, 1, 1, 1}};
        for (int i = 0; i < guns.length; i++) {
            String name = BuiltInRegistries.ITEM.getKey(guns[i]).getPath();
            step(4, () -> {
                command("tp @p 0.5 -60 0.5 0 -8");
                command("item replace entity @p weapon.mainhand with element74:" + name);
            });
            boolean harpoon = guns[i] == ModItems.HARPOON_GUN;
            step(45, () -> {
                if (harpoon) KeyMapping.click(mc.options.keyAttack.getDefaultKey());
                else mc.options.keyUse.setDown(true);
            });
            step(1, () -> mc.options.keyUse.setDown(false));
            for (int k = 0; k < 4; k++) shot(when[i][k], "90_" + name + "_" + k);
        }
        step(4, () -> command("item replace entity @p weapon.mainhand with element74:napalm_launcher"));
        step(20, () -> mc.options.keyUse.setDown(true));
        for (int k = 0; k < 2; k++) shot(5, "90_napalm_sube_" + k);
        step(10, () -> mc.options.keyUse.setDown(false));
        for (int k = 0; k < 3; k++) shot(k == 0 ? 2 : 3, "90_napalm_dispara_" + k);
        step(60, () -> {
            command("fill -12 -60 -12 12 -50 12 minecraft:air replace element74:napalm_fire");
            command("kill @e[type=!player]");
        });
        step(4, () -> {
            command("tp @p 0.5 -60 0.5 0 0");
            command("item replace entity @p weapon.mainhand with element74:hydraulic_gauntlet");
        });
        shot(25, "92_guantelete_0");
        step(1, () -> mc.options.keyUse.setDown(true));
        shot(8, "92_guantelete_1");
        shot(16, "92_guantelete_2");
        step(1, () -> mc.options.keyUse.setDown(false));
        for (int k = 3; k < 6; k++) shot(k == 3 ? 1 : 2, "92_guantelete_" + k);
        // Cómo se despliegan, fotograma a fotograma.
        String[] gadgets = {"sticky_mine", "shield_emitter"};
        for (String name : gadgets) {
            step(4, () -> {
                command("kill @e[type=!player]");
                command("tp @p 0.5 -60 0.5 0 " + 50);
                command("item replace entity @p weapon.mainhand with element74:" + name);
            });
            step(25, () -> mc.options.keyUse.setDown(true));
            step(1, () -> mc.options.keyUse.setDown(false));
            for (int k = 0; k < 4; k++) shot(k == 0 ? 1 : k == 3 ? 12 : 3, "91_" + name + "_" + k);
        }
        step(4, () -> command("kill @e[type=!player]"));
    }

    private void disposables() {
        step(5, () -> {
            server((level, player) -> level.getServer().getPlayerList().remove(friend));
            mc.gui.getChat().clearMessages(false);
            mc.options.fov().set(70);
            command("kill @e[type=!player]");
            command("tp @p 0.5 -60 0.5 0 10");
            command("item replace entity @p weapon.mainhand with element74:harpoon_gun");
        });
        step(5, () -> mc.setScreen(new ConfigScreen(null)));
        shot(5, "95_ajustes");
        step(2, () -> mc.setScreen(ConfigScreen.damage(mc.screen)));
        shot(5, "96_ajustes_dano");
        step(1, () -> {
            mc.screen.mouseClicked(200, 70, 0);
            mc.screen.mouseReleased(200, 70, 0);
            mc.screen.onClose();
        });
        step(5, () -> {
            Element74.LOG.info("AJUSTES sierra={}", Config.get().discDamage);
            mc.setScreen(ConfigScreen.damage(null));
        });
        shot(5, "96b_ajustes_cambiado");
        step(1, () -> {
            Config.load();
            Element74.LOG.info("AJUSTES sierra en el archivo={}", Config.get().discDamage);
        });
        step(2, () -> mc.setScreen(ConfigScreen.rules(null)));
        shot(5, "97_ajustes_reglas");
        step(2, () -> mc.setScreen(ConfigScreen.display(null)));
        shot(5, "98_ajustes_pantalla");
        step(2, () -> mc.setScreen(null));
        step(2, () -> {
            command("tp @p 0.5 -60 -9.5 0 5");
            command("item replace entity @p weapon.mainhand with minecraft:air");
            command("summon element74:shield 0.5 -60 0.5 {Health:0.25f}");
        });
        shot(25, "99_escudo_tocado");
        step(2, () -> {
            command("kill @e[type=!player]");
            command("tp @p 0.5 -60 0.5 0 10");
        });
        motion();
        step(5, () -> {
            command("tp @p 0.5 -60 0.5 0 10");
            command("item replace entity @p weapon.mainhand with element74:harpoon_gun");
        });
        shot(25, "60_arpon_primera");
        step(2, this::thirdPerson);
        shot(15, "61_arpon_tercera");
        step(2, () -> {
            mc.player.setYRot(60);
            mc.player.yBodyRot = 0;
        });
        shot(3, "61b_arpon_lado");
        step(2, () -> {
            firstPerson();
            command("tp @p 0.5 -60 0.5 0 10");
            command("item replace entity @p weapon.mainhand with element74:napalm_launcher");
        });
        shot(20, "62_napalm_plegado");
        step(2, () -> mc.options.keyUse.setDown(true));
        shot(20, "63_napalm_listo");
        step(2, this::thirdPerson);
        shot(10, "64_napalm_tercera");
        step(2, () -> {
            mc.player.setYRot(60);
            mc.player.yBodyRot = 0;
        });
        shot(3, "64b_napalm_lado");
        step(2, () -> {
            firstPerson();
            command("tp @p 0.5 -58 -3.5 0 12");
        });
        step(10, () -> mc.options.keyUse.setDown(false));
        shot(12, "65_napalm_estalla");
        shot(45, "66_napalm_ardiendo");
        step(2, () -> {
            command("fill -12 -60 -12 12 -50 6 minecraft:air");
            command("kill @e[type=!player]");
            command("item replace entity @p weapon.mainhand with element74:harpoon_gun");
            command("summon minecraft:pig 0.5 -60 2.5");
            command("tp @p 0.5 -59 -4.5 0 14");
        });
        step(15, () -> mc.options.keyUse.setDown(true));
        shot(12, "69b_arpon_mira");
        step(2, () -> KeyMapping.click(mc.options.keyAttack.getDefaultKey()));
        shot(1, "69c_arpon_mira_tiro");
        step(2, () -> mc.options.keyUse.setDown(false));
        shot(14, "70_arpon_clava");
        shot(40, "71_gas");
        step(2, () -> command("setblock 0 -60 5 element74:napalm_fire"));
        shot(4, "72_gas_explota");
        step(20, () -> {
            command("fill -12 -60 -12 12 -50 6 minecraft:air");
            command("kill @e[type=!player]");
            command("gamemode survival @p");
            command("item replace entity @p weapon.mainhand with element74:napalm_launcher");
            command("tp @p 0.5 -60 -5.5 0 0");
        });
        step(20, () -> mc.options.keyUse.setDown(true));
        step(20, () -> mc.options.keyUse.setDown(false));
        shot(4, "73_desechable_se_rompe");
        step(20, () -> command("gamemode creative @p"));
        step(10, () -> {});
    }

    /** Un jugador sin cliente detrás no avisa de lo que lleva puesto. */
    private void wear(ServerLevel level, EquipmentSlot slot, ItemStack stack) {
        friend.setItemSlot(slot, stack);
        level.getChunkSource().broadcast(friend, new ClientboundSetEquipmentPacket(friend.getId(), List.of(Pair.of(slot, stack))));
    }

    private void flight() {
        var p = mc.player;
        Element74.LOG.info("VUELO y={} vy={} salto={} tecla={} suelo={} volando={} peto={} pantalla={}", p.getY(), p.getDeltaMovement().y, p.input.jumping,
                mc.options.keyJump.isDown(), p.onGround(), p.getAbilities().flying, p.getInventory().getArmor(2), mc.screen);
    }

    private void firstPerson() {
        mc.options.fov().set(70);
        camera(CameraType.FIRST_PERSON);
    }

    private void thirdPerson() {
        mc.options.fov().set(40);
        camera(CameraType.THIRD_PERSON_FRONT);
    }

    private static void orbit(ServerLevel level, ServerPlayer player, Vec3 at, Direction face, BlockPos block) {
        StickyMineEntity mine = new StickyMineEntity(ModEntities.STICKY_MINE, level);
        mine.setOwner(player);
        mine.attachTo(new BlockHitResult(at, face, block, false));
        level.addFreshEntity(mine);
        for (int i = 0; i < 3; i++) {
            SawDiscEntity disc = new SawDiscEntity(ModEntities.SAW_DISC, level);
            disc.setOwner(player);
            disc.setPos(mine.center().add(Vec3.atLowerCornerOf(face.getNormal())).add(i * 0.5 - 0.5, 0, 0));
            disc.launch(new Vec3(1, 0, 0));
            level.addFreshEntity(disc);
        }
    }

    private interface ServerAction {
        void run(ServerLevel level, ServerPlayer player);
    }

    private void server(ServerAction action) {
        MinecraftServer server = mc.getSingleplayerServer();
        server.execute(() -> {
            ServerPlayer player = server.getPlayerList().getPlayers().get(0);
            action.run(player.serverLevel(), player);
        });
    }

    private void command(String command) {
        MinecraftServer server = mc.getSingleplayerServer();
        server.execute(() -> server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), command));
    }

    private void camera(CameraType type) {
        mc.options.setCameraType(type);
    }

    private void step(int wait, Runnable action) {
        steps.add(new Step(wait, action));
    }

    private void shot(int wait, String name) {
        step(wait, () -> {
            Element74.LOG.info("SUENA {} {}", name, Hums.playing());
            Screenshot.grab(mc.gameDirectory, name + ".png", mc.getMainRenderTarget(), message -> {});
        });
    }
}
