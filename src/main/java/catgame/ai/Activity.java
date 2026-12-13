package catgame.ai;

import catgame.world.PlacedItem;

/** Действие, которое кот выполнит, дойдя до цели. */
public enum Activity {
    NONE, SLEEP, EAT, PLAY_WITH, SCRATCH_AT, WATCH_WINDOW, GROOM_AT, HIDE_IN, CLIMB_ON, SIT_AT, CARRY_TO, KNOCK_AT, WASH_AT
}

/** Текущая задача кота. */
class Task {
    Activity activity = Activity.NONE;
    PlacedItem item;
    float targetX, targetY;
    float duration;

    void set(Activity a, float tx, float ty, float dur, PlacedItem item) {
        activity = a; targetX = tx; targetY = ty; duration = dur; this.item = item;
    }

    void clear() { activity = Activity.NONE; item = null; }
}
