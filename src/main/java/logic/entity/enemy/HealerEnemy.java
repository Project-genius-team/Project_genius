package logic.entity.enemy;

import java.util.List;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import logic.game.Point;

/**
 * A priest that heals every enemy around it (including itself) every few seconds.
 * Overrides {@link #affectAllies(List, double)}.
 */
public class HealerEnemy extends Enemy {

    public static final int BASE_HP = 50;
    public static final double SPEED = 48;
    public static final int REWARD = 8;
    public static final double HEAL_RADIUS = 90;
    public static final double HEAL_INTERVAL = 1.5;
    /** Each heal restores this share of the target's maximum hit points. */
    public static final double HEAL_PERCENT = 0.12;
    private static final double RADIUS = 12;

    private double healTimer = HEAL_INTERVAL;
    private double pulseTimer = 0;

    /**
     * @param path        waypoints to follow
     * @param hpMultiplier multiplier that grows each wave
     */
    public HealerEnemy(List<Point> path, double hpMultiplier) {
        super(path, (int) Math.round(BASE_HP * hpMultiplier), SPEED, REWARD, 1);
    }

    /** Every {@value #HEAL_INTERVAL} seconds, heals enemies inside the heal radius. */
    @Override
    public void affectAllies(List<Enemy> allies, double dt) {
        pulseTimer = Math.max(0, pulseTimer - dt);
        healTimer -= dt;
        if (healTimer > 0) {
            return;
        }
        healTimer += HEAL_INTERVAL;
        pulseTimer = 0.4;
        for (Enemy e : allies) {
            if (!e.isDead() && distanceTo(e.getX(), e.getY()) <= HEAL_RADIUS) {
                e.heal((int) Math.ceil(e.getMaxHp() * HEAL_PERCENT));
            }
        }
    }

    @Override
    public String getColor() {
        return "#2ed573";
    }

    @Override
    public void render(GraphicsContext gc) {
        if (pulseTimer > 0) {
            double r = HEAL_RADIUS * (1 - pulseTimer / 0.4);
            gc.setStroke(Color.web("#7bed9f", pulseTimer / 0.4));
            gc.setLineWidth(3);
            gc.strokeOval(x - r, y - r, r * 2, r * 2);
        }
        gc.setFill(Color.web("#dfe4ea"));
        gc.fillOval(x - RADIUS, y - RADIUS, RADIUS * 2, RADIUS * 2);
        gc.setFill(Color.web("#2ed573"));
        gc.fillRect(x - 2.5, y - 8, 5, 16);
        gc.fillRect(x - 8, y - 2.5, 16, 5);
        drawStatus(gc, RADIUS);
    }
}
