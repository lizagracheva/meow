package catgame.gfx;

import catgame.core.GameConfig;
import catgame.core.GameTime;
import catgame.world.Apartment;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;

public final class RoomRenderer {
    private RoomRenderer() {}

    public static void draw(GraphicsContext gc, Apartment.Room room, GameTime time, boolean ny) {
        var b = room.bounds();
        int floorY = b.y + GameConfig.FLOOR_TOP;
        Color wall = switch (room) {
            case LIVING -> Palette.WALL_LIVING_JFX;
            case BEDROOM -> Palette.WALL_BEDROOM_JFX;
            case KITCHEN -> Palette.WALL_KITCHEN_JFX;
            case BATH -> Palette.WALL_BATH_JFX;
        };
        Color floor = switch (room) {
            case LIVING -> Palette.FLOOR_LIVING_JFX;
            case BEDROOM -> Palette.FLOOR_BEDROOM_JFX;
            case KITCHEN -> Palette.FLOOR_KITCHEN_JFX;
            case BATH -> Palette.FLOOR_BATH_JFX;
        };
        gc.setFill(Palette.lighter(wall, 0.18f));
        gc.fillRect(b.x, b.y, b.width, 70);
        gc.setFill(wall);
        gc.fillRect(b.x, b.y + 70, b.width, floorY - b.y - 70 - 58);
        gc.setFill(Palette.alpha(Palette.darker(wall, 0.05f), 90 / 255.0));
        for (int x = b.x + 22; x < b.x + b.width; x += 46) Draw.rectK(gc, x, b.y + 70, 5, floorY - b.y - 128);
        if (room == Apartment.Room.LIVING) {
            gc.setStroke(Palette.alpha(Palette.darker(wall, 0.07f), 110 / 255.0));
            gc.setLineWidth(1.6f);
            int bh2 = 24;
            for (int row = 0, y = b.y + 8; y < floorY - 62; row++, y += bh2) {
                Draw.lineK(gc, b.x, y, b.x + b.width, y);
                int off = (row % 2) * 34;
                for (int x = b.x + off; x < b.x + b.width; x += 68) Draw.lineK(gc, x, y, x, y + bh2);
            }
        }
        Color panelC = Palette.darker(wall, 0.10f);
        gc.setFill(panelC);
        gc.fillRect(b.x, floorY - 58, b.width, 58);
        gc.setFill(Palette.lighter(panelC, 0.25f));
        gc.fillRect(b.x, floorY - 58, b.width, 5);
        gc.setFill(Palette.alpha(Palette.darker(panelC, 0.15f), 120 / 255.0));
        gc.fillRect(b.x, floorY - 22, b.width, 3);
        gc.setFill(Palette.darker(wall, 0.14f));
        gc.fillRect(b.x, floorY - 14, b.width, 14);
        gc.setFill(Palette.lighter(wall, 0.2f));
        gc.fillRect(b.x, floorY - 17, b.width, 4);
        gc.setFill(floor);
        gc.fillRect(b.x, floorY + 3, b.width, b.y + b.height - floorY);
        if (room == Apartment.Room.KITCHEN) {
            gc.setStroke(Palette.darker(floor, 0.06f));
            gc.setLineWidth(2f);
            for (int y = floorY + 3; y < b.y + b.height; y += 34) Draw.lineK(gc, b.x, y, b.x + b.width, y);
            gc.setLineWidth(1.6f);
            for (int row = 0, y = floorY + 20; y < b.y + b.height; row++, y += 34) {
                int off = (row % 2) * 90 + 60;
                for (int x = b.x + off; x < b.x + b.width; x += 180) Draw.lineK(gc, x, y - 17, x, y);
            }
            int faY = floorY - 128, faH = 70;
            gc.setFill(Color.web("#DCE4CF"));
            gc.fillRect(b.x + 150, faY, 400, faH);
            gc.setStroke(Palette.alpha(Palette.SAGE_JFX, 130 / 255.0));
            gc.setLineWidth(1.6f);
            for (int x = b.x + 150; x <= b.x + 550; x += 40) Draw.lineK(gc, x, faY, x, faY + faH);
            for (int y = faY; y <= faY + faH; y += 35) Draw.lineK(gc, b.x + 150, y, b.x + 550, y);
            gc.setStroke(Palette.alpha(Palette.SAGE_JFX, 200 / 255.0));
            gc.setLineWidth(3f);
            gc.strokeRect(b.x + 150, faY, 400, faH);
        } else if (room == Apartment.Room.BATH) {
            int tile = 64;
            gc.setStroke(Palette.darker(floor, 0.09f));
            gc.setLineWidth(2f);
            for (int x = b.x; x < b.x + b.width; x += tile) Draw.lineK(gc, x, floorY + 3, x, b.y + b.height);
            for (int y = floorY + 3; y < b.y + b.height; y += tile) Draw.lineK(gc, b.x, y, b.x + b.width, y);
            gc.setFill(Palette.alpha(Color.WHITE, 110 / 255.0));
            for (int i = 0; i < 9; i++) {
                int tx = b.x + 60 + (i * 151) % (b.width - 100);
                int ty = floorY + 30 + (i * 97) % (b.y + b.height - floorY - 50);
                gc.fillRect(tx, ty, tile - 8, tile - 8);
            }
            gc.setFill(Palette.alpha(Palette.SAGE_JFX, 90 / 255.0));
            for (int i = 0; i < 7; i++) {
                int tx = b.x + 40 + (i * 173) % (b.width - 80);
                int ty = floorY + 40 + (i * 89) % (b.y + b.height - floorY - 60);
                Draw.round(gc, tx, ty, 44, 44, 8, Palette.alpha(Palette.SAGE_JFX, 70 / 255.0));
            }
        } else {
            gc.setStroke(Palette.darker(floor, 0.06f));
            gc.setLineWidth(2f);
            for (int y = floorY + 3; y < b.y + b.height; y += 34) Draw.lineK(gc, b.x, y, b.x + b.width, y);
            gc.setLineWidth(1.6f);
            for (int row = 0, y = floorY + 20; y < b.y + b.height; row++, y += 34) {
                int off = (row % 2) * 90 + 60;
                for (int x = b.x + off; x < b.x + b.width; x += 180) Draw.lineK(gc, x, y - 17, x, y);
                if (row % 3 == 1) {
                    int dx = b.x + 40 + (row * 173) % (b.width - 200);
                    gc.setFill(Palette.alpha(Palette.darker(floor, 0.08f), 110 / 255.0));
                    gc.fillRect(dx, y - 34, 90, 34);
                    gc.setStroke(Palette.darker(floor, 0.06f));
                }
            }
        }
        Draw.vGradient(gc, b.x, b.y, b.width, 60, Palette.alpha(Palette.darker(wall, 0.18f), 70 / 255.0),
                Palette.alpha(wall, 0));
        drawWallDecor(gc, room, time, ny, b.x, b.y, floorY);
    }

