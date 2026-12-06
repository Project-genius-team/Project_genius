package logic.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import logic.entity.tower.TowerType;

/**
 * Tests the levels, their maps and how enemies are spread over several paths.
 */
class LevelTest {

    @Test
    void everyLevelHasAValidMap() {
        for (Level level : Level.values()) {
            GameMap map = level.createMap(); // throws if a path is not made of straight lines
            assertEquals(level.getPathTiles().size(), map.getPaths().size());
            for (List<Point> path : map.getPaths()) {
                Point start = path.get(0);
                Point end = path.get(path.size() - 1);
                assertTrue(isOutside(start), level + " path must start outside the map");
                assertTrue(end.x() > GameMap.WIDTH, level + " path must end at the castle on the right");
            }
        }
    }

    private boolean isOutside(Point p) {
        return p.x() < 0 || p.y() < 0 || p.x() > GameMap.WIDTH || p.y() > GameMap.HEIGHT;
    }

    @Test
    void allPathsOfALevelEndAtTheSameCastle() {
        for (Level level : Level.values()) {
            Set<Point> ends = new HashSet<>();
            for (List<Point> path : level.createMap().getPaths()) {
                ends.add(path.get(path.size() - 1));
            }
            assertEquals(1, ends.size(), level + " has more than one castle");
        }
    }

    @Test
    void starsGoUpOneByOne() {
        Level[] all = Level.values();
        for (int i = 0; i < all.length; i++) {
            assertEquals(i + 1, all[i].getStars());
        }
        assertEquals(Level.MAX_STARS, all[all.length - 1].getStars());
    }

    @Test
    void everyLevelCanBeStarted() {
        // the player must always be able to build at least two towers at the start
        for (Level level : Level.values()) {
            assertTrue(level.getStartMoney() >= 2 * TowerType.ARROW.getCost(), level + " starts too poor");
            assertTrue(level.getHpGrowth() > 0);
            assertTrue(level.getEnemyScale() > 0);
        }
    }

    @Test
    void levelsAreNumberedAndLinked() {
        assertEquals(1, Level.MEADOW.getNumber());
        assertSame(Level.FOREST, Level.MEADOW.next());
        assertSame(Level.VOLCANO, Level.FOREST.next());
        assertSame(Level.SNOWFIELD, Level.VOLCANO.next());
        assertSame(Level.ABYSS, Level.SNOWFIELD.next());
        assertNull(Level.ABYSS.next());
        assertEquals(5, Level.values().length);
    }

    @Test
    void newGameUsesLevelMoney() {
        GameLogic logic = new GameLogic(Level.MEADOW);
        assertEquals(Level.MEADOW.getStartMoney(), logic.getMoney());
        assertSame(Level.MEADOW, logic.getLevel());
    }

    @Test
    void cannotBuildOnAnyPathOfTheMap() {
        GameLogic logic = new GameLogic(Level.FOREST);
        assertFalse(logic.canPlaceTower(0, 1)); // top road
        assertFalse(logic.canPlaceTower(0, 8)); // bottom road
        assertTrue(logic.canPlaceTower(0, 4));  // grass between them
    }

    @Test
    void everyLevelHasObstacles() {
        for (Level level : Level.values()) {
            assertTrue(level.createMap().getObstacles().size() > 0, level + " has no obstacles");
        }
    }

    @Test
    void cannotBuildOnAnObstacle() {
        GameLogic logic = new GameLogic(Level.FOREST);
        assertEquals(ObstacleType.TREE, logic.getMap().getObstacle(4, 4));
        assertFalse(logic.canPlaceTower(4, 4));
        assertNull(logic.placeTower(TowerType.ARROW, 4, 4));
        assertEquals(Level.FOREST.getStartMoney(), logic.getMoney());
    }

    @Test
    void cannotBuildNextToTheCastle() {
        for (Level level : Level.values()) {
            GameLogic logic = new GameLogic(level);
            int[][] firstPath = level.getPathTiles().get(0);
            int gateRow = firstPath[firstPath.length - 1][1];
            boolean foundZone = false;
            for (int r = 0; r < GameMap.ROWS; r++) {
                for (int c = 12; c < GameMap.COLS; c++) {
                    if (logic.getMap().isCastleZone(c, r)) {
                        foundZone = true;
                        assertFalse(logic.canPlaceTower(c, r));
                        assertTrue(Math.hypot(c - 15, r - gateRow) <= Level.CASTLE_ZONE_RADIUS);
                    }
                }
            }
            assertTrue(foundZone, level + " has no castle zone");
        }
    }

    @Test
    void customMapsHaveNoCastleZone() {
        GameMap map = new GameMap(new int[][]{{-1, 0}, {16, 0}});
        assertFalse(map.isCastleZone(15, 1));
    }

    @Test
    void obstacleOnTheRoadIsRejected() {
        List<int[][]> road = List.<int[][]>of(new int[][]{{-1, 0}, {16, 0}});
        assertThrows(IllegalArgumentException.class,
                () -> new GameMap(road, Obstacle.of(ObstacleType.ROCK, 3, 0)));
    }

    @Test
    void obstacleHelperReadsPairs() {
        List<Obstacle> list = Obstacle.of(ObstacleType.LAVA, 1, 2, 3, 4);
        assertEquals(2, list.size());
        assertEquals(new Obstacle(3, 4, ObstacleType.LAVA), list.get(1));
    }

    @Test
    void enemiesTakeTurnsBetweenPaths() {
        GameLogic logic = new GameLogic(Level.FOREST);
        logic.startNextWave();
        // first enemy spawns at once, the second after one spawn interval
        logic.update(0.01);
        logic.update(WaveManager.SPAWN_INTERVAL);
        assertEquals(2, logic.getEnemies().size());
        double y1 = logic.getEnemies().get(0).getY();
        double y2 = logic.getEnemies().get(1).getY();
        assertNotEquals(y1, y2, 0.001); // one came from the top road, one from the bottom
    }
}
