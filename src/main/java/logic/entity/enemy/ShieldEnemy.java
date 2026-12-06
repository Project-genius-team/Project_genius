package logic.entity.enemy;

import java.util.List;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import logic.entity.DamageType;
import logic.game.Point;

/**
 * A soldier with a magic {@link Shield}. While the shield is up, arrows are blocked
 * completely. Cannonballs and ice damage the shield first; once it breaks,
 * the soldier takes damage normally.
 */
public class ShieldEnemy extends Enemy {

    public static final int BASE_HP = 45;
    public static final int BASE_SHIELD = 40;
    public static final double SPEED = 55;
    public static final int REWARD = 8;
    private static final double RADIUS = 12;

    private final Shield shield;

    /**
     * @param path        waypoints to follow
     * @param hpMultiplier multiplier that grows each wave
     */
    public ShieldEnemy(List<Point> path, double hpMultiplier) {
        super(path, (int) Math.round(BASE_HP * hpMultiplier), SPEED, REWARD, 1);
        this.shield = new Shield((int) Math.round(BASE_SHIELD * hpMultiplier));
    }

    /** The shield takes the hit first; only what is left reaches the hit points. */
    @Override
    public void takeDamage(int amount, DamageType type) {
        if (isDead()) {
            return;
        }
        int left = shield.absorb(amount, type);
        if (left > 0) {
            super.takeDamage(left, type);
        }
    }

    @Override
    public void update(double dt) {
        shield.update(dt);
        super.update(dt);
    }

    /** @return remaining shield points */
    public int getShield() {
        return shield.getPoints();
    }

    /** @return {@code true} while the shield is up */
    public boolean hasShield() {
        return shield.isUp();
    }

    @Override
    public String getColor() {
        return "#70a1ff";
    }

    @Override
    public void render(GraphicsContext gc) {
        gc.setFill(Color.web("#2f3542"));
        gc.fillOval(x - RADIUS, y - RADIUS, RADIUS * 2, RADIUS * 2);
        gc.setFill(Color.web("#57606f"));
        gc.fillOval(x - RADIUS + 3, y - RADIUS + 3, RADIUS * 2 - 6, RADIUS * 2 - 6);
        gc.setFill(Color.web("#eccc68"));
        gc.fillRect(x - 6, y - 3, 12, 3);
        drawShield(gc, shield, RADIUS);
        drawStatus(gc, RADIUS);
    }
}
