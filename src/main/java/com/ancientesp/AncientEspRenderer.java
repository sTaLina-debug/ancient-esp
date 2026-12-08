package com.ancientesp;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

public class AncientEspRenderer {

    private static final float R = 1.0f, G = 0.55f, B = 0.0f, A = 1.0f;
    private static final float BEAM_HEIGHT = 12.0f;

    public static void render(WorldRenderContext ctx) {
        if (!AncientEspClient.enabled || AncientEspClient.found.isEmpty()) return;

        MatrixStack m = ctx.matrixStack();
        Vec3d cam = ctx.camera().getPos();
        m.push();
        m.translate(-cam.x, -cam.y, -cam.z);

        VertexConsumerProvider.Immediate consumers = MinecraftClient.getInstance()
            .getBufferBuilders().getEntityVertexConsumers();
        VertexConsumer buf = consumers.getBuffer(RenderLayer.getLines());

        RenderSystem.disableDepthTest();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        MatrixStack.Entry entry = m.peek();
        Matrix4f mat = entry.getPositionMatrix();

        for (BlockPos p : AncientEspClient.found) {
            float x = p.getX() + 0.5f, z = p.getZ() + 0.5f;
            float y1 = p.getY() + 0.5f;
            float y2 = y1 + BEAM_HEIGHT;
            line(buf, entry, mat, x, y1, z, x, y2, z);
            float s = 0.4f;
            line(buf, entry, mat, x - s, y2, z, x + s, y2, z);
            line(buf, entry, mat, x, y2, z - s, x, y2, z + s);
        }

        consumers.draw(RenderLayer.getLines());
        RenderSystem.disableBlend();
        RenderSystem.enableDepthTest();
        m.pop();
    }

    private static void line(VertexConsumer buf, MatrixStack.Entry e, Matrix4f mat,
                             float x1, float y1, float z1, float x2, float y2, float z2) {
        float nx = x2 - x1, ny = y2 - y1, nz = z2 - z1;
        float len = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
        if (len > 0) { nx /= len; ny /= len; nz /= len; }
        buf.vertex(mat, x1, y1, z1).color(R, G, B, A).normal(e, nx, ny, nz);
        buf.vertex(mat, x2, y2, z2).color(R, G, B, A).normal(e, nx, ny, nz);
    }
}
