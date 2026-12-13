package catgame.gfx;

import catgame.core.GameConfig;
import catgame.core.GameTime;
import catgame.model.FoodType;
import catgame.model.GameState;
import catgame.world.FurnitureType;
import catgame.world.PlacedItem;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;

/** Рисует все виды мебели и предметов. Предметы рисуются в мировых координатах. */
public final class FurnitureRenderer {
    private FurnitureRenderer() {}

    private static final Color[] WOODS = { Color.web("#C98A5B"), Color.web("#B07048"), Color.web("#D9A878") };
    private static final Color[] SOFTS = { Color.web("#B3CBA6"), Color.web("#D9A570"), Color.web("#E9C9CB") };

    public static void draw(GraphicsContext gc, GameState gs, PlacedItem item, float t) {
        FurnitureType type = item.type;
        float wiggle = 0;
        if (gs.events.wobbledItem == item && gs.events.wobbleItem > 0)
            wiggle = (float) Math.sin(t * 22) * 0.08f * (gs.events.wobbleItem / 1.6f);
        if (gs.events.plantItem == item && gs.events.plantWobble > 0)
            wiggle = (float) Math.sin(t * 14) * 0.09f * (gs.events.plantWobble / 2.5f);
        if (wiggle != 0) {
            gc.save();
            float pivotY = item.y;
            Draw.rotateAround(gc, Math.toDegrees(wiggle), item.x, pivotY);
        }
        if (type.wall) drawWall(gc, gs, item, t);
        else drawFloor(gc, gs, item, t);
        if (wiggle != 0) gc.restore();
    }

    // ================= НАСТЕННЫЕ =================
    private static void drawWall(GraphicsContext gc, GameState gs, PlacedItem item, float t) {
        float x = item.x, y = item.y;
        switch (item.type) {
            case WINDOW -> drawWindow(gc, gs, item, t);
            case TV -> {
                Draw.round(gc, x - 62, y - 44, 124, 78, 10, Color.web("#4A4A55"));
                Draw.round(gc, x - 56, y - 38, 112, 62, 6, Color.web("#8FD0E8"));
                if (gs.settings.newYearTheme) {
                    gc.setFill(Color.web("#3A2C28"));
                    gc.fillRect(x - 56, y - 38, 112, 62);
                    gc.setFill(Color.web("#7A4A3A"));
                    gc.fillArc(x - 40, y - 30, 80, 70, 0, 180, ArcType.OPEN);
                    gc.setFill(Color.web("#2A1E1A"));
                    gc.fillArc(x - 34, y - 24, 68, 58, 0, 180, ArcType.OPEN);
                    gc.setFill(Color.web("#5A3A26"));
                    gc.fillRoundRect(x - 20, y + 8, 40, 8, 4, 4);
                    gc.fillRoundRect(x - 14, y + 2, 28, 8, 4, 4);
                    for (int i = 0; i < 3; i++) {
                        float fh = 16 + i * 5 + (float) Math.sin(t * 7 + i * 2) * 4;
                        float fx = x - 8 + i * 8;
                        Color fc = i == 0 ? Color.web("#E86A2A") : i == 1 ? Color.web("#F5A03A") : Color.web("#FAD35A");
                        gc.setFill(fc);
                        gc.beginPath();
                        gc.moveTo(fx - 6, y + 8);
                        gc.quadraticCurveTo(fx - 7, y + 8 - fh * 0.6f, fx, y + 8 - fh);
                        gc.quadraticCurveTo(fx + 7, y + 8 - fh * 0.6f, fx + 6, y + 8);
                        gc.closePath();
                        gc.fill();
                    }
                    gc.setFill(new RadialGradient(0, 0, x, y + 4, 8, false, CycleMethod.NO_CYCLE,
                            new Stop(0, Palette.alpha(Color.web("#E86A2A"), 70 / 255.0)),
                            new Stop(1, Palette.alpha(Color.web("#E86A2A"), 0))));
                    gc.fillOval(x - 90, y - 70, 180, 150);
                } else {
                    gc.setFill(Color.web("#BFE8F5"));
                    gc.fillRect(x - 56, y - 38, 112, 34);
                    gc.setFill(Color.web("#9AD89A"));
                    gc.fillArc(x - 56, y - 12, 112, 26, 0, 180, ArcType.OPEN);
                    Draw.circle(gc, x + 30, y - 26, 9, Palette.alpha(Palette.YELLOW_JFX, 220 / 255.0));
                    Draw.ellipse(gc, x - 20, y - 16, 16, 10, Color.web("#7CB877"));
                    Draw.ellipse(gc, x + 6, y - 14, 12, 8, Color.web("#8CCF88"));
                }
                gc.setFill(Palette.alpha(Color.WHITE, 46 / 255.0));
                gc.fillRect(x - 52, y - 36, 12, 56);
                if (gs.settings.newYearTheme) {
                    float[] cxs = { x - 34, x + 30 };
                    float[] hts = { 16, 22 };
                    for (int i = 0; i < 2; i++) {
                        float sx0 = cxs[i], sy0 = y - 46;
                        Draw.round(gc, sx0 - 4, sy0 - hts[i], 8, hts[i], 3, Palette.MILKY_JFX);
                        float fl = 4 + (float) Math.sin(t * 9 + i * 2.2) * 1.8f;
                        gc.setFill(new RadialGradient(0, 0, sx0, sy0 - hts[i] - 3, 2, false, CycleMethod.NO_CYCLE,
                                new Stop(0, Palette.alpha(Color.web("#F5A03A"), 110 / 255.0)),
                                new Stop(1, Palette.alpha(Color.web("#F5A03A"), 0))));
                        gc.fillOval(sx0 - 16, sy0 - hts[i] - 20, 32, 32);
                        Draw.ellipse(gc, sx0, sy0 - hts[i] - fl * 0.55f, 3, fl, Color.web("#F5A03A"));
                        Draw.ellipse(gc, sx0, sy0 - hts[i] - fl * 0.45f, 1.6f, fl * 0.6f, Color.web("#FAD35A"));
                    }
                }
            }
            case CABINET -> {
                Color c = WOODS[item.variant % WOODS.length];
                Draw.round(gc, x - 65, y - 40, 130, 80, 8, c);
                gc.setFill(Palette.darker(c, 0.18f));
                Draw.rectK(gc, x - 3, y - 40, 6, 80);
                Draw.circle(gc, x - 16, y, 4, Palette.darker(c, 0.35f));
                Draw.circle(gc, x + 16, y, 4, Palette.darker(c, 0.35f));
            }
            case TOWEL -> {
                Draw.round(gc, x - 40, y - 32, 80, 8, 4, Palette.WOOD_JFX);
                Draw.round(gc, x - 34, y - 26, 28, 52, 8, Palette.PINK_JFX);
                Draw.round(gc, x + 2, y - 26, 28, 44, 8, Palette.BLUE_JFX);
                gc.setFill(Palette.alpha(Palette.darker(Palette.PINK_JFX, 0.2f), 120 / 255.0));
                Draw.rectK(gc, x - 34, y - 6, 28, 4);
                Draw.rectK(gc, x + 2, y - 2, 28, 4);
            }
            case PAINTING -> {
                Color frame = WOODS[item.variant % WOODS.length];
                Draw.round(gc, x - 50, y - 40, 100, 80, 6, frame);
                Draw.round(gc, x - 42, y - 32, 84, 64, 4, Color.web("#EAF4EC"));
                gc.setFill(Color.web("#A9D3F2"));
                gc.fillRect(x - 42, y - 32, 84, 40);
                Draw.circle(gc, x + 20, y - 16, 8, Palette.YELLOW_JFX);
                gc.setFill(Color.web("#9AD89A"));
                gc.fillArc(x - 42, y + 8, 84, 50, 0, 180, ArcType.OPEN);
                Draw.ellipse(gc, x - 18, y + 4, 14, 9, Color.web("#7CB877"));
            }
            case GARLAND -> { if (gs.settings.newYearTheme) drawGarland(gc, item, t); }
            default -> {}
        }
    }

