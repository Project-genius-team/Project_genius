package gui.effect;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/**
 * A flash that grows to the explosion radius and fades, so the player can see
 * exactly which area a cannonball hit.
 */
public class ExplosionRing extends Effect {

    private final double radius;
    private final String color;

    /**
     * @param x      centre
     * @param y      centre
     * @param radius final radius in pixels
     * @param color  web colour
     */
    public ExplosionRing(double x, double y, double radius, String color) {
        super(x, y, 0.35);
        this.radius = radius;
        this.color = color;
    }

    @Override
    public void render(GraphicsContext gc) {
        double p = progress();
        double r = radius * (0.3 + 0.7 * Math.sqrt(p));
        double alpha = 1.0 - p;
        gc.setFill(Color.web(color, 0.35 * alpha));
        gc.fillOval(x - r, y - r, r * 2, r * 2);
        gc.setStroke(Color.web(color, 0.9 * alpha));
        gc.setLineWidth(3);
        gc.strokeOval(x - r, y - r, r * 2, r * 2);
        double core = r * 0.35 * (1 - p);
        gc.setFill(Color.web("#fff3bf", alpha));
        gc.fillOval(x - core, y - core, core * 2, core * 2);
    }
}
