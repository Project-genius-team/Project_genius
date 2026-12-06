package logic.entity.enemy;

import java.util.Collections;
import java.util.List;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import logic.entity.DamageType;
import logic.entity.Entity;
import logic.game.Point;
import logic.interfaces.Damageable;

/**
 * Base class of all enemies. An enemy walks along the path from waypoint to
 * waypoint. When it reaches the last waypoint it damages the player's base.
 * <p>
 * Subclasses only set different stats and drawing, and may override
 * {@link #calculateDamage(int)} or {@link #applySlow(double, double)} to behave differently.
 */
public abstract class Enemy extends Entity implements Damageable {

    /** Hit points are private: other classes must use takeDamage() so armor is always applied. */
    private int hp;
    private final int maxHp;
    private final double baseSpeed;
    private final int reward;
    private final int damageToBase;

    private final List<Point> path;
    private int targetIndex = 1;
    private boolean reachedEnd = false;
    private double distanceTravelled = 0;

    private double slowFactor = 1.0;
    private double slowTimer = 0;

    /** Changes from the wave event (Rush, Armored). Set once when the enemy spawns. */
    private double speedModifier = 1.0;
    private int bonusArmor = 0;

    /**
     * @param path         waypoints to follow (at least two points)
     * @param maxHp        starting hit points
     * @param speed        pixels per second
     * @param reward       money given to the player when killed
     * @param damageToBase lives lost when this enemy reaches the end
     */
    protected Enemy(List<Point> path, int maxHp, double speed, int reward, int damageToBase) {
        super(path.get(0).x(), path.get(0).y());
        if (path.size() < 2) {
            throw new IllegalArgumentException("Path needs at least two points");
        }
        this.path = path;
        this.maxHp = Math.max(1, maxHp);
        this.hp = this.maxHp;
        this.baseSpeed = speed;
        this.reward = reward;
        this.damageToBase = damageToBase;
    }

    /** Moves along the path and counts down the slow effect. */
    @Override
    public void update(double dt) {
        if (slowTimer > 0) {
            slowTimer -= dt;
            if (slowTimer <= 0) {
                slowTimer = 0;
                slowFactor = 1.0;
            }
        }

        double remaining = getCurrentSpeed() * dt;
        while (remaining > 0 && !reachedEnd) {
            Point target = path.get(targetIndex);
            double dx = target.x() - x;
            double dy = target.y() - y;
            double dist = Math.hypot(dx, dy);
            if (dist <= remaining) {
                x = target.x();
                y = target.y();
                remaining -= dist;
                distanceTravelled += dist;
                targetIndex++;
                if (targetIndex >= path.size()) {
                    reachedEnd = true;
                }
            } else {
                x += dx / dist * remaining;
                y += dy / dist * remaining;
                distanceTravelled += remaining;
                remaining = 0;
            }
        }
    }

    /** Damage with no special type is treated like an arrow. */
    @Override
    public void takeDamage(int amount) {
        takeDamage(amount, DamageType.ARROW);
    }

    /**
     * Template method: the final damage is decided by {@link #calculateDamage(int)},
     * which subclasses may override, minus the armor from the wave event.
     * At least 1 damage is always dealt.
     *
     * @param amount raw damage
     * @param type   where the damage comes from
     */
    public void takeDamage(int amount, DamageType type) {
        if (isDead() || amount <= 0) {
            return;
        }
        int finalDamage = Math.max(1, calculateDamage(amount) - bonusArmor);
        hp = Math.max(0, hp - finalDamage);
    }

    /**
     * Called every frame with all enemies, so an enemy can affect the others.
     * Most enemies do nothing; the Healer overrides this.
     *
     * @param allies every enemy on the map
     * @param dt     seconds since the last frame
     */
    public void affectAllies(List<Enemy> allies, double dt) {
        // normal enemies have no effect on others
    }

    /**
     * Called once when this enemy dies. Most enemies leave nothing behind;
     * the Splitter overrides this to create smaller enemies.
     *
     * @return enemies to add to the map
     */
    public List<Enemy> onDeath() {
        return Collections.emptyList();
    }

    /**
     * Places this enemy at the same spot on the path as another enemy.
     * Used when a Splitter breaks into smaller enemies.
     *
     * @param other enemy to copy the position from
     */
    protected void copyPositionFrom(Enemy other) {
        this.x = other.x;
        this.y = other.y;
        this.targetIndex = other.targetIndex;
        this.distanceTravelled = other.distanceTravelled;
        this.reachedEnd = other.reachedEnd;
    }

    /**
     * Applies the wave event to this enemy.
     *
     * @param speedModifier speed multiplier, for example 1.3 for Rush
     * @param bonusArmor    extra armor, for example 2 for Armored
     */
    public void applyWaveModifiers(double speedModifier, int bonusArmor) {
        this.speedModifier = speedModifier;
        this.bonusArmor = bonusArmor;
    }

