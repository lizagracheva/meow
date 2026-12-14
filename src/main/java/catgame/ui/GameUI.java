package catgame.ui;

import catgame.ai.CatState;
import catgame.core.GameConfig;
import catgame.gfx.CatRenderer;
import catgame.gfx.Draw;
import catgame.gfx.FurnitureRenderer;
import catgame.gfx.Palette;
import catgame.model.*;
import catgame.world.FurnitureType;
import catgame.world.PlacedItem;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import javafx.scene.text.Text;
import java.util.ArrayList;
import java.util.List;

/**
 * Весь игровой интерфейс поверх квартиры: HUD, контекстное меню кота,
 * панели (магазин, гардероб, задания, котик, настройки), уведомления.
 * Рисуется и обрабатывает клики в экранных координатах.
 */
public class GameUI {
    private static final Logger SHOP_LOG = LoggerFactory.getLogger(GameUI.class);
    private double measureTextWidth(String value) {
        Text text = new Text(value);
        text.setFont(Font.font("System", FontWeight.NORMAL, 14));
        return text.getLayoutBounds().getWidth();
    }
    public enum Panel { NONE, SHOP, WARDROBE, QUESTS, CATINFO, SETTINGS, GIFT }
    private Panel panel = Panel.NONE;
    private String shopTab = "Еда";

    private final List<UiWidgets.IconButton> sideButtons = new ArrayList<>();
    private final List<UiWidgets.Button> panelButtons = new ArrayList<>();

    public boolean catMenuVisible = false;
    private double catMenuX, catMenuY;
    private final List<UiWidgets.Button> catMenuItems = new ArrayList<>();

    public String hoverHint = "";
    private UiWidgets.IconButton menuBtn, editBtn, tidyBtn, giftBtn;
    private UiWidgets.Button closePanelBtn;

    private final GameState gs;
    private final Runnable requestEdit;
    private final Runnable requestTidy;
    private final Runnable requestWand;
    private final Runnable requestMenu;
    private final Runnable requestSaveAndMenu;

    private double questScroll = 0;
    private double questMaxScroll = 0;

    public GameUI(GameState gs, Runnable requestEdit, Runnable requestTidy,
                  Runnable requestWand, Runnable requestMenu) {
        this.gs = gs;
        this.requestEdit = requestEdit;
        this.requestTidy = requestTidy;
        this.requestWand = requestWand;
        this.requestMenu = requestMenu;
        this.requestSaveAndMenu = requestMenu;
    }

    public Panel panel() { return panel; }
    public void closePanel() { panel = Panel.NONE; catMenuVisible = false; }
    public void openPanel(Panel p) { panel = p; catMenuVisible = false; }
    public void debugSetShopTab(String tab) { shopTab = tab; }

    // ================= ОТРИСОВКА =================
    public void draw(GraphicsContext gc, int w, int h) {
        buildButtons(w, h);
        panelButtons.clear();
        drawHud(gc, w, h);
        drawToasts(gc, w, h);
        drawLevelBanner(gc, w, h);
        if (catMenuVisible) drawCatMenu(gc);
        switch (panel) {
            case SHOP -> drawShop(gc, w, h);
            case WARDROBE -> drawWardrobe(gc, w, h);
            case QUESTS -> drawQuests(gc, w, h);
            case CATINFO -> drawCatInfo(gc, w, h);
            case SETTINGS -> drawSettings(gc, w, h);
            case GIFT -> drawGift(gc, w, h);
            default -> {}
        }
        for (var b : sideButtons) UiWidgets.drawIconButton(gc, b, b == giftBtn && gs.events.giftAvailable);
        if (panel != Panel.NONE && closePanelBtn != null) UiWidgets.drawButton(gc, closePanelBtn);
        for (var b : panelButtons) UiWidgets.drawButton(gc, b);
    }

    private void drawHud(GraphicsContext gc, int w, int h) {
        UiWidgets.panel(gc, 12, 10, 208, 74);
        Draw.coin(gc, 34, 26, 9);
        gc.setFont(Font.font("System", FontWeight.BOLD, 16));
        gc.setFill(Palette.TEXT_JFX);
        gc.setTextAlign(TextAlignment.LEFT);
        gc.fillText(String.valueOf(gs.player.coins), 50, 31);
        Draw.icon(gc, "star", 28, 56, 14, Palette.YELLOW_DARK_JFX);
        gc.setFont(Font.font("System", FontWeight.NORMAL, 13));
        gc.setFill(Palette.TEXT_SOFT_JFX);
        gc.fillText("Ур. " + gs.player.level, 44, 60);
        UiWidgets.statBar(gc, 102, 50, 104, 11, 100f * gs.player.xp / gs.player.xpToNext(), Palette.BLUE_DARK_JFX, "");

        UiWidgets.panel(gc, 12, 90, 208, 98);
        gc.setFont(Font.font("System", FontWeight.BOLD, 13));
        gc.setFill(Palette.TEXT_JFX);
        gc.fillText(gs.cat.name, 44, 108);
        Draw.icon(gc, "paw", 27, 104, 13, Palette.PINK_DARK_JFX);

        float[] stats = { 100 - gs.cat.hunger, gs.cat.energy, gs.cat.fun, gs.cat.cleanliness, gs.cat.trust };
        String[] icons = { "food", "energy", "fun", "clean", "heart" };
        for (int i = 0; i < 5; i++) {
            UiWidgets.statBar(gc, 20, 114 + i * 15, 186, 11, stats[i], Palette.barColor(stats[i]), icons[i]);
        }

        double pw = 178;
        double px = w - pw - 12;
        UiWidgets.panel(gc, px, 10, pw, 46);
        gc.setFont(Font.font("System", FontWeight.NORMAL, 11));
        gc.setFill(Palette.TEXT_SOFT_JFX);
        gc.fillText("День " + gs.time.dayCount(), px + 13, 24);
        gc.setFont(Font.font("System", FontWeight.BOLD, 18));
        gc.setFill(Palette.TEXT_JFX);
        gc.fillText(gs.time.clockText(), px + 13, 44);
        gc.setFont(Font.font("System", FontWeight.NORMAL, 13));
        gc.setFill(Palette.TEXT_SOFT_JFX);
        gc.fillText(gs.time.phaseName(), px + 90, 43);

        if (gs.settings.speed > 1) {
            gc.setFont(Font.font("System", FontWeight.BOLD, 12));
            gc.setFill(Palette.PINK_DARK_JFX);
            gc.fillText("×" + gs.settings.speed, px + pw - 30, 43);
        }
    }

