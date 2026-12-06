package logic.entity.enemy;

import java.util.List;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import logic.game.Point;

/**
 * Small, fast slime created when a {@link SplitterEnemy} dies.
 */
public class MiniSlimeEnemy extends Enemy {

    public static final int BASE_HP = 15;
    public static final double SPEED = 85;
    public static final int REWARD = 2;
    private static final double RADIUS = 7;

    /**
     * @param path        waypoints to follow
     * @param hpMultiplier multiplier that grows each wave
     */
    public MiniSlimeEnemy(List<Point> path, double hpMultiplier) {
        super(path, (int) Math.round(BASE_HP * hpMultiplier), SPEED, REWARD, 1);
    }

    @Override
    public String getColor() {
        return "#ff6b6b";
    }

    @Override
    public void render(GraphicsContext gc) {
        gc.setFill(Color.web("#e74c3c"));
        gc.fillOval(x - RADIUS, y - RADIUS + 1, RADIUS * 2, RADIUS * 2 - 1);
        gc.setFill(Color.WHITE);
        gc.fillOval(x - 4, y - 3, 3, 3);
        gc.fillOval(x + 1, y - 3, 3, 3);
        drawStatus(gc, RADIUS);
    }
}
