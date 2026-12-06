package logic.interfaces;

/**
 * An object that can be upgraded with money.
 */
public interface Upgradable {

    /** @return {@code true} if the object has not reached its maximum level */
    boolean canUpgrade();

    /** @return money needed for the next upgrade */
    int getUpgradeCost();

    /** Raises the level by one and improves the stats. */
    void upgrade();

    /** @return current level, starting at 1 */
    int getLevel();
}