    private void drawToasts(GraphicsContext gc, int w, int h) {
        double y = h - 30;
        gc.setFont(Font.font("System", FontWeight.NORMAL, 14));
        for (int i = gs.toasts.size() - 1; i >= 0; i--) {
            Toast t = gs.toasts.get(i);
            String text = t.text;
            double tw = measureTextWidth(text) + 52;
            double x = w - tw - 16;
            double alpha = 230 * t.alpha();
            Draw.round(gc, x, y - 24, tw, 30, 12, Color.rgb(255, 252, 247, alpha / 255.0));
            Draw.icon(gc, toastIconId(t.icon), x + 20, y - 9, 16, Palette.PINK_DARK_JFX);
            gc.setFill(Color.rgb(0x5B, 0x46, 0x57, alpha / 255.0));
            gc.fillText(text, x + 36, y - 4);
            y = Math.max(80, y - 36);
        }
    }

    private static String toastIconId(String emoji) {
        if (emoji == null) return "paw";
        return switch (emoji) {
            case "🍽" -> "feed";
            case "🎁", "📦" -> "gift";
            case "🪙" -> "coin";
            case "🏅", "⭐" -> "star";
            case "🧶", "🎾" -> "fun";
            case "😴" -> "crescent";
            case "🛒" -> "shop";
            case "🎀" -> "wardrobe";
            case "🛋" -> "edit";
            case "🌅" -> "sun";
            case "🍬", "❤️" -> "heart";
            case "🪴", "🌿" -> "sparkle";
            default -> "paw";
        };
    }

    private void drawLevelBanner(GraphicsContext gc, int w, int h) {
        if (gs.levelUpBanner <= 0) return;
        double k = Math.min(1, gs.levelUpBanner / 0.4f);
        double a = Math.min(1, k);
        gc.setFont(Font.font("System", FontWeight.BOLD, 30));
        String s = "⭐ Уровень " + gs.player.level + "! ⭐";
        double tw = measureTextWidth(s);
        double x = w / 2f, y = h * 0.3f - (1 - a) * 30;
        gc.setFill(Color.rgb(255, 252, 247, 0.86 * a));
        Draw.round(gc, x - tw / 2f - 20, y - 34, tw + 40, 48, 16, Color.rgb(255, 252, 247, 0.86 * a));
        gc.setFill(Color.rgb(0x8A, 0x5A, 0x9A, a));
        Draw.textC(gc, s, x, y, Palette.TEXT_JFX);
    }

    // ================= КОНТЕКСТНОЕ МЕНЮ КОТА =================
    public void openCatMenu(double screenX, double screenY, int w, int h) {
        catMenuVisible = true;
        catMenuItems.clear();
        var brain = gs.brain;
        catMenuItems.add(menuItem("heart", "Погладить", () -> brain.interactPet()));
        catMenuItems.add(menuItem("paw", "Почесать ушко", () -> brain.interactScratch()));
        var play = menuItem("fun", "Поиграть (удочка)", () -> {
            if (gs.brain.canStartPlayMinigame()) requestWand.run();
            else gs.addToast("😴", "Кот устал или спит — поиграем позже!");
        });
        play.enabled = gs.brain.canStartPlayMinigame();
        catMenuItems.add(play);
        catMenuItems.add(menuItem("sparkle", "Позвать к себе",
                () -> brain.interactCall(gs.playerAnchorX(), gs.playerAnchorY())));
        var treat = menuItem("gift", "Дать лакомство (" + gs.inv.foodCount(FoodType.TREAT) + ")",
                () -> brain.interactTreat());
        treat.enabled = gs.inv.foodCount(FoodType.TREAT) > 0;
        catMenuItems.add(treat);
        var hold = menuItem("heart", gs.cat.heldByPlayer ? "Отпустить" : "Взять на руки",
                () -> brain.interactHold());
        hold.enabled = gs.cat.heldByPlayer || gs.cat.trust >= GameConfig.TRUST_PICKUP_NEED;
        catMenuItems.add(hold);
        catMenuItems.add(menuItem("clean", "Причесать", () -> brain.interactBrush()));
        catMenuItems.add(menuItem("wash", "Помыть", () -> brain.interactWash()));
        catMenuItems.add(menuItem("quests", "Состояние", () -> openPanel(Panel.CATINFO)));

        double menuW = 218, menuH = catMenuItems.size() * 40 + 44;
        catMenuX = Math.min(Math.max(10, screenX + 12), w - menuW - 10);
        catMenuY = Math.min(Math.max(10, screenY - 20), h - menuH - 10);
        double y = catMenuY + 30;
        for (var b : catMenuItems) {
            b.rect = new javafx.geometry.Rectangle2D(catMenuX + 14, y, b.rect.getWidth(), b.rect.getHeight());
            y += 40;
        }
    }

