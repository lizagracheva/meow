package catgame.model;

import catgame.ai.CatBrain;
import catgame.ai.Spawn;
import catgame.ai.WorldEvents;
import catgame.core.GameTime;
import catgame.world.Apartment;

import java.util.ArrayList;
import java.util.List;

/** Центральное состояние игры. */
public class GameState {

    public GameTime time = new GameTime();
    public Cat cat = new Cat();
    public Player player = new Player();
    public Inventory inv = new Inventory();
    public Apartment apartment = Apartment.defaultLayout();
    public QuestSystem quests = new QuestSystem();
    public Habits habits = new Habits();
    public Settings settings = new Settings();
    public CatBrain brain;
    public WorldEvents events;

    /** Что выбрано на «полке с кормом» — ляжет в миску при кормлении. */
    public FoodType selectedFood = FoodType.DRY;
    /** Порция корма, лежащая в миске сейчас (null — миска пуста). */
    public FoodType bowlFood = null;
    public FoodType lastFedFood = null;

    /** Очередь уведомлений. */
    public final List<Toast> toasts = new ArrayList<>();
    /** Очередь частиц для отрисовки (сердечки, искры, монетки). */
    public final List<Spawn> spawnQueue = new ArrayList<>();
    /** Очередь звуков: meow, purr, pop, coin, level, thud, click. */
    public final List<String> soundQueue = new ArrayList<>();

    public boolean editMode = false;

    /** Баннер «новый уровень»: оставшиеся секунды показа. */
    public float levelUpBanner = 0;

    /** Галерея питомцев (имена всех созданных котов). */
    public final List<String> petGallery = new ArrayList<>();

    private float questRefresh = 0;
    private float togetherAccum = 0;

    public GameState() {
        brain = new CatBrain(this);
        events = new WorldEvents(this);
        quests.newDay(time.dayCount());
    }

    // ---- Точка «игрока» (куда кот подходит «к хозяину») ----
    public float playerAnchorX() { return 430; }
    public float playerAnchorY() { return 455; }

    public void newGame(String name, Appearance ap, Personality p) {
        cat.name = name;
        cat.appearance = ap;
        cat.personality = p;
        cat.hunger = 30; cat.energy = 80; cat.fun = 60; cat.cleanliness = 90; cat.trust = 25;
        apartment = Apartment.defaultLayout();
        time = new GameTime();
        player = new Player();
        quests = new QuestSystem();
        habits = new Habits();
        inv = new Inventory();
        brain = new CatBrain(this);
        events = new WorldEvents(this);
        quests.newDay(time.dayCount());
        petGallery.add(name);
        addToast("🏡", "Добро пожаловать домой, " + name + "!");
        addToast("❓", "Нажмите на кота, чтобы познакомиться!");
    }

    /** Основной шаг игры. dtReal — реальные секунды. */
    public void step(float dtReal) {
        float dtHours = dtReal * settings.speed / 60f; // 1 реальная минута = 1 игровой час (при x1)
        if (settings.newYearTheme) time.forceSnow();   // в новогодней теме за окном всегда снег
        time.update(dtHours, dtReal);

        // новый игровой день → свежие ежедневные задания
        if (quests.dailiesDay != time.dayCount()) {
            quests.newDay(time.dayCount());
            addToast("🌅", "Новый день! Ежедневные задания обновлены.");
        }

        cat.updateAnim(dtReal);
        cat.updateNeeds(dtHours, cat.personality);
        brain.update(dtReal);
        events.update(dtReal);

        // время, проведённое рядом с котом
        float dx = cat.x - playerAnchorX(), dy = cat.y - playerAnchorY();
        if (Math.hypot(dx, dy) < 220 && !editMode) {
            togetherAccum += dtReal;
            cat.spentTimeTogether(dtReal * 0.06f);
            if (togetherAccum >= 5) { quests.onTogether(togetherAccum); togetherAccum = 0; }
        }

        // периодическое обновление заданий/достижений
        questRefresh -= dtReal;
        if (questRefresh <= 0) {
            questRefresh = 3;
            int decor = QuestSystem.countDecor(apartment.items);
            int furniture = QuestSystem.countFurniture(apartment.items);
            var news = quests.refresh(player, cat, key -> switch (key) {
                case "first_toy" -> player.toysBought;
                case "buy_catbed" -> apartment.countType(catgame.world.FurnitureType.CATBED);
                case "buy_scratcher" -> apartment.countType(catgame.world.FurnitureType.SCRATCHER);
                case "trust50" -> Math.round(cat.trust);
                case "friend100" -> Math.round(cat.trust);
                case "furniture5" -> player.furnitureBought;
                case "decor15" -> decor;
                case "level5" -> player.level;
                default -> -1;
            });
            for (String n : news) addToast("🏅", n);
        }

        if (levelUpBanner > 0) levelUpBanner -= dtReal;

        // уведомления
        for (var it = toasts.iterator(); it.hasNext(); ) {
            Toast t = it.next();
            t.update(dtReal);
            if (t.ttl <= 0) it.remove();
        }
        while (toasts.size() > 4) toasts.remove(0);
    }

