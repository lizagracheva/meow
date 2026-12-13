package catgame.ui;

import catgame.core.GameConfig;
import catgame.gfx.Draw;
import catgame.gfx.FurnitureRenderer;
import catgame.gfx.Palette;
import catgame.model.GameState;
import catgame.world.Apartment;
import catgame.world.FurnitureType;
import catgame.world.PlacedItem;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.ArrayList;
import java.util.List;

public class EditMode {
    private final GameState gs;
    public boolean active = false;
    private PlacedItem dragged = null;
    private float dragOffX, dragOffY;
    private final List<UiWidgets.Button> stockButtons = new ArrayList<>();
    private UiWidgets.Button doneBtn, removeBtn, deleteBtn;
    private PlacedItem selected = null;
    private FurnitureType pendingType = null;
    private float hoverPulse = 0;

    public EditMode(GameState gs) { this.gs = gs; }

    public void toggle() {
        active = !active;
        if (active) {
            gs.editMode = true;
            gs.addToast("🛋", "Режим обустройства: ЛКМ — двигать, ПКМ — убрать на склад");
        } else {
            gs.editMode = false;
            pendingType = null;
            dragged = null;
            selected = null;
        }
    }

    public void draw(GraphicsContext gc, int w, int h, float t) {
        if (!active) return;
        float ph = 150;
        UiWidgets.panel(gc, 0, h - ph, w, ph);
        gc.setFont(Font.font("System", FontWeight.BOLD, 18));
        gc.setFill(Palette.TEXT_JFX);
        gc.fillText("Склад — выберите предмет и поставьте его в квартиру", 20, h - ph + 28);
        stockButtons.clear();
        float x = 20, y = h - ph + 40;
        var entries = stockEntries();
        for (var e : entries) {
            var b = new UiWidgets.Button(e.type.displayName + " ×" + e.count, x, y, 118, 56, () -> pendingType = e.type);
            b.toggleSelected = pendingType == e.type;
            stockButtons.add(b);
            UiWidgets.drawButton(gc, b);
            x += 124;
            if (x > w - 320) break;
        }
        if (entries.isEmpty()) {
            gc.setFont(Font.font("System", FontWeight.NORMAL, 14));
            gc.setFill(Palette.TEXT_SOFT_JFX);
            gc.fillText("Склад пуст — купите мебель и декор в магазине 🛒", 24, h - ph + 70);
        }

        // Кнопки управления выбранным предметом — в правом углу панели
        removeBtn = new UiWidgets.Button("📦 На склад", w - 290, h - ph + 40, 130, 56, this::removeSelected);
        removeBtn.enabled = selected != null;
        UiWidgets.drawButton(gc, removeBtn);

        deleteBtn = new UiWidgets.Button("🗑 Удалить", w - 150, h - ph + 40, 130, 56, this::deleteSelected);
        deleteBtn.enabled = selected != null;
        UiWidgets.drawButton(gc, deleteBtn);

        doneBtn = new UiWidgets.Button("✔ Готово", w - 150, h - ph + 40, 130, 56, this::toggle);
        // doneBtn рисуем только если ничего не выбрано
        if (selected == null) UiWidgets.drawButton(gc, doneBtn);
    }

    public void drawWorld(GraphicsContext gc, int w, int h) {
        if (!active) return;
        hoverPulse += 0.05f;

        // Рамки комнат
        gc.setLineWidth(3f);
        gc.setFont(Font.font("System", FontWeight.BOLD, 16));
        for (Apartment.Room r : Apartment.Room.values()) {
            var b = r.bounds();
            gc.setStroke(Color.color(0x8A / 255.0, 0x5A / 255.0, 0x6A / 255.0, 150 / 255.0));
            gc.strokeRect(b.x, b.y, b.width, b.height);
            gc.setFill(Color.color(0x8A / 255.0, 0x5A / 255.0, 0x6A / 255.0, 180 / 255.0));
            gc.fillText(r.displayName, b.x + 16, b.y + 30);
        }

        // Подсветка выбранного предмета
        if (selected != null) {
            var b = selected.bounds();
            float pulse = 0.5f + 0.5f * (float) Math.sin(hoverPulse * 3);
            gc.setStroke(Color.color(0xF5 / 255.0, 0xA8 / 255.0, 0xC7 / 255.0, 0.6f + pulse * 0.4f));
            gc.setLineWidth(4f);
            gc.setLineDashes(10, 6);
            gc.strokeRect(b.getMinX() - 6, b.getMinY() - 6, b.getWidth() + 12, b.getHeight() + 12);
            gc.setLineDashes();

            // Название предмета над ним
            gc.setFont(Font.font("System", FontWeight.BOLD, 13));
            gc.setFill(Color.color(1, 1, 1, 0.9));
            String name = selected.type.displayName;
            double nw = new javafx.scene.text.Text(name).getLayoutBounds().getWidth();
            gc.fillRoundRect(selected.x - nw / 2 - 8, selected.y - selected.type.h - 30, nw + 16, 22, 6, 6);
            gc.setFill(Palette.TEXT_JFX);
            gc.setTextAlign(javafx.scene.text.TextAlignment.CENTER);
            gc.fillText(name, selected.x, selected.y - selected.type.h - 14);
            gc.setTextAlign(javafx.scene.text.TextAlignment.LEFT);
        }
    }

