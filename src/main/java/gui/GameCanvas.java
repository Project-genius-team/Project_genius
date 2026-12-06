package gui;

import java.util.Random;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import logic.entity.Entity;
import logic.entity.tower.Tower;
import logic.entity.tower.TowerType;
import logic.game.GameLogic;
import logic.game.GameMap;
import logic.game.Level;
import logic.game.Obstacle;
import logic.game.Point;
import logic.game.WaveEvent;

/**
 * Draws the battlefield. Every entity draws itself through
 * {@link logic.interfaces.Renderable#render(GraphicsContext)}, so this class does
 * not need to know which subclass each object is.
 */
public class GameCanvas extends Canvas {

    private static final int TILE = GameMap.TILE_SIZE;

    /** Random decorations, created once so they do not move between frames. */
    private final double[][] decorations;

    /** Creates a canvas the size of the map. */
    public GameCanvas() {
        super(GameMap.WIDTH, GameMap.HEIGHT);
        Random random = new Random(7);
        decorations = new double[40][3];
        for (double[] d : decorations) {
            d[0] = random.nextInt(GameMap.COLS);
            d[1] = random.nextInt(GameMap.ROWS);
            d[2] = random.nextInt(3);
        }
    }

    /**
     * Draws one complete frame.
     *
     * @param logic game state
     * @param view  selection and hover state of the game screen
     */
    public void draw(GameLogic logic, GamePane view) {
        GraphicsContext gc = getGraphicsContext2D();
        GameMap map = logic.getMap();

        // screen shake: move the whole battlefield a little when the castle is hit
        gc.setFill(Color.BLACK);
        gc.fillRect(0, 0, getWidth(), getHeight());
        gc.save();
        gc.translate(view.nextShakeOffset(), view.nextShakeOffset());

        Level theme = logic.getLevel() != null ? logic.getLevel() : Level.FOREST;
        drawGround(gc, map, theme);
        drawCastleZone(gc, map);
        drawObstacles(gc, map);
        drawCaveAndCastle(gc, map);

        Tower selected = view.getSelectedTower();
        if (selected != null) {
            drawRange(gc, selected.getX(), selected.getY(), selected.getRange(), Color.web("#ffffff", 0.15));
        }

        drawAllianceLinks(gc, logic);

        // Polymorphism: render() runs the correct version for each class.
        for (Entity t : logic.getTowers()) {
            t.render(gc);
        }
        if (selected != null) {
            gc.setStroke(Color.WHITE);
            gc.setLineWidth(2);
            gc.strokeRect(selected.getCol() * TILE + 1, selected.getRow() * TILE + 1, TILE - 2, TILE - 2);
        }
        for (Entity e : logic.getEnemies()) {
            e.render(gc);
        }
        for (Entity p : logic.getProjectiles()) {
            p.render(gc);
        }
        view.getEffects().render(gc);
        gc.restore();

        // red flash on the screen edge while shaking
        double flash = view.getShakeAmount();
        if (flash > 0) {
            gc.setStroke(Color.web("#ff0000", 0.6 * flash));
            gc.setLineWidth(14);
            gc.strokeRect(0, 0, getWidth(), getHeight());
        }

        drawBuildPreview(gc, logic, view);
        drawEventBanner(gc, logic, view);

        if (view.isPaused()) {
            gc.setFill(Color.web("#000000", 0.45));
            gc.fillRect(0, 0, getWidth(), getHeight());
            gc.setFill(Color.WHITE);
            gc.setFont(Font.font("System", FontWeight.BOLD, 40));
            gc.setTextAlign(TextAlignment.CENTER);
            gc.fillText("PAUSED", getWidth() / 2, getHeight() / 2);
        }
    }

