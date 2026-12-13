
package catgame.gfx;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

/** Помощники рисования для JavaFX GraphicsContext. */
public final class Draw {
    private Draw() {}

    public static void shadow(GraphicsContext gc, double x, double y, double w, double h, int alpha) {
        gc.setFill(Color.rgb(90, 60, 70, alpha / 255.0));
        gc.fillOval(x - w / 2, y - h / 2, w, h);
    }

    public static void round(GraphicsContext gc, double x, double y, double w, double h, double r, Color c) {
        gc.setFill(c);
        gc.fillRoundRect(x, y, w, h, r, r);
    }

    public static void roundOutlined(GraphicsContext gc, double x, double y, double w, double h, double r, Color fill, Color border) {
        gc.setFill(fill);
        gc.fillRoundRect(x, y, w, h, r, r);
        gc.setStroke(border);
        gc.setLineWidth(2f);
        gc.strokeRoundRect(x, y, w, h, r, r);
    }

    public static void ellipse(GraphicsContext gc, double cx, double cy, double rx, double ry, Color c) {
        gc.setFill(c);
        gc.fillOval(cx - rx, cy - ry, rx * 2, ry * 2);
    }

    public static void circle(GraphicsContext gc, double cx, double cy, double r, Color c) {
        ellipse(gc, cx, cy, r, r, c);
    }

    public static void heart(GraphicsContext gc, double x, double y, double size, Color c) {
        double s = size / 16f;
        gc.setFill(c);
        gc.beginPath();
        gc.moveTo(x, y + 6 * s);
        gc.bezierCurveTo(x - 9 * s, y - 2 * s, x - 6 * s, y - 10 * s, x, y - 4 * s);
        gc.bezierCurveTo(x + 6 * s, y - 10 * s, x + 9 * s, y - 2 * s, x, y + 6 * s);
        gc.closePath();
        gc.fill();
    }

    public static void sparkle(GraphicsContext gc, double x, double y, double size, Color c) {
        gc.setFill(c);
        gc.beginPath();
        gc.moveTo(x, y - size);
        gc.quadraticCurveTo(x + size * 0.18f, y - size * 0.18f, x + size, y);
        gc.quadraticCurveTo(x + size * 0.18f, y + size * 0.18f, x, y + size);
        gc.quadraticCurveTo(x - size * 0.18f, y + size * 0.18f, x - size, y);
        gc.quadraticCurveTo(x - size * 0.18f, y - size * 0.18f, x, y - size);
        gc.closePath();
        gc.fill();
    }

    public static void star(GraphicsContext gc, double x, double y, double r, Color c) {
        gc.setFill(c);
        gc.beginPath();
        for (int i = 0; i < 10; i++) {
            double rad = i % 2 == 0 ? r : r * 0.45;
            double ang = -Math.PI / 2 + i * Math.PI / 5;
            double px = x + Math.cos(ang) * rad;
            double py = y + Math.sin(ang) * rad;
            if (i == 0) gc.moveTo(px, py);
            else gc.lineTo(px, py);
        }
        gc.closePath();
        gc.fill();
    }

    public static void coin(GraphicsContext gc, double x, double y, double r) {
        circle(gc, x, y, r, Palette.COIN_DARK_JFX);
        circle(gc, x - r * 0.1f, y - r * 0.1f, r * 0.85f, Palette.COIN_JFX);
        gc.setFill(Palette.COIN_DARK_JFX);
        gc.setFont(Font.font("System", FontWeight.BOLD, r * 1.1f));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText("P", x, y + r * 0.35f);
    }

    public static void textC(GraphicsContext gc, String s, double x, double y, Color c) {
        gc.setFill(c);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText(s, x, y);
    }

