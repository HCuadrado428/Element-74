package com.dougg865.element74.item;

import com.dougg865.element74.registry.ModSounds;
import com.dougg865.element74.entity.ShieldEntity;
import com.dougg865.element74.registry.ModEntities;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class ShieldEmitterItem extends Item {
    /** Más que el radio de la bola: así te quedas justo fuera. */
    private static final double AIR_REACH = 6;

    public ShieldEmitterItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer server) {
            ShieldEntity.closeOthers(server);
            ShieldEntity shield = new ShieldEntity(ModEntities.SHIELD, level);
            shield.deploy(player, player.isShiftKeyDown() ? player.position() : aim(level, player), !player.getAbilities().instabuild);
            level.addFreshEntity(shield);
            shield.playSound(ModSounds.SHIELD_ON, 1, 1);
        }
        stack.consume(1, player);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    /** Donde apuntas. Si no hay nada, la bola se abre en el aire, justo delante de ti. */
    private static Vec3 aim(Level level, Player player) {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        BlockHitResult hit = level.clip(new ClipContext(eye, eye.add(look.scale(AIR_REACH)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        boolean block = hit.getType() == HitResult.Type.BLOCK;
        if (block && hit.getDirection() == Direction.UP) return hit.getLocation();
        // El emisor flota en el centro de la bola, un bloque por encima de su posición.
        return (block ? hit.getLocation().subtract(look.scale(0.6)) : hit.getLocation()).subtract(0, 1, 0);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        ItemTooltip.append(lines, "shield_emitter",
                ItemTooltip.line("shield_emitter", "deploy"),
                ItemTooltip.line("shield_emitter", "around"),
                ItemTooltip.line("shield_emitter", "hold"),
                ItemTooltip.line("shield_emitter", "roll"));
    }
}