    private static void drawWindow(GraphicsContext gc, GameState gs, PlacedItem item, float t) {
        float x = item.x, y = item.y;
        float w = item.type.w, h = item.type.h;
        float gx = x - w / 2 + 6, gy = y - h / 2 + 6, gw = w - 12, gh = h - 12;
        GameTime time = gs.time;
        gc.setFill(new LinearGradient(gx, gy, gx, gy + gh, false, CycleMethod.NO_CYCLE,
                new Stop(0, Palette.jfx(time.skyTop())),
                new Stop(1, Palette.jfx(time.skyBottom()))));
        gc.fillRect(gx, gy, gw, gh);
        if (time.isNight()) {
            for (int i = 0; i < 14; i++) {
                float sx = gx + (i * 37 % (int) gw), sy = gy + (i * 23 % (int) (gh * 0.6f));
                float tw = 0.5f + 0.5f * (float) Math.sin(t * 2 + i);
                Draw.circle(gc, sx, sy, 1.2f + tw, Palette.alpha(Color.WHITE, (150 + Math.round(70 * tw)) / 255.0));
            }
        }
        boolean leftWindow = item.x < GameConfig.ROOM_W;
        boolean day = time.hour() >= 6 && time.hour() <= 20;
        float[] cel = time.celestialPos();
        float cx = gx + cel[0] * gw, cy = gy + cel[1] * gh;
        if (leftWindow && day) {
            Draw.circle(gc, cx, cy, 18, Palette.alpha(Palette.YELLOW_JFX, 60 / 255.0));
            Draw.circle(gc, cx, cy, 13, Palette.alpha(Palette.YELLOW_JFX, 210 / 255.0));
            Draw.circle(gc, cx, cy, 9, Palette.lighter(Palette.YELLOW_JFX, 0.45f));
        } else if (!leftWindow && !day) {
            Draw.circle(gc, cx, cy, 12, Color.web("#F2EED9"));
            Draw.circle(gc, cx + 5, cy - 3, 10, Palette.jfx(time.skyTop()));
            Draw.circle(gc, cx - 4, cy + 2, 2, Palette.alpha(Color.web("#D9D2B8"), 120 / 255.0));
            for (int i = 0; i < 3; i++) {
                float a = t * 1.2f + i * 2.1f;
                Draw.sparkle(gc, cx + (float) Math.cos(a) * 21, cy + (float) Math.sin(a) * 17,
                        2.8f, Palette.alpha(Color.WHITE, 170 / 255.0));
            }
        }
        for (int i = 0; i < 3; i++) {
            float speed = 8 + i * 5;
            float cw = gw + 60;
            float cxx = gx + ((time.cloudOffset() * speed + i * 80) % cw) - 30;
            float cyy = gy + 12 + i * 16;
            Color cc = time.isNight() ? Palette.alpha(Color.web("#9FA8C8"), 120 / 255.0) : Palette.alpha(Color.WHITE, 165 / 255.0);
            Draw.ellipse(gc, cxx, cyy, 20 - i * 3, 8 - i, cc);
            Draw.ellipse(gc, cxx + 12, cyy - 3, 13 - i * 2, 7 - i, cc);
        }
        if (gs.events.birdActive) {
            float bx = gx + gs.events.birdT * gw * 1.2f - gw * 0.1f;
            float by = gy + gh * 0.35f + (float) Math.sin(gs.events.birdT * 12) * 4;
            gc.setStroke(Color.web("#5A5A6A"));
            int flap = (int) (t * 14) % 2;
            gc.setLineWidth(2.4f);
            Draw.lineK(gc, bx - 5, by - flap * 3, bx, by);
            Draw.lineK(gc, bx, by, bx + 5, by - flap * 3);
            Draw.ellipse(gc, bx, by + 1, 3.4f, 2.6f, Color.web("#5A5A6A"));
        }
        float ra = time.rainAmount();
        if (time.weather() == GameTime.Weather.SNOW) {
            int sAlpha = Math.round(230 * ra);
            if (sAlpha > 12) {
                Draw.ellipse(gc, gx + gw * 0.25f, gy + gh - 6, 34, 9, Palette.alpha(Color.web("#F4F8FC"), sAlpha / 255.0));
                Draw.ellipse(gc, gx + gw * 0.78f, gy + gh - 5, 26, 7, Palette.alpha(Color.web("#F4F8FC"), sAlpha / 255.0));
                if (!leftWindow) {
                    float sx0 = gx + gw * 0.68f, sy0 = gy + gh - 12;
                    Draw.circle(gc, sx0, sy0 - 8, 10, Palette.alpha(Color.web("#F4F8FC"), sAlpha / 255.0));
                    Draw.circle(gc, sx0, sy0 - 22, 7.5f, Palette.alpha(Color.web("#F4F8FC"), sAlpha / 255.0));
                    Draw.circle(gc, sx0 - 2, sy0 - 24, 1.4f, Palette.alpha(Color.web("#3A3A4A"), sAlpha / 255.0));
                    Draw.circle(gc, sx0 + 2, sy0 - 24, 1.4f, Palette.alpha(Color.web("#3A3A4A"), sAlpha / 255.0));
                    gc.setFill(Palette.alpha(Palette.BLUE_DARK_JFX, sAlpha / 255.0));
                    gc.fillRect(sx0 - 5, sy0 - 33, 10, 6);
                    gc.setFill(Palette.alpha(Palette.PINK_DARK_JFX, sAlpha / 255.0));
                    gc.fillRect(sx0 - 6, sy0 - 17, 12, 3);
                }
            }
        }
        if (ra > 0.05f) {
            if (time.weather() == GameTime.Weather.RAIN) {
                gc.setStroke(Palette.alpha(Color.web("#9FC4E8"), Math.round(150 * ra) / 255.0));
                gc.setLineWidth(1.6f);
                for (int i = 0; i < 22; i++) {
                    float rx = gx + ((i * 53 + t * 380) % gw);
                    float ry = gy + ((i * 91 + t * 520) % gh);
                    Draw.lineK(gc, rx, ry, rx - 3, ry + 9);
                }
            } else {
                for (int i = 0; i < 26; i++) {
                    float sx = gx + ((i * 47 + (float) Math.sin(t + i) * 14 + t * 30) % gw);
                    float sy = gy + ((i * 83 + t * 70) % gh);
                    Draw.circle(gc, sx, sy, 2.6f, Palette.alpha(Color.WHITE, Math.round(215 * ra) / 255.0));
                }
            }
        }
        if (time.weather() == GameTime.Weather.SNOW) {
            int sillA = Math.round(220 * ra);
            if (sillA > 20) {
                Draw.ellipse(gc, x, y + h / 2f - 4, w / 2f - 6, 7, Palette.alpha(Color.web("#F4F8FC"), sillA / 255.0));
                Draw.ellipse(gc, x - w / 6f, y + h / 2f - 7, w / 5f, 6, Palette.alpha(Color.web("#FFFFFF"), sillA / 255.0));
            }
        }
        float ft = 9;
        gc.setFill(Palette.WHITE_SOFT_JFX);
        Draw.rectK(gc, x - w / 2, y - h / 2, w, ft);
        Draw.rectK(gc, x - w / 2, y + h / 2 - ft, w, ft);
        Draw.rectK(gc, x - w / 2, y - h / 2, ft, h);
        Draw.rectK(gc, x + w / 2 - ft, y - h / 2, ft, h);
        Draw.rectK(gc, x - 3, y - h / 2 + ft, 6, h - 2 * ft);
        Draw.rectK(gc, x - w / 2 + ft, y - 3, w - 2 * ft, 6);
        gc.setStroke(Palette.WOOD_DARK_JFX);
        gc.setLineWidth(5f);
        gc.strokeRoundRect(gx - 3, gy - 3, gw + 6, gh + 6, 8, 8);
        float floorY = (y >= GameConfig.ROOM_H ? GameConfig.ROOM_H : 0) + GameConfig.FLOOR_TOP;
        float curtW = 20, curtTop = y - h / 2f - 2;
        Color curt = Color.web("#A85751");
        Color curtDark = Palette.darker(curt, 0.3f);
        Draw.round(gc, x - w / 2 - 24, curtTop - 8, w + 48, 7, 3, Palette.WOOD_JFX);
        Draw.circle(gc, x - w / 2 - 26, curtTop - 4.5f, 4, Palette.WOOD_DARK_JFX);
        Draw.circle(gc, x + w / 2 + 26, curtTop - 4.5f, 4, Palette.WOOD_DARK_JFX);
        Draw.round(gc, x - w / 2 - 22, curtTop, curtW, floorY - curtTop, 6, curt);
        gc.setFill(Palette.alpha(curtDark, 170 / 255.0));
        for (int i = 0; i < 3; i++)
            Draw.lineK(gc, x - w / 2 - 22 + 4 + i * 6, curtTop + 4, x - w / 2 - 22 + 4 + i * 6, floorY - 6);
        gc.setFill(curt);
        Draw.round(gc, x + w / 2 + 2, curtTop, curtW, floorY - curtTop, 6, curt);
        gc.setFill(Palette.alpha(curtDark, 170 / 255.0));
        for (int i = 0; i < 3; i++)
            Draw.lineK(gc, x + w / 2 + 2 + 4 + i * 6, curtTop + 4, x + w / 2 + 2 + 4 + i * 6, floorY - 6);
        gc.setFill(Palette.alpha(curtDark, 220 / 255.0));
        Draw.rectK(gc, x - w / 2 - 22, floorY - 26, curtW, 5);
        Draw.rectK(gc, x + w / 2 + 2, floorY - 26, curtW, 5);
        Draw.round(gc, x - w / 2 - 8, y + h / 2 - 2, w + 16, 12, 5, Palette.WHITE_SOFT_JFX);
        gc.setFill(Palette.darker(Palette.WHITE_SOFT_JFX, 0.12f));
        Draw.rectK(gc, x - w / 2 - 8, y + h / 2 + 7, w + 16, 4);
        if (gs.settings.newYearTheme && !leftWindow) drawLightsString(gc, x - w / 2 + 4, y - h / 2 + 10, w - 8, t, 8);
    }

