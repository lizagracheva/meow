package catgame.ai;
import java.awt.Rectangle;
import catgame.core.GameConfig;
import catgame.model.*;
import catgame.world.FurnitureType;
import catgame.world.PlacedItem;
import catgame.world.Apartment;
/**
 * Мозг кота: конечный автомат. Кот сам решает, что делать, исходя из потребностей,
 * характера, привычек, времени суток и наличия предметов в квартире.
 */
public class CatBrain {

    public CatState state = CatState.IDLE;
    public String lastStatus = "думает";

    private final GameState gs;
    private final Cat cat;

    // Навигация
    private float targetX, targetY;
    private final Task task = new Task();
    private float stateTimer = 1.5f;
    private float reAskCooldown = 0;

    // Что видит игрок
    public boolean askingFood = false;
    public boolean askingPlay = false;

    // Реакция на поглаживание
    private float petReaction = 0;

    // Мини-игра «Поймай игрушку»
    public boolean wandActive = false;
    private java.util.function.Supplier<float[]> wandTip;
    public int wandCatches = 0;
    private float wandCooldown = 0;

    // Облачко с текстом над котом
    public float bubbleTimer = 0;
    public String bubbleText = "";

    private boolean mealEaten = false;
    private PendingAsk pendingAsk = PendingAsk.NONE;
    private enum PendingAsk { NONE, FOOD, PLAY }

    /** Маршрут через дверные проёмы: точки дверей до конечной цели. */
    private final java.util.ArrayDeque<float[]> route = new java.util.ArrayDeque<>();

    /** Начать прогулку: между комнатами — только через дверные проёмы. */
    private void startWalk(float tx, float ty) {
        route.clear();
        var from = gs.apartment.roomAt(cat.x, cat.y);
        var to = gs.apartment.roomAt(tx, ty);
        if (from != to) {
            var path = catgame.world.Apartment.roomPath(from, to);
            for (int i = 0; i + 1 < path.size(); i++) {
                var d = catgame.world.Apartment.doorBetween(path.get(i), path.get(i + 1));
                if (d != null) route.add(new float[]{ d.x(), d.y() });
            }
        }
        targetX = tx;
        targetY = ty;
        setState(CatState.WALK, 999);
    }

    public CatBrain(GameState gs) {
        this.gs = gs;
        this.cat = gs.cat;
        cat.x = 500;
        cat.y = 460;
    }

    // ================= ОБНОВЛЕНИЕ =================

