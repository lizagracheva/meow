package catgame.model;

import catgame.core.GameConfig;
import java.util.EnumSet;
import java.util.Set;

/** Кот: потребности, внешность, характер, гардероб, позиция и анимационные фазы. */
public class Cat {

    // ---- Гардероб (надеваемые аксессуары) ----
    public enum Accessory {
        COLLAR_RED("Красный ошейник", 60, ""),
        COLLAR_GOLD("Золотой ошейник", 0, " — награда «Лучший друг»"),
        BOW_PINK("Бантик", 45, ""),
        HAT_SANTA("Новогодняя шапочка", 80, ""),
        SCARF_GREEN("Шарфик", 55, ""),
        CROWN("Корона", 0, " — награда 10 уровня");

        public final String displayName;
        public final int price;       // 0 = не продаётся, только награда
        public final String note;

        Accessory(String n, int price, String note) { displayName = n; this.price = price; this.note = note; }
    }

    // ---- Выражение мордочки ----
    public enum Face { NEUTRAL, HAPPY, LOVE, SLEEPY, GRUMPY, EXCITED, SURPRISED, GRIN }

    public String name = "Мурзик";
    public Appearance appearance = Appearance.ORANGE;
    public Personality personality = Personality.PLAYFUL;

    // Потребности 0..100 (голод: 0 = сыт, 100 = очень голоден)
    public float hunger = 30, energy = 80, fun = 60, cleanliness = 90, trust = 35;

    // Гардероб: надетые аксессуары
    public final Set<Accessory> worn = EnumSet.noneOf(Accessory.class);

    // ---- Позиция и анимация ----
    public float x = 700, y = 880;
    /** Сдвиг отрисовки: кот «стоит» на мебели (диван, шкаф), а не за ней. */
    public float drawYOffset = 0;
    /** Y для сортировки глубины: на диване — глубже дивана, в коробке — за ней. */
    public float depthY = 880;
    public int facing = 1;                 // 1 вправо, -1 влево
    public float animTime = 0;             // общее время (для хвоста, дыхания)
    public float walkPhase = 0;            // фаза шага
    public float jumpPhase = -1;           // 0..1 во время прыжка, -1 = не в прыжке
    public float jumpFromY, jumpToY;       // траектория прыжка
    public Face face = Face.NEUTRAL;
    public float faceTimer = 0;            // сколько ещё держать выражение
    public float blinkTimer = 2 + (float)(Math.random() * 3);
    public boolean eyesClosed = false;
    public boolean purring = false;        // мурлычет (сердечки/ноты)
    public boolean heldByPlayer = false;   // взят на руки
    public String holdingToy = null;       // несёт игрушку в зубах (id FurnitureType)

    // Временные визуальные эффекты
    public float earWiggle = 0;            // подёргивание ушком
    public float tailFlick = 0;            // дёрганье хвостом (например, у окна)

    /** Y для сортировки глубины и отрисовки (учитывает подъём на мебель). */
    public float renderY() { return y + drawYOffset; }

    /** Y для порядка отрисовки относительно мебели. */
    public float sortY() { return depthY; }

    /** Обновление потребностей. dtHours — игровые часы за кадр. */
    public void updateNeeds(float dtHours, Personality p) {
        // Голод всегда растёт
        hunger += GameConfig.HUNGER_PER_HOUR * dtHours * (p == Personality.PLAYFUL ? 1.1f : 1f);

        // Чистота медленно падает (быстрее, если шкодил)
        cleanliness = Math.max(0, cleanliness - GameConfig.CLEAN_PER_HOUR * dtHours);

        // Веселье падает (шкодливому скучнее)
        float funRate = GameConfig.FUN_PER_HOUR * (p == Personality.MISCHIEVOUS ? 1.25f : p == Personality.CURIOUS ? 0.85f : 1f);
        fun = Math.max(0, fun - funRate * dtHours);

        // Энергия: в покое медленно падает
        energy = Math.max(0, energy - GameConfig.ENERGY_IDLE_PER_HOUR * dtHours
                * (p == Personality.LAZY ? 0.7f : 1f));

        // Доверие: падает быстрее, если игнорировать потребности
        float trustRate = GameConfig.TRUST_PER_HOUR;
        if (hunger > 90 || fun < 8) trustRate *= 2.2f;
        if (p == Personality.AFFECTIONATE) trustRate *= 0.6f;
        if (p == Personality.INDEPENDENT) trustRate *= 1.5f;
        trust = Math.max(0, trust - trustRate * dtHours);

        // Ласковому скучно без игрока быстрее, игривому веселье тает быстрее вечером
        clampNeeds();
    }

