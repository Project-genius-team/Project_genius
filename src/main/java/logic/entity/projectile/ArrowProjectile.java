package logic.entity.projectile;

import java.util.List;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import logic.entity.DamageType;
import logic.entity.enemy.Enemy;

/**
 * Homing arrow that damages a single enemy.
 */
public class ArrowProjectile extends Projectile {

    public static final double SPEED = 420;

    /**
     * @param x      start x
     * @param y      start y
     * @param target enemy aimed at
     * @param damage damage on hit
     */
    public ArrowProjectile(double x, double y, Enemy target, int damage) {
        super(x, y, target, damage, SPEED);
    }

    @Override
    public void onHit(List<? extends Enemy> enemies) {
        target.takeDamage(damage, DamageType.ARROW);
    }

    @Override
    public void render(GraphicsContext gc) {
        double angle = Math.atan2(targetY - y, targetX - x);
        double tx = x - Math.cos(angle) * 12;
        double ty = y - Math.sin(angle) * 12;
        gc.setStroke(Color.web("#5c3d1e"));
        gc.setLineWidth(2);
        gc.strokeLine(tx, ty, x, y);
        gc.setFill(Color.web("#dcdde1"));
        gc.fillOval(x - 2, y - 2, 4, 4);
    }
}
