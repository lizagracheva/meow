package catgame.gfx;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import catgame.ai.CatState;
import catgame.model.Appearance;
import catgame.model.Cat;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import static catgame.gfx.Palette.jfx;
/**
 * Рисует кота в стиле «милый чиби»: большая голова с огромными глазами,
 * белая мордочка, чёткие ушки, мягкий контур. Все позы игры.
 * Локальные координаты: (0,0) — точка под лапами, кот смотрит вправо.
 */
public final class CatRenderer {
    private CatRenderer() {}

    public static void draw(GraphicsContext gc, Cat cat, CatState state, float t) {
        Appearance ap = cat.appearance;
        float baseY = cat.renderY();

        float jumpLift = cat.jumpPhase >= 0 ? (float) -Math.sin(cat.jumpPhase * Math.PI) * 72 : 0;
        int shAlpha = cat.jumpPhase >= 0 ? 28 : 46;
        float shW = state == CatState.SLEEP || state == CatState.LIE ? 84 : 66;
        Draw.shadow(gc, cat.x, baseY + 3, shW, 13, shAlpha);

        gc.save();
        gc.translate(cat.x, baseY + jumpLift);
        gc.scale(cat.facing, 1);

        switch (state) {
            case SLEEP -> drawSleep(gc, cat, ap, t);
            case LIE -> drawLie(gc, cat, ap, t);
            case SIT, SIT_WINDOW, ASK_FOOD, ASK_PLAY, BEING_PET, IN_BOX, ON_TOP, REJECT, WASH ->
                    drawSit(gc, cat, ap, t, state == CatState.SIT_WINDOW, state == CatState.BEING_PET);
            case WALK, CARRY -> drawWalk(gc, cat, ap, t, state == CatState.CARRY);
            case CHASE_WAND -> drawWalk(gc, cat, ap, t, false);
            case EAT -> drawEat(gc, cat, ap, t);
            case GROOM -> drawGroom(gc, cat, ap, t);
            case SCRATCH, KNOCK -> drawReach(gc, cat, ap, t, state == CatState.KNOCK);
            case PLAY_TOY -> drawCrouch(gc, cat, ap, t);
            case WAKE -> drawWake(gc, cat, ap, t);
            case HELD -> drawHeld(gc, cat, ap, t);
            default -> drawStand(gc, cat, ap, t);
        }

        gc.restore();
    }

    // ================= ПОЗЫ =================

    private static void drawStand(GraphicsContext gc, Cat cat, Appearance ap, float t) {
        float br = (float) Math.sin(t * 1.7) * 1.2f;
        body(gc, ap, -2, -20 + br, 30, 18);
        legsStand(gc, ap);
        tail(gc, ap, -30, -24, (float) Math.sin(t * 1.9) * 8, 11);
        head(gc, cat, ap, 20, -46 + br * 0.6f, 26, 0, t, false);
    }

    private static void drawWalk(GraphicsContext gc, Cat cat, Appearance ap, float t, boolean carrying) {
        float bob = Math.abs((float) Math.sin(cat.walkPhase)) * 2.2f;
        body(gc, ap, -2, -20 - bob, 29, 17);
        legsWalk(gc, ap, cat.walkPhase);
        tail(gc, ap, -30, -23 - bob, (float) Math.sin(cat.walkPhase * 0.5f) * 10, 11);
        head(gc, cat, ap, 20, -45 - bob, 25, 0, t, false);
        if (carrying) drawToyAtMouth(gc, cat, 38, -36);
    }

