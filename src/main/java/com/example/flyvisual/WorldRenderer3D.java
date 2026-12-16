package com.example.flyvisual;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.block.Block;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.EnderChestBlock;
import net.minecraft.block.SpawnerBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class WorldRenderer3D {
    private static final List<JumpCircle> circles = new ArrayList<>();
    private static final List<Vec3d> trailPoints = new ArrayList<>();
    private static final List<Vec3d> breadcrumbs = new ArrayList<>();
    private static boolean wasOnGround = true;

    private static class JumpCircle {
        final Vec3d pos;
        final long time = System.currentTimeMillis();
        JumpCircle(Vec3d pos) { this.pos = pos; }
    }

    public static void onTick(MinecraftClient mc) {
        if (mc.player == null) return;

        if (ModuleManager.isEnabled("JumpCircles")) {
            if (wasOnGround && !mc.player.isOnGround() && mc.player.getVelocity().y > 0) {
                circles.add(new JumpCircle(mc.player.getPos()));
            }
            wasOnGround = mc.player.isOnGround();
        }

        if (ModuleManager.isEnabled("Trails")) {
            trailPoints.add(mc.player.getPos().add(0, 0.2, 0));
            if (trailPoints.size() > 45) trailPoints.remove(0);
        } else {
            trailPoints.clear();
        }

        if (ModuleManager.isEnabled("Breadcrumbs")) {
            Vec3d pos = mc.player.getPos().add(0, 0.05, 0);
            if (breadcrumbs.isEmpty() || breadcrumbs.get(breadcrumbs.size() - 1).distanceTo(pos) > 0.35) {
                breadcrumbs.add(pos);
                if (breadcrumbs.size() > 300) breadcrumbs.remove(0);
            }
        } else {
            breadcrumbs.clear();
        }
    }

    public static void render(WorldRenderContext context) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;

        int theme = ModuleManager.getThemeColor();
        int r = (theme >> 16) & 0xFF;
        int g = (theme >> 8) & 0xFF;
        int b = theme & 0xFF;

        MatrixStack matrices = context.matrixStack();
        Vec3d cam = context.camera().getPos();
        float tickDelta = context.tickCounter().getTickDelta(true);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        Tessellator tessellator = Tessellator.getInstance();

        if (ModuleManager.isEnabled("JumpCircles") && !circles.isEmpty()) {
            Iterator<JumpCircle> it = circles.iterator();
            while (it.hasNext()) {
                JumpCircle c = it.next();
                float age = (System.currentTimeMillis() - c.time) / 1000.0f;
                if (age > 1.0f) { it.remove(); continue; }
                drawCircle(matrices, tessellator, c.pos.x - cam.x, c.pos.y - cam.y + 0.05, c.pos.z - cam.z, age * 1.5f, r, g, b, (int)((1.0f - age) * 200));
            }
        }

        renderLineList(matrices, tessellator, trailPoints, cam, r, g, b, true);
        renderLineList(matrices, tessellator, breadcrumbs, cam, r, g, b, false);

        if (ModuleManager.isEnabled("ChinaHat") && !mc.options.getPerspective().isFirstPerson()) {
            Vec3d pPos = mc.player.getLerpedPos(tickDelta);
            matrices.push();
            matrices.translate(pPos.x - cam.x, pPos.y - cam.y + mc.player.getHeight() + 0.1, pPos.z - cam.z);
            Matrix4f mat = matrices.peek().getPositionMatrix();
            BufferBuilder buf = tessellator.begin(VertexFormat.DrawMode.TRIANGLE_FAN, VertexFormats.POSITION_COLOR);
            buf.vertex(mat, 0, 0.35f, 0).color(r, g, b, 190);
            for (int i = 0; i <= 36; i++) {
                double angle = Math.toRadians(i * 10);
                buf.vertex(mat, (float)(Math.cos(angle) * 0.65), 0, (float)(Math.sin(angle) * 0.65)).color(r, g, b, 110);
            }
            BufferRenderer.drawWithGlobalProgram(buf.end());
            matrices.pop();
        }

        if (ModuleManager.isEnabled("TargetESP") && mc.targetedEntity instanceof LivingEntity target) {
            Vec3d tPos = target.getLerpedPos(tickDelta);
            double wave = (Math.sin(System.currentTimeMillis() / 250.0) + 1.0) / 2.0 * target.getHeight();
            drawCircle(matrices, tessellator, tPos.x - cam.x, tPos.y - cam.y + wave, tPos.z - cam.z, target.getWidth() * 0.8f, r, g, b, 230);
        }

        if (ModuleManager.isEnabled("BlockOutline") && mc.crosshairTarget instanceof BlockHitResult bhr && bhr.getType() == HitResult.Type.BLOCK) {
            Box box = new Box(bhr.getBlockPos()).offset(-cam.x, -cam.y, -cam.z);
            drawBox(matrices, tessellator, box, r, g, b, 255);
        }

        if (ModuleManager.isEnabled("Tracers")) {
            Vec3d look = Vec3d.fromPolar(mc.player.getPitch(tickDelta), mc.player.getYaw(tickDelta)).multiply(0.5);
            Matrix4f mat = matrices.peek().getPositionMatrix();
            for (PlayerEntity p : mc.world.getPlayers()) {
                if (p == mc.player) continue;
                Vec3d targetPos = p.getLerpedPos(tickDelta).add(0, p.getHeight() / 2.0, 0).subtract(cam);
                BufferBuilder buf = tessellator.begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);
                buf.vertex(mat, (float)look.x, (float)look.y, (float)look.z).color(r, g, b, 180);
                buf.vertex(mat, (float)targetPos.x, (float)targetPos.y, (float)targetPos.z).color(r, g, b, 180);
                BufferRenderer.drawWithGlobalProgram(buf.end());
            }
        }

        if (ModuleManager.isEnabled("ChestESP") || ModuleManager.isEnabled("SpawnerESP")) {
            BlockPos pPos = mc.player.getBlockPos();
            for (int dx = -16; dx <= 16; dx += 2) {
                for (int dy = -8; dy <= 8; dy += 2) {
                    for (int dz = -16; dz <= 16; dz += 2) {
                        BlockPos bp = pPos.add(dx, dy, dz);
                        Block block = mc.world.getBlockState(bp).getBlock();
                        boolean isChest = ModuleManager.isEnabled("ChestESP") && (block instanceof ChestBlock || block instanceof EnderChestBlock);
                        boolean isSpawner = ModuleManager.isEnabled("SpawnerESP") && (block instanceof SpawnerBlock);
                        if (isChest || isSpawner) {
                            Box box = new Box(bp).offset(-cam.x, -cam.y, -cam.z);
                            drawBox(matrices, tessellator, box, isSpawner ? 255 : r, isSpawner ? 50 : g, isSpawner ? 50 : b, 200);
                        }
                    }
                }
            }
        }

        if (ModuleManager.isEnabled("ChunkBorders")) {
            int cx = mc.player.getChunkPos().getStartX();
            int cz = mc.player.getChunkPos().getStartZ();
            Box chunkBox = new Box(cx, mc.player.getY() - 2, cz, cx + 16, mc.player.getY() + 10, cz + 16).offset(-cam.x, -cam.y, -cam.z);
            drawBox(matrices, tessellator, chunkBox, r, g, b, 150);
        }

        RenderSystem.enableDepthTest();
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    private static void renderLineList(MatrixStack matrices, Tessellator tess, List<Vec3d> points, Vec3d cam, int r, int g, int b, boolean fade) {
        if (points.size() < 2) return;
        matrices.push();
        matrices.translate(-cam.x, -cam.y, -cam.z);
        Matrix4f mat = matrices.peek().getPositionMatrix();
        BufferBuilder buf = tess.begin(VertexFormat.DrawMode.DEBUG_LINE_STRIP, VertexFormats.POSITION_COLOR);
        for (int i = 0; i < points.size(); i++) {
            Vec3d p = points.get(i);
            int alpha = fade ? (int)(((float)i / points.size()) * 220) : 180;
            buf.vertex(mat, (float)p.x, (float)p.y, (float)p.z).color(r, g, b, alpha);
        }
        BufferRenderer.drawWithGlobalProgram(buf.end());
        matrices.pop();
    }

    private static void drawCircle(MatrixStack matrices, Tessellator tess, double x, double y, double z, float radius, int r, int g, int b, int a) {
        matrices.push();
        matrices.translate(x, y, z);
        Matrix4f mat = matrices.peek().getPositionMatrix();
        BufferBuilder buf = tess.begin(VertexFormat.DrawMode.DEBUG_LINE_STRIP, VertexFormats.POSITION_COLOR);
        for (int i = 0; i <= 36; i++) {
            double angle = Math.toRadians(i * 10);
            buf.vertex(mat, (float)(Math.cos(angle) * radius), 0, (float)(Math.sin(angle) * radius)).color(r, g, b, a);
        }
        BufferRenderer.drawWithGlobalProgram(buf.end());
        matrices.pop();
    }

    private static void drawBox(MatrixStack matrices, Tessellator tess, Box box, int r, int g, int b, int a) {
        matrices.push();
        Matrix4f mat = matrices.peek().getPositionMatrix();
        BufferBuilder buf = tess.begin(VertexFormat.DrawMode.DEBUG_LINE_STRIP, VertexFormats.POSITION_COLOR);
        float x1 = (float)box.minX, y1 = (float)box.minY, z1 = (float)box.minZ;
        float x2 = (float)box.maxX, y2 = (float)box.maxY, z2 = (float)box.maxZ;
        buf.vertex(mat, x1, y1, z1).color(r, g, b, a);
        buf.vertex(mat, x2, y1, z1).color(r, g, b, a);
        buf.vertex(mat, x2, y1, z2).color(r, g, b, a);
        buf.vertex(mat, x1, y1, z2).color(r, g, b, a);
        buf.vertex(mat, x1, y1, z1).color(r, g, b, a);
        buf.vertex(mat, x1, y2, z1).color(r, g, b, a);
        buf.vertex(mat, x2, y2, z1).color(r, g, b, a);
        buf.vertex(mat, x2, y2, z2).color(r, g, b, a);
        buf.vertex(mat, x1, y2, z2).color(r, g, b, a);
        buf.vertex(mat, x1, y2, z1).color(r, g, b, a);
        BufferRenderer.drawWithGlobalProgram(buf.end());
        matrices.pop();
    }
}
