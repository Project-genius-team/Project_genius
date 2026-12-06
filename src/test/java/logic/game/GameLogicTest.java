package logic.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import logic.entity.enemy.NormalEnemy;
import logic.entity.enemy.SplitterEnemy;
import logic.entity.enemy.TankEnemy;
import logic.entity.tower.ArrowTower;
import logic.entity.tower.Tower;
import logic.entity.tower.TowerType;

/**
 * Tests the game rules: money, building, selling, lives, rewards and game over.
 */
class GameLogicTest {

    /** A small game with a straight path on row 0. */
    private GameLogic straightGame(int money, int lives) {
        return new GameLogic(new GameMap(new int[][]{{-1, 0}, {16, 0}}), new WaveManager(), money, lives);
    }

    private void run(GameLogic logic, double seconds) {
        for (double t = 0; t < seconds; t += 0.02) {
            logic.update(0.02);
        }
    }

    @Test
    void newGameHasStartingMoneyAndLives() {
        GameLogic logic = new GameLogic();
        assertEquals(Level.FOREST.getStartMoney(), logic.getMoney());
        assertEquals(GameLogic.START_LIVES, logic.getLives());
        assertEquals(GameStatus.PLAYING, logic.getStatus());
    }

    @Test
    void cannotBuildOnPath() {
        GameLogic logic = new GameLogic();
        assertTrue(logic.getMap().isPath(0, 1));
        assertNull(logic.placeTower(TowerType.ARROW, 0, 1));
        assertEquals(Level.FOREST.getStartMoney(), logic.getMoney());
    }

    @Test
    void cannotBuildOutsideMap() {
        GameLogic logic = new GameLogic();
        assertNull(logic.placeTower(TowerType.ARROW, -1, 0));
        assertNull(logic.placeTower(TowerType.ARROW, GameMap.COLS, 0));
    }

    @Test
    void buildingCostsMoney() {
        GameLogic logic = new GameLogic();
        Tower t = logic.placeTower(TowerType.ARROW, 0, 0);
        assertNotNull(t);
        assertEquals(Level.FOREST.getStartMoney() - TowerType.ARROW.getCost(), logic.getMoney());
        assertEquals(1, logic.getTowers().size());
    }

    @Test
    void cannotBuildTwiceOnSameTile() {
        GameLogic logic = new GameLogic();
        logic.placeTower(TowerType.ARROW, 0, 0);
        assertNull(logic.placeTower(TowerType.ARROW, 0, 0));
        assertEquals(1, logic.getTowers().size());
    }

    @Test
    void cannotBuildWithoutEnoughMoney() {
        GameLogic logic = straightGame(40, 20);
        assertNull(logic.placeTower(TowerType.ARROW, 0, 1));
        assertEquals(40, logic.getMoney());
    }

    @Test
    void sellingGivesMoneyBackAndFreesTile() {
        GameLogic logic = new GameLogic();
        Tower t = logic.placeTower(TowerType.ARROW, 0, 0);
        int received = logic.sellTower(t);
        assertEquals(35, received);
        assertEquals(Level.FOREST.getStartMoney() - 50 + 35, logic.getMoney());
        assertTrue(logic.canPlaceTower(0, 0));
    }

    @Test
    void upgradeCostsMoney() {
        GameLogic logic = new GameLogic();
        Tower t = logic.placeTower(TowerType.ARROW, 0, 0);
        int cost = t.getUpgradeCost();
        assertTrue(logic.upgradeTower(t));
        assertEquals(Level.FOREST.getStartMoney() - 50 - cost, logic.getMoney());
        assertEquals(2, t.getLevel());
    }

    @Test
    void cannotUpgradeWithoutMoney() {
        GameLogic logic = straightGame(50, 20);
        Tower t = logic.placeTower(TowerType.ARROW, 0, 1);
        assertFalse(logic.upgradeTower(t));
        assertEquals(1, t.getLevel());
    }

    @Test
    void enemyReachingBaseCostsLives() {
        GameLogic logic = straightGame(0, 20);
        logic.addEnemy(new NormalEnemy(logic.getMap().getWaypoints(), 1.0));
        run(logic, 20);
        assertEquals(19, logic.getLives());
        assertTrue(logic.getEnemies().isEmpty());
    }

