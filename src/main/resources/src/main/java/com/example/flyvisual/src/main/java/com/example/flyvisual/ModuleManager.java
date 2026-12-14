package com.example.flyvisual;

import com.example.flyvisual.VisualModule.Category;
import java.awt.Color;
import java.util.*;
import java.util.stream.Collectors;

public class ModuleManager {
    public static final Map<String, VisualModule> MODULES = new LinkedHashMap<>();
    public static int themeIndex = 0;

    // 1. HUD (20 модулей)
    private static final String[] HUD_NAMES = {
        "Watermark", "Coordinates", "NetherCoords", "Keystrokes", "TargetHUD",
        "ArrayList", "ArmorHUD", "PotionHUD", "CPSCounter", "BPSCounter",
        "ServerInfo", "PingDisplay", "FPSDisplay", "TotemCounter", "ArrowCounter",
        "Compass", "InventoryHUD", "SessionInfo", "RealClock", "BiomeInfo"
    };

    // 2. Render (20 модулей)
    private static final String[] RENDER_NAMES = {
        "JumpCircles", "Trails", "Breadcrumbs", "ChinaHat", "HealthBars",
        "ItemGlow", "ItemPhysics", "TargetESP", "Tracers", "BlockOutline",
        "ChestESP", "SpawnerESP", "PlayerESP", "MobESP", "NameTags",
        "DamageNumbers", "HitParticles", "CritParticles", "KillLightning", "ViewModel"
    };

    // 3. World (20 модулей)
    private static final String[] WORLD_NAMES = {
        "FullBright", "CustomTime", "SunsetMode", "MidnightMode", "NoWeather",
        "ClearWater", "ClearLava", "NoFog", "CustomFog", "CustomSky",
        "VoidFogRemove", "BetterGrass", "FastLeafDecay", "NoBlockParticles", "NoExplosionParticles",
        "ChunkBorders", "LightOverlay", "SoundVisualizer", "WeatherForecast", "StarrySky"
    };

    // 4. Player (20 модулей)
    private static final String[] PLAYER_NAMES = {
        "NoFire", "NoHurtCam", "NoBob", "NoPumpkin", "NoPortal",
        "NoNausea", "NoBlindness", "NoDarkness", "LowShield", "LowFire",
        "AutoSprint", "Zoom", "FreeLook", "CameraNoClip", "ThirdPersonMirror",
        "CustomFOV", "SmoothZoom", "NoSlowOverlay", "HurtTint", "LowHealthVignette"
    };

    // 5. Visuals & Misc (20 модулей)
    private static final String[] MISC_NAMES = {
        "SwingAnimation", "SpinSwing", "BlockHitAnim", "NoArmorRender", "NoCapeRender",
        "NoElytraRender", "EnchantGlint", "RainbowGlint", "HitColor", "HitSound",
        "KillSound", "TotemPopEffect", "ChatTimestamps", "ChatFilter", "AutoRespawn",
        "AutoGG", "TabPing", "TabHealth", "ScoreboardHide", "CrosshairCustom"
    };

    public static void init() {
        registerGroup(HUD_NAMES, Category.HUD, false);
        registerGroup(RENDER_NAMES, Category.RENDER, false);
        registerGroup(WORLD_NAMES, Category.WORLD, false);
        registerGroup(PLAYER_NAMES, Category.PLAYER, false);
        registerGroup(MISC_NAMES, Category.MISC, false);

        String[] defaults = {
            "Watermark", "Coordinates", "Keystrokes", "TargetHUD", "ArrayList",
            "ArmorHUD", "PotionHUD", "CPSCounter", "ServerInfo", "SessionInfo",
            "FullBright", "NoFire", "NoHurtCam", "AutoSprint", "JumpCircles",
            "ChinaHat", "ItemGlow", "HealthBars", "Zoom", "FreeLook"
        };
        for (String d : defaults) {
            if (MODULES.containsKey(d)) MODULES.get(d).setEnabled(true);
        }
    }

    private static void registerGroup(String[] names, Category cat, boolean defState) {
        for (String name : names) {
            MODULES.put(name, new VisualModule(name, cat, defState));
        }
    }

    public static boolean isEnabled(String name) {
        VisualModule m = MODULES.get(name);
        return m != null && m.isEnabled();
    }

    public static VisualModule get(String name) {
        return MODULES.get(name);
    }

    public static Collection<VisualModule> getAll() {
        return MODULES.values();
    }

    public static List<VisualModule> getByCategory(Category category) {
        return MODULES.values().stream()
                .filter(m -> m.getCategory() == category)
                .collect(Collectors.toList());
    }

    public static int getThemeColor() {
        return switch (themeIndex) {
            case 1 -> 0xFF9333EA; // Purple
            case 2 -> 0xFF10B981; // Emerald
            case 3 -> Color.HSBtoRGB((System.currentTimeMillis() % 4000L) / 4000.0f, 0.75f, 1.0f); // Rainbow
            default -> 0xFF3B82F6; // Blue
        };
    }

    public static String getThemeName() {
        return switch (themeIndex) {
            case 1 -> "Purple";
            case 2 -> "Emerald";
            case 3 -> "Rainbow";
            default -> "Blue";
        };
    }
}
