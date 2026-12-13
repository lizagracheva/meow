
package catgame.ui;

import catgame.gfx.Draw;
import catgame.gfx.Palette;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

import java.util.function.Consumer;

public final class UiWidgets {

    private UiWidgets() {}

    public static class Button {

        // Убрали final, чтобы можно было перемещать кнопки
        public javafx.geometry.Rectangle2D rect;

        public String label;
        public String icon;
        public String iconId;
        public Runnable onClick;

        public boolean enabled = true;
        public boolean hovered = false;
        public boolean pressed = false;
        public boolean toggleSelected = false;

        public double scale = 1.0;
        public Consumer<Boolean> hoveredState = null;

        public Button(String label, double x, double y,
                      double w, double h, Runnable onClick) {

            this.label = label;
            this.onClick = onClick;
            this.rect = new javafx.geometry.Rectangle2D(x, y, w, h);
        }

        public Button(String icon, String label,
                      double x, double y, double w, double h,
                      Runnable onClick) {

            this(label, x, y, w, h, onClick);
            this.icon = icon;
        }

        public boolean contains(double px, double py) {
            return rect.contains(px, py);
        }
    }

    public static void drawButton(GraphicsContext gc, Button b) {

        Color fill = !b.enabled
                ? Color.rgb(0xE8, 0xE2, 0xDE, 1)
                : b.pressed
                ? Palette.BTN_PRESSED_JFX
                : b.hovered
                ? Palette.BTN_HOVER_JFX
                : Palette.BTN_JFX;

        if (b.toggleSelected && !b.hovered) {
            fill = Color.rgb(0xF5, 0xAF, 0xC9, 1);
        }

        Draw.roundOutlined(
                gc,
                (float) b.rect.getMinX(),
                (float) b.rect.getMinY(),
                (float) b.rect.getWidth(),
                (float) b.rect.getHeight(),
                14,
                fill,
                b.enabled ? Palette.PANEL_BORDER_JFX
                        : Color.rgb(0xD8, 0xD2, 0xD0, 1)
        );

        gc.setFont(Font.font("System", FontWeight.BOLD, 15 * b.scale));

        String text = b.label;
        double textWidth = getTextWidth(gc, text);

        double totalWidth = textWidth
                + (b.icon != null ? 24 : 0)
                + (b.iconId != null ? 26 : 0);

        double tx = b.rect.getMinX()
                + (b.rect.getWidth() - totalWidth) / 2;

        double ty = b.rect.getMinY()
                + b.rect.getHeight() / 2 + 5;

        if (b.iconId != null) {

            Draw.icon(
                    gc,
                    b.iconId,
                    (float) (tx + 10),
                    (float) (b.rect.getMinY() + b.rect.getHeight() / 2),
                    18,
                    b.enabled ? Palette.TEXT_JFX : Palette.TEXT_SOFT_JFX
            );

            tx += 26;
        }

        if (b.icon != null) {

            gc.setFont(Font.font("System", FontWeight.NORMAL, 15 * b.scale));
            gc.setFill(b.enabled ? Palette.TEXT_JFX : Palette.TEXT_SOFT_JFX);

            gc.fillText(b.icon, tx, ty);

            tx += 24;

            gc.setFont(Font.font("System", FontWeight.BOLD, 15 * b.scale));
        }

        gc.setFill(b.enabled ? Palette.TEXT_JFX : Palette.TEXT_SOFT_JFX);
        gc.setTextAlign(TextAlignment.LEFT);
        gc.fillText(text, tx, ty);
    }

    public static class IconButton extends Button {

        public IconButton(String iconId, double x, double y,
                          double d, Runnable onClick) {

            super("", "", x, y, d, d, onClick);
            this.iconId = iconId;
        }

        @Override
        public boolean contains(double px, double py) {

            double cx = rect.getMinX() + rect.getWidth() / 2;
            double cy = rect.getMinY() + rect.getHeight() / 2;
            double r = rect.getWidth() / 2;

            return Math.hypot(px - cx, py - cy) <= r;
        }
    }