    private static UiWidgets.Button menuItem(String iconId, String label, Runnable onClick) {
        var b = new UiWidgets.Button(label, 0, 0, 190, 36, onClick);
        b.iconId = iconId;
        return b;
    }

    private void drawCatMenu(GraphicsContext gc) {
        UiWidgets.panel(gc, catMenuX, catMenuY, 218, catMenuItems.size() * 40 + 44);
        gc.setFont(Font.font("System", FontWeight.BOLD, 13));
        gc.setFill(Palette.TEXT_SOFT_JFX);
        String header = gs.cat.name + " · " + gs.cat.personality.displayName;
        gc.fillText(header, catMenuX + 14, catMenuY + 20);
        double y = catMenuY + 30;
        for (var b : catMenuItems) {
            b.rect = new javafx.geometry.Rectangle2D(b.rect.getMinX(), y, b.rect.getWidth(), b.rect.getHeight());
            UiWidgets.drawButton(gc, b);
            y += 40;
        }
    }

    // ================= ПАНЕЛИ =================
    private void drawShop(GraphicsContext gc, int w, int h) {
        double pw = 620, ph = 470;
        double px = (w - pw) / 2f, py = (h - ph) / 2f;
        UiWidgets.panel(gc, px, py, pw, ph);
        Draw.icon(gc, "shop", px + 34, py + 28, 20, Palette.PINK_DARK_JFX);
        UiWidgets.title(gc, "Магазин", px + 52, py + 34);

        String[] tabs = { "Еда", "Игрушки", "Мебель", "Декор", "Для кота" };
        double tx = px + 22;
        panelButtons.clear();
        for (String tab : tabs) {
            var b = new UiWidgets.Button(tab, tx, py + 48, 96, 30, () -> { shopTab = tab; });
            b.toggleSelected = shopTab.equals(tab);
            b.scale = 0.9f;
            panelButtons.add(b);
            tx += 102;
        }

        List<ShopEntry> entries = shopEntries();
        int cols = 4, rows = 3;
        double cellW = (pw - 44) / cols, cellH = 108;
        double gx = px + 22, gy = py + 90;
        for (int i = 0; i < entries.size(); i++) {
            int col = i % cols, row = i / cols;
            if (row >= rows) break;
            ShopEntry e = entries.get(i);
            double cx = gx + col * cellW, cy = gy + row * (cellH + 8);
            drawShopCell(gc, e, cx + 4, cy, cellW - 8, cellH);
        }

        gc.setFont(Font.font("System", FontWeight.NORMAL, 13));
        gc.setFill(Palette.TEXT_SOFT_JFX);
        gc.fillText("Покупки мебели и декора попадают на склад — разместите их в режиме «Обустройство».", px + 22, py + ph - 16);
    }

    private static class ShopEntry {
        String title; int price; String kind; Object ref; String ownedText;
        ShopEntry(String t, int p, String k, Object r, String owned) { title = t; price = p; kind = k; ref = r; ownedText = owned; }
    }

    private List<ShopEntry> shopEntries() {
        List<ShopEntry> out = new ArrayList<>();
        switch (shopTab) {
            case "Еда" -> {
                for (FoodType f : FoodType.values())
                    out.add(new ShopEntry(f.displayName, f.price, "food", f, "в запасе: " + gs.inv.foodCount(f)));
            }
            case "Игрушки" -> {
                for (FurnitureType t : new FurnitureType[]{ FurnitureType.TOY_BALL, FurnitureType.TOY_MOUSE,
                        FurnitureType.TOY_WAND, FurnitureType.TOY_TUNNEL, FurnitureType.TOY_LASER, FurnitureType.BOX })
                    out.add(new ShopEntry(t.displayName, t.price, "item", t, "в запасе: " + gs.inv.itemCount(t.name())));
            }
            case "Мебель" -> {
                for (FurnitureType t : new FurnitureType[]{ FurnitureType.BOWL, FurnitureType.CATBED,
                        FurnitureType.SCRATCHER, FurnitureType.SOFA, FurnitureType.BED, FurnitureType.NIGHTSTAND,
                        FurnitureType.LAMP, FurnitureType.WARDROBE, FurnitureType.FRIDGE, FurnitureType.KTABLE,
                        FurnitureType.BATHTUB, FurnitureType.SINK, FurnitureType.STOVE, FurnitureType.CHAIR,
                        FurnitureType.TOILET, FurnitureType.WASHER, FurnitureType.BASKET })
                    out.add(new ShopEntry(t.displayName, t.price, "furniture", t, "на складе: " + gs.inv.furnitureCount(t.name())));
            }
            case "Декор" -> {
                for (FurnitureType t : new FurnitureType[]{ FurnitureType.RUG, FurnitureType.PLANT,
                        FurnitureType.PAINTING, FurnitureType.AQUARIUM, FurnitureType.TREE, FurnitureType.GARLAND,
                        FurnitureType.TV, FurnitureType.SHELF })
                    out.add(new ShopEntry(t.displayName, t.price, "furniture", t, "на складе: " + gs.inv.furnitureCount(t.name())));
            }
            case "Для кота" -> {
                for (Cat.Accessory a : Cat.Accessory.values()) {
                    if (a.price <= 0) continue;
                    out.add(new ShopEntry(a.displayName, a.price, "acc", a,
                            gs.inv.ownsAccessory(a.name()) ? "куплено" : "аксессуар для кота"));
                }
            }
        }
        return out;
    }

