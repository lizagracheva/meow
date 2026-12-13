package catgame.save;

import catgame.core.GameTime;
import catgame.model.*;
import catgame.world.FurnitureType;
import catgame.world.PlacedItem;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

public final class SaveManager {
    private static final Logger LOG = LoggerFactory.getLogger(SaveManager.class);

    private static final Path DIR;
    private static final Path FILE;

    static {
        String os = System.getProperty("os.name", "").toLowerCase();
        Path base;
        if (os.contains("win")) {
            base = Path.of(System.getProperty("user.home", "."), "AppData", "Roaming", "MeowHome");
        } else if (os.contains("mac")) {
            base = Path.of(System.getProperty("user.home", "."), "Library", "Application Support", "MeowHome");
        } else {
            base = Path.of(System.getProperty("user.home", "."), ".meowhome");
        }
        DIR = base;
        FILE = base.resolve("save.json");
    }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    private SaveManager() {}

    public static Path savePath() { return FILE; }
    public static boolean exists() {
        return Files.exists(FILE) && Files.isRegularFile(FILE);
    }
    public static void delete() { try { Files.deleteIfExists(FILE); } catch (IOException ignored) {} }

    public static void save(GameState gs) throws IOException {
        JsonObject root = new JsonObject();
        root.addProperty("version", 2);

        root.addProperty("totalMinutes", gs.time.getTotalGameMinutes());
        root.addProperty("dayCount", gs.time.getDayCount());
        root.addProperty("weather", gs.time.weather().name());

        JsonObject set = new JsonObject();
        set.addProperty("speed", gs.settings.speed);
        set.addProperty("sound", gs.settings.sound);
        set.addProperty("music", gs.settings.music);
        set.addProperty("newYearTheme", gs.settings.newYearTheme);
        root.add("settings", set);

        JsonObject cat = new JsonObject();
        cat.addProperty("name", gs.cat.name);
        cat.addProperty("appearance", gs.cat.appearance.name());
        cat.addProperty("personality", gs.cat.personality.name());
        cat.addProperty("hunger", gs.cat.hunger);
        cat.addProperty("energy", gs.cat.energy);
        cat.addProperty("fun", gs.cat.fun);
        cat.addProperty("cleanliness", gs.cat.cleanliness);
        cat.addProperty("trust", gs.cat.trust);
        JsonArray worn = new JsonArray();
        for (var a : gs.cat.worn) worn.add(a.name());
        cat.add("worn", worn);
        root.add("cat", cat);

        JsonObject pl = new JsonObject();
        pl.addProperty("coins", gs.player.coins);
        pl.addProperty("xp", gs.player.xp);
        pl.addProperty("level", gs.player.level);
        pl.addProperty("petCount", gs.player.petCount);
        pl.addProperty("toysBought", gs.player.toysBought);
        pl.addProperty("decorBought", gs.player.decorBought);
        pl.addProperty("furnitureBought", gs.player.furnitureBought);
        pl.addProperty("minigamesPlayed", gs.player.minigamesPlayed);
        root.add("player", pl);

        root.add("foods", mapToTree(gs.inv.foods));
        root.add("items", mapToTree(gs.inv.items));
        root.add("furnitureStock", mapToTree(gs.inv.furnitureStock));
        JsonArray acc = new JsonArray();
        for (var e : gs.inv.accessories.entrySet()) if (e.getValue()) acc.add(e.getKey());
        root.add("accessories", acc);

        root.addProperty("bowlFood", gs.bowlFood != null ? gs.bowlFood.name() : null);
        root.addProperty("selectedFood", gs.selectedFood.name());

        JsonArray furn = new JsonArray();
        for (var p : gs.apartment.items) {
            JsonObject o = new JsonObject();
            o.addProperty("type", p.type.name());
            o.addProperty("x", p.x);
            o.addProperty("y", p.y);
            o.addProperty("variant", p.variant);
            furn.add(o);
        }
        root.add("furniture", furn);

        JsonArray dailies = new JsonArray();
        for (var q : gs.quests.dailies) dailies.add(questToJson(q));
        root.add("dailies", dailies);

        JsonArray dev = new JsonArray();
        for (var q : gs.quests.dev) dev.add(questToJson(q));
        root.add("dev", dev);

        JsonArray ach = new JsonArray();
        for (var a : gs.quests.achievements) ach.add(a);
        root.add("achievements", ach);

        root.addProperty("dailiesDay", gs.quests.dailiesDay);
        root.addProperty("feedCount", gs.quests.feedCount);
        root.addProperty("sleepCount", gs.quests.sleepCount);

        JsonObject hab = new JsonObject();
        hab.add("actions", GSON.toJsonTree(gs.habits.actions));
        hab.add("toys", GSON.toJsonTree(gs.habits.toys));
        hab.add("foods", GSON.toJsonTree(gs.habits.foods));
        hab.add("places", GSON.toJsonTree(gs.habits.places));
        root.add("habits", hab);

        root.addProperty("giftAvailable", gs.events.giftAvailable);
        root.addProperty("messActive", gs.events.messActive);
        JsonArray gal = new JsonArray();
        for (var n : gs.petGallery) gal.add(n);
        root.add("petGallery", gal);

        Files.createDirectories(DIR);
        Files.writeString(FILE, GSON.toJson(root), StandardCharsets.UTF_8);
        LOG.info("Игра сохранена: день {}, {} монет, {} предметов мебели",
                gs.time.getDayCount(), gs.player.coins, gs.apartment.items.size());
    }