    public void update(float dt) {
        // в режиме обустройства кот замирает и сидит смирно
        if (gs.editMode) {
            if (state != CatState.SIT && state != CatState.SLEEP) setState(CatState.SIT, 999);
            cat.facing = 1;
            cat.updateAnim(dt);
            return;
        }

        if (bubbleTimer > 0) bubbleTimer -= dt;
        if (petReaction > 0) petReaction -= dt;

        if (cat.heldByPlayer) {
            if (state != CatState.HELD) setState(CatState.HELD, 999);
            cat.updateAnim(dt);
            return;
        } else if (state == CatState.HELD) {
            setState(CatState.IDLE, 0.8f);
        }

        if (wandActive) { updateWand(dt); return; }

        if (state == CatState.REJECT) {
            stateTimer -= dt;
            if (stateTimer <= 0) setState(CatState.IDLE, 0.3f);
            cat.updateAnim(dt);
            return;
        }

        if (state == CatState.WALK) {
            float[] wp = route.isEmpty() ? null : route.peek();
            float goalX = wp != null ? wp[0] : targetX;
            float goalY = wp != null ? wp[1] : targetY;
            float dx = goalX - cat.x, dy = goalY - cat.y;
            float dist = (float) Math.hypot(dx, dy);
            float speed = GameConfig.CAT_WALK_SPEED * cat.personality.speedFactor();

            if (dist < 8f) {
                if (!route.isEmpty()) {
                    route.poll(); // ← УДАЛЯЕМ ПРОЙДЕННУЮ ТОЧКУ ИЗ ОЧЕРЕДИ
                    cat.x = goalX;
                    cat.y = goalY;
                } else {
                    arrive();
                }
            } else {
                cat.x += dx / dist * speed * dt;
                cat.y += dy / dist * speed * dt;
                if (Math.abs(dx) > 4) cat.facing = dx > 0 ? 1 : -1;
                cat.walkPhase += dt * 9f;
                clampPosition();
                cat.depthY = cat.y;
            }
            cat.updateAnim(dt);
            return;
        }

        if (state == CatState.WAKE) {
            stateTimer -= dt;
            if (stateTimer <= 0) setState(CatState.IDLE, 0.6f + (float) Math.random());
            cat.updateAnim(dt);
            return;
        }

        if (state == CatState.IDLE) {
            stateTimer -= dt;
            if (stateTimer <= 0) decide();
            cat.updateAnim(dt);
            return;
        }

        if (state == CatState.BEING_PET) {
            stateTimer -= dt;
            cat.purring = true;
            if (Math.random() < dt * 3f) gs.spawn("heart", cat.x + (float)(Math.random() * 40 - 20), cat.y - 55);
            if (stateTimer <= 0) { setState(CatState.IDLE, 0.8f); cat.purring = false; }
            cat.updateAnim(dt);
            return;
        }

        // активность с таймером
        stateTimer -= dt;

        if (state == CatState.SLEEP) {
            cat.updateSleep(dt * gs.settings.speed / 60f);
        }
        if ((state == CatState.ASK_FOOD || state == CatState.ASK_PLAY) && reAskCooldown <= 0) {
            reAskCooldown = 6 + (float) Math.random() * 6;
            gs.soundQueue.add(state == CatState.ASK_FOOD ? "meow_hungry" : "meow_happy");
        }
        reAskCooldown -= dt;

        switch (state) {
            case EAT -> eatTick(dt);
            case GROOM -> cat.cleanliness = Math.min(100, cat.cleanliness + dt * 3f);
            case WASH -> {
                // моется в ванне: чистота растёт, вокруг пузырьки
                cat.cleanliness = Math.min(100, cat.cleanliness + dt * 9f);
                if (Math.random() < dt * 2.2f) {
                    gs.spawn("bubble", cat.x + (float) (Math.random() * 70 - 35),
                            cat.y - 15 - (float) Math.random() * 35);
                }
                if (Math.random() < dt * 0.4f) gs.soundQueue.add("splash");
                if (Math.random() < dt * 0.6f) cat.showFace(Cat.Face.HAPPY, 1.5f);
            }
            case SCRATCH -> cat.fun = Math.min(100, cat.fun + dt * 1.8f);
            case SIT_WINDOW -> {
                cat.fun = Math.min(100, cat.fun + dt * (gs.events.birdActive ? 2.4f : 0.9f));
                cat.tailFlick = Math.max(cat.tailFlick, 0.4f);
                if (gs.events.birdActive && cat.face == Cat.Face.NEUTRAL) cat.showFace(Cat.Face.EXCITED, 2.5f);
            }
            case PLAY_TOY -> {
                cat.fun = Math.min(100, cat.fun + dt * 3.6f);
                cat.energy = Math.max(0, cat.energy - dt * 2.4f);
                if (Math.random() < dt * 0.7f) gs.spawn("sparkle", cat.x + (float)(Math.random() * 60 - 30), cat.y - 30);
            }
            case IN_BOX -> cat.fun = Math.min(100, cat.fun + dt * 1.4f);
            case ON_TOP -> cat.fun = Math.min(100, cat.fun + dt * 0.9f);
            case KNOCK -> { if (stateTimer <= 0) doKnock(); }
            default -> {}
        }

        if (stateTimer <= 0) finishActivity();
        cat.updateAnim(dt);
    }

    private void setState(CatState s, float timer) {
        state = s;
        stateTimer = timer;
        if (s != CatState.WALK) route.clear(); // маршрут не «живёт» после прерывания
        lastStatus = s.label.isEmpty() ? "…" : s.label;
        if (s != CatState.SLEEP && s != CatState.BEING_PET) cat.purring = false;
    }