    private void drawShopCell(GraphicsContext gc, ShopEntry e, double x, double y, double w, double h) {
        Draw.roundOutlined(gc, x, y, w, h, 12, Palette.WHITE_SOFT_JFX, Palette.PANEL_BORDER_JFX);
        Draw.round(gc, x + 3, y + h - 44, w - 6, 41, 10, Color.rgb(255, 253, 250, 210 / 255.0));

        if (e.kind.equals("food")) {
            FoodType f = (FoodType) e.ref;
            Draw.icon(gc, "feed", x + w / 2, y + 46, 34, Palette.jfx(f.bowlColor));
            gc.setFont(Font.font("System", FontWeight.BOLD, 12));
            gc.setFill(Palette.TEXT_SOFT_JFX);
            gc.fillText("порция", x + w / 2 - 24, y + 66);
        } else if (e.kind.equals("acc")) {
            Cat acc = new Cat();
            acc.appearance = Appearance.ORANGE;
            acc.worn.add((Cat.Accessory) e.ref);
            acc.showFace(Cat.Face.HAPPY, 99);
            acc.x = 0; acc.y = 0; acc.depthY = 0;
            gc.save();
            gc.translate(x + w / 2 - 20, y + h - 46);
            gc.scale(0.58f, 0.58f);
            CatRenderer.draw(gc, acc, CatState.SIT, 0.5f);
            gc.restore();
        } else {
            FurnitureType t = (FurnitureType) e.ref;
            double s = Math.min((w - 18f) / t.w, (h - 62f) / t.h);
            gc.save();
            gc.translate(x + w / 2 - t.w * s / 2, y + h - 50 - t.h * s);
            gc.scale(s, s);
            var preview = new PlacedItem(t, t.w / 2f, t.h);
            preview.variant = 0;
            FurnitureRenderer.draw(gc, gs, preview, 0.4f);
            gc.restore();
        }

        gc.setFont(Font.font("System", FontWeight.BOLD, 13));
        gc.setFill(Palette.TEXT_JFX);
        String name = e.title.length() > 17 ? e.title.substring(0, 16) + "…" : e.title;
        gc.fillText(name, x + 8, y + h - 28);
        gc.setFont(Font.font("System", FontWeight.NORMAL, 11));
        gc.setFill(Palette.TEXT_SOFT_JFX);
        gc.fillText(e.ownedText, x + 8, y + h - 13);

        boolean affordable = gs.player.coins >= e.price;

        if (e.kind.equals("food")) {
            FoodType f = (FoodType) e.ref;
            boolean isSelected = gs.selectedFood == f;

            // Кнопка "Выбрать"
            var sel = new UiWidgets.Button(isSelected ? "✔" : "Выбрать", x + w - 144, y + 6, 68, 26, () -> {
                gs.selectedFood = f;
                gs.soundQueue.add("pop");
            });
            sel.toggleSelected = isSelected;
            UiWidgets.drawButton(gc, sel);
            panelButtons.add(sel);
        }

// Кнопка "Купить" (сдвигаем правее, если это еда)
        double buyX = e.kind.equals("food") ? x + w - 72 : x + w - 72;
        var buy = new UiWidgets.Button(String.valueOf(e.price), buyX, y + 6, 64, 26, () -> buy(e));
        buy.iconId = "coin";
        buy.enabled = affordable;
        UiWidgets.drawButton(gc, buy);
        panelButtons.add(buy);
    }

    private void buy(ShopEntry e) {
        int price = e.price;
        if (!gs.player.spend(price)) {
            gs.addToast("🪙", "Не хватает монеток!");
            return;
        }
        SHOP_LOG.info("Покупка: {} за {} монет (осталось {})", e.title, price, gs.player.coins);
        switch (e.kind) {
            case "food" -> {
                gs.inv.addFood((FoodType) e.ref, 1);
                gs.addToast(((FoodType) e.ref).icon, "Куплено: " + e.title);
            }
            case "acc" -> {
                gs.inv.grantAccessory(((Cat.Accessory) e.ref).name());
                gs.addToast("🎀", "Куплено: " + e.title + " — смотрите в гардеробе");
            }
            case "item" -> {
                gs.inv.addItem(((FurnitureType) e.ref).name(), 1);
                gs.player.toysBought++;
                gs.addToast("🧶", "Куплено: " + e.title);
            }
            case "furniture" -> {
                FurnitureType t = (FurnitureType) e.ref;
                gs.inv.addFurniture(t.name(), 1);
                if (t.shopTab().equals("Декор")) gs.player.decorBought++;
                else gs.player.furnitureBought++;
                gs.addToast("📦", "Куплено: " + e.title + " (склад)");
            }
        }
        gs.soundQueue.add("coin");
        gs.addXp(2, "покупка");
    }

