package logic.entity.projectile;

import java.util.List;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import logic.entity.DamageType;
import logic.entity.enemy.Enemy;

/**
 * Homing ice shard that deals a little damage and slows the enemy it hits.
 */
public class IceProjectile extends Projectile {

    public static final double SPEED = 340;

    private final double slowFactor;
    private final double slowDuration;

    /**
     * @param x            start x
     * @param y            start y
     * @param target       enemy aimed at
     * @param damage       damage on hit
     * @param slowFactor   speed multiplier applied to the enemy
     * @param slowDuration seconds the slow lasts
     */
    public IceProjectile(double x, double y, Enemy target, int damage, double slowFactor, double slowDuration) {
        super(x, y, target, damage, SPEED);
        this.slowFactor = slowFactor;
        this.slowDuration = slowDuration;
    }

    @Override
    public void onHit(List<? extends Enemy> enemies) {
        target.takeDamage(damage, DamageType.ICE);
        target.applySlow(slowFactor, slowDuration);
    }

    /** A small frosty sparkle where the shard hits. */
    @Override
    public logic.game.VisualEffect getHitEffect() {
        return new logic.game.VisualEffect(logic.game.VisualEffect.Type.FROST, x, y, 0, 0, "#c5f6fa");
    }

    @Override
    public void render(GraphicsContext gc) {
        gc.setFill(Color.web("#81ecec"));
        gc.fillPolygon(new double[]{x, x + 5, x, x - 5}, new double[]{y - 6, y, y + 6, y}, 4);
        gc.setFill(Color.WHITE);
        gc.fillOval(x - 1.5, y - 1.5, 3, 3);
    }
}