    private static JsonObject questToJson(QuestSystem.Quest q) {
        JsonObject o = new JsonObject();
        o.addProperty("key", q.key);
        o.addProperty("progress", q.progress);
        o.addProperty("claimed", q.claimed);
        return o;
    }

    @SuppressWarnings("unchecked")
    private static JsonObject mapToTree(Map map) {
        JsonObject o = new JsonObject();
        for (Object e : map.entrySet()) {
            java.util.Map.Entry entry = (java.util.Map.Entry) e;
            o.addProperty(String.valueOf(entry.getKey()), String.valueOf(entry.getValue()));
        }
        return o;
    }

    public static void load(GameState gs) throws IOException {
        String data = Files.readString(FILE, StandardCharsets.UTF_8);

        if (!data.trim().startsWith("{")) {
            gs.deserialize(data);
            gs.apartment.upgradeLegacy();
            LOG.info("Загружено старое сохранение (v1) с автообновлением квартиры");
            return;
        }

        JsonObject root = JsonParser.parseString(data).getAsJsonObject();

        gs.time.setTotalGameMinutes(root.get("totalMinutes").getAsFloat());
        gs.time.setDayCount(root.get("dayCount").getAsInt());
        gs.time.setWeather(GameTime.Weather.valueOf(root.get("weather").getAsString()));

        var set = root.getAsJsonObject("settings");
        gs.settings.speed = set.get("speed").getAsInt();
        gs.settings.sound = set.get("sound").getAsBoolean();
        gs.settings.music = set.get("music").getAsBoolean();
        gs.settings.newYearTheme = set.get("newYearTheme").getAsBoolean();

        var cat = root.getAsJsonObject("cat");
        gs.cat.name = cat.get("name").getAsString();
        gs.cat.appearance = Appearance.valueOf(cat.get("appearance").getAsString());
        gs.cat.personality = Personality.valueOf(cat.get("personality").getAsString());
        gs.cat.hunger = cat.get("hunger").getAsFloat();
        gs.cat.energy = cat.get("energy").getAsFloat();
        gs.cat.fun = cat.get("fun").getAsFloat();
        gs.cat.cleanliness = cat.get("cleanliness").getAsFloat();
        gs.cat.trust = cat.get("trust").getAsFloat();
        gs.cat.worn.clear();
        for (var e : cat.getAsJsonArray("worn")) {
            gs.cat.worn.add(Cat.Accessory.valueOf(e.getAsString()));
        }

        var pl = root.getAsJsonObject("player");
        gs.player.coins = pl.get("coins").getAsInt();
        gs.player.xp = pl.get("xp").getAsInt();
        gs.player.level = pl.get("level").getAsInt();
        gs.player.petCount = pl.get("petCount").getAsInt();
        gs.player.toysBought = pl.get("toysBought").getAsInt();
        gs.player.decorBought = pl.get("decorBought").getAsInt();
        gs.player.furnitureBought = pl.get("furnitureBought").getAsInt();
        gs.player.minigamesPlayed = pl.get("minigamesPlayed").getAsInt();

        gs.inv.foods.clear();
        for (var e : root.getAsJsonObject("foods").entrySet())
            gs.inv.foods.put(FoodType.valueOf(e.getKey()), Integer.parseInt(e.getValue().getAsString()));
        gs.inv.items.clear();
        for (var e : root.getAsJsonObject("items").entrySet())
            gs.inv.items.put(e.getKey(), Integer.parseInt(e.getValue().getAsString()));
        gs.inv.furnitureStock.clear();
        for (var e : root.getAsJsonObject("furnitureStock").entrySet())
            gs.inv.furnitureStock.put(e.getKey(), Integer.parseInt(e.getValue().getAsString()));
        gs.inv.accessories.clear();
        for (var e : root.getAsJsonArray("accessories")) gs.inv.accessories.put(e.getAsString(), true);

        gs.bowlFood = root.has("bowlFood") && !root.get("bowlFood").isJsonNull()
                ? FoodType.valueOf(root.get("bowlFood").getAsString())
                : null;
        gs.selectedFood = FoodType.valueOf(root.get("selectedFood").getAsString());
        gs.lastFedFood = gs.bowlFood;

        gs.apartment.items.clear();
        for (var e : root.getAsJsonArray("furniture")) {
            JsonObject o = e.getAsJsonObject();
            var p = new PlacedItem(FurnitureType.valueOf(o.get("type").getAsString()),
                    o.get("x").getAsFloat(), o.get("y").getAsFloat());
            p.variant = o.get("variant").getAsInt();
            gs.apartment.items.add(p);
        }

        gs.quests.dailies.clear();
        for (var e : root.getAsJsonArray("dailies")) {
            var o = e.getAsJsonObject();
            var q = QuestSystem.createDaily(o.get("key").getAsString());
            if (q != null) {
                q.progress = o.get("progress").getAsInt();
                q.claimed = o.get("claimed").getAsBoolean();
                gs.quests.dailies.add(q);
            }
        }
        gs.quests.dailiesDay = root.get("dailiesDay").getAsInt();
        for (var e : root.getAsJsonArray("dev")) {
            var o = e.getAsJsonObject();
            String key = o.get("key").getAsString();
            for (var q : gs.quests.dev) {
                if (q.key.equals(key)) {
                    q.progress = o.get("progress").getAsInt();
                    q.claimed = o.get("claimed").getAsBoolean();
                }
            }
        }
        gs.quests.achievements.clear();
        for (var e : root.getAsJsonArray("achievements")) gs.quests.achievements.add(e.getAsString());
        gs.quests.feedCount = root.get("feedCount").getAsInt();
        gs.quests.sleepCount = root.get("sleepCount").getAsInt();

        var hab = root.getAsJsonObject("habits");
        gs.habits.actions.clear();
        for (var e : hab.getAsJsonObject("actions").entrySet())
            gs.habits.actions.put(e.getKey(), Integer.parseInt(e.getValue().getAsString()));
        gs.habits.toys.clear();
        for (var e : hab.getAsJsonObject("toys").entrySet())
            gs.habits.toys.put(e.getKey(), Integer.parseInt(e.getValue().getAsString()));
        gs.habits.foods.clear();
        for (var e : hab.getAsJsonObject("foods").entrySet())
            gs.habits.foods.put(e.getKey(), Integer.parseInt(e.getValue().getAsString()));
        gs.habits.places.clear();
        for (var e : hab.getAsJsonObject("places").entrySet())
            gs.habits.places.put(e.getKey(), Integer.parseInt(e.getValue().getAsString()));

        gs.events.giftAvailable = root.get("giftAvailable").getAsBoolean();
        gs.events.messActive = root.get("messActive").getAsBoolean();

        gs.petGallery.clear();
        for (var e : root.getAsJsonArray("petGallery")) gs.petGallery.add(e.getAsString());

        gs.cat.clampNeeds();
        LOG.info("Игра загружена (JSON): кот {}, день {}, уровень {}",
                gs.cat.name, gs.time.getDayCount(), gs.player.level);
    }
}