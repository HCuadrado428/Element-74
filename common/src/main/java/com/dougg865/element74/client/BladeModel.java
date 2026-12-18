package com.dougg865.element74.client;

import com.dougg865.element74.registry.ModEnchantments;
import com.dougg865.element74.registry.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.util.function.Consumer;

/** Disco del lanzasierras: va aparte del modelo para que pueda girar. El dato es si lleva la BFS. */
public final class BladeModel implements SpecialModelRenderer<Boolean> {
    private ItemStackRenderState blade;

    @Override
    public Boolean extractArgument(ItemStack stack) {
        return stack.getEnchantments().keySet().stream().anyMatch(enchantment -> enchantment.is(ModEnchantments.BFS));
    }

    @Override
    public void submit(Boolean big, ItemDisplayContext context, PoseStack pose, SubmitNodeCollector out, int light, int overlay, boolean foil, int outline) {
        float size = context.firstPerson() ? BladeSpin.loaded() : 1;
        if (size <= 0) return;
        if (big != null && big) size *= 1.4F;
        Minecraft mc = Minecraft.getInstance();
        if (blade == null) {
            blade = new ItemStackRenderState();
            mc.getItemModelResolver().updateForTopItem(blade, new ItemStack(ModItems.SAW_BLADE), ItemDisplayContext.NONE, null, null, 0);
        }
        pose.pushPose();
        pose.translate(8 / 16F, 9 / 16F, -3 / 16F);
        if (context.firstPerson()) pose.mulPose(Axis.YP.rotationDegrees(BladeSpin.inHand(mc.getDeltaTracker().getGameTimeDeltaPartialTick(false))));
        pose.scale(size, 1, size);
        blade.submit(pose, out, light, overlay, outline);
        pose.popPose();
    }

    @Override
    public void getExtents(Consumer<Vector3fc> points) {
        points.accept(new Vector3f(0, 0.5F, -0.7F));
        points.accept(new Vector3f(1, 0.6F, 0.35F));
    }

    public record Unbaked() implements SpecialModelRenderer.Unbaked {
        public static final MapCodec<Unbaked> CODEC = MapCodec.unit(new Unbaked());

        @Override
        public SpecialModelRenderer<?> bake(SpecialModelRenderer.BakingContext context) {
            return new BladeModel();
        }

        @Override
        public MapCodec<Unbaked> type() {
            return CODEC;
        }
    }
}
