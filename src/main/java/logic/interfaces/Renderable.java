package logic.interfaces;

import javafx.scene.canvas.GraphicsContext;

/**
 * Anything that can draw itself on the game canvas.
 * <p>
 * The canvas does not need to know what kind of object it is drawing:
 * it simply calls {@link #render(GraphicsContext)} and each class draws itself
 * in its own way (polymorphism).
 */
public interface Renderable {

    /**
     * Draws this object.
     *
     * @param gc graphics context of the game canvas
     */
    void render(GraphicsContext gc);
}
