package logic.entity.enemy;

import java.util.List;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import logic.game.Point;

/**
 * A fast wolf with low health. It is only half affected by slow effects.
 */
public class FastEnemy extends Enemy {

    public static final int BASE_HP = 25;
    public static final double SPEED = 110;
    public static final int REWARD = 5;
    private static final double RADIUS = 9;

    /**
     * @param path        waypoints to follow
     * @param hpMultiplier multiplier that grows each wave
     */
    public FastEnemy(List<Point> path, double hpMultiplier) {
        super(path, (int) Math.round(BASE_HP * hpMultiplier), SPEED, REWARD, 1);
    }

    /**
     * Overrides the parent's slow: only half of the slow is applied.
     * For example a 0.5 slow becomes 0.75.
     */
    @Override
    public void applySlow(double factor, double duration) {
        double weakened = 1.0 - (1.0 - factor) / 2.0;
        super.applySlow(weakened, duration);
    }

    @Override
    public String getColor() {
        return "#fbd46d";
    }

    @Override
    public void render(GraphicsContext gc) {
        gc.setFill(Color.web("#e1b12c"));
        gc.fillPolygon(new double[]{x - RADIUS - 3, x + RADIUS + 3, x - RADIUS - 3},
                new double[]{y - RADIUS, y, y + RADIUS}, 3);
        gc.setFill(Color.web("#fbd46d"));
        gc.fillOval(x - RADIUS + 1, y - RADIUS + 3, RADIUS * 2 - 4, RADIUS * 2 - 6);
        gc.setFill(Color.web("#c23616"));
        gc.fillOval(x + 1, y - 3, 3, 3);
        drawStatus(gc, RADIUS);
    }
}
