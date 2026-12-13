package catgame.core;

/** Игровое время суток, фазы дня и погода. Сутки = GameConfig.DAY_MINUTES реальных минут (при x1). */
public class GameTime {

    public enum Phase { MORNING, DAY, EVENING, NIGHT }

    public enum Weather { SUN, RAIN, SNOW }

    private float totalGameMinutes;   // с начала игры
    private int dayCount = 1;
    private Weather weather = Weather.SUN;
    private float weatherTimer = 3f;  // часов до следующей смены погоды
    private float rainAmount = 0f;    // плавное появление/исчезновение осадков 0..1
    private float cloudOffset = 0f;   // смещение облаков

    public GameTime() { totalGameMinutes = 8 * 60f; } // новая игра: утро 8:00

    /** Обновление. dtHours — сколько игровых часов прошло за кадр. */
    public void update(float dtHours, float dtReal) {
        float prevTotal = totalGameMinutes;
        totalGameMinutes += dtHours * 60f;
        if ((int)(prevTotal / (24f * 60f)) != (int)(totalGameMinutes / (24f * 60f))) {
            dayCount++;
        }
        cloudOffset += dtReal * 8f;

        weatherTimer -= dtHours;
        if (weatherTimer <= 0) {
            weatherTimer = 2f + (float)(Math.random() * 4f);
            double r = Math.random();
            Weather nw = r < 0.55 ? Weather.SUN : (r < 0.82 ? Weather.RAIN : Weather.SNOW);
            if (nw != weather) weather = nw;
        }
        // плавный переход осадков
        float target = weather == Weather.SUN ? 0f : 1f;
        rainAmount += (target - rainAmount) * Math.min(1f, dtReal * 0.8f);
    }

    public float hour() { return (totalGameMinutes / 60f) % 24f; }
    public float totalHours() { return totalGameMinutes / 60f; }
    public int dayCount() { return dayCount; }
    public Weather weather() { return weather; }
    public float rainAmount() { return rainAmount; }
    public float cloudOffset() { return cloudOffset; }

    // геттеры/сеттеры — для сохранения через Gson
    public float getTotalGameMinutes() { return totalGameMinutes; }
    public void setTotalGameMinutes(float v) { totalGameMinutes = v; }
    public int getDayCount() { return dayCount; }
    public void setDayCount(int v) { dayCount = v; }
    public void setWeather(Weather w) { weather = w; }

    public boolean isNight() { float h = hour(); return h < 6f || h >= 22f; }

    public Phase phase() {
        float h = hour();
        if (h >= 6 && h < 12) return Phase.MORNING;
        if (h >= 12 && h < 18) return Phase.DAY;
        if (h >= 18 && h < 22) return Phase.EVENING;
        return Phase.NIGHT;
    }

    public String phaseName() {
        return switch (phase()) { case MORNING -> "Утро"; case DAY -> "День"; case EVENING -> "Вечер"; case NIGHT -> "Ночь"; };
    }

    public String weatherName() {
        return switch (weather) { case SUN -> "Солнечно"; case RAIN -> "Дождь"; case SNOW -> "Снег"; };
    }

    public String weatherIcon() {
        return switch (weather) { case SUN -> "☀"; case RAIN -> "☂"; case SNOW -> "❄"; };
    }

    /** Новогодняя тема: снег идёт всегда. */
    public void forceSnow() {
        weather = Weather.SNOW;
        if (weatherTimer < 600) weatherTimer = 600;
    }

    public String clockText() {
        int h = (int) hour();
        int m = (int) ((hour() - h) * 60f);
        return String.format("%02d:%02d", h, m);
    }

    /** Наложение освещения квартиры (ARGB) в зависимости от времени суток. */
    public int lightOverlay() {
        float h = hour();
        // ключевые точки: [час, r, g, b, alpha]
        float[][] keys = {
                {0f,   24,  34,  84, 132},
                {5f,   44,  50, 100, 108},
                {7f,  255, 185, 120,  55},
                {10f, 255, 243, 205,  25},
                {14f, 255, 255, 255,   0},
                {17.5f, 255, 210, 150, 25},
                {19f, 255, 150,  85,  60},
                {21f,  95,  82, 138,  92},
                {23f,  24,  34,  84, 132},
                {24f,  24,  34,  84, 132},
        };
        float[] a = keys[0], b = keys[keys.length - 1];
        for (int i = 0; i < keys.length - 1; i++) {
            if (h >= keys[i][0] && h <= keys[i + 1][0]) { a = keys[i]; b = keys[i + 1]; break; }
        }
        float t = (b[0] == a[0]) ? 0 : (h - a[0]) / (b[0] - a[0]);
        int r = Math.round(a[1] + (b[1] - a[1]) * t);
        int g = Math.round(a[2] + (b[2] - a[2]) * t);
        int bl = Math.round(a[3] + (b[3] - a[3]) * t);
        int al = Math.round(a[4] + (b[4] - a[4]) * t);
        return (al << 24) | (r << 16) | (g << 8) | bl;
    }

    /** Верхний цвет неба за окном. */
    public int skyTop() {
        float h = hour();
        float[][] keys = {
                {0f,   14,  20,  52},
                {5f,   46,  52,  96},
                {7f,  255, 176, 130},
                {10f, 150, 205, 245},
                {14f, 130, 190, 240},
                {18f, 255, 160,  95},
                {20f, 120,  80, 130},
                {22f,  18,  26,  60},
                {24f,  14,  20,  52},
        };
        return lerpColor(keys, h);
    }

    /** Нижний цвет неба за окном (у горизонта). */
    public int skyBottom() {
        float h = hour();
        float[][] keys = {
                {0f,   30,  38,  78},
                {5f,   90,  86, 130},
                {7f,  255, 214, 170},
                {10f, 205, 235, 250},
                {14f, 190, 228, 248},
                {18f, 255, 205, 140},
                {20f, 170, 110, 140},
                {22f,  36,  44,  84},
                {24f,  30,  38,  78},
        };
        return lerpColor(keys, h);
    }

    private static int lerpColor(float[][] keys, float h) {
        float[] a = keys[0], b = keys[keys.length - 1];
        for (int i = 0; i < keys.length - 1; i++) {
            if (h >= keys[i][0] && h <= keys[i + 1][0]) { a = keys[i]; b = keys[i + 1]; break; }
        }
        float t = (b[0] == a[0]) ? 0 : (h - a[0]) / (b[0] - a[0]);
        int r = Math.round(a[1] + (b[1] - a[1]) * t);
        int g = Math.round(a[2] + (b[2] - a[2]) * t);
        int bl = Math.round(a[3] + (b[3] - a[3]) * t);
        return 0xFF000000 | (r << 16) | (g << 8) | bl;
    }

    /** Позиция солнца/луны в окне: x 0..1, y 0..1, видно ли. */
    public float[] celestialPos() {
        float h = hour();
        if (h >= 6 && h <= 20) {            // солнце
            float t = (h - 6f) / 14f;
            return new float[]{ 0.08f + t * 0.84f, 0.62f - (float)Math.sin(t * Math.PI) * 0.52f, 1f };
        } else {                            // луна
            float t = (h < 6 ? h + 4f : h - 20f) / 10f;
            return new float[]{ 0.1f + t * 0.8f, 0.55f - (float)Math.sin(t * Math.PI) * 0.42f, 1f };
        }
    }

    // ---- Сохранение ----
    public String serialize() {
        return "time.total=" + totalGameMinutes + ";time.day=" + dayCount + ";time.weather=" + weather
                + ";time.wtimer=" + weatherTimer;
    }

    public void deserialize(String s) {
        for (String p : s.split(";")) {
            String[] kv = p.split("=", 2);
            if (kv.length < 2) continue;
            switch (kv[0]) {
                case "time.total" -> totalGameMinutes = Float.parseFloat(kv[1]);
                case "time.day" -> dayCount = Integer.parseInt(kv[1]);
                case "time.weather" -> weather = Weather.valueOf(kv[1]);
                case "time.wtimer" -> weatherTimer = Float.parseFloat(kv[1]);
            }
        }
    }
}

