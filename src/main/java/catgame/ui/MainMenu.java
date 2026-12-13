package catgame.ui;

import catgame.ai.CatState;
import catgame.core.GameConfig;
import catgame.gfx.CatRenderer;
import catgame.gfx.Draw;
import catgame.gfx.FurnitureRenderer;
import catgame.gfx.Lighting;
import catgame.gfx.Palette;
import catgame.gfx.Particles;
import catgame.gfx.RoomRenderer;
import catgame.model.Appearance;
import catgame.model.Cat;
import catgame.model.GameState;
import catgame.model.Personality;
import catgame.save.SaveManager;
import catgame.sound.SoundManager;
import catgame.world.Apartment;
import catgame.world.PlacedItem;
import javafx.animation.AnimationTimer;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

public class MainMenu {
    private Stage stage;
    private Canvas canvas;
    private GraphicsContext gc;
    private final List<UiWidgets.Button> buttons = new ArrayList<>();
    private final Runnable startGame;
    private final Runnable exitApp;
    private boolean hasSave = SaveManager.exists();
    {
        System.out.println("Путь сохранения: " + SaveManager.savePath());
        System.out.println("Файл сохранения существует: " + hasSave);
    }
    private float animT = 0;

    private final GameState scene;
    private final Cat sceneCat;
    private final Particles particles = new Particles();

    private final float[] snowX = new float[70];
    private final float[] snowY = new float[70];
    private final float[] snowS = new float[70];
    private final float[] snowV = new float[70];

    private int screen = 0;
    private String catNameInput = "";
    private Appearance selectedAppearance = Appearance.ORANGE;
    private Personality selectedPersonality = Personality.PLAYFUL;
    private float cursorBlink = 0;

    private AnimationTimer menuTimer;

    public MainMenu(Runnable startGame, Runnable exitApp) {
        this.startGame = startGame;
        this.exitApp = exitApp;
        this.canvas = new Canvas(1100, 720);
        this.gc = canvas.getGraphicsContext2D();
        gc.setImageSmoothing(true);

        scene = new GameState();
        scene.time.deserialize("time.total=1185;time.day=2;time.weather=SNOW;time.wtimer=9");
        scene.settings.newYearTheme = true;
        scene.apartment = Apartment.defaultLayout();
        sceneCat = scene.cat;
        sceneCat.appearance = Appearance.ORANGE;
        sceneCat.x = 340;
        sceneCat.y = 487;
        sceneCat.drawYOffset = -46;

        for (int i = 0; i < snowX.length; i++) {
            snowX[i] = (float) (Math.random() * 1.6);
            snowY[i] = (float) Math.random();
            snowS[i] = 1.5f + (float) Math.random() * 2.5f;
            snowV[i] = 22 + (float) Math.random() * 30;
        }

        canvas.setOnMousePressed(this::handleClick);
        canvas.setOnMouseMoved(this::trackHover);
        canvas.setOnKeyPressed(this::handleKey);
        canvas.setFocusTraversable(true);
    }

    public void show(Stage stage) {
        this.stage = stage;
        StackPane root = new StackPane(canvas);
        Scene scene = new Scene(root, 1100, 720);
        scene.setFill(Color.web("#2A1E30"));
        stage.setScene(scene);
        stage.setTitle("МяуДом — уютный симулятор кота");
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.show();
        canvas.requestFocus();
        startLoop();
    }

    public GameState getGameState() { return scene; }

    /** Измерение ширины текста в JavaFX. */
    private static double textWidth(GraphicsContext gc, String text) {
        Text t = new Text(text);
        t.setFont(gc.getFont());
        return t.getLayoutBounds().getWidth();
    }

