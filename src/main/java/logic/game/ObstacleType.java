package logic.game;

/**
 * Things on the map that block building. Each level uses the ones that fit its theme.
 */
public enum ObstacleType {
    TREE("Tree"),
    PINE("Pine tree"),
    ROCK("Rock"),
    LAVA("Lava pool"),
    ICE("Frozen lake"),
    CRYSTAL("Dark crystal"),
    VOID("Void hole");

    private final String displayName;

    ObstacleType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
