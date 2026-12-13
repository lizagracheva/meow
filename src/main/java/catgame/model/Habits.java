package catgame.model;

import java.util.LinkedHashMap;
import java.util.Map;

/** Привычки кота: запоминает, что игрок делает чаще, любимые места, игрушки и еду. */
public class Habits {

    public final Map<String, Integer> actions = new LinkedHashMap<>();   // PET, SCRATCH, PLAY, CALL, TREAT, BRUSH, HOLD
    public final Map<String, Integer> toys = new LinkedHashMap<>();      // id игрушки
    public final Map<String, Integer> foods = new LinkedHashMap<>();     // FoodType.name()
    public final Map<String, Integer> places = new LinkedHashMap<>();    // id комнаты или предмета

    public void count(Map<String, Integer> map, String key, int n) {
        if (key == null) return;
        map.merge(key, n, Integer::sum);
        // ограничим рост счётчиков, чтобы «любимое» менялось со временем
        if (map.get(key) > 400) map.replaceAll((k, v) -> v / 2);
    }

    public String favorite(Map<String, Integer> map, int minCount) {
        String best = null; int bestN = 0;
        for (var e : map.entrySet()) if (e.getValue() > bestN) { bestN = e.getValue(); best = e.getKey(); }
        return bestN >= minCount ? best : null;
    }

    public String favoriteAction() { return favorite(actions, 6); }
    public String favoriteToy() { return favorite(toys, 4); }
    public String favoriteFood() { return favorite(foods, 3); }
    public String favoritePlace() { return favorite(places, 5); }

    public static String actionLabel(String key) {
        if (key == null) return null;
        return switch (key) {
            case "PET" -> "поглаживание"; case "SCRATCH" -> "почесать за ушком";
            case "PLAY" -> "игра"; case "CALL" -> "зови и подвижки";
            case "TREAT" -> "лакомства"; case "BRUSH" -> "причёсывание";
            case "HOLD" -> "сидеть на руках"; default -> key.toLowerCase();
        };
    }

    // ---- Сохранение: map1|k1:n1,k2:n2||map2|... ----
    private static String encMap(Map<String, Integer> m) {
        StringBuilder sb = new StringBuilder();
        for (var e : m.entrySet()) sb.append(e.getKey()).append(":").append(e.getValue()).append(",");
        return sb.toString();
    }

    private static void decMap(String s, Map<String, Integer> m) {
        m.clear();
        if (s == null || s.isBlank()) return;
        for (String p : s.split(",")) {
            if (p.isBlank()) continue;
            String[] kv = p.split(":");
            try { m.put(kv[0], Integer.parseInt(kv[1])); } catch (Exception ignored) {}
        }
    }

    public String serialize() {
        return encMap(actions) + "|" + encMap(toys) + "|" + encMap(foods) + "|" + encMap(places);
    }

    public void deserialize(String s) {
        if (s == null || s.isBlank()) return;
        String[] parts = s.split("\\|", -1);
        if (parts.length >= 4) {
            decMap(parts[0], actions); decMap(parts[1], toys);
            decMap(parts[2], foods); decMap(parts[3], places);
        }
    }
}
