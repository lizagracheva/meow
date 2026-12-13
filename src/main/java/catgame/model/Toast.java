package catgame.model;

/** Всплывающее уведомление. */
public class Toast {
    public final String icon;
    public final String text;
    public float ttl;

    public Toast(String icon, String text, float seconds) {
        this.icon = icon; this.text = text; this.ttl = seconds;
    }

    public void update(float dt) { ttl -= dt; }

    /** 1 = только появился, 0 = исчезает (для плавной анимации). */
    public float alpha() { return Math.min(1f, Math.min(ttl, 0.6f) / 0.6f); }
}