    private static void drawSit(GraphicsContext gc, Cat cat, Appearance ap, float t, boolean windowWatch, boolean petted) {
        float br = (float) Math.sin(t * 1.6) * 1.1f;

        // Хвост
        float sway = (float) Math.sin(t * (windowWatch ? 5 : 1.6)) * (windowWatch ? 9 : 3);
        gc.setStroke(jfx(ap.body));
        gc.setLineWidth(11);
        gc.setLineCap(StrokeLineCap.ROUND);
        gc.setLineJoin(StrokeLineJoin.ROUND);
        gc.strokeLine(-24, -8, -45, -15 + sway);

        Draw.circle(gc, -45, -16 + sway, 5.5f,
                ap == Appearance.TUXEDO ? jfx(ap.belly) : Palette.lighter(jfx(ap.body), 0.3f));
        // Задняя часть
        Draw.ellipse(gc, -13, -16, 20, 16, jfx(ap.body));
        outlineEllipse(gc, -13, -16, 20, 16, jfx(ap.body));

        // Грудка
        Draw.ellipse(gc, 10, -17 + br * 0.4f, 10, 13, jfx(ap.belly));

        // Передние лапки
        gc.setFill(jfx(ap.body));
        gc.fillRoundRect(4, -13, 10, 13, 5, 5);
        gc.fillRoundRect(16, -13, 10, 13, 5, 5);
        pawTips(gc, ap, 9, 0, 9);
        pawTips(gc, ap, 21, 0, 9);

        head(gc, cat, ap, 11, -48 + br * 0.6f, 27, windowWatch ? 0.05f : 0, t, false);
    }
    private static void drawDreamBubble(GraphicsContext gc, Cat cat, float t) {
        float dreamCycle = (t % 8f);
        if (dreamCycle < 6f) return; // первые 6 секунд — нет сна

        float alpha = dreamCycle < 6.5f ? (dreamCycle - 6f) * 2f : (8f - dreamCycle) * 2f;
        alpha = Math.max(0, Math.min(1, alpha));

        // Выбираем "сон" детерминированно
        String[] dreams = {"🐟", "🐭", "🐦", "🧶", "🥛", "🦋"};
        int dreamIdx = Math.abs((int)(cat.x * 7 + cat.y * 13)) % dreams.length;
        String dream = dreams[dreamIdx];

        gc.save();
        gc.setGlobalAlpha(alpha);

        // Облачко — рисуется выше и правее головы
        float bx = 35, by = -72;

        // Тень облачка
        gc.setFill(Color.rgb(0, 0, 0, 0.15));
        gc.fillOval(bx + 2, by + 2, 36, 26);
        gc.fillOval(bx + 14, by - 4, 22, 20);

        // Само облачко
        gc.setFill(Color.rgb(255, 255, 255, 0.95));
        gc.fillOval(bx, by, 36, 26);
        gc.fillOval(bx + 12, by - 6, 22, 20);
        gc.fillOval(bx - 6, by + 6, 14, 12);

        // Обводка
        gc.setStroke(Color.rgb(180, 180, 200, 0.7));
        gc.setLineWidth(1.5f);
        gc.strokeOval(bx, by, 36, 26);
        gc.strokeOval(bx + 12, by - 6, 22, 20);

        // Маленькие кружочки-пузырьки (от головы к облачку)
        gc.setFill(Color.rgb(255, 255, 255, 0.8));
        gc.fillOval(18, -58, 8, 8);
        gc.fillOval(10, -50, 5, 5);

        // Эмодзи внутри облачка
        gc.setFont(Font.font("System", FontWeight.BOLD, 18));
        gc.setTextAlign(javafx.scene.text.TextAlignment.CENTER);
        gc.setFill(Color.rgb(60, 60, 80));
        gc.fillText(dream, bx + 18, by + 18);
        gc.setTextAlign(javafx.scene.text.TextAlignment.LEFT);

        gc.restore();
    }
    private static void drawSleep(GraphicsContext gc, Cat cat, Appearance ap, float t) {
        float br = (float) Math.sin(t * 1.5) * 1.4f;
        Draw.ellipse(gc, -4, -13 + br * 0.25f, 34, 14 + br, jfx(ap.body));
        outlineEllipse(gc, -4, -13 + br * 0.25f, 34, 14 + br, jfx(ap.body));
        Draw.ellipse(gc, -10, -11, 26, 9 + br, Palette.lighter(jfx(ap.body), 0.2f));
        tailFront(gc, ap, -36, -10, 3);
        gc.setFill(jfx(ap.body));
        gc.fillRoundRect(14, -12, 15, 8, 4, 4);
        outlineRR(gc, 14, -12, 15, 8, 4, jfx(ap.body));
        pawTips(gc, ap, 22, -4, 8);
        head(gc, cat, ap, 24, -26 - br * 0.3f, 23, 0.1f, t, true);
        // Сны кота — облачко с эмодзи
        drawDreamBubble(gc, cat, t);
    }

    private static void drawLie(GraphicsContext gc, Cat cat, Appearance ap, float t) {
        float br = (float) Math.sin(t * 1.6) * 1.2f;
        Draw.ellipse(gc, -2, -16 + br * 0.3f, 33, 15, jfx(ap.body));
        outlineEllipse(gc, -2, -16 + br * 0.3f, 33, 15, jfx(ap.body));
        Draw.ellipse(gc, -8, -13, 25, 10, Palette.lighter(jfx(ap.body), 0.2f));
        gc.setFill(jfx(ap.body));
        gc.fillRoundRect(14, -12, 9, 12, 5, 5);
        outlineRR(gc, 14, -12, 9, 12, 5, jfx(ap.body));
        pawTips(gc, ap, 18.5f, 0, 8);
        tail(gc, ap, -33, -15, (float) Math.sin(t * 1.4) * 7, 10);
        head(gc, cat, ap, 24, -36, 25, 0, t, false);
    }