    private static void drawWallDecor(GraphicsContext gc, Apartment.Room room, GameTime time, boolean ny,
                                      int rx, int ry, int floorY) {
        if (ny && room != Apartment.Room.BATH)
            drawNYGarland(gc, rx + 24, ry + 14, room.bounds().width - 48);
        switch (room) {
            case LIVING -> {
                Draw.round(gc, 60, 106, 44, 52, 6, Palette.WOOD_JFX);
                Draw.round(gc, 66, 112, 32, 36, 4, Color.web("#FFE9D6"));
                Draw.circle(gc, 82, 126, 8, Palette.PINK_DARK_JFX);
                Draw.ellipse(gc, 82, 138, 10, 5, Palette.PINK_DARK_JFX);
                if (ny) drawWreath(gc, 680, 60);
            }
            case BEDROOM -> {
                wallClock(gc, 848, 80, time);
                Draw.round(gc, 900, 49, 46, 62, 20, Palette.WOOD_JFX);
                Draw.round(gc, 906, 55, 34, 50, 16, Color.web("#D8E8F2"));
                Draw.lineK(gc, 912, 59, 930, 99);
            }
            case KITCHEN -> {
                Draw.round(gc, 569, 556, 92, 10, 4, Palette.WOOD_JFX);
                Draw.round(gc, 580, 532, 18, 24, 4, Color.web("#E8C48F"));
                Draw.round(gc, 604, 538, 16, 18, 4, Color.web("#F2B8C0"));
                Draw.round(gc, 626, 534, 18, 22, 4, Color.web("#B5E2B0"));
                int faX = rx + 150, faW = 400;
                int cabY = floorY - 58, cabH = 58;
                gc.setFill(Color.web("#D8BE9B"));
                gc.fillRect(faX, cabY, faW, 8);
                Draw.round(gc, faX, cabY + 8, faW, cabH - 10, 3, Palette.MILKY_JFX);
                gc.setStroke(Palette.alpha(Palette.WOOD_JFX, 200 / 255.0));
                int doors = 4;
                for (int i = 1; i < doors; i++)
                    Draw.lineK(gc, faX + faW * i / doors, cabY + 10, faX + faW * i / doors, cabY + cabH - 4);
                gc.setLineWidth(2f);
                gc.strokeRect(faX, cabY + 8, faW, cabH - 10);
                gc.setFill(Palette.WOOD_DARK_JFX);
                for (int i = 0; i < doors; i++)
                    Draw.circle(gc, faX + faW * i / doors + faW / doors / 2, cabY + 22, 2.6f, Palette.WOOD_DARK_JFX);
                int sinkX = faX + faW / 2;
                gc.setFill(Color.web("#8F9BA6"));
                gc.fillRoundRect(sinkX - 30, cabY + 4, 60, 12, 5, 5);
                gc.setFill(Color.web("#B9C4CE"));
                gc.fillRoundRect(sinkX - 26, cabY + 6, 52, 8, 4, 4);
                gc.setStroke(Color.web("#B0B8C0"));
                gc.setLineWidth(4f);
                gc.beginPath();
                gc.moveTo(sinkX + 22, cabY - 12);
                gc.quadraticCurveTo(sinkX + 26, cabY + 4, sinkX + 8, cabY + 4);
                gc.stroke();
            }
            case BATH -> {
                Draw.ellipse(gc, 1250, 552, 26, 34, Palette.WOOD_JFX);
                Draw.ellipse(gc, 1250, 552, 21, 29, Color.web("#D8E8F2"));
                Draw.lineK(gc, 1242, 534, 1260, 570);
                Draw.round(gc, 1212, 508, 78, 9, 4, Palette.WHITE_SOFT_JFX);
                gc.setFill(Palette.darker(Palette.WHITE_SOFT_JFX, 0.12f));
                Draw.rectK(gc, 1212, 514, 78, 4);
                Draw.round(gc, 1222, 494, 14, 15, 3, Palette.SAGE_JFX);
                Draw.round(gc, 1242, 496, 12, 13, 3, Palette.SKYB_JFX);
                Draw.round(gc, 1264, 494, 16, 10, 4, Palette.PINK_JFX);
                Draw.round(gc, 1268, 494, 8, 15, 3, Palette.MILKY_JFX);
                Draw.ellipse(gc, 1272, 486, 2.6f, 4.4f, Color.web("#F5A03A"));
            }
        }
    }

