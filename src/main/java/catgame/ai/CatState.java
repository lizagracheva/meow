package catgame.ai;

/** Состояния ИИ кота. */
public enum CatState {
    IDLE(""), WALK(""), SIT("сидит"), LIE("лежит"), SLEEP("спит"),
    EAT("ест"), GROOM("умывается"), WASH("моется"), SCRATCH("точит когти"), SIT_WINDOW("смотрит в окно"),
    PLAY_TOY("играет"), CROUCH("приготовился"), IN_BOX("в коробке"), ON_TOP("забрался наверх"),
    CARRY("несёт игрушку"), BEING_PET("рад ласке"), HELD("на руках"),
    ASK_FOOD("просит еды"), ASK_PLAY("просит играть"), KNOCK("шкодит"),
    WAKE("просыпается"), CHASE_WAND("ловит удочку"), REJECT("не в настроении");

    public final String label;
    CatState(String l) { label = l; }
}