    private void startLoop() {
        menuTimer = new AnimationTimer() {
            private long lastTime = 0;
            @Override
            public void handle(long now) {
                if (lastTime == 0) lastTime = now;
                float dt = (now - lastTime) / 1_000_000_000f;
                lastTime = now;

                animT += dt;
                cursorBlink += dt;
                if (cursorBlink > 0.55f) cursorBlink = 0;

                scene.time.update(0.004f * dt * 60, dt);
                particles.update(dt);
                if (Math.random() < 0.012f) particles.spawn("zzz", sceneCat.x + 36, sceneCat.renderY() - 62);

                render();
            }
        };
        menuTimer.start();
    }

    private void render() {
        int w = (int) canvas.getWidth();
        int h = (int) canvas.getHeight();
        buttons.clear();

        drawScene(gc, w, h);
        drawSnow(gc, w, h);
        switch (screen) {
            case 0 -> drawMain(gc, w, h);
            case 1 -> drawPickCat(gc, w, h);
            case 2 -> drawNameEntry(gc, w, h);
        }
    }

    private void drawScene(GraphicsContext gc, int w, int h) {
        float scale = Math.max(w / (float) GameConfig.ROOM_W, h / (float) GameConfig.ROOM_H) * 1.04f;
        gc.save();
        gc.scale(scale, scale);
        gc.translate(-14, -10);

        float t = animT;
        RoomRenderer.draw(gc, Apartment.Room.LIVING, scene.time, true);
        RoomRenderer.drawDividers(gc);
        for (PlacedItem p : scene.apartment.items) {
            if (p.type.wall) FurnitureRenderer.draw(gc, scene, p, t);
        }
        for (PlacedItem p : scene.apartment.items) {
            if (!p.type.wall && p.type == catgame.world.FurnitureType.RUG) FurnitureRenderer.draw(gc, scene, p, t);
        }
        var floorItems = new ArrayList<>(scene.apartment.items.stream()
                .filter(p -> !p.type.wall && p.type != catgame.world.FurnitureType.RUG).toList());
        floorItems.sort((a, b) -> Float.compare(a.y, b.y));
        float catSortY = sceneCat.sortY();
        boolean catDrawn = false;
        for (PlacedItem p : floorItems) {
            if (!catDrawn && catSortY <= p.y) {
                CatRenderer.draw(gc, sceneCat, CatState.SLEEP, t);
                catDrawn = true;
            }
            FurnitureRenderer.draw(gc, scene, p, t);
        }
        if (!catDrawn) CatRenderer.draw(gc, sceneCat, CatState.SLEEP, t);
        Lighting.apply(gc, scene, t);
        particles.draw(gc);
        gc.restore();

        Color top = Color.rgb(30, 22, 40, 40 / 255.0);
        Color bottom = Color.rgb(24, 16, 30, 85 / 255.0);
        gc.setFill(new LinearGradient(0, 0, 0, h, false, CycleMethod.NO_CYCLE,
                new Stop(0, top), new Stop(1, bottom)));
        gc.fillRect(0, 0, w, h);
    }

    private void drawSnow(GraphicsContext gc, int w, int h) {
        for (int i = 0; i < snowX.length; i++) {
            snowY[i] += snowV[i] / (float) h / 60f;
            float sway = (float) Math.sin(animT * 1.4 + i) * 14;
            if (snowY[i] > 1.02f) { snowY[i] = -0.03f; snowX[i] = (float) (Math.random() * 1.6 - 0.3); }
            float px = snowX[i] * w + sway;
            float py = snowY[i] * h;
            Draw.circle(gc, px, py, snowS[i], Palette.alpha(Palette.WHITE_SOFT_JFX, (120 + (i * 13) % 80) / 255.0));
        }
    }

