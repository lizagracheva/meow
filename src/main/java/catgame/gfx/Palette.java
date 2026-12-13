package catgame.gfx;

import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/** Пастельная палитра и шрифты для JavaFX. */
public final class Palette {
    private Palette() {}

    // ================= AWT ЦВЕТА (для моделей — Appearance, FoodType) =================
    public static final java.awt.Color MILKY_AWT = new java.awt.Color(0xF3E6D0);
    public static final java.awt.Color BEIGE_AWT = new java.awt.Color(0xD8BE9B);
    public static final java.awt.Color SAGE_AWT = new java.awt.Color(0x9DAF91);
    public static final java.awt.Color TERRA_AWT = new java.awt.Color(0xC97960);
    public static final java.awt.Color PINE_AWT = new java.awt.Color(0x405D46);
    public static final java.awt.Color BORDO_AWT = new java.awt.Color(0x8D4247);
    public static final java.awt.Color SKYB_AWT = new java.awt.Color(0xB8D3DE);

    // ================= JavaFX ЦВЕТА =================
    public static final Color MILKY_JFX = jfx(0xF3E6D0);
    public static final Color BEIGE_JFX = jfx(0xD8BE9B);
    public static final Color SAGE_JFX = jfx(0x9DAF91);
    public static final Color TERRA_JFX = jfx(0xC97960);
    public static final Color PINE_JFX = jfx(0x405D46);
    public static final Color BORDO_JFX = jfx(0x8D4247);
    public static final Color SKYB_JFX = jfx(0xB8D3DE);

    public static final Color WALL_LIVING_JFX = MILKY_JFX;
    public static final Color WALL_BEDROOM_JFX = jfx(0xF6ECD4);
    public static final Color WALL_KITCHEN_JFX = jfx(0xF6ECD8);
    public static final Color WALL_BATH_JFX = jfx(0xDCE9F0);

    public static final Color FLOOR_LIVING_JFX = jfx(0xB98A5A);
    public static final Color FLOOR_BEDROOM_JFX = jfx(0xD9B888);
    public static final Color FLOOR_KITCHEN_JFX = jfx(0xC8996A);
    public static final Color FLOOR_BATH_JFX = jfx(0xB9CDD6);

    public static final Color PINK_JFX = jfx(0xF5A8C7);
    public static final Color PINK_DARK_JFX = jfx(0xD97BA4);
    public static final Color BLUE_JFX = jfx(0xA9D3F2);
    public static final Color BLUE_DARK_JFX = jfx(0x6FA8D8);
    public static final Color YELLOW_JFX = jfx(0xF9D98A);
    public static final Color YELLOW_DARK_JFX = jfx(0xE3B45B);
    public static final Color GREEN_JFX = jfx(0xB5E2B0);
    public static final Color GREEN_DARK_JFX = jfx(0x7CB877);
    public static final Color CREAM_JFX = jfx(0xFFF7EC);
    public static final Color WOOD_JFX = jfx(0xC98A5B);
    public static final Color WOOD_DARK_JFX = jfx(0xA96C42);
    public static final Color WHITE_SOFT_JFX = jfx(0xFFFCF7);

    public static final Color PANEL_JFX = Color.rgb(255, 252, 247, 242 / 255.0);
    public static final Color PANEL_BORDER_JFX = jfx(0xE8C2D2);
    public static final Color TEXT_JFX = jfx(0x5B4657);
    public static final Color TEXT_SOFT_JFX = jfx(0x8A7386);
    public static final Color BTN_JFX = jfx(0xF9C6D8);
    public static final Color BTN_HOVER_JFX = jfx(0xFAD9E5);
    public static final Color BTN_PRESSED_JFX = jfx(0xF0A9C2);
    public static final Color COIN_JFX = jfx(0xF5C542);
    public static final Color COIN_DARK_JFX = jfx(0xD9A520);
    public static final Color GOOD_JFX = jfx(0x8CCF88);
    public static final Color WARN_JFX = jfx(0xF2B45C);
    public static final Color BAD_JFX = jfx(0xE98A8A);
    public static final Color HEART_JFX = jfx(0xE86A8A);

    // ================= ШРИФТЫ =================
    public static Font ui(float size) {
        return Font.font("System", FontWeight.NORMAL, size);
    }
    public static Font uiBold(float size) {
        return Font.font("System", FontWeight.BOLD, size);
    }
    public static Font emoji(float size) {
        return Font.font("System", FontWeight.NORMAL, size);
    }

    // ================= УТИЛИТЫ =================
    public static Color jfx(int rgb) {
        return Color.rgb((rgb >> 16) & 0xFF, (rgb >> 8) & 0xFF, rgb & 0xFF);
    }

    public static Color jfx(java.awt.Color c) {
        return Color.rgb(c.getRed(), c.getGreen(), c.getBlue(), c.getAlpha() / 255.0);
    }

    public static Color darker(Color c, float k) {
        return Color.rgb(
                Math.max(0, (int)(c.getRed() * 255 * (1 - k))),
                Math.max(0, (int)(c.getGreen() * 255 * (1 - k))),
                Math.max(0, (int)(c.getBlue() * 255 * (1 - k))),
                c.getOpacity());
    }

    public static Color lighter(Color c, float k) {
        return Color.rgb(
                Math.min(255, (int)(c.getRed() * 255 + (255 - c.getRed() * 255) * k)),
                Math.min(255, (int)(c.getGreen() * 255 + (255 - c.getGreen() * 255) * k)),
                Math.min(255, (int)(c.getBlue() * 255 + (255 - c.getBlue() * 255) * k)),
                c.getOpacity());
    }

    public static Color alpha(Color c, double a) {
        return Color.color(c.getRed(), c.getGreen(), c.getBlue(), a);
    }

    public static Color barColor(float v) {
        if (v > 55) return GOOD_JFX;
        if (v > 28) return WARN_JFX;
        return BAD_JFX;
    }
}