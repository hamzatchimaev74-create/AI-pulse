package com.example.flyvisual;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;

public class HudRenderer {
    public static void render(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;

        int screenW = mc.getWindow().getScaledWidth();
        int screenH = mc.getWindow().getScaledHeight();
        int themeColor = ModuleManager.getThemeColor();

        // 1. LowHealthVignette / HurtTint
        if ((ModuleManager.isEnabled("LowHealthVignette") && mc.player.getHealth() < 7.0f) ||
            (ModuleManager.isEnabled("HurtTint") && mc.player.hurtTime > 0)) {
            int tint = 0x45FF0000;
            ctx.fill(0, 0, screenW, 18, tint);
            ctx.fill(0, screenH - 18, screenW, screenH, tint);
            ctx.fill(0, 18, 18, screenH - 18, tint);
            ctx.fill(screenW - 18, 18, screenW, screenH - 18, tint);
        }

        // 2. Watermark + FPS + Ping + ServerInfo + Clock
        if (ModuleManager.isEnabled("Watermark")) {
            int[] pos = ConfigManager.getHudPos("Watermark", 6, 6);
            StringBuilder wm = new StringBuilder("§lFLY VISUALS");

            if (ModuleManager.isEnabled("FPSDisplay")) {
                wm.append(" §7| §f").append(mc.getCurrentFps()).append(" FPS");
            }
            if (ModuleManager.isEnabled("PingDisplay") && mc.getNetworkHandler() != null) {
                PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
                int ping = (entry != null) ? entry.getLatency() : 0;
                wm.append(" §7| §f").append(ping).append("ms");
            }
            if (ModuleManager.isEnabled("ServerInfo")) {
                String ip = mc.getCurrentServerEntry() != null ? mc.getCurrentServerEntry().address : "Singleplayer";
                wm.append(" §7| §f").append(ip);
            }
            if (ModuleManager.isEnabled("RealClock")) {
                wm.append(" §7| §f").append(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")));
            }

            String text = wm.toString();
            ctx.fill(pos[0], pos[1], pos[0] + 8 + mc.textRenderer.getWidth(text), pos[1] + 14, 0xB011111B);
            ctx.fill(pos[0], pos[1], pos[0] + 2, pos[1] + 14, themeColor);
            ctx.drawTextWithShadow(mc.textRenderer, text, pos[0] + 5, pos[1] + 3, 0xFFFFFF);
        }

        // 3. Coordinates + NetherCoords + BPSCounter
        if (ModuleManager.isEnabled("Coordinates") || ModuleManager.isEnabled("BPSCounter")) {
            int[] pos = ConfigManager.getHudPos("Coordinates", 6, screenH - 20);
            StringBuilder sb = new StringBuilder();

            if (ModuleManager.isEnabled("Coordinates")) {
                double x = mc.player.getX(), y = mc.player.getY(), z = mc.player.getZ();
                sb.append(String.format("XYZ: %.0f, %.0f, %.0f", x, y, z));
                if (ModuleManager.isEnabled("NetherCoords") && mc.world != null) {
                    boolean isNether = mc.world.getRegistryKey() == World.NETHER;
                    sb.append(isNether
                            ? String.format(" §7(OW: %.0f, %.0f)", x * 8, z * 8)
                            : String.format(" §7(Nether: %.0f, %.0f)", x / 8, z / 8));
                }
            }
            if (ModuleManager.isEnabled("BPSCounter")) {
                double bps = Math.hypot(mc.player.getX() - mc.player.prevX, mc.player.getZ() - mc.player.prevZ) * 20.0;
                if (!sb.isEmpty()) sb.append(" §7| ");
                sb.append(String.format("§b%.1f BPS", bps));
            }

            String xyz = sb.toString();
            ctx.fill(pos[0], pos[1], pos[0] + 8 + mc.textRenderer.getWidth(xyz), pos[1] + 14, 0xB011111B);
            ctx.drawTextWithShadow(mc.textRenderer, xyz, pos[0] + 4, pos[1] + 3, 0xFFFFFF);
        }

        // 4. Keystrokes + CPSCounter
        if (ModuleManager.isEnabled("Keystrokes")) {
            int[] pos = ConfigManager.getHudPos("Keystrokes", 10, 26);
            int kx = pos[0], ky = pos[1];
            drawKey(ctx, mc, "W", kx + 22, ky, 20, mc.options.forwardKey.isPressed(), themeColor);
            drawKey(ctx, mc, "A", kx, ky + 22, 20, mc.options.leftKey.isPressed(), themeColor);
            drawKey(ctx, mc, "S", kx + 22, ky + 22, 20, mc.options.backKey.isPressed(), themeColor);
            drawKey(ctx, mc, "D", kx + 44, ky + 22, 20, mc.options.rightKey.isPressed(), themeColor);
            drawKey(ctx, mc, "LMB", kx, ky + 44, 31, mc.options.attackKey.isPressed(), themeColor);
            drawKey(ctx, mc, "RMB", kx + 33, ky + 44, 31, mc.options.useKey.isPressed(), themeColor);
            drawKey(ctx, mc, "SPACE", kx, ky + 66, 64, mc.options.jumpKey.isPressed(), themeColor);

            if (ModuleManager.isEnabled("CPSCounter")) {
                String cps = "CPS: " + FlyVisualMod.leftClicks.size() + " | " + FlyVisualMod.rightClicks.size();
                ctx.fill(kx, ky + 88, kx + 64, ky + 102, 0x9011111B);
                ctx.drawCenteredTextWithShadow(mc.textRenderer, cps, kx + 32, ky + 91, 0xFFFFFF);
            }
        }

        // 5. Compass
        if (ModuleManager.isEnabled("Compass")) {
            int cx = screenW / 2;
            float yaw = MathHelper.wrapDegrees(mc.player.getYaw());
            String dir = getDirectionName(yaw);
            String compText = String.format("§7< §b§l%s §7(%.0f°) >", dir, yaw);
            ctx.fill(cx - 45, 6, cx + 45, 20, 0xA011111B);
            ctx.drawCenteredTextWithShadow(mc.textRenderer, compText, cx, 9, 0xFFFFFF);
        }

        // 6. CustomCrosshair
        if (ModuleManager.isEnabled("CrosshairCustom")) {
            int cx = screenW / 2;
            int cy = screenH / 2;
            int gap = mc.player.isSprinting() ? 5 : 3;
            int len = 4;
            ctx.fill(cx - 1, cy - 1, cx + 1, cy + 1, themeColor);
            ctx.fill(cx - gap - len, cy - 1, cx - gap, cy + 1, themeColor);
            ctx.fill(cx + gap, cy - 1, cx + gap + len, cy + 1, themeColor);
            ctx.fill(cx - 1, cy - gap - len, cx + 1, cy - gap, themeColor);
            ctx.fill(cx - 1, cy + gap, cx + 1, cy + gap + len, themeColor);
        }

        // 7. Radar
        if (ModuleManager.isEnabled("Radar") && mc.world != null) {
            int[] pos = ConfigManager.getHudPos("Radar", 6, 138);
            int size = 68;
            int cx = pos[0] + size / 2;
            int cy = pos[1] + size / 2;

            ctx.fill(pos[0], pos[1], pos[0] + size, pos[1] + size, 0xA011111B);
            ctx.fill(pos[0], pos[1], pos[0] + size, pos[1] + 2, themeColor);
            ctx.fill(cx - 1, cy - 1, cx + 1, cy + 1, 0xFFFFFFFF);

            double yawRad = Math.toRadians(mc.player.getYaw() + 180);
            for (PlayerEntity p : mc.world.getPlayers()) {
                if (p == mc.player) continue;
                double dx = p.getX() - mc.player.getX();
                double dz = p.getZ() - mc.player.getZ();
                if (Math.abs(dx) > 50 || Math.abs(dz) > 50) continue;

                double rotX = -(dx * Math.cos(yawRad) + dz * Math.sin(yawRad)) * 0.6;
                double rotY = (dx * Math.sin(yawRad) - dz * Math.cos(yawRad)) * 0.6;
                int px = (int) Math.max(pos[0] + 3, Math.min(pos[0] + size - 3, cx + rotX));
                int py = (int) Math.max(pos[1] + 3, Math.min(pos[1] + size - 3, cy + rotY));
                ctx.fill(px - 1, py - 1, px + 2, py + 2, 0xFFFF3B3B);
            }
        }

        // 8. TargetHUD
        if (ModuleManager.isEnabled("TargetHUD") && mc.targetedEntity instanceof LivingEntity target) {
            int[] pos = ConfigManager.getHudPos("TargetHUD", screenW / 2 + 15, screenH / 2 + 15);
            int tx = pos[0], ty = pos[1];
            float hp = target.getHealth();
            float pct = Math.min(1.0f, Math.max(0.0f, hp / target.getMaxHealth()));

            ctx.fill(tx, ty, tx + 120, ty + 36, 0xB011111B);
            ctx.drawTextWithShadow(mc.textRenderer, target.getName().getString(), tx + 6, ty + 5, 0xFFFFFF);
            ctx.drawTextWithShadow(mc.textRenderer, String.format("§c❤ %.1f §7(%.1fm)", hp, mc.player.distanceTo(target)), tx + 6, ty + 16, 0xFFFFFF);
            ctx.fill(tx + 6, ty + 27, tx + 114, ty + 32, 0xFF2A2A3C);
            ctx.fill(tx + 6, ty + 27, tx + 6 + (int)(108 * pct), ty + 32, themeColor);
        }

        // 9. TotemCounter & ArrowCounter
        if (ModuleManager.isEnabled("TotemCounter")) {
            int totems = countItem(mc, Items.TOTEM_OF_UNDYING);
            if (totems > 0) {
                ctx.drawItem(new ItemStack(Items.TOTEM_OF_UNDYING), screenW / 2 - 115, screenH - 20);
                ctx.drawTextWithShadow(mc.textRenderer, "§e" + totems, screenW / 2 - 99, screenH - 14, 0xFFFFFF);
            }
        }
        if (ModuleManager.isEnabled("ArrowCounter")) {
            int arrows = countItem(mc, Items.ARROW) + countItem(mc, Items.SPECTRAL_ARROW) + countItem(mc, Items.TIPPED_ARROW);
            if (arrows > 0) {
                ctx.drawItem(new ItemStack(Items.ARROW), screenW / 2 + 98, screenH - 20);
                ctx.drawTextWithShadow(mc.textRenderer, "§f" + arrows, screenW / 2 + 114, screenH - 14, 0xFFFFFF);
            }
        }

        // 10. ArmorHUD
        if (ModuleManager.isEnabled("ArmorHUD")) {
            int ax = screenW / 2 + 10;
            int ay = screenH - 56;
