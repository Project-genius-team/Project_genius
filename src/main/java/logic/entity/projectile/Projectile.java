package logic.entity.projectile;

import java.util.List;

import logic.entity.Entity;
import logic.entity.enemy.Enemy;

/**
 * Base class of everything a tower fires. A projectile flies toward a point and,
 * when it arrives, {@link #onHit(List)} applies its effect. Each subclass has a
 * different effect.
 */
public abstract class Projectile extends Entity {

    protected final Enemy target;
    protected final int damage;
    private final double speed;

    /** Where the projectile is flying to. Homing projectiles update this every frame. */
    protected double targetX;
    protected double targetY;

    private boolean arrived = false;
    private boolean expired = false;

    /**
     * @param x      start x
     * @param y      start y
     * @param target enemy aimed at
     * @param damage damage dealt on hit
     * @param speed  pixels per second
     */
    protected Projectile(double x, double y, Enemy target, int damage, double speed) {
        super(x, y);
        this.target = target;
        this.damage = damage;
        this.speed = speed;
        this.targetX = target.getX();
        this.targetY = target.getY();
    }

    /** Flies toward the target. A homing projectile disappears if its target dies first. */
    @Override
    public void update(double dt) {
        if (isFinished()) {
            return;
        }
        if (isHoming()) {
            if (target.isDead()) {
                expired = true;
                return;
            }
            targetX = target.getX();
            targetY = target.getY();
        }
        double dx = targetX - x;
        double dy = targetY - y;
        double dist = Math.hypot(dx, dy);
        double step = speed * dt;
        if (dist <= step) {
            x = targetX;
            y = targetY;
            arrived = true;
        } else {
            x += dx / dist * step;
            y += dy / dist * step;
        }
    }

    /**
     * Whether the projectile follows a moving target. Overridden by projectiles
     * that fly to a fixed point.
     *
     * @return {@code true} by default
     */
    protected boolean isHoming() {
        return true;
    }

    /**
     * Applies the effect when the projectile reaches its destination.
     *
     * @param enemies every enemy on the map (needed for area damage)
     */
    public abstract void onHit(List<? extends Enemy> enemies);

    /**
     * What the screen should show when this projectile hits. Each projectile
     * type can override this; plain projectiles show nothing.
     *
     * @return the effect, or {@code null} for none
     */
    public logic.game.VisualEffect getHitEffect() {
        return null;
    }

    /** @return {@code true} when the projectile reached its destination this frame */
    public boolean hasArrived() {
        return arrived;
    }

    /** @return {@code true} when the projectile should be removed */
    public boolean isFinished() {
        return arrived || expired;
    }

    public Enemy getTarget() {
        return target;
    }

    public int getDamage() {
        return damage;
    }
}
