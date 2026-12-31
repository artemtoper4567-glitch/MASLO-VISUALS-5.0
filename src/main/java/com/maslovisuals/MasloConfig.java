package com.maslovisuals;

import org.lwjgl.glfw.GLFW;
import java.util.ArrayList;
import java.util.List;

public class MasloConfig {
    public static boolean trail = true;
    public static boolean jumpCircle = true;
    public static boolean hitRing = true;
    public static boolean targetHalo = true;
    public static boolean chinaHat = true;
    public static boolean customCrosshair = true;
    public static boolean mdCrosshair = false;
    public static boolean watermark = true;
    public static boolean macrosEnabled = true;

    public static float effectScale = 1.0f;
    public static int accentIndex = 0;

    public static final int[] ACCENTS = {
            0xFF16A34A,
            0xFF22C55E,
            0xFF10B981,
            0xFF4ADE80
    };

    public static final String[] ACCENT_NAMES = {
            "Изумруд",
            "Лайм",
            "Мята",
            "Неон"
    };

    public static int accent() {
        return ACCENTS[accentIndex % ACCENTS.length];
    }

    public static class MacroBind {
        public String name;
        public int keyCode;
        public String message;
        public boolean wasDown;

        public MacroBind(String name, int keyCode, String message) {
            this.name = name;
            this.keyCode = keyCode;
            this.message = message;
        }
    }

    public static final List<MacroBind> MACROS = new ArrayList<>(List.of(
            new MacroBind("Спавн", GLFW.GLFW_KEY_G, "/spawn"),
            new MacroBind("Дом", GLFW.GLFW_KEY_H, "/home"),
            new MacroBind("Приветствие", GLFW.GLFW_KEY_J, "Всем удачной игры! [Maslo Visuals]")
    ));
}
