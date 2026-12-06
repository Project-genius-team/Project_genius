package logic.game;

/**
 * A random event that changes the rules for one wave. Some help the player,
 * some make the wave harder, so every game plays a little differently.
 */
public enum WaveEvent {
    CALM("Calm", "Nothing special this wave", 1.0, 1.0, 1, 0),
    RUSH("Rush", "Enemies move 30% faster", 1.3, 1.0, 1, 0),
    FOG("Fog", "Tower range -15%", 1.0, 0.85, 1, 0),
    GOLD_RUSH("Gold Rush", "Enemies drop double gold", 1.0, 1.0, 2, 0),
    ARMORED("Armored", "Every enemy gets +1 armor", 1.0, 1.0, 1, 1),
    /** Only used for the last wave, never chosen at random. */
    BOSS_WAVE("Boss Wave", "The Monster King is coming!", 1.0, 1.0, 1, 0);

    private final String displayName;
    private final String description;
    private final double enemySpeedModifier;
    private final double towerRangeModifier;
    private final int rewardMultiplier;
    private final int bonusArmor;

    WaveEvent(String displayName, String description, double enemySpeedModifier,
              double towerRangeModifier, int rewardMultiplier, int bonusArmor) {
        this.displayName = displayName;
        this.description = description;
        this.enemySpeedModifier = enemySpeedModifier;
        this.towerRangeModifier = towerRangeModifier;
        this.rewardMultiplier = rewardMultiplier;
        this.bonusArmor = bonusArmor;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    public double getEnemySpeedModifier() {
        return enemySpeedModifier;
    }

    public double getTowerRangeModifier() {
        return towerRangeModifier;
    }

    public int getRewardMultiplier() {
        return rewardMultiplier;
    }

    public int getBonusArmor() {
        return bonusArmor;
    }

    /** @return {@code true} if this event can be picked at random for a normal wave */
    public boolean isRandom() {
        return this != BOSS_WAVE;
    }

    /** @return {@code true} if this event makes the wave easier */
    public boolean isGood() {
        return this == GOLD_RUSH;
    }
}
