package logic.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import logic.entity.enemy.Enemy;
import logic.entity.enemy.NormalEnemy;
import logic.entity.projectile.Projectile;
import logic.entity.tower.ArrowTower;
import logic.entity.tower.CannonTower;
import logic.entity.tower.TowerType;
import logic.interfaces.GameEventListener;

/**
 * Tests that the game logic announces the right visual effects.
 */
class VisualEffectTest {

    private final List<VisualEffect> seen = new ArrayList<>();

    private GameLogic straightGame(int money, int lives) {
        GameLogic logic = new GameLogic(new GameMap(new int[][]{{-1, 0}, {16, 0}}), new WaveManager(), money, lives);
        logic.addListener(new GameEventListener() {
            @Override
            public void onGameEvent(GameEvent event) {
                // not needed here
            }

            @Override
            public void onVisualEffect(VisualEffect effect) {
                seen.add(effect);
            }
        });
        return logic;
    }

    private long count(VisualEffect.Type type) {
        return seen.stream().filter(e -> e.type() == type).count();
    }

    @Test
    void deadEnemyShowsItsReward() {
        GameLogic logic = straightGame(0, 10);
        NormalEnemy enemy = new NormalEnemy(logic.getMap().getWaypoints(), 1.0);
        logic.addEnemy(enemy);
        enemy.takeDamage(999);
        logic.update(0.001);
        assertEquals(1, count(VisualEffect.Type.ENEMY_DIED));
        assertEquals(NormalEnemy.REWARD, seen.get(0).value());
        assertEquals(enemy.getColor(), seen.get(0).color());
    }

    @Test
    void enemyReachingCastleShakesScreen() {
        GameLogic logic = straightGame(0, 10);
        logic.addEnemy(new NormalEnemy(logic.getMap().getWaypoints(), 1.0));
        for (int i = 0; i < 1000; i++) {
            logic.update(0.02);
        }
        assertEquals(1, count(VisualEffect.Type.BASE_DAMAGED));
    }

    @Test
    void buildingAndUpgradingShowDust() {
        GameLogic logic = straightGame(1000, 10);
        logic.upgradeTower(logic.placeTower(TowerType.ARROW, 0, 1));
        assertEquals(2, count(VisualEffect.Type.TOWER_BUILT));
    }

    @Test
    void cannonballShowsExplosionAsBigAsItsSplash() {
        List<Point> path = new GameMap(new int[][]{{-1, 0}, {16, 0}}).getWaypoints();
        Enemy target = new NormalEnemy(path, 1.0);
        target.update(2.0);
        Projectile p = new CannonTower(3, 1).shoot(target);
        p.onHit(List.of(target));
        VisualEffect effect = p.getHitEffect();
        assertEquals(VisualEffect.Type.EXPLOSION, effect.type());
        assertEquals(CannonTower.BASE_SPLASH, effect.size(), 0.001);
    }

    @Test
    void cannonballOnFrozenEnemyShowsShatter() {
        List<Point> path = new GameMap(new int[][]{{-1, 0}, {16, 0}}).getWaypoints();
        Enemy target = new NormalEnemy(path, 1.0);
        target.update(2.0);
        target.applySlow(0.5, 2.0);
        Projectile p = new CannonTower(3, 1).shoot(target);
        p.onHit(List.of(target));
        assertEquals(VisualEffect.Type.SHATTER, p.getHitEffect().type());
    }

    @Test
    void arrowsHaveNoHitEffect() {
        List<Point> path = new GameMap(new int[][]{{-1, 0}, {16, 0}}).getWaypoints();
        Enemy target = new NormalEnemy(path, 1.0);
        target.update(2.0);
        assertNull(new ArrowTower(3, 1).shoot(target).getHitEffect());
    }

    @Test
    void everyEnemyTypeHasItsOwnColor() {
        List<Point> path = new GameMap(new int[][]{{-1, 0}, {16, 0}}).getWaypoints();
        for (logic.entity.enemy.EnemyType type : logic.entity.enemy.EnemyType.values()) {
            assertTrue(type.create(path, 1).getColor().startsWith("#"));
        }
    }
}
