package com.dougg865.element74.item;

import java.util.function.Consumer;
import net.minecraft.world.item.component.TooltipDisplay;
import com.dougg865.element74.registry.ModSounds;
import com.dougg865.element74.entity.ShieldEntity;
import com.dougg865.element74.registry.ModEntities;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;


public class ShieldEmitterItem extends Item {
    public ShieldEmitterItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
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
            shield.playSound(ModSounds.SHIELD_ON, 1, 1);
        }
        stack.consume(1, player);
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
        ItemTooltip.append(lines, "shield_emitter",
                ItemTooltip.line("shield_emitter", "deploy"),
                ItemTooltip.line("shield_emitter", "roll"));
    }
}
