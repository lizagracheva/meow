package catgame.model;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Задания: ежедневные, задания развития и достижения. */
public class QuestSystem {

    public static class Quest {
        public final String key, label;
        public final int target;
        public int progress = 0;
        public final int coins, xp;
        public boolean claimed = false;
        public final String itemReward; // выдача аксессуара или null

        Quest(String key, String label, int target, int coins, int xp, String itemReward) {
            this.key = key; this.label = label; this.target = target;
            this.coins = coins; this.xp = xp; this.itemReward = itemReward;
        }

        public boolean done() { return progress >= target; }
        public boolean available() { return !claimed && done(); }
        public void bump(int n) { progress = Math.min(target, progress + n); }
    }

    // ---- Ежедневные ----
    public final List<Quest> dailies = new ArrayList<>();
    public int dailiesDay = -1;

    // ---- Задания развития (цепочка) ----
    public final List<Quest> dev = List.of(
            new Quest("first_toy", "Купить первую игрушку", 1, 40, 20, null),
            new Quest("buy_catbed", "Приобрести лежанку", 1, 50, 25, null),
            new Quest("buy_scratcher", "Установить когтеточку", 1, 50, 25, null),
            new Quest("trust50", "Достичь 50 доверия кота", 50, 80, 40, "BOW_PINK"),
            new Quest("furniture5", "Купить 5 предметов мебели", 5, 90, 45, null),
            new Quest("decor15", "«Уютный дом»: 15 предметов декора", 15, 120, 60, "SCARF_GREEN"),
            new Quest("level5", "Достичь 5 уровня", 5, 100, 0, null),
            new Quest("friend100", "«Лучший друг»: 100 доверия", 100, 150, 0, "COLLAR_GOLD")
    );

    // ---- Достижения ----
    public static final String[][] ACHIEVEMENTS = {
            {"first_meet", "Первое знакомство", "Погладить кота 10 раз"},
            {"best_friend", "Лучший друг", "Достичь 100 доверия"},
            {"toy_shop", "Игрушечный магазин", "Купить 10 игрушек"},
            {"cozy_home", "Уютный дом", "Купить 15 предметов декора"},
            {"chef", "Заботливый повар", "Накормить 30 раз"},
            {"nighthawk", "Совместный сон", "Кот уснёт при вас 5 раз"},
            {"player10", "Звезда", "Достичь 10 уровня"}
    };
    public final Set<String> achievements = new LinkedHashSet<>();

    // Внутренние счётчики достижений
    public int feedCount = 0, sleepCount = 0;
    public final boolean[] sleepSeen = new boolean[1]; // текущий сон уже учтён

    // ---- Ежедневные задания: генерация нового дня ----
    public void ensureDailies(int dayCount) {
        if (dailiesDay == dayCount && !dailies.isEmpty()) return;
        dailiesDay = dayCount;
        dailies.clear();
        List<Quest> pool = new ArrayList<>(List.of(
                new Quest("d_feed", "Покормить кота 2 раза", 2, 25, 15, null),
                new Quest("d_play", "Поиграть с котом", 1, 30, 18, null),
                new Quest("d_pet", "Погладить кота 3 раза", 3, 20, 12, null),
                new Quest("d_brush", "Причесать кота", 1, 20, 12, null),
                new Quest("d_together", "Провести время рядом с котом (2 мин)", 120, 25, 15, null),
                new Quest("d_tidy", "Убрать разбросанные игрушки", 1, 25, 15, null)
        ));
        // 3 случайных задания на день (feeding всегда)
        dailies.add(pool.remove(0));
        while (dailies.size() < 3 && !pool.isEmpty()) {
            dailies.add(pool.remove((int) (Math.random() * pool.size())));
        }
    }

    public void newDay(int dayCount) {
        ensureDailies(dayCount);
    }

    /** Создаёт ежедневное задание по ключу (нужно для загрузки сохранения). */
    public static Quest createDaily(String key) {
        return switch (key) {
            case "d_feed" -> new Quest("d_feed", "Покормить кота 2 раза", 2, 25, 15, null);
            case "d_play" -> new Quest("d_play", "Поиграть с котом", 1, 30, 18, null);
            case "d_pet" -> new Quest("d_pet", "Погладить кота 3 раза", 3, 20, 12, null);
            case "d_brush" -> new Quest("d_brush", "Причесать кота", 1, 20, 12, null);
            case "d_together" -> new Quest("d_together", "Провести время рядом с котом (2 мин)", 120, 25, 15, null);
            case "d_tidy" -> new Quest("d_tidy", "Убрать разбросанные игрушки", 1, 25, 15, null);
            default -> null;
        };
    }

