package com.example.flyvisual;

import com.example.flyvisual.VisualModule.Category;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import java.util.List;

public class ClickGuiScreen extends Screen {
    private VisualModule bindingModule = null;
    private String searchQuery = "";
    private int scrollOffset = 0;

    public ClickGuiScreen() {
        super(Text.literal("FlyVisual 100 GUI"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0x88000000);
        int themeColor = ModuleManager.getThemeColor();

        int centerX = this.width / 2;
        context.fill(centerX - 180, 8, centerX - 50, 26, themeColor);
        context.drawCenteredTextWithShadow(this.textRenderer, "Theme: " + ModuleManager.getThemeName(), centerX - 115, 13, 0xFFFFFFFF);

        context.fill(centerX - 40, 8, centerX + 180, 26, 0xFF1E1E2E);
        context.drawStrokedRectangle(centerX - 40, 8, 220, 18, themeColor);
        String searchText = searchQuery.isEmpty() ? "§7Поиск из 100 модулей (печатай)..." : "§f" + searchQuery + "_";
        context.drawTextWithShadow(this.textRenderer, searchText, centerX - 34, 13, 0xFFFFFFFF);

        String hint = (bindingModule != null)
                ? "§eНажми клавишу для " + bindingModule.getName() + " (ESC — сброс)..."
                : "§7ЛКМ: Вкл/Выкл | СКМ: Бинд | Колёсико: Прокрутка | Включено: " +
                  ModuleManager.getAll().stream().filter(VisualModule::isEnabled).count() + "/100";
        context.drawCenteredTextWithShadow(this.textRenderer, hint, centerX, 30, 0xFFCCCCCC);

        int colWidth = 104;
        int gap = 8;
        int totalWidth = Category.values().length * colWidth + (Category.values().length - 1) * gap;
        int startX = (this.width - totalWidth) / 2;
        int startY = 44;

        for (int i = 0; Category.values().length > i; i++) {
            Category cat = Category.values()[i];
            int x = startX + i * (colWidth + gap);
            int y = startY;

            context.fill(x, y, x + colWidth, y + 18, 0xFF1E1E2E);
            context.drawCenteredTextWithShadow(this.textRenderer, "§l" + cat.title.toUpperCase(), x + colWidth / 2, y + 5, themeColor);
            y += 20;

            List<VisualModule> filtered = ModuleManager.getByCategory(cat).stream()
                    .filter(m -> m.getName().toLowerCase().contains(searchQuery.toLowerCase()))
                    .toList();

            int maxVisible = 14;
            for (int idx = scrollOffset; Math.min(filtered.size(), scrollOffset + maxVisible) > idx; idx++) {
                VisualModule mod = filtered.get(idx);
                int bg = mod.isEnabled() ? themeColor : 0xCC181825;
                context.fill(x, y, x + colWidth, y + 15, bg);

                String label = mod.getName();
                if (mod == bindingModule) {
                    label = "§e[ ... ]";
                } else if (mod.getKeyCode() != GLFW.GLFW_KEY_UNKNOWN) {
                    String key = InputUtil.fromKeyCode(new KeyInput(mod.getKeyCode(), 0, 0)).getLocalizedText().getString().toUpperCase();
                    label += " §7[" + key + "]";
                }

                context.drawTextWithShadow(this.textRenderer, label, x + 4, y + 4, 0xFFFFFFFF);
                y += 16;
            }
        }
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (0 > verticalAmount && 6 > scrollOffset) scrollOffset++;
        if (verticalAmount > 0 && scrollOffset > 0) scrollOffset--;
        return true;
    }

    @Override
    public boolean charTyped(CharInput input) {
        char chr = (char) input.codepoint();
        if (bindingModule == null && Character.isLetterOrDigit(chr)) {
            searchQuery += chr;
            scrollOffset = 0;
            return true;
        }
        return super.charTyped(input);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        int keyCode = input.key();
        if (bindingModule != null) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_DELETE) {
                bindingModule.setKeyCode(GLFW.GLFW_KEY_UNKNOWN);
            } else {
                bindingModule.setKeyCode(keyCode);
            }
            bindingModule = null;
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_BACKSPACE && !searchQuery.isEmpty()) {
            searchQuery = searchQuery.substring(0, searchQuery.length() - 1);
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mouseX = click.x();
        double mouseY = click.y();
        int button = click.button();

        int centerX = this.width / 2;
        if (mouseX >= centerX - 180 && centerX - 50 >= mouseX && mouseY >= 8 && 26 >= mouseY) {
            ModuleManager.themeIndex = (ModuleManager.themeIndex + 1) % 4;
            ConfigManager.save();
            return true;
        }

        int colWidth = 104;
        int gap = 8;
        int totalWidth = Category.values().length * colWidth + (Category.values().length - 1) * gap;
        int startX = (this.width - totalWidth) / 2;
        int startY = 64;

        for (int i = 0; Category.values().length > i; i++) {
            Category cat = Category.values()[i];
            int x = startX + i * (colWidth + gap);
            int y = startY;

            List<VisualModule> filtered = ModuleManager.getByCategory(cat).stream()
                    .filter(m -> m.getName().toLowerCase().contains(searchQuery.toLowerCase()))
                    .toList();

            for (int idx = scrollOffset; Math.min(filtered.size(), scrollOffset + 14) > idx; idx++) {
                VisualModule mod = filtered.get(idx);
                if (mouseX >= x && x + colWidth >= mouseX && mouseY >= y && y + 15 >= mouseY) {
                    if (button == 0) mod.toggle();
                    else if (button == 2) bindingModule = mod;
                    return true;
                }
                y += 16;
            }
        }
        return super.mouseClicked(click, doubled);
    }
}
