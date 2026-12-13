package catgame.ui;

import catgame.gfx.Draw;
import catgame.gfx.Palette;
import catgame.model.GameState;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/** Мини-игра «Поймай игрушку»: игрок водит кончик удочки мышью, кот бегает и прыгает за ним. 30 секунд, очки за ловлю. */
public class WandMinigame {
    private final GameState gs;
    public boolean active = false;
    public float tipX, tipY;
    private float timeLeft = 30f;
    private int lastCatches = 0;

    public WandMinigame(GameState gs) {
        this.gs = gs;
    }

    public void start() {
        active = true;
        timeLeft = 10f;
        lastCatches = 0;
        tipX = gs.cat.x;
        tipY = gs.cat.y - 60;
        gs.brain.startWandChase(() -> new float[]{tipX, tipY});
        gs.addToast("🧶", "Водите удочкой — кот попытается поймать перья!");
    }

    public void stop() {
        if (!active) return;
        active = false;
        gs.brain.endWandChase();
        int catches = gs.brain.wandCatches;
        int coins = catches * 6;
        int xp = 10 + catches * 2;
        gs.player.addCoins(coins);
        gs.player.minigamesPlayed++;
        gs.quests.onPlay();
        gs.addXp(xp, "мини-игра");
        gs.addToast("🎾", "Поймано: " + catches + "! Награда: 🪙" + coins + " ⭐" + xp);
        gs.spawn("sparkle", gs.cat.x, gs.cat.y - 50);
    }

    public void update(float dt) {
        if (!active) return;
        timeLeft -= dt;
        int c = gs.brain.wandCatches;
        if (c != lastCatches) lastCatches = c;
        if (timeLeft <= 0) stop();
    }

    public void setTip(float wx, float wy) {
        if (!active) return;
        tipX = wx;
        tipY = wy;
    }

    /**
     * Рисуем удочку и шлейф в мировых координатах.
     */
    public void drawWorld(GraphicsContext gc) {
        if (!active) return;
        // шлейф за перьями
        for (int i = 1; i <= 5; i++) {
            float k = i / 5f;
            Draw.ellipse(gc, tipX - 26 * k, tipY - 14 * k, 14 * (1 - k), 20 * (1 - k),
                    Palette.alpha(Palette.PINK_JFX, Math.round(120 * (1 - k)) / 255.0));
        }
        // перья на кончике
        gc.setLineWidth(3f);
        gc.setLineCap(StrokeLineCap.ROUND);
        gc.setLineJoin(StrokeLineJoin.ROUND);
        Color[] feathers = {Palette.PINK_DARK_JFX, Palette.BLUE_DARK_JFX, Palette.YELLOW_DARK_JFX};
        for (int i = 0; i < 3; i++) {
            float sway = (float) Math.sin(System.currentTimeMillis() / 90.0 + i * 2) * 5;
            gc.setStroke(feathers[i]);
            gc.beginPath();
            gc.moveTo(tipX, tipY);
            gc.quadraticCurveTo(tipX - 8 + sway, tipY - 12 - i * 5, tipX - 2 + sway, tipY - 22 - i * 5);
            gc.stroke();
        }
        Draw.circle(gc, tipX, tipY, 5, Palette.PINK_DARK_JFX);
        // леска от угла экрана
        gc.setStroke(Color.color(0xE8 / 255.0, 0xE8 / 255.0, 0xF0 / 255.0, 190 / 255.0));
        gc.setLineWidth(1.6f);
        gc.beginPath();
        gc.moveTo(40, 26);
        gc.quadraticCurveTo((40 + tipX) / 2, Math.min(tipY, 140) + 40, tipX, tipY);
        gc.stroke();
    }

    /**
     * Рисуем HUD мини-игры (экранные координаты).
     */
    public void drawHud(GraphicsContext gc, int w, int h) {
        if (!active) return;
        UiWidgets.panel(gc, w / 2f - 160, 64, 320, 46);
        gc.setFont(Font.font("System", FontWeight.BOLD, 18));
        gc.setFill(Palette.TEXT_JFX);
        gc.fillText("Время: " + Math.max(0, Math.ceil(timeLeft)) + " с", w / 2f - 140, 94);
        Draw.icon(gc, "paw", w / 2f + 4, 88, 16, Palette.PINK_DARK_JFX);
        gc.fillText("Поймано: " + gs.brain.wandCatches, w / 2f + 18, 94);
    }
}