    private void clampPosition() {
        cat.x = Math.max(24, Math.min(GameConfig.WORLD_W - 24, cat.x));
        cat.y = Math.max(GameConfig.FLOOR_TOP + 30, Math.min(GameConfig.WORLD_H - 16, cat.y));
    }

    /** Прибыл к цели — выполняем запланированную активность. */
    private void arrive() {
        cat.x = targetX;
        cat.y = targetY;
        clampPosition();
        Activity a = task.activity;
        PlacedItem item = task.item;
        task.clear();
        switch (a) {
            case SLEEP -> {
                // забираемся НА место сна, а не прячемся за ним
                sleepOn(item);
                setState(CatState.SLEEP, 25 + (float) Math.random() * 35);
                gs.habits.count(gs.habits.places, item != null ? item.type.name() : "FLOOR", 1);
                gs.quests.sleepSeen[0] = false;
            }
            case EAT -> {
                if (gs.bowlFood != null) setState(CatState.EAT, 5f);
                else { setState(CatState.ASK_FOOD, 6f); reAskCooldown = 0.8f; }
            }
            case PLAY_WITH -> {
                setState(CatState.PLAY_TOY, 5 + (float) Math.random() * 6);
                if (item != null) gs.habits.count(gs.habits.toys, item.type.name(), 1);
                cat.showFace(Cat.Face.EXCITED, 3);
            }
            case SCRATCH_AT -> setState(CatState.SCRATCH, 3 + (float) Math.random() * 4);
            case WASH_AT -> {
                // запрыгнул в ванну — мылается с пузырьками
                if (item != null) { cat.x = item.x; cat.y = item.y - 22; cat.depthY = item.y + 10; }
                setState(CatState.WASH, 7f);
                gs.soundQueue.add("splash");
                cat.showFace(Cat.Face.SURPRISED, 2.5f);
            }
            case WATCH_WINDOW -> {
                setState(CatState.SIT_WINDOW, 6 + (float) Math.random() * 10);
                if (gs.events.birdActive) cat.showFace(Cat.Face.EXCITED, 4);
            }
            case GROOM_AT -> setState(CatState.GROOM, 4 + (float) Math.random() * 4);
            case HIDE_IN -> {
                if (item != null) cat.y = item.y - 34; // сидит внутри, голова выглядывает
                setState(CatState.IN_BOX, 5 + (float) Math.random() * 9);
                cat.showFace(Cat.Face.HAPPY, 4);
            }
            case CLIMB_ON -> {
                if (item != null) {
                    cat.x = item.x;
                    cat.y = item.y - item.type.h + 8;
                    cat.drawYOffset = item.type.h + 6;  // рисуем поверх предмета
                    cat.depthY = item.y + 12;           // и по глубине ПЕРЕД ним
                }
                cat.jumpPhase = 0;
                cat.jumpFromY = cat.y; cat.jumpToY = cat.y;
                setState(CatState.ON_TOP, 5 + (float) Math.random() * 9);
            }
            case SIT_AT -> {
                setState(CatState.SIT, 6 + (float) Math.random() * 8);
                cat.showFace(Cat.Face.HAPPY, 4);
            }
            case CARRY_TO -> {
                if (cat.holdingToy != null) {
                    cat.holdingToy = null;
                    gs.spawn("sparkle", cat.x, cat.y - 50);
                    gs.addToast("🧶", cat.name + " принёс вам игрушку!");
                    cat.trust = Math.min(100, cat.trust + 4);
                    gs.addXp(8, "кот принёс игрушку");
                    gs.soundQueue.add("pop");
                }
                setState(CatState.SIT, 3);
                cat.showFace(Cat.Face.HAPPY, 3);
            }
            case KNOCK_AT -> setState(CatState.KNOCK, 1.2f);
            case NONE -> {
                if (pendingAsk == PendingAsk.FOOD) { setState(CatState.ASK_FOOD, 6f); reAskCooldown = 0.8f; pendingAsk = PendingAsk.NONE; }
                else if (pendingAsk == PendingAsk.PLAY) { setState(CatState.ASK_PLAY, 6f); reAskCooldown = 0.8f; pendingAsk = PendingAsk.NONE; }
                else setState(CatState.IDLE, 1f);
            }
        }
    }

