package logic.entity.tower;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import logic.entity.enemy.Enemy;
import logic.entity.projectile.ArrowProjectile;
import logic.entity.projectile.Projectile;
import logic.game.GameEvent;

/**
 * Cheap tower that shoots quickly at a single enemy.
 */
public class ArrowTower extends Tower {

    public static final int BASE_DAMAGE = 10;
    public static final double BASE_RANGE = 130;
    public static final double BASE_INTERVAL = 0.5;

    /**
     * @param col tile column
     * @param row tile row
     */
    public ArrowTower(int col, int row) {
        super(TowerType.ARROW, col, row, BASE_DAMAGE, BASE_RANGE, BASE_INTERVAL);
    }

    @Override
    protected Projectile createProjectile(Enemy target) {
        return new ArrowProjectile(x, y, target, getEffectiveDamage());
    }

    /** More damage, more range, shoots faster. */
    @Override
    protected void applyUpgrade() {
        damage += 6;
        range += 15;
        fireInterval *= 0.85;
    }

    @Override
    public GameEvent getShootEvent() {
        return GameEvent.SHOOT_ARROW;
    }

    @Override
    public void render(GraphicsContext gc) {
        drawBase(gc);
        gc.setFill(Color.web("#8b5a2b"));
        gc.fillRect(x - 9, y - 14, 18, 22);
        gc.setFill(Color.web("#2e8b57"));
        gc.fillPolygon(new double[]{x - 13, x + 13, x}, new double[]{y - 12, y - 12, y - 24}, 3);
        gc.setStroke(Color.web("#3b2a1a"));
        gc.setLineWidth(2);
        gc.strokeLine(x, y, x + Math.cos(aimAngle) * 14, y + Math.sin(aimAngle) * 14);
        drawLevel(gc);
    }
}
