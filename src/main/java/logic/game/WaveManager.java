package logic.game;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

import logic.entity.enemy.EnemyType;

/**
 * Decides which enemies appear in each wave and when they spawn.
 */
public class WaveManager {

    public static final int TOTAL_WAVES = 10;
    public static final double SPAWN_INTERVAL = 0.75;

    private final double enemyScale;
    private int currentWave = 0;
    private boolean waveActive = false;
    private final Queue<EnemyType> spawnQueue = new ArrayDeque<>();
    private double spawnTimer = 0;

    /** Creates a wave manager with the normal number of enemies. */
    public WaveManager() {
        this(1.0);
    }

    /**
     * @param enemyScale multiplier for the number of common enemies; levels with
     *                   several lanes use fewer enemies per wave
     */
    public WaveManager(double enemyScale) {
        this.enemyScale = enemyScale;
    }

    /**
     * Builds the list of enemies for a wave with the normal number of enemies.
     *
     * @param wave wave number starting at 1
     * @return enemies in spawn order
     */
    public static List<EnemyType> buildWave(int wave) {
        return buildWave(wave, 1.0);
    }

    /**
     * Builds the list of enemies for a wave. Later waves have more and stronger
     * enemies, and the last wave has the boss. Types are mixed round-robin.
     *
     * @param wave  wave number starting at 1
     * @param scale multiplier for the number of normal and fast enemies
     * @return enemies in spawn order
     */
    public static List<EnemyType> buildWave(int wave, double scale) {
        int fast = (int) Math.round((wave >= 2 ? wave : 0) * scale);
        int splitter = wave >= 3 ? (wave - 1) / 2 : 0;
        int tank = wave >= 4 ? wave - 3 : 0;
        int shield = wave >= 5 ? wave - 4 : 0;
        int healer = wave >= 5 ? (wave - 3) / 2 : 0;
        // new enemy types replace some of the normal ones
        int normal = (int) Math.round(Math.max(3, 5 + 2 * wave - splitter - shield) * scale);

        // mix the types round-robin so every kind keeps appearing
        int[] counts = {normal, fast, splitter, tank, shield, healer};
        EnemyType[] types = {EnemyType.NORMAL, EnemyType.FAST, EnemyType.SPLITTER,
                EnemyType.TANK, EnemyType.SHIELD, EnemyType.HEALER};
        List<EnemyType> result = new ArrayList<>();
        boolean added = true;
        while (added) {
            added = false;
            for (int i = 0; i < types.length; i++) {
                if (counts[i] > 0) {
                    result.add(types[i]);
                    counts[i]--;
                    added = true;
                }
            }
        }
        if (wave == TOTAL_WAVES) {
            result.add(EnemyType.BOSS);
        }
        return result;
    }

    /**
     * Starts the next wave if no wave is running.
     *
     * @return {@code true} if a new wave started
     */
    public boolean startNextWave() {
        if (waveActive || currentWave >= TOTAL_WAVES) {
            return false;
        }
        currentWave++;
        spawnQueue.clear();
        spawnQueue.addAll(buildWave(currentWave, enemyScale));
        spawnTimer = 0;
        waveActive = true;
        return true;
    }

    /**
     * Counts down the spawn timer.
     *
     * @param dt seconds since the last frame
     * @return enemy types to create this frame (usually empty or one item)
     */
    public List<EnemyType> update(double dt) {
        List<EnemyType> toSpawn = new ArrayList<>();
        if (!waveActive) {
            return toSpawn;
        }
        spawnTimer -= dt;
        while (spawnTimer <= 0 && !spawnQueue.isEmpty()) {
            toSpawn.add(spawnQueue.poll());
            spawnTimer += SPAWN_INTERVAL;
        }
        return toSpawn;
    }

    /** Marks the current wave as finished. Called by GameLogic when every enemy is gone. */
    public void endWave() {
        waveActive = false;
    }

    /** @return {@code true} when every enemy of this wave has been spawned */
    public boolean isSpawningDone() {
        return spawnQueue.isEmpty();
    }

    public boolean isWaveActive() {
        return waveActive;
    }

    public int getCurrentWave() {
        return currentWave;
    }

    /** @return number of enemies still waiting to spawn */
    public int getRemainingToSpawn() {
        return spawnQueue.size();
    }

    /** @return {@code true} after the last wave has been started */
    public boolean isLastWave() {
        return currentWave >= TOTAL_WAVES;
    }
}
