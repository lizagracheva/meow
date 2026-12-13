package catgame.ui;
import catgame.save.SaveManager;
import java.io.IOException;
import catgame.ai.CatState;
import catgame.core.GameConfig;
import catgame.gfx.*;
import catgame.model.GameState;
import catgame.save.SaveManager;
import catgame.sound.SoundManager;
import catgame.world.Apartment;
import catgame.world.PlacedItem;
import javafx.animation.AnimationTimer;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.util.ArrayList;

public class GameWindow {
    private Stage stage;
    private Canvas canvas;
    private GraphicsContext gc;
    private final GameState gs;
    private final GameUI ui;
    private final EditMode edit;
    private final WandMinigame wand;
    private final TidyMinigame tidy;
    private final Particles particles = new Particles();
    private AnimationTimer gameLoop;
    private long lastFrame = System.nanoTime();
    private float globalT = 0;
    private float autosave = 0;

    private float camScale = 1f, camX = 0, camY = 0;
    private float mouseWX, mouseWY;
    private boolean mouseInside = false;

    private final Runnable backToMenu;

    public GameWindow(GameState gs, Runnable backToMenu) {
        this.gs = gs;
        this.backToMenu = backToMenu;
        this.edit = new EditMode(gs);
        this.wand = new WandMinigame(gs);
        this.tidy = new TidyMinigame(gs);
        this.ui = new GameUI(gs,
                edit::toggle,
                () -> { if (!edit.active && !wand.active) tidy.start(); },
                wand::start,
                () -> saveAndExit());

        canvas = new Canvas(GameConfig.WORLD_W, GameConfig.WORLD_H);
        gc = canvas.getGraphicsContext2D();
        gc.setImageSmoothing(true);

        canvas.setOnMousePressed(this::handleMouseClick);
        canvas.setOnMouseMoved(this::handleMouseMove);
        canvas.setOnMouseDragged(this::handleMouseDrag);
        canvas.setOnMouseReleased(e -> edit.onRelease());
        canvas.setOnScroll(e -> ui.onWheel((int) e.getDeltaY()));
    }