    public static void drawNYGarland(GraphicsContext gc, float x, float y, float w) {
        long now = System.currentTimeMillis() / 500;
        gc.setStroke(Color.web("#6A8A5A"));
        gc.setLineWidth(2.6f);
        gc.setLineCap(StrokeLineCap.ROUND);
        gc.setLineJoin(StrokeLineJoin.ROUND);
        gc.beginPath();
        gc.moveTo(x, y);
        gc.quadraticCurveTo(x + w * 0.25f, y + 26, x + w * 0.5f, y + 8);
        gc.quadraticCurveTo(x + w * 0.75f, y + 26, x + w, y);
        gc.stroke();
        int n = Math.max(6, Math.round(w / 90f));
        Color[] ballColors = { Palette.BORDO_JFX, Palette.YELLOW_DARK_JFX, Color.web("#4A7AB8") };
        for (int i = 0; i <= n; i++) {
            float k = i / (float) n;
            float px = x + w * k;
            float py = y + (float) Math.sin(k * Math.PI * 2) * 8 + 14 + 10 * (1 - Math.abs(k - 0.5f) * 2);
            int kind = i % 4;
            if (kind == 0) {
                candyCane(gc, px, py, 1f);
            } else if (kind == 1) {
                Color c = ballColors[i % ballColors.length];
                Draw.lineK(gc, px, py - 10, px, py);
                Draw.circle(gc, px, py + 5, 7, c);
                Draw.circle(gc, px - 2, py + 3, 2.4f, Palette.alpha(Color.WHITE, 190 / 255.0));
                gc.setFill(Palette.darker(c, 0.3f));
                gc.fillRect(px - 2.5f, py - 3, 5, 4);
            } else if (kind == 2) {
                gc.setFill(Palette.BORDO_JFX);
                gc.beginPath();
                gc.moveTo(px - 6, py - 4);
                gc.lineTo(px + 6, py - 4);
                gc.lineTo(px + 6, py + 10);
                gc.quadraticCurveTo(px + 6, py + 16, px, py + 16);
                gc.quadraticCurveTo(px - 8, py + 16, px - 8, py + 8);
                gc.closePath();
                gc.fill();
                gc.setFill(Color.web("#F4F8FC"));
                gc.fillRect(px - 7, py - 6, 14, 5);
            } else {
                gc.setFill(Palette.BORDO_JFX);
                gc.beginPath();
                gc.moveTo(px, py);
                gc.lineTo(px - 9, py - 6);
                gc.lineTo(px - 8, py + 5);
                gc.closePath();
                gc.fill();
                gc.beginPath();
                gc.moveTo(px, py);
                gc.lineTo(px + 9, py - 6);
                gc.lineTo(px + 8, py + 5);
                gc.closePath();
                gc.fill();
                Draw.circle(gc, px, py, 3, Color.web("#6E2B30"));
            }
        }
        for (int i = 0; i <= n * 2; i++) {
            float k = i / (float) (n * 2);
            float px = x + w * k;
            float py = y + (float) Math.sin(k * Math.PI * 2) * 8 + 8 + 10 * (1 - Math.abs(k - 0.5f) * 2);
            if (i % 2 == 0) continue;
            float blink = 0.55f + 0.45f * (float) Math.sin(now * 0.9 + i * 1.1);
            Draw.circle(gc, px, py + 4, 3, Palette.alpha(Palette.YELLOW_JFX, Math.round(230 * blink) / 255.0));
        }
    }

