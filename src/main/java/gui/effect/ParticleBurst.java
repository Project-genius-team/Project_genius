package gui.effect;

import java.util.Random;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/**
 * Small pieces that fly out from a point and fall down, for example when an enemy dies.
 */
public class ParticleBurst extends Effect {

    private final double[] px;
    private final double[] py;
    private final double[] vx;
    private final double[] vy;
    private final double[] size;
    private final String color;
    private final double gravity;

    /**
     * @param x       centre
     * @param y       centre
     * @param count   number of pieces
     * @param speed   starting speed in pixels per second
     * @param gravity how fast pieces fall (0 for none)
     * @param color   web colour
     * @param random  random generator
     */
    public ParticleBurst(double x, double y, int count, double speed, double gravity, String color, Random random) {
        super(x, y, 0.6);
        this.color = color;
        this.gravity = gravity;
        px = new double[count];
        py = new double[count];
        vx = new double[count];
        vy = new double[count];
        size = new double[count];
        for (int i = 0; i < count; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double v = speed * (0.4 + random.nextDouble() * 0.6);
            px[i] = x;
            py[i] = y;
            vx[i] = Math.cos(angle) * v;
            vy[i] = Math.sin(angle) * v - speed * 0.3;
            size[i] = 2 + random.nextDouble() * 3;
        }
    }

    @Override
    public void update(double dt) {
        super.update(dt);
        for (int i = 0; i < px.length; i++) {
            vy[i] += gravity * dt;
            px[i] += vx[i] * dt;
            py[i] += vy[i] * dt;
        }
    }

    @Override
    public void render(GraphicsContext gc) {
        double alpha = 1.0 - progress();
        gc.setFill(Color.web(color, alpha));
        for (int i = 0; i < px.length; i++) {
            gc.fillRect(px[i] - size[i] / 2, py[i] - size[i] / 2, size[i], size[i]);
        }
    }
}