    @Test
    void gameOverWhenNoLivesLeft() {
        GameLogic logic = straightGame(100, 1);
        logic.addEnemy(new NormalEnemy(logic.getMap().getWaypoints(), 1.0));
        run(logic, 20);
        assertEquals(0, logic.getLives());
        assertEquals(GameStatus.GAME_OVER, logic.getStatus());
        assertNull(logic.placeTower(TowerType.ARROW, 0, 1));
    }

    @Test
    void towerKillsEnemyAndPlayerGetsReward() {
        GameLogic logic = straightGame(50, 20);
        logic.placeTower(TowerType.ARROW, 3, 1);
        logic.addEnemy(new NormalEnemy(logic.getMap().getWaypoints(), 1.0));
        run(logic, 20);
        assertTrue(logic.getEnemies().isEmpty());
        assertEquals(20, logic.getLives());
        assertEquals(NormalEnemy.REWARD, logic.getMoney());
    }

    @Test
    void listenersReceiveEvents() {
        GameLogic logic = new GameLogic();
        List<GameEvent> received = new ArrayList<>();
        logic.addListener(received::add);
        logic.placeTower(TowerType.ARROW, 0, 0);
        logic.startNextWave();
        assertEquals(List.of(GameEvent.TOWER_PLACED, GameEvent.WAVE_START), received);
    }

    @Test
    void cannotStartWaveWhileOneIsRunning() {
        GameLogic logic = new GameLogic();
        assertTrue(logic.startNextWave());
        assertFalse(logic.startNextWave());
        assertEquals(1, logic.getWaveManager().getCurrentWave());
    }

    @Test
    void clearingWaveGivesBonus() {
        GameLogic logic = straightGame(1000, 20);
        for (int c = 0; c < 8; c++) {
            logic.placeTower(TowerType.ARROW, c, 1);
        }
        int moneyBefore = logic.getMoney();
        logic.startNextWave();
        run(logic, 30);
        assertFalse(logic.getWaveManager().isWaveActive());
        int kills = WaveManager.buildWave(1).size();
        assertEquals(moneyBefore + kills * NormalEnemy.REWARD + GameLogic.getWaveBonus(1), logic.getMoney());
        assertEquals(20, logic.getLives());
    }

    @Test
    void sameTypeNeighboursGiveNoAlliance() {
        GameLogic logic = new GameLogic();
        Tower a = logic.placeTower(TowerType.ARROW, 0, 0);
        Tower b = logic.placeTower(TowerType.ARROW, 1, 0);
        assertEquals(0, a.getAllianceCount());
        assertEquals(0, b.getAllianceCount());
    }

    @Test
    void differentNeighbourTypesFormAlliance() {
        GameLogic logic = straightGame(1000, 20);
        Tower arrow = logic.placeTower(TowerType.ARROW, 5, 2);
        Tower cannon = logic.placeTower(TowerType.CANNON, 6, 2);
        Tower ice = logic.placeTower(TowerType.ICE, 5, 3);   // diagonal to the cannon also counts
        Tower farArrow = logic.placeTower(TowerType.ARROW, 10, 5);
        assertEquals(2, arrow.getAllianceCount());
        assertEquals(2, cannon.getAllianceCount());
        assertEquals(2, ice.getAllianceCount());
        assertEquals(0, farArrow.getAllianceCount());
    }

    @Test
    void sellingBreaksAlliance() {
        GameLogic logic = straightGame(1000, 20);
        Tower arrow = logic.placeTower(TowerType.ARROW, 5, 2);
        Tower cannon = logic.placeTower(TowerType.CANNON, 6, 2);
        assertEquals(1, arrow.getAllianceCount());
        logic.sellTower(cannon);
        assertEquals(0, arrow.getAllianceCount());
    }

    @Test
    void firstWaveIsAlwaysCalm() {
        GameLogic logic = new GameLogic();
        logic.startNextWave();
        assertEquals(WaveEvent.CALM, logic.getCurrentEvent());
    }

