package logic.game;

import java.util.ArrayList;
import java.util.List;

/**
 * An obstacle standing on one tile. Towers cannot be built there.
 *
 * @param col  tile column
 * @param row  tile row
 * @param type what kind of obstacle it is
 */
public record Obstacle(int col, int row, ObstacleType type) {

    /**
     * Helper to write many obstacles of the same type in a short way.
     *
     * @param type      obstacle type
     * @param colAndRow pairs of numbers: col, row, col, row, ...
     * @return the obstacles
     */
    public static List<Obstacle> of(ObstacleType type, int... colAndRow) {
        if (colAndRow.length % 2 != 0) {
            throw new IllegalArgumentException("Obstacles need pairs of col, row");
        }
        List<Obstacle> result = new ArrayList<>();
        for (int i = 0; i < colAndRow.length; i += 2) {
            result.add(new Obstacle(colAndRow[i], colAndRow[i + 1], type));
        }
        return result;
    }
}