    public static void textOutlined(GraphicsContext gc, String s, double x, double y, Color fill, Color outline, double px) {
        gc.setFill(outline);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                if (dx != 0 || dy != 0) {
                    gc.fillText(s, x + dx * px, y + dy * px);
                }
            }
        }
        gc.setFill(fill);
        gc.fillText(s, x, y);
    }

    public static void vGradient(GraphicsContext gc, double x, double y, double w, double h, Color top, Color bottom) {
        gc.setFill(new LinearGradient(x, y, x, y + h, false, CycleMethod.NO_CYCLE,
                new Stop(0, top), new Stop(1, bottom)));
        gc.fillRect(x, y, w, h);
    }

    public static void rectK(GraphicsContext gc, double x, double y, double w, double h) {
        gc.fillRect(x, y, w, h);
    }

    public static void lineK(GraphicsContext gc, double x1, double y1, double x2, double y2) {
        gc.strokeLine(x1, y1, x2, y2);
    }

    /** Поворот вокруг точки (x, y) в JavaFX. */
    public static void rotateAround(GraphicsContext gc, double angle, double x, double y) {
        gc.translate(x, y);
        gc.rotate(angle);
        gc.translate(-x, -y);
    }

    public static void restoreRotation(GraphicsContext gc) {
        gc.restore();
    }

    // ================= ВЕКТОРНЫЕ ИКОНКИ =================
    public static void icon(GraphicsContext gc, String id, double cx, double cy, double s, Color c) {
        switch (id) {
            case "coin" -> coin(gc, cx, cy, s * 0.55f);
            case "star" -> star(gc, cx, cy, s * 0.6f, c);
            case "heart" -> heart(gc, cx, cy, s, c);
            case "food" -> {
                gc.setFill(c);
                gc.fillOval(cx - s * 0.5f, cy - s * 0.45f, s * 0.85f, s * 0.8f);
                gc.setFill(Palette.lighter(c, 0.45f));
                gc.setLineWidth(s * 0.16f);
                gc.setLineCap(StrokeLineCap.ROUND);
                gc.strokeLine(cx + s * 0.3f, cy + s * 0.1f, cx + s * 0.62f, cy + s * 0.42f);
                circle(gc, cx + s * 0.66f, cy + s * 0.3f, s * 0.12f, Palette.lighter(c, 0.6f));
                circle(gc, cx + s * 0.5f, cy + s * 0.52f, s * 0.12f, Palette.lighter(c, 0.6f));
            }
            case "energy" -> {
                gc.setFill(c);
                gc.beginPath();
                gc.moveTo(cx + s * 0.25f, cy - s * 0.55f);
                gc.lineTo(cx - s * 0.2f, cy + s * 0.05f);
                gc.lineTo(cx + s * 0.02f, cy + s * 0.05f);
                gc.lineTo(cx - s * 0.15f, cy + s * 0.55f);
                gc.lineTo(cx + s * 0.3f, cy - s * 0.08f);
                gc.lineTo(cx + s * 0.05f, cy - s * 0.08f);
                gc.closePath();
                gc.fill();
            }
            case "fun" -> {
                circle(gc, cx, cy, s * 0.5f, c);
                gc.setFill(Palette.lighter(c, 0.5f));
                gc.fillArc(cx - s * 0.5f, cy - s * 0.5f, s, s, -90, 90, ArcType.ROUND);
                gc.setStroke(Palette.darker(c, 0.25f));
                gc.setLineWidth(s * 0.1f);
                gc.strokeOval(cx - s * 0.5f, cy - s * 0.5f, s, s);
            }
            case "clean" -> {
                gc.setStroke(c);
                gc.setLineWidth(s * 0.12f);
                gc.strokeOval(cx - s * 0.45f, cy - s * 0.45f, s * 0.9f, s * 0.9f);
                circle(gc, cx - s * 0.16f, cy - s * 0.18f, s * 0.1f, c);
                sparkle(gc, cx + s * 0.34f, cy - s * 0.34f, s * 0.22f, c);
            }
            case "wash" -> {
                gc.setFill(c);
                gc.fillRoundRect(cx - s * 0.4f, cy + s * 0.05f, s * 0.8f, s * 0.45f, s * 0.2f, s * 0.2f);
                gc.setStroke(c);
                gc.setLineWidth(s * 0.11f);
                gc.strokeOval(cx - s * 0.18f, cy - s * 0.34f, s * 0.3f, s * 0.3f);
                gc.strokeOval(cx + s * 0.16f, cy - s * 0.52f, s * 0.22f, s * 0.22f);
                circle(gc, cx + s * 0.22f, cy - s * 0.44f, s * 0.06f, Palette.lighter(c, 0.5f));
            }
            case "gift" -> {
                gc.setFill(c);
                gc.fillRoundRect(cx - s * 0.45f, cy - s * 0.25f, s * 0.9f, s * 0.62f, 3, 3);
                gc.fillRoundRect(cx - s * 0.3f, cy - s * 0.5f, s * 0.6f, s * 0.28f, 3, 3);
                gc.setFill(Palette.lighter(c, 0.5f));
                gc.fillRect(cx - s * 0.08f, cy - s * 0.5f, s * 0.16f, s * 0.87f);
                gc.fillRect(cx - s * 0.45f, cy - s * 0.06f, s * 0.9f, s * 0.14f);
                circle(gc, cx - s * 0.18f, cy - s * 0.55f, s * 0.12f, Palette.lighter(c, 0.5f));
                circle(gc, cx + s * 0.18f, cy - s * 0.55f, s * 0.12f, Palette.lighter(c, 0.5f));
            }
            case "shop" -> {
                gc.setStroke(c);
                gc.setLineWidth(s * 0.12f);
                gc.setLineCap(StrokeLineCap.ROUND);
                gc.beginPath();
                gc.moveTo(cx - s * 0.55f, cy - s * 0.4f);
                gc.lineTo(cx - s * 0.3f, cy - s * 0.4f);
                gc.lineTo(cx - s * 0.08f, cy + s * 0.25f);
                gc.lineTo(cx + s * 0.45f, cy + s * 0.25f);
                gc.lineTo(cx + s * 0.6f, cy - s * 0.22f);
                gc.lineTo(cx - s * 0.22f, cy - s * 0.22f);
                gc.stroke();
                circle(gc, cx + s * 0.02f, cy + s * 0.45f, s * 0.11f, c);
                circle(gc, cx + s * 0.38f, cy + s * 0.45f, s * 0.11f, c);
            }
            case "wardrobe" -> {
                gc.setFill(c);
                gc.beginPath();
                gc.moveTo(cx, cy);
                gc.lineTo(cx - s * 0.55f, cy - s * 0.4f);
                gc.lineTo(cx - s * 0.5f, cy + s * 0.38f);
                gc.closePath();
                gc.fill();
                gc.beginPath();
                gc.moveTo(cx, cy);
                gc.lineTo(cx + s * 0.55f, cy - s * 0.4f);
                gc.lineTo(cx + s * 0.5f, cy + s * 0.38f);
                gc.closePath();
                gc.fill();
                circle(gc, cx, cy, s * 0.16f, Palette.lighter(c, 0.35f));
            }
            case "quests" -> {
                gc.setFill(c);
                gc.fillRoundRect(cx - s * 0.4f, cy - s * 0.5f, s * 0.8f, s, 3, 3);
                gc.setFill(Palette.WHITE_SOFT_JFX);
                for (int i = 0; i < 3; i++)
                    gc.fillRect(cx - s * 0.28f, cy - s * 0.3f + i * s * 0.3f, s * 0.56f, s * 0.12f);
                gc.setFill(Palette.PINK_DARK_JFX);
                gc.fillRoundRect(cx - s * 0.14f, cy - s * 0.6f, s * 0.28f, s * 0.16f, 3, 3);
            }
            case "tidy" -> {
                gc.setStroke(c);
                gc.setLineWidth(s * 0.13f);
                gc.setLineCap(StrokeLineCap.ROUND);
                gc.strokeLine(cx - s * 0.3f, cy - s * 0.55f, cx + s * 0.15f, cy - s * 0.02f);
                gc.setFill(c);
                gc.beginPath();
                gc.moveTo(cx + s * 0.05f, cy - s * 0.1f);
                gc.lineTo(cx + s * 0.5f, cy + s * 0.28f);
                gc.lineTo(cx + s * 0.28f, cy + s * 0.52f);
                gc.lineTo(cx - s * 0.12f, cy + s * 0.12f);
                gc.closePath();
                gc.fill();
            }
            case "edit" -> {
                gc.setFill(c);
                gc.fillRoundRect(cx - s * 0.55f, cy - s * 0.1f, s * 1.1f, s * 0.42f, s * 0.2f, s * 0.2f);
                gc.fillRoundRect(cx - s * 0.55f, cy - s * 0.45f, s * 0.22f, s * 0.5f, s * 0.1f, s * 0.1f);
                gc.fillRoundRect(cx + s * 0.33f, cy - s * 0.45f, s * 0.22f, s * 0.5f, s * 0.1f, s * 0.1f);
                gc.fillRoundRect(cx - s * 0.36f, cy - s * 0.3f, s * 0.72f, s * 0.3f, s * 0.1f, s * 0.1f);
            }
            case "feed" -> {
                gc.setFill(c);
                gc.fillArc(cx - s * 0.45f, cy - s * 0.35f, s * 0.9f, s * 0.7f, 0, 180, ArcType.CHORD);
                gc.setFill(Palette.lighter(c, 0.4f));
                gc.fillOval(cx - s * 0.42f, cy - s * 0.38f, s * 0.84f, s * 0.2f);
            }
            case "gear" -> {
                gc.setFill(c);
                for (int i = 0; i < 8; i++) {
                    double a = i * Math.PI / 4;
                    gc.fillRect(cx + Math.cos(a) * s * 0.42f - s * 0.09f,
                            cy + Math.sin(a) * s * 0.42f - s * 0.09f, s * 0.18f, s * 0.18f);
                }
                circle(gc, cx, cy, s * 0.38f, c);
                gc.setFill(Palette.WHITE_SOFT_JFX);
                circle(gc, cx, cy, s * 0.16f, Palette.WHITE_SOFT_JFX);
            }
            case "sun" -> {
                circle(gc, cx, cy, s * 0.3f, c);
                gc.setStroke(c);
                gc.setLineWidth(s * 0.1f);
                gc.setLineCap(StrokeLineCap.ROUND);
                for (int i = 0; i < 8; i++) {
                    double a = i * Math.PI / 4;
                    gc.strokeLine(cx + Math.cos(a) * s * 0.42f, cy + Math.sin(a) * s * 0.42f,
                            cx + Math.cos(a) * s * 0.58f, cy + Math.sin(a) * s * 0.58f);
                }
            }
            case "rain" -> {
                gc.setFill(c);
                gc.fillArc(cx - s * 0.5f, cy - s * 0.5f, s * 0.6f, s * 0.6f, 0, 180, ArcType.CHORD);
                gc.fillArc(cx - s * 0.1f, cy - s * 0.55f, s * 0.6f, s * 0.6f, 0, 180, ArcType.CHORD);
                gc.fillRect(cx - s * 0.5f, cy - s * 0.22f, s, s * 0.22f);
                gc.fillOval(cx - s * 0.4f, cy + s * 0.1f, s * 0.16f, s * 0.24f);
                gc.fillOval(cx - s * 0.08f, cy + s * 0.1f, s * 0.16f, s * 0.24f);
                gc.fillOval(cx + s * 0.24f, cy + s * 0.1f, s * 0.16f, s * 0.24f);
            }
            case "snow" -> {
                gc.setStroke(c);
                gc.setLineWidth(s * 0.11f);
                gc.setLineCap(StrokeLineCap.ROUND);
                for (int i = 0; i < 6; i++) {
                    double a = i * Math.PI / 3;
                    gc.strokeLine(cx - Math.cos(a) * s * 0.45f, cy - Math.sin(a) * s * 0.45f,
                            cx + Math.cos(a) * s * 0.45f, cy + Math.sin(a) * s * 0.45f);
                }
                circle(gc, cx, cy, s * 0.14f, c);
            }
            case "crescent" -> {
                gc.setFill(c);
                gc.fillArc(cx - s * 0.45f, cy - s * 0.45f, s * 0.9f, s * 0.9f, 90, 180, ArcType.ROUND);
            }
            case "play" -> {
                gc.setFill(c);
                gc.beginPath();
                gc.moveTo(cx - s * 0.35f, cy - s * 0.45f);
                gc.lineTo(cx + s * 0.5f, cy);
                gc.lineTo(cx - s * 0.35f, cy + s * 0.45f);
                gc.closePath();
                gc.fill();
            }
            case "trash" -> {
                gc.setFill(c);
                gc.fillRoundRect(cx - s * 0.3f, cy - s * 0.3f, s * 0.6f, s * 0.75f, 4, 4);
                gc.fillRect(cx - s * 0.4f, cy - s * 0.42f, s * 0.8f, s * 0.12f);
                gc.fillRect(cx - s * 0.1f, cy - s * 0.55f, s * 0.2f, s * 0.14f);
            }
            case "alert" -> {
                gc.setFill(c);
                gc.fillRoundRect(cx - s * 0.09f, cy - s * 0.5f, s * 0.18f, s * 0.62f, s * 0.09f, s * 0.09f);
                circle(gc, cx, cy + s * 0.36f, s * 0.11f, c);
            }
            case "sparkle" -> sparkle(gc, cx, cy, s * 0.6f, c);
            case "paw" -> {
                gc.setFill(c);
                circle(gc, cx, cy + s * 0.15f, s * 0.32f, c);
                circle(gc, cx - s * 0.3f, cy - s * 0.2f, s * 0.13f, c);
                circle(gc, cx - s * 0.1f, cy - s * 0.35f, s * 0.13f, c);
                circle(gc, cx + s * 0.12f, cy - s * 0.33f, s * 0.13f, c);
                circle(gc, cx + s * 0.32f, cy - s * 0.16f, s * 0.12f, c);
            }
            default -> circle(gc, cx, cy, s * 0.4f, c);
        }
    }
}
