package catgame.ai;

import catgame.model.GameState;
import catgame.world.FurnitureType;
import catgame.world.PlacedItem;

/** Случайные события, которые делают мир живым. */
public class WorldEvents {

    private final GameState gs;

    // Птица за окном
    public boolean birdActive = false;
    public float birdT = 0;          // 0..1 — полёт через окно
    public float birdDir = 1;

    // Шалости
    public float wobbleItem = 0;     // тряска предмета после шалости
    public PlacedItem wobbledItem;
    public boolean messActive = false;   // «беспорядок» — можно убрать мини-игрой

    // Подарок
    public boolean giftAvailable = false;

    // Растение зашумело (кот играет с растением)
    public float plantWobble = 0;
    public PlacedItem plantItem;

    public float notifyCooldown = 0;

    private float nextEvent = 20 + (float) (Math.random() * 20);

    public WorldEvents(GameState gs) { this.gs = gs; }

    public void update(float dt) {
        if (notifyCooldown > 0) notifyCooldown -= dt;
        if (wobbleItem > 0) wobbleItem -= dt;
        if (plantWobble > 0) plantWobble -= dt;

        // птица летит через окно
        if (birdActive) {
            birdT += dt * 0.12f * birdDir;
            if (birdT > 1.3f || birdT < -0.3f) birdActive = false;
        }

        if (gs.editMode || gs.brain.wandActive || gs.cat.heldByPlayer) return;

        // события привязаны к игровому времени: при ускорении происходят чаще
        nextEvent -= dt * Math.max(1, gs.settings.speed);
        if (nextEvent <= 0) {
            nextEvent = 30 + (float) (Math.random() * 40);
            fireEvent();
        }
    }

    private void fireEvent() {
        var brain = gs.brain;
        // не дёргаем спящего/занятого кота
        if (brain.state == CatState.SLEEP || brain.state == CatState.EAT || brain.state == CatState.BEING_PET) return;

        double r = Math.random();
        if (r < 0.22) {
            // птица за окном
            spawnBird();
            if (Math.random() < 0.8) brainBurstWindow();
        } else if (r < 0.40) {
            // кот принёс игрушку
            if (gs.cat.trust > 35 && gs.apartment.randomWith(FurnitureType.Feature.PLAYABLE) != null) {
                PlacedItem toy = gs.apartment.randomWith(FurnitureType.Feature.PLAYABLE);
                gs.cat.holdingToy = toy.type.name();
                brain.taskCarryToPlayer();
            }
        } else if (r < 0.55) {
            // нашёл монетки
            int coins = 8 + (int) (Math.random() * 38);
            gs.player.addCoins(coins);
            gs.spawn("coin", gs.cat.x, gs.cat.y - 55);
            gs.addToast("🪙", gs.cat.name + " нашёл " + coins + " монеток!");
            gs.soundQueue.add("coin");
        } else if (r < 0.68) {
            // коробка
            PlacedItem box = gs.apartment.randomWith(FurnitureType.Feature.HIDE);
            if (box != null && (gs.cat.personality.playBias > 0 || Math.random() < 0.6)) {
                brainGoTo(box, Activity.HIDE_IN);
            }
        } else if (r < 0.80) {
            // заинтересовался растением
            PlacedItem plant = gs.apartment.findType(FurnitureType.PLANT);
            if (plant != null) {
                plantItem = plant;
                plantWobble = 2.5f;
                brainGoTo(plant, Activity.PLAY_WITH);
                if (Math.random() < 0.5) gs.addToast("🪴", gs.cat.name + " заинтересовался растением…");
            }
        } else if (r < 0.92) {
            // подарок
            if (!giftAvailable && Math.random() < 0.5) {
                giftAvailable = true;
                gs.addToast("🎁", "Где-то в квартире появился подарок! Загляните в уведомления.");
            }
        } else {
            // ночной сон на диване
            if (gs.time.isNight() && Math.random() < 0.7) {
                PlacedItem sofa = gs.apartment.findType(FurnitureType.SOFA);
                if (sofa != null) brainGoTo(sofa, Activity.SLEEP);
            } else {
                brainBurstWindow();
            }
        }
    }

    private void brainBurstWindow() {
        PlacedItem win = gs.apartment.nearestWith(gs.cat.x, gs.cat.y, FurnitureType.Feature.WATCH);
        if (win != null) gs.brain.goToWindow(win);
    }

    private void brainGoTo(PlacedItem item, Activity act) {
        gs.brain.goToExternal(item, act);
    }

    /** Птица вылетает за окном. */
    public void spawnBird() {
        birdActive = true;
        birdDir = Math.random() < 0.5 ? 1 : -1;
        birdT = birdDir > 0 ? -0.2f : 1.1f;
    }

    /** Кот пошкодил у предмета. */
    public void mischiefAt(PlacedItem item) {
        wobbledItem = item;
        wobbleItem = 1.6f;
        gs.soundQueue.add("thud");
        int chance = (int) (Math.random() * 100);
        if (chance < 30) {
            // что-то упало и нашлись монетки под мебелью
            int coins = 5 + (int) (Math.random() * 20);
            gs.player.addCoins(coins);
            gs.spawn("coin", item.x, item.y - 30);
            gs.addToast("😅", item.type.displayName + " упал! Под ним нашлось " + coins + " монеток.");
        } else {
            gs.addToast("😼", gs.cat.name + " пошалил у предмета «" + item.type.displayName + "»!");
        }
        messActive = true;
    }

    // ---- Сохранение ----
    public String serialize() {
        return "ev.gift=" + (giftAvailable ? 1 : 0) + ";ev.mess=" + (messActive ? 1 : 0);
    }

    public void deserialize(String s) {
        for (String p : s.split(";")) {
            String[] kv = p.split("=", 2);
            if (kv.length < 2) continue;
            switch (kv[0]) {
                case "ev.gift" -> giftAvailable = kv[1].equals("1");
                case "ev.mess" -> messActive = kv[1].equals("1");
            }
        }
    }
}

