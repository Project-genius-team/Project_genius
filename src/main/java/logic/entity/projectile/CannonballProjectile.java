package logic.entity.projectile;

import java.util.List;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import logic.entity.DamageType;
import logic.entity.enemy.Enemy;

/**
 * Cannonball that flies to where the enemy was when it was fired (not homing)
 * and explodes, damaging every enemy inside the splash radius.
 */
public class CannonballProjectile extends Projectile {

    public static final double SPEED = 260;
    /** Original mechanic "Shatter": frozen (slowed) enemies take extra cannon damage. */
    public static final double SHATTER_MULTIPLIER = 1.5;

    private final double splashRadius;
    private boolean shattered = false;

    /**
     * @param x            start x
     * @param y            start y
     * @param target       enemy aimed at
     * @param damage       damage to every enemy in the explosion
     * @param splashRadius explosion radius in pixels
     */
    public CannonballProjectile(double x, double y, Enemy target, int damage, double splashRadius) {
        super(x, y, target, damage, SPEED);
        this.splashRadius = splashRadius;
    }

    /** Flies to a fixed point, so it can miss fast enemies. */
    @Override
    protected boolean isHoming() {
        return false;
    }

    /**
     * Damages every enemy close to the impact point. Enemies slowed by an
     * Ice Tower shatter and take 1.5x damage (combo between Ice and Cannon).
     */
    @Override
    public void onHit(List<? extends Enemy> enemies) {
        for (Enemy e : enemies) {
            if (!e.isDead() && e.distanceTo(targetX, targetY) <= splashRadius) {
                if (e.isSlowed()) {
                    shattered = true;
                }
                e.takeDamage(calculateDamageAgainst(e), DamageType.EXPLOSION);
            }
        }
    }

    /**
     * @param e enemy hit by the explosion
     * @return damage for that enemy, including the shatter bonus
     */
    public int calculateDamageAgainst(Enemy e) {
        return e.isSlowed() ? (int) Math.round(damage * SHATTER_MULTIPLIER) : damage;
    }

    /** Shows an explosion as big as the splash; a blue one if it shattered a frozen enemy. */
    @Override
    public logic.game.VisualEffect getHitEffect() {
        logic.game.VisualEffect.Type type = shattered
                ? logic.game.VisualEffect.Type.SHATTER : logic.game.VisualEffect.Type.EXPLOSION;
        return new logic.game.VisualEffect(type, targetX, targetY, splashRadius, 0,
                shattered ? "#74c0fc" : "#ff922b");
    }

    public double getSplashRadius() {
        return splashRadius;
    }

    @Override
    public void render(GraphicsContext gc) {
        gc.setFill(Color.web("#1e1e1e"));
        gc.fillOval(x - 5, y - 5, 10, 10);
        gc.setFill(Color.web("#555"));
        gc.fillOval(x - 3, y - 4, 3, 3);
    }
}