    /** Кот устраивается спать на предмете: визуально сидит на нём, глубина — перед предметом. */
    private void sleepOn(PlacedItem item) {
        cat.drawYOffset = 0;
        cat.depthY = cat.y;
        if (item == null) return;
        switch (item.type) {
            case SOFA -> { cat.y = item.y + 12; cat.drawYOffset = -46; cat.x = item.x + 20; }
            case BED -> { cat.y = item.y + 12; cat.drawYOffset = -34; cat.x = item.x + 30; }
            case CATBED -> { cat.y = item.y + 10; cat.drawYOffset = -14; }
            case BOX -> { cat.y = item.y - 34; cat.drawYOffset = 0; } // спит внутри коробки (за её стенкой)
            default -> { /* спит на полу */ }
        }
        cat.depthY = cat.y;
        clampPosition();
    }

    private void finishActivity() {
        switch (state) {
            case SLEEP -> wakeUp();
            case EAT -> {
                if (mealEaten) {
                    gs.quests.onFed();
                    gs.habits.count(gs.habits.foods, gs.lastFedFood != null ? gs.lastFedFood.name() : "DRY", 1);
                    gs.addXp(5, "кормление");
                    mealEaten = false;
                }
                setState(CatState.IDLE, 1f);
            }
            case IN_BOX, ON_TOP -> {
                if (state == CatState.ON_TOP) {
                    cat.jumpPhase = 0;
                    cat.jumpFromY = cat.y;
                    cat.jumpToY = findFloorY(cat.x);
                    cat.y = cat.jumpToY;
                } else {
                    cat.y = findFloorY(cat.x); // вылез из коробки
                }
                cat.drawYOffset = 0;
                cat.depthY = cat.y;
                setState(CatState.IDLE, 1.2f);
            }
            case KNOCK -> setState(CatState.IDLE, 1f);
            case WASH -> {
                // вымылся: довольный и чистый
                cat.cleanliness = Math.min(100, cat.cleanliness + 20);
                cat.trust = Math.min(100, cat.trust + 1.5f);
                cat.showFace(Cat.Face.HAPPY, 4);
                gs.spawn("sparkle", cat.x, cat.y - 50);
                gs.addToast("🧼", gs.cat.name + " вымылся — шерсть блестит!");
                gs.addXp(6, "мытьё кота");
                gs.habits.count(gs.habits.places, "WASH", 1);
                setState(CatState.IDLE, 1f);
            }
            default -> setState(CatState.IDLE, 0.8f + (float) Math.random() * 2f);
        }
    }

    private void eatTick(float dt) {
        if (gs.bowlFood != null) {
            cat.hunger = Math.max(0, cat.hunger - dt * 16f);
            cat.showFace(Cat.Face.HAPPY, 1.5f);
            if (cat.hunger <= 2f) {
                mealEaten = true;
                FoodType f = gs.bowlFood;
                gs.bowlFood = null;
                cat.trust = Math.min(100, cat.trust + f.trustBonus * 2f);
                cat.fun = Math.min(100, cat.fun + f.moodBonus * 3f);
                gs.spawn("sparkle", cat.x, cat.y - 40);
            }
        }
    }

    private void wakeUp() {
        if (!gs.quests.sleepSeen[0]) {
            gs.quests.sleepSeen[0] = true;
            gs.quests.sleepCount++;
        }
        // слезает с места сна на пол
        cat.drawYOffset = 0;
        cat.y = findFloorY(cat.x);
        cat.depthY = cat.y;
        setState(CatState.WAKE, 1.4f);
        cat.eyesClosed = false;
    }

    private float findFloorY(float x) {
        Apartment.Room r = gs.apartment.roomAt(x, cat.y);
        return r.floor().y + r.floor().height - 12;
    }

    // ================= РЕШЕНИЯ =================

