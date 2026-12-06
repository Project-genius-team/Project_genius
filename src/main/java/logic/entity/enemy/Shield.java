package logic.entity.enemy;

import logic.entity.DamageType;

/**
 * A magic shield that an enemy can carry. While it is up, arrows are blocked
 * completely; cannonballs and ice damage the shield first.
 * <p>
 * This is a separate class (composition) instead of a parent class, because
 * enemies that already extend another class, like the boss, can still have one.
 */
public class Shield {

    private final int maxPoints;
    private int points;
    private double blockFlash = 0;

    /**
     * @param maxPoints shield strength
     */
    public Shield(int maxPoints) {
        this.maxPoints = Math.max(1, maxPoints);
        this.points = this.maxPoints;
    }

    /**
     * Lets the shield take a hit first.
     *
     * @param amount raw damage
     * @param type   where the damage comes from
     * @return damage left over that reaches the enemy's hit points
     */
    public int absorb(int amount, DamageType type) {
        if (!isUp() || amount <= 0) {
            return amount;
        }
        if (type == DamageType.ARROW) {
            blockFlash = 0.15;
            return 0;
        }
        int absorbed = Math.min(points, amount);
        points -= absorbed;
        return amount - absorbed;
    }

    /** Fills the shield back to full strength. */
    public void recharge() {
        points = maxPoints;
    }

    /**
     * @param dt seconds since the last frame
     */
    public void update(double dt) {
        blockFlash = Math.max(0, blockFlash - dt);
    }

    /** @return {@code true} while the shield still has points */
    public boolean isUp() {
        return points > 0;
    }

    public int getPoints() {
        return points;
    }

    public int getMaxPoints() {
        return maxPoints;
    }

    /** @return {@code true} for a moment after an arrow bounced off (for drawing) */
    public boolean isFlashing() {
        return blockFlash > 0;
    }
}
