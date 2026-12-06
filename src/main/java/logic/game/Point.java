package logic.game;

/**
 * An immutable position in pixels.
 *
 * @param x horizontal position
 * @param y vertical position
 */
public record Point(double x, double y) {

    /**
     * @param ox other x
     * @param oy other y
     * @return straight-line distance to (ox, oy)
     */
    public double distanceTo(double ox, double oy) {
        return Math.hypot(x - ox, y - oy);
    }
}