    /** Shows the wave number and its random event for a few seconds when a wave starts. */
    private void drawEventBanner(GraphicsContext gc, GameLogic logic, GamePane view) {
        double t = view.getBannerTimer();
        if (t <= 0) {
            return;
        }
        double alpha = Math.min(1.0, t / 0.5);
        WaveEvent event = logic.getCurrentEvent();
        double w = 420;
        double h = 78;
        double bx = (getWidth() - w) / 2;
        double by = 40;
        gc.setFill(Color.web("#141824", 0.85 * alpha));
        gc.fillRoundRect(bx, by, w, h, 18, 18);
        Color accent = event == WaveEvent.CALM ? Color.web("#dfe6e9", alpha)
                : event.isGood() ? Color.web("#ffd32a", alpha) : Color.web("#ff6b6b", alpha);
        gc.setStroke(accent);
        gc.setLineWidth(2);
        gc.strokeRoundRect(bx, by, w, h, 18, 18);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFill(Color.web("#ffffff", alpha));
        gc.setFont(Font.font("System", FontWeight.BOLD, 24));
        gc.fillText("WAVE " + logic.getWaveManager().getCurrentWave() + "  -  " + event.getDisplayName().toUpperCase(),
                getWidth() / 2, by + 34);
        gc.setFill(accent);
        gc.setFont(Font.font("System", FontWeight.BOLD, 15));
        gc.fillText(event.getDescription(), getWidth() / 2, by + 60);
    }

    private void drawGround(GraphicsContext gc, GameMap map, Level theme) {
        for (int r = 0; r < GameMap.ROWS; r++) {
            for (int c = 0; c < GameMap.COLS; c++) {
                if (map.isPath(c, r)) {
                    gc.setFill(Color.web(theme.getPathColor()));
                    gc.fillRect(c * TILE, r * TILE, TILE, TILE);
                    gc.setFill(Color.web(theme.getPathDetailColor()));
                    gc.fillOval(c * TILE + 10, r * TILE + 14, 6, 4);
                    gc.fillOval(c * TILE + 30, r * TILE + 32, 5, 3);
                } else {
                    gc.setFill(Color.web((r + c) % 2 == 0 ? theme.getGrassColor() : theme.getGrassColor2()));
                    gc.fillRect(c * TILE, r * TILE, TILE, TILE);
                }
            }
        }
        for (double[] d : decorations) {
            int c = (int) d[0];
            int r = (int) d[1];
            if (map.isPath(c, r) || map.hasObstacle(c, r)) {
                continue;
            }
            double px = c * TILE + 8 + (d[2] * 11);
            double py = r * TILE + 10 + (d[2] * 9);
            switch ((int) d[2]) {
                case 0 -> {
                    gc.setFill(Color.web("#f6e58d"));
                    gc.fillOval(px, py, 5, 5);
                }
                case 1 -> {
                    gc.setFill(Color.web("#808e9b"));
                    gc.fillOval(px, py, 9, 6);
                }
                default -> {
                    gc.setFill(Color.web("#3c8d2f"));
                    gc.fillOval(px, py, 10, 8);
                }
            }
        }
    }

    /** Draws the stone courtyard in front of the castle, where towers cannot be built. */
    private void drawCastleZone(GraphicsContext gc, GameMap map) {
        for (int r = 0; r < GameMap.ROWS; r++) {
            for (int c = 0; c < GameMap.COLS; c++) {
                if (map.isCastleZone(c, r)) {
                    drawCourtyardTile(gc, c * TILE, r * TILE, TILE);
                }
            }
        }
    }

    /**
     * Draws one stone tile of the castle courtyard. Also used by the level preview.
     *
     * @param gc   graphics context
     * @param x    left
     * @param y    top
     * @param size tile size
     */
    public static void drawCourtyardTile(GraphicsContext gc, double x, double y, double size) {
        gc.setFill(Color.web("#9c9489"));
        gc.fillRect(x, y, size, size);
        gc.setStroke(Color.web("#7d766c"));
        gc.setLineWidth(Math.max(1, size / 24));
        gc.strokeRect(x + 1, y + 1, size / 2 - 1, size / 2 - 1);
        gc.strokeRect(x + size / 2, y + size / 2, size / 2 - 1, size / 2 - 1);
        gc.strokeLine(x + size / 2, y + 1, x + size - 1, y + 1);
        gc.strokeLine(x + 1, y + size / 2, x + 1, y + size - 1);
    }