    private void drawWardrobe(GraphicsContext gc, int w, int h) {
        double pw = 660, ph = 440;
        double px = (w - pw) / 2f, py = (h - ph) / 2f;
        UiWidgets.panel(gc, px, py, pw, ph);
        Draw.icon(gc, "wardrobe", px + 32, py + 28, 20, Palette.PINK_DARK_JFX);
        UiWidgets.title(gc, "Гардероб", px + 50, py + 34);
        gc.setFont(Font.font("System", FontWeight.NORMAL, 13));
        gc.setFill(Palette.TEXT_SOFT_JFX);
        gc.fillText("Оденьте своего любимца — сразу видно на коте!", px + 22, py + 56);

        panelButtons.clear();
        double catX = px + 120, catY = py + ph - 48;
        Cat preview = new Cat();
        preview.appearance = gs.cat.appearance;
        preview.name = gs.cat.name;
        preview.worn.addAll(gs.cat.worn);
        preview.showFace(Cat.Face.HAPPY, 99);
        preview.animTime = gs.cat.animTime;
        preview.x = 0; preview.y = 0; preview.drawYOffset = 0; preview.depthY = 0;
        gc.save();
        gc.translate(catX, catY);
        gc.scale(1.7f, 1.7f);
        CatRenderer.draw(gc, preview, CatState.SIT, gs.cat.animTime);
        gc.restore();

        gc.setFont(Font.font("System", FontWeight.BOLD, 13));
        gc.setFill(Palette.TEXT_JFX);
        String wornText = gs.cat.worn.isEmpty() ? "пока без нарядов" : "надето: " + gs.cat.worn.size() + " шт.";
        gc.fillText(wornText, catX - 60, py + ph - 22);

        double lx = px + 240, lw = pw - 264;
        double y = py + 66;
        for (Cat.Accessory a : Cat.Accessory.values()) {
            boolean owned = gs.inv.ownsAccessory(a.name());
            boolean worn = gs.cat.worn.contains(a);
            Draw.roundOutlined(gc, lx, y, lw, 42, 12,
                    worn ? Color.rgb(0xF5, 0xD9, 0xE6, 1) : Palette.WHITE_SOFT_JFX, Palette.PANEL_BORDER_JFX);
            gc.setFont(Font.font("System", FontWeight.BOLD, 14));
            gc.setFill(worn ? Palette.PINK_DARK_JFX : Palette.TEXT_JFX);
            gc.fillText(a.displayName, lx + 14, y + 20);
            gc.setFont(Font.font("System", FontWeight.NORMAL, 11));
            gc.setFill(Palette.TEXT_SOFT_JFX);
            String status = worn ? "надето" : owned ? "можно надеть" : a.price > 0 ? "купить в магазине" : a.note.replace("— награда", "награда");
            gc.fillText(status, lx + 14, y + 35);
            var b = new UiWidgets.Button(worn ? "Снять" : (owned ? "Надеть" : "—"), lx + lw - 96, y + 8, 84, 27, () -> {
                if (!owned) return;
                if (gs.cat.worn.contains(a)) gs.cat.worn.remove(a);
                else {
                    if (a == Cat.Accessory.COLLAR_RED) gs.cat.worn.remove(Cat.Accessory.COLLAR_GOLD);
                    if (a == Cat.Accessory.COLLAR_GOLD) gs.cat.worn.remove(Cat.Accessory.COLLAR_RED);
                    gs.cat.worn.add(a);
                }
                gs.soundQueue.add("pop");
            });
            b.enabled = owned;
            panelButtons.add(b);
            UiWidgets.drawButton(gc, b);
            y += 50;
        }
    }

    public void onWheel(int notches) {
        if (panel == Panel.QUESTS) {
            questScroll = Math.max(0, Math.min(questMaxScroll, questScroll + notches * 44));
        }
    }