    private void decide() {
        Cat c = cat;
        Personality p = c.personality;
        float r = (float) Math.random();

        // 1. Критические потребности
        if (c.hunger > 78) {
            PlacedItem bowl = gs.apartment.findType(FurnitureType.BOWL);
            if (bowl == null) { goRandom(); return; }
            if (gs.bowlFood != null) {
                goTo(bowl, Activity.EAT);
            } else {
                targetX = bowl.x + (r < 0.5 ? -75 : 75);
                targetY = bowl.y;
                task.set(Activity.NONE, targetX, targetY, 0, null);
                pendingAsk = PendingAsk.FOOD;
                startWalk(targetX, targetY);
                if (gs.events.notifyCooldown <= 0) {
                    gs.addToast("🍽️", c.name + " голоден! Положите корм в миску.");
                    gs.events.notifyCooldown = 30;
                    gs.soundQueue.add("meow_hungry");
                }
            }
            return;
        }
        if (c.energy < 16 || (p == Personality.LAZY && c.energy < 45 && r < 0.5f)) {
            goTo(gs.apartment.nearestWith(c.x, c.y, FurnitureType.Feature.SLEEP_SPOT), Activity.SLEEP);
            return;
        }
        if (c.fun < 28) {
            if (p == Personality.MISCHIEVOUS && r < 0.4f) { startMischief(); return; }
            if (r < 0.6f) {
                targetX = gs.playerAnchorX() + (float) (Math.random() * 180 - 90);
                targetY = gs.playerAnchorY();
                task.set(Activity.NONE, targetX, targetY, 0, null);
                pendingAsk = PendingAsk.PLAY;
                startWalk(targetX, targetY);
                return;
            } else {
                PlacedItem toy = gs.apartment.randomWith(FurnitureType.Feature.PLAYABLE);
                if (toy != null) { goTo(toy, Activity.PLAY_WITH); return; }
            }
        }
        if (c.cleanliness < 35) { setState(CatState.GROOM, 6); return; }

        // 2. Поведение по характеру
        float explore = p.exploreBias;
        float play = p.playBias * 0.8f;
        float affection = p.affectionBias * 0.8f;
        float mischief = p.mischiefBias * 0.5f;
        float nap = p.sleepBias * (gs.time.isNight() ? 1.7f : 0.6f);
        float total = explore + play + affection + mischief + nap + 1.2f;
        float pick = (float) Math.random() * total;

        if ((pick -= explore) < 0) { exploreSomething(); return; }
        if ((pick -= play) < 0) {
            PlacedItem toy = gs.apartment.randomWith(FurnitureType.Feature.PLAYABLE);
            if (toy != null) { goTo(toy, Activity.PLAY_WITH); return; }
        }
        if ((pick -= affection) < 0) {
            targetX = gs.playerAnchorX() + (float) (Math.random() * 220 - 110);
            targetY = gs.playerAnchorY();
            task.set(Activity.SIT_AT, targetX, targetY, 0, null);
            startWalk(targetX, targetY);
            return;
        }
        if ((pick -= mischief) < 0) { startMischief(); return; }
        if ((pick -= nap) < 0) {
            goTo(gs.apartment.randomWith(FurnitureType.Feature.SLEEP_SPOT), Activity.SLEEP);
            return;
        }
        goRandom();
    }

    private void exploreSomething() {
        float r = (float) Math.random();
        if (r < 0.25) {
            PlacedItem box = gs.apartment.randomWith(FurnitureType.Feature.HIDE);
            if (box != null) { goTo(box, Activity.HIDE_IN); return; }
        }
        if (r < 0.45) {
            PlacedItem climb = gs.apartment.randomWith(FurnitureType.Feature.CLIMB);
            if (climb != null) { goTo(climb, Activity.CLIMB_ON); return; }
        }
        if (r < 0.70) {
            PlacedItem win = gs.apartment.randomWith(FurnitureType.Feature.WATCH);
            if (win != null) { goTo(win, Activity.WATCH_WINDOW); return; }
        }
        if (r < 0.80) {
            PlacedItem sc = gs.apartment.nearestWith(cat.x, cat.y, FurnitureType.Feature.SCRATCH);
            if (sc != null) { goTo(sc, Activity.SCRATCH_AT); return; }
        }
        goRandom();
    }

