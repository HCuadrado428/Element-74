package com.dougg865.element74.item;

import com.dougg865.element74.entity.ShieldEntity;
import com.dougg865.element74.registry.ModEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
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
    public ShieldEmitterItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer server) {
            ShieldEntity.closeOthers(server);
            Vec3 eye = player.getEyePosition();
            BlockHitResult hit = level.clip(new ClipContext(eye, eye.add(player.getLookAngle().scale(player.blockInteractionRange())),
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
            // En el suelo al que apuntas o, si no hay, a tus pies.
            boolean floor = hit.getType() == HitResult.Type.BLOCK && hit.getDirection() == Direction.UP;
            ShieldEntity shield = new ShieldEntity(ModEntities.SHIELD, level);
            shield.deploy(player, floor ? hit.getLocation() : player.position(), !player.getAbilities().instabuild);
            level.addFreshEntity(shield);
            shield.playSound(SoundEvents.BEACON_ACTIVATE, 1, 1.6F);
        }
        stack.consume(1, player);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("tooltip.element74.shield_emitter.deploy").withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable("tooltip.element74.shield_emitter.roll").withStyle(ChatFormatting.GRAY));
    }
}
