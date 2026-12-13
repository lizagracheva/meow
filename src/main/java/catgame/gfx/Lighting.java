package catgame.gfx;

import catgame.core.GameConfig;
import catgame.model.GameState;
import catgame.world.PlacedItem;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.effect.BlendMode;

public final class Lighting {
    private static Canvas layer;
    private static WritableImage img;

    private Lighting() {}

    public static void apply(GraphicsContext gc, GameState gs, float t) {
        int overlay = gs.time.lightOverlay();
        int alpha = (overlay >>> 24) & 0xFF;
        if (alpha < 24) return;

        // Рисуем тёмный слой
        gc.setFill(Color.rgb(
                (overlay >> 16) & 0xFF,
                (overlay >> 8) & 0xFF,
                overlay & 0xFF,
                alpha / 255.0
        ));
        gc.fillRect(0, 0, GameConfig.WORLD_W, GameConfig.WORLD_H);

        // Рисуем источники света поверх тёмного слоя
        for (Light l : collectLights(gs)) {
            if (l.glow == null) continue;
            float flicker = l.flicker ? 0.85f + 0.15f * (float) Math.sin(t * 9 + l.x) : 1f;

            // Светлый круг с градиентом
            gc.setFill(new RadialGradient(0, 0, l.x, l.y, l.r, false, CycleMethod.NO_CYCLE,
                    new Stop(0, Palette.alpha(l.glow, 0.6 * l.strength * flicker)),
                    new Stop(0.5, Palette.alpha(l.glow, 0.3 * l.strength * flicker)),
                    new Stop(1, Palette.alpha(l.glow, 0))
            ));
            gc.fillOval(l.x - l.r, l.y - l.r, l.r * 2, l.r * 2);
        }
    }

    private static class Light {
        float x, y, r, strength;
        Color glow;
        boolean flicker;
    }

    private static java.util.List<Light> collectLights(GameState gs) {
        var out = new java.util.ArrayList<Light>();
        boolean ny = gs.settings.newYearTheme;
        for (PlacedItem p : gs.apartment.items) {
            switch (p.type) {
                case LAMP -> {
                    Light l = new Light();
                    l.x = p.x; l.y = p.y - 118; l.r = 210; l.strength = 0.95f;
                    l.glow = Color.web("#FFD98A");
                    out.add(l);
                }
                case TV -> {
                    if (!ny) break;
                    Light l = new Light();
                    l.x = p.x; l.y = p.y; l.r = 170; l.strength = 0.75f;
                    l.glow = Color.web("#E8763A");
                    l.flicker = true;
                    out.add(l);
                }
                case TREE -> {
                    if (!ny) break;
                    Light l = new Light();
                    l.x = p.x; l.y = p.y - 95; l.r = 150; l.strength = 0.7f;
                    l.glow = Color.web("#A8E8B0");
                    l.flicker = true;
                    out.add(l);
                }
                case GARLAND -> {
                    if (!ny) break;
                    Light l = new Light();
                    l.x = p.x; l.y = p.y; l.r = 150; l.strength = 0.45f;
                    l.glow = Color.web("#FAD35A");
                    out.add(l);
                }
                case WINDOW -> {
                    Light l = new Light();
                    l.x = p.x; l.y = p.y; l.r = 115; l.strength = 0.28f;
                    l.glow = gs.time.isNight() ? Color.web("#9FB2E8") : Color.web("#FFF2CC");
                    out.add(l);
                }
                default -> {}
            }
        }
        return out;
    }
}