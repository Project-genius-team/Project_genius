package logic.entity.tower;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import logic.entity.enemy.Enemy;
import logic.entity.projectile.IceProjectile;
import logic.entity.projectile.Projectile;
import logic.game.GameEvent;

/**
 * Support tower: does little damage but slows the enemy it hits.
 */
public class IceTower extends Tower {

    public static final int BASE_DAMAGE = 3;
    public static final double BASE_RANGE = 110;
    public static final double BASE_INTERVAL = 1.0;
    public static final double BASE_SLOW = 0.5;
    public static final double BASE_SLOW_DURATION = 1.5;

    private double slowFactor = BASE_SLOW;
    private double slowDuration = BASE_SLOW_DURATION;

    /**
     * @param col tile column
     * @param row tile row
     */
    public IceTower(int col, int row) {
        super(TowerType.ICE, col, row, BASE_DAMAGE, BASE_RANGE, BASE_INTERVAL);
    }

    @Override
    protected Projectile createProjectile(Enemy target) {
        return new IceProjectile(x, y, target, getEffectiveDamage(), slowFactor, slowDuration);
    }

    /** Stronger and longer slow, a little more damage. */
    @Override
    protected void applyUpgrade() {
        damage += 2;
        slowFactor = Math.max(0.25, slowFactor - 0.1);
        slowDuration += 0.5;
    }

    public double getSlowFactor() {
        return slowFactor;
    }

    public double getSlowDuration() {
        return slowDuration;
    }

    @Override
    public GameEvent getShootEvent() {
        return GameEvent.SHOOT_ICE;
    }

    @Override
    public void render(GraphicsContext gc) {
        drawBase(gc);
        gc.setFill(Color.web("#74b9ff"));
        gc.fillPolygon(new double[]{x, x + 11, x, x - 11}, new double[]{y - 20, y - 2, y + 10, y - 2}, 4);
        gc.setFill(Color.web("#dff9fb"));
        gc.fillPolygon(new double[]{x, x + 5, x, x - 5}, new double[]{y - 14, y - 3, y + 4, y - 3}, 4);
        drawLevel(gc);
    }
}