    private void drawQuests(GraphicsContext gc, int w, int h) {
        double pw = 620;
        double ph = Math.min(560, h - 70);
        double px = (w - pw) / 2f, py = (h - ph) / 2f;
        UiWidgets.panel(gc, px, py, pw, ph);
        Draw.icon(gc, "quests", px + 34, py + 28, 20, Palette.PINK_DARK_JFX);
        UiWidgets.title(gc, "Задания", px + 52, py + 34);
        panelButtons.clear();

        double listTop = py + 48, listBottom = py + ph - 14;
        gc.save();
        gc.beginPath();
        gc.rect(px + 10, listTop, pw - 22, listBottom - listTop);
        gc.clip();
        double dy = -questScroll;
        double y = listTop + 10 + dy;
        gc.setFont(Font.font("System", FontWeight.BOLD, 15));
        gc.setFill(Palette.PINK_DARK_JFX);
        gc.fillText("Ежедневные", px + 22, y + 14);
        y += 24;
        for (var q : gs.quests.dailies) y = drawQuestRow(gc, q, px + 22, y, pw - 56, listBottom);
        y += 10;
        gc.setFont(Font.font("System", FontWeight.BOLD, 15));
        gc.setFill(Palette.BLUE_DARK_JFX);
        gc.fillText("Развитие", px + 22, y + 14);
        y += 24;
        for (var q : gs.quests.dev) y = drawQuestRow(gc, q, px + 22, y, pw - 56, listBottom);
        y += 10;
        gc.setFont(Font.font("System", FontWeight.BOLD, 15));
        gc.setFill(Palette.YELLOW_DARK_JFX);
        gc.fillText("Достижения", px + 22, y + 14);
        y += 24;
        gc.setFont(Font.font("System", FontWeight.NORMAL, 13));
        for (String[] a : QuestSystem.ACHIEVEMENTS) {
            boolean has = gs.quests.achievements.contains(a[0]);
            gc.setFill(has ? Color.rgb(0x5E, 0x9A, 0x5E, 1) : Palette.TEXT_SOFT_JFX);
            gc.fillText(a[1] + " — " + a[2], px + 48, y + 14);
            Draw.icon(gc, has ? "star" : "sparkle", px + 32, y + 9, 15,
                    has ? Palette.YELLOW_DARK_JFX : Palette.TEXT_SOFT_JFX);
            y += 22;
        }
        double contentEnd = y + 20;
        gc.restore();
        questMaxScroll = Math.max(0, contentEnd - listBottom + 26);

        if (questMaxScroll > 0) {
            double trackH = listBottom - listTop;
            double thumbH = Math.max(40, trackH * (1 - questMaxScroll / (questMaxScroll + trackH)));
            double thumbY = listTop + (trackH - thumbH) * (questScroll / questMaxScroll);
            Draw.round(gc, px + pw - 14, listTop, 6, trackH, 3, Color.rgb(0xEF, 0xE0, 0xE8, 1));
            Draw.round(gc, px + pw - 14, thumbY, 6, thumbH, 3, Palette.PINK_DARK_JFX);
        }
    }

    private double drawQuestRow(GraphicsContext gc, QuestSystem.Quest q, double x, double y, double w, double cullY) {
        if (y > cullY) return y + 50;
        if (y + 50 < cullY - 700) return y + 50;
        Draw.round(gc, x, y, w, 44, 12, q.claimed ? Color.rgb(0xED, 0xE7, 0xE0, 1) : Palette.WHITE_SOFT_JFX);
        gc.setFont(Font.font("System", FontWeight.BOLD, 14));
        gc.setFill(q.claimed ? Palette.TEXT_SOFT_JFX : Palette.TEXT_JFX);
        gc.fillText((q.claimed ? "✔ " : " ") + q.label, x + 12, y + 18);
        gc.setFont(Font.font("System", FontWeight.NORMAL, 12));
        gc.setFill(Palette.TEXT_SOFT_JFX);
        String reward = "Награда: " + q.coins + " монет · " + q.xp + " опыта" + (q.itemReward != null ? " · подарок" : "");
        gc.fillText(reward, x + 12, y + 35);
        double bw = 120;
        UiWidgets.statBar(gc, x + w - bw - 100, y + 24, bw, 10, 100f * q.progress / q.target, Palette.BLUE_DARK_JFX, "");
        gc.setFont(Font.font("System", FontWeight.NORMAL, 11));
        gc.setFill(Palette.TEXT_SOFT_JFX);
        gc.fillText(q.progress + "/" + q.target, x + w - bw - 100 + bw + 6, y + 34);
        if (q.available()) {
            var b = new UiWidgets.Button("Забрать", x + w - 88, y + 8, 78, 28, () -> claim(q));
            panelButtons.add(b);
            UiWidgets.drawButton(gc, b);
        }
        return y + 50;
    }

    private void claim(QuestSystem.Quest q) {
        if (!q.available()) return;
        q.claimed = true;
        gs.player.addCoins(q.coins);
        gs.addXp(q.xp, "задание");
        gs.addToast("🎁", "Награда получена: 🪙" + q.coins + " ⭐" + q.xp);
        gs.soundQueue.add("coin");
        if (q.itemReward != null) {
            gs.inv.grantAccessory(q.itemReward);
            gs.addToast("🎀", "Открыт аксессуар: " + accessoryName(q.itemReward));
        }
    }

    private String accessoryName(String id) {
        try { return Cat.Accessory.valueOf(id).displayName; } catch (Exception e) { return id; }
    }