    private static void drawEat(GraphicsContext gc, Cat cat, Appearance ap, float t) {
        float chew = (float) Math.sin(t * 9) * 1.6f;
        Draw.ellipse(gc, 0, -15, 30, 14, jfx(ap.body));
        outlineEllipse(gc, 0, -15, 30, 14, jfx(ap.body));
        gc.setFill(jfx(ap.body));
        gc.fillRoundRect(-26, -11, 9, 11, 5, 5);
        gc.fillRoundRect(18, -11, 9, 11, 5, 5);
        outlineRR(gc, -26, -11, 9, 11, 5, jfx(ap.body));
        outlineRR(gc, 18, -11, 9, 11, 5, jfx(ap.body));
        pawTips(gc, ap, -21.5f, 0, 8);
        pawTips(gc, ap, 22.5f, 0, 8);
        tail(gc, ap, -28, -17, (float) Math.sin(t * 2) * 8, 10);
        head(gc, cat, ap, 24, -20 + chew, 24, 0.28f, t, false);
    }

    private static void drawGroom(GraphicsContext gc, Cat cat, Appearance ap, float t) {
        float bob = (float) Math.sin(t * 6) * 2.2f;
        Draw.ellipse(gc, -13, -16, 20, 16, jfx(ap.body));
        outlineEllipse(gc, -13, -16, 20, 16, jfx(ap.body));
        Draw.ellipse(gc, 9, -19, 14, 19, jfx(ap.body));
        Draw.ellipse(gc, 10, -17, 10, 13, jfx(ap.belly));
        gc.setFill(jfx(ap.body));
        gc.fillRoundRect(7, -13, 10, 13, 5, 5);
        gc.fillRoundRect(19, -13, 10, 13, 5, 5);
        pawTips(gc, ap, 12, 0, 9);
        pawTips(gc, ap, 24, 0, 9);
        gc.setFill(jfx(ap.body));
        gc.fillRoundRect(16, -34 + bob, 10, 20, 5, 5);
        outlineRR(gc, 16, -34 + bob, 10, 20, 5, jfx(ap.body));
        pawTips(gc, ap, 21, -32 + bob, 9);
        gc.setStroke(jfx(ap.body));
        gc.setLineWidth(11);
        gc.setLineCap(StrokeLineCap.ROUND);
        gc.strokeLine(-24, -8, -45, -15);
        head(gc, cat, ap, 11, -46 + bob * 1.5f, 27, -0.15f, t, false);
    }

    private static void drawReach(GraphicsContext gc, Cat cat, Appearance ap, float t, boolean knock) {
        float reach = (float) Math.sin(t * 9) * 5f;
        Draw.ellipse(gc, -14, -11, 19, 12, jfx(ap.body));
        outlineEllipse(gc, -14, -11, 19, 12, jfx(ap.body));
        pawTips(gc, ap, -22, 0, 8);
        pawTips(gc, ap, -4, 0, 8);
        Draw.ellipse(gc, -4, -34, 15, 22, jfx(ap.body));
        outlineEllipse(gc, -4, -34, 15, 22, jfx(ap.body));
        gc.setFill(jfx(ap.body));
        gc.fillRoundRect(2, -54 + reach, 20, 9, 5, 5);
        gc.fillRoundRect(2, -44 + reach * 0.6f, 18, 9, 5, 5);
        outlineRR(gc, 2, -54 + reach, 20, 9, 5, jfx(ap.body));
        if (knock) {
            gc.setFill(jfx(ap.body));
            gc.fillRoundRect(14, -62, 26, 9, 5, 5);
            outlineRR(gc, 14, -62, 26, 9, 5, jfx(ap.body));
        }
        tail(gc, ap, -18, -16, 5, 10);
        head(gc, cat, ap, 4, -66, 26, 0, t, false);
    }

    private static void drawCrouch(GraphicsContext gc, Cat cat, Appearance ap, float t) {
        float wiggle = (float) Math.sin(t * 7) * 2.2f;
        Draw.ellipse(gc, -4, -14, 31, 13, jfx(ap.body));
        outlineEllipse(gc, -4, -14, 31, 13, jfx(ap.body));
        Draw.ellipse(gc, -18, -14 + wiggle * 0.4f, 16, 12, jfx(ap.body));
        gc.setFill(jfx(ap.body));
        gc.fillRoundRect(12, -11, 9, 11, 5, 5);
        outlineRR(gc, 12, -11, 9, 11, 5, jfx(ap.body));
        pawTips(gc, ap, 16.5f, 0, 8);
        float tap = (float) Math.max(0, Math.sin(t * 5)) * 10;
        gc.setFill(jfx(ap.body));
        gc.fillRoundRect(20, -24 + tap, 18, 8, 5, 5);
        outlineRR(gc, 20, -24 + tap, 18, 8, 5, jfx(ap.body));
        tail(gc, ap, -32, -15, (float) Math.sin(t * 4) * 10, 10);
        head(gc, cat, ap, 22, -30, 25, 0.1f, t, false);
    }

