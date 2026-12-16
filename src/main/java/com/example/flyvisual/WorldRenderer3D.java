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
import net.minecraft.util.math.RotationAxis;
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
        private static final List<JumpCircle> killEffects = new ArrayList<>();

    public static void addKillEffect(Vec3d pos) {
        killEffects.add(new JumpCircle(pos));
    }
        if (!killEffects.isEmpty()) {
            Iterator<JumpCircle> kit = killEffects.iterator();
            Matrix4f kMat = matrices.peek().getPositionMatrix();
            while (kit.hasNext()) {
                JumpCircle k = kit.next();
                float age = (System.currentTimeMillis() - k.time) / 1200.0f;
                if (age > 1.0f) { kit.remove(); continue; }
                float ease = 1.0f - (float) Math.pow(1.0f - age, 3);
                int alpha = (int) ((1.0f - age) * 255);
                double kx = k.pos.x - cam.x;
                double ky = k.pos.y - cam.y;
                double kz = k.pos.z - cam.z;

                drawCircle(matrices, lines, kx, ky + ease * 2.2, kz, ease * 1.6f, r, g, b, alpha, 3.2f);
                drawCircle(matrices, lines, kx, ky + ease * 1.4, kz, ease * 1.1f, 255, 255, 255, (int) (alpha * 0.85f), 2.2f);
                drawCircle(matrices, lines, kx, ky + 0.1, kz, ease * 2.0f, r, g, b, (int) (alpha * 0.6f), 2.0f);

                for (int i = 0; i != 12; i++) {
                    double ang = Math.toRadians(i * 30 + age * 180);
                    float rx = (float) (kx + Math.cos(ang) * (0.25 + ease * 0.5));
                    float rz = (float) (kz + Math.sin(ang) * (0.25 + ease * 0.5));
                    addLine(lines, kMat, rx, (float) ky, rz, rx, (float) (ky + 4.5f * (1.0f - age * 0.4f)), rz, r, g, b, (int) (alpha * 0.7f), 2.5f);
                }
            }
        }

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
            trailPoints.add(new Vec3d(mc.player.getX(), mc.player.getY() + 0.1, mc.player.getZ()));
            if (trailPoints.size() > 60) trailPoints.remove(0);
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
                float age = (System.currentTimeMillis() - c.time) / 1100.0f;
                if (age > 1.0f) { it.remove(); continue; }
                float ease = 1.0f - (float) Math.pow(1.0f - age, 3);
                int alpha = (int) ((1.0f - age) * 255);
                double cx = c.pos.x - cam.x;
                double cy = c.pos.y - cam.y + 0.03;
                double cz = c.pos.z - cam.z;
                drawCircle(matrices, lines, cx, cy, cz, ease * 1.4f, r, g, b, alpha, 3.0f);
                drawCircle(matrices, lines, cx, cy, cz, ease * 0.95f, 255, 255, 255, (int) (alpha * 0.7f), 1.8f);
            }
        }

        if (ModuleManager.isEnabled("Trails") && trailPoints.size() > 2) {
            Matrix4f mat = matrices.peek().getPositionMatrix();
            for (int i = 0; trailPoints.size() - 1 > i; i++) {
                float progress = (float) i / trailPoints.size();
                int alpha = (int) (progress * 235);
                Vec3d p1 = trailPoints.get(i).subtract(cam);
                Vec3d p2 = trailPoints.get(i + 1).subtract(cam);
                for (float h = 0.0f; 1.4f >= h; h += 0.28f) {
                    addLine(lines, mat,
                            (float) p1.x, (float) p1.y + h, (float) p1.z,
                            (float) p2.x, (float) p2.y + h, (float) p2.z,
                            r, g, b, (int) (alpha * (1.0f - h * 0.35f)), 2.5f);
                }
            }
        }

        renderLineList(matrices, lines, breadcrumbs, cam, r, g, b, false);

        if (ModuleManager.isEnabled("ChinaHat") && !mc.options.getPerspective().isFirstPerson()) {
            Vec3d pPos = lerpEntityPos(mc.player, tickDelta);
            matrices.push();
            matrices.translate(pPos.x - cam.x, pPos.y - cam.y + mc.player.getHeight() + (mc.player.isSneaking() ? -0.15 : 0.05), pPos.z - cam.z);
            float yaw = MathHelper.lerp(tickDelta, mc.player.lastYaw, mc.player.getYaw());
            float pitch = MathHelper.lerp(tickDelta, mc.player.lastPitch, mc.player.getPitch());
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-yaw));
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(pitch * 0.35f));

            Matrix4f mat = matrices.peek().getPositionMatrix();
            float radius = 0.62f;
            float height = 0.34f;
            int segments = 72;

            for (int i = 0; segments > i; i++) {
                double a1 = Math.toRadians((360.0 / segments) * i);
                double a2 = Math.toRadians((360.0 / segments) * (i + 1));
                float x1 = (float) (Math.cos(a1) * radius);
                float z1 = (float) (Math.sin(a1) * radius);
                float x2 = (float) (Math.cos(a2) * radius);
                float z2 = (float) (Math.sin(a2) * radius);

                addLine(lines, mat, 0, height, 0, x1, 0, z1, r, g, b, 175, 2.2f);
                addLine(lines, mat, x1, 0, z1, x2, 0, z2, 255, 255, 255, 240, 3.0f);
            }
            matrices.pop();
        }

        if (ModuleManager.isEnabled("TargetESP") && mc.targetedEntity instanceof LivingEntity target) {
            Vec3d tPos = lerpEntityPos(target, tickDelta);
            double wave = (Math.sin(System.currentTimeMillis() / 250.0) + 1.0) / 2.0 * target.getHeight();
            drawCircle(matrices, lines, tPos.x - cam.x, tPos.y - cam.y + wave, tPos.z - cam.z, target.getWidth() * 0.8f, r, g, b, 240, 2.5f);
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
                addLine(lines, mat, (float) look.x, (float) look.y, (float) look.z, (float) targetPos.x, (float) targetPos.y, (float) targetPos.z, r, g, b, 200, 1.8f);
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
