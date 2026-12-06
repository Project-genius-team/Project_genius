package logic.entity.enemy;

import java.util.List;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import logic.game.Point;

/**
 * A goblin with average health and speed.
 */
public class NormalEnemy extends Enemy {

    public static final int BASE_HP = 40;
    public static final double SPEED = 60;
    public static final int REWARD = 4;
    private static final double RADIUS = 12;

    /**
     * @param path        waypoints to follow
     * @param hpMultiplier multiplier that grows each wave
     */
    public NormalEnemy(List<Point> path, double hpMultiplier) {
        super(path, (int) Math.round(BASE_HP * hpMultiplier), SPEED, REWARD, 1);
    }

    @Override
    public String getColor() {
        return "#56c456";
    }

    @Override
    public void render(GraphicsContext gc) {
        gc.setFill(Color.web("#2d7a2d"));
        gc.fillOval(x - RADIUS, y - RADIUS, RADIUS * 2, RADIUS * 2);
        gc.setFill(Color.web("#56c456"));
        gc.fillOval(x - RADIUS + 3, y - RADIUS + 2, RADIUS * 2 - 6, RADIUS * 2 - 6);
        gc.setFill(Color.WHITE);
        gc.fillOval(x - 6, y - 4, 5, 5);
        gc.fillOval(x + 1, y - 4, 5, 5);
        gc.setFill(Color.BLACK);
        gc.fillOval(x - 4.5, y - 3, 2.5, 2.5);
        gc.fillOval(x + 2.5, y - 3, 2.5, 2.5);
        drawStatus(gc, RADIUS);
    }
}