    private static void drawWake(GraphicsContext gc, Cat cat, Appearance ap, float t) {
        float stretch = (float) Math.sin(Math.min(1, t * 2) * Math.PI);
        Draw.ellipse(gc, -13, -16, 20, 16, jfx(ap.body));
        outlineEllipse(gc, -13, -16, 20, 16, jfx(ap.body));
        Draw.ellipse(gc, 9, -22 - stretch * 6, 14, 20 + stretch * 6, jfx(ap.body));
        Draw.ellipse(gc, 10, -19 - stretch * 5, 10, 13, jfx(ap.belly));
        gc.setFill(jfx(ap.body));
        gc.fillRoundRect(9, -28 - stretch * 14, 10, 28, 5, 5);
        pawTips(gc, ap, 14, -4 - stretch * 16, 9);
        gc.setStroke(jfx(ap.body));
        gc.setLineWidth(11);
        gc.setLineCap(StrokeLineCap.ROUND);
        gc.strokeLine(-24, -8, -45, -15);
        head(gc, cat, ap, 11, -54 - stretch * 10, 27, -0.06f, t, false);
    }

    private static void drawHeld(GraphicsContext gc, Cat cat, Appearance ap, float t) {
        float sway = (float) Math.sin(t * 2.1) * 0.06f;
        gc.save();
        Draw.rotateAround(gc, Math.toDegrees(sway), 0, -20);
        Draw.ellipse(gc, 0, -30, 18, 23, jfx(ap.body));
        outlineEllipse(gc, 0, -30, 18, 23, jfx(ap.body));
        Draw.ellipse(gc, 1, -32, 13, 17, jfx(ap.belly));
        gc.setFill(jfx(ap.body));
        gc.fillRoundRect(-15, -44, 12, 10, 5, 5);
        gc.fillRoundRect(4, -44, 12, 10, 5, 5);
        outlineRR(gc, -15, -44, 12, 10, 5, jfx(ap.body));
        outlineRR(gc, 4, -44, 12, 10, 5, jfx(ap.body));
        pawTips(gc, ap, -9, -36, 8);
        pawTips(gc, ap, 10, -36, 8);
        float kick = (float) Math.sin(t * 3.2) * 3;
        gc.setFill(jfx(ap.body));
        gc.fillRoundRect(-12, -12 + kick, 9, 15, 5, 5);
        gc.fillRoundRect(4, -12 - kick, 9, 15, 5, 5);
        outlineRR(gc, -12, -12 + kick, 9, 15, 5, jfx(ap.body));
        outlineRR(gc, 4, -12 - kick, 9, 15, 5, jfx(ap.body));
        pawTips(gc, ap, -7.5f, 4 + kick, 7);
        pawTips(gc, ap, 8.5f, 4 - kick, 7);
        tail(gc, ap, -14, -18, (float) Math.sin(t * 2.4) * 8, 10);
        head(gc, cat, ap, 2, -62, 27, 0, t, false);
        gc.restore();
    }

    // ================= ДЕТАЛИ =================

    private static void outlineEllipse(GraphicsContext gc, float cx, float cy, float rx, float ry, Color body) {
        gc.setLineWidth(1.7f);
        gc.setStroke(Palette.darker(body, 0.22f));
        gc.strokeOval(cx - rx, cy - ry, rx * 2, ry * 2);
    }

    private static void outlineRR(GraphicsContext gc, float x, float y, float w, float h, float r, Color body) {
        gc.setLineWidth(1.7f);
        gc.setStroke(Palette.darker(body, 0.22f));
        gc.strokeRoundRect(x, y, w, h, r, r);
    }

    private static void body(GraphicsContext gc, Appearance ap, float cx, float cy, float rx, float ry) {
        Draw.ellipse(gc, cx, cy, rx, ry, jfx(ap.body));
        Draw.ellipse(gc, cx + rx * 0.25f, cy + ry * 0.3f, rx * 0.55f, ry * 0.5f,
                ap == Appearance.TUXEDO ? jfx(ap.belly) : Palette.lighter(jfx(ap.body), 0.22f));
        if (ap != Appearance.TUXEDO) {
            gc.setStroke(Palette.alpha(jfx(ap.stripe), 180 / 255.0));
            gc.setLineWidth(4f);
            gc.setLineCap(StrokeLineCap.ROUND);
            gc.setLineJoin(StrokeLineJoin.ROUND);
            for (int i = 0; i < 3; i++) {
                float sx = cx - rx * 0.5f + i * rx * 0.45f;
                gc.strokeArc(sx - 8, cy - ry - 2, 18, 14, 130, 110, ArcType.OPEN);
            }
        }
        outlineEllipse(gc, cx, cy, rx, ry, jfx(ap.body));
    }
    private static void legsStand(GraphicsContext gc, Appearance ap) {
        gc.setFill(jfx(ap.body));
        gc.fillRoundRect(-26, -13, 9, 13, 5, 5);
        gc.fillRoundRect(-10, -13, 9, 13, 5, 5);
        gc.fillRoundRect(12, -13, 9, 13, 5, 5);
        gc.fillRoundRect(26, -13, 9, 13, 5, 5);
        outlineRR(gc, -26, -13, 9, 13, 5, jfx(ap.body));
        outlineRR(gc, -10, -13, 9, 13, 5, jfx(ap.body));
        outlineRR(gc, 12, -13, 9, 13, 5, jfx(ap.body));
        outlineRR(gc, 26, -13, 9, 13, 5, jfx(ap.body));
        pawTips(gc, ap, -21.5f, 0, 8);
        pawTips(gc, ap, -5.5f, 0, 8);
        pawTips(gc, ap, 16.5f, 0, 8);
        pawTips(gc, ap, 30.5f, 0, 8);
    }

