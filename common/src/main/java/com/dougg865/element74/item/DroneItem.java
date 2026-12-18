package com.dougg865.element74.item;

import com.dougg865.element74.Config;
import com.dougg865.element74.entity.DroneEntity;
import com.dougg865.element74.registry.ModEntities;
import com.dougg865.element74.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** La durabilidad del objeto es la vida del dron. Con la barra vacía está averiado y hay que repararlo. */
public class DroneItem extends Item {
    public static final int DURABILITY = 100;
    private static final int BROKEN = DURABILITY - 1;

    public DroneItem(Properties properties) {
        super(properties);
    }

    public static ItemStack withHealth(float health) {
        ItemStack stack = new ItemStack(ModItems.DRONE);
        stack.setDamageValue(Math.round(BROKEN * (1 - Math.max(0, Math.min(1, health / Config.get().droneHealth)))));
        return stack;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.getDamageValue() >= BROKEN) {
            if (!level.isClientSide) player.displayClientMessage(Component.translatable("message.element74.drone_broken"), true);
            return InteractionResultHolder.fail(stack);
        }
        if (player instanceof ServerPlayer server) {
            if (DroneEntity.of(server) != null) {
                player.displayClientMessage(Component.translatable("message.element74.drone_already_out"), true);
                return InteractionResultHolder.fail(stack);
            }
            DroneEntity drone = new DroneEntity(ModEntities.DRONE, level);
            drone.deploy(player, Config.get().droneHealth * (1 - stack.getDamageValue() / (float) BROKEN), !player.getAbilities().instabuild);
            level.addFreshEntity(drone);
            drone.playSound(SoundEvents.NOTE_BLOCK_BIT.value(), 0.8F, 1.2F);
            stack.consume(1, player);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack repair) {
        return repair.is(ModItems.WOLFRAM_PLATE);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        if (stack.getDamageValue() >= BROKEN) lines.add(Component.translatable("message.element74.drone_broken").withStyle(ChatFormatting.RED));
        lines.add(Component.translatable("tooltip.element74.drone.deploy", Component.keybind("key.element74.drone")).withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable("tooltip.element74.drone.token", Component.keybind("key.element74.drone")).withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable("tooltip.element74.drone.mine", Component.keybind("key.element74.drone")).withStyle(ChatFormatting.GRAY));
    }
}
