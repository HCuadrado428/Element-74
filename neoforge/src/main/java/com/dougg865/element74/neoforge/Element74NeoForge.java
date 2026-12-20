package com.dougg865.element74.neoforge;

import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.common.NeoForge;
import com.dougg865.element74.network.ConfigEditPayload;
import com.dougg865.element74.network.ConfigPayload;
import com.dougg865.element74.item.LeftClick;
import com.dougg865.element74.network.TriggerPayload;
import com.dougg865.element74.network.ShotPayload;
import com.dougg865.element74.registry.ModParticles;
import com.dougg865.element74.network.FistPayload;
import com.dougg865.element74.item.JetChestplateRecipe;
import com.dougg865.element74.network.GlidePayload;
import com.dougg865.element74.registry.ModSounds;
import com.dougg865.element74.network.JetpackPayload;
import com.dougg865.element74.item.GauntletItem;
import com.dougg865.element74.network.PunchPayload;
import com.dougg865.element74.client.ScreenShake;
import com.dougg865.element74.network.ImpactPayload;
import com.dougg865.element74.Config;
import com.dougg865.element74.Element74;
import com.dougg865.element74.item.SawLauncherItem;
import com.dougg865.element74.network.DetonatePayload;
import com.dougg865.element74.network.GrindPayload;
import com.dougg865.element74.registry.ModBlocks;
import com.dougg865.element74.registry.ModEffects;
import com.dougg865.element74.registry.ModEntities;
import com.dougg865.element74.registry.ModItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod(Element74.MOD_ID)
public class Element74NeoForge {
    public Element74NeoForge(IEventBus bus) {
        Config.load();
        bus.addListener(Element74NeoForge::register);
        bus.addListener(Element74NeoForge::registerPayloads);
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent event) -> {
            if (event.getEntity() instanceof ServerPlayer player) ConfigPayload.send(player);
        });
    }

    private static void register(RegisterEvent event) {
        event.register(Registries.BLOCK, helper -> ModBlocks.register((name, block) -> helper.register(Element74.id(name), block)));
        event.register(Registries.SOUND_EVENT, helper -> ModSounds.register((name, sound) -> helper.register(Element74.id(name), sound)));
        event.register(Registries.ITEM, helper -> ModItems.register((name, item) -> helper.register(Element74.id(name), item)));
        event.register(Registries.RECIPE_SERIALIZER, helper -> helper.register(Element74.id("jet_chestplate"), JetChestplateRecipe.SERIALIZER));
        event.register(Registries.MOB_EFFECT, helper -> ModEffects.register((name, effect) -> helper.register(Element74.id(name), effect)));
        event.register(Registries.PARTICLE_TYPE, helper -> ModParticles.register((name, type) -> helper.register(Element74.id(name), type)));
        event.register(Registries.ENTITY_TYPE, helper -> ModEntities.register((name, type) -> helper.register(Element74.id(name), type)));
        event.register(Registries.CREATIVE_MODE_TAB, helper -> helper.register(Element74.id("main"), ModItems.createTab()));
    }

    private static void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToClient(ImpactPayload.TYPE, ImpactPayload.CODEC, (payload, context) -> ScreenShake.start(payload.strength()));
        registrar.playToClient(GlidePayload.TYPE, GlidePayload.CODEC, (payload, context) -> payload.handle());
        registrar.playToClient(ShotPayload.TYPE, ShotPayload.CODEC, (payload, context) -> payload.handle());
        registrar.playToClient(FistPayload.TYPE, FistPayload.CODEC, (payload, context) -> payload.handle());
        registrar.playToClient(ConfigPayload.TYPE, ConfigPayload.CODEC, (payload, context) -> payload.handle());
        registrar.playToServer(ConfigEditPayload.TYPE, ConfigEditPayload.CODEC, (payload, context) -> payload.handle((ServerPlayer) context.player()));
        registrar.playToServer(DetonatePayload.TYPE, DetonatePayload.CODEC, (payload, context) -> payload.handle((ServerPlayer) context.player()));
        registrar.playToServer(PunchPayload.TYPE, PunchPayload.CODEC, (payload, context) -> GauntletItem.quickPunch((ServerPlayer) context.player(), payload.pressed()));
        registrar.playToServer(JetpackPayload.TYPE, JetpackPayload.CODEC, (payload, context) -> payload.handle((ServerPlayer) context.player()));
        registrar.playToServer(GrindPayload.TYPE, GrindPayload.CODEC, (payload, context) -> SawLauncherItem.grind((ServerPlayer) context.player()));
        registrar.playToServer(TriggerPayload.TYPE, TriggerPayload.CODEC, (payload, context) -> LeftClick.press((ServerPlayer) context.player()));
    }
}
