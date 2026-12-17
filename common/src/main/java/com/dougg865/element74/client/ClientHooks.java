package com.dougg865.element74.client;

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
    private static int grindTicks;

    private ClientHooks() {}

    public interface RendererRegistrar {
        <T extends Entity> void register(EntityType<? extends T> type, EntityRendererProvider<T> provider);
    }

    public static void registerRenderers(RendererRegistrar r) {
        r.register(ModEntities.SAW_DISC, SawDiscRenderer::new);
        r.register(ModEntities.STICKY_MINE, StickyMineRenderer::new);
        r.register(ModEntities.NAIL, NailRenderer::new);
        r.register(ModEntities.TOKEN, TokenRenderer::new);
    }

    public static void tick(Minecraft mc) {
        ScreenShake.tick();
        if (mc.player == null) return;
        while (DETONATE.consumeClick()) Platform.INSTANCE.sendToServer(new DetonatePayload());

        if (mc.screen == null && mc.options.keyAttack.isDown() && SawLauncherItem.canGrind(mc.player)) {
            if (grindTicks++ % SawLauncherItem.GRIND_INTERVAL == 0) Platform.INSTANCE.sendToServer(new GrindPayload());
        } else {
            grindTicks = 0;
        }
    }
}
