package com.example.flyvisual;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import net.fabricmc.loader.api.FabricLoader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.HashMap;
import java.util.Map;

public class ConfigManager {
    private static final File FILE = new File(FabricLoader.getInstance().getConfigDir().toFile(), "flyvisual.json");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    public static final Map<String, int[]> HUD_POS = new HashMap<>();

    public static void resetHudPositions() {
        HUD_POS.put("Watermark", new int[]{6, 6});
        HUD_POS.put("Keystrokes", new int[]{10, 38});
        HUD_POS.put("Coordinates", new int[]{6, 220});
        HUD_POS.put("TargetHUD", new int[]{240, 140});
        HUD_POS.put("InventoryHUD", new int[]{260, 180});
        HUD_POS.put("Radar", new int[]{6, 135});
        save();
    }

    public static int[] getHudPos(String key, int defX, int defY) {
        return HUD_POS.computeIfAbsent(key, k -> new int[]{defX, defY});
    }

    public static void save() {
        try (FileWriter writer = new FileWriter(FILE)) {
            JsonObject json = new JsonObject();
            json.addProperty("theme", ModuleManager.themeIndex);

            JsonObject mods = new JsonObject();
            JsonObject keys = new JsonObject();
            for (VisualModule mod : ModuleManager.getAll()) {
                mods.addProperty(mod.getName(), mod.isEnabled());
                keys.addProperty(mod.getName(), mod.getKeyCode());
            }
            json.add("modules", mods);
            json.add("keys", keys);

            JsonObject posObj = new JsonObject();
            for (Map.Entry<String, int[]> entry : HUD_POS.entrySet()) {
                JsonObject xy = new JsonObject();
                xy.addProperty("x", entry.getValue()[0]);
                xy.addProperty("y", entry.getValue()[1]);
                posObj.add(entry.getKey(), xy);
            }
            json.add("hudPos", posObj);

            GSON.toJson(json, writer);
        } catch (Exception ignored) {}
    }

    public static void load() {
        resetHudPositions();
        if (!FILE.exists()) return;
        try (FileReader reader = new FileReader(FILE)) {
            JsonObject json = GSON.fromJson(reader, JsonObject.class);
            if (json.has("theme")) ModuleManager.themeIndex = json.get("theme").getAsInt();
            if (json.has("modules")) {
                JsonObject mods = json.getAsJsonObject("modules");
                for (VisualModule mod : ModuleManager.getAll()) {
                    if (mods.has(mod.getName())) mod.setEnabled(mods.get(mod.getName()).getAsBoolean());
                }
            }
            if (json.has("keys")) {
                JsonObject keys = json.getAsJsonObject("keys");
                for (VisualModule mod : ModuleManager.getAll()) {
                    if (keys.has(mod.getName())) mod.setKeyCode(keys.get(mod.getName()).getAsInt());
                }
            }
            if (json.has("hudPos")) {
                JsonObject posObj = json.getAsJsonObject("hudPos");
                for (String key : posObj.keySet()) {
                    JsonObject xy = posObj.getAsJsonObject(key);
                    HUD_POS.put(key, new int[]{xy.get("x").getAsInt(), xy.get("y").getAsInt()});
                }
            }
        } catch (Exception ignored) {}
    }
}
