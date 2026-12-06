package logic.entity.enemy;

import java.util.ArrayList;
import java.util.List;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import logic.game.Point;

/**
 * A slime that breaks into two small, fast slimes when it dies.
 * Overrides {@link #onDeath()} to leave enemies behind.
 */
public class SplitterEnemy extends Enemy {

    public static final int BASE_HP = 60;
    public static final double SPEED = 50;
    public static final int REWARD = 5;
    public static final int CHILDREN = 2;
    private static final double RADIUS = 14;

    private final double hpMultiplier;

    /**
     * @param path        waypoints to follow
     * @param hpMultiplier multiplier that grows each wave (also passed to the children)
     */
    public SplitterEnemy(List<Point> path, double hpMultiplier) {
        super(path, (int) Math.round(BASE_HP * hpMultiplier), SPEED, REWARD, 2);
        this.hpMultiplier = hpMultiplier;
    }

    /** Creates two small slimes at the place where this one died. */
    @Override
    public List<Enemy> onDeath() {
        List<Enemy> children = new ArrayList<>();
        for (int i = 0; i < CHILDREN; i++) {
            MiniSlimeEnemy child = new MiniSlimeEnemy(getPath(), hpMultiplier);
            child.copyPositionFrom(this);
            // the second child is pushed a little forward so they do not overlap
            if (i > 0) {
                child.update(0.15);
            }
            children.add(child);
        }
        return children;
    }

    @Override
    public String getColor() {
        return "#e74c3c";
    }

    @Override
    public void render(GraphicsContext gc) {
        gc.setFill(Color.web("#c0392b"));
        gc.fillOval(x - RADIUS, y - RADIUS + 2, RADIUS * 2, RADIUS * 2 - 2);
        gc.setFill(Color.web("#e74c3c"));
        gc.fillOval(x - RADIUS + 3, y - RADIUS + 4, RADIUS * 2 - 6, RADIUS * 2 - 9);
        // crack in the middle shows it will split
        gc.setStroke(Color.web("#641e16"));
        gc.setLineWidth(2);
        gc.strokeLine(x, y - RADIUS + 3, x - 3, y);
        gc.strokeLine(x - 3, y, x + 2, y + RADIUS - 4);
        gc.setFill(Color.WHITE);
        gc.fillOval(x - 8, y - 5, 4, 4);
        gc.fillOval(x + 4, y - 5, 4, 4);
        drawStatus(gc, RADIUS);
    }
}
