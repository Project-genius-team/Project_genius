package logic.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import logic.entity.enemy.Enemy;
import logic.entity.enemy.HealerEnemy;
import logic.entity.enemy.MiniSlimeEnemy;
import logic.entity.enemy.NormalEnemy;
import logic.entity.enemy.ShieldEnemy;
import logic.entity.enemy.SplitterEnemy;
import logic.game.GameMap;
import logic.game.Point;

/**
 * Tests the Splitter, Healer and Shield enemies and the wave event modifiers.
 */
class SpecialEnemyTest {

    private List<Point> path;

    @BeforeEach
    void setUp() {
        path = new GameMap(new int[][]{{-1, 0}, {16, 0}}).getWaypoints();
    }

    @Test
    void normalEnemyLeavesNothingBehind() {
        assertTrue(new NormalEnemy(path, 1.0).onDeath().isEmpty());
    }

    @Test
    void splitterLeavesTwoMiniSlimesWhereItDied() {
        SplitterEnemy splitter = new SplitterEnemy(path, 1.0);
        splitter.update(2.0);
        List<Enemy> children = splitter.onDeath();
        assertEquals(SplitterEnemy.CHILDREN, children.size());
        for (Enemy child : children) {
            assertInstanceOf(MiniSlimeEnemy.class, child);
            assertTrue(child.getDistanceTravelled() >= splitter.getDistanceTravelled());
            assertEquals(splitter.getY(), child.getY(), 0.001);
        }
        assertEquals(splitter.getX(), children.get(0).getX(), 0.001);
    }

    @Test
    void healerHealsNearbyAllies() {
        HealerEnemy healer = new HealerEnemy(path, 1.0);
        Enemy hurt = new NormalEnemy(path, 1.0);
        hurt.takeDamage(20);
        healer.affectAllies(List.of(healer, hurt), HealerEnemy.HEAL_INTERVAL);
        int healAmount = (int) Math.ceil(NormalEnemy.BASE_HP * HealerEnemy.HEAL_PERCENT);
        assertEquals(NormalEnemy.BASE_HP - 20 + healAmount, hurt.getHp());
    }

    @Test
    void healerWaitsForItsCooldown() {
        HealerEnemy healer = new HealerEnemy(path, 1.0);
        Enemy hurt = new NormalEnemy(path, 1.0);
        hurt.takeDamage(20);
        healer.affectAllies(List.of(hurt), HealerEnemy.HEAL_INTERVAL / 2);
        assertEquals(NormalEnemy.BASE_HP - 20, hurt.getHp());
    }

    @Test
    void healerIgnoresFarAllies() {
        HealerEnemy healer = new HealerEnemy(path, 1.0);
        Enemy far = new NormalEnemy(path, 1.0);
        far.update(300 / NormalEnemy.SPEED);
        far.takeDamage(20);
        healer.affectAllies(List.of(far), HealerEnemy.HEAL_INTERVAL);
        assertEquals(NormalEnemy.BASE_HP - 20, far.getHp());
    }

    @Test
    void shieldBlocksArrows() {
        ShieldEnemy enemy = new ShieldEnemy(path, 1.0);
        enemy.takeDamage(10, DamageType.ARROW);
        assertEquals(ShieldEnemy.BASE_HP, enemy.getHp());
        assertEquals(ShieldEnemy.BASE_SHIELD, enemy.getShield());
    }

    @Test
    void explosionBreaksShieldThenHurts() {
        ShieldEnemy enemy = new ShieldEnemy(path, 1.0);
        enemy.takeDamage(30, DamageType.EXPLOSION);
        assertEquals(ShieldEnemy.BASE_SHIELD - 30, enemy.getShield());
        assertEquals(ShieldEnemy.BASE_HP, enemy.getHp());
        enemy.takeDamage(20, DamageType.EXPLOSION); // 10 to shield, 10 goes through
        assertFalse(enemy.hasShield());
        assertEquals(ShieldEnemy.BASE_HP - 10, enemy.getHp());
        enemy.takeDamage(10, DamageType.ARROW);    // arrows work once the shield is gone
        assertEquals(ShieldEnemy.BASE_HP - 20, enemy.getHp());
    }

    @Test
    void iceAlsoDamagesShield() {
        ShieldEnemy enemy = new ShieldEnemy(path, 1.0);
        enemy.takeDamage(5, DamageType.ICE);
        assertEquals(ShieldEnemy.BASE_SHIELD - 5, enemy.getShield());
    }

    @Test
    void waveArmorReducesDamage() {
        Enemy e = new NormalEnemy(path, 1.0);
        e.applyWaveModifiers(1.0, 2);
        e.takeDamage(10);
        assertEquals(NormalEnemy.BASE_HP - 8, e.getHp());
    }

    @Test
    void waveSpeedModifierChangesSpeed() {
        Enemy e = new NormalEnemy(path, 1.0);
        e.applyWaveModifiers(1.3, 0);
        assertEquals(NormalEnemy.SPEED * 1.3, e.getCurrentSpeed(), 0.001);
    }
}
