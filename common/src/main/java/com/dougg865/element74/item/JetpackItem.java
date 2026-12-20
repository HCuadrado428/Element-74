package com.dougg865.element74.item;

import com.dougg865.element74.combat.HotArmor;
import com.dougg865.element74.network.GlidePayload;
import com.dougg865.element74.registry.ModSounds;
import com.dougg865.element74.registry.ModEnchantments;
import com.dougg865.element74.combat.GroundSlam;
import com.dougg865.element74.registry.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/** Tres impulsos en el aire y planeo. Se lleva en el hueco del peto. */
public class JetpackItem extends Item implements Equipable {
    public static final int BOOSTS = 3;
    private static final int PUNCH_WINDOW = 10;
    private static final int GLIDE_NOTICE = 10;
    private static final double DIVE_HEIGHT = 2.5;

    private static final class Flight {
        int used;
        boolean gliding;
        long boostedAt = Long.MIN_VALUE / 2;
        /** Altura desde la que se lanza en picado, o NaN. */
        double slamFrom = Double.NaN;
    }

    private static final Map<ServerPlayer, Flight> FLIGHTS = new WeakHashMap<>();

    public JetpackItem(Properties properties) {
        super(properties);
    }

    @Override
    public EquipmentSlot getEquipmentSlot() {
        return EquipmentSlot.CHEST;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return swapWithEquipmentSlot(this, level, player, hand);
    }

    public static boolean isWearing(LivingEntity entity) {
        Item worn = entity.getItemBySlot(EquipmentSlot.CHEST).getItem();
        return worn instanceof JetpackItem || worn instanceof JetChestplateItem;
    }

    public static int maxBoosts(LivingEntity wearer) {
        return BOOSTS + ModEnchantments.level(wearer.level(), ModEnchantments.RESERVOIR, wearer.getItemBySlot(EquipmentSlot.CHEST));
    }

    /** El cliente ya se ha movido; aquí se comprueba, se gasta y se ve y se oye para todos. */
    public static boolean boost(ServerPlayer player) {
        if (!isWearing(player) || player.onGround()) return false;
        Flight flight = FLIGHTS.computeIfAbsent(player, p -> new Flight());
        if (flight.used >= maxBoosts(player)) return false;
        flight.used++;
        flight.boostedAt = player.level().getGameTime();
        if (!Double.isNaN(flight.slamFrom)) endSlam(player, flight);
        player.resetFallDistance();
        player.getItemBySlot(EquipmentSlot.CHEST).hurtAndBreak(1, player, EquipmentSlot.CHEST);
        exhaust(player, 12, 0.08);
        HotArmor.boost(player);
        // Cada impulso suena más agudo: así sabes cuántos te quedan sin mirar nada.
        player.level().playSound(null, player.blockPosition(), ModSounds.JET_BOOST, SoundSource.PLAYERS, 0.8F, Math.min(1.6F, 0.75F + flight.used * 0.2F));
        return true;
    }

    /** Margen para convertir el impulso en un puñetazo cohete. */
    public static boolean boostedRecently(ServerPlayer player) {
        Flight flight = FLIGHTS.get(player);
        return flight != null && player.level().getGameTime() - flight.boostedAt <= PUNCH_WINDOW;
    }

    /** Agacharse en un salto normal no es lanzarse en picado: hace falta aire debajo. */
    public static boolean canDive(Player player) {
        return player.level().noCollision(player, player.getBoundingBox().expandTowards(0, -DIVE_HEIGHT, 0));
    }

    public static void slam(ServerPlayer player) {
        if (!isWearing(player) || player.onGround()) return;
        Flight flight = FLIGHTS.computeIfAbsent(player, p -> new Flight());
        if (!Double.isNaN(flight.slamFrom)) return;
        flight.slamFrom = player.getY();
        flight.gliding = false;
        // El juego solo cuenta la caída por debajo de este punto: así no hay daño al aterrizar.
        player.currentImpulseImpactPos = new Vec3(player.getX(), -10000, player.getZ());
        player.setIgnoreFallDamageFromCurrentImpulse(true);
        player.level().playSound(null, player.blockPosition(), ModSounds.JET_DIVE, SoundSource.PLAYERS, 0.9F, 1);
    }

    private static void endSlam(ServerPlayer player, Flight flight) {
        flight.slamFrom = Double.NaN;
        player.currentImpulseImpactPos = null;
        player.setIgnoreFallDamageFromCurrentImpulse(false);
        player.resetFallDistance();
    }

    public static void setGliding(ServerPlayer player, boolean gliding) {
        if (gliding && !isWearing(player)) return;
        FLIGHTS.computeIfAbsent(player, p -> new Flight()).gliding = gliding;
        GlidePayload.send(player, gliding);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (entity instanceof ServerPlayer player) tick(player, stack);
    }

    static void tick(ServerPlayer player, ItemStack stack) {
        if (player.getItemBySlot(EquipmentSlot.CHEST) != stack) return;
        HotArmor.tickGeyser(player);
        Flight flight = FLIGHTS.get(player);
        if (flight == null) return;
        if (player.onGround() || player.isInWater() || player.onClimbable() || player.isPassenger()) {
            FLIGHTS.remove(player);
            if (!Double.isNaN(flight.slamFrom)) {
                double height = flight.slamFrom - player.getY();
                endSlam(player, flight);
                if (player.isInWater()) HotArmor.geyser(player);
                else if (player.onGround()) GroundSlam.land(player, height);
            }
            return;
        }
        if (!Double.isNaN(flight.slamFrom)) {
            player.resetFallDistance();
            exhaust(player, 2, 0.02);
        }
        if (flight.gliding) {
            player.resetFallDistance();
            if (player.tickCount % 2 == 0) exhaust(player, 1, 0.01);
            // Se repite por si alguien se acerca a mitad del planeo.
            if (player.tickCount % GLIDE_NOTICE == 0) GlidePayload.send(player, true);
        }
    }

    private static void exhaust(ServerPlayer player, int count, double speed) {
        double yaw = Math.toRadians(player.yBodyRot);
        Vec3 back = new Vec3(Math.sin(yaw), 0, -Math.cos(yaw)).scale(0.35);
        Vec3 side = new Vec3(Math.cos(yaw), 0, Math.sin(yaw)).scale(0.2);
        for (int i = -1; i <= 1; i += 2) {
            Vec3 at = player.position().add(back).add(side.scale(i)).add(0, 0.65, 0);
            player.serverLevel().sendParticles(ParticleTypes.FLAME, at.x, at.y, at.z, count, 0.03, 0.05, 0.03, speed);
            player.serverLevel().sendParticles(ParticleTypes.SMOKE, at.x, at.y - 0.2, at.z, count, 0.05, 0.05, 0.05, speed);
        }
    }

    @Override
    public int getEnchantmentValue() {
        return 14;
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack repair) {
        return repair.is(ModItems.WOLFRAM_INGOT);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        ItemTooltip.append(lines, "jetpack",
                ItemTooltip.line("jetpack", "boost", BOOSTS),
                ItemTooltip.line("jetpack", "glide"),
                ItemTooltip.line("jetpack", "slam"),
                ItemTooltip.line("jetpack", "punch"),
                ItemTooltip.line("jetpack", "join"));
    }
}
