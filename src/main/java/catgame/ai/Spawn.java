package catgame.ai;

/** Заявка на визуальную частицу: сердечко, искра, монетка, zzz и т.п. */
public class Spawn {
    public final String kind;
    public final float x, y;

    public Spawn(String kind, float x, float y) {
        this.kind = kind; this.x = x; this.y = y;
    }
}
