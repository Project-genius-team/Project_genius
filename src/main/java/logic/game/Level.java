package logic.game;

import java.util.ArrayList;
import java.util.List;

/**
 * The playable levels. Each level has its own map (one or more paths), colours,
 * starting money and difficulty. Harder levels have more lanes that never join,
 * so the player cannot defend everything from one spot.
 */
public enum Level {

    /** Easy: one long winding road, lots of time to shoot. */
    MEADOW("Meadow", 1, "One long winding road.\nGood for learning.",
            180, 0.22, 1.0, 1.0,
            new String[]{"#6dbb52", "#66b44c", "#d8b77a", "#c9a669"},
            List.<int[][]>of(new int[][]{{-1, 1}, {13, 1}, {13, 4}, {2, 4}, {2, 8}, {16, 8}}),
            obstacles(Obstacle.of(ObstacleType.TREE, 15, 3, 0, 6, 8, 6, 5, 9, 10, 3),
                    Obstacle.of(ObstacleType.ROCK, 15, 0, 11, 6, 0, 9))),

    /** Two entrances that join in the middle of the map. */
    FOREST("Forest", 2, "Two roads join in the\nmiddle of the forest.",
            160, 0.30, 1.0, 0.97,
            new String[]{"#3f8236", "#3a7a31", "#a5804f", "#957245"},
            List.of(
                    new int[][]{{-1, 1}, {5, 1}, {5, 5}, {9, 5}, {9, 2}, {13, 2}, {13, 7}, {16, 7}},
                    new int[][]{{-1, 8}, {5, 8}, {5, 5}, {9, 5}, {9, 2}, {13, 2}, {13, 7}, {16, 7}}),
            obstacles(Obstacle.of(ObstacleType.TREE, 4, 4, 8, 7, 11, 4, 1, 4, 15, 4, 11, 0, 2, 6, 7, 0),
                    Obstacle.of(ObstacleType.ROCK, 10, 7, 14, 9))),

    /** The road splits in two, and a third road comes from the top. */
    VOLCANO("Volcano", 3, "The road splits and a third\nroad comes from the top.",
            155, 0.39, 1.0, 0.94,
            new String[]{"#5b3a32", "#54352e", "#c8662e", "#b5561f"},
            List.of(
                    new int[][]{{-1, 4}, {2, 4}, {2, 1}, {9, 1}, {9, 5}, {12, 5}, {12, 2}, {14, 2}, {14, 7}, {16, 7}},
                    new int[][]{{-1, 4}, {2, 4}, {2, 8}, {9, 8}, {9, 5}, {12, 5}, {12, 2}, {14, 2}, {14, 7}, {16, 7}},
                    new int[][]{{6, -1}, {6, 1}, {9, 1}, {9, 5}, {12, 5}, {12, 2}, {14, 2}, {14, 7}, {16, 7}}),
            obstacles(Obstacle.of(ObstacleType.LAVA, 5, 4, 6, 4, 5, 5, 6, 5, 13, 4, 13, 5, 4, 2, 7, 7),
                    Obstacle.of(ObstacleType.ROCK, 3, 6, 8, 3, 10, 7, 11, 3, 0, 1, 15, 9))),

    /** A snake-shaped road; a second road joins halfway, so the end gets crowded. */
    SNOWFIELD("Snowfield", 4, "A snake road. Enemies from the\ntop skip the first half!",
            175, 0.38, 1.0, 0.98,
            new String[]{"#e3edf3", "#d8e4ec", "#8fa6bd", "#7d94ab"},
            List.of(
                    new int[][]{{-1, 2}, {3, 2}, {3, 7}, {7, 7}, {7, 2}, {11, 2}, {11, 7}, {16, 7}},
                    new int[][]{{9, -1}, {9, 2}, {11, 2}, {11, 7}, {16, 7}}),
            obstacles(Obstacle.of(ObstacleType.ICE, 5, 4, 5, 5, 9, 4, 9, 5, 5, 3, 9, 6,
                            4, 3, 6, 6, 8, 3, 10, 6, 4, 6, 10, 3),
                    Obstacle.of(ObstacleType.PINE, 1, 4, 13, 4, 14, 2, 5, 8, 8, 0, 12, 9, 1, 0, 10, 0,
                            2, 3, 12, 3, 12, 6, 13, 8, 6, 8, 10, 1, 8, 1, 2, 6))),