    private void drawTitle(GraphicsContext gc, int w) {
        gc.setFont(Font.font("System", FontWeight.BOLD, 64));
        String title = "МяуДом";
        double tw = textWidth(gc, title);
        float tx = 52;
        float ty = 130 + (float) Math.sin(animT * 1.3) * 4;

        gc.setFill(new RadialGradient(0, 0, tx + tw / 2, ty - 24, 10, false, CycleMethod.NO_CYCLE,
                new Stop(0, Palette.alpha(Palette.PINK_JFX, 70 / 255.0)),
                new Stop(1, Color.TRANSPARENT)));
        gc.fillOval(tx - 60, ty - 130, tw + 160, 220);

        Draw.textOutlined(gc, title, tx, ty, Palette.WHITE_SOFT_JFX, Color.rgb(0xB8, 0x6A, 0x8A, 1), 5);
        gc.setFont(Font.font("System", FontWeight.NORMAL, 19));
        gc.setFill(Palette.alpha(Palette.WHITE_SOFT_JFX, 220 / 255.0));
        String sub = "уютный симулятор кота";
        gc.fillText(sub, tx + 4, ty + 32);

        float sp = (float) Math.abs(Math.sin(animT * 2));
        Draw.sparkle(gc, tx + (float) tw + 26, ty - 34, 9 + sp * 5, Palette.alpha(Palette.YELLOW_JFX, 220 / 255.0));
        Draw.sparkle(gc, tx + (float) tw + 52, ty - 6, 6 + (1 - sp) * 4, Palette.alpha(Palette.PINK_JFX, 220 / 255.0));
    }

    private void drawMain(GraphicsContext gc, int w, int h) {
        System.out.println("hasSave = " + hasSave);
        System.out.println("savePath = " + SaveManager.savePath());
        drawTitle(gc, w);
        float bx = w - 292, bw = 248, bh = 54;
        float by = 170;
        if (hasSave) {
            var cont = new UiWidgets.Button("Продолжить", bx, by, bw, bh, this::continueGame);
            cont.iconId = "play";
            buttons.add(cont);
            UiWidgets.drawButton(gc, cont);
            by += bh + 14;
        }
        var newBtn = new UiWidgets.Button("Новая игра", bx, by, bw, bh, () -> { screen = 1; catNameInput = ""; });
        newBtn.iconId = "sparkle";
        buttons.add(newBtn);
        UiWidgets.drawButton(gc, newBtn);
        by += bh + 14;
        if (hasSave) {
            var del = new UiWidgets.Button("Удалить сохранение", bx, by, bw, 42, this::deleteSave);
            del.iconId = "trash";
            buttons.add(del);
            UiWidgets.drawButton(gc, del);
        }
        var exit = new UiWidgets.Button("Выход", bx, h - 84, bw, 44, exitApp);
        buttons.add(exit);
        UiWidgets.drawButton(gc, exit);
    }