    /** Draws the trees, rocks, lava and so on where towers cannot be built. */
    private void drawObstacles(GraphicsContext gc, GameMap map) {
        for (Obstacle o : map.getObstacles()) {
            drawObstacle(gc, o, o.col() * TILE, o.row() * TILE, TILE);
        }
    }

    /**
     * Draws one obstacle inside a square. Also used by the level preview.
     *
     * @param gc   graphics context
     * @param o    obstacle
     * @param x    left of the tile
     * @param y    top of the tile
     * @param size tile size in pixels
     */
    public static void drawObstacle(GraphicsContext gc, Obstacle o, double x, double y, double size) {
        double s = size / 48.0;
        double cx = x + size / 2;
        double cy = y + size / 2;
        switch (o.type()) {
            case TREE -> {
                gc.setFill(Color.web("#6b4423"));
                gc.fillRect(cx - 3 * s, cy + 6 * s, 6 * s, 14 * s);
                gc.setFill(Color.web("#2e6b2a"));
                gc.fillOval(x + 6 * s, y + 3 * s, size - 12 * s, size - 16 * s);
                gc.setFill(Color.web("#3d8a37"));
                gc.fillOval(x + 12 * s, y + 7 * s, 14 * s, 12 * s);
            }
            case PINE -> {
                gc.setFill(Color.web("#6b4423"));
                gc.fillRect(cx - 3 * s, cy + 10 * s, 6 * s, 12 * s);
                gc.setFill(Color.web("#2f5d50"));
                gc.fillPolygon(new double[]{cx, x + size - 8 * s, x + 8 * s},
                        new double[]{y + 3 * s, y + size - 12 * s, y + size - 12 * s}, 3);
                gc.setFill(Color.WHITE);
                gc.fillPolygon(new double[]{cx, cx + 6 * s, cx - 6 * s},
                        new double[]{y + 3 * s, y + 13 * s, y + 13 * s}, 3);
            }
            case ROCK -> {
                gc.setFill(Color.web("#636e72"));
                gc.fillOval(x + 6 * s, y + 14 * s, size - 12 * s, size - 20 * s);
                gc.setFill(Color.web("#95a5a6"));
                gc.fillOval(x + 12 * s, y + 17 * s, 14 * s, 9 * s);
            }
            case LAVA -> {
                gc.setFill(Color.web("#e8590c"));
                gc.fillRect(x, y, size, size);
                gc.setFill(Color.web("#ff922b"));
                gc.fillOval(x + 6 * s, y + 10 * s, size - 14 * s, size - 18 * s);
                gc.setFill(Color.web("#ffd43b"));
                gc.fillOval(x + 10 * s, y + 8 * s, 8 * s, 8 * s);
                gc.fillOval(x + 28 * s, y + 28 * s, 6 * s, 6 * s);
            }
            case ICE -> {
                gc.setFill(Color.web("#a5d8ff"));
                gc.fillRect(x, y, size, size);
                gc.setStroke(Color.WHITE);
                gc.setLineWidth(2 * s);
                gc.strokeLine(x + 8 * s, y + 12 * s, x + 22 * s, y + 26 * s);
                gc.strokeLine(x + 26 * s, y + 30 * s, x + 36 * s, y + 40 * s);
            }
            case CRYSTAL -> {
                gc.setFill(Color.web("#9d4edd"));
                gc.fillPolygon(new double[]{cx, x + size - 10 * s, cx, x + 10 * s},
                        new double[]{y + 3 * s, cy, y + size - 3 * s, cy}, 4);
                gc.setFill(Color.web("#e0aaff"));
                gc.fillPolygon(new double[]{cx, cx + 6 * s, cx, cx - 6 * s},
                        new double[]{y + 10 * s, cy, cy + 10 * s, cy}, 4);
            }
            case VOID -> {
                gc.setFill(Color.web("#0b0614"));
                gc.fillOval(x + 4 * s, y + 4 * s, size - 8 * s, size - 8 * s);
                gc.setStroke(Color.web("#9d4edd"));
                gc.setLineWidth(2 * s);
                gc.strokeOval(x + 10 * s, y + 10 * s, size - 20 * s, size - 20 * s);
            }
            default -> {
                // no other types
            }
        }
    }