    public void addToast(String icon, String text) {
        toasts.add(new Toast(icon, text, 4.5f));
    }

    public void spawn(String kind, float x, float y) {
        spawnQueue.add(new Spawn(kind, x, y));
    }

    /** Начисление опыта с обработкой нового уровня. */
    public void addXp(int amount, String reason) {
        if (player.addXp(amount)) {
            int bonus = player.level * 10;
            player.addCoins(bonus);
            levelUpBanner = 3f;
            addToast("⭐", "Новый уровень: " + player.level + "! Награда: " + bonus + " монеток");
            soundQueue.add("level");
            if (player.level >= 5) inv.grantAccessory("HAT_SANTA");
        }
    }

    /** Положить выбранную порцию корма в миску. */
    public boolean feedBowl() {
        FoodType f = selectedFood;
        if (!inv.takeFood(f)) {
            addToast(f.icon, f.displayName + " закончился — купите в магазине");
            return false;
        }
        bowlFood = f;
        lastFedFood = f;
        soundQueue.add("pop");
        addToast(f.icon, "Порция «" + f.displayName + "» в миске");
        // кот тут же отправляется к миске, если голоден
        var bowl = apartment.findType(catgame.world.FurnitureType.BOWL);
        if (bowl != null && cat.hunger > 25) brain.goToExternal(bowl, catgame.ai.Activity.EAT);
        return true;
    }

    // ---- Сохранение ----
    public String serialize() {
        StringBuilder sb = new StringBuilder();
        sb.append("v=1\n");
        sb.append(time.serialize()).append("\n");
        sb.append(settings.serialize()).append("\n");
        sb.append("cat.name=").append(cat.name).append("\n");
        sb.append("cat.appearance=").append(cat.appearance.name()).append("\n");
        sb.append("cat.personality=").append(cat.personality.name()).append("\n");
        sb.append("cat.stats=").append(round(cat.hunger)).append(",").append(round(cat.energy)).append(",")
                .append(round(cat.fun)).append(",").append(round(cat.cleanliness)).append(",").append(round(cat.trust)).append("\n");
        sb.append("cat.worn=");
        StringBuilder worn = new StringBuilder();
        for (Cat.Accessory a : cat.worn) worn.append(a.name()).append(",");
        sb.append(worn).append("\n");
        sb.append("player.coins=").append(player.coins).append("\n");
        sb.append("player.xp=").append(player.xp).append("\n");
        sb.append("player.level=").append(player.level).append("\n");
        sb.append("player.counters=").append(player.petCount).append(",").append(player.toysBought).append(",")
                .append(player.decorBought).append(",").append(player.furnitureBought).append(",").append(player.minigamesPlayed).append("\n");
        sb.append("inv.foods=");
        for (var e : inv.foods.entrySet()) sb.append(e.getKey().name()).append(":").append(e.getValue()).append(",");
        sb.append("\n");
        sb.append("inv.items=");
        for (var e : inv.items.entrySet()) sb.append(e.getKey()).append(":").append(e.getValue()).append(",");
        sb.append("\n");
        sb.append("inv.furniture=");
        for (var e : inv.furnitureStock.entrySet()) sb.append(e.getKey()).append(":").append(e.getValue()).append(",");
        sb.append("\n");
        sb.append("inv.acc=");
        for (var e : inv.accessories.entrySet()) if (e.getValue()) sb.append(e.getKey()).append(",");
        sb.append("\n");
        sb.append("apartment=").append(apartment.serialize()).append("\n");
        sb.append("quests.dailies=").append(quests.serializeDailies()).append("\n");
        sb.append("quests.dev=").append(quests.serializeDev()).append("\n");
        sb.append("quests.ach=").append(quests.serializeAch()).append("\n");
        sb.append("quests.counters=").append(quests.feedCount).append(",").append(quests.sleepCount).append("\n");
        sb.append("habits=").append(habits.serialize()).append("\n");
        sb.append("bowl=").append(bowlFood != null ? bowlFood.name() : "-").append("\n");
        sb.append("gallery=");
        for (String n : petGallery) sb.append(n).append("|");
        sb.append("\n");
        sb.append(events.serialize()).append("\n");
        return sb.toString();
    }

