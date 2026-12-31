```java
package com.maslovisuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class MasloScreen extends Screen {
    private int tab = 0;
    private int listeningMacroIndex = -1;

    public MasloScreen() {
        super(Text.literal("Maslo Visuals"));
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0x440B1F13);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        this.renderBackground(ctx, mouseX, mouseY, delta);

        int pw = 360;
        int ph = 276;
        int px = (this.width - pw) / 2;
        int py = (this.height - ph) / 2;
        int accent = MasloConfig.accent();

        ctx.fill(px, py, px + pw, py + ph, 0xFFFFFFFF);
        ctx.fill(px, py, px + pw, py + 32, 0xFFF0FDF4);
        ctx.drawBorder(px, py, pw, ph, accent);
        ctx.fill(px, py + 32, px + pw, py + 33, accent);

        ctx.drawText(this.textRenderer, "MASLO VISUALS", px + 12, py + 12, accent, false);

        drawTabButton(ctx, px + 150, py + 7, 88, 18, "Визуалы", tab == 0, accent);
        drawTabButton(ctx, px + 244, py + 7, 104, 18, "Макросы и бинды", tab == 1, accent);

        if (tab == 0) {
            drawToggle(ctx, px + 12, py + 44, 162, 22, "Неон-трейл", MasloConfig.trail, accent);
            drawToggle(ctx, px + 186, py + 44, 162, 22, "Кольца прыжка", MasloConfig.jumpCircle, accent);
            drawToggle(ctx, px + 12, py + 72, 162, 22, "Волна при ударе", MasloConfig.hitRing, accent);
            drawToggle(ctx, px + 186, py + 72, 162, 22, "Ореол цели", MasloConfig.targetHalo, accent);
            drawToggle(ctx, px + 12, py + 100, 162, 22, "Конус (3-е лицо)", MasloConfig.chinaHat, accent);
            drawToggle(ctx, px + 186, py + 100, 162, 22, "Свой прицел", MasloConfig.customCrosshair, accent);
            drawToggle(ctx, px + 12, py + 128, 162, 22, "Водяной знак", MasloConfig.watermark, accent);
            drawToggle(ctx, px + 186, py + 128, 162, 22, "Макросы активны", MasloConfig.macrosEnabled, accent);
            drawToggle(ctx, px + 12, py + 156, 336, 22, "ПРИЦЕЛ MD", MasloConfig.mdCrosshair, accent);

            drawActionBox(ctx, px + 12, py + 194, 162, 24,
                    "Оттенок: " + MasloConfig.ACCENT_NAMES[MasloConfig.accentIndex], accent);
            drawActionBox(ctx, px + 186, py + 194, 162, 24,
                    String.format("Размер эффектов: %.1fx", MasloConfig.effectScale), accent);
        } else {
            int y = py + 46;
            for (int i = 0; i < MasloConfig.MACROS.size(); i++) {
                MasloConfig.MacroBind m = MasloConfig.MACROS.get(i);
                ctx.fill(px + 12, y, px + pw - 12, y + 40, 0xFFF6FEF9);
                ctx.drawBorder(px + 12, y, pw - 24, 40, 0xFFBBF7D0);

                ctx.drawText(this.textRenderer, m.name, px + 20, y + 8, 0xFF0F2918, false);
                ctx.drawText(this.textRenderer, m.message, px + 20, y + 22, accent, false);

                String keyText = (listeningMacroIndex == i)
                        ? "Нажми..."
                        : InputUtil.fromKeyCode(m.keyCode, 0).getLocalizedText().getString().toUpperCase();
                drawActionBox(ctx, px + pw - 96, y + 9, 76, 22, keyText, accent);
                y += 48;
            }
            ctx.drawText(this.textRenderer, "Кликни по клавише справа, чтобы сменить бинд (ESC — сброс).",
                    px + 12, py + ph - 20, 0xFF166534, false);
        }
    }

    private void drawTabButton(DrawContext ctx, int x, int y, int w, int h, String label, boolean active, int accent) {
        ctx.fill(x, y, x + w, y + h, active ? accent : 0xFFFFFFFF);
        ctx.drawBorder(x, y, w, h, accent);
        int tx = x + (w - this.textRenderer.getWidth(label)) / 2;
        ctx.drawText(this.textRenderer, label, tx, y + 5, active ? 0xFFFFFFFF : accent, false);
    }

    private void drawToggle(DrawContext ctx, int x, int y, int w, int h, String label, boolean on, int accent) {
        ctx.fill(x, y, x + w, y + h, on ? 0xFFECFDF5 : 0xFFFFFFFF);
        ctx.drawBorder(x, y, w, h, on ? accent : 0xFFCBD5E1);
        ctx.drawText(this.textRenderer, label, x + 8, y + 7, 0xFF0F2918, false);
        String state = on ? "ВКЛ" : "ВЫКЛ";
        int sx = x + w - this.textRenderer.getWidth(state) - 8;
        ctx.drawText(this.textRenderer, state, sx, y + 7, on ? accent : 0xFF64748B, false);
    }

    private void drawActionBox(DrawContext ctx, int x, int y, int w, int h, String label, int accent) {
        ctx.fill(x, y, x + w, y + h, 0xFFFFFFFF);
        ctx.drawBorder(x, y, w, h, accent);
        int tx = x + (w - this.textRenderer.getWidth(label)) / 2;
        ctx.drawText(this.textRenderer, label, tx, y + (h - 8) / 2, accent, false);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int pw = 360;
        int ph = 276;
        int px = (this.width - pw) / 2;
        int py = (this.height - ph) / 2;

        if (hit(mouseX, mouseY, px + 150, py + 7, 88, 18)) {
            tab = 0;
            listeningMacroIndex = -1;
            return true;
        }
        if (hit(mouseX, mouseY, px + 244, py + 7, 104, 18)) {
            tab = 1;
            return true;
        }

        if (tab == 0) {
            if (hit(mouseX, mouseY, px + 12, py + 44, 162, 22)) MasloConfig.trail = !MasloConfig.trail;
            else if (hit(mouseX, mouseY, px + 186, py + 44, 162, 22)) MasloConfig.jumpCircle = !MasloConfig.jumpCircle;
            else if (hit(mouseX, mouseY, px + 12, py + 72, 162, 22)) MasloConfig.hitRing = !MasloConfig.hitRing;
            else if (hit(mouseX, mouseY, px + 186, py + 72, 162, 22)) MasloConfig.targetHalo = !MasloConfig.targetHalo;
            else if (hit(mouseX, mouseY, px + 12, py + 100, 162, 22)) MasloConfig.chinaHat = !MasloConfig.chinaHat;
            else if (hit(mouseX, mouseY, px + 186, py + 100, 162, 22)) MasloConfig.customCrosshair = !MasloConfig.customCrosshair;
            else if (hit(mouseX, mouseY, px + 12, py + 128, 162, 22)) MasloConfig.watermark = !MasloConfig.watermark;
            else if (hit(mouseX, mouseY, px + 186, py + 128, 162, 22)) MasloConfig.macrosEnabled = !MasloConfig.macrosEnabled;
            else if (hit(mouseX, mouseY, px + 12, py + 156, 336, 22)) MasloConfig.mdCrosshair = !MasloConfig.mdCrosshair;
            else if (hit(mouseX, mouseY, px + 12, py + 194, 162, 24)) {
                MasloConfig.accentIndex = (MasloConfig.accentIndex + 1) % MasloConfig.ACCENTS.length;
            } else if (hit(mouseX, mouseY, px + 186, py + 194, 162, 24)) {
                MasloConfig.effectScale = MasloConfig.effectScale >= 1.6f ? 0.8f : MasloConfig.effectScale + 0.2f;
            }
            return true;
        } else {
            int y = py + 46;
            for (int i = 0; i < MasloConfig.MACROS.size(); i++) {
                if (hit(mouseX, mouseY, px + pw - 96, y + 9, 76, 22)) {
                    listeningMacroIndex = i;
                    return true;
                }
                y += 48;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (listeningMacroIndex >= 0) {
            MasloConfig.MacroBind m = MasloConfig.MACROS.get(listeningMacroIndex);
            m.keyCode = (keyCode == GLFW.GLFW_KEY_ESCAPE) ? -1 : keyCode;
            listeningMacroIndex = -1;
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private static boolean hit(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