    private static void legsWalk(GraphicsContext gc, Appearance ap, float phase) {
        float s1 = (float) Math.sin(phase) * 7;
        float s2 = (float) Math.sin(phase + Math.PI) * 7;
        gc.setFill(jfx(ap.body));
        gc.fillRoundRect(-24 + s1, -13, 9, 13, 5, 5);
        gc.fillRoundRect(24 + s2, -13, 9, 13, 5, 5);
        outlineRR(gc, -24 + s1, -13, 9, 13, 5, jfx(ap.body));
        outlineRR(gc, 24 + s2, -13, 9, 13, 5, jfx(ap.body));
        gc.setFill(Palette.darker(jfx(ap.body), 0.08f));
        gc.fillRoundRect(-10 + s2, -13, 9, 13, 5, 5);
        gc.fillRoundRect(12 + s1, -13, 9, 13, 5, 5);
        outlineRR(gc, -10 + s2, -13, 9, 13, 5, Palette.darker(jfx(ap.body), 0.08f));
        outlineRR(gc, 12 + s1, -13, 9, 13, 5, Palette.darker(jfx(ap.body), 0.08f));
        pawTips(gc, ap, -19.5f + s1, 0, 8);
        pawTips(gc, ap, 28.5f + s2, 0, 8);
        pawTips(gc, ap, -5.5f + s2, 0, 8);
        pawTips(gc, ap, 16.5f + s1, 0, 8);
    }



    private static void pawTips(GraphicsContext gc, Appearance ap, float x, float y, float w) {
        Color c = ap == Appearance.TUXEDO ? jfx(ap.belly) : Palette.lighter(jfx(ap.body), 0.3f);
        Draw.ellipse(gc, x, y - 2, w * 0.6f, 4, c);
    }

    private static void tail(GraphicsContext gc, Appearance ap, float bx, float by, float sway, float width) {
        float mx = bx - 15, my = by - 9 + sway * 0.6f;
        float ex = bx - 25, ey = by + 5 + sway;
        gc.setStroke(jfx(ap.body));
        gc.setLineWidth(width);
        gc.setLineCap(StrokeLineCap.ROUND);
        gc.setLineJoin(StrokeLineJoin.ROUND);
        gc.strokeLine(bx, by, ex, ey);
        gc.setStroke(Palette.darker(jfx(ap.body), 0.12f));
        gc.setLineWidth(width * 0.5f);
        gc.strokeLine((bx + mx) / 2, (by + my) / 2, ex, ey);
    }

    private static void tailFront(GraphicsContext gc, Appearance ap, float bx, float by, float sway) {
        gc.setStroke(jfx(ap.body));
        gc.setLineWidth(11);
        gc.setLineCap(StrokeLineCap.ROUND);
        gc.strokeLine(bx, by, bx - 2, by - 16 + sway);
        gc.strokeLine(bx - 2, by - 16 + sway, bx + 26, by - 8);
        gc.setStroke(ap == Appearance.TUXEDO ? jfx(ap.belly) : Palette.lighter(jfx(ap.body), 0.25f));
        gc.strokeLine(bx + 20, by - 11, bx + 26, by - 8);
    }

    private static void drawToyAtMouth(GraphicsContext gc, Cat cat, float x, float y) {
        if (cat.holdingToy == null) return;
        try {
            var type = catgame.world.FurnitureType.valueOf(cat.holdingToy);
            gc.save();
            gc.translate(x, y);
            switch (type) {
                case TOY_BALL -> Draw.circle(gc, 8, 0, 8, Palette.PINK_JFX);
                case TOY_MOUSE -> Draw.ellipse(gc, 10, 0, 9, 5, Color.web("#C8C8D2"));
                case TOY_WAND -> {
                    gc.setStroke(Palette.WOOD_JFX);
                    gc.setLineWidth(3f);
                    gc.strokeLine(-2, 0, 10, -10);
                }
                default -> Draw.round(gc, 0, -4, 14, 8, 3, Palette.YELLOW_JFX);
            }
            gc.restore();
        } catch (IllegalArgumentException ignored) {}
    }

    // ================= ГОЛОВА =================

