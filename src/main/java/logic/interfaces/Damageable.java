package logic.interfaces;

/**
 * An object that has hit points and can receive damage.
 */
public interface Damageable {

    /**
     * Receives raw damage. Implementations may reduce it (for example with armor).
     *
     * @param amount raw damage before any reduction
     */
    void takeDamage(int amount);

    /** @return {@code true} when hit points have reached zero */
    boolean isDead();

    /** @return current hit points */
    int getHp();

    /** @return maximum hit points */
    int getMaxHp();
}