    private void drawCaveAndCastle(GraphicsContext gc, GameMap map) {
        // a dark cave at the entrance of every path
        gc.setFill(Color.web("#2d2d2d"));
        for (java.util.List<Point> path : map.getPaths()) {
            Point start = path.get(0);
            Point next = path.get(1);
            double dx = Math.signum(next.x() - start.x());
            double dy = Math.signum(next.y() - start.y());
            double cx = start.x() + dx * 38;
            double cy = start.y() + dy * 38;
            if (dx != 0) {
                gc.fillOval(cx - 15, cy - 20, 30, 40);
            } else {
                gc.fillOval(cx - 20, cy - 15, 40, 30);
            }
        }

        // a castle gate where the roads end
        double gx = GameMap.WIDTH - 16;
        java.util.Set<Double> drawn = new java.util.HashSet<>();
        for (java.util.List<Point> path : map.getPaths()) {
            Point end = path.get(path.size() - 1);
            if (!drawn.add(end.y())) {
                continue;
            }
            gc.setFill(Color.web("#636e72"));
            gc.fillRect(gx, end.y() - 34, 16, 68);
            gc.setFill(Color.web("#3b2a1a"));
            gc.fillRect(gx + 2, end.y() - 20, 14, 40);
            gc.setFill(Color.web("#c0392b"));
            gc.fillPolygon(new double[]{gx, gx + 16, gx + 8},
                    new double[]{end.y() - 34, end.y() - 34, end.y() - 46}, 3);
        }
    }

    private void drawBuildPreview(GraphicsContext gc, GameLogic logic, GamePane view) {
        TowerType type = view.getSelectedBuildType();
        int col = view.getHoverCol();
        int row = view.getHoverRow();
        if (type == null || !logic.getMap().isInside(col, row)) {
            return;
        }
        boolean ok = logic.canPlaceTower(col, row) && logic.getMoney() >= type.getCost();
        gc.setFill(ok ? Color.web("#2ecc71", 0.45) : Color.web("#e74c3c", 0.45));
        gc.fillRect(col * TILE, row * TILE, TILE, TILE);
        Point center = GameMap.tileCenter(col, row);
        double range = type.create(col, row).getRange();
        drawRange(gc, center.x(), center.y(), range, ok ? Color.web("#ffffff", 0.12) : Color.web("#e74c3c", 0.12));
    }

    /** Draws a gold line between neighbouring towers of different types. */
    private void drawAllianceLinks(GraphicsContext gc, GameLogic logic) {
        gc.setStroke(Color.web("#f6c744", 0.8));
        gc.setLineWidth(3);
        for (Tower t : logic.getTowers()) {
            for (Tower n : logic.getNeighbours(t)) {
                boolean drawOnce = t.getCol() * 100 + t.getRow() < n.getCol() * 100 + n.getRow();
                if (drawOnce && n.getType() != t.getType()) {
                    gc.strokeLine(t.getX(), t.getY(), n.getX(), n.getY());
                }
            }
        }
    }

    private void drawRange(GraphicsContext gc, double x, double y, double range, Color fill) {
        gc.setFill(fill);
        gc.fillOval(x - range, y - range, range * 2, range * 2);
        gc.setStroke(Color.web("#ffffff", 0.6));
        gc.setLineWidth(1);
        gc.strokeOval(x - range, y - range, range * 2, range * 2);
    }
}
