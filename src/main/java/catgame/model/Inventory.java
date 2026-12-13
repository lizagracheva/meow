package catgame.model;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;

/** Инвентарь игрока: корм, игрушки, мебель (склад), аксессуары. */
public class Inventory {

    public final Map<FoodType, Integer> foods = new EnumMap<>(FoodType.class);
    /** Игрушки и предметы для кота: id FurnitureType -> количество. */
    public final Map<String, Integer> items = new LinkedHashMap<>();
    /** Мебель/декор, купленные и ожидающие размещения: id -> количество. */
    public final Map<String, Integer> furnitureStock = new LinkedHashMap<>();
    /** Купленные аксессуары (гардероб). */
    public final Map<String, Boolean> accessories = new LinkedHashMap<>();

    public Inventory() {
        // стартовый набор
        foods.put(FoodType.DRY, 4);
        foods.put(FoodType.TREAT, 2);
        items.put("TOY_BALL", 1);
    }

    public int foodCount(FoodType f) { return foods.getOrDefault(f, 0); }

    public void addFood(FoodType f, int n) { foods.merge(f, n, Integer::sum); }

    public boolean takeFood(FoodType f) {
        int c = foodCount(f);
        if (c <= 0) return false;
        foods.put(f, c - 1);
        return true;
    }

    public int itemCount(String id) { return items.getOrDefault(id, 0); }

    public void addItem(String id, int n) { items.merge(id, n, Integer::sum); }

    /** Забрать игрушку/предмет из запаса (при установке в квартиру). */
    public void addItemRemove(String id) {
        int c = itemCount(id);
        if (c > 0) items.put(id, c - 1);
    }

    public boolean hasItem(String id) { return itemCount(id) > 0; }

    public int furnitureCount(String id) { return furnitureStock.getOrDefault(id, 0); }

    public void addFurniture(String id, int n) { furnitureStock.merge(id, n, Integer::sum); }

    public boolean takeFurniture(String id) {
        int c = furnitureCount(id);
        if (c <= 0) return false;
        furnitureStock.put(id, c - 1);
        return true;
    }

    public boolean ownsAccessory(String id) { return accessories.getOrDefault(id, false); }

    public void grantAccessory(String id) { accessories.put(id, true); }

    /** Сколько всего предметов декора в квартире доступно для ачивки «Уютный дом». */
    public int decorOwned() { return furnitureStock.values().stream().mapToInt(Integer::intValue).sum(); }
}

