package gui;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/**
 * Draws a difficulty rating as stars, for example 2 of 3 filled.
 */
public class StarRating extends Canvas {

    private static final double SIZE = 20;
    private static final double GAP = 3;

    /**
     * @param filled number of gold stars
     * @param total  number of stars in total
     */
    public StarRating(int filled, int total) {
        super(total * SIZE + (total - 1) * GAP, SIZE);
        GraphicsContext gc = getGraphicsContext2D();
        for (int i = 0; i < total; i++) {
            double cx = i * (SIZE + GAP) + SIZE / 2;
            double cy = SIZE / 2;
            double[] xs = new double[10];
            double[] ys = new double[10];
            for (int p = 0; p < 10; p++) {
                double radius = p % 2 == 0 ? SIZE / 2 : SIZE / 4.6;
                double angle = -Math.PI / 2 + p * Math.PI / 5;
                xs[p] = cx + Math.cos(angle) * radius;
                ys[p] = cy + Math.sin(angle) * radius;
            }
            gc.setFill(i < filled ? Color.web("#f6c744") : Color.web("#4b5566"));
            gc.fillPolygon(xs, ys, 10);
        }
    }
}
