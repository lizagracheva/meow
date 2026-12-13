package catgame.world;

import catgame.core.GameConfig;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public class Apartment {

    public enum Room {
        LIVING("Гостиная", 0, 0),
        BEDROOM("Спальня", 1, 0),
        KITCHEN("Кухня", 0, 1),
        BATH("Ванная", 1, 1);

        public final String displayName;
        public final int col, row;

        Room(String n, int col, int row) { displayName = n; this.col = col; this.row = row; }

        public Rectangle bounds() {
            return new Rectangle(col * GameConfig.ROOM_W, row * GameConfig.ROOM_H,
                    GameConfig.ROOM_W, GameConfig.ROOM_H);
        }

        public Rectangle floor() {
            return new Rectangle(col * GameConfig.ROOM_W + 14, row * GameConfig.ROOM_H + GameConfig.FLOOR_TOP,
                    GameConfig.ROOM_W - 28, GameConfig.ROOM_H - GameConfig.FLOOR_TOP - 14);
        }
    }

    public final List<PlacedItem> items = new ArrayList<>();

    public static Apartment defaultLayout() {
        Apartment a = new Apartment();
        a.add(FurnitureType.WINDOW, 400, 78);
        a.add(FurnitureType.TREE, 100, 478);
        var sofa = a.add(FurnitureType.SOFA, 320, 475);
        sofa.variant = 0;
        a.add(FurnitureType.TV, 680, 132);
        a.add(FurnitureType.CABINET, 215, 110);
        var rug = a.add(FurnitureType.RUG, 560, 425);
        rug.variant = 0;
        a.add(FurnitureType.TOY_BALL, 545, 428);
        a.add(FurnitureType.TOY_MOUSE, 600, 430);
        a.add(FurnitureType.BOX, 875, 235);
        a.add(FurnitureType.SCRATCHER, 700, 478);
        a.add(FurnitureType.LAMP, 765, 478);
        a.add(FurnitureType.WINDOW, 1200, 78);
        a.add(FurnitureType.WARDROBE, 1450, 355);
        a.add(FurnitureType.SHELF, 1345, 340);
        a.add(FurnitureType.CATBED, 1230, 480);
        var bed = a.add(FurnitureType.BED, 1030, 475);
        bed.variant = 0;
        a.add(FurnitureType.NIGHTSTAND, 868, 470);
        a.add(FurnitureType.LAMP, 1520, 486);
        a.add(FurnitureType.FRIDGE, 90, 690);
        a.add(FurnitureType.CABINET, 615, 632);
        a.add(FurnitureType.STOVE, 735, 700);
        a.add(FurnitureType.KTABLE, 430, 900);
        a.add(FurnitureType.CHAIR, 355, 912);
        a.add(FurnitureType.CHAIR, 505, 912);
        var krug = a.add(FurnitureType.RUG, 250, 958);
        krug.variant = 1;
        a.add(FurnitureType.BOWL, 230, 950);
        a.add(FurnitureType.BATHTUB, 950, 760);
        a.add(FurnitureType.SINK, 1250, 730);
        a.add(FurnitureType.TOWEL, 1420, 590);
        a.add(FurnitureType.TOILET, 1465, 715);
        a.add(FurnitureType.WASHER, 905, 965);
        a.add(FurnitureType.BASKET, 1020, 968);
        a.add(FurnitureType.PLANT, 1500, 940);
        return a;
    }

    public void upgradeLegacy() {
        items.removeIf(p ->
                (p.type == FurnitureType.PLANT && p.x < GameConfig.ROOM_W && p.y < GameConfig.ROOM_H)
                        || (p.type == FurnitureType.GARLAND && p.x < GameConfig.ROOM_W && p.y < GameConfig.ROOM_H)
                        || (p.type == FurnitureType.TOILET && !(Math.abs(p.x - 1465) < 30))
                        || (p.type == FurnitureType.BASKET && !(Math.abs(p.x - 1020) < 30))
                        || (p.type == FurnitureType.RUG && p.x > GameConfig.ROOM_W && p.y > GameConfig.ROOM_H));
        for (PlacedItem p : items) {
            switch (p.type) {
                case FRIDGE -> { if (p.x < GameConfig.ROOM_W) { p.x = 90; p.y = 690; } }
                case CABINET -> {
                    if (p.x < GameConfig.ROOM_W && p.y < GameConfig.ROOM_H) { p.x = 215; p.y = 110; }
                    else if (p.x < GameConfig.ROOM_W) { p.x = 615; p.y = 632; }
                }
                case STOVE -> { p.x = 735; p.y = 700; }
                case BOX -> { if (p.x > GameConfig.ROOM_W && p.y < GameConfig.ROOM_H) { p.x = 875; p.y = 235; } }
                case NIGHTSTAND -> { if (p.x > GameConfig.ROOM_W && p.y < GameConfig.ROOM_H) { p.x = 868; p.y = 470; } }
                case WASHER -> { p.x = 905; p.y = 965; }
                case BASKET -> { p.x = 1020; p.y = 968; }
                case SOFA -> p.variant = 0;
                case BED -> p.variant = 0;
                case RUG -> { if (Math.abs(p.x - 560) < 40 && Math.abs(p.y - 425) < 40) p.variant = 0; }
                default -> {}
            }
        }
        ensure(FurnitureType.STOVE, 735, 700);
        ensureChair(355, 912);
        ensureChair(505, 912);
        ensureRug(250, 958, 1);
        ensure(FurnitureType.TOILET, 1465, 715);
        ensure(FurnitureType.WASHER, 905, 965);
        ensure(FurnitureType.BASKET, 1020, 968);
    }

    private void ensure(FurnitureType t, float x, float y) {
        if (findType(t) == null) add(t, x, y);
    }

    private void ensureChair(float x, float y) {
        boolean exists = items.stream().anyMatch(p -> p.type == FurnitureType.CHAIR);
        if (!exists) {
            add(FurnitureType.CHAIR, x, y);
            add(FurnitureType.CHAIR, x + 150, y);
        }
    }

    private void ensureRug(float x, float y, int variant) {
        boolean exists = items.stream().anyMatch(p -> p.type == FurnitureType.RUG && Math.abs(p.x - x) < 60);
        if (!exists) {
            var r = add(FurnitureType.RUG, x, y);
            r.variant = variant;
        }
    }

    public PlacedItem add(FurnitureType t, float x, float y) {
        PlacedItem p = new PlacedItem(t, x, y);
        items.add(p);
        return p;
    }

    public Room roomAt(float x, float y) {
        int col = x >= GameConfig.ROOM_W ? 1 : 0;
        int row = y >= GameConfig.ROOM_H ? 1 : 0;
        for (Room r : Room.values()) if (r.col == col && r.row == row) return r;
        return Room.LIVING;
    }

    public record Door(float x, float y) {}

    private static final Room[][] ADJ = {
            { Room.LIVING, Room.BEDROOM },
            { Room.LIVING, Room.KITCHEN },
            { Room.BEDROOM, Room.BATH },
            { Room.KITCHEN, Room.BATH }
    };

    public static Door doorBetween(Room a, Room b) {
        if ((a == Room.LIVING && b == Room.BEDROOM) || (a == Room.BEDROOM && b == Room.LIVING))
            return new Door(GameConfig.ROOM_W, 200);
        if ((a == Room.LIVING && b == Room.KITCHEN) || (a == Room.KITCHEN && b == Room.LIVING))
            return new Door(645, GameConfig.ROOM_H);
        if ((a == Room.BEDROOM && b == Room.BATH) || (a == Room.BATH && b == Room.BEDROOM))
            return new Door(985, GameConfig.ROOM_H);
        if ((a == Room.KITCHEN && b == Room.BATH) || (a == Room.BATH && b == Room.KITCHEN))
            return new Door(GameConfig.ROOM_W, 820);
        return null;
    }

    public static java.util.List<Room> roomPath(Room from, Room to) {
        if (from == to) return java.util.List.of(from);
        java.util.ArrayDeque<java.util.List<Room>> queue = new java.util.ArrayDeque<>();
        java.util.HashSet<Room> seen = new java.util.HashSet<>();
        seen.add(from);
        queue.add(java.util.List.of(from));
        while (!queue.isEmpty()) {
            var p = queue.poll();
            Room last = p.get(p.size() - 1);
            for (Room[] e : ADJ) {
                Room nxt = e[0] == last ? e[1] : (e[1] == last ? e[0] : null);
                if (nxt == null || !seen.add(nxt)) continue;
                var np = new java.util.ArrayList<>(p);
                np.add(nxt);
                if (nxt == to) return np;
                queue.add(np);
            }
        }
        return java.util.List.of(from);
    }

    public List<PlacedItem> inRoom(Room room) {
        Rectangle b = room.bounds();
        List<PlacedItem> out = new ArrayList<>();
        for (PlacedItem p : items) {
            if (b.contains(p.x, p.y - (p.type.wall ? p.type.h / 2f : p.type.h / 2f))) out.add(p);
        }
        return out;
    }

    public PlacedItem find(Predicate<PlacedItem> cond) {
        for (PlacedItem p : items) if (cond.test(p)) return p;
        return null;
    }

    public PlacedItem findType(FurnitureType t) { return find(p -> p.type == t); }

    public PlacedItem nearestWith(float x, float y, FurnitureType.Feature feature) {
        PlacedItem best = null;
        double bestD = Double.MAX_VALUE;
        for (PlacedItem p : items) {
            if (!p.type.has(feature)) continue;
            double d = (p.x - x) * (p.x - x) + (p.y - y) * (p.y - y);
            if (d < bestD) { bestD = d; best = p; }
        }
        return best;
    }

    public PlacedItem randomWith(FurnitureType.Feature feature) {
        List<PlacedItem> pool = items.stream().filter(p -> p.type.has(feature)).toList();
        return pool.isEmpty() ? null : pool.get((int) (Math.random() * pool.size()));
    }

    public PlacedItem itemAt(float x, float y) {
        for (int i = items.size() - 1; i >= 0; i--) {
            PlacedItem p = items.get(i);
            if (p.type == FurnitureType.RUG) continue;
            if (p.bounds().contains(x, y)) return p;
        }
        return null;
    }

    public int countType(FurnitureType t) {
        return (int) items.stream().filter(p -> p.type == t).count();
    }

    public String serialize() {
        StringBuilder sb = new StringBuilder();
        for (PlacedItem p : items) {
            sb.append(p.type.name()).append(",").append(Math.round(p.x)).append(",")
                    .append(Math.round(p.y)).append(",").append(p.variant).append(";");
        }
        return sb.toString();
    }

    public void deserialize(String s) {
        items.clear();
        if (s == null || s.isBlank()) { copyFrom(defaultLayout()); return; }
        for (String token : s.split(";")) {
            if (token.isBlank()) continue;
            String[] f = token.split(",");
            try {
                FurnitureType t = FurnitureType.valueOf(f[0]);
                PlacedItem p = new PlacedItem(t, Float.parseFloat(f[1]), Float.parseFloat(f[2]));
                p.variant = Integer.parseInt(f[3]);
                items.add(p);
            } catch (Exception ignored) {}
        }
    }

    public void copyFrom(Apartment other) {
        items.clear();
        for (PlacedItem p : other.items) {
            PlacedItem np = new PlacedItem(p.type, p.x, p.y);
            np.variant = p.variant;
            items.add(np);
        }
    }
}