    private void startMischief() {
        PlacedItem target = gs.apartment.find(p -> p.type.has(FurnitureType.Feature.INTEREST)
                || p.type == FurnitureType.TOY_BALL || p.type == FurnitureType.KTABLE || p.type == FurnitureType.TV);
        if (target == null) { goRandom(); return; }
        task.set(Activity.KNOCK_AT, target.useX() + 42, target.y, 0, target);
        startWalk(target.useX() + 42, target.y);
    }

    private void doKnock() {
        PlacedItem item = task.item;
        task.clear();
        if (item != null) gs.events.mischiefAt(item);
        cat.fun = Math.min(100, cat.fun + 8);
        cat.showFace(Cat.Face.GRIN, 3);
        setState(CatState.IDLE, 1f);
    }

    private void goRandom() {
        cat.drawYOffset = 0;
        Apartment.Room room = Apartment.Room.values()[(int) (Math.random() * Apartment.Room.values().length)];
        var f = room.floor();
        targetX = f.x + 40 + (float) Math.random() * (f.width - 80);
        targetY = f.y + 30 + (float) Math.random() * (f.height - 40);
        task.set(Activity.NONE, targetX, targetY, 0, null);
        startWalk(targetX, targetY);
    }

    private void goTo(PlacedItem item, Activity activity) {
        cat.drawYOffset = 0; // идёт по полу
        if (item == null) {
            if (activity == Activity.GROOM_AT) { setState(CatState.GROOM, 5); return; }
            goRandom();
            return;
        }
        task.set(activity, item.useX(), item.useY(), 0, item);
        targetX = item.useX() + (float) (Math.random() * 30 - 15);
        targetY = item.useY();
        startWalk(targetX, targetY);
    }

    // ================= МИНИ-ИГРА «ПОЙМАЙ ИГРУШКУ» =================

    public void startWandChase(java.util.function.Supplier<float[]> tip) {
        wandActive = true;
        wandTip = tip;
        wandCatches = 0;
        wandCooldown = 0.4f;
        setState(CatState.CHASE_WAND, 999);
        cat.showFace(Cat.Face.EXCITED, 60);
    }

    public void endWandChase() {
        wandActive = false;
        wandTip = null;
        cat.played(6 + wandCatches * 1.5f);
        setState(CatState.IDLE, 1.5f);
        cat.showFace(Cat.Face.HAPPY, 4);
    }

    private void updateWand(float dt) {
        if (wandTip == null) return;
        float[] tip = wandTip.get();
        float tx = Math.max(30, Math.min(GameConfig.WORLD_W - 30, tip[0]));
        float ty = Math.max(GameConfig.FLOOR_TOP + 20, Math.min(GameConfig.WORLD_H - 20, tip[1]));
        wandCooldown -= dt;

        if (cat.jumpPhase >= 0) {
            // в прыжке: проверяем ловлю
            if (Math.abs(tx - cat.x) < 52 && ty < cat.y - 10 && wandCooldown <= 0) {
                wandCatches++;
                wandCooldown = 0.8f;
                gs.spawn("sparkle", tx, ty);
                cat.showFace(Cat.Face.GRIN, 1.5f);
                gs.soundQueue.add("pop");
            }
            cat.updateAnim(dt);
            return;
        }

        float dx = tx - cat.x;
        float dy = ty - cat.y;
        float dist = (float) Math.hypot(dx, dy);
        float speed = GameConfig.CAT_RUN_SPEED * cat.personality.speedFactor();

        if (dist > 26) {
            cat.x += dx / dist * Math.min(dist, speed * dt);
            cat.y += dy / dist * Math.min(dist, speed * dt * 0.5f);
            cat.facing = dx > 0 ? 1 : -1;
            cat.walkPhase += dt * 13f;
            clampPosition();
        }
        // прыжок за высоко висящей игрушкой
        if (wandCooldown <= 0 && ty < cat.y - 55 && dist < 90) {
            cat.jumpPhase = 0;
            cat.jumpFromY = cat.y;
            cat.jumpToY = cat.y;
            wandCooldown = 1.1f;
        } else if (wandCooldown <= 0 && dist < 40 && Math.abs(ty - cat.y) < 45) {
            // поймал низко лежащую
            wandCatches++;
            wandCooldown = 0.8f;
            gs.spawn("sparkle", tx, ty);
            cat.showFace(Cat.Face.GRIN, 1.5f);
            gs.soundQueue.add("pop");
        }
        cat.updateAnim(dt);
    }

