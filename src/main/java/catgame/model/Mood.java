package catgame.model;

/** Настроение кота — вычисляется по потребностям. */
public enum Mood {
    GREAT("Отличное", "😻"),
    GOOD("Хорошее", "😽"),
    NEUTRAL("Нормальное", "🐱"),
    SAD("Грустное", "😿"),
    GRUMPY("Недовольное", "😾"),
    HUNGRY("Голодный", "🍽️"),
    SLEEPY("Хочет спать", "😴");

    public final String label;
    public final String icon;

    Mood(String l, String i) { label = l; icon = i; }

    public static Mood fromStats(float hunger, float energy, float fun, float trust) {
        if (hunger > 82) return HUNGRY;
        if (energy < 14) return SLEEPY;
        float score = (100 - hunger) * 0.25f + energy * 0.25f + fun * 0.3f + trust * 0.2f;
        if (score > 72) return GREAT;
        if (score > 55) return GOOD;
        if (score > 35) return NEUTRAL;
        if (score > 20) return SAD;
        return GRUMPY;
    }
}
