package com.dougg865.element74.client;

import com.dougg865.element74.Element74;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.NoDataSpecialModelRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.util.function.Consumer;

/** Hélices del dron, aparte del modelo. Giran solo en el dron desplegado. */
public final class PropellerModel implements NoDataSpecialModelRenderer {
    private static final Identifier TEXTURE = Element74.id("textures/entity/propeller.png");
    private static final float SPEED = 41;

    @Override
    public void submit(ItemDisplayContext context, PoseStack pose, SubmitNodeCollector out, int light, int overlay, boolean foil, int outline) {
        Minecraft mc = Minecraft.getInstance();
        boolean flying = context == ItemDisplayContext.NONE && mc.level != null;
        float time = flying ? mc.level.getGameTime() % 360000 + mc.getDeltaTracker().getGameTimeDeltaPartialTick(false) : 0;
        for (int i = 0; i < 4; i++) {
            pose.pushPose();
            pose.translate((i % 2 == 0 ? 2 : 14) / 16F, 11.3F / 16, (i < 2 ? 0 : 16) / 16F);
            pose.mulPose(Axis.YP.rotationDegrees((i % 3 == 0 ? 1 : -1) * time * SPEED % 360 + 45));
            out.submitCustomGeometry(pose, RenderTypes.entityCutoutNoCull(TEXTURE), (last, vertices) -> {
                float r = 4.5F / 16;
                vertices.addVertex(last, -r, 0, -r).setColor(-1).setUv(0, 0).setOverlay(overlay).setLight(light).setNormal(last, 0, 1, 0);
                vertices.addVertex(last, -r, 0, r).setColor(-1).setUv(0, 1).setOverlay(overlay).setLight(light).setNormal(last, 0, 1, 0);
                vertices.addVertex(last, r, 0, r).setColor(-1).setUv(1, 1).setOverlay(overlay).setLight(light).setNormal(last, 0, 1, 0);
                vertices.addVertex(last, r, 0, -r).setColor(-1).setUv(1, 0).setOverlay(overlay).setLight(light).setNormal(last, 0, 1, 0);
            });
            pose.popPose();
        }
    }

    @Override
    public void getExtents(Consumer<Vector3fc> points) {
        points.accept(new Vector3f(-0.2F, 0.7F, -0.3F));
        points.accept(new Vector3f(1.2F, 0.7F, 1.3F));
    }

    public record Unbaked() implements SpecialModelRenderer.Unbaked {
        public static final MapCodec<Unbaked> CODEC = MapCodec.unit(new Unbaked());

        @Override
        public SpecialModelRenderer<?> bake(SpecialModelRenderer.BakingContext context) {
            return new PropellerModel();
        }

        @Override
        public MapCodec<Unbaked> type() {
            return CODEC;
        }
    }
}
