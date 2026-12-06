package logic.entity.tower;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import logic.entity.enemy.Enemy;
import logic.entity.projectile.CannonballProjectile;
import logic.entity.projectile.Projectile;
import logic.game.GameEvent;

/**
 * Expensive tower that fires slow cannonballs which explode and hurt every
 * enemy near the impact point.
 */
public class CannonTower extends Tower {

    public static final int BASE_DAMAGE = 22;
    public static final double BASE_RANGE = 115;
    public static final double BASE_INTERVAL = 1.4;
    public static final double BASE_SPLASH = 50;

    private double splashRadius = BASE_SPLASH;

    /**
     * @param col tile column
     * @param row tile row
     */
    public CannonTower(int col, int row) {
        super(TowerType.CANNON, col, row, BASE_DAMAGE, BASE_RANGE, BASE_INTERVAL);
    }

    @Override
    protected Projectile createProjectile(Enemy target) {
        return new CannonballProjectile(x, y, target, getEffectiveDamage(), splashRadius);
    }

    /** More damage and a bigger explosion. */
    @Override
    protected void applyUpgrade() {
        damage += 14;
        splashRadius += 12;
    }

    public double getSplashRadius() {
        return splashRadius;
    }

    @Override
    public GameEvent getShootEvent() {
        return GameEvent.SHOOT_CANNON;
    }

    @Override
    public void render(GraphicsContext gc) {
        drawBase(gc);
        gc.setFill(Color.web("#2f3640"));
        gc.fillOval(x - 12, y - 12, 24, 24);
        // barrel turns toward the last target
        gc.save();
        gc.translate(x, y);
        gc.rotate(Math.toDegrees(aimAngle));
        gc.setFill(Color.web("#1e272e"));
        gc.fillRect(0, -5, 20, 10);
        gc.restore();
        gc.setFill(Color.web("#718093"));
        gc.fillOval(x - 5, y - 5, 10, 10);
        drawLevel(gc);
    }
}
