package logic.entity.tower;

import java.util.List;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import logic.entity.Entity;
import logic.entity.enemy.Enemy;
import logic.entity.projectile.Projectile;
import logic.game.GameEvent;
import logic.game.GameMap;
import logic.interfaces.Attackable;
import logic.interfaces.Upgradable;

/**
 * Base class of all towers. A tower stands on one tile, waits for its cooldown,
 * picks the enemy that is closest to the base and fires a projectile.
 * <p>
 * Which projectile is fired and what an upgrade improves is decided by each
 * subclass through {@link #createProjectile(Enemy)} and {@link #applyUpgrade()}.
 */
public abstract class Tower extends Entity implements Attackable, Upgradable {

    public static final int MAX_LEVEL = 3;
    /** Extra damage for each different tower type standing next to this tower. */
    public static final double ALLIANCE_BONUS = 0.08;

    private final TowerType type;
    private final int col;
    private final int row;

    /** Stats are protected so each subclass can improve them in applyUpgrade(). */
    protected int damage;
    protected double range;
    protected double fireInterval;

    private double cooldown = 0;
    private int level = 1;
    private int totalInvested;

    /** Number of different tower types next to this tower (0 to 2). Set by GameLogic. */
    private int allianceCount = 0;

    /** Range multiplier from the wave event (Fog makes it smaller). Set by GameLogic. */
    private double rangeModifier = 1.0;

    /** Direction of the last shot, used to rotate the barrel when drawing. */
    protected double aimAngle = -Math.PI / 2;

    /**
     * @param type         tower kind (holds name and price)
     * @param col          tile column
     * @param row          tile row
     * @param damage       damage per shot
     * @param range        attack range in pixels
     * @param fireInterval seconds between shots
     */
    protected Tower(TowerType type, int col, int row, int damage, double range, double fireInterval) {
        super(col * GameMap.TILE_SIZE + GameMap.TILE_SIZE / 2.0, row * GameMap.TILE_SIZE + GameMap.TILE_SIZE / 2.0);
        this.type = type;
        this.col = col;
        this.row = row;
        this.damage = damage;
        this.range = range;
        this.fireInterval = fireInterval;
        this.totalInvested = type.getCost();
    }

    /** Counts down the cooldown. */
    @Override
    public void update(double dt) {
        cooldown = Math.max(0, cooldown - dt);
    }

    /** Picks the living enemy inside the range that has walked the furthest. */
    @Override
    public Enemy findTarget(List<? extends Enemy> enemies) {
        Enemy best = null;
        for (Enemy e : enemies) {
            if (e.isDead() || e.hasReachedEnd()) {
                continue;
            }
            if (isInRange(e) && (best == null || e.getDistanceTravelled() > best.getDistanceTravelled())) {
                best = e;
            }
        }
        return best;
    }

    /**
     * @param e enemy to check
     * @return {@code true} if the enemy is inside this tower's range
     */
    public boolean isInRange(Enemy e) {
        return distanceTo(e.getX(), e.getY()) <= getRange();
    }

    @Override
    public boolean isReady() {
        return cooldown <= 0;
    }

    /** Resets the cooldown and lets the subclass create its own projectile. */
    @Override
    public Projectile shoot(Enemy target) {
        cooldown = fireInterval;
        aimAngle = Math.atan2(target.getY() - y, target.getX() - x);
        return createProjectile(target);
    }

    /**
     * Factory method: each tower decides what kind of projectile it fires.
     *
     * @param target enemy to attack
     * @return new projectile
     */
    protected abstract Projectile createProjectile(Enemy target);

    /** @return the sound event for this tower's shot */
    public abstract GameEvent getShootEvent();

    @Override
    public boolean canUpgrade() {
        return level < MAX_LEVEL;
    }

    /**
     * Upgrade price as a share of the tower's price: level 1 to 2 costs 85%,
     * level 2 to 3 costs 200%. The last level is expensive so the player cannot
     * win just by maxing a few towers in one spot.
     */
    private static final double[] UPGRADE_PRICE = {0.85, 2.0};

    @Override
    public int getUpgradeCost() {
        if (!canUpgrade()) {
            return 0;
        }
        return (int) Math.round(type.getCost() * UPGRADE_PRICE[level - 1]);
    }

    /**
     * Increases the level and calls {@link #applyUpgrade()}.
     * Does nothing at the maximum level.
     */
    @Override
    public void upgrade() {
        if (!canUpgrade()) {
            return;
        }
        totalInvested += getUpgradeCost();
        level++;
        applyUpgrade();
    }

    /** Each tower improves different stats when upgraded. */
    protected abstract void applyUpgrade();

    /**
     * Original mechanic "Alliance": a tower next to towers of other types
     * gets more damage. GameLogic calls this whenever towers are built or sold.
     *
     * @param count number of different neighbouring tower types
     */
    public void setAllianceCount(int count) {
        this.allianceCount = Math.max(0, count);
    }

    /** @return number of different neighbouring tower types */
    public int getAllianceCount() {
        return allianceCount;
    }

    /** @return damage multiplier from the alliance bonus, for example 1.15 */
    public double getDamageMultiplier() {
        return 1.0 + ALLIANCE_BONUS * allianceCount;
    }

    /** @return damage after the alliance bonus; this is what projectiles deal */
    public int getEffectiveDamage() {
        return (int) Math.round(damage * getDamageMultiplier());
    }

    /** @return money returned when sold (70% of everything spent on it) */
    public int getSellValue() {
        return (int) Math.round(totalInvested * 0.7);
    }

    @Override
    public int getLevel() {
        return level;
    }

    public TowerType getType() {
        return type;
    }

    public int getCol() {
        return col;
    }

    public int getRow() {
        return row;
    }

    public int getDamage() {
        return damage;
    }

    /** @return attack range in pixels, including the wave event effect */
    public double getRange() {
        return range * rangeModifier;
    }

    /**
     * @param modifier range multiplier from the wave event, for example 0.75 for Fog
     */
    public void setRangeModifier(double modifier) {
        this.rangeModifier = modifier;
    }

    public double getFireInterval() {
        return fireInterval;
    }

    /**
     * Draws the stone base and level stars shared by every tower.
     *
     * @param gc graphics context
     */
    protected void drawBase(GraphicsContext gc) {
        double half = GameMap.TILE_SIZE / 2.0 - 4;
        gc.setFill(Color.web("#6d6d6d"));
        gc.fillRoundRect(x - half, y - half, half * 2, half * 2, 10, 10);
        gc.setFill(Color.web("#8f8f8f"));
        gc.fillRoundRect(x - half + 3, y - half + 3, half * 2 - 6, half * 2 - 6, 8, 8);
    }

    /**
     * Draws small yellow dots showing the level.
     *
     * @param gc graphics context
     */
    protected void drawLevel(GraphicsContext gc) {
        gc.setFill(Color.GOLD);
        for (int i = 0; i < level; i++) {
            gc.fillOval(x - 12 + i * 9, y + 13, 6, 6);
        }
    }
}