    // ---- Хуки событий ----
    public void onFed() { feedCount++; bumpDaily("d_feed", 1); }
    public void onPet() { bumpDaily("d_pet", 1); }
    public void onPlay() { bumpDaily("d_play", 1); }
    public void onBrush() { bumpDaily("d_brush", 1); }
    public void onTidy() { bumpDaily("d_tidy", 1); }
    public void onTogether(float seconds) { bumpDaily("d_together", Math.round(seconds)); }

    private void bumpDaily(String key, int n) {
        for (Quest q : dailies) if (q.key.equals(key) && !q.claimed) q.bump(n);
    }

    /** Обновление заданий развития и достижений. progressOf выдаёт текущий прогресс по ключу задания. */
    public List<String> refresh(Player player, Cat cat, java.util.function.ToIntFunction<String> progressOf) {
        List<String> news = new ArrayList<>();
        // задания развития
        for (Quest q : dev) {
            if (!q.claimed) {
                int p = progressOf.applyAsInt(q.key);
                if (p >= 0) q.progress = Math.min(q.target, p);
            }
        }
        // достижения
        for (String[] a : ACHIEVEMENTS) {
            if (achievements.contains(a[0])) continue;
            boolean ok = switch (a[0]) {
                case "first_meet" -> player.petCount >= 10;
                case "best_friend" -> cat.trust >= 99.5f;
                case "toy_shop" -> player.toysBought >= 10;
                case "cozy_home" -> player.decorBought >= 15;
                case "chef" -> feedCount >= 30;
                case "nighthawk" -> sleepCount >= 5;
                case "player10" -> player.level >= 10;
                default -> false;
            };
            if (ok) {
                achievements.add(a[0]);
                news.add("🏅 Достижение: " + a[1] + "!");
                player.addCoins(40);
                player.addXp(30);
            }
        }
        return news;
    }

    /** Считает размещённые предметы декора (для задания «Уютный дом»). */
    public static int countDecor(List<catgame.world.PlacedItem> items) {
        return (int) items.stream().filter(p -> p.type.shopTab().equals("Декор")).count();
    }

    public static int countFurniture(List<catgame.world.PlacedItem> items) {
        return (int) items.stream().filter(p -> p.type.shopTab().equals("Мебель и уход")).count();
    }

    // ---- Сохранение ----
    public String serializeDailies() {
        StringBuilder sb = new StringBuilder("q.day=" + dailiesDay + ";");
        for (Quest q : dailies) sb.append("q.d=").append(q.key).append(":").append(q.progress)
                .append(":").append(q.claimed ? 1 : 0).append(";");
        return sb.toString();
    }

    public void deserializeDailies(String s) {
        dailies.clear();
        for (String p : s.split(";")) {
            String[] kv = p.split("=", 2);
            if (kv.length < 2) continue;
            if (kv[0].equals("q.day")) { dailiesDay = Integer.parseInt(kv[1]); continue; }
            if (!kv[0].equals("q.d")) continue;
            String[] f = kv[1].split(":");
            Quest src = findDevOrDailyTemplate(f[0]);
            if (src != null) {
                src.progress = Integer.parseInt(f[1]);
                src.claimed = f[2].equals("1");
                dailies.add(src);
            }
        }
    }

    private Quest findDevOrDailyTemplate(String key) {
        Quest[] pool = {
                new Quest("d_feed", "Покормить кота 2 раза", 2, 25, 15, null),
                new Quest("d_play", "Поиграть с котом", 1, 30, 18, null),
                new Quest("d_pet", "Погладить кота 3 раза", 3, 20, 12, null),
                new Quest("d_brush", "Причесать кота", 1, 20, 12, null),
                new Quest("d_together", "Провести время рядом с котом (2 мин)", 120, 25, 15, null),
                new Quest("d_tidy", "Убрать разбросанные игрушки", 1, 25, 15, null)
        };
        for (Quest q : pool) if (q.key.equals(key)) return q;
        return null;
    }

    public String serializeDev() {
        StringBuilder sb = new StringBuilder();
        for (Quest q : dev) sb.append(q.key).append(":").append(q.progress).append(":").append(q.claimed ? 1 : 0).append(";");
        return sb.toString();
    }

    public void deserializeDev(String s) {
        String[] tokens = s.split(";");
        int i = 0;
        for (Quest q : dev) {
            if (i >= tokens.length) break;
            String[] f = tokens[i++].split(":");
            try {
                q.progress = Integer.parseInt(f[1]);
                q.claimed = f[2].equals("1");
            } catch (Exception ignored) {}
        }
    }

    public String serializeAch() {
        return String.join(",", achievements);
    }

    public void deserializeAch(String s) {
        achievements.clear();
        for (String k : s.split(",")) if (!k.isBlank()) achievements.add(k);
    }
}
