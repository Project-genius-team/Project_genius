package logic.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import logic.entity.enemy.BossEnemy;
import logic.entity.enemy.Enemy;
import logic.entity.enemy.FastEnemy;
import logic.entity.enemy.NormalEnemy;
import logic.entity.enemy.TankEnemy;
import logic.game.GameMap;
import logic.game.Point;

/**
 * Tests enemy movement, damage, armor, slow and regeneration.
 */
class EnemyTest {

    private List<Point> path;

    @BeforeEach
    void setUp() {
        // straight path along the top row, from x = -24 to x = 792
        path = new GameMap(new int[][]{{-1, 0}, {16, 0}}).getWaypoints();
    }

    @Test
    void normalEnemyTakesFullDamage() {
        Enemy e = new NormalEnemy(path, 1.0);
        e.takeDamage(15);
        assertEquals(NormalEnemy.BASE_HP - 15, e.getHp());
        assertFalse(e.isDead());
    }

    @Test
    void hpNeverGoesBelowZero() {
        Enemy e = new NormalEnemy(path, 1.0);
        e.takeDamage(1000);
        assertEquals(0, e.getHp());
        assertTrue(e.isDead());
    }

    @Test
    void tankArmorReducesDamage() {
        TankEnemy tank = new TankEnemy(path, 1.0);
        tank.takeDamage(10);
        assertEquals(TankEnemy.BASE_HP - (10 - TankEnemy.DEFAULT_ARMOR), tank.getHp());
    }

    @Test
    void armorAlwaysLetsAtLeastOneDamageThrough() {
        TankEnemy tank = new TankEnemy(path, 1.0);
        tank.takeDamage(2);
        assertEquals(TankEnemy.BASE_HP - 1, tank.getHp());
    }

    @Test
    void hpMultiplierMakesEnemiesStronger() {
        Enemy e = new NormalEnemy(path, 2.0);
        assertEquals(NormalEnemy.BASE_HP * 2, e.getMaxHp());
    }

    @Test
    void enemyMovesAlongPath() {
        Enemy e = new NormalEnemy(path, 1.0);
        double startX = e.getX();
        e.update(1.0);
        assertEquals(startX + NormalEnemy.SPEED, e.getX(), 0.001);
        assertEquals(NormalEnemy.SPEED, e.getDistanceTravelled(), 0.001);
        assertFalse(e.hasReachedEnd());
    }

    @Test
    void enemyReachesEndOfPath() {
        Enemy e = new NormalEnemy(path, 1.0);
        e.update(100);
        assertTrue(e.hasReachedEnd());
        assertEquals(path.get(path.size() - 1).x(), e.getX(), 0.001);
    }

    @Test
    void slowReducesSpeedThenWearsOff() {
        Enemy e = new NormalEnemy(path, 1.0);
        e.applySlow(0.5, 1.0);
        assertEquals(NormalEnemy.SPEED * 0.5, e.getCurrentSpeed(), 0.001);
        assertTrue(e.isSlowed());
        e.update(1.1);
        assertFalse(e.isSlowed());
        assertEquals(NormalEnemy.SPEED, e.getCurrentSpeed(), 0.001);
    }

    @Test
    void fastEnemyResistsHalfOfSlow() {
        Enemy e = new FastEnemy(path, 1.0);
        e.applySlow(0.5, 1.0);
        assertEquals(FastEnemy.SPEED * 0.75, e.getCurrentSpeed(), 0.001);
    }

    @Test
    void bossHasArmorAndRegenerates() {
        BossEnemy boss = new BossEnemy(path, 1.0);
        boss.takeDamage(BossEnemy.BASE_SHIELD + 105, DamageType.EXPLOSION); // shield, then armor 5 -> 100 damage
        assertEquals(BossEnemy.BASE_HP - 100, boss.getHp());
        boss.update(1.0);
        assertEquals(BossEnemy.BASE_HP - 100 + (int) BossEnemy.REGEN_PER_SECOND, boss.getHp());
    }

    @Test
    void bossDoesNotHealAboveMax() {
        BossEnemy boss = new BossEnemy(path, 1.0);
        boss.update(5.0);
        assertEquals(boss.getMaxHp(), boss.getHp());
    }
}