    private static void drawGarland(GraphicsContext gc, PlacedItem item, float t) {
        RoomRenderer.drawNYGarland(gc, item.x - item.type.w / 2f, item.y - 6, item.type.w);
    }

    private static void drawLightsString(GraphicsContext gc, float x, float y, float w, float t, int n) {
        Color[] cs = { Palette.PINK_JFX, Palette.YELLOW_JFX, Palette.BLUE_JFX, Palette.GREEN_JFX };
        for (int i = 0; i < n; i++) {
            float lx = x + w * i / (n - 1);
            float ly = y + (float) Math.sin(i * 1.7) * 4;
            float blink = 0.55f + 0.45f * (float) Math.sin(t * 3 + i * 1.3);
            Color c = cs[i % cs.length];
            Draw.circle(gc, lx, ly + 4, 3.4f, Palette.alpha(Palette.darker(c, 0.25f), 200 / 255.0));
            Draw.circle(gc, lx, ly + 4, 2.4f, Palette.alpha(Palette.lighter(c, 0.35f), Math.round(255 * blink) / 255.0));
        }
    }

    // ================= НАПОЛЬНЫЕ =================
    private static void drawFloor(GraphicsContext gc, GameState gs, PlacedItem item, float t) {
        float x = item.x, y = item.y;
        boolean ny = gs.settings.newYearTheme;
        switch (item.type) {
            case TREE -> { if (ny) drawTree(gc, item, t); }
            case GARLAND -> { if (ny) drawGarland(gc, item, t); }
            case SOFA -> drawSofa(gc, item);
            case RUG -> {
                Color[] rc = { Palette.MILKY_JFX, Palette.BEIGE_JFX, Palette.SKYB_JFX };
                Color c = rc[item.variant % 3];
                Draw.ellipse(gc, x, y - 14, 88, 26, Palette.alpha(Palette.TERRA_JFX, 120 / 255.0));
                Draw.ellipse(gc, x, y - 15, 82, 23, Palette.alpha(c, 240 / 255.0));
                Draw.ellipse(gc, x, y - 15, 52, 14, Palette.alpha(Palette.BEIGE_JFX, 200 / 255.0));
            }
            case SHELF -> {
                Color c = WOODS[item.variant % WOODS.length];
                Draw.shadow(gc, x, y + 2, 96, 14, 40);
                Draw.round(gc, x - 42, y - 150, 84, 150, 6, c);
                gc.setFill(Palette.darker(c, 0.12f));
                for (int i = 0; i < 3; i++) Draw.rectK(gc, x - 42, y - 110 + i * 40, 84, 6);
                Color[] books = { Palette.PINK_JFX, Palette.BLUE_JFX, Palette.GREEN_JFX, Palette.YELLOW_JFX };
                for (int i = 0; i < 4; i++)
                    Draw.round(gc, x - 30 + i * 13, y - 134, 10, 24, 2, books[i]);
                for (int i = 0; i < 3; i++)
                    Draw.round(gc, x - 26 + i * 14, y - 94, 11, 24, 2, books[(i + 2) % 4]);
                Draw.circle(gc, x + 22, y - 56, 9, Palette.PINK_JFX);
                Draw.ellipse(gc, x + 22, y - 64, 6, 8, Palette.GREEN_DARK_JFX);
            }
            case SCRATCHER -> {
                Draw.shadow(gc, x, y + 2, 90, 12, 40);
                Draw.round(gc, x - 40, y - 14, 80, 14, 7, Color.web("#D9B08A"));
                Draw.round(gc, x - 9, y - 88, 18, 76, 8, Color.web("#E8CBA4"));
                gc.setStroke(Palette.darker(Color.web("#E8CBA4"), 0.14f));
                gc.setLineWidth(2f);
                for (int i = 0; i < 9; i++)
                    Draw.lineK(gc, x - 9, y - 16 - i * 8, x + 9, y - 22 - i * 8);
                Draw.round(gc, x - 26, y - 100, 52, 14, 7, Color.web("#D9B08A"));
                gc.setStroke(Color.web("#D9B08A"));
                gc.setLineWidth(1.6f);
                float swing = (float) Math.sin(t * 2.2) * 6;
                Draw.lineK(gc, x + 24, y - 90, x + 24 + swing, y - 66);
                Draw.circle(gc, x + 24 + swing, y - 62, 6, Palette.PINK_JFX);
            }
            case BOX -> {
                Draw.shadow(gc, x, y + 2, 104, 16, 45);
                Draw.round(gc, x - 45, y - 60, 90, 60, 4, Color.web("#D9A96C"));
                gc.setFill(Color.web("#8A6A44"));
                gc.fillRect(x - 38, y - 22, 76, 22);
                gc.setFill(Color.web("#E8C48F"));
                gc.fillRect(x - 38, y - 22, 76, 5);
                gc.setFill(Color.web("#C9955C"));
                gc.beginPath();
                gc.moveTo(x - 45, y - 60);
                gc.lineTo(x - 60, y - 78);
                gc.lineTo(x - 22, y - 70);
                gc.lineTo(x - 22, y - 60);
                gc.closePath();
                gc.fill();
                gc.beginPath();
                gc.moveTo(x + 45, y - 60);
                gc.lineTo(x + 60, y - 78);
                gc.lineTo(x + 22, y - 70);
                gc.lineTo(x + 22, y - 60);
                gc.closePath();
                gc.fill();
                gc.setStroke(Palette.alpha(Palette.darker(Color.web("#D9A96C"), 0.2f), 160 / 255.0));
                gc.setLineWidth(2f);
                gc.strokeRect(x - 45, y - 60, 90, 60);
            }
            case BED -> drawBed(gc, item);
            case CATBED -> {
                Color c = SOFTS[item.variant % 3];
                Draw.shadow(gc, x, y + 2, 120, 18, 45);
                Draw.ellipse(gc, x, y - 12, 56, 20, Palette.darker(c, 0.15f));
                Draw.ellipse(gc, x, y - 15, 52, 18, c);
                Draw.ellipse(gc, x, y - 16, 38, 12, Palette.lighter(c, 0.35f));
            }
            case NIGHTSTAND -> {
                Color c = WOODS[item.variant % WOODS.length];
                Draw.shadow(gc, x, y + 2, 84, 12, 40);
                Draw.round(gc, x - 32, y - 66, 64, 62, 6, c);
                Draw.round(gc, x - 24, y - 58, 48, 20, 4, Palette.lighter(c, 0.25f));
                Draw.circle(gc, x, y - 48, 3.5f, Palette.darker(c, 0.35f));
                Draw.circle(gc, x, y - 18, 3.5f, Palette.darker(c, 0.35f));
            }
            case LAMP -> {
                Draw.shadow(gc, x, y + 2, 70, 12, 35);
                Draw.round(gc, x - 22, y - 8, 44, 8, 4, Color.web("#8A8A96"));
                gc.setFill(Color.web("#8A8A96"));
                Draw.rectK(gc, x - 3, y - 105, 6, 100);
                boolean night = gs.time.isNight();
                Color shade = night ? Color.web("#FFE9B8") : Color.web("#FFF4D9");
                gc.setFill(shade);
                gc.beginPath();
                gc.moveTo(x - 24, y - 105);
                gc.lineTo(x + 24, y - 105);
                gc.lineTo(x + 16, y - 135);
                gc.lineTo(x - 16, y - 135);
                gc.closePath();
                gc.fill();
                Draw.round(gc, x - 26, y - 138, 52, 36, 10, shade);
                if (night) {
                    gc.setFill(new RadialGradient(0, 0, x, y - 120, 10, false, CycleMethod.NO_CYCLE,
                            new Stop(0, Palette.alpha(Palette.YELLOW_JFX, 90 / 255.0)),
                            new Stop(1, Palette.alpha(Palette.YELLOW_JFX, 0))));
                    gc.fillOval(x - 110, y - 230, 220, 220);
                }
            }
            case WARDROBE -> {
                Color c = WOODS[item.variant % WOODS.length];
                Draw.shadow(gc, x, y + 2, 130, 14, 45);
                Draw.round(gc, x - 58, y - 188, 116, 188, 8, c);
                gc.setFill(Palette.darker(c, 0.15f));
                Draw.rectK(gc, x - 2, y - 188, 4, 188);
                Draw.round(gc, x - 46, y - 170, 40, 120, 4, Palette.lighter(c, 0.18f));
                Draw.round(gc, x + 6, y - 170, 40, 120, 4, Palette.lighter(c, 0.18f));
                Draw.circle(gc, x - 10, y - 110, 4, Palette.darker(c, 0.35f));
                Draw.circle(gc, x + 10, y - 110, 4, Palette.darker(c, 0.35f));
            }
            case BOWL -> {
                FoodType food = gs.bowlFood;
                Draw.shadow(gc, x, y + 2, 66, 10, 35);
                if (food != null) {
                    Draw.ellipse(gc, x, y - 14, 20, 7, Palette.jfx(food.bowlColor));
                    Draw.ellipse(gc, x - 4, y - 16, 10, 4, Palette.lighter(Palette.jfx(food.bowlColor), 0.3f));
                } else {
                    Draw.ellipse(gc, x, y - 15, 19, 6, Color.web("#9FC8E0"));
                    gc.setFill(Palette.alpha(Color.WHITE, 150 / 255.0));
                    gc.fillArc(x - 8, y - 18, 8, 4, 0, 180, ArcType.OPEN);
                }
                gc.setFill(Color.web("#9FC4E8"));
                gc.fillOval(x - 24, y - 20, 48, 20);
                gc.setFill(Palette.darker(Color.web("#9FC4E8"), 0.15f));
                gc.fillOval(x - 24, y - 20, 48, 8);
                Draw.ellipse(gc, x, y - 19, 21, 6, Color.web("#84A8D0"));
            }
            case FRIDGE -> {
                Draw.shadow(gc, x, y + 2, 105, 12, 45);
                Draw.round(gc, x - 45, y - 168, 90, 168, 10, Color.web("#BFE0F0"));
                gc.setFill(Palette.darker(Color.web("#BFE0F0"), 0.12f));
                Draw.rectK(gc, x - 45, y - 114, 90, 5);
                Draw.roundOutlined(gc, x + 26, y - 148, 7, 26, 3, Palette.darker(Color.web("#BFE0F0"), 0.3f), Palette.darker(Color.web("#BFE0F0"), 0.35f));
                Draw.roundOutlined(gc, x + 26, y - 102, 7, 60, 3, Palette.darker(Color.web("#BFE0F0"), 0.3f), Palette.darker(Color.web("#BFE0F0"), 0.35f));
                Draw.circle(gc, x - 18, y - 144, 5, Palette.PINK_JFX);
                Draw.circle(gc, x - 30, y - 90, 5, Palette.YELLOW_JFX);
                Draw.circle(gc, x - 12, y - 70, 5, Palette.GREEN_JFX);
            }
            case KTABLE -> {
                Color c = Color.web("#A9714C");
                Draw.shadow(gc, x, y + 2, 170, 14, 40);
                Draw.round(gc, x - 78, y - 86, 156, 12, 6, c);
                gc.setFill(Palette.darker(c, 0.2f));
                Draw.rectK(gc, x - 70, y - 74, 8, 70);
                Draw.rectK(gc, x + 62, y - 74, 8, 70);
                Draw.round(gc, x - 12, y - 100, 30, 18, 6, Palette.WHITE_SOFT_JFX);
                Draw.circle(gc, x - 4, y - 100, 5, Palette.YELLOW_DARK_JFX);
                Draw.circle(gc, x + 6, y - 101, 5, Palette.YELLOW_DARK_JFX);
            }
            case BATHTUB -> {
                Draw.shadow(gc, x, y + 2, 210, 14, 45);
                Draw.round(gc, x - 96, y - 78, 192, 74, 30, Color.web("#F4F8FC"));
                gc.setFill(Palette.darker(Color.web("#F4F8FC"), 0.08f));
                gc.fillRoundRect(x - 96, y - 26, 192, 22, 16, 16);
                Draw.round(gc, x - 84, y - 66, 168, 30, 14, Color.web("#BFD8E8"));
                gc.setFill(Palette.alpha(Color.web("#DFF0F8"), 220 / 255.0));
                for (int i = 0; i < 7; i++) {
                    float bx = x - 70 + i * 24, by = y - 62 + (i % 2) * 8;
                    Draw.circle(gc, bx, by, 6, Palette.alpha(Color.web("#E8F4FA"), 200 / 255.0));
                    Draw.circle(gc, bx + 10, by + 4, 4, Palette.alpha(Color.WHITE, 190 / 255.0));
                }
                gc.setStroke(Color.web("#B8C0CC"));
                gc.setLineWidth(5f);
                gc.beginPath();
                gc.moveTo(x + 70, y - 78);
                gc.quadraticCurveTo(x + 76, y - 104, x + 58, y - 102);
                gc.stroke();
                Draw.circle(gc, x + 58, y - 101, 3.4f, Color.web("#B8C0CC"));
                gc.setFill(Palette.WOOD_DARK_JFX);
                gc.beginPath();
                gc.moveTo(x - 70, y - 6);
                gc.lineTo(x - 62, y - 6);
                gc.lineTo(x - 66, y + 2);
                gc.lineTo(x - 74, y + 2);
                gc.closePath();
                gc.fill();
                gc.beginPath();
                gc.moveTo(x + 62, y - 6);
                gc.lineTo(x + 70, y - 6);
                gc.lineTo(x + 74, y + 2);
                gc.lineTo(x + 66, y + 2);
                gc.closePath();
                gc.fill();
            }
            case SINK -> {
                Draw.shadow(gc, x, y + 2, 100, 12, 40);
                Draw.round(gc, x - 40, y - 78, 80, 40, 14, Color.web("#F6F4F0"));
                Draw.ellipse(gc, x, y - 76, 30, 10, Color.web("#E3E8EA"));
                gc.setFill(Color.web("#EDEAE4"));
                Draw.rectK(gc, x - 6, y - 38, 12, 36);
                Draw.round(gc, x - 22, y - 4, 44, 8, 4, Color.web("#EDEAE4"));
                gc.setStroke(Color.web("#C8CCD4"));
                gc.setLineWidth(5f);
                gc.beginPath();
                gc.moveTo(x + 12, y - 78);
                gc.quadraticCurveTo(x + 16, y - 100, x, y - 98);
                gc.stroke();
            }
            case PLANT -> {
                Draw.shadow(gc, x, y + 2, 80, 12, 40);
                Draw.round(gc, x - 24, y - 42, 48, 40, 8, Color.web("#D98A5B"));
                Draw.round(gc, x - 26, y - 48, 52, 12, 5, Color.web("#E09A6B"));
                gc.setFill(Palette.GREEN_DARK_JFX);
                for (int i = 0; i < 5; i++) {
                    float ang = (float) (Math.PI * (0.25 + 0.125 * i));
                    float lx = x + (float) Math.cos(ang) * 30 * (i % 2 == 0 ? 1 : -1);
                    float ly = y - 60 - i * 8;
                    gc.fillOval(lx - 5, ly - 16, 10, 26);
                    gc.fillOval(x - 7 + (i - 2) * 9, ly - 20, 14, 24);
                }
                Draw.circle(gc, x, y - 96, 12, Palette.GREEN_JFX);
                Draw.circle(gc, x - 14, y - 84, 9, Palette.GREEN_JFX);
                Draw.circle(gc, x + 14, y - 84, 9, Palette.GREEN_JFX);
            }
            case AQUARIUM -> {
                Draw.shadow(gc, x, y + 2, 120, 14, 45);
                Draw.round(gc, x - 52, y - 26, 104, 26, 5, Palette.WOOD_JFX);
                Draw.round(gc, x - 55, y - 100, 110, 76, 10, Color.web("#B8D8E8"));
                gc.setFill(Palette.alpha(Color.web("#8FC8E8"), 190 / 255.0));
                gc.fillRoundRect(x - 49, y - 88, 98, 52, 8, 8);
                Color[] fishColors = { Palette.YELLOW_DARK_JFX, Palette.PINK_DARK_JFX, Palette.BLUE_DARK_JFX };
                for (int i = 0; i < 3; i++) {
                    float fx = x - 30 + (float) Math.sin(t * (1 + i * 0.3) + i * 2) * 26;
                    float fy = y - 72 + i * 10 + (float) Math.cos(t * 2 + i) * 4;
                    Draw.ellipse(gc, fx, fy, 6, 3.5f, fishColors[i]);
                    gc.setFill(Palette.darker(fishColors[i], 0.2f));
                    gc.beginPath();
                    gc.moveTo(fx + 5, fy);
                    gc.lineTo(fx + 10, fy - 3.5f);
                    gc.lineTo(fx + 10, fy + 3.5f);
                    gc.closePath();
                    gc.fill();
                }
                for (int i = 0; i < 4; i++) {
                    float by2 = y - 60 - ((t * 22 + i * 20) % 40);
                    Draw.circle(gc, x + 34, by2, 2, Palette.alpha(Color.WHITE, 160 / 255.0));
                }
                gc.setStroke(Palette.GREEN_DARK_JFX);
                gc.setLineWidth(3f);
                for (int i = 0; i < 3; i++) {
                    float ax = x - 38 + i * 12;
                    float sway = (float) Math.sin(t * 1.6 + i) * 5;
                    gc.beginPath();
                    gc.moveTo(ax, y - 36);
                    gc.quadraticCurveTo(ax + sway, y - 60, ax + sway * 1.6f, y - 82);
                    gc.stroke();
                }
            }
            case STOVE -> {
                Draw.shadow(gc, x, y + 2, 130, 14, 45);
                Draw.round(gc, x - 58, y - 108, 116, 106, 8, Color.web("#F3E6D0"));
                gc.setFill(Palette.darker(Color.web("#F3E6D0"), 0.12f));
                Draw.rectK(gc, x - 58, y - 78, 116, 4);
                Draw.round(gc, x - 50, y - 104, 100, 20, 5, Color.web("#5A5A64"));
                for (int i = 0; i < 4; i++)
                    Draw.circle(gc, x - 34 + (i % 2) * 44, y - 94 + (i / 2) * 14, 7, Color.web("#3A3A44"));
                Draw.roundOutlined(gc, x - 40, y - 62, 80, 48, 6, Color.web("#4A4A54"), Color.web("#3A3A44"));
                Draw.roundOutlined(gc, x - 32, y - 54, 64, 34, 5, Color.web("#2E2E36"), Color.web("#3A3A44"));
                Draw.round(gc, x - 44, y - 26, 88, 8, 4, Palette.SAGE_JFX);
                Draw.round(gc, x + 24, y - 130, 26, 18, 6, Palette.TERRA_JFX);
                gc.setStroke(Palette.TERRA_JFX);
                gc.setLineWidth(3f);
                gc.strokeArc(x + 34, y - 148, 14, 14, 0, 180, ArcType.OPEN);
                Draw.circle(gc, x + 24, y - 134, 4, Palette.darker(Palette.TERRA_JFX, 0.2f));
            }
            case CHAIR -> {
                Draw.shadow(gc, x, y + 2, 60, 10, 30);
                Color c = Color.web("#B98A5A");
                Draw.round(gc, x - 20, y - 44, 40, 12, 4, c);
                Draw.round(gc, x - 16, y - 86, 8, 44, 3, c);
                Draw.round(gc, x + 8, y - 86, 8, 44, 3, c);
                Draw.round(gc, x - 16, y - 80, 32, 9, 4, Palette.SAGE_JFX);
                gc.setFill(Palette.darker(c, 0.15f));
                Draw.rectK(gc, x - 18, y - 34, 7, 34);
                Draw.rectK(gc, x + 11, y - 34, 7, 34);
            }
            case TOILET -> {
                Draw.shadow(gc, x, y + 2, 90, 12, 40);
                Draw.round(gc, x - 22, y - 100, 44, 52, 6, Color.web("#F6F4F0"));
                Draw.roundOutlined(gc, x - 15, y - 96, 30, 16, 4, Color.web("#E8E4DC"), Color.web("#C8C4BC"));
                Draw.ellipse(gc, x, y - 30, 26, 30, Color.web("#F6F4F0"));
                Draw.ellipse(gc, x, y - 32, 20, 22, Color.web("#FFFFFF"));
                Draw.round(gc, x - 24, y - 10, 48, 10, 5, Color.web("#E8E4DC"));
            }
            case WASHER -> {
                Draw.shadow(gc, x, y + 2, 110, 14, 45);
                Draw.round(gc, x - 48, y - 108, 96, 106, 8, Color.web("#F6F4F0"));
                gc.setFill(Palette.darker(Color.web("#F6F4F0"), 0.1f));
                Draw.rectK(gc, x - 48, y - 82, 96, 4);
                Draw.roundOutlined(gc, x - 30, y - 70, 60, 60, 20, Color.web("#DCE9F0"), Color.web("#B8C8D0"));
                Draw.roundOutlined(gc, x - 20, y - 60, 40, 40, 16, Color.web("#B8D3DE"), Color.web("#98AEC0"));
                Draw.circle(gc, x - 30, y - 94, 5, Palette.SAGE_JFX);
                Draw.rectK(gc, x + 8, y - 96, 26, 10);
            }
            case BASKET -> {
                Draw.shadow(gc, x, y + 2, 80, 12, 35);
                Draw.round(gc, x - 30, y - 46, 60, 46, 10, Color.web("#C8996A"));
                gc.setFill(Palette.darker(Color.web("#C8996A"), 0.15f));
                for (int i = 0; i < 3; i++) Draw.lineK(gc, x - 28, y - 36 + i * 12, x + 28, y - 36 + i * 12);
                gc.setStroke(Color.web("#C8996A"));
                gc.setLineWidth(3f);
                gc.strokeArc(x - 18, y - 58, 36, 26, 0, 180, ArcType.OPEN);
                Draw.round(gc, x - 22, y - 56, 18, 14, 3, Palette.PINK_JFX);
                Draw.round(gc, x - 2, y - 58, 18, 16, 3, Palette.SKYB_JFX);
                Draw.round(gc, x + 2, y - 60, 16, 12, 3, Palette.MILKY_JFX);
            }
            case TOY_BALL -> {
                Draw.shadow(gc, x, y + 2, 44, 8, 30);
                Draw.circle(gc, x, y - 16, 15, Palette.PINK_JFX);
                gc.setFill(Palette.WHITE_SOFT_JFX);
                gc.fillArc(x - 15, y - 31, 30, 30, -60, 60, ArcType.ROUND);
                Draw.circle(gc, x, y - 16, 15, Palette.alpha(Palette.darker(Palette.PINK_JFX, 0.25f), 60 / 255.0));
                gc.setStroke(Palette.alpha(Palette.darker(Palette.PINK_JFX, 0.25f), 90 / 255.0));
                gc.setLineWidth(2f);
                gc.strokeOval(x - 15, y - 31, 30, 30);
            }
            case TOY_MOUSE -> {
                Draw.shadow(gc, x, y + 2, 48, 7, 26);
                Draw.ellipse(gc, x, y - 10, 18, 10, Color.web("#C8C8D2"));
                gc.setFill(Color.web("#C8C8D2"));
                gc.fillOval(x - 26, y - 10, 20, 7);
                Draw.circle(gc, x + 12, y - 18, 6, Color.web("#C8C8D2"));
                Draw.circle(gc, x + 12, y - 18, 3, Palette.PINK_JFX);
                gc.setStroke(Color.web("#C8C8D2"));
                gc.setLineWidth(1.6f);
                gc.beginPath();
                gc.moveTo(x - 30, y - 8);
                gc.quadraticCurveTo(x - 40, y - 14 + (float) Math.sin(t * 3) * 4, x - 44, y - 6);
                gc.stroke();
            }
            case TOY_WAND -> {
                gc.setStroke(Palette.WOOD_JFX);
                gc.setLineWidth(5f);
                gc.beginPath();
                gc.moveTo(x - 26, y - 2);
                gc.lineTo(x + 16, y - 46);
                gc.stroke();
                gc.setStroke(Color.web("#E8A8B8"));
                gc.setLineWidth(2f);
                for (int i = 0; i < 4; i++) {
                    float fa = (float) (Math.sin(t * 3 + i) * 6);
                    gc.fillOval(x + 14 + i * 4 - 3 + fa, y - 46 - i * 4, 7, 12);
                }
            }
            case TOY_TUNNEL -> {
                Draw.shadow(gc, x, y + 2, 140, 12, 35);
                gc.setFill(Color.web("#B5A8D8"));
                gc.fillOval(x - 62, y - 48, 124, 48);
                gc.setFill(Color.web("#6A5A8A"));
                gc.fillOval(x - 40, y - 44, 80, 34);
                gc.setStroke(Palette.alpha(Color.web("#8A7AB8"), 180 / 255.0));
                gc.setLineWidth(3f);
                for (int i = 1; i < 4; i++)
                    gc.strokeOval(x - 62 + i * 12, y - 48 + i * 2, 124 - i * 24, 48 - i * 4);
            }
            case TOY_LASER -> {
                Draw.shadow(gc, x, y + 2, 40, 7, 25);
                Draw.round(gc, x - 14, y - 18, 28, 16, 6, Color.web("#5A5A6A"));
                Draw.circle(gc, x + 12, y - 10, 4, Palette.PINK_DARK_JFX);
            }
            default -> {}
        }
    }