    public void show(Stage stage) {
        this.stage = stage;
        StackPane root = new StackPane(canvas);

        canvas.widthProperty().bind(root.widthProperty());
        canvas.heightProperty().bind(root.heightProperty());

        Scene scene = new Scene(root, 1280, 800);
        scene.setFill(Color.web("#2E2430"));
        stage.setScene(scene);
        stage.setTitle("МяуДом — симулятор кота");
        stage.setMinWidth(1000);
        stage.setMinHeight(660);
        stage.setOnCloseRequest(event -> {
            try {
                SaveManager.save(gs);
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
        stage.show();
        canvas.requestFocus();
        startLoop();
    }

    private void saveAndExit() {
        try { SaveManager.save(gs); } catch (Exception ex) { System.err.println("Не удалось сохранить: " + ex.getMessage()); }
        if (gameLoop != null) gameLoop.stop();
        backToMenu.run();
    }

    private void startLoop() {
        gameLoop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                long nanoNow = System.nanoTime();
                float dt = Math.min(0.05f, (nanoNow - lastFrame) / 1_000_000_000f);
                lastFrame = nanoNow;
                update(dt);
                render();
            }
        };
        gameLoop.start();
    }

    private void update(float dt) {
        globalT += dt;
        wand.update(dt);
        tidy.update(dt);
        if (wand.active) wand.setTip(mouseWX, mouseWY - 30);

        if (gs.cat.heldByPlayer && mouseInside && !edit.active) {
            gs.cat.x = mouseWX;
            gs.cat.y = Math.max(GameConfig.FLOOR_TOP + 60, mouseWY - 40);
        }

        if (!edit.active) {
            gs.step(dt);
        } else {
            gs.time.update(dt * 0.02f, dt);
            gs.cat.updateAnim(dt);
        }

        for (var s : gs.spawnQueue) particles.spawn(s.kind, s.x, s.y);
        gs.spawnQueue.clear();
        particles.update(dt);

        for (var s : gs.soundQueue) SoundManager.play(s);
        gs.soundQueue.clear();

        if (gs.cat.purring && Math.random() < dt * 1.2f) particles.spawn("note", gs.cat.x + 20, gs.cat.y - 70);
        if (gs.brain.state == CatState.SLEEP && Math.random() < dt * 0.9f)
            particles.spawn("zzz", gs.cat.x + 26, gs.cat.y - 50);

        autosave += dt;
        if (autosave > 5) {
            autosave = 0;
            try {
                SaveManager.save(gs);
                System.out.println("АВТОСОХРАНЕНИЕ УСПЕШНО");
            } catch (Exception e) {
                System.err.println("ОШИБКА АВТОСОХРАНЕНИЯ:");
                e.printStackTrace();
            }
        }
    }

    private void render() {
        int w = (int) canvas.getWidth();
        int h = (int) canvas.getHeight();

        camScale = Math.min(w / (float) GameConfig.WORLD_W, h / (float) GameConfig.WORLD_H);
        camX = (w - GameConfig.WORLD_W * camScale) / 2f;
        camY = (h - GameConfig.WORLD_H * camScale) / 2f;

        gc.setFill(Color.web("#3A2C3A"));
        gc.fillRect(0, 0, w, h);

        gc.save();
        gc.translate(camX, camY);
        gc.scale(camScale, camScale);

        drawWorld();

        gc.restore();

        ui.draw(gc, w, h);
        edit.draw(gc, w, h, globalT);
        wand.drawHud(gc, w, h);
        tidy.drawHud(gc, w, h);

        if (!edit.active && !wand.active && !tidy.active && ui.panel() == GameUI.Panel.NONE && !ui.catMenuVisible) {
            gc.setFont(Font.font("System", FontWeight.NORMAL, 12));
            gc.setFill(Color.rgb(255, 252, 247, 130 / 255.0));
            if (gs.cat.heldByPlayer) {
                gc.fillText("Кот на руках · кликните по полу, чтобы опустить", 14, h - 12);
            } else {
                gc.fillText("ЛКМ — действия · ПКМ по полу — позвать кота", 14, h - 12);
            }
        }
    }

    private void drawWorld() {
        for (Apartment.Room r : Apartment.Room.values()) RoomRenderer.draw(gc, r, gs.time, gs.settings.newYearTheme);
        RoomRenderer.drawDividers(gc);

        for (PlacedItem p : gs.apartment.items) {
            if (p.type.wall) FurnitureRenderer.draw(gc, gs, p, globalT);
        }

        for (PlacedItem p : gs.apartment.items) {
            if (!p.type.wall && p.type == catgame.world.FurnitureType.RUG) FurnitureRenderer.draw(gc, gs, p, globalT);
        }

        var floorItems = new ArrayList<PlacedItem>();
        for (PlacedItem p : gs.apartment.items) if (!p.type.wall && p.type != catgame.world.FurnitureType.RUG) floorItems.add(p);
        floorItems.sort((a, b) -> Float.compare(a.y, b.y));

        boolean catDrawn = false;
        float catSortY = gs.cat.sortY();
        for (PlacedItem p : floorItems) {
            if (!catDrawn && catSortY <= p.y && !gs.cat.heldByPlayer) {
                drawCat();
                catDrawn = true;
            }
            FurnitureRenderer.draw(gc, gs, p, globalT);
        }
        if (!catDrawn) drawCat();

        tidy.draw(gc, globalT);
        wand.drawWorld(gc);
        particles.draw(gc);
        Lighting.apply(gc, gs, globalT);

        if (edit.active) {
            gc.setFill(Color.rgb(60, 40, 60, 40 / 255.0));
            gc.fillRect(0, 0, GameConfig.WORLD_W, GameConfig.WORLD_H);
        }

        if (edit.active) edit.drawPendingPreview(gc, mouseWX, mouseWY, globalT);
    }

    private void drawCat() {
        float cy = gs.cat.renderY();
        CatRenderer.draw(gc, gs.cat, gs.brain.state, globalT);

        if (gs.brain.showBubble()) {
            gc.setFont(Font.font("System", FontWeight.BOLD, 13));
            String text = gs.brain.bubbleText;
            double tw = new javafx.scene.text.Text(text).getLayoutBounds().getWidth();
            float bx = (float) Math.max(24, Math.min(GameConfig.WORLD_W - tw - 40, gs.cat.x + 20));
            float by = (float) Math.max(90, cy - 112);
            Draw.roundOutlined(gc, bx - 8, by - 22, (float)(tw + 20), 30, 12,
                    Color.rgb(255, 252, 247, 235 / 255.0), Palette.PANEL_BORDER_JFX);
            gc.setFill(Palette.TEXT_JFX);
            gc.fillText(text, bx + 2, by);

            gc.setFill(Color.rgb(255, 252, 247, 235 / 255.0));
            gc.fillPolygon(
                    new double[]{bx + 6, bx + 16, bx + 2},
                    new double[]{by + 8, by + 8, by + 20},
                    3
            );
        }

        if (!gs.cat.heldByPlayer) {
            String st = switch (gs.brain.state) {
                case SLEEP -> "crescent";
                case EAT -> "feed";
                case WASH -> "wash";
                case GROOM -> "clean";
                case PLAY_TOY -> "fun";
                case ASK_FOOD, ASK_PLAY -> "alert";
                default -> null;
            };

            if (st != null) {
                float bx = gs.cat.x + 8 + (float) Math.sin(globalT * 2.5) * 3;
                float by = cy - 96;

                Draw.circle(gc, bx, by, 15, Color.rgb(255, 252, 247, 220 / 255.0));

                if (st.equals("alert")) {
                    gc.setFont(Font.font("System", FontWeight.BOLD, 18));
                    gc.setFill(Palette.BAD_JFX);
                    gc.fillText("!", bx - 4, by + 6);
                } else {
                    Draw.icon(gc, st, bx, by, 16, Palette.TEXT_JFX);
                }
            }
        }
    }

    private void handleMouseClick(MouseEvent e) {
        if (e.isPrimaryButtonDown()) handleClick(e.getX(), e.getY());
        else if (e.isSecondaryButtonDown()) {
            if (edit.active) {
                float wx = (float) ((e.getX() - camX) / camScale);
                float wy = (float) ((e.getY() - camY) / camScale);
                if (edit.onRightClickWorld(wx, wy)) return;
            }
            handleRightClick(e.getX(), e.getY());
        }
    }

    private void handleMouseMove(MouseEvent e) {
        trackMouse(e.getX(), e.getY());
    }

    private void handleMouseDrag(MouseEvent e) {
        trackMouse(e.getX(), e.getY());
        if (edit.active && edit.dragged() != null) edit.onDrag(mouseWX, mouseWY);
    }

    private void trackMouse(double sx, double sy) {
        mouseWX = (float) ((sx - camX) / camScale);
        mouseWY = (float) ((sy - camY) / camScale);
        mouseInside = true;
        ui.onMove(sx, sy);

        if (!edit.active && !wand.active && overCat(mouseWX, mouseWY)) {
            canvas.setCursor(javafx.scene.Cursor.HAND);
        } else {
            canvas.setCursor(javafx.scene.Cursor.DEFAULT);
        }
    }

    private boolean overCat(float wx, float wy) {
        float dx = wx - gs.cat.x, dy = wy - (gs.cat.y - 35);
        return Math.hypot(dx, dy) < 75;
    }

    private void handleClick(double sx, double sy) {
        if (ui.onClick(sx, sy)) return;

        float wx = (float) ((sx - camX) / camScale);
        float wy = (float) ((sy - camY) / camScale);

        if (edit.active) {
            if (edit.onClickScreen((int) sx, (int) sy, (int) canvas.getWidth(), (int) canvas.getHeight())) return;
            edit.onClickWorld(wx, wy, (int) canvas.getWidth(), (int) canvas.getHeight());
            return;
        }

        if (tidy.active && tidy.onClickWorld(wx, wy)) return;
        if (wand.active) return;

        if (gs.cat.heldByPlayer) {
            gs.brain.dropCat(wx, Math.max(GameConfig.FLOOR_TOP + 40, wy));
            return;
        }

        if (overCat(wx, wy)) {
            ui.openCatMenu(sx, sy, (int) canvas.getWidth(), (int) canvas.getHeight());
            return;
        }

        PlacedItem item = gs.apartment.itemAt(wx, wy);
        if (item != null) {
            clickItem(item);
            return;
        }

        if (wy > GameConfig.FLOOR_TOP) {
            gs.brain.interactCall(wx, wy);
        }
    }

    private void handleRightClick(double sx, double sy) {
        if (edit.active || wand.active || tidy.active) return;
        float wx = (float) ((sx - camX) / camScale);
        float wy = (float) ((sy - camY) / camScale);
        if (wy > GameConfig.FLOOR_TOP) gs.brain.interactCall(wx, wy);
    }

    private void clickItem(PlacedItem item) {
        switch (item.type) {
            case BOWL -> {
                if (gs.bowlFood == null) {
                    if (gs.inv.foodCount(gs.selectedFood) > 0) gs.feedBowl();
                    else gs.addToast("🛒", gs.selectedFood.displayName + " нет в запасе — купите в магазине");
                } else gs.addToast("🍽", "В миске уже есть " + gs.bowlFood.displayName);
            }
            case TOY_WAND -> {
                if (gs.brain.canStartPlayMinigame()) wand.start();
                else gs.addToast("😴", "Кот устал или спит — поиграем позже!");
            }
            case TOY_BALL, TOY_MOUSE, TOY_LASER, TOY_TUNNEL -> {
                gs.brain.goToExternal(item, catgame.ai.Activity.PLAY_WITH);
                gs.habits.count(gs.habits.toys, item.type.name(), 1);
                gs.addToast("🧶", gs.cat.name + " побежал играть с " + item.type.displayName);
                gs.soundQueue.add("pop");
            }
            case BOX -> {
                gs.brain.goToExternal(item, catgame.ai.Activity.HIDE_IN);
                gs.addToast("📦", gs.cat.name + " залез в коробку!");
            }
            case SCRATCHER -> {
                gs.brain.goToExternal(item, catgame.ai.Activity.SCRATCH_AT);
                gs.addToast("🐾", gs.cat.name + " точит когти!");
            }
            case BATHTUB -> {
                if (gs.brain.interactWash()) gs.addToast("🧼", gs.cat.name + " отправился купаться!");
            }
            case CATBED, SOFA, BED -> {
                gs.brain.goToExternal(item, catgame.ai.Activity.SLEEP);
                gs.addToast("😴", gs.cat.name + " устраивается поспать…");
            }
            default -> {
                String desc = itemDescription(item);
                if (desc != null) gs.addToast("💡", item.type.displayName + ": " + desc);
            }
        }
    }

    private String itemDescription(PlacedItem item) {
        var f = item.type.features;
        if (f.contains(catgame.world.FurnitureType.Feature.CLIMB)) return "кот может забраться наверх";
        if (f.contains(catgame.world.FurnitureType.Feature.HIDE)) return "кот может спрятаться внутри";
        if (f.contains(catgame.world.FurnitureType.Feature.WATCH)) return "кот любит наблюдать отсюда";
        if (f.contains(catgame.world.FurnitureType.Feature.SLEEP_SPOT)) return "удобное место для сна";
        if (f.contains(catgame.world.FurnitureType.Feature.PLAYABLE)) return "кот может играть с этим";
        if (f.contains(catgame.world.FurnitureType.Feature.INTEREST)) return "кот проявляет интерес";
        return "красивый предмет интерьера";
    }
}