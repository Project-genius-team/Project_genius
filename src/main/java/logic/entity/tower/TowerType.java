package logic.entity.tower;

/**
 * The kinds of towers the player can build, with their name, price and description.
 */
public enum TowerType {
    ARROW("Arrow Tower", 50, "Fast shots at one enemy"),
    CANNON("Cannon", 100, "Slow, hits every enemy in an area"),
    ICE("Ice Tower", 80, "Low damage, slows enemies down");

    private final String displayName;
    private final int cost;
    private final String description;

    TowerType(String displayName, int cost, String description) {
        this.displayName = displayName;
        this.cost = cost;
        this.description = description;
    }

    /**
     * Factory method that creates the matching subclass.
     *
     * @param col tile column
     * @param row tile row
     * @return a new tower
     */
    public Tower create(int col, int row) {
        return switch (this) {
            case ARROW -> new ArrowTower(col, row);
            case CANNON -> new CannonTower(col, row);
            case ICE -> new IceTower(col, row);
        };
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getCost() {
        return cost;
    }

    public String getDescription() {
        return description;
    }
}