    private static void drawSofa(GraphicsContext gc, PlacedItem item) {
        float x = item.x, y = item.y;
        Color c = SOFTS[item.variant % 3];
        Draw.shadow(gc, x, y + 2, 235, 20, 50);
        Draw.round(gc, x - 108, y - 88, 216, 70, 20, Palette.darker(c, 0.08f));
        Draw.round(gc, x - 108, y - 42, 216, 44, 16, c);
        gc.setFill(Palette.lighter(c, 0.2f));
        Draw.rectK(gc, x - 100, y - 38, 96, 16);
        Draw.rectK(gc, x + 6, y - 38, 96, 16);
        Draw.round(gc, x - 96, y - 68, 62, 40, 12, Palette.lighter(c, 0.3f));
        Draw.round(gc, x + 36, y - 68, 62, 40, 12, Palette.lighter(c, 0.3f));
        Draw.round(gc, x - 80, y - 74, 44, 34, 10, Palette.TERRA_JFX);
        gc.setFill(Palette.alpha(Palette.MILKY_JFX, 230 / 255.0));
        gc.fillRect(x - 70, y - 70, 22, 6);
        Draw.round(gc, x + 28, y - 74, 44, 34, 10, Palette.MILKY_JFX);
        gc.setFill(Palette.alpha(Palette.PINE_JFX, 180 / 255.0));
        gc.fillRect(x + 40, y - 70, 22, 6);
        Draw.round(gc, x - 122, y - 74, 34, 76, 14, c);
        Draw.round(gc, x + 88, y - 74, 34, 76, 14, c);
        gc.setFill(Palette.WOOD_DARK_JFX);
        Draw.rectK(gc, x - 104, y - 2, 8, 4);
        Draw.rectK(gc, x + 96, y - 2, 8, 4);
    }

