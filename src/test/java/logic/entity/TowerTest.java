package logic.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import logic.entity.enemy.Enemy;
import logic.entity.enemy.NormalEnemy;
import logic.entity.projectile.ArrowProjectile;
import logic.entity.projectile.CannonballProjectile;
import logic.entity.projectile.IceProjectile;
import logic.entity.projectile.Projectile;
import logic.entity.tower.ArrowTower;
import logic.entity.tower.CannonTower;
import logic.entity.tower.IceTower;
import logic.entity.tower.Tower;
import logic.entity.tower.TowerType;
import logic.game.GameMap;
import logic.game.Point;

/**
 * Tests targeting, cooldown, upgrades, selling and the projectile effects.
 */
class TowerTest {

    private List<Point> path;

    @BeforeEach
    void setUp() {
        path = new GameMap(new int[][]{{-1, 0}, {16, 0}}).getWaypoints();
    }

    /** Creates an enemy that has already walked the given distance. */
    private Enemy enemyAt(double walked) {
        Enemy e = new NormalEnemy(path, 1.0);
        e.update(walked / NormalEnemy.SPEED);
        return e;
    }

    @Test
    void targetsEnemyClosestToTheBase() {
        Tower tower = new ArrowTower(3, 1); // center (168, 72)
        Enemy behind = enemyAt(100);
        Enemy ahead = enemyAt(150);
        assertSame(ahead, tower.findTarget(List.of(behind, ahead)));
    }

    @Test
    void ignoresEnemiesOutOfRange() {
        Tower tower = new ArrowTower(3, 1);
        Enemy far = enemyAt(0); // x = -24, about 199 px away
        assertNull(tower.findTarget(List.of(far)));
    }

    @Test
    void ignoresDeadEnemies() {
        Tower tower = new ArrowTower(3, 1);
        Enemy dead = enemyAt(150);
        dead.takeDamage(999);
        assertNull(tower.findTarget(List.of(dead)));
    }

    @Test
    void cooldownAfterShooting() {
        Tower tower = new ArrowTower(3, 1);
        assertTrue(tower.isReady());
        tower.shoot(enemyAt(150));
        assertFalse(tower.isReady());
        tower.update(ArrowTower.BASE_INTERVAL);
        assertTrue(tower.isReady());
    }

    @Test
    void eachTowerFiresItsOwnProjectile() {
        Enemy target = enemyAt(150);
        assertInstanceOf(ArrowProjectile.class, new ArrowTower(3, 1).shoot(target));
        assertInstanceOf(CannonballProjectile.class, new CannonTower(3, 1).shoot(target));
        assertInstanceOf(IceProjectile.class, new IceTower(3, 1).shoot(target));
    }

    @Test
    void towerTypeFactoryCreatesMatchingClass() {
        assertInstanceOf(ArrowTower.class, TowerType.ARROW.create(0, 0));
        assertInstanceOf(CannonTower.class, TowerType.CANNON.create(0, 0));
        assertInstanceOf(IceTower.class, TowerType.ICE.create(0, 0));
    }

    @Test
    void upgradeImprovesStatsUntilMaxLevel() {
        Tower tower = new ArrowTower(0, 1);
        assertEquals(43, tower.getUpgradeCost());
        tower.upgrade();
        assertEquals(2, tower.getLevel());
        assertEquals(TowerType.ARROW.getCost() * 2, tower.getUpgradeCost()); // last level costs 200%
        assertEquals(ArrowTower.BASE_DAMAGE + 6, tower.getDamage());
        assertEquals(ArrowTower.BASE_RANGE + 15, tower.getRange(), 0.001);
        tower.upgrade();
        assertEquals(Tower.MAX_LEVEL, tower.getLevel());
        assertFalse(tower.canUpgrade());
        int damageAtMax = tower.getDamage();
        tower.upgrade(); // should do nothing
        assertEquals(damageAtMax, tower.getDamage());
    }

    @Test
    void sellValueIsSeventyPercentOfMoneySpent() {
        Tower tower = new ArrowTower(0, 1);
        assertEquals(35, tower.getSellValue());
        tower.upgrade(); // +43 -> 93 spent
        assertEquals(65, tower.getSellValue());
    }

    @Test
    void arrowDamagesOnlyItsTarget() {
        Enemy target = enemyAt(150);
        Enemy other = enemyAt(150);
        Projectile p = new ArrowTower(3, 1).shoot(target);
        p.onHit(List.of(target, other));
        assertEquals(NormalEnemy.BASE_HP - ArrowTower.BASE_DAMAGE, target.getHp());
        assertEquals(NormalEnemy.BASE_HP, other.getHp());
    }

    @Test
    void cannonballDamagesEveryEnemyInSplash() {
        Enemy target = enemyAt(150);
        Enemy near = enemyAt(170);   // 20 px away, inside splash
        Enemy far = enemyAt(300);    // 150 px away, outside splash
        Projectile p = new CannonTower(3, 1).shoot(target);
        p.onHit(List.of(target, near, far));
        assertEquals(NormalEnemy.BASE_HP - CannonTower.BASE_DAMAGE, target.getHp());
        assertEquals(NormalEnemy.BASE_HP - CannonTower.BASE_DAMAGE, near.getHp());
        assertEquals(NormalEnemy.BASE_HP, far.getHp());
    }

    @Test
    void cannonShattersSlowedEnemies() {
        Enemy frozen = enemyAt(150);
        Enemy normal = enemyAt(160);
        frozen.applySlow(0.5, 2.0);
        Projectile p = new CannonTower(3, 1).shoot(frozen);
        p.onHit(List.of(frozen, normal));
        int shatterDamage = (int) Math.round(CannonTower.BASE_DAMAGE * CannonballProjectile.SHATTER_MULTIPLIER);
        assertEquals(NormalEnemy.BASE_HP - shatterDamage, frozen.getHp());
        assertEquals(NormalEnemy.BASE_HP - CannonTower.BASE_DAMAGE, normal.getHp());
    }

    @Test
    void allianceBonusIncreasesProjectileDamage() {
        Tower tower = new ArrowTower(3, 1);
        tower.setAllianceCount(2);
        double multiplier = 1 + 2 * Tower.ALLIANCE_BONUS;
        int expected = (int) Math.round(ArrowTower.BASE_DAMAGE * multiplier);
        assertEquals(multiplier, tower.getDamageMultiplier(), 0.001);
        assertEquals(expected, tower.getEffectiveDamage());
        assertEquals(expected, tower.shoot(enemyAt(150)).getDamage());
    }

    @Test
    void iceSlowsTheTarget() {
        Enemy target = enemyAt(150);
        Projectile p = new IceTower(3, 1).shoot(target);
        p.onHit(List.of(target));
        assertTrue(target.isSlowed());
        assertEquals(NormalEnemy.SPEED * IceTower.BASE_SLOW, target.getCurrentSpeed(), 0.001);
    }

    @Test
    void homingProjectileReachesMovingTarget() {
        Enemy target = enemyAt(150);
        Projectile p = new ArrowTower(3, 1).shoot(target);
        for (int i = 0; i < 100 && !p.isFinished(); i++) {
            target.update(0.02);
            p.update(0.02);
        }
        assertTrue(p.hasArrived());
    }

    @Test
    void homingProjectileDisappearsWhenTargetDies() {
        Enemy target = enemyAt(150);
        Projectile p = new ArrowTower(3, 1).shoot(target);
        target.takeDamage(999);
        p.update(0.02);
        assertTrue(p.isFinished());
        assertFalse(p.hasArrived());
    }
}