    public void deserialize(String text) {
        String[] lines = text.split("\n");
        for (String line : lines) {
            if (line.startsWith("time.")) { time.deserialize(line); continue; }
            if (line.startsWith("set.")) { settings.deserialize(line); continue; }
            if (line.startsWith("ev.")) { events.deserialize(line); continue; }
            String[] kv = line.split("=", 2);
            if (kv.length < 2) continue;
            String k = kv[0], v = kv[1];
            switch (k) {
                case "cat.name" -> cat.name = v;
                case "cat.appearance" -> cat.appearance = Appearance.valueOf(v);
                case "cat.personality" -> cat.personality = Personality.valueOf(v);
                case "cat.stats" -> {
                    String[] f = v.split(",");
                    cat.hunger = Float.parseFloat(f[0]);
                    cat.energy = Float.parseFloat(f[1]);
                    cat.fun = Float.parseFloat(f[2]);
                    cat.cleanliness = Float.parseFloat(f[3]);
                    cat.trust = Float.parseFloat(f[4]);
                }
                case "cat.worn" -> {
                    cat.worn.clear();
                    for (String a : v.split(",")) {
                        if (!a.isBlank()) try { cat.worn.add(Cat.Accessory.valueOf(a)); } catch (Exception ignored) {}
                    }
                }
                case "player.coins" -> player.coins = Integer.parseInt(v);
                case "player.xp" -> player.xp = Integer.parseInt(v);
                case "player.level" -> player.level = Integer.parseInt(v);
                case "player.counters" -> {
                    String[] f = v.split(",");
                    player.petCount = Integer.parseInt(f[0]);
                    player.toysBought = Integer.parseInt(f[1]);
                    player.decorBought = Integer.parseInt(f[2]);
                    player.furnitureBought = Integer.parseInt(f[3]);
                    player.minigamesPlayed = Integer.parseInt(f[4]);
                }
                case "inv.foods" -> {
                    inv.foods.clear();
                    for (String p : v.split(",")) {
                        if (p.isBlank()) continue;
                        String[] f = p.split(":");
                        try { inv.foods.put(FoodType.valueOf(f[0]), Integer.parseInt(f[1])); } catch (Exception ignored) {}
                    }
                }
                case "inv.items" -> {
                    inv.items.clear();
                    for (String p : v.split(",")) {
                        if (p.isBlank()) continue;
                        String[] f = p.split(":");
                        try { inv.items.put(f[0], Integer.parseInt(f[1])); } catch (Exception ignored) {}
                    }
                }
                case "inv.furniture" -> {
                    inv.furnitureStock.clear();
                    for (String p : v.split(",")) {
                        if (p.isBlank()) continue;
                        String[] f = p.split(":");
                        try { inv.furnitureStock.put(f[0], Integer.parseInt(f[1])); } catch (Exception ignored) {}
                    }
                }
                case "inv.acc" -> {
                    inv.accessories.clear();
                    for (String a : v.split(",")) {
                        if (!a.isBlank()) try { inv.accessories.put(a, true); } catch (Exception ignored) {}
                    }
                }
                case "apartment" -> apartment.deserialize(v);
                case "quests.dailies" -> quests.deserializeDailies(v);
                case "quests.dev" -> quests.deserializeDev(v);
                case "quests.ach" -> quests.deserializeAch(v);
                case "quests.counters" -> {
                    String[] f = v.split(",");
                    quests.feedCount = Integer.parseInt(f[0]);
                    quests.sleepCount = Integer.parseInt(f[1]);
                }
                case "habits" -> habits.deserialize(v);
                case "bowl" -> bowlFood = v.equals("-") ? null : FoodType.valueOf(v);
                case "gallery" -> {
                    petGallery.clear();
                    for (String n : v.split("\\|")) if (!n.isBlank()) petGallery.add(n);
                }
                default -> {}
            }
        }
        cat.clampNeeds();
        brain = new CatBrain(this);
        events = new WorldEvents(this);
    }

    private static int round(float v) { return Math.round(v); }
}
