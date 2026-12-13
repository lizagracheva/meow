package catgame.world;

import java.util.EnumSet;
import java.util.Set;

/** Каталог предметов: мебель, игрушки, декор. У каждого — размер, цена и «поведенческие» свойства. */
public enum FurnitureType {

    // ---- Гостиная ----
    SOFA("Диван", 220, 95, false, 260, Feature.SLEEP_SPOT, Feature.SIT_SPOT),
    TV("Телевизор", 130, 80, true, 180, Feature.WATCH),
    RUG("Коврик", 180, 55, false, 60, Feature.SIT_SPOT),
    SHELF("Полка", 90, 150, false, 140, Feature.CLIMB),
    SCRATCHER("Когтеточка", 70, 95, false, 90, Feature.SCRATCH),
    WINDOW("Окно", 200, 140, true, 0, Feature.WATCH),
    BOX("Коробка", 90, 70, false, 35, Feature.HIDE, Feature.SLEEP_SPOT, Feature.PLAYABLE),

    // ---- Спальня ----
    BED("Кровать", 230, 100, false, 320, Feature.SLEEP_SPOT, Feature.HIDE, Feature.SIT_SPOT),
    CATBED("Лежанка", 110, 55, false, 120, Feature.SLEEP_SPOT),
    NIGHTSTAND("Тумбочка", 70, 70, false, 85, Feature.SIT_SPOT),
    LAMP("Лампа", 55, 120, false, 70),
    WARDROBE("Шкаф", 120, 190, false, 280, Feature.CLIMB),

    // ---- Кухня ----
    BOWL("Миска", 55, 30, false, 40, Feature.EAT),
    FRIDGE("Холодильник", 95, 170, false, 300, Feature.CLIMB),
    KTABLE("Стол", 160, 90, false, 150, Feature.SIT_SPOT, Feature.CLIMB),
    CABINET("Подвесной шкаф", 130, 80, true, 90),
    STOVE("Плита", 120, 110, false, 210),
    CHAIR("Стул", 55, 80, false, 45),

    // ---- Ванная ----
    BATHTUB("Ванна", 200, 85, false, 240, Feature.GROOM_SPOT, Feature.SIT_SPOT),
    SINK("Раковина", 90, 80, false, 95),
    TOWEL("Полотенца", 70, 60, true, 40),
    TOILET("Туалет", 90, 100, false, 180),
    WASHER("Стиральная машина", 100, 110, false, 260),
    BASKET("Корзина", 70, 70, false, 60),

    // ---- Декор и живность ----
    PLANT("Растение", 80, 110, false, 55, Feature.INTEREST),
    PAINTING("Картина", 100, 80, true, 65),
    AQUARIUM("Аквариум", 110, 100, false, 210, Feature.WATCH, Feature.INTEREST),
    TREE("Ёлка", 130, 180, false, 150, Feature.WATCH, Feature.INTEREST),
    GARLAND("Гирлянда", 220, 35, true, 45),

    // ---- Игрушки ----
    TOY_BALL("Мячик", 40, 40, false, 30, Feature.PLAYABLE),
    TOY_MOUSE("Мышка", 45, 30, false, 35, Feature.PLAYABLE),
    TOY_WAND("Удочка с перьями", 60, 60, false, 70, Feature.PLAYABLE),
    TOY_TUNNEL("Тоннель", 130, 60, false, 85, Feature.PLAYABLE, Feature.HIDE),
    TOY_LASER("Лазерная точка", 35, 35, false, 110, Feature.PLAYABLE);

    public enum Feature { SLEEP_SPOT, SIT_SPOT, SCRATCH, CLIMB, HIDE, WATCH, EAT, GROOM_SPOT, PLAYABLE, INTEREST }

    public final String displayName;
    public final int w, h;         // ширина и высота рисунка
    public final boolean wall;     // настенный предмет (крепится к верху комнаты)
    public final int price;
    public final Set<Feature> features;

    FurnitureType(String name, int w, int h, boolean wall, int price, Feature... f) {
        displayName = name; this.w = w; this.h = h; this.wall = wall; this.price = price;
        features = f.length == 0 ? EnumSet.noneOf(Feature.class) : EnumSet.of(f[0], f);
    }

    FurnitureType(String name, int w, int h, boolean wall, int price) {
        this(name, w, h, wall, price, new Feature[0]);
    }

    public boolean has(Feature f) { return features.contains(f); }

    /** Категория для магазина. */
    public String shopTab() {
        return switch (this) {
            case BOWL, SOFA, BED, CATBED, SCRATCHER, FRIDGE, WARDROBE, BATHTUB -> "Мебель и уход";
            case TOY_BALL, TOY_MOUSE, TOY_WAND, TOY_TUNNEL, TOY_LASER, BOX -> "Игрушки";
            case PLANT, PAINTING, AQUARIUM, TREE, GARLAND, LAMP, RUG, TV -> "Декор";
            default -> "Декор";
        };
    }

    public static final FurnitureType[] ALL = values();
    public boolean isToy() {
        return this == TOY_BALL || this == TOY_MOUSE || this == TOY_WAND || this == TOY_TUNNEL || this == TOY_LASER;
    }
}
