package logic.game;

/**
 * Something the screen should show for a moment, announced by the game logic.
 * The logic only says what happened and where; the GUI decides how it looks.
 *
 * @param type  what happened
 * @param x     position in pixels
 * @param y     position in pixels
 * @param size  radius for explosions, otherwise 0
 * @param value money or damage to show, otherwise 0
 * @param color main colour as a web string such as "#ff0000"
 */
public record VisualEffect(Type type, double x, double y, double size, int value, String color) {

    /** Kinds of visual effects. */
    public enum Type {
        /** An enemy died: pieces fly out and the reward floats up. */
        ENEMY_DIED,
        /** A cannonball exploded. */
        EXPLOSION,
        /** A cannonball exploded on a frozen enemy (Shatter combo). */
        SHATTER,
        /** An ice shard hit an enemy. */
        FROST,
        /** An enemy reached the castle: the screen shakes. */
        BASE_DAMAGED,
        /** A tower was built or upgraded. */
        TOWER_BUILT,
        /** The boss raised its shield again (phase 2). */
        BOSS_SHIELD
    }
}
