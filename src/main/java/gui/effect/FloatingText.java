package gui.effect;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

/**
 * Text that floats up and fades out, for example "+$4" when an enemy dies.
 */
public class FloatingText extends Effect {

    private final String text;
    private final String color;

    /**
     * @param x     start position
     * @param y     start position
     * @param text  text to show
     * @param color web colour
     */
    public FloatingText(double x, double y, String text, String color) {
        super(x, y, 0.9);
        this.text = text;
        this.color = color;
    }

    @Override
    public void render(GraphicsContext gc) {
        double p = progress();
        double alpha = 1.0 - p * p;
        double drawY = y - 14 - 28 * p;
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("System", FontWeight.BOLD, 14));
        gc.setFill(Color.web("#000000", 0.6 * alpha));
        gc.fillText(text, x + 1, drawY + 1);
        gc.setFill(Color.web(color, alpha));
        gc.fillText(text, x, drawY);
    }
}
