package logic.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import logic.entity.enemy.BossEnemy;
import logic.entity.enemy.Shield;
import logic.entity.enemy.TankEnemy;
import logic.game.GameMap;
import logic.game.Point;
import logic.game.VisualEffect;

/**
 * Tests the Shield class and the boss's shield with its phase 2.
 */
class BossShieldTest {

    private List<Point> path;

    @BeforeEach
    void setUp() {
        path = new GameMap(new int[][]{{-1, 0}, {16, 0}}).getWaypoints();
    }

    @Test
    void shieldBlocksArrowsCompletely() {
        Shield shield = new Shield(50);
        assertEquals(0, shield.absorb(30, DamageType.ARROW));
        assertEquals(50, shield.getPoints());
    }

    @Test
    void shieldPassesOnExtraDamage() {
        Shield shield = new Shield(50);
        assertEquals(10, shield.absorb(60, DamageType.EXPLOSION));
        assertFalse(shield.isUp());
        assertEquals(30, shield.absorb(30, DamageType.ARROW)); // broken shield does nothing
    }

    @Test
    void bossIgnoresArrowsWhileShielded() {
        BossEnemy boss = new BossEnemy(path, 1.0);
        boss.takeDamage(100, DamageType.ARROW);
        assertEquals(BossEnemy.BASE_HP, boss.getHp());
        assertEquals(BossEnemy.BASE_SHIELD, boss.getShield());
    }

    @Test
    void bossShieldBreaksThenArmorApplies() {
        BossEnemy boss = new BossEnemy(path, 1.0);
        boss.takeDamage(BossEnemy.BASE_SHIELD + 25, DamageType.EXPLOSION);
        assertEquals(0, boss.getShield());
        // 25 got through, minus the boss's armor of 5
        assertEquals(BossEnemy.BASE_HP - 20, boss.getHp());
    }

    @Test
    void shieldComesBackOnceAtHalfHealth() {
        BossEnemy boss = new BossEnemy(path, 1.0);
        boss.takeDamage(BossEnemy.BASE_SHIELD, DamageType.EXPLOSION); // break shield
        assertFalse(boss.isPhaseTwo());
        boss.takeDamage(BossEnemy.BASE_HP / 2 + 10, DamageType.EXPLOSION);
        assertTrue(boss.isPhaseTwo());
        assertEquals(BossEnemy.BASE_SHIELD, boss.getShield());

        VisualEffect warning = boss.pollEffect();
        assertNotNull(warning);
        assertEquals(VisualEffect.Type.BOSS_SHIELD, warning.type());
        assertNull(boss.pollEffect()); // only announced once
    }

    @Test
    void normalTankHasNoAnnouncements() {
        assertNull(new TankEnemy(path, 1.0).pollEffect());
    }
}