    private void drawPickCat(GraphicsContext gc, int w, int h) {
        Draw.round(gc, 40, 30, w - 80, h - 90, 24, Color.rgb(40, 28, 44, 170 / 255.0));
        gc.setFont(Font.font("System", FontWeight.BOLD, 30));
        gc.setFill(Palette.WHITE_SOFT_JFX);
        String t = "Кого позовёте жить?";
        double tw = textWidth(gc, t);
        gc.fillText(t, w / 2f - tw / 2, 84);

        Appearance[] apps = Appearance.values();
        float cardW = 210, cardH = 292, gap = 40;
        float startX = w / 2f - (apps.length * cardW + (apps.length - 1) * gap) / 2f;
        float cardY = 110;
        for (int i = 0; i < apps.length; i++) {
            Appearance ap = apps[i];
            float x = startX + i * (cardW + gap);
            boolean sel = selectedAppearance == ap;
            Color card = sel ? Color.rgb(255, 250, 245, 240 / 255.0) : Color.rgb(255, 250, 245, 150 / 255.0);
            Draw.roundOutlined(gc, x, cardY, cardW, cardH, 20, card, sel ? Palette.PINK_DARK_JFX : Color.rgb(0xC8, 0xB4, 0xC8, 1));

            Cat preview = new Cat();
            preview.appearance = ap;
            preview.x = x + cardW / 2f;
            preview.y = cardY + 160;
            preview.showFace(Cat.Face.HAPPY, 99);
            preview.animTime = animT;
            CatRenderer.draw(gc, preview, CatState.SIT, animT);

            gc.setFont(Font.font("System", FontWeight.BOLD, 17));
            gc.setFill(Palette.TEXT_JFX);
            String name = ap.displayName + " кот";
            double nw = textWidth(gc, name);
            gc.fillText(name, x + cardW / 2f - nw / 2, cardY + 218);

            gc.setFont(Font.font("System", FontWeight.NORMAL, 12));
            gc.setFill(Palette.TEXT_SOFT_JFX);
            String desc = switch (i) {
                case 0 -> "активный непоседа";
                case 1 -> "мистер спокойствие";
                default -> "везде сунет нос";
            };
            double dw = textWidth(gc, desc);
            gc.fillText(desc, x + cardW / 2f - dw / 2, cardY + 238);

            var selBtn = new UiWidgets.Button(sel ? "Выбран" : "Выбрать", x + 20, cardY + cardH - 44, cardW - 40, 36, () -> selectedAppearance = ap);
            if (sel) selBtn.iconId = "star";
            selBtn.toggleSelected = sel;
            buttons.add(selBtn);
            UiWidgets.drawButton(gc, selBtn);
        }

        gc.setFont(Font.font("System", FontWeight.BOLD, 17));
        gc.setFill(Palette.WHITE_SOFT_JFX);
        gc.fillText("Характер кота:", w / 2f - 76, 456);
        Personality[] pers = Personality.values();
        float pw = 150, ph2 = 44;
        float px = w / 2f - (pers.length * pw + (pers.length - 1) * 12) / 2f;
        for (int i = 0; i < pers.length; i++) {
            Personality p = pers[i];
            var pb = new UiWidgets.Button(p.displayName, px + i * (pw + 12), 470, pw, ph2, () -> selectedPersonality = p);
            pb.toggleSelected = selectedPersonality == p;
            pb.scale = 0.85f;
            buttons.add(pb);
            UiWidgets.drawButton(gc, pb);
        }
        gc.setFont(Font.font("System", FontWeight.NORMAL, 13));
        gc.setFill(Palette.alpha(Palette.WHITE_SOFT_JFX, 210 / 255.0));
        String desc = selectedPersonality.description;
        double dw = textWidth(gc, desc);
        gc.fillText(desc, w / 2f - dw / 2, 538);

        var back = new UiWidgets.Button("← Назад", 60, h - 64, 140, 42, () -> screen = 0);
        var next = new UiWidgets.Button("Далее →", w - 220, h - 64, 150, 42, () -> { screen = 2; catNameInput = ""; });
        buttons.add(back);
        buttons.add(next);
        UiWidgets.drawButton(gc, back);
        UiWidgets.drawButton(gc, next);
    }