    private void drawCatInfo(GraphicsContext gc, int w, int h) {
        double pw = 480, ph = 430;
        double px = (w - pw) / 2f, py = (h - ph) / 2f;
        UiWidgets.panel(gc, px, py, pw, ph);
        Cat c = gs.cat;
        Draw.icon(gc, "paw", px + 36, py + 28, 18, Palette.PINK_DARK_JFX);
        UiWidgets.title(gc, c.name, px + 54, py + 34);
        gc.setFont(Font.font("System", FontWeight.NORMAL, 14));
        gc.setFill(Palette.TEXT_SOFT_JFX);
        gc.fillText(c.appearance.displayName + " · " + c.personality.displayName + " · " + gs.brain.lastStatus, px + 22, py + 54);

        String[] labels = { "Сытость", "Энергия", "Веселье", "Чистота", "Доверие" };
        float[] vals = { 100 - c.hunger, c.energy, c.fun, c.cleanliness, c.trust };
        String[] icons = { "food", "energy", "fun", "clean", "heart" };
        for (int i = 0; i < 5; i++) {
            double y = py + 80 + i * 26;
            gc.setFont(Font.font("System", FontWeight.BOLD, 13));
            gc.setFill(Palette.TEXT_JFX);
            gc.fillText(labels[i], px + 62, y + 12);
            Draw.icon(gc, icons[i], px + 40, y + 8, 16, Palette.TEXT_JFX);
            UiWidgets.statBar(gc, px + 130, y, 240, 16, vals[i], Palette.barColor(vals[i]), "");
            gc.setFont(Font.font("System", FontWeight.BOLD, 12));
            gc.setFill(Palette.TEXT_SOFT_JFX);
            gc.fillText(Math.round(vals[i]) + "/100", px + 380, y + 12);
        }

        gc.setFont(Font.font("System", FontWeight.BOLD, 13));
        gc.setFill(Palette.TEXT_JFX);
        Draw.icon(gc, "fun", px + 34, py + 216, 14, Palette.TEXT_JFX);
        gc.fillText("Настроение: " + c.mood().label, px + 50, py + 220);

        gc.setFont(Font.font("System", FontWeight.BOLD, 14));
        gc.setFill(Palette.PINK_DARK_JFX);
        gc.fillText("Привычки и любимое", px + 24, py + 248);
        gc.setFont(Font.font("System", FontWeight.NORMAL, 13));
        gc.setFill(Palette.TEXT_JFX);
        String favAction = Habits.actionLabel(gs.habits.favoriteAction());
        String favToy = typeName(gs.habits.favoriteToy());
        String favFood = foodName(gs.habits.favoriteFood());
        String favPlace = typeName(gs.habits.favoritePlace());
        gc.fillText("Любимое действие: " + (favAction != null ? favAction : "пока не определилось"), px + 24, py + 270);
        gc.fillText("Любимая игрушка: " + (favToy != null ? favToy : "пока не определилась"), px + 24, py + 290);
        gc.fillText("Любимая еда: " + (favFood != null ? favFood : "пока не определилась"), px + 24, py + 310);
        gc.fillText("Любимое место: " + (favPlace != null ? favPlace : "пока не определилось"), px + 24, py + 330);
        gc.setFont(Font.font("System", FontWeight.NORMAL, 12));
        gc.setFill(Palette.TEXT_SOFT_JFX);
        gc.fillText("Привычки формируются из ваших действий — кот запоминает всё!", px + 24, py + 356);
        gc.fillText("Мои питомцы: " + String.join(", ", gs.petGallery), px + 24, py + 396);
    }

    private String typeName(String id) {
        if (id == null) return null;
        if (id.equals("FLOOR")) return "пол";
        try { return FurnitureType.valueOf(id).displayName; } catch (Exception e) { return id; }
    }

    private String foodName(String id) {
        if (id == null) return null;
        try { return FoodType.valueOf(id).displayName; } catch (Exception e) { return id; }
    }

    private void drawSettings(GraphicsContext gc, int w, int h) {
        double pw = 440, ph = 330;
        double px = (w - pw) / 2f, py = (h - ph) / 2f;
        UiWidgets.panel(gc, px, py, pw, ph);
        Draw.icon(gc, "gear", px + 34, py + 28, 20, Palette.PINK_DARK_JFX);
        UiWidgets.title(gc, "Настройки", px + 52, py + 34);
        panelButtons.clear();

        gc.setFont(Font.font("System", FontWeight.BOLD, 14));
        gc.setFill(Palette.TEXT_JFX);
        gc.fillText("Скорость времени", px + 24, py + 66);
        double sx = px + 200;
        int[] speeds = { 1, 2, 5 };
        for (int i = 0; i < speeds.length; i++) {
            int speed = speeds[i];
            var b = new UiWidgets.Button("x" + speed, sx + i * 56, py + 48, 50, 28, () -> gs.settings.speed = speed);
            b.toggleSelected = gs.settings.speed == speed;
            panelButtons.add(b);
            UiWidgets.drawButton(gc, b);
        }
        gc.setFont(Font.font("System", FontWeight.NORMAL, 12));
        gc.setFill(Palette.TEXT_SOFT_JFX);
        gc.fillText("x1 — сутки за 24 мин · x2 — за 12 · x5 — за 5. ",
                px + 24, py + 92);

        addToggle(gc, px + 24, py + 112, "Звук", gs.settings.sound, (Boolean v) -> { gs.settings.sound = v; catgame.sound.SoundManager.setEnabled(v); });
        addToggle(gc, px + 24, py + 152, "Музыка", gs.settings.music, (Boolean v) -> { gs.settings.music = v; catgame.sound.SoundManager.setMusicEnabled(v); });
        addToggle(gc, px + 24, py + 192, "Новогодняя тема", gs.settings.newYearTheme, (Boolean v) -> { gs.settings.newYearTheme = v; });

        var menu = new UiWidgets.Button("В главное меню (сохранить)", px + 24, py + 236, pw - 48, 36,
                () -> requestSaveAndMenu.run());
        menu.iconId = "paw";
        panelButtons.add(menu);
        UiWidgets.drawButton(gc, menu);
    }

    private void addToggle(GraphicsContext gc, double x, double y, String label, boolean value,
                           java.util.function.Consumer<Boolean> toggle) {
        gc.setFont(Font.font("System", FontWeight.BOLD, 14));
        gc.setFill(Palette.TEXT_JFX);
        gc.fillText(label, x, y + 20);
        UiWidgets.Button b = new UiWidgets.Button(value ? "ВКЛ" : "ВЫКЛ", x + 260, y, 70, 28, () -> {
            boolean newValue = !value;
            toggle.accept(newValue);
        });
        panelButtons.add(b);
        UiWidgets.drawButton(gc, b);
    }

