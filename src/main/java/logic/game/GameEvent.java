package logic.game;

/**
 * Events that the game logic announces to listeners (used for sounds).
 */
public enum GameEvent {
    TOWER_PLACED,
    TOWER_UPGRADED,
    TOWER_SOLD,
    SHOOT_ARROW,
    SHOOT_CANNON,
    SHOOT_ICE,
    ENEMY_KILLED,
    BASE_HIT,
    WAVE_START,
    WAVE_CLEARED,
    VICTORY,
    GAME_OVER
}
