package com.dougg865.element74.client;

import com.dougg865.element74.Element74;
import com.dougg865.element74.entity.ShieldEntity;
import com.dougg865.element74.registry.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class ShieldRenderer extends EntityRenderer<ShieldEntity> {
    private static final ResourceLocation TEXTURE = Element74.id("textures/entity/shield.png");
    private static final int SLICES = 24;
    private static final int STACKS = 12;
    private final ItemRenderer items;
    private ItemStack emitter;

    public ShieldRenderer(EntityRendererProvider.Context context) {
        super(context);
        items = context.getItemRenderer();
    }

    @Override
    public void render(ShieldEntity shield, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        if (emitter == null) emitter = new ItemStack(ModItems.SHIELD_EMITTER);
        float time = shield.tickCount + partialTick;

        pose.pushPose();
        boolean centered = shield.isRolling() || shield.isFloating();
        if (centered) pose.translate(0, 1 + (shield.isRolling() ? 0 : Mth.sin(time * 0.1F) * 0.06F), 0);
        pose.mulPose(rollAxis(shield, partialTick));
        if (!centered) pose.translate(0, 0.45, 0);
        pose.scale(0.9F, 0.9F, 0.9F);
        // Saca las garras, enciende el núcleo y entonces se abre la bola.
        Unfold.prongs = Unfold.spring(time / 6);
        Unfold.core = Unfold.spring((time - 3) / 6) * (1 + 0.06F * Mth.sin(time * 0.35F));
        Unfold.coreSpin = time * 4 % 360;
        items.renderStatic(emitter, ItemDisplayContext.NONE, light, OverlayTexture.NO_OVERLAY, pose, buffers, shield.level(), shield.getId());
        Unfold.reset();
        pose.popPose();
        // La burbuja es luz: si diera sombra, con shaders se quedaría a oscuras por dentro.
        if (ShaderPacks.drawingShadows()) return;

        float open = Mth.clamp((time - 4) / 8, 0, 1);
        float radius = (float) ShieldEntity.RADIUS * (1 - (1 - open) * (1 - open));
        float strength = 0.35F + 0.65F * shield.health();
        int alpha = (int) (255 * Math.min(1, strength + shield.flash(partialTick) * 0.6F));
        if (shield.isEnding()) alpha = (int) (alpha * (0.35F + 0.65F * Math.abs(Mth.cos(time * Mth.PI / 10))));
        // Desde dentro, muy tenue: tiene que dejar ver y apuntar.
        if (shield.contains(entityRenderDispatcher.camera.getPosition())) alpha = alpha * 3 / 10;
        pose.pushPose();
        pose.translate(0, 1, 0);
        pose.mulPose(rollAxis(shield, partialTick));
        pose.mulPose(Axis.YP.rotationDegrees(time * 0.6F % 360));
        sphere(pose.last(), buffers.getBuffer(RenderType.entityTranslucentEmissive(TEXTURE)), radius, tint(shield.health(), alpha));
        pose.popPose();
        super.render(shield, yaw, partialTick, pose, buffers, light);
    }

    /** Cuanto menos aguante le queda, más rojo. */
    private static int tint(float health, int alpha) {
        return FastColor.ARGB32.color(alpha, 255, (int) (255 * Mth.clamp(0.25F + health, 0, 1)), (int) (255 * Mth.clamp(health * 1.2F, 0, 1)));
    }

    /** Al rodar gira sobre el eje perpendicular al avance, según lo recorrido. */
    private static org.joml.Quaternionf rollAxis(ShieldEntity shield, float partialTick) {
        if (!shield.isRolling()) return new org.joml.Quaternionf();
        double dx = shield.getX() - shield.xOld;
        double dz = shield.getZ() - shield.zOld;
        double length = Math.sqrt(dx * dx + dz * dz);
        if (length < 1.0E-3) return new org.joml.Quaternionf();
        float angle = (shield.tickCount + partialTick) * 0.19F;
        return new org.joml.Quaternionf().rotateAxis(angle, (float) (dz / length), 0, (float) (-dx / length));
    }

    private static void sphere(PoseStack.Pose pose, VertexConsumer out, float radius, int color) {
        for (int i = 0; i < STACKS; i++) {
            for (int j = 0; j < SLICES; j++) {
                vertex(pose, out, radius, i, j, color);
                vertex(pose, out, radius, i + 1, j, color);
                vertex(pose, out, radius, i + 1, j + 1, color);
                vertex(pose, out, radius, i, j + 1, color);
            }
        }
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer out, float radius, int stack, int slice, int color) {
        float v = stack / (float) STACKS;
        float u = slice / (float) SLICES;
        float ring = Mth.sin(v * Mth.PI);
        float x = ring * Mth.cos(u * Mth.TWO_PI);
        float y = Mth.cos(v * Mth.PI);
        float z = ring * Mth.sin(u * Mth.TWO_PI);
        out.addVertex(pose, x * radius, y * radius, z * radius).setColor(color).setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0, 1, 0);
    }

    @Override
    public boolean shouldRender(ShieldEntity shield, Frustum frustum, double x, double y, double z) {
        return shield.shouldRender(x, y, z) && frustum.isVisible(shield.getBoundingBoxForCulling());
    }

    @Override
    public ResourceLocation getTextureLocation(ShieldEntity shield) {
        return TEXTURE;
    }
}