    private static void candyCane(GraphicsContext gc, float x, float y, float s) {
        gc.setStroke(Color.web("#F4F8FC"));
        gc.setLineWidth(5f * s);
        gc.setLineCap(StrokeLineCap.ROUND);
        gc.setLineJoin(StrokeLineJoin.ROUND);
        gc.beginPath();
        gc.moveTo(x, y + 14 * s);
        gc.lineTo(x, y);
        gc.quadraticCurveTo(x, y - 9 * s, x + 9 * s, y - 9 * s);
        gc.quadraticCurveTo(x + 16 * s, y - 9 * s, x + 16 * s, y - 2 * s);
        gc.stroke();
        gc.setStroke(Palette.BORDO_JFX);
        gc.setLineCap(StrokeLineCap.BUTT);
        Draw.lineK(gc, x - 2.5f * s, y + 4 * s, x + 2.5f * s, y + 6 * s);
        Draw.lineK(gc, x - 2.5f * s, y + 9 * s, x + 2.5f * s, y + 11 * s);
        Draw.lineK(gc, x + 1.5f * s, y - 2 * s, x + 4.5f * s, y - 6.5f * s);
        Draw.lineK(gc, x + 9.5f * s, y - 11.5f * s, x + 13.5f * s, y - 8.5f * s);
    }

