package com.example.flyvisual;

import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.block.Block;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.EnderChestBlock;
import net.minecraft.block.SpawnerBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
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
                circles.add(new JumpCircle(new Vec3d(mc.player.getX(), mc.player.getY(), mc.player.getZ())));
            }
            wasOnGround = mc.player.isOnGround();
        }

        if (ModuleManager.isEnabled("Trails")) {
            trailPoints.add(new Vec3d(mc.player.getX(), mc.player.getY() + 0.2, mc.player.getZ()));
            if (trailPoints.size() > 45) trailPoints.remove(0);
        } else {
            trailPoints.clear();
        }

        if (ModuleManager.isEnabled("Breadcrumbs")) {
            Vec3d pos = new Vec3d(mc.player.getX(), mc.player.getY() + 0.05, mc.player.getZ());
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

        VertexConsumerProvider consumers = context.consumers();
        if (consumers == null) return;

        int theme = ModuleManager.getThemeColor();
        int r = (theme >> 16) & 0xFF;
        int g = (theme >> 8) & 0xFF;
        int b = theme & 0xFF;

        MatrixStack matrices = context.matrices();
        Vec3d cam = context.gameRenderer().getCamera().getCameraPos();
        float tickDelta = mc.getRenderTickCounter().getTickProgress(true);
        VertexConsumer lines = consumers.getBuffer(RenderLayers.lines());

        if (ModuleManager.isEnabled("JumpCircles") && !circles.isEmpty()) {
            Iterator<JumpCircle> it = circles.iterator();
            while (it.hasNext()) {
                JumpCircle c = it.next();
                float age = (System.currentTimeMillis() - c.time) / 1000.0f;
                if (age > 1.0f) { it.remove(); continue; }
                drawCircle(matrices, lines, c.pos.x - cam.x, c.pos.y - cam.y + 0.05, c.pos.z - cam.z, age * 1.5f, r, g, b, (int)((1.0f - age) * 220));
            }
        }

        renderLineList(matrices, lines, trailPoints, cam, r, g, b, true);
        renderLineList(matrices, lines, breadcrumbs, cam, r, g, b, false);

        if (ModuleManager.isEnabled("ChinaHat") && !mc.options.getPerspective().isFirstPerson()) {
            Vec3d pPos = lerpEntityPos(mc.player, tickDelta);
            double hx = pPos.x - cam.x;
            double hy = pPos.y - cam.y + mc.player.getHeight() + 0.1;
            double hz = pPos.z - cam.z;
            drawCircle(matrices, lines, hx, hy, hz, 0.65f, r, g, b, 220);
            drawCircle(matrices, lines, hx, hy + 0.15, hz, 0.35f, r, g, b, 220);
        }

        if (ModuleManager.isEnabled("TargetESP") && mc.targetedEntity instanceof LivingEntity target) {
            Vec3d tPos = lerpEntityPos(target, tickDelta);
            double wave = (Math.sin(System.currentTimeMillis() / 250.0) + 1.0) / 2.0 * target.getHeight();
            drawCircle(matrices, lines, tPos.x - cam.x, tPos.y - cam.y + wave, tPos.z - cam.z, target.getWidth() * 0.8f, r, g, b, 240);
        }

        if (ModuleManager.isEnabled("BlockOutline") && mc.crosshairTarget instanceof BlockHitResult bhr && bhr.getType() == HitResult.Type.BLOCK) {
            Box box = new Box(bhr.getBlockPos()).offset(-cam.x, -cam.y, -cam.z);
            drawBox(matrices, lines, box, r, g, b, 255);
        }

        if (ModuleManager.isEnabled("Tracers")) {
            Vec3d look = Vec3d.fromPolar(mc.player.getPitch(tickDelta), mc.player.getYaw(tickDelta)).multiply(0.5);
            Matrix4f mat = matrices.peek().getPositionMatrix();
            for (PlayerEntity p : mc.world.getPlayers()) {
                if (p == mc.player) continue;
                Vec3d targetPos = lerpEntityPos(p, tickDelta).add(0, p.getHeight() / 2.0, 0).subtract(cam);
                addLine(lines, mat, (float)look.x, (float)look.y, (float)look.z, (float)targetPos.x, (float)targetPos.y, (float)targetPos.z, r, g, b, 200);
            }
        }

        if (ModuleManager.isEnabled("ChestESP") || ModuleManager.isEnabled("SpawnerESP")) {
            BlockPos pPos = mc.player.getBlockPos();
            for (int dx = -16; 16 >= dx; dx += 2) {
                for (int dy = -8; 8 >= dy; dy += 2) {
                    for (int dz = -16; 16 >= dz; dz += 2) {
                        BlockPos bp = pPos.add(dx, dy, dz);
                        Block block = mc.world.getBlockState(bp).getBlock();
                        boolean isChest = ModuleManager.isEnabled("ChestESP") && (block instanceof ChestBlock || block instanceof EnderChestBlock);
                        boolean isSpawner = ModuleManager.isEnabled("SpawnerESP") && (block instanceof SpawnerBlock);
                        if (isChest || isSpawner) {
                            Box box = new Box(bp).offset(-cam.x, -cam.y, -cam.z);
                            drawBox(matrices, lines, box, isSpawner ? 255 : r, isSpawner ? 50 : g, isSpawner ? 50 : b, 220);
                        }
                    }
                }
            }
        }

        if (ModuleManager.isEnabled("ChunkBorders")) {
            int cx = mc.player.getChunkPos().getStartX();
            int cz = mc.player.getChunkPos().getStartZ();
            Box chunkBox = new Box(cx, mc.player.getY() - 2, cz, cx + 16, mc.player.getY() + 10, cz + 16).offset(-cam.x, -cam.y, -cam.z);
            drawBox(matrices, lines, chunkBox, r, g, b, 180);
        }
    }

    private static Vec3d lerpEntityPos(Entity entity, float tickDelta) {
        double x = MathHelper.lerp(tickDelta, entity.lastX, entity.getX());
        double y = MathHelper.lerp(tickDelta, entity.lastY, entity.getY());
        double z = MathHelper.lerp(tickDelta, entity.lastZ, entity.getZ());
        return new Vec3d(x, y, z);
    }

    private static void renderLineList(MatrixStack matrices, VertexConsumer lines, List<Vec3d> points, Vec3d cam, int r, int g, int b, boolean fade) {
        if (2 > points.size()) return;
        Matrix4f mat = matrices.peek().getPositionMatrix();
        for (int i = 0; points.size() - 1 > i; i++) {
            Vec3d p1 = points.get(i).subtract(cam);
            Vec3d p2 = points.get(i + 1).subtract(cam);
            int alpha = fade ? (int)(((float)i / points.size()) * 220) : 200;
            addLine(lines, mat, (float)p1.x, (float)p1.y, (float)p1.z, (float)p2.x, (float)p2.y, (float)p2.z, r, g, b, alpha);
        }
    }

    private static void drawCircle(MatrixStack matrices, VertexConsumer lines, double x, double y, double z, float radius, int r, int g, int b, int a) {
        Matrix4f mat = matrices.peek().getPositionMatrix();
        for (int i = 0; 36 > i; i++) {
            double a1 = Math.toRadians(i * 10);
            double a2 = Math.toRadians((i + 1) * 10);
            addLine(lines, mat,
                    (float)(x + Math.cos(a1) * radius), (float)y, (float)(z + Math.sin(a1) * radius),
                    (float)(x + Math.cos(a2) * radius), (float)y, (float)(z + Math.sin(a2) * radius),
                    r, g, b, a);
        }
    }

    private static void drawBox(MatrixStack matrices, VertexConsumer lines, Box box, int r, int g, int b, int a) {
        Matrix4f mat = matrices.peek().getPositionMatrix();
        float x1 = (float)box.minX, y1 = (float)box.minY, z1 = (float)box.minZ;
        float x2 = (float)box.maxX, y2 = (float)box.maxY, z2 = (float)box.maxZ;
        addLine(lines, mat, x1, y1, z1, x2, y1, z1, r, g, b, a);
        addLine(lines, mat, x2, y1, z1, x2, y1, z2, r, g, b, a);
        addLine(lines, mat, x2, y1, z2, x1, y1, z2, r, g, b, a);
        addLine(lines, mat, x1, y1, z2, x1, y1, z1, r, g, b, a);
        addLine(lines, mat, x1, y2, z1, x2, y2, z1, r, g, b, a);
        addLine(lines, mat, x2, y2, z1, x2, y2, z2, r, g, b, a);
        addLine(lines, mat, x2, y2, z2, x1, y2, z2, r, g, b, a);
        addLine(lines, mat, x1, y2, z2, x1, y2, z1, r, g, b, a);
        addLine(lines, mat, x1, y1, z1, x1, y2, z1, r, g, b, a);
        addLine(lines, mat, x2, y1, z1, x2, y2, z1, r, g, b, a);
        addLine(lines, mat, x2, y1, z2, x2, y2, z2, r, g, b, a);
        addLine(lines, mat, x1, y1, z2, x1, y2, z2, r, g, b, a);
    }

    private static void addLine(VertexConsumer lines, Matrix4f mat, float x1, float y1, float z1, float x2, float y2, float z2, int r, int g, int b, int a) {
        lines.vertex(mat, x1, y1, z1).color(r, g, b, a).normal(0, 1, 0).lineWidth(2.0f);
        lines.vertex(mat, x2, y2, z2).color(r, g, b, a).normal(0, 1, 0).lineWidth(2.0f);
    }
}
