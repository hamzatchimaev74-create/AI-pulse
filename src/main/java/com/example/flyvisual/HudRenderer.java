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

        if ((ModuleManager.isEnabled("LowHealthVignette") && 7.0f > mc.player.getHealth()) ||
            (ModuleManager.isEnabled("HurtTint") && mc.player.hurtTime > 0)) {
            int tint = 0x45FF0000;
            ctx.fill(0, 0, screenW, 18, tint);
            ctx.fill(0, screenH - 18, screenW, screenH, tint);
            ctx.fill(0, 18, 18, screenH - 18, tint);
            ctx.fill(screenW - 18, 18, screenW, screenH - 18, tint);
        }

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

        if (ModuleManager.isEnabled("Compass")) {
            int cx = screenW / 2;
            float yaw = MathHelper.wrapDegrees(mc.player.getYaw());
            String dir = getDirectionName(yaw);
            String compText = String.format("§7< §b§l%s §7(%.0f°) >", dir, yaw);
            ctx.fill(cx - 45, 6, cx + 45, 20, 0xA011111B);
            ctx.drawCenteredTextWithShadow(mc.textRenderer, compText, cx, 9, 0xFFFFFF);
        }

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

                if (ModuleManager.isEnabled("ArmorHUD")) {
            int ax = screenW / 2 + 10;
            int ay = screenH - 56;
            net.minecraft.entity.EquipmentSlot[] slots = {
                net.minecraft.entity.EquipmentSlot.FEET,
                net.minecraft.entity.EquipmentSlot.LEGS,
                net.minecraft.entity.EquipmentSlot.CHEST,
                net.minecraft.entity.EquipmentSlot.HEAD
            };
            for (net.minecraft.entity.EquipmentSlot slot : slots) {
                ItemStack stack = mc.player.getEquippedStack(slot);
                if (!stack.isEmpty()) {
                    ctx.drawItem(stack, ax, ay);
                    ctx.drawStackOverlay(mc.textRenderer, stack, ax, ay);
                    ax += 20;
                }
            }
        }


               if (ModuleManager.isEnabled("PotionHUD")) {
            int py = screenH / 2 - 40;
            for (StatusEffectInstance effect : mc.player.getStatusEffects()) {
                String name = effect.getEffectType().value().getName().getString();
                int sec = effect.getDuration() / 20;
                String line = String.format("%s §7(%d:%02d)", name, sec / 60, sec % 60);
                ctx.fill(6, py, 12 + mc.textRenderer.getWidth(line), py + 13, 0x9011111B);
                ctx.drawTextWithShadow(mc.textRenderer, line, 9, py + 2, 0xFFFFFF);
                py += 14;
            }
        }

        if (ModuleManager.isEnabled("InventoryHUD")) {
            int[] pos = ConfigManager.getHudPos("InventoryHUD", screenW - 170, screenH - 64);
            int invX = pos[0], invY = pos[1];
            ctx.fill(invX - 2, invY - 2, invX + 164, invY + 56, 0x9011111B);
            ctx.fill(invX - 2, invY - 3, invX + 164, invY - 2, themeColor);
            for (int i = 9; i != 36; i++) {
                int col = (i - 9) % 9;
                int row = (i - 9) / 9;
                ItemStack stack = mc.player.getInventory().getStack(i);
                if (!stack.isEmpty()) {
                    ctx.drawItem(stack, invX + col * 18, invY + row * 18);
                   ctx.drawStackOverlay(mc.textRenderer, stack, invX + col * 18, invY + row * 18);

                }
            }
        }

        if (ModuleManager.isEnabled("SessionInfo")) {
            long sec = (System.currentTimeMillis() - FlyVisualMod.sessionStartTime) / 1000L;
            String timeStr = String.format("%02d:%02d:%02d", sec / 3600, (sec % 3600) / 60, sec % 60);
            int sx = 6, sy = screenH - 62;
            ctx.fill(sx, sy, sx + 115, sy + 36, 0xA011111B);
            ctx.fill(sx, sy, sx + 115, sy + 2, themeColor);
            ctx.drawTextWithShadow(mc.textRenderer, "§lSession Info", sx + 5, sy + 5, 0xFFFFFF);
            ctx.drawTextWithShadow(mc.textRenderer, "Time: §f" + timeStr, sx + 5, sy + 16, 0xAAAAAA);
            ctx.drawTextWithShadow(mc.textRenderer, "Kills: §c" + FlyVisualMod.killsCount, sx + 5, sy + 26, 0xAAAAAA);
        }

        if (ModuleManager.isEnabled("BiomeInfo") && mc.world != null) {
            String biome = mc.world.getBiome(mc.player.getBlockPos()).getKey()
                    .map(k -> k.getValue().getPath().replace("_", " "))
                    .orElse("unknown");
            String info = "Biome: §f" + biome;
            ctx.fill(6, screenH - 76, 14 + mc.textRenderer.getWidth(info), screenH - 64, 0x9011111B);
            ctx.drawTextWithShadow(mc.textRenderer, info, 10, screenH - 74, 0xAAAAAA);
        }

        if (ModuleManager.isEnabled("ArrayList")) {
            List<VisualModule> active = ModuleManager.getAll().stream()
                    .filter(VisualModule::isEnabled)
                    .sorted(Comparator.comparingInt((VisualModule m) -> mc.textRenderer.getWidth(m.getName())).reversed())
                    .toList();

            int ay = 6;
            for (VisualModule mod : active) {
                if (ay > screenH - 80) break;
                int w = mc.textRenderer.getWidth(mod.getName());
                ctx.fill(screenW - w - 12, ay, screenW - 4, ay + 11, 0x9011111B);
                ctx.fill(screenW - 4, ay, screenW - 2, ay + 11, themeColor);
                ctx.drawTextWithShadow(mc.textRenderer, mod.getName(), screenW - w - 8, ay + 2, 0xFFFFFF);
                ay += 12;
            }
        }
    }

    private static int countItem(MinecraftClient mc, net.minecraft.item.Item item) {
        int count = 0;
        for (int i = 0; i != mc.player.getInventory().size(); i++) {
            ItemStack st = mc.player.getInventory().getStack(i);
            if (st.isOf(item)) count += st.getCount();
        }
        return count;
    }

    private static String getDirectionName(float yaw) {
        if (yaw >= -22.5 && 22.4 >= yaw) return "S";
        if (yaw >= 22.5 && 67.4 >= yaw) return "SW";
        if (yaw >= 67.5 && 112.4 >= yaw) return "W";
        if (yaw >= 112.5 && 157.4 >= yaw) return "NW";
        if (yaw >= 157.5 || -157.5 >= yaw) return "N";
        if (yaw >= -157.4 && -112.5 >= yaw) return "NE";
        if (yaw >= -112.4 && -67.5 >= yaw) return "E";
        return "SE";
    }

    private static void drawKey(DrawContext ctx, MinecraftClient mc, String label, int x, int y, int width, boolean pressed, int themeColor) {
        int color = pressed ? themeColor : 0x9011111B;
        ctx.fill(x, y, x + width, y + 20, color);
        ctx.drawCenteredTextWithShadow(mc.textRenderer, label, x + width / 2, y + 6, 0xFFFFFF);
    }
}

