package catgame.model;

/** Характер кота — влияет на частоту действий, но не запрещает их. */
public enum Personality {
    CURIOUS("Любопытный", "Чаще исследует предметы, залезает в коробки и на шкаф.", 1.0f, 0.9f, 1.9f, 1.0f, 0.9f, 1.2f),
    LAZY("Ленивый", "Чаще спит и всё делает неспешно.", 0.7f, 1.8f, 0.6f, 0.9f, 1.3f, 0.5f),
    PLAYFUL("Игривый", "Чаще просит играть и играет сам.", 1.8f, 0.8f, 1.1f, 1.0f, 0.8f, 1.1f),
    AFFECTIONATE("Ласковый", "Чаще подходит к игроку и просит ласки.", 1.0f, 1.0f, 0.8f, 1.9f, 0.6f, 0.7f),
    INDEPENDENT("Независимый", "Реже требует внимания, любит побыть один.", 1.1f, 1.1f, 1.2f, 0.5f, 1.7f, 0.9f),
    MISCHIEVOUS("Шкодливый", "Может ронять предметы и шалить.", 1.2f, 0.9f, 1.2f, 0.9f, 0.9f, 1.9f);

    public final String displayName;
    public final String description;
    /** Множители вероятностей: играть / спать / исследовать / ласка / независимость / шкодить. */
    public final float playBias, sleepBias, exploreBias, affectionBias, indepBias, mischiefBias;

    Personality(String n, String d, float play, float sleep, float explore, float affection, float indep, float mischief) {
        displayName = n; description = d;
        playBias = play; sleepBias = sleep; exploreBias = explore;
        affectionBias = affection; indepBias = indep; mischiefBias = mischief;
    }

    /** Множитель скорости передвижения. */
    public float speedFactor() {
        return switch (this) { case LAZY -> 0.8f; case PLAYFUL, CURIOUS -> 1.15f; default -> 1f; };
    }
}
