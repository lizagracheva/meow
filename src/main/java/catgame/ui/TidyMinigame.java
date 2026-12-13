package catgame.ui;

import catgame.gfx.Draw;
import catgame.gfx.Palette;
import catgame.model.GameState;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Мини-игра «Уборка»: по квартире разбросаны игрушки и вещицы — кликайте по ним, чтобы собрать. Соберёте всё — награда! */
public class TidyMinigame {
    private static class Mess {
        float x, y;
        String kind;
        boolean done = false;
        float wobblePhase;
    }

    private final GameState gs;
    public boolean active = false;
    private final List<Mess> messes = new ArrayList<>();
    private float closeTimer = -1;

    public TidyMinigame(GameState gs) { this.gs = gs; }

    public void start() {
        active = true;
        messes.clear();
        closeTimer = -1;
        Random rnd = new Random();
        String[] kinds = { "BALL", "MOUSE", "SOCK", "FISH" };
        int n = 7 + rnd.nextInt(4);
        for (int i = 0; i < n; i++) {
            Mess m = new Mess();
            var room = catgame.world.Apartment.Room.values()[rnd.nextInt(4)];
            var f = room.floor();
            m.x = f.x + 40 + rnd.nextInt(f.width - 80);
            m.y = f.y + 30 + rnd.nextInt(f.height - 40);
            m.kind = kinds[rnd.nextInt(kinds.length)];
            m.wobblePhase = rnd.nextFloat() * 6;
            messes.add(m);
        }
        gs.addToast("🧹", "Уборка! Соберите все разбросанные вещицы кликами.");
    }

    public void stop() { active = false; messes.clear(); }

    public void update(float dt) {
        if (!active) return;
        if (closeTimer > 0) {
            closeTimer -= dt;
            if (closeTimer <= 0) stop();
        }
    }

    public boolean onClickWorld(float wx, float wy) {
        if (!active || closeTimer > 0) return false;
        for (Mess m : messes) {
            if (m.done) continue;
            if (Math.hypot(m.x - wx, m.y - wy) < 34) {
                m.done = true;
                gs.spawn("sparkle", m.x, m.y - 10);
                gs.soundQueue.add("pop");
                if (allDone()) finish();
                return true;
            }
        }
        return false;
    }

    private boolean allDone() {
        return messes.stream().allMatch(m -> m.done);
    }

    private void finish() {
        int coins = 20 + messes.size() * 3;
        gs.player.addCoins(coins);
        gs.player.minigamesPlayed++;
        gs.quests.onTidy();
        gs.events.messActive = false;
        gs.addXp(15, "уборка");
        gs.addToast("✨", "Квартира сияет чистотой! 🪙" + coins);
        closeTimer = 0.9f;
    }

    public void draw(GraphicsContext gc, float t) {
        if (!active) return;
        for (Mess m : messes) {
            if (m.done) continue;
            float bob = (float) Math.sin(t * 3 + m.wobblePhase) * 2;
            Draw.ellipse(gc, m.x, m.y + 8, 18, 6, Palette.alpha(Palette.PINK_JFX, 70 / 255.0));
            switch (m.kind) {
                case "BALL" -> Draw.circle(gc, m.x, m.y + bob, 12, Palette.PINK_JFX);
                case "MOUSE" -> Draw.ellipse(gc, m.x, m.y + bob, 14, 8, Color.web("#C8C8D2"));
                case "SOCK" -> {
                    Draw.round(gc, m.x - 8, m.y - 12 + bob, 16, 20, 6, Palette.BLUE_JFX);
                    Draw.round(gc, m.x - 8, m.y - 16 + bob, 16, 8, 4, Palette.BLUE_DARK_JFX);
                }
                case "FISH" -> {
                    Draw.ellipse(gc, m.x, m.y + bob, 13, 7, Color.web("#8FC8B8"));
                    gc.setFill(Color.web("#6AA898"));
                    gc.beginPath();
                    gc.moveTo(m.x + 12, m.y + bob);
                    gc.lineTo(m.x + 20, m.y - 6 + bob);
                    gc.lineTo(m.x + 20, m.y + 6 + bob);
                    gc.closePath();
                    gc.fill();
                }
            }
        }
    }

    public void drawHud(GraphicsContext gc, int w, int h) {
        if (!active) return;
        long left = messes.stream().filter(m -> !m.done).count();
        UiWidgets.panel(gc, w / 2f - 130, 64, 260, 42);
        Draw.icon(gc, "tidy", w / 2f - 108, 85, 16, Palette.TEXT_JFX);
        gc.setFont(Font.font("System", FontWeight.BOLD, 17));
        gc.setFill(Palette.TEXT_JFX);
        gc.fillText("Осталось собрать: " + left, w / 2f - 92, 92);
    }
}