    private void drawGift(GraphicsContext gc, int w, int h) {
        double pw = 420, ph = 240;
        double px = (w - pw) / 2f, py = (h - ph) / 2f;
        UiWidgets.panel(gc, px, py, pw, ph);
        Draw.icon(gc, "gift", px + 34, py + 28, 20, Palette.PINK_DARK_JFX);
        UiWidgets.title(gc, "Подарок", px + 52, py + 34);
        panelButtons.clear();

        if (!gs.events.giftAvailable) {
            gc.setFont(Font.font("System", FontWeight.NORMAL, 14));
            gc.setFill(Palette.TEXT_SOFT_JFX);
            gc.fillText("Подарка пока нет.", px + 24, py + 84);
            gc.fillText("Играйте с котом — подарки появляются сами!", px + 24, py + 108);
            return;
        }

        double cx = px + pw / 2, cy = py + 120;
        Draw.round(gc, cx - 45, cy - 35, 90, 70, 8, Palette.PINK_JFX);
        Draw.rectK(gc, cx - 7, cy - 35, 14, 70);
        Draw.rectK(gc, cx - 45, cy - 4, 90, 10);
        Draw.round(gc, cx - 20, cy - 48, 40, 16, 6, Palette.PINK_DARK_JFX);

        var open = new UiWidgets.Button("Открыть!", px + pw / 2 - 60, py + ph - 52, 120, 34, () -> openGift());
        panelButtons.add(open);
        UiWidgets.drawButton(gc, open);
    }

    private void openGift() {
        gs.events.giftAvailable = false;
        int coins = catgame.core.GameConfig.COIN_GIFT_MIN
                + (int) (Math.random() * (catgame.core.GameConfig.COIN_GIFT_MAX - catgame.core.GameConfig.COIN_GIFT_MIN));
        gs.player.addCoins(coins);
        gs.addXp(10, "подарок");
        gs.addToast("🎁", "В подарке: " + coins + " монет и немного опыта!");
        gs.soundQueue.add("coin");
        closePanel();
        gs.spawn("sparkle", gs.cat.x, gs.cat.y - 60);
    }

    private void buildButtons(int w, int h) {
        sideButtons.clear();
        double bx = w - 58, by = 74;
        giftBtn = new UiWidgets.IconButton("gift", bx, by, 44, () -> openPanel(panel == Panel.GIFT ? Panel.NONE : Panel.GIFT));
        sideButtons.add(giftBtn); by += 52;
        sideButtons.add(new UiWidgets.IconButton("shop", bx, by, 44, () -> {
            panelButtons.clear();
            openPanel(panel == Panel.SHOP ? Panel.NONE : Panel.SHOP);
        })); by += 52;
        sideButtons.add(new UiWidgets.IconButton("wardrobe", bx, by, 44, () -> {
            panelButtons.clear();
            openPanel(panel == Panel.WARDROBE ? Panel.NONE : Panel.WARDROBE);
        })); by += 52;
        sideButtons.add(new UiWidgets.IconButton("quests", bx, by, 44, () -> {
            panelButtons.clear();
            openPanel(panel == Panel.QUESTS ? Panel.NONE : Panel.QUESTS);
        })); by += 52;
        sideButtons.add(new UiWidgets.IconButton("feed", bx, by, 44, () -> gs.feedBowl()));
        by += 52;
        tidyBtn = new UiWidgets.IconButton("tidy", bx, by, 44, requestTidy);
        sideButtons.add(tidyBtn); by += 52;
        editBtn = new UiWidgets.IconButton("edit", bx, by, 44, requestEdit);
        sideButtons.add(editBtn); by += 52;
        menuBtn = new UiWidgets.IconButton("gear", bx, by, 44, () -> {
            panelButtons.clear();
            openPanel(panel == Panel.SETTINGS ? Panel.NONE : Panel.SETTINGS);
        });
        sideButtons.add(menuBtn);

        if (panel != Panel.NONE) {
            closePanelBtn = new UiWidgets.Button("✕", w - 64, 14, 44, 34, this::closePanel);
        }
    }

    public boolean onClick(double x, double y) {
        gs.soundQueue.add("click");
        if (panel != Panel.NONE) {
            if (closePanelBtn != null && closePanelBtn.contains(x, y)) { closePanelBtn.onClick.run(); return true; }
            for (var b : panelButtons) {
                if (b.enabled && b.contains(x, y)) { b.onClick.run(); return true; }
            }
            for (var b : sideButtons) if (b.contains(x, y)) { b.onClick.run(); return true; }
            closePanel();
            return true;
        }
        if (catMenuVisible) {
            for (var b : catMenuItems) {
                if (b.enabled && b.contains(x, y)) { catMenuVisible = false; b.onClick.run(); return true; }
            }
            catMenuVisible = false;
            return true;
        }
        for (var b : sideButtons) {
            if (b.contains(x, y)) { b.onClick.run(); return true; }
        }
        return false;
    }

    public void onMove(double x, double y) {
        for (var b : sideButtons) b.hovered = b.contains(x, y);
        for (var b : panelButtons) b.hovered = b.contains(x, y);
        for (var b : catMenuItems) b.hovered = b.contains(x, y);
    }

    public void refreshShopButtons() {}
}