    public PlacedItem dragged() { return dragged; }

    private void removeSelected() {
        if (selected == null) return;
        gs.inv.addFurniture(selected.type.name(), 1);
        gs.apartment.items.remove(selected);
        gs.addToast("📦", selected.type.displayName + " убран на склад");
        gs.soundQueue.add("pop");
        selected = null;
    }

    private void deleteSelected() {
        if (selected == null) return;
        gs.apartment.items.remove(selected);
        gs.addToast("🗑", selected.type.displayName + " удалён");
        gs.soundQueue.add("pop");
        selected = null;
    }

    private record StockEntry(FurnitureType type, int count) {}

    private List<StockEntry> stockEntries() {
        List<StockEntry> out = new ArrayList<>();
        for (var e : gs.inv.furnitureStock.entrySet()) {
            if (e.getValue() > 0) {
                try { out.add(new StockEntry(FurnitureType.valueOf(e.getKey()), e.getValue())); }
                catch (IllegalArgumentException ignored) {}
            }
        }
        for (var e : gs.inv.items.entrySet()) {
            if (e.getValue() > 0) {
                try { out.add(new StockEntry(FurnitureType.valueOf(e.getKey()), e.getValue())); }
                catch (IllegalArgumentException ignored) {}
            }
        }
        return out;
    }

    public boolean onClickWorld(float wx, float wy, int screenW, int screenH) {
        if (pendingType != null) {
            if (wy < GameConfig.FLOOR_TOP && !pendingType.wall) return true;
            PlacedItem p = new PlacedItem(pendingType, wx, wy);
            if (pendingType.wall) p.y = wy;
            gs.apartment.items.add(p);
            gs.inv.takeFurniture(pendingType.name());
            gs.inv.addItemRemove(pendingType.name());
            gs.soundQueue.add("pop");
            gs.addToast("📦", pendingType.displayName + " установлен!");
            gs.addXp(4, "обустройство");
            if (gs.inv.furnitureCount(pendingType.name()) <= 0 && gs.inv.itemCount(pendingType.name()) <= 0) {
                pendingType = null;
            }
            selected = p;
            return true;
        }
        PlacedItem hit = gs.apartment.itemAt(wx, wy);
        if (hit != null) {
            selected = hit;
            dragged = hit;
            dragOffX = wx - hit.x;
            dragOffY = wy - hit.y;
            return true;
        }
        selected = null;
        return false;
    }

    public boolean onRightClickWorld(float wx, float wy) {
        if (!active) return false;
        PlacedItem hit = gs.apartment.itemAt(wx, wy);
        if (hit != null) {
            gs.inv.addFurniture(hit.type.name(), 1);
            gs.apartment.items.remove(hit);
            gs.addToast("📦", hit.type.displayName + " убран на склад");
            gs.soundQueue.add("pop");
            if (selected == hit) selected = null;
            return true;
        }
        return false;
    }

    public boolean onClickScreen(float sx, float sy, int w, int h) {
        if (!active) return false;
        for (var b : stockButtons) if (b.contains(sx, sy)) { b.onClick.run(); gs.soundQueue.add("click"); return true; }
        if (doneBtn != null && doneBtn.contains(sx, sy) && selected == null) { toggle(); return true; }
        if (removeBtn != null && removeBtn.contains(sx, sy) && selected != null) { removeSelected(); return true; }
        if (deleteBtn != null && deleteBtn.contains(sx, sy) && selected != null) { deleteSelected(); return true; }
        return false;
    }

    public void onDrag(float wx, float wy) {
        if (dragged != null) {
            dragged.x = Math.max(30, Math.min(GameConfig.WORLD_W - 30, wx - dragOffX));
            dragged.y = Math.max(GameConfig.FLOOR_TOP + (dragged.type.wall ? 40 : 10),
                    Math.min(GameConfig.WORLD_H - 10, wy - dragOffY));
        }
    }

    public void onRelease() { dragged = null; }

    public void drawPendingPreview(GraphicsContext gc, float wx, float wy, float t) {
        if (pendingType == null) return;
        gc.save();
        gc.setFill(Color.color(0xF5 / 255.0, 0xA8 / 255.0, 0xC7 / 255.0, 70 / 255.0));
        var p = new PlacedItem(pendingType, wx, wy);
        p.variant = 0;
        var b = p.bounds();
        gc.fillRect(b.getMinX(), b.getMinY(), b.getWidth(), b.getHeight());
        FurnitureRenderer.draw(gc, gs, p, t);
        gc.restore();
    }
}