    /** @return extra armor from the wave event */
    public int getBonusArmor() {
        return bonusArmor;
    }

    /**
     * Converts raw damage to the damage actually taken. Normal enemies take full damage.
     *
     * @param rawDamage damage before reduction
     * @return damage after reduction
     */
    protected int calculateDamage(int rawDamage) {
        return rawDamage;
    }

    /**
     * Restores hit points (used by enemies that regenerate).
     *
     * @param amount hit points to restore
     */
    protected void heal(int amount) {
        if (!isDead() && amount > 0) {
            hp = Math.min(maxHp, hp + amount);
        }
    }

    /**
     * Slows this enemy down for a while. A stronger slow replaces a weaker one.
     *
     * @param factor   speed multiplier, for example 0.5 means half speed
     * @param duration seconds
     */
    public void applySlow(double factor, double duration) {
        double clamped = Math.max(0.1, Math.min(1.0, factor));
        if (clamped <= slowFactor || slowTimer <= 0) {
            slowFactor = clamped;
        }
        slowTimer = Math.max(slowTimer, duration);
    }

    /** @return speed after slow effects, in pixels per second */
    public double getCurrentSpeed() {
        return baseSpeed * slowFactor * speedModifier;
    }

    /** @return {@code true} while a slow effect is active */
    public boolean isSlowed() {
        return slowTimer > 0;
    }

    @Override
    public boolean isDead() {
        return hp <= 0;
    }

    @Override
    public int getHp() {
        return hp;
    }

    @Override
    public int getMaxHp() {
        return maxHp;
    }

    /** @return money given when killed */
    public int getReward() {
        return reward;
    }

    /** @return lives lost when reaching the base */
    public int getDamageToBase() {
        return damageToBase;
    }

    /** @return {@code true} if the enemy reached the end of the path */
    public boolean hasReachedEnd() {
        return reachedEnd;
    }

    /** @return pixels walked so far; towers attack the enemy that walked furthest */
    public double getDistanceTravelled() {
        return distanceTravelled;
    }

    /**
     * Lets an enemy announce something special that just happened to it.
     * Most enemies have nothing to say; the boss overrides this for phase 2.
     *
     * @return an effect to show once, or {@code null}
     */
    public logic.game.VisualEffect pollEffect() {
        return null;
    }

    /**
     * Main colour of this enemy, used for the pieces that fly out when it dies.
     * Each enemy type overrides it.
     *
     * @return colour as a web string
     */
    public String getColor() {
        return "#c0392b";
    }

    /** @return the waypoints this enemy follows */
    protected List<Point> getPath() {
        return path;
    }

    /** @return base speed without slow effects */
    public double getBaseSpeed() {
        return baseSpeed;
    }

    /**
     * Draws a shield bubble and its strength bar. Shared by every enemy that has a shield.
     *
     * @param gc     graphics context
     * @param shield the shield to draw
     * @param radius size of the enemy body
     */
    protected void drawShield(GraphicsContext gc, Shield shield, double radius) {
        if (!shield.isUp()) {
            return;
        }
        double r = radius + 5;
        gc.setFill(Color.web("#70a1ff", shield.isFlashing() ? 0.6 : 0.3));
        gc.fillOval(x - r, y - r, r * 2, r * 2);
        gc.setStroke(Color.web("#a4c8ff"));
        gc.setLineWidth(2);
        gc.strokeOval(x - r, y - r, r * 2, r * 2);
        double width = radius * 2 + 6;
        double top = y - radius - 15;
        gc.setFill(Color.web("#1e3799"));
        gc.fillRect(x - width / 2, top, width, 3);
        gc.setFill(Color.web("#4a90ff"));
        gc.fillRect(x - width / 2, top, width * shield.getPoints() / shield.getMaxPoints(), 3);
    }

    /**
     * Draws the health bar above the enemy and a blue ring when slowed.
     * Shared by every subclass.
     *
     * @param gc     graphics context
     * @param radius size of the enemy body
     */
    protected void drawStatus(GraphicsContext gc, double radius) {
        if (isSlowed()) {
            gc.setStroke(Color.web("#7fd8ff"));
            gc.setLineWidth(2);
            gc.strokeOval(x - radius - 3, y - radius - 3, (radius + 3) * 2, (radius + 3) * 2);
        }
        double width = radius * 2 + 6;
        double top = y - radius - 10;
        gc.setFill(Color.web("#300"));
        gc.fillRect(x - width / 2, top, width, 4);
        double ratio = (double) hp / maxHp;
        gc.setFill(ratio > 0.5 ? Color.web("#4cd137") : ratio > 0.25 ? Color.web("#fbc531") : Color.web("#e84118"));
        gc.fillRect(x - width / 2, top, width * ratio, 4);
    }
}
