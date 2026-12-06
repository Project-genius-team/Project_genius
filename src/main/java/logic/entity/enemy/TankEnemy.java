package logic.entity.enemy;

import java.util.List;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import logic.game.Point;

/**
 * A slow armored knight. Armor reduces every hit by a fixed amount,
 * so weak, fast-shooting towers are less effective against it.
 */
public class TankEnemy extends Enemy {

    public static final int BASE_HP = 120;
    public static final double SPEED = 38;
    public static final int DEFAULT_ARMOR = 3;
    public static final int REWARD = 10;
    private static final double RADIUS = 14;

    /** Protected so that a subclass (BossEnemy) can use a different armor value. */
    protected final int armor;

    /**
     * @param path        waypoints to follow
     * @param hpMultiplier multiplier that grows each wave
     */
    public TankEnemy(List<Point> path, double hpMultiplier) {
        this(path, (int) Math.round(BASE_HP * hpMultiplier), SPEED, REWARD, 2, DEFAULT_ARMOR);
    }

    /**
     * Full constructor used by subclasses.
     *
     * @param path         waypoints
     * @param maxHp        hit points
     * @param speed        pixels per second
     * @param reward       money when killed
     * @param damageToBase lives lost at the base
     * @param armor        damage removed from every hit
     */
    protected TankEnemy(List<Point> path, int maxHp, double speed, int reward, int damageToBase, int armor) {
        super(path, maxHp, speed, reward, damageToBase);
        this.armor = armor;
    }

    /** Armor reduces each hit. */
    @Override
    protected int calculateDamage(int rawDamage) {
        return rawDamage - armor;
    }

    /** @return armor value */
    public int getArmor() {
        return armor;
    }

    @Override
    public String getColor() {
        return "#9a9a9a";
    }

    @Override
    public void render(GraphicsContext gc) {
        gc.setFill(Color.web("#4b4b4b"));
        gc.fillRoundRect(x - RADIUS, y - RADIUS, RADIUS * 2, RADIUS * 2, 8, 8);
        gc.setFill(Color.web("#9a9a9a"));
        gc.fillRoundRect(x - RADIUS + 3, y - RADIUS + 3, RADIUS * 2 - 6, RADIUS * 2 - 6, 6, 6);
        gc.setFill(Color.web("#2f2f2f"));
        gc.fillRect(x - 7, y - 3, 14, 3);
        drawStatus(gc, RADIUS);
    }
}
