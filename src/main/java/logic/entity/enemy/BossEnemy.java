package logic.entity.enemy;

import java.util.List;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import logic.entity.DamageType;
import logic.game.Point;

/**
 * The final boss. It extends {@link TankEnemy} (so it also has armor) and adds
 * health regeneration and a {@link Shield} that blocks arrows. When its health
 * falls below half, the shield comes back once (phase 2).
 * <p>
 * This shows a three-level inheritance chain (Entity &rarr; Enemy &rarr; TankEnemy
 * &rarr; BossEnemy) together with composition (the boss <i>has a</i> Shield).
 */
public class BossEnemy extends TankEnemy {

    public static final int BASE_HP = 1200;
    public static final double SPEED = 28;
    public static final double REGEN_PER_SECOND = 6;
    public static final int BASE_SHIELD = 250;
    public static final int DAMAGE_TO_BASE = 5;
    private static final double RADIUS = 22;

    private double regenBuffer = 0;
    private final Shield shield;
    private boolean phaseTwo = false;
    private boolean announcePhaseTwo = false;

    /**
     * @param path        waypoints to follow
     * @param hpMultiplier multiplier that grows each wave
     */
    public BossEnemy(List<Point> path, double hpMultiplier) {
        super(path, (int) Math.round(BASE_HP * hpMultiplier), SPEED, 100, DAMAGE_TO_BASE, 5);
        this.shield = new Shield((int) Math.round(BASE_SHIELD * hpMultiplier));
    }

    /**
     * The shield takes the hit first; whatever gets through is reduced by armor
     * (TankEnemy). Below half health the shield recharges once.
     */
    @Override
    public void takeDamage(int amount, DamageType type) {
        if (isDead()) {
            return;
        }
        int left = shield.absorb(amount, type);
        if (left > 0) {
            super.takeDamage(left, type);
        }
        if (!phaseTwo && !isDead() && getHp() <= getMaxHp() / 2) {
            phaseTwo = true;
            announcePhaseTwo = true;
            shield.recharge();
        }
    }

    /** Announces phase 2 once, so the screen can show a warning. */
    @Override
    public logic.game.VisualEffect pollEffect() {
        if (!announcePhaseTwo) {
            return null;
        }
        announcePhaseTwo = false;
        return new logic.game.VisualEffect(logic.game.VisualEffect.Type.BOSS_SHIELD, x, y, 0, 0, "#74c0fc");
    }

    /** @return remaining shield points */
    public int getShield() {
        return shield.getPoints();
    }

    /** @return {@code true} after the shield came back at half health */
    public boolean isPhaseTwo() {
        return phaseTwo;
    }

    /** Regenerates health, then moves like every other enemy (super.update). */
    @Override
    public void update(double dt) {
        shield.update(dt);
        regenBuffer += REGEN_PER_SECOND * dt;
        int whole = (int) regenBuffer;
        if (whole > 0) {
            heal(whole);
            regenBuffer -= whole;
        }
        super.update(dt);
    }

    @Override
    public String getColor() {
        return "#8e44ad";
    }

    @Override
    public void render(GraphicsContext gc) {
        gc.setFill(Color.web("#5b2c6f"));
        gc.fillOval(x - RADIUS, y - RADIUS, RADIUS * 2, RADIUS * 2);
        gc.setFill(Color.web("#8e44ad"));
        gc.fillOval(x - RADIUS + 4, y - RADIUS + 4, RADIUS * 2 - 8, RADIUS * 2 - 8);
        // crown
        gc.setFill(Color.GOLD);
        gc.fillPolygon(new double[]{x - 12, x - 12, x - 6, x, x + 6, x + 12, x + 12},
                new double[]{y - 10, y - 22, y - 15, y - 24, y - 15, y - 22, y - 10}, 7);
        gc.setFill(Color.web("#ff4757"));
        gc.fillOval(x - 8, y - 4, 6, 6);
        gc.fillOval(x + 2, y - 4, 6, 6);
        drawShield(gc, shield, RADIUS + 4);
        drawStatus(gc, RADIUS + 6);
    }
}