    /** Сон: восстанавливает энергию. */
    public void updateSleep(float dtHours) {
        energy = Math.min(100, energy + GameConfig.ENERGY_SLEEP_PER_HOUR * dtHours
                * (personality == Personality.LAZY ? 1.15f : 1f));
        hunger += GameConfig.HUNGER_PER_HOUR * 0.6f * dtHours;
        fun = Math.max(0, fun - 0.8f * dtHours);
        clampNeeds();
    }

    public void clampNeeds() {
        hunger = clamp(hunger); energy = clamp(energy); fun = clamp(fun);
        cleanliness = clamp(cleanliness); trust = clamp(trust);
    }

    private static float clamp(float v) { return Math.max(0, Math.min(100, v)); }

    public Mood mood() {
        return Mood.fromStats(hunger, energy, fun, trust);
    }

    /** Показать выражение мордочки на несколько секунд. */
    public void showFace(Face f, float seconds) {
        face = f; faceTimer = seconds;
    }

    public void updateAnim(float dt) {
        animTime += dt;
        if (jumpPhase >= 0) {
            jumpPhase += dt * 2.6f;
            if (jumpPhase >= 1) jumpPhase = -1;
        }
        if (faceTimer > 0) { faceTimer -= dt; if (faceTimer <= 0) face = Face.NEUTRAL; }
        blinkTimer -= dt;
        if (blinkTimer <= 0) {
            eyesClosed = !eyesClosed;
            blinkTimer = eyesClosed ? 0.12f : 2.2f + (float)(Math.random() * 3.5f);
        }
        if (earWiggle > 0) earWiggle -= dt * 3f;
        if (tailFlick > 0) tailFlick -= dt * 1.2f;
        purring = face == Face.LOVE || face == Face.HAPPY;
    }

    // ---- Эффекты взаимодействий ----
    public void feed(FoodType food) {
        hunger = Math.max(0, hunger - food.hungerFill);
        fun = clamp(fun + food.moodBonus * 4f);
        trust = clamp(trust + food.trustBonus * 3f);
        showFace(Face.HAPPY, 4);
    }

    public void petted(boolean success) {
        if (success) {
            trust = clamp(trust + 2.2f);
            fun = clamp(fun + 1.6f);
            showFace(Face.LOVE, 4.5f);
        } else {
            showFace(Face.GRUMPY, 3);
        }
    }

    public void scratched() {
        trust = clamp(trust + 1.8f);
        fun = clamp(fun + 1f);
        showFace(Face.HAPPY, 3.5f);
        earWiggle = 1.2f;
    }

    public void brushed() {
        cleanliness = clamp(cleanliness + 26f);
        trust = clamp(trust + 1.2f);
        showFace(Face.HAPPY, 3);
    }

    public void treat() {
        hunger = clamp(hunger - FoodType.TREAT.hungerFill);
        trust = clamp(trust + FoodType.TREAT.trustBonus * 4f);
        fun = clamp(fun + 6f);
        showFace(Face.EXCITED, 4);
    }

    public void played(float minutes) {
        fun = clamp(fun + minutes * 2.4f);
        energy = Math.max(0, energy - minutes * 1.8f);
        trust = clamp(trust + minutes * 0.9f);
        hunger = clamp(hunger + minutes * 0.5f);
    }

    public void spentTimeTogether(float minutes) {
        trust = clamp(trust + minutes * 0.8f);
    }

    public void disturbed() { // потревожили во сне или неудачное взаимодействие
        trust = Math.max(0, trust - 1.2f);
        showFace(Face.GRUMPY, 3);
    }

    public boolean isSleeping() { return false; } // фактическое состояние знает CatBrain
}
