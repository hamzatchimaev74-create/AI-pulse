package com.example.flyvisual;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;

public class CommandManager {
    public static boolean handleChat(String message) {
        if (!message.startsWith(".")) return false;

        String[] args = message.substring(1).trim().split("\\s+");
        if (args.length == 0) return true;

        String cmd = args[0].toLowerCase();
        switch (cmd) {
            case "help" -> {
                sendMsg("§b§lFlyVisual Команды:");
                sendMsg("§7.t <модуль> §f- включить/выключить модуль");
                sendMsg("§7.bind <модуль> <клавиша> §f- привязать клавишу (например: .bind Zoom C)");
                sendMsg("§7.theme <0-3> §f- сменить цветовую тему");
            }
            case "t", "toggle" -> {
                if (args.length < 2) {
                    sendMsg("§cИспользование: .t <название_модуля>");
                    return true;
                }
                VisualModule mod = findByNameIgnoreCase(args[1]);
                if (mod != null) {
                    mod.toggle();
                    sendMsg("§fМодуль §b" + mod.getName() + " §fтеперь " + (mod.isEnabled() ? "§aВКЛ" : "§cВЫКЛ"));
                } else {
                    sendMsg("§cМодуль не найден!");
                }
            }
            case "bind" -> {
                if (args.length < 3) {
                    sendMsg("§cИспользование: .bind <модуль> <клавиша>");
                    return true;
                }
                VisualModule mod = findByNameIgnoreCase(args[1]);
                if (mod == null) {
                    sendMsg("§cМодуль не найден!");
                    return true;
                }
                try {
                    String keyName = "key.keyboard." + args[2].toLowerCase();
                    int code = InputUtil.fromTranslationKey(keyName).getCode();
                    mod.setKeyCode(code);
                    sendMsg("§fМодуль §b" + mod.getName() + " §fпривязан к §e" + args[2].toUpperCase());
                } catch (Exception e) {
                    sendMsg("§cНеизвестная клавиша! Пример: C, R, G, LALT");
                }
            }
            case "theme" -> {
                if (args.length >= 2) {
                    try {
                        int idx = Integer.parseInt(args[1]);
                        ModuleManager.themeIndex = Math.max(0, Math.min(3, idx));
                        ConfigManager.save();
                        sendMsg("§fТема изменена на: §b" + ModuleManager.getThemeName());
                    } catch (NumberFormatException ignored) {}
                }
            }
            default -> sendMsg("§cНеизвестная команда. Напиши §e.help");
        }
        return true;
    }

    private static VisualModule findByNameIgnoreCase(String name) {
        for (VisualModule m : ModuleManager.getAll()) {
            if (m.getName().equalsIgnoreCase(name)) return m;
        }
        return null;
    }

    private static void sendMsg(String text) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player != null) {
            mc.player.sendMessage(Text.literal("§8[§bFV§8] " + text), false);
        }
    }
}
