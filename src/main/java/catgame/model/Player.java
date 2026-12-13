package catgame.model;

import catgame.core.GameConfig;

/** Игрок: монетки, опыт, уровень, счётчики достижений. */
public class Player {

    public int coins = GameConfig.START_COINS;
    public int xp = 0;
    public int level = 1;

    // Счётчики для достижений и статистики
    public int petCount = 0;
    public int toysBought = 0;
    public int decorBought = 0;
    public int furnitureBought = 0;
    public int minigamesPlayed = 0;

    public int xpToNext() { return 50 + level * 30; }

    /** Начисление опыта. Возвращает true, если случился новый уровень. */
    public boolean addXp(int amount) {
        xp += amount;
        boolean leveled = false;
        while (xp >= xpToNext()) {
            xp -= xpToNext();
            level++;
            leveled = true;
        }
        return leveled;
    }

    public boolean spend(int amount) {
        if (coins < amount) return false;
        coins -= amount;
        return true;
    }

    public void addCoins(int amount) { coins = Math.max(0, coins + amount); }
}