    private static void drawBed(GraphicsContext gc, PlacedItem item) {
        float x = item.x, y = item.y;
        Color blanket = new Color[]{ Color.web("#A85751"), Color.web("#EFE3C8"), Palette.SAGE_JFX }[item.variant % 3];
        Draw.shadow(gc, x, y + 2, 245, 20, 50);
        Draw.round(gc, x - 112, y - 120, 24, 118, 10, Palette.WOOD_JFX);
        Draw.round(gc, x - 104, y - 52, 210, 52, 12, Palette.WHITE_SOFT_JFX);
        Draw.round(gc, x - 60, y - 56, 166, 50, 10, blanket);
        gc.setFill(Palette.alpha(Palette.PINE_JFX, 220 / 255.0));
        gc.fillRect(x - 60, y - 18, 166, 8);
        gc.setFill(Palette.alpha(Palette.lighter(blanket, 0.3f), 180 / 255.0));
        for (int i = 0; i < 4; i++) Draw.rectK(gc, x - 50 + i * 40, y - 50, 6, 36);
        Draw.round(gc, x - 92, y - 66, 54, 30, 10, Color.web("#FFEFE0"));
        gc.setFill(Palette.alpha(Color.web("#6A5060"), 90 / 255.0));
        gc.fillRect(x - 100, y - 14, 202, 12);
        gc.setFill(Palette.WOOD_DARK_JFX);
        Draw.rectK(gc, x + 90, y - 4, 10, 6);
    }

