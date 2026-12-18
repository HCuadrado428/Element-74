package com.dougg865.element74.client;

import org.joml.Quaternionf;
import net.minecraft.world.phys.AABB;
import net.minecraft.util.ARGB;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import com.dougg865.element74.Element74;
import com.dougg865.element74.entity.ShieldEntity;
import com.dougg865.element74.registry.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class ShieldRenderer extends EntityRenderer<ShieldEntity, ShieldRenderer.State> {
    private static final Identifier TEXTURE = Element74.id("textures/entity/shield.png");
    private static final int SLICES = 24;
    private static final int STACKS = 12;
    private final ItemModelResolver models;
    private ItemStack emitter;

    public ShieldRenderer(EntityRendererProvider.Context context) {
        super(context);
        models = context.getItemModelResolver();
    }

    static final class State extends ItemEntityState {
        boolean rolling;
        Quaternionf roll;
        float radius;
        int alpha;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(ShieldEntity shield, State state, float partialTick) {
        super.extractRenderState(shield, state, partialTick);
        if (emitter == null) emitter = new ItemStack(ModItems.SHIELD_EMITTER);
        models.updateForNonLiving(state.item, emitter, ItemDisplayContext.NONE, shield);
        float time = shield.tickCount + partialTick;
        state.rolling = shield.isRolling();
        state.roll = rollAxis(shield, partialTick);
        float open = Math.min(1, time / 7);
        state.radius = (float) ShieldEntity.RADIUS * (1 - (1 - open) * (1 - open));
        float strength = 0.35F + 0.65F * shield.health();
        int alpha = (int) (255 * Math.min(1, strength + shield.flash(partialTick) * 0.6F));
        if (shield.isEnding()) alpha = (int) (alpha * (0.35F + 0.65F * Math.abs(Mth.cos(time * Mth.PI / 10))));
        // Desde dentro, muy tenue: tiene que dejar ver y apuntar.
        if (shield.contains(Minecraft.getInstance().gameRenderer.getMainCamera().position())) alpha = alpha * 3 / 10;
        state.alpha = alpha;
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector out, CameraRenderState camera) {
        pose.pushPose();
        if (state.rolling) pose.translate(0, 1, 0);
        pose.mulPose(state.roll);
        if (!state.rolling) pose.translate(0, 0.45, 0);
        pose.scale(0.9F, 0.9F, 0.9F);
        state.item.submit(pose, out, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        pose.popPose();
        // La burbuja es luz: si diera sombra, con shaders se quedaría a oscuras por dentro.
        if (ShaderPacks.drawingShadows()) return;

        pose.pushPose();
        pose.translate(0, 1, 0);
        pose.mulPose(state.roll);
        pose.mulPose(Axis.YP.rotationDegrees(state.ageInTicks * 0.6F % 360));
        float radius = state.radius;
        int color = ARGB.color(state.alpha, 255, 255, 255);
        out.submitCustomGeometry(pose, RenderTypes.eyes(TEXTURE), (last, vertices) -> sphere(last, vertices, radius, color));
        pose.popPose();
        super.submit(state, pose, out, camera);
    }

    /** Al rodar gira sobre el eje perpendicular al avance, según lo recorrido. */
    private static Quaternionf rollAxis(ShieldEntity shield, float partialTick) {
        if (!shield.isRolling()) return new Quaternionf();
        double dx = shield.getX() - shield.xOld;
        double dz = shield.getZ() - shield.zOld;
        double length = Math.sqrt(dx * dx + dz * dz);
        if (length < 1.0E-3) return new Quaternionf();
        float angle = (shield.tickCount + partialTick) * 0.19F;
        return new Quaternionf().rotateAxis(angle, (float) (dz / length), 0, (float) (-dx / length));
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
        // Y las mismas caras hacia fuera, después, para que el fondo quede detrás.
        for (int i = 0; i < STACKS; i++) {
            for (int j = 0; j < SLICES; j++) {
                vertex(pose, out, radius, i, j + 1, color);
                vertex(pose, out, radius, i + 1, j + 1, color);
                vertex(pose, out, radius, i + 1, j, color);
                vertex(pose, out, radius, i, j, color);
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
    protected AABB getBoundingBoxForCulling(ShieldEntity shield) {
        return shield.getBoundingBoxForCulling();
    }
}
