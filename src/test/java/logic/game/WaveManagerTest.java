package logic.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;

import logic.entity.enemy.EnemyType;

/**
 * Tests the wave contents and spawn timing.
 */
class WaveManagerTest {

    @Test
    void firstWaveHasOnlyNormalEnemies() {
        List<EnemyType> wave = WaveManager.buildWave(1);
        assertEquals(7, wave.size());
        assertEquals(7, Collections.frequency(wave, EnemyType.NORMAL));
    }

    @Test
    void fastEnemiesAppearFromWaveTwo() {
        assertEquals(0, Collections.frequency(WaveManager.buildWave(1), EnemyType.FAST));
        assertEquals(2, Collections.frequency(WaveManager.buildWave(2), EnemyType.FAST));
    }

    @Test
    void tanksAppearFromWaveFour() {
        assertEquals(0, Collections.frequency(WaveManager.buildWave(3), EnemyType.TANK));
        assertEquals(1, Collections.frequency(WaveManager.buildWave(4), EnemyType.TANK));
    }

    @Test
    void newEnemiesAppearInLaterWaves() {
        assertEquals(0, Collections.frequency(WaveManager.buildWave(2), EnemyType.SPLITTER));
        assertEquals(1, Collections.frequency(WaveManager.buildWave(3), EnemyType.SPLITTER));
        assertEquals(0, Collections.frequency(WaveManager.buildWave(4), EnemyType.SHIELD));
        assertEquals(1, Collections.frequency(WaveManager.buildWave(5), EnemyType.SHIELD));
        assertEquals(0, Collections.frequency(WaveManager.buildWave(4), EnemyType.HEALER));
        assertEquals(1, Collections.frequency(WaveManager.buildWave(5), EnemyType.HEALER));
    }

    @Test
    void lastWaveEndsWithBoss() {
        List<EnemyType> wave = WaveManager.buildWave(WaveManager.TOTAL_WAVES);
        assertEquals(EnemyType.BOSS, wave.get(wave.size() - 1));
        assertEquals(1, Collections.frequency(wave, EnemyType.BOSS));
    }

    @Test
    void multiLaneLevelsHaveFewerCommonEnemies() {
        int normal = WaveManager.buildWave(6).size();
        int scaled = WaveManager.buildWave(6, 0.5).size();
        assertTrue(scaled < normal);
        // special enemies are not reduced
        assertEquals(Collections.frequency(WaveManager.buildWave(6), EnemyType.SHIELD),
                Collections.frequency(WaveManager.buildWave(6, 0.5), EnemyType.SHIELD));
    }

    @Test
    void enemiesSpawnOneByOne() {
        WaveManager wm = new WaveManager();
        assertTrue(wm.startNextWave());
        assertEquals(1, wm.update(0.01).size());           // first one comes at once
        assertEquals(0, wm.update(0.1).size());            // then wait
        assertEquals(1, wm.update(WaveManager.SPAWN_INTERVAL).size());
        assertEquals(5, wm.getRemainingToSpawn());
    }

    @Test
    void noSpawnWhenNoWaveIsRunning() {
        WaveManager wm = new WaveManager();
        assertTrue(wm.update(5).isEmpty());
    }

    @Test
    void cannotGoPastLastWave() {
        WaveManager wm = new WaveManager();
        for (int i = 0; i < WaveManager.TOTAL_WAVES; i++) {
            assertTrue(wm.startNextWave());
            wm.endWave();
        }
        assertFalse(wm.startNextWave());
        assertEquals(WaveManager.TOTAL_WAVES, wm.getCurrentWave());
        assertTrue(wm.isLastWave());
    }
}