    private static void head(GraphicsContext gc, Cat cat, Appearance ap, float hx, float hy, float r,
                             float tilt, float t, boolean sleepPose) {
        gc.save();
        gc.translate(hx, hy);
        gc.rotate(Math.toDegrees(tilt));

        // Уши
        float wig = cat.earWiggle > 0 ? (float) Math.sin(t * 30) * 0.25f * cat.earWiggle : 0;
        gc.setFill(jfx(ap.body));
        gc.fillPolygon(new double[]{-r * 0.88f, -r * 0.55f, -r * 0.10f},
                new double[]{-r * 0.26f, -r * 1.16f, -r * 0.64f}, 3);
        gc.setStroke(Palette.darker(jfx(ap.body), 0.22f));
        gc.setLineWidth(2f);
        gc.strokePolygon(new double[]{-r * 0.88f, -r * 0.55f, -r * 0.10f},
                new double[]{-r * 0.26f, -r * 1.16f, -r * 0.64f}, 3);
        gc.setFill(jfx(ap.nose));
        gc.fillPolygon(new double[]{-r * 0.64f, -r * 0.52f, -r * 0.27f},
                new double[]{-r * 0.46f, -r * 0.96f, -r * 0.62f}, 3);

        gc.translate(wig * 8, -Math.abs(wig) * 5);
        gc.setFill(jfx(ap.body));
        gc.fillPolygon(new double[]{r * 0.10f, r * 0.55f, r * 0.88f},
                new double[]{-r * 0.64f, -r * 1.16f, -r * 0.26f}, 3);
        gc.setStroke(Palette.darker(jfx(ap.body), 0.22f));
        gc.strokePolygon(new double[]{r * 0.10f, r * 0.55f, r * 0.88f},
                new double[]{-r * 0.64f, -r * 1.16f, -r * 0.26f}, 3);
        gc.setFill(jfx(ap.nose));
        gc.fillPolygon(new double[]{r * 0.27f, r * 0.52f, r * 0.64f},
                new double[]{-r * 0.62f, -r * 0.96f, -r * 0.46f}, 3);

        // Голова
        Draw.circle(gc, 0, 0, r, jfx(ap.body));
        gc.setStroke(Palette.darker(jfx(ap.body), 0.22f));
        gc.setLineWidth(2.4f);
        gc.strokeOval(-r, -r, r * 2, r * 2);

        // Полоски на макушке
        if (ap != Appearance.TUXEDO) {
            gc.setStroke(Palette.alpha(jfx(ap.stripe), 190 / 255.0));
            gc.setLineWidth(4.5f);
            gc.setLineCap(StrokeLineCap.ROUND);
            for (int i = 0; i < 3; i++) {
                float a = (float) Math.toRadians(-115 + i * 22);
                float x1 = (float) Math.cos(a) * r * 0.55f, y1 = (float) Math.sin(a) * r * 0.55f;
                float x2 = (float) Math.cos(a) * r * 0.92f, y2 = (float) Math.sin(a) * r * 0.92f;
                gc.strokeLine(x1, y1, x2, y2);
            }
        }

        drawNeckAccessories(gc, cat, r);

        // Мордочка
        Draw.ellipse(gc, 1, r * 0.28f, r * 0.62f, r * 0.5f, jfx(ap.belly));

        // Глаза
        float ex1 = -r * 0.34f, ex2 = r * 0.34f, ey = -r * 0.1f;
        Cat.Face face = cat.face;
        boolean closed = face == Cat.Face.NEUTRAL && cat.eyesClosed;

        if (sleepPose) {
            gc.setStroke(Palette.darker(jfx(ap.body), 0.32f));
            gc.setLineWidth(2.6f);
            gc.setLineCap(StrokeLineCap.ROUND);
            gc.strokeArc(ex1 - 5.5f, ey - 5f, 11, 11, 200, 140, ArcType.OPEN);
            gc.strokeArc(ex2 - 5.5f, ey - 5f, 11, 11, 200, 140, ArcType.OPEN);
        } else {
            switch (face) {
                case HAPPY, GRIN -> {
                    gc.setStroke(Palette.darker(jfx(ap.body), 0.32f));
                    gc.setLineWidth(2.8f);
                    gc.setLineCap(StrokeLineCap.ROUND);
                    gc.strokeArc(ex1 - 6, ey - 4, 12, 12, 200, 140, ArcType.OPEN);
                    gc.strokeArc(ex2 - 6, ey - 4, 12, 12, 200, 140, ArcType.OPEN);
                }
                case LOVE -> {
                    Draw.heart(gc, ex1, ey, 13, Palette.HEART_JFX);
                    Draw.heart(gc, ex2, ey, 13, Palette.HEART_JFX);
                }
                case SLEEPY -> {
                    drawBigEye(gc, ex1, ey, 0.45f);
                    drawBigEye(gc, ex2, ey, 0.45f);
                    gc.setStroke(Palette.darker(jfx(ap.body), 0.25f));
                    gc.setLineWidth(2.2f);
                    gc.strokeArc(ex1 - 6, ey - 7, 12, 10, 30, 120, ArcType.OPEN);
                    gc.strokeArc(ex2 - 6, ey - 7, 12, 10, 30, 120, ArcType.OPEN);
                }
                case GRUMPY -> {
                    drawBigEye(gc, ex1, ey, 0.8f);
                    drawBigEye(gc, ex2, ey, 0.8f);
                    gc.setStroke(Palette.darker(jfx(ap.body), 0.4f));
                    gc.setLineWidth(2.6f);
                    gc.strokeLine(ex1 - 6, ey - 10, ex1 + 5, ey - 5);
                    gc.strokeLine(ex2 + 6, ey - 10, ex2 - 5, ey - 5);
                }
                case EXCITED -> {
                    Draw.circle(gc, ex1, ey, 7, Color.WHITE);
                    Draw.circle(gc, ex2, ey, 7, Color.WHITE);
                    Draw.circle(gc, ex1, ey, 4.6f, Color.web("#3A3A4A"));
                    Draw.circle(gc, ex2, ey, 4.6f, Color.web("#3A3A4A"));
                    Draw.circle(gc, ex1 - 1.6f, ey - 2, 1.8f, Color.WHITE);
                    Draw.circle(gc, ex2 - 1.6f, ey - 2, 1.8f, Color.WHITE);
                    Draw.sparkle(gc, ex1 + 4.5f, ey - 5.5f, 3.4f, Palette.alpha(Color.WHITE, 230 / 255.0));
                    Draw.sparkle(gc, ex2 + 4.5f, ey - 5.5f, 3.4f, Palette.alpha(Color.WHITE, 230 / 255.0));
                }
                case SURPRISED -> {
                    Draw.circle(gc, ex1, ey, 6.5f, Color.WHITE);
                    Draw.circle(gc, ex2, ey, 6.5f, Color.WHITE);
                    Draw.circle(gc, ex1, ey, 2.6f, Color.web("#3A3A4A"));
                    Draw.circle(gc, ex2, ey, 2.6f, Color.web("#3A3A4A"));
                }
                default -> {
                    if (closed) {
                        gc.setStroke(Palette.darker(jfx(ap.body), 0.32f));
                        gc.setLineWidth(2.6f);
                        gc.setLineCap(StrokeLineCap.ROUND);
                        gc.strokeArc(ex1 - 5.5f, ey - 4.5f, 11, 10, 200, 140, ArcType.OPEN);
                        gc.strokeArc(ex2 - 5.5f, ey - 4.5f, 11, 10, 200, 140, ArcType.OPEN);
                    } else {
                        drawBigEye(gc, ex1, ey, 1);
                        drawBigEye(gc, ex2, ey, 1);
                    }
                }
            }
        }

        // Румянец
        if (face == Cat.Face.LOVE || face == Cat.Face.HAPPY) {
            Draw.circle(gc, -r * 0.52f, r * 0.2f, 4.2f, Palette.alpha(Palette.PINK_DARK_JFX, 70 / 255.0));
            Draw.circle(gc, r * 0.74f, r * 0.16f, 3.6f, Palette.alpha(Palette.PINK_DARK_JFX, 70 / 255.0));
        }

        // Носик и ротик
        gc.setFill(jfx(ap.nose));
        gc.fillPolygon(new double[]{-4, 4, 0}, new double[]{r * 0.16f, r * 0.16f, r * 0.3f}, 3);
        gc.setStroke(Palette.darker(jfx(ap.belly), 0.35f));
        gc.setLineWidth(1.8f);
        gc.setLineCap(StrokeLineCap.ROUND);
        float my = r * 0.4f;
        if (face == Cat.Face.GRIN || face == Cat.Face.HAPPY) {
            gc.strokeArc(-4.5f, my - 2, 9, 8, 0, -180, ArcType.OPEN);
            gc.setFill(Palette.alpha(Palette.PINK_DARK_JFX, 200 / 255.0));
            gc.fillOval(-2, my + 2, 5, 4);
        } else {
            gc.strokeArc(-5, my - 3, 5.5f, 6, 0, -180, ArcType.OPEN);
            gc.strokeArc(0.5f, my - 3, 5.5f, 6, 0, -180, ArcType.OPEN);
        }

        // Усы
        gc.setStroke(Palette.alpha(Palette.darker(jfx(ap.belly), 0.4f), 190 / 255.0));
        gc.setLineWidth(1.2f);
        for (int i = 0; i < 3; i++) {
            float wy = r * 0.30f + i * 4.5f - 4f;
            gc.strokeLine(r * 0.55f, wy, r * 0.55f + 15, wy - 3);
            gc.strokeLine(-r * 0.55f, wy, -r * 0.55f - 13, wy - 3);
        }

        drawTopAccessories(gc, cat, ap, r, t);
        gc.restore();
    }