    // ================= ВЗАИМОДЕЙСТВИЯ ИГРОКА =================

    /** Погладить. */
    public boolean interactPet() {
        if (blocked()) return false;
        if (state == CatState.SLEEP) {
            if (Math.random() < 0.5) {
                cat.disturbed();
                bubble("Не будите… 😾");
                gs.soundQueue.add("meow_grumpy");
                wakeUp();
            } else {
                cat.trust = Math.min(100, cat.trust + 1.5f);
                gs.spawn("heart", cat.x, cat.y - 60);
                gs.spawn("zzz", cat.x + 30, cat.y - 75);
                bubble("мур-р-р во сне…");
            }
            return true;
        }
        if (cat.mood() == Mood.GRUMPY && Math.random() < 0.5) {
            reject("Кот недоволен и отходит…");
            return true;
        }
        setState(CatState.BEING_PET, 2.6f);
        cat.petted(true);
        gs.habits.count(gs.habits.actions, "PET", 1);
        gs.quests.onPet();
        gs.player.petCount++;
        gs.soundQueue.add("purr");
        return true;
    }

    /** Почесать за ушком. */
    public boolean interactScratch() {
        if (blocked()) return false;
        if (state == CatState.SLEEP) {
            if (Math.random() < 0.6) { cat.disturbed(); wakeUp(); return true; }
        }
        if (cat.mood() == Mood.GRUMPY && Math.random() < 0.4) { reject("Кот отворачивается…"); return true; }
        cat.scratched();
        gs.habits.count(gs.habits.actions, "SCRATCH", 1);
        gs.player.petCount++;
        gs.quests.onPet();
        gs.soundQueue.add("purr");
        bubble("мр-р-р…");
        return true;
    }

    /** Позвать: кот подходит к точке. */
    public boolean interactCall(float x, float y) {
        if (blocked()) return false;
        if (state == CatState.SLEEP) {
            if (Math.random() < 0.7) { bubble("спит… 😴"); return true; }
            wakeUp();
        }
        float tx = Math.max(40, Math.min(GameConfig.WORLD_W - 40, x));
        float ty = Math.max(GameConfig.FLOOR_TOP + 40, Math.min(GameConfig.WORLD_H - 20, y));
        task.set(Activity.SIT_AT, tx, ty, 0, null);
        startWalk(tx, ty);
        bubble("мяу! иду!");
        gs.soundQueue.add("meow_happy");
        gs.habits.count(gs.habits.actions, "CALL", 1);
        return true;
    }

    /** Дать лакомство. */
    public boolean interactTreat() {
        if (blocked()) return false;
        if (state == CatState.SLEEP) { bubble("спит… 😴"); return true; }
        if (!gs.inv.takeFood(FoodType.TREAT)) {
            gs.addToast("🍬", "Лакомства закончились — купите в магазине!");
            return true;
        }
        cat.treat();
        gs.habits.count(gs.habits.actions, "TREAT", 1);
        gs.soundQueue.add("pop");
        bubble("ням-ням!");
        return true;
    }

    /** Взять на руки / отпустить. */
    public boolean interactHold() {
        if (gs.editMode || wandActive) return false;
        if (cat.heldByPlayer) {
            dropCat(cat.x, cat.y);
            return true;
        }
        if (state == CatState.SLEEP) { bubble("спит… 😴"); return true; }
        if (cat.trust < GameConfig.TRUST_PICKUP_NEED) {
            reject("Кот пока не готов к рукам (доверие " + Math.round(cat.trust) + "/60)");
            return true;
        }
        cat.heldByPlayer = true;
        cat.drawYOffset = 0;
        setState(CatState.HELD, 999);
        cat.showFace(Cat.Face.HAPPY, 8);
        gs.addToast("🤱", "Кот на руках! Кликните по полу, чтобы опустить.");
        gs.soundQueue.add("purr");
        return true;
    }

