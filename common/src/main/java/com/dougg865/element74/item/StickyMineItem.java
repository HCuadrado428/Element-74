package com.dougg865.element74.item;

import com.dougg865.element74.entity.MineManager;
import com.dougg865.element74.entity.StickyMineEntity;
import com.dougg865.element74.registry.ModEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class StickyMineItem extends Item {
    public StickyMineItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown()) {
            if (player instanceof ServerPlayer server) MineManager.detonateAll(server);
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        if (player instanceof ServerPlayer server) {
            MineManager.makeRoom(server);
            StickyMineEntity mine = new StickyMineEntity(ModEntities.STICKY_MINE, level);
            mine.throwFrom(player, !player.getAbilities().instabuild);
            // Con algo a mano se pega ahí; si no, sale en arco.
            boolean placed = mine.placeWhereLooking(player);
            level.addFreshEntity(mine);
            if (!placed) level.playSound(null, player.blockPosition(), SoundEvents.SNOWBALL_THROW, SoundSource.PLAYERS, 0.6F, 0.7F);
        }
        stack.consume(1, player);
        player.getCooldowns().addCooldown(this, 8);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("tooltip.element74.sticky_mine.throw").withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable("tooltip.element74.sticky_mine.detonate", Component.keybind("key.element74.detonate")).withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable("tooltip.element74.sticky_mine.chain", Component.keybind("key.element74.detonate")).withStyle(ChatFormatting.GRAY));
    }
}
