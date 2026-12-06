package gui;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import logic.game.GameMap;
import logic.game.Level;
import logic.game.Obstacle;

/**
 * A small picture of a level's map, used on the level selection cards.
 */
public class MapPreview extends Canvas {

    /**
     * @param level  level to draw
     * @param width  preview width in pixels (the height keeps the map's shape)
     */
    public MapPreview(Level level, double width) {
        super(width, width * GameMap.ROWS / GameMap.COLS);
        GameMap map = level.createMap();
        double tile = width / GameMap.COLS;
        GraphicsContext gc = getGraphicsContext2D();
        for (int r = 0; r < GameMap.ROWS; r++) {
            for (int c = 0; c < GameMap.COLS; c++) {
                String color = map.isPath(c, r) ? level.getPathColor()
                        : (r + c) % 2 == 0 ? level.getGrassColor() : level.getGrassColor2();
                gc.setFill(Color.web(color));
                gc.fillRect(c * tile, r * tile, tile + 0.5, tile + 0.5);
            }
        }
        for (int r = 0; r < GameMap.ROWS; r++) {
            for (int c = 0; c < GameMap.COLS; c++) {
                if (map.isCastleZone(c, r)) {
                    GameCanvas.drawCourtyardTile(gc, c * tile, r * tile, tile);
                }
            }
        }
        for (Obstacle o : map.getObstacles()) {
            GameCanvas.drawObstacle(gc, o, o.col() * tile, o.row() * tile, tile);
        }
        gc.setStroke(Color.web("#000000", 0.5));
        gc.setLineWidth(2);
        gc.strokeRect(1, 1, getWidth() - 2, getHeight() - 2);
    }
}