    private static void drawNeckAccessories(GraphicsContext gc, Cat cat, float r) {
        if (cat.worn.contains(Cat.Accessory.COLLAR_RED) || cat.worn.contains(Cat.Accessory.COLLAR_GOLD)) {
            boolean gold = cat.worn.contains(Cat.Accessory.COLLAR_GOLD);
            gc.setStroke(gold ? Color.web("#E3B45B") : Color.web("#D9534F"));
            gc.setLineWidth(7.5f);
            gc.strokeArc(-r * 0.78f, r * 0.34f, r * 1.56f, r * 0.9f, 15, 150, ArcType.OPEN);
            Draw.circle(gc, 0, r * 1.22f, 6, gold ? Color.web("#F5D06A") : Palette.COIN_JFX);
            Draw.circle(gc, 0, r * 1.22f, 3.4f, gold ? Color.web("#B8860B") : Palette.COIN_DARK_JFX);
            Draw.circle(gc, -1.8f, r * 1.16f, 1.8f, Palette.lighter(Palette.COIN_JFX, 0.5f));
        }
        if (cat.worn.contains(Cat.Accessory.SCARF_GREEN)) {
            gc.setFill(Color.web("#5E9A5E"));
            gc.fillRoundRect(-r * 0.80f, r * 0.42f, r * 1.66f, 13, 6, 6);
            gc.setFill(Color.web("#4A7A4A"));
            gc.fillRoundRect(-r * 0.80f, r * 0.42f + 6, r * 1.66f, 4, 3, 3);
            gc.setFill(Color.web("#5E9A5E"));
            gc.fillRoundRect(-r * 0.22f, r * 0.66f, 13, 24, 5, 5);
            gc.setFill(Palette.alpha(Color.web("#4A7A4A"), 200 / 255.0));
            for (int i = 0; i < 3; i++)
                gc.fillRect(-r * 0.22f + 2 + i * 4, r * 0.66f + 24, 2.4f, 5);
        }
    }

