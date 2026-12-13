package catgame.core;

/** Глобальные константы игры: мир, комнаты, скорость потребностей. */
public final class GameConfig {
    private GameConfig() {}

    // ---- Мир (логические координаты, масштабируются под окно) ----
    public static final int WORLD_W = 1600;
    public static final int WORLD_H = 1000;
    public static final int ROOM_W = 800;          // квартира 2x2 комнаты
    public static final int ROOM_H = 500;
    public static final int WALL_H = 160;          // высота стены (окна, настенные предметы)
    public static final int FLOOR_TOP = WALL_H;    // начало пола (куда может ходить кот)

    // ---- Игровой цикл ----
    public static final int FPS = 60;

    // ---- Время: сколько РЕАЛЬНЫХ минут длится игровые сутки при скорости x1 ----
    public static final float DAY_MINUTES = 24f;

    // ---- Скорость изменения потребностей (единиц за игровой час) ----
    public static final float HUNGER_PER_HOUR = 4.2f;    // голод растёт
    public static final float FUN_PER_HOUR = 2.4f;       // веселье падает
    public static final float CLEAN_PER_HOUR = 0.9f;     // чистота падает
    public static final float TRUST_PER_HOUR = 0.45f;    // доверие медленно падает без внимания
    public static final float ENERGY_IDLE_PER_HOUR = 2.2f;   // энергия падает в покое
    public static final float ENERGY_ACTIVE_PER_HOUR = 7.5f; // энергия падает в активности
    public static final float ENERGY_SLEEP_PER_HOUR = 17f;   // энергия растёт во сне

    // ---- Экономика ----
    public static final int START_COINS = 120;
    public static final int COIN_GIFT_MIN = 8, COIN_GIFT_MAX = 45;

    // ---- Доверие ----
    public static final float TRUST_PICKUP_NEED = 60f; // с какого доверия можно брать на руки

    // ---- Кот ----
    public static final float CAT_WALK_SPEED = 105f;    // px/сек
    public static final float CAT_RUN_SPEED = 175f;
}

