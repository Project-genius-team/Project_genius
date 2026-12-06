package gui.effect;

import logic.interfaces.Renderable;

/**
 * A short animation drawn on top of the game, such as an explosion or floating text.
 * Every effect lives for a fixed time; subclasses decide how it looks.
 */
public abstract class Effect implements Renderable {

    protected final double x;
    protected final double y;
    private final double lifetime;
    private double age = 0;

    /**
     * @param x        position in pixels
     * @param y        position in pixels
     * @param lifetime seconds the effect is visible
     */
    protected Effect(double x, double y, double lifetime) {
        this.x = x;
        this.y = y;
        this.lifetime = lifetime;
    }

    /**
     * Moves the animation forward.
     *
     * @param dt seconds since the last frame
     */
    public void update(double dt) {
        age += dt;
    }

    /** @return {@code true} when the effect should be removed */
    public boolean isFinished() {
        return age >= lifetime;
    }

    /** @return how far the animation is, from 0.0 (start) to 1.0 (end) */
    protected double progress() {
        return Math.min(1.0, age / lifetime);
    }
}