    private static void drawTree(GraphicsContext gc, PlacedItem item, float t) {
        float x = item.x, y = item.y;
        Draw.shadow(gc, x, y + 2, 150, 18, 45);
        Draw.ellipse(gc, x, y - 8, 84, 18, Palette.BORDO_JFX);
        Draw.ellipse(gc, x, y - 8, 70, 14, Color.web("#F4F8FC"));
        gc.setFill(Palette.BORDO_JFX);
        for (int i = 0; i < 6; i++) {
            float a = i * (float) Math.PI / 3;
            Draw.ellipse(gc, x + (float) Math.cos(a) * 56, y - 8 + (float) Math.sin(a) * 9, 12, 4, Palette.TERRA_JFX);
        }
        Draw.round(gc, x - 10, y - 30, 20, 26, 4, Palette.WOOD_DARK_JFX);
        for (int i = 0; i < 3; i++) {
            float w = 112 - i * 26, yy = y - 26 - i * 42;
            gc.setFill(Palette.PINE_JFX);
            gc.beginPath();
            gc.moveTo(x - w / 2, yy);
            gc.quadraticCurveTo(x, yy - 14, x + w / 2, yy);
            gc.lineTo(x, yy - 58);
            gc.closePath();
            gc.fill();
            gc.setFill(Color.web("#31503A"));
            gc.beginPath();
            gc.moveTo(x + w / 2, yy);
            gc.quadraticCurveTo(x, yy - 14, x, yy);
            gc.lineTo(x, yy - 58);
            gc.closePath();
            gc.fill();
        }
        Color[] balls = { Palette.BORDO_JFX, Palette.YELLOW_DARK_JFX, Palette.BORDO_JFX, Palette.SKYB_JFX, Palette.YELLOW_DARK_JFX };
        for (int i = 0; i < 8; i++) {
            float bx = x - 34 + (i * 53 % 68);
            float by = y - 44 - (i * 37 % 88);
            Color c = balls[i % balls.length];
            Draw.circle(gc, bx, by, 6, c);
            Draw.circle(gc, bx - 1.8f, by - 1.8f, 2, Palette.alpha(Color.WHITE, 200 / 255.0));
        }
        for (int i = 0; i < 4; i++) {
            float bx = x - 26 + (i * 47 % 52);
            float by = y - 60 - (i * 41 % 70);
            gc.setFill(Palette.BORDO_JFX);
            gc.beginPath();
            gc.moveTo(bx, by);
            gc.lineTo(bx - 7, by - 5);
            gc.lineTo(bx - 6, by + 4);
            gc.closePath();
            gc.fill();
            gc.beginPath();
            gc.moveTo(bx, by);
            gc.lineTo(bx + 7, by - 5);
            gc.lineTo(bx + 6, by + 4);
            gc.closePath();
            gc.fill();
        }
        long now = System.currentTimeMillis() / 450;
        for (int i = 0; i < 10; i++) {
            float lx = x - 36 + (i * 73 % 72);
            float ly = y - 40 - (i * 53 % 92);
            float blink = 0.5f + 0.5f * (float) Math.sin(now * 1.1 + i * 1.4);
            Draw.circle(gc, lx, ly, 3.2f, Palette.alpha(Color.web("#FAD35A"), Math.round(240 * blink) / 255.0));
        }
        gc.setFill(new RadialGradient(0, 0, x, y - 178, 6, false, CycleMethod.NO_CYCLE,
                new Stop(0, Palette.alpha(Palette.YELLOW_JFX, 120 / 255.0)),
                new Stop(1, Palette.alpha(Palette.YELLOW_JFX, 0))));
        gc.fillOval(x - 40, y - 218, 80, 80);
        Draw.star(gc, x, y - 182, 15, Palette.YELLOW_DARK_JFX);
        Draw.star(gc, x, y - 182, 9, Palette.lighter(Palette.YELLOW_JFX, 0.5f));
        Draw.round(gc, x - 58, y - 24, 30, 24, 3, Color.web("#4A7AB8"));
        gc.setFill(Palette.YELLOW_JFX);
        gc.fillRect(x - 45, y - 24, 5, 24);
        gc.fillRect(x - 58, y - 15, 30, 5);
        Draw.round(gc, x + 26, y - 20, 26, 20, 3, Palette.BORDO_JFX);
        gc.setFill(Palette.YELLOW_JFX);
        gc.fillRect(x + 36, y - 20, 5, 20);
        gc.fillRect(x + 26, y - 12, 26, 5);
        Draw.round(gc, x + 52, y - 16, 20, 16, 3, Color.web("#5E9A5E"));
        gc.setFill(Palette.PINK_JFX);
        gc.fillRect(x + 60, y - 16, 4, 16);
        gc.fillRect(x + 52, y - 10, 20, 4);
    }
}