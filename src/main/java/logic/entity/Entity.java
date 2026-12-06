package logic.entity;

import logic.interfaces.Renderable;

/**
 * Base class of everything that exists on the map: enemies, towers and projectiles.
 * <p>
 * It holds the shared data (position) and declares {@link #update(double)}, which
 * every subclass must implement in its own way. Because of this, the game loop
 * can treat all objects the same.
 */
public abstract class Entity implements Renderable {

    /** Position in pixels. Protected so subclasses can move themselves. */
    protected double x;
    protected double y;

    /**
     * @param x starting x in pixels
     * @param y starting y in pixels
     */
    protected Entity(double x, double y) {
        this.x = x;
        this.y = y;
    }

    /**
     * Advances this entity by one frame.
     *
     * @param dt seconds since the previous frame
     */
    public abstract void update(double dt);

    /** @return x position in pixels */
    public double getX() {
        return x;
    }

    /** @return y position in pixels */
    public double getY() {
        return y;
    }

    /**
     * @param ox other x
     * @param oy other y
     * @return distance from this entity to (ox, oy)
     */
    public double distanceTo(double ox, double oy) {
        return Math.hypot(x - ox, y - oy);
    }
}
