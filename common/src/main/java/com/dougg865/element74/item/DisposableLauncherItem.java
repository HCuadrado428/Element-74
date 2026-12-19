package com.dougg865.element74.item;

import com.dougg865.element74.network.ShotPayload;
import net.minecraft.stats.Stats;
import com.dougg865.element74.entity.RocketEntity;
import com.dougg865.element74.network.ImpactPayload;
import com.dougg865.element74.registry.ModEntities;
import com.dougg865.element74.registry.ModSounds;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** Un tubo, un tiro. Se despliega al mantener, dispara al soltar y se rompe. */
public class DisposableLauncherItem extends Item {
    public static final int DEPLOY_TICKS = 10;
    private static final int USE_TICKS = 72000;
    private final RocketEntity.Load load;

    public DisposableLauncherItem(RocketEntity.Load load, Properties properties) {
        super(properties);
        this.load = load;
    }

    /** De 0, plegado, a 1, listo. */
    public static float deployed(LivingEntity entity, float partialTick) {
        if (!entity.isUsingItem() || !(entity.getUseItem().getItem() instanceof DisposableLauncherItem)) return 0;
        return Math.min(1, (entity.getTicksUsingItem() + partialTick) / DEPLOY_TICKS);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        level.playSound(player, player.blockPosition(), ModSounds.TUBE_DEPLOY, SoundSource.PLAYERS, 0.8F, 1);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return USE_TICKS;
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        if (USE_TICKS - timeLeft < DEPLOY_TICKS || !(entity instanceof Player shooter)) return;
        ShotPayload.fired(shooter, ShotPayload.ROCKET, entity.getUsedItemHand());
        if (!(entity instanceof ServerPlayer player)) return;
        RocketEntity rocket = new RocketEntity(ModEntities.ROCKET, level);
        rocket.shootFrom(player, load);
        level.addFreshEntity(rocket);
        level.playSound(null, player.blockPosition(), ModSounds.ROCKET_SHOOT, SoundSource.PLAYERS, 1.5F, 1);
        ImpactPayload.send(player, 0.35F);
        if (player.getAbilities().instabuild) return;
        // Se parte como una herramienta gastada. El aviso va antes, para que se vean sus trozos.
        player.onEquippedItemBroken(this, LivingEntity.getSlotForHand(player.getUsedItemHand()));
        player.awardStat(Stats.ITEM_BROKEN.get(this));
        stack.shrink(1);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        ItemTooltip.append(lines, BuiltInRegistries.ITEM.getKey(this).getPath(),
                ItemTooltip.line("disposable", "fire"));
    }
}
