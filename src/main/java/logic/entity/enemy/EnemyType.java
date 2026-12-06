package logic.entity.enemy;

import java.util.List;

import logic.game.Point;

/**
 * The kinds of enemies, with a factory method that creates the right subclass.
 */
public enum EnemyType {
    NORMAL,
    FAST,
    TANK,
    SPLITTER,
    HEALER,
    SHIELD,
    BOSS;

    /**
     * Creates an enemy of this type.
     *
     * @param path waypoints the enemy will follow
     * @param wave current wave number, used to make enemies stronger
     * @return a new enemy
     */
    public Enemy create(List<Point> path, int wave) {
        return create(path, wave, 0.3);
    }

    /**
     * Creates an enemy of this type.
     *
     * @param path     waypoints the enemy will follow
     * @param wave     current wave number, used to make enemies stronger
     * @param hpGrowth extra hit points per wave, depends on the level
     * @return a new enemy
     */
    public Enemy create(List<Point> path, int wave, double hpGrowth) {
        double multiplier = 1.0 + hpGrowth * Math.max(0, wave - 1);
        return switch (this) {
            case NORMAL -> new NormalEnemy(path, multiplier);
            case FAST -> new FastEnemy(path, multiplier);
            case TANK -> new TankEnemy(path, multiplier);
            case SPLITTER -> new SplitterEnemy(path, multiplier);
            case HEALER -> new HealerEnemy(path, multiplier);
            case SHIELD -> new ShieldEnemy(path, multiplier);
            // the boss is stronger on harder levels (hpGrowth is higher there)
            case BOSS -> new BossEnemy(path, hpGrowth / 0.3);
        };
    }
}
