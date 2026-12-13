package catgame.model;

import java.awt.Color;

/** Внешность кота (окрас шерсти). */
public enum Appearance {
    ORANGE("Рыжий", new Color(0xEFA55B), new Color(0xD98A3E), new Color(0xFFE3C2), new Color(0xFFB8A6)),
    GRAY("Серый", new Color(0xA9B2C2), new Color(0x8C96A9), new Color(0xE9EDF3), new Color(0xF2B8C0)),
    TUXEDO("Чёрно-белый", new Color(0x3B3B46), new Color(0x2E2E38), new Color(0xF5F5F5), new Color(0xE88A96));

    public final String displayName;
    public final Color body;      // основная шерсть
    public final Color stripe;    // полоски/затемнение
    public final Color belly;     // животик, мордочка
    public final Color nose;      // носик и уши изнутри

    Appearance(String n, Color body, Color stripe, Color belly, Color nose) {
        displayName = n; this.body = body; this.stripe = stripe; this.belly = belly; this.nose = nose;
    }

    public static Appearance random() {
        return values()[(int) (Math.random() * values().length)];
    }
}