    public static void drawIconButton(
            GraphicsContext gc,
            IconButton b,
            boolean alert
    ) {

        Color fill = !b.enabled
                ? Color.rgb(0xE8, 0xE2, 0xDE, 1)
                : b.pressed
                ? Palette.BTN_PRESSED_JFX
                : b.hovered
                ? Palette.BTN_HOVER_JFX
                : Color.rgb(0xFF, 0xFC, 0xF7, 0.86);

        Draw.roundOutlined(
                gc,
                (float) b.rect.getMinX(),
                (float) b.rect.getMinY(),
                (float) b.rect.getWidth(),
                (float) b.rect.getHeight(),
                14,
                fill,
                Palette.PANEL_BORDER_JFX
        );

        if (b.iconId != null) {

            Draw.icon(
                    gc,
                    b.iconId,
                    (float) (b.rect.getMinX() + b.rect.getWidth() / 2),
                    (float) (b.rect.getMinY() + b.rect.getHeight() / 2),
                    (float) (b.rect.getWidth() * 0.52),
                    b.enabled ? Palette.TEXT_JFX : Palette.TEXT_SOFT_JFX
            );

        } else if (b.icon != null) {

            gc.setFont(Font.font("System", FontWeight.NORMAL, 17));
            gc.setFill(Palette.TEXT_JFX);

            double tw = getTextWidth(gc, b.icon);

            gc.fillText(
                    b.icon,
                    b.rect.getMinX() + b.rect.getWidth() / 2 - tw / 2,
                    b.rect.getMinY() + b.rect.getHeight() / 2 + 6
            );
        }

        if (alert) {

            double pulse = 0.5 + 0.5 *
                    Math.sin(System.currentTimeMillis() / 200.0);

            Draw.circle(
                    gc,
                    (float) (b.rect.getMinX() + b.rect.getWidth() - 5),
                    (float) (b.rect.getMinY() + 5),
                    (float) (6 + pulse * 2),
                    Palette.alpha(Palette.BAD_JFX, 0.78)
            );

            Draw.circle(
                    gc,
                    (float) (b.rect.getMinX() + b.rect.getWidth() - 5),
                    (float) (b.rect.getMinY() + 5),
                    3.2f,
                    Color.WHITE
            );
        }
    }

    public static void statBar(
            GraphicsContext gc,
            double x, double y,
            double w, double h,
            double v,
            Color color,
            String iconId
    ) {

        Draw.round(
                gc,
                (float) x,
                (float) y,
                (float) w,
                (float) h,
                (float) (h / 2),
                Color.rgb(0xEF, 0xE7, 0xE4, 1)
        );

        double fillW = Math.max(
                h,
                w * Math.max(0, Math.min(1, v / 100.0))
        );

        if (fillW > 0) {

            Draw.round(
                    gc,
                    (float) x,
                    (float) y,
                    (float) fillW,
                    (float) h,
                    (float) (h / 2),
                    color
            );
        }

        if (iconId != null && !iconId.isEmpty()) {

            double s = h * 1.15;

            Draw.circle(
                    gc,
                    (float) (x + 4 + s / 2),
                    (float) (y + h / 2),
                    (float) (s * 0.62),
                    Color.rgb(0xFF, 0xFC, 0xF7, 0.82)
            );

            Draw.icon(
                    gc,
                    iconId,
                    (float) (x + 4 + s / 2),
                    (float) (y + h / 2),
                    (float) s,
                    Palette.TEXT_JFX
            );
        }
    }

    public static void panel(
            GraphicsContext gc,
            double x, double y,
            double w, double h
    ) {

        gc.setFill(Color.rgb(0x6A, 0x50, 0x60, 0.16));

        Draw.round(
                gc,
                (float) (x + 3),
                (float) (y + 4),
                (float) w,
                (float) h,
                18,
                Color.rgb(0x5A, 0x46, 0x5A, 0.16)
        );

        Draw.roundOutlined(
                gc,
                (float) x,
                (float) y,
                (float) w,
                (float) h,
                18,
                Palette.PANEL_JFX,
                Palette.PANEL_BORDER_JFX
        );
    }

    public static void title(
            GraphicsContext gc,
            String text,
            double x,
            double y
    ) {

        gc.setFont(Font.font("System", FontWeight.BOLD, 21));
        gc.setFill(Palette.TEXT_JFX);
        gc.setTextAlign(TextAlignment.LEFT);
        gc.fillText(text, x, y);
    }

    private static double getTextWidth(
            GraphicsContext gc,
            String text
    ) {

        javafx.scene.text.Text t = new javafx.scene.text.Text(text);
        t.setFont(gc.getFont());

        return t.getLayoutBounds().getWidth();
    }
}