    private void drawNameEntry(GraphicsContext gc, int w, int h) {
        Draw.round(gc, w / 2f - 260, 90, 520, 440, 24, Color.rgb(40, 28, 44, 175 / 255.0));
        gc.setFont(Font.font("System", FontWeight.BOLD, 28));
        gc.setFill(Palette.WHITE_SOFT_JFX);
        String t = "Как назовёте кота?";
        double tw = textWidth(gc, t);
        gc.fillText(t, w / 2f - tw / 2, 150);

        Draw.roundOutlined(gc, w / 2f - 200, 180, 400, 54, 16, Color.rgb(255, 250, 245, 235 / 255.0), Palette.PINK_DARK_JFX);
        gc.setFont(Font.font("System", FontWeight.BOLD, 22));
        gc.setFill(Palette.TEXT_JFX);
        String shown = catNameInput + (cursorBlink < 0.3f ? "|" : " ");
        gc.fillText(shown, w / 2f - 184, 216);

        gc.setFont(Font.font("System", FontWeight.NORMAL, 12));
        gc.setFill(Palette.TEXT_SOFT_JFX);
        String hint = "Печатайте с клавиатуры · имя можно оставить пустым";
        double hw = textWidth(gc, hint);
        gc.fillText(hint, w / 2f - hw / 2, 252);

        Cat preview = new Cat();
        preview.appearance = selectedAppearance;
        preview.x = w / 2f;
        preview.y = 420;
        preview.showFace(Cat.Face.LOVE, 99);
        preview.worn.add(Cat.Accessory.HAT_SANTA);
        preview.animTime = animT;
        CatRenderer.draw(gc, preview, CatState.SIT, animT);

        gc.setFont(Font.font("System", FontWeight.BOLD, 17));
        gc.setFill(Palette.WHITE_SOFT_JFX);
        String shownName = catNameInput.isBlank() ? "Мурзик" : catNameInput;
        double snw = textWidth(gc, shownName);
        gc.fillText(shownName, w / 2f - snw / 2, 468);

        gc.setFont(Font.font("System", FontWeight.NORMAL, 13));
        gc.setFill(Palette.alpha(Palette.WHITE_SOFT_JFX, 190 / 255.0));
        String line = selectedAppearance.displayName + " · " + selectedPersonality.displayName;
        double lw = textWidth(gc, line);
        gc.fillText(line, w / 2f - lw / 2, 490);

        var back = new UiWidgets.Button("← Назад", 60, h - 64, 140, 42, () -> screen = 1);
        var start = new UiWidgets.Button("Позвать кота!", w - 250, h - 64, 180, 46, this::startNewGame);
        start.iconId = "heart";
        buttons.add(back);
        buttons.add(start);
        UiWidgets.drawButton(gc, back);
        UiWidgets.drawButton(gc, start);
    }

    private void trackHover(MouseEvent e) {
        for (var b : buttons) b.hovered = b.contains(e.getX(), e.getY());
        canvas.setCursor(buttons.stream().anyMatch(b -> b.hovered) ? javafx.scene.Cursor.HAND : javafx.scene.Cursor.DEFAULT);
    }

    private void handleClick(MouseEvent e) {
        SoundManager.play("click");
        for (var b : buttons) {
            if (b.enabled && b.contains(e.getX(), e.getY())) { b.onClick.run(); return; }
        }
    }

    private void handleKey(javafx.scene.input.KeyEvent e) {
        if (screen != 2) return;

        if (e.getCode() == KeyCode.BACK_SPACE) {
            if (!catNameInput.isEmpty()) {
                catNameInput = catNameInput.substring(0, catNameInput.length() - 1);
            }
            e.consume();
            return;
        }

        String c = e.getText();

        if (c != null && !c.isEmpty()
                && c.matches("[A-Za-zА-Яа-яЁё0-9 ]")
                && catNameInput.length() < 14) {
            catNameInput += c;
        }
    }

    private void continueGame() {
        try { SaveManager.load(scene); } catch (Exception e) {
            e.printStackTrace();
            System.err.println("ОШИБКА ЗАГРУЗКИ СОХРАНЕНИЯ: " + e.getMessage());
            return;
        }
        SoundManager.setEnabled(scene.settings.sound);
        SoundManager.setMusicEnabled(scene.settings.music);
        if (menuTimer != null) menuTimer.stop();
        startGame.run();
    }

    private void deleteSave() { SaveManager.delete(); hasSave = false; }

    private void startNewGame() {
        String name = catNameInput.isBlank() ? "Мурзик" : catNameInput.trim();
        scene.newGame(name, selectedAppearance, selectedPersonality);
        SoundManager.setEnabled(scene.settings.sound);
        SoundManager.setMusicEnabled(scene.settings.music);
        if (menuTimer != null) menuTimer.stop();
        startGame.run();
    }
}