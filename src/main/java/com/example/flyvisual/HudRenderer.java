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
                    ctx.drawItemInSlot(mc.textRenderer, stack, invX + col * 18, invY + row * 18);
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
        if (yaw >= -22.5 && yaw <= 22.4) return "S";
        if (yaw >= 22.5 && yaw <= 67.4) return "SW";
        if (yaw >= 67.5 && yaw <= 112.4) return "W";
        if (yaw >= 112.5 && yaw <= 157.4) return "NW";
        if (yaw >= 157.5 || yaw <= -157.5) return "N";
        if (yaw >= -157.4 && yaw <= -112.5) return "NE";
        if (yaw >= -112.4 && yaw <= -67.5) return "E";
        return "SE";
    }

    private static void drawKey(DrawContext ctx, MinecraftClient mc, String label, int x, int y, int width, boolean pressed, int themeColor) {
        int color = pressed ? themeColor : 0x9011111B;
        ctx.fill(x, y, x + width, y + 20, color);
        ctx.drawCenteredTextWithShadow(mc.textRenderer, label, x + width / 2, y + 6, 0xFFFFFF);
    }
}