    /** Отпустить кота: опускает на пол в точке (wx, wy). */
    public void dropCat(float wx, float wy) {
        cat.heldByPlayer = false;
        cat.drawYOffset = 0;
        cat.x = Math.max(30, Math.min(GameConfig.WORLD_W - 30, wx));
        cat.y = findFloorY(cat.x);
        cat.depthY = cat.y;
        clampPosition();
        cat.jumpPhase = 0;
        cat.jumpFromY = cat.y - 40;
        cat.jumpToY = cat.y;
        setState(CatState.IDLE, 0.8f);
        gs.habits.count(gs.habits.actions, "HOLD", 1);
    }

    /** Причесать. */
    public boolean interactBrush() {
        if (blocked()) return false;
        if (state == CatState.SLEEP) {
            if (Math.random() < 0.6) { cat.disturbed(); wakeUp(); return true; }
        }
        cat.brushed();
        gs.habits.count(gs.habits.actions, "BRUSH", 1);
        gs.quests.onBrush();
        gs.addXp(4, "уход за котом");
        gs.soundQueue.add("purr");
        bubble("какой я красивый!");
        return true;
    }

    /** Помыть: кот идёт к ванне и купается с пузырьками. */
    public boolean interactWash() {
        if (blocked()) return false;
        if (state == CatState.SLEEP) { bubble("спит… 😴"); return true; }
        var tub = gs.apartment.nearestWith(cat.x, cat.y, FurnitureType.Feature.GROOM_SPOT);
        if (tub == null) {
            // ванны нет — умывается лапкой
            setState(CatState.GROOM, 4);
            cat.cleanliness = Math.min(100, cat.cleanliness + 12);
            bubble("ванны нет, умываюсь лапкой…");
            return true;
        }
        goTo(tub, Activity.WASH_AT);
        bubble("поплаваю в ванне!");
        return true;
    }

    /** Можно ли начать мини-игру «Поймай игрушку». */
    public boolean canStartPlayMinigame() {
        return !gs.editMode && !wandActive && !cat.heldByPlayer
                && state != CatState.SLEEP && cat.energy > 12;
    }

    public boolean blocked() {
        return gs.editMode || wandActive || cat.heldByPlayer;
    }

    // ---- Внешние команды (из событий мира и UI) ----

    /** Пойти к предмету и выполнить активность (для событий). */
    public void goToExternal(PlacedItem item, Activity act) {
        if (gs.editMode || wandActive || cat.heldByPlayer || state == CatState.SLEEP) return;
        goTo(item, act);
    }

    /** Пойти посмотреть в окно (например, когда за ним птица). */
    public void goToWindow(PlacedItem win) {
        goToExternal(win, Activity.WATCH_WINDOW);
    }

    /** Нести игрушку игроку (событие «кот принёс игрушку»). */
    public void taskCarryToPlayer() {
        if (gs.editMode || wandActive || cat.heldByPlayer || state == CatState.SLEEP) return;
        task.set(Activity.CARRY_TO, gs.playerAnchorX(), gs.playerAnchorY(), 0, null);
        startWalk(gs.playerAnchorX() + (float) (Math.random() * 120 - 60), gs.playerAnchorY());
        bubble("смотрите, что нашёл!");
    }

    private void reject(String msg) {
        setState(CatState.REJECT, 1.8f);
        cat.showFace(Cat.Face.GRUMPY, 3);
        cat.facing = -cat.facing;
        bubble(msg);
        gs.soundQueue.add("meow_grumpy");
    }

    private void bubble(String text) {
        bubbleText = text;
        bubbleTimer = 2.6f;
    }

    public boolean showBubble() { return bubbleTimer > 0 && !bubbleText.isEmpty(); }
}
