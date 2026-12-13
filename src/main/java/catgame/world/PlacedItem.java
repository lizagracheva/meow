package catgame.world;

/** Предмет, размещённый в квартире. x,y — опорная точка: пол = низ предмета, стена = центр крепления. */
public class PlacedItem {
    public FurnitureType type;
    public float x, y;
    public int variant; // вариация цвета 0..2

    public PlacedItem(FurnitureType type, float x, float y) {
        this.type = type; this.x = x; this.y = y;
        this.variant = (int) (Math.random() * 3);
    }

    /** Прямоугольник предмета (в мировых координатах) для выбора мышью. */
    public java.awt.geom.Rectangle2D.Float bounds() {
        if (type.wall) return new java.awt.geom.Rectangle2D.Float(x - type.w / 2f, y - type.h / 2f, type.w, type.h);
        return new java.awt.geom.Rectangle2D.Float(x - type.w / 2f, y - type.h, type.w, type.h);
    }

    /** Точка, где лежит/сидит кот у этого предмета. */
    public float useX() { return x; }
    public float useY() { return y - 6; }
}