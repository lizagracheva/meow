package catgame.model;

import java.awt.Color;

/** Виды корма. */
public enum FoodType {
    DRY("Сухой корм", 22, 34, 0.5f, 0.5f, "🥣", new Color(0xD9A05B)),
    WET("Влажный корм", 35, 48, 1.5f, 1.2f, "🥫", new Color(0xB96A50)),
    TREAT("Лакомство", 12, 8, 2.0f, 2.2f, "🍬", new Color(0xE48FB1)),
    SALMON("Лосось", 30, 40, 2.5f, 3.0f, "🐟", new Color(0xF28A7D));

    public final String displayName;
    public final int price;        // цена в магазине (за порцию)
    public final int hungerFill;   // сколько голода утоляет
    public final float moodBonus;  // бонус настроения/веселья
    public final float trustBonus; // бонус доверия
    public final String icon;
    public final Color bowlColor;  // цвет горки корма в миске

    FoodType(String n, int price, int hunger, float mood, float trust, String icon, Color c) {
        displayName = n; this.price = price; hungerFill = hunger;
        moodBonus = mood; trustBonus = trust; this.icon = icon; bowlColor = c;
    }
}