    /** Final level: three short roads meet close to the castle. Almost impossible. */
    ABYSS("Abyss", 5, "Three short roads, very strong\nenemies. Almost impossible!",
            230, 0.35, 1.0, 1.0,
            new String[]{"#2c2140", "#271d3a", "#7d3c98", "#6c3483"},
            List.of(
                    new int[][]{{-1, 1}, {5, 1}, {5, 4}, {10, 4}, {10, 6}, {16, 6}},
                    new int[][]{{-1, 8}, {5, 8}, {5, 4}, {10, 4}, {10, 6}, {16, 6}},
                    new int[][]{{8, -1}, {8, 4}, {10, 4}, {10, 6}, {16, 6}}),
            obstacles(Obstacle.of(ObstacleType.CRYSTAL, 6, 3, 7, 5, 9, 5, 4, 3, 4, 5, 9, 2, 11, 5, 6, 6, 12, 7, 3, 7, 7, 2, 11, 3),
                    Obstacle.of(ObstacleType.VOID, 4, 6, 6, 5, 12, 5)));

    /** Radius in tiles around the castle gate where towers cannot be built. */
    public static final double CASTLE_ZONE_RADIUS = 3.5;

    /** Highest number of stars a level can have. */
    public static final int MAX_STARS = 5;

    private final String displayName;
    private final int stars;
    private final String description;
    private final int startMoney;
    private final double hpGrowth;
    private final double enemyScale;
    private final double rewardScale;
    private final String[] colors;
    private final List<int[][]> pathTiles;
    private final List<Obstacle> obstacles;

    Level(String displayName, int stars, String description, int startMoney, double hpGrowth,
          double enemyScale, double rewardScale, String[] colors, List<int[][]> pathTiles,
          List<Obstacle> obstacles) {
        this.displayName = displayName;
        this.stars = stars;
        this.description = description;
        this.startMoney = startMoney;
        this.hpGrowth = hpGrowth;
        this.enemyScale = enemyScale;
        this.rewardScale = rewardScale;
        this.colors = colors;
        this.pathTiles = pathTiles;
        this.obstacles = obstacles;
    }

    /** @return a new map for this level */
    public GameMap createMap() {
        return new GameMap(pathTiles, obstacles, CASTLE_ZONE_RADIUS);
    }

    /** Joins several obstacle lists into one. */
    @SafeVarargs
    private static List<Obstacle> obstacles(List<Obstacle>... groups) {
        List<Obstacle> all = new ArrayList<>();
        for (List<Obstacle> group : groups) {
            all.addAll(group);
        }
        return all;
    }

    /** @return the tiles where towers cannot be built */
    public List<Obstacle> getObstacles() {
        return obstacles;
    }

    /** @return the paths as tile coordinates */
    public List<int[][]> getPathTiles() {
        return pathTiles;
    }

    /** @return the level number shown to the player, starting at 1 */
    public int getNumber() {
        return ordinal() + 1;
    }

    /** @return the next level, or {@code null} after the last one */
    public Level next() {
        Level[] all = values();
        return ordinal() + 1 < all.length ? all[ordinal() + 1] : null;
    }

    public String getDisplayName() {
        return displayName;
    }

    /** @return difficulty from 1 (easy) to {@value #MAX_STARS} (almost impossible) */
    public int getStars() {
        return stars;
    }

    public String getDescription() {
        return description;
    }

    public int getStartMoney() {
        return startMoney;
    }

    /** @return how much stronger enemies get each wave (0.3 means +30% hit points per wave) */
    public double getHpGrowth() {
        return hpGrowth;
    }

    /** @return multiplier for the number of common enemies in each wave */
    public double getEnemyScale() {
        return enemyScale;
    }

    /** @return multiplier for the money enemies drop (1.0 = normal) */
    public double getRewardScale() {
        return rewardScale;
    }

    /** @return main grass colour */
    public String getGrassColor() {
        return colors[0];
    }

    /** @return second grass colour for the checker pattern */
    public String getGrassColor2() {
        return colors[1];
    }

    /** @return road colour */
    public String getPathColor() {
        return colors[2];
    }

    /** @return colour of the small stones on the road */
    public String getPathDetailColor() {
        return colors[3];
    }
}