    private static void drawBigEye(GraphicsContext gc, float x, float y, float openScale) {
        float ry = 6.5f * Math.max(0.15f, openScale);
        Draw.ellipse(gc, x, y, 6, ry, Color.WHITE);
        gc.setStroke(Color.rgb(0x4A, 0x3A, 0x50, 120 / 255.0));
        gc.setLineWidth(1.6f);
        gc.strokeOval(x - 6, y - ry, 12, ry * 2);
        Draw.ellipse(gc, x + 0.5f, y + 0.3f, 3.8f, ry * 0.68f, Color.web("#3A3A4A"));
        Draw.circle(gc, x - 1.6f, y - 1.8f * openScale, 1.7f, Color.WHITE);
    }

    private static void drawTopAccessories(GraphicsContext gc, Cat cat, Appearance ap, float r, float t) {
        if (cat.worn.contains(Cat.Accessory.BOW_PINK)) {
            float bx = -r * 0.62f, by = -r * 0.68f;
            gc.setFill(Palette.PINK_JFX);
            gc.fillPolygon(new double[]{bx, bx - 13, bx - 12}, new double[]{by, by - 9, by + 8}, 3);
            gc.fillPolygon(new double[]{bx, bx + 12, bx + 13}, new double[]{by, by - 10, by + 6}, 3);
            Draw.circle(gc, bx, by, 4.4f, Palette.PINK_DARK_JFX);
            Draw.circle(gc, bx - 1.4f, by - 1.6f, 1.6f, Palette.lighter(Palette.PINK_JFX, 0.4f));
        }
        if (cat.worn.contains(Cat.Accessory.HAT_SANTA)) {
            gc.setFill(Color.web("#D9483F"));
            gc.fillPolygon(new double[]{-r * 0.86f, r * 0.05f, r * 0.88f + 6, r * 0.88f + 6, -r * 0.86f},
                    new double[]{-r * 0.5f, -r - 30, -r * 0.42f, -r * 0.26f, -r * 0.36f}, 5);
            Draw.round(gc, -r * 0.94f, -r * 0.52f, r * 1.9f, 10, 5, Color.WHITE);
            Draw.circle(gc, r * 0.94f, -r * 0.44f, 7, Color.WHITE);
            Draw.circle(gc, r * 0.92f, -r * 0.46f, 5, Color.web("#F2F2F2"));
        }
        if (cat.worn.contains(Cat.Accessory.CROWN)) {
            float cy = -r - 10;
            gc.setFill(Palette.COIN_JFX);
            gc.fillPolygon(new double[]{-r * 0.55f, -r * 0.55f, -r * 0.28f, 0, r * 0.28f, r * 0.55f, r * 0.55f},
                    new double[]{cy + 9, cy - 5, cy + 1, cy - 8, cy + 1, cy - 5, cy + 9}, 7);
            Draw.circle(gc, 0, cy - 10, 2.6f, Palette.PINK_DARK_JFX);
        }
    }

    private static Color jfx(java.awt.Color c) {
        return Palette.jfx(c);
    }
}