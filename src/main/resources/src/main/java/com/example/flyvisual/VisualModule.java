package com.example.flyvisual;

import org.lwjgl.glfw.GLFW;

public class VisualModule {
    public enum Category {
        HUD("HUD"),
        RENDER("Render"),
        WORLD("World"),
        PLAYER("Player"),
        MISC("Visuals");

        public final String title;
        Category(String title) { this.title = title; }
    }

    private final String name;
    private final Category category;
    private boolean enabled;
    private int keyCode = GLFW.GLFW_KEY_UNKNOWN;

    public VisualModule(String name, Category category, boolean defaultState) {
        this.name = name;
        this.category = category;
        this.enabled = defaultState;
    }

    public String getName() { return name; }
    public Category getCategory() { return category; }
    public boolean isEnabled() { return enabled; }
    public int getKeyCode() { return keyCode; }

    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public void setKeyCode(int keyCode) {
        this.keyCode = keyCode;
        ConfigManager.save();
    }

    public void toggle() {
        this.enabled = !this.enabled;
        ConfigManager.save();
    }
}