    @Test
    void lastWaveIsAlwaysTheBossWave() {
        GameLogic logic = new GameLogic();
        for (int wave = 1; wave <= WaveManager.TOTAL_WAVES; wave++) {
            assertTrue(logic.startNextWave());
            if (wave < WaveManager.TOTAL_WAVES) {
                assertNotEquals(WaveEvent.BOSS_WAVE, logic.getCurrentEvent());
                logic.getWaveManager().endWave();
            }
        }
        assertEquals(WaveEvent.BOSS_WAVE, logic.getCurrentEvent());
    }

    @Test
    void goldRushDoublesReward() {
        GameLogic logic = straightGame(0, 20);
        logic.forceNextEvent(WaveEvent.GOLD_RUSH);
        logic.startNextWave();
        NormalEnemy enemy = new NormalEnemy(logic.getMap().getWaypoints(), 1.0);
        logic.addEnemy(enemy);
        enemy.takeDamage(999);
        logic.update(0.001);
        assertEquals(NormalEnemy.REWARD * 2, logic.getMoney());
    }

    @Test
    void fogReducesTowerRange() {
        GameLogic logic = straightGame(100, 20);
        Tower tower = logic.placeTower(TowerType.ARROW, 0, 1);
        logic.forceNextEvent(WaveEvent.FOG);
        logic.startNextWave();
        logic.update(0.001);
        assertEquals(ArrowTower.BASE_RANGE * WaveEvent.FOG.getTowerRangeModifier(), tower.getRange(), 0.001);
    }

    @Test
    void rushMakesNewEnemiesFaster() {
        GameLogic logic = straightGame(0, 20);
        logic.forceNextEvent(WaveEvent.RUSH);
        logic.startNextWave();
        NormalEnemy enemy = new NormalEnemy(logic.getMap().getWaypoints(), 1.0);
        logic.addEnemy(enemy);
        assertEquals(NormalEnemy.SPEED * 1.3, enemy.getCurrentSpeed(), 0.001);
    }

    @Test
    void eventEndsWithTheWave() {
        GameLogic logic = straightGame(1000, 20);
        for (int c = 0; c < 8; c++) {
            logic.placeTower(TowerType.ARROW, c, 1);
        }
        logic.forceNextEvent(WaveEvent.GOLD_RUSH);
        logic.startNextWave();
        run(logic, 30);
        assertFalse(logic.getWaveManager().isWaveActive());
        assertEquals(WaveEvent.CALM, logic.getCurrentEvent());
    }

    @Test
    void deadSplitterAddsMiniSlimesToMap() {
        GameLogic logic = straightGame(0, 20);
        SplitterEnemy splitter = new SplitterEnemy(logic.getMap().getWaypoints(), 1.0);
        logic.addEnemy(splitter);
        splitter.takeDamage(999);
        logic.update(0.001);
        assertEquals(SplitterEnemy.CHILDREN, logic.getEnemies().size());
        assertEquals(SplitterEnemy.REWARD, logic.getMoney());
    }

    @Test
    void rewardsShrinkInLaterWaves() {
        assertEquals(1.0, GameLogic.getWaveRewardFactor(1), 0.001);
        assertEquals(0.85, GameLogic.getWaveRewardFactor(6), 0.001);
        assertEquals(0.75, GameLogic.getWaveRewardFactor(10), 0.001);
    }

    @Test
    void harderLevelsGiveLessMoneyPerKill() {
        GameLogic easy = new GameLogic(Level.MEADOW);
        GameLogic hard = new GameLogic(Level.VOLCANO);
        TankEnemy tank = new TankEnemy(easy.getMap().getWaypoints(), 1.0);
        assertTrue(hard.calculateReward(tank) < easy.calculateReward(tank));
    }

    @Test
    void enemyListCannotBeModifiedFromOutside() {
        GameLogic logic = new GameLogic();
        try {
            logic.getEnemies().add(null);
        } catch (UnsupportedOperationException expected) {
            return;
        }
        throw new AssertionError("list should be read-only");
    }
}
