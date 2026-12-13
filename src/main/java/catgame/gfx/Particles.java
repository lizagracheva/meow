package catgame.gfx;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.StrokeLineCap;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** Лёгкая система частиц: сердечки, искры, монетки, Zzz, ноты, конфетти. */
public class Particles {
    private static class P {
        String kind;
        float x, y, vx, vy, life, maxLife, size, sway;
    }

    private final List<P> list = new ArrayList<>();
    private float t = 0;

    public void spawn(String kind, float x, float y) {
        P p = new P();
        p.kind = kind;
        p.x = x;
        p.y = y;
        p.maxLife = p.life = switch (kind) {
            case "heart" -> 1.6f;
            case "sparkle" -> 0.9f;
            case "coin" -> 1.4f;
            case "zzz" -> 2.4f;
            case "note" -> 1.6f;
            case "bubble" -> 1.5f;
            case "confetti" -> 2.2f;
            default -> 1.2f;
        };
        p.size = switch (kind) {
            case "heart" -> 10 + (float) (Math.random() * 7);
            case "sparkle" -> 5 + (float) (Math.random() * 6);
            case "coin" -> 9;
            case "zzz" -> 11;
            case "bubble" -> 6 + (float) (Math.random() * 5);
            case "confetti" -> 5;
            default -> 8;
        };
        switch (kind) {
            case "heart" -> { p.vx = (float) (Math.random() * 24 - 12); p.vy = -34 - (float) Math.random() * 16; }
            case "sparkle" -> { p.vx = (float) (Math.random() * 36 - 18); p.vy = -28 - (float) Math.random() * 22; }
            case "coin" -> { p.vx = (float) (Math.random() * 30 - 15); p.vy = -95 - (float) Math.random() * 40; }
            case "zzz" -> { p.vx = 14; p.vy = -22; }
            case "note" -> { p.vx = (float) (Math.random() * 20 - 10); p.vy = -26; }
            case "bubble" -> { p.vx = (float) (Math.random() * 14 - 7); p.vy = -22 - (float) Math.random() * 14; }
            case "confetti" -> {
                p.vx = (float) (Math.random() * 180 - 90);
                p.vy = -160 - (float) Math.random() * 80;
                p.sway = (float) (Math.random() * 6);
            }
        }
        list.add(p);
        if (list.size() > 140) list.remove(0);
    }

    public void burstConfetti(float x, float y, int n) {
        for (int i = 0; i < n; i++) spawn("confetti", x, y);
    }

    public void update(float dt) {
        t += dt;
        Iterator<P> it = list.iterator();
        while (it.hasNext()) {
            P p = it.next();
            p.life -= dt;
            if (p.life <= 0) { it.remove(); continue; }
            p.x += p.vx * dt;
            p.y += p.vy * dt;
            switch (p.kind) {
                case "coin" -> p.vy += 260 * dt;
                case "confetti" -> { p.vy += 190 * dt; p.x += (float) Math.sin(t * 4 + p.sway) * 22 * dt; }
                case "zzz" -> p.x += 6 * dt;
                default -> p.vy *= (1 - dt * 0.6f);
            }
        }
    }

    public void draw(GraphicsContext gc) {
        for (P p : list) {
            float k = p.life / p.maxLife;
            int alpha = Math.max(0, Math.min(255, Math.round(255 * Math.min(1, k * 1.6f))));
            switch (p.kind) {
                case "heart" -> Draw.heart(gc, p.x, p.y, p.size * (0.7f + 0.3f * k), Palette.alpha(Palette.HEART_JFX, alpha / 255.0));
                case "sparkle" -> Draw.sparkle(gc, p.x, p.y, p.size * (0.5f + 0.6f * k), Palette.alpha(Palette.YELLOW_DARK_JFX, alpha / 255.0));
                case "coin" -> {
                    float w = Math.abs((float) Math.sin(p.life * 9)) * 0.7f + 0.3f;
                    double oldAlpha = gc.getGlobalAlpha();
                    gc.setGlobalAlpha(alpha / 255.0);
                    Draw.coin(gc, p.x, p.y, p.size * w);
                    gc.setGlobalAlpha(oldAlpha);
                }
                case "zzz" -> {
                    gc.setFont(Palette.uiBold(p.size * (1.6f - k)));
                    gc.setFill(Palette.alpha(Color.web("#7F9FD9"), alpha / 255.0));
                    gc.fillText("z", p.x, p.y);
                }
                case "note" -> {
                    gc.setFont(Palette.emoji(p.size + 6));
                    gc.setFill(Palette.alpha(Palette.PINK_DARK_JFX, alpha / 255.0));
                    gc.fillText("♪", p.x, p.y);
                }
                case "bubble" -> {
                    gc.setStroke(Palette.alpha(Color.web("#BFE0F0"), alpha / 255.0));
                    gc.setLineWidth(1.6f);
                    gc.strokeOval(p.x - p.size / 2, p.y - p.size / 2, p.size, p.size);
                    gc.setFill(Palette.alpha(Color.WHITE, alpha / 255.0));
                    gc.fillOval(p.x - p.size * 0.18f, p.y - p.size * 0.28f, p.size * 0.3f, p.size * 0.3f);
                }
                case "confetti" -> {
                    Color[] cs = { Palette.PINK_JFX, Palette.BLUE_JFX, Palette.YELLOW_JFX, Palette.GREEN_JFX };
                    Color c = cs[(int) (p.sway) % cs.length];
                    gc.setFill(Palette.alpha(c, alpha / 255.0));
                    gc.fillRect(p.x, p.y, p.size, p.size * 0.7f);
                }
            }
        }
    }

    public boolean isEmpty() { return list.isEmpty(); }
}