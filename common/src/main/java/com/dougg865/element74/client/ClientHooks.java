package com.dougg865.element74.client;

import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.entity.NoopRenderer;
import com.dougg865.element74.registry.ModSounds;
import com.dougg865.element74.item.GauntletItem;
import net.minecraft.client.player.LocalPlayer;
import com.dougg865.element74.entity.DroneEntity;
import com.dougg865.element74.network.DronePayload;
import com.dougg865.element74.item.SawLauncherItem;
import com.dougg865.element74.network.DetonatePayload;
import com.dougg865.element74.network.GrindPayload;
import com.dougg865.element74.platform.Platform;
import com.dougg865.element74.registry.ModEntities;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import org.lwjgl.glfw.GLFW;

public final class ClientHooks {
    public static final KeyMapping DETONATE = new KeyMapping("key.element74.detonate", GLFW.GLFW_KEY_V, "key.categories.element74");
    public static final KeyMapping PUNCH = new KeyMapping("key.element74.punch", GLFW.GLFW_KEY_R, "key.categories.element74");
    public static final KeyMapping DRONE = new KeyMapping("key.element74.drone", GLFW.GLFW_KEY_G, "key.categories.element74");
    public static final KeyMapping[] KEYS = {PUNCH, DETONATE, DRONE};
    /** Pulsación corta: todas a la vez. Mantener: una a una. */
    private static final int CHAIN_START = 6;
    private static final int CHAIN_INTERVAL = 6;
    private static int grindTicks;
    private static int detonateTicks;
    private static boolean hiddenSent;
    private static boolean fullyCharged;

    private ClientHooks() {}

    private static boolean sneaking(Minecraft mc) {
        return mc.player != null && mc.player.isShiftKeyDown();
    }

    public interface RendererRegistrar {
        <T extends Entity> void register(EntityType<? extends T> type, EntityRendererProvider<T> provider);
    }

    public static void registerRenderers(RendererRegistrar r) {
        r.register(ModEntities.SAW_DISC, SawDiscRenderer::new);
        r.register(ModEntities.STICKY_MINE, StickyMineRenderer::new);
        r.register(ModEntities.NAIL, NailRenderer::new);
        r.register(ModEntities.TOKEN, TokenRenderer::new);
        r.register(ModEntities.SHIELD, ShieldRenderer::new);
        r.register(ModEntities.DRONE, DroneRenderer::new);
        r.register(ModEntities.HARPOON, HarpoonRenderer::new);
        r.register(ModEntities.ROCKET, RocketRenderer::new);
        r.register(ModEntities.NAPALM_GLOB, context -> new ThrownItemRenderer<>(context, 0.8F, true));
        r.register(ModEntities.GAS_CLOUD, NoopRenderer::new);
        r.register(ModEntities.FOAM_BLOB, NoopRenderer::new);
        r.register(ModEntities.TUBE, TubeRenderer::new);
    }

    /** Un clac cuando el golpe llega al máximo. */
    private static void tickChargeClick(LocalPlayer player) {
        boolean held = player.isUsingItem() && player.getUseItem().getItem() instanceof GauntletItem && GauntletItem.charge(player, 0) >= 1;
        boolean full = held || QuickPunch.charge(0) >= 1;
        if (full && !fullyCharged) player.playSound(ModSounds.GAUNTLET_READY, 0.8F, 1);
        fullyCharged = full;
    }

    private static void tickDetonator(Minecraft mc) {
        if (mc.screen == null && DETONATE.isDown()) {
            detonateTicks++;
            // Las ocultas saltan al pulsar, sin esperar a ver si se mantiene.
            if (detonateTicks == 1) {
                hiddenSent = sneaking(mc);
                if (hiddenSent) Platform.INSTANCE.sendToServer(new DetonatePayload(true, true));
            }
            if (!hiddenSent && detonateTicks >= CHAIN_START && (detonateTicks - CHAIN_START) % CHAIN_INTERVAL == 0) Platform.INSTANCE.sendToServer(new DetonatePayload(false, false));
            return;
        }
        // Un toque más corto que un tick no llega a verse como tecla pulsada, pero sí cuenta como clic.
        boolean tapped = false;
        while (DETONATE.consumeClick()) tapped = true;
        if (mc.screen == null && !hiddenSent && detonateTicks < CHAIN_START && (detonateTicks > 0 || tapped)) {
            Platform.INSTANCE.sendToServer(new DetonatePayload(true, sneaking(mc)));
        }
        detonateTicks = 0;
        hiddenSent = false;
    }

    public static void tick(Minecraft mc) {
        ScreenShake.tick();
        if (mc.player == null) return;
        QuickPunch.tick(mc, PUNCH);
        tickDetonator(mc);
        tickChargeClick(mc.player);
        Outlines.tick(mc.player);
        JetpackControls.tick(mc.player);
        if (!mc.isPaused()) Hums.tick(mc);
        DroneEntity.clientCanPick = mc.player.isShiftKeyDown();
        while (DRONE.consumeClick()) Platform.INSTANCE.sendToServer(new DronePayload());

        boolean grinding = mc.screen == null && mc.options.keyAttack.isDown() && SawLauncherItem.canGrind(mc.player);
        BladeSpin.tick(grinding);
        if (grinding) {
            if (grindTicks++ % SawLauncherItem.GRIND_INTERVAL == 0) Platform.INSTANCE.sendToServer(new GrindPayload());
        } else {
            grindTicks = 0;
        }
    }
}