    private static void drawWreath(GraphicsContext gc, float cx, float cy) {
        gc.setStroke(Palette.PINE_JFX);
        gc.setLineWidth(9f);
        gc.strokeOval(cx - 20, cy - 20, 40, 40);
        gc.setStroke(Palette.darker(Palette.PINE_JFX, 0.2f));
        gc.setLineWidth(4f);
        gc.strokeOval(cx - 20, cy - 20, 40, 40);
        for (int i = 0; i < 6; i++) {
            double a = i * Math.PI / 3 + 0.4;
            Draw.circle(gc, cx + (float) Math.cos(a) * 18, cy + (float) Math.sin(a) * 18, 3.4f, Palette.BORDO_JFX);
        }
        gc.setFill(Palette.BORDO_JFX);
        gc.beginPath();
        gc.moveTo(cx, cy + 22);
        gc.lineTo(cx - 9, cy + 30);
        gc.lineTo(cx - 7, cy + 38);
        gc.closePath();
        gc.fill();
        gc.beginPath();
        gc.moveTo(cx, cy + 22);
        gc.lineTo(cx + 9, cy + 30);
        gc.lineTo(cx + 7, cy + 38);
        gc.closePath();
        gc.fill();
    }

    private static void wallClock(GraphicsContext gc, float cx, float cy, GameTime time) {
        Draw.circle(gc, cx, cy, 22, Palette.WHITE_SOFT_JFX);
        gc.setStroke(Palette.WOOD_JFX);
        gc.setLineWidth(3f);
        gc.strokeOval(cx - 22, cy - 22, 44, 44);
        gc.setStroke(Palette.TEXT_JFX);
        for (int i = 0; i < 12; i++) {
            double a = i * Math.PI / 6;
            float x1 = cx + (float) Math.cos(a) * 17, y1 = cy + (float) Math.sin(a) * 17;
            float x2 = cx + (float) Math.cos(a) * 20, y2 = cy + (float) Math.sin(a) * 20;
            Draw.lineK(gc, x1, y1, x2, y2);
        }
        float h = time.hour();
        double ha = (h % 12) / 12 * Math.PI * 2 - Math.PI / 2;
        double ma = (h * 60 % 60) / 60 * Math.PI * 2 - Math.PI / 2;
        gc.setStroke(Palette.WOOD_JFX);
        gc.setLineWidth(3f);
        Draw.lineK(gc, cx, cy, cx + (float) Math.cos(ha) * 9, cy + (float) Math.sin(ha) * 9);
        gc.setLineWidth(2f);
        Draw.lineK(gc, cx, cy, cx + (float) Math.cos(ma) * 14, cy + (float) Math.sin(ma) * 14);
        Draw.circle(gc, cx, cy, 2.5f, Palette.PINK_DARK_JFX);
    }

    public static void drawDividers(GraphicsContext gc) {
        int W = GameConfig.WORLD_W, H = GameConfig.WORLD_H;
        gc.setFill(Color.web("#B08A6E"));
        gc.fillRect(GameConfig.ROOM_W - 9, 0, 18, H);
        gc.fillRect(0, GameConfig.ROOM_H - 9, W, 18);
        gc.setFill(Color.web("#FFF6EA"));
        gc.fillRect(GameConfig.ROOM_W - 6, 120, 12, 160);
        gc.fillRect(GameConfig.ROOM_W - 6, 740, 12, 160);
        gc.fillRect(560, GameConfig.ROOM_H - 6, 170, 12);
        gc.fillRect(900, GameConfig.ROOM_H - 6, 170, 12);
        gc.setFill(Palette.alpha(Palette.WOOD_JFX, 220 / 255.0));
        int[][] frames = {
                {GameConfig.ROOM_W - 10, 116, 20, 6},
                {GameConfig.ROOM_W - 10, 284, 20, 6},
                {GameConfig.ROOM_W - 10, 736, 20, 6},
                {GameConfig.ROOM_W - 10, 904, 20, 6},
        };
        for (int[] f : frames) gc.fillRect(f[0], f[1], f[2], f[3]);
        gc.fillRect(900, GameConfig.ROOM_H - 10, 6, 14);
        gc.fillRect(1064, GameConfig.ROOM_H - 10, 6, 14);
        gc.fillRect(560, GameConfig.ROOM_H - 10, 6, 14);
        gc.fillRect(724, GameConfig.ROOM_H - 10, 6, 14);
    }
}