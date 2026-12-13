package catgame.model;

/** Настройки игры. */
public class Settings {
    public int speed = 1;          // множитель скорости игрового времени
    public boolean sound = true;   // звуковые эффекты
    public boolean music = true;   // фоновая музыка
    public boolean newYearTheme = true; // новогодняя тема: ёлка, гирлянды, снег

    public String serialize() {
        return "set.speed=" + speed + ";set.sound=" + (sound ? 1 : 0) + ";set.music=" + (music ? 1 : 0)
                + ";set.ny=" + (newYearTheme ? 1 : 0);
    }

    public void deserialize(String s) {
        for (String p : s.split(";")) {
            String[] kv = p.split("=", 2);
            if (kv.length < 2) continue;
            switch (kv[0]) {
                case "set.speed" -> speed = Integer.parseInt(kv[1]);
                case "set.sound" -> sound = kv[1].equals("1");
                case "set.music" -> music = kv[1].equals("1");
                case "set.ny" -> newYearTheme = kv[1].equals("1");
            }
        }
    }
}