package logic.game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The battlefield: a grid of tiles with one or more paths that enemies walk along.
 * Towers can be built on any tile that is not part of a path.
 */
public class GameMap {

    public static final int TILE_SIZE = 48;
    public static final int COLS = 16;
    public static final int ROWS = 10;
    public static final int WIDTH = COLS * TILE_SIZE;
    public static final int HEIGHT = ROWS * TILE_SIZE;

    private final boolean[][] pathTiles = new boolean[ROWS][COLS];
    private final ObstacleType[][] obstacleTiles = new ObstacleType[ROWS][COLS];
    private final List<Obstacle> obstacles;
    private final boolean[][] castleZone = new boolean[ROWS][COLS];
    private final List<List<Point>> paths;

    /** Creates the map of the default level. */
    public GameMap() {
        this(Level.FOREST.getPathTiles());
    }

    /**
     * Creates a map with a single path.
     *
     * @param pathTilesCoords array of {col, row}
     */
    public GameMap(int[][] pathTilesCoords) {
        this(Collections.singletonList(pathTilesCoords));
    }

    /**
     * Creates a map with several paths. Consecutive points of a path must be on
     * the same row or the same column. Paths may share tiles (where they join).
     *
     * @param allPaths every path as an array of {col, row}
     */
    public GameMap(List<int[][]> allPaths) {
        this(allPaths, Collections.emptyList());
    }

    /**
     * Creates a map with several paths and some obstacles.
     *
     * @param allPaths  every path as an array of {col, row}
     * @param obstacles tiles where towers cannot be built; must not be on a path
     */
    public GameMap(List<int[][]> allPaths, List<Obstacle> obstacles) {
        this(allPaths, obstacles, 0);
    }

    /**
     * Creates a map with paths, obstacles and a no-build zone around the castle.
     *
     * @param allPaths         every path as an array of {col, row}
     * @param obstacles        tiles where towers cannot be built; must not be on a path
     * @param castleZoneRadius radius in tiles around each castle gate where towers
     *                         cannot be built (0 for none)
     */
    public GameMap(List<int[][]> allPaths, List<Obstacle> obstacles, double castleZoneRadius) {
        if (allPaths.isEmpty()) {
            throw new IllegalArgumentException("A map needs at least one path");
        }
        List<List<Point>> built = new ArrayList<>();
        for (int[][] coords : allPaths) {
            built.add(buildPath(coords));
        }
        this.paths = Collections.unmodifiableList(built);

        for (Obstacle o : obstacles) {
            if (!isInside(o.col(), o.row())) {
                throw new IllegalArgumentException("Obstacle outside the map: " + o);
            }
            if (pathTiles[o.row()][o.col()]) {
                throw new IllegalArgumentException("Obstacle on the road: " + o);
            }
            obstacleTiles[o.row()][o.col()] = o.type();
        }
        this.obstacles = List.copyOf(obstacles);
        markCastleZone(allPaths, castleZoneRadius);
    }

    /**
     * Marks the courtyard in front of every castle gate. Without it the player
     * could defend every road from one spot next to the castle.
     */
    private void markCastleZone(List<int[][]> allPaths, double radius) {
        if (radius <= 0) {
            return;
        }
        for (int[][] coords : allPaths) {
            int[] end = coords[coords.length - 1];
            double gateCol = Math.min(end[0], COLS - 1);
            double gateRow = end[1];
            for (int r = 0; r < ROWS; r++) {
                for (int c = 0; c < COLS; c++) {
                    if (!pathTiles[r][c] && obstacleTiles[r][c] == null
                            && Math.hypot(c - gateCol, r - gateRow) <= radius) {
                        castleZone[r][c] = true;
                    }
                }
            }
        }
    }

    /**
     * @param col tile column
     * @param row tile row
     * @return {@code true} if the tile is part of the castle courtyard (no building)
     */
    public boolean isCastleZone(int col, int row) {
        return isInside(col, row) && castleZone[row][col];
    }

    private List<Point> buildPath(int[][] coords) {
        if (coords.length < 2) {
            throw new IllegalArgumentException("A path needs at least two points");
        }
        List<Point> points = new ArrayList<>();
        for (int i = 0; i < coords.length; i++) {
            points.add(tileCenter(coords[i][0], coords[i][1]));
            if (i > 0) {
                markSegment(coords[i - 1][0], coords[i - 1][1], coords[i][0], coords[i][1]);
            }
        }
        return Collections.unmodifiableList(points);
    }

    /** Marks every tile between two points as path. */
    private void markSegment(int c1, int r1, int c2, int r2) {
        if (c1 != c2 && r1 != r2) {
            throw new IllegalArgumentException("Path segments must be straight lines");
        }
        int dc = Integer.signum(c2 - c1);
        int dr = Integer.signum(r2 - r1);
        int c = c1;
        int r = r1;
        while (true) {
            if (isInside(c, r)) {
                pathTiles[r][c] = true;
            }
            if (c == c2 && r == r2) {
                break;
            }
            c += dc;
            r += dr;
        }
    }

    /**
     * @param col tile column
     * @param row tile row
     * @return pixel position of the tile's center
     */
    public static Point tileCenter(int col, int row) {
        return new Point(col * TILE_SIZE + TILE_SIZE / 2.0, row * TILE_SIZE + TILE_SIZE / 2.0);
    }

    /**
     * @param col tile column
     * @param row tile row
     * @return {@code true} if the tile is inside the map
     */
    public boolean isInside(int col, int row) {
        return col >= 0 && col < COLS && row >= 0 && row < ROWS;
    }

    /**
     * @param col tile column
     * @param row tile row
     * @return {@code true} if the tile is part of any enemy path
     */
    public boolean isPath(int col, int row) {
        return isInside(col, row) && pathTiles[row][col];
    }

    /**
     * @param col tile column
     * @param row tile row
     * @return the obstacle on that tile, or {@code null}
     */
    public ObstacleType getObstacle(int col, int row) {
        return isInside(col, row) ? obstacleTiles[row][col] : null;
    }

    /**
     * @param col tile column
     * @param row tile row
     * @return {@code true} if an obstacle stands on the tile
     */
    public boolean hasObstacle(int col, int row) {
        return getObstacle(col, row) != null;
    }

    /** @return every obstacle; the list cannot be modified */
    public List<Obstacle> getObstacles() {
        return obstacles;
    }

    /** @return every path in pixels; the lists cannot be modified */
    public List<List<Point>> getPaths() {
        return paths;
    }

    /** @return the first path, in pixels */
    public List<Point> getWaypoints() {
        return paths.get(0);
    }
}
