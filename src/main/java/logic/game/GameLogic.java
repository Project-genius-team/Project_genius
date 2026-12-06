package logic.game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.Set;

import logic.entity.enemy.Enemy;
import logic.entity.enemy.EnemyType;
import logic.entity.projectile.Projectile;
import logic.entity.tower.Tower;
import logic.entity.tower.TowerType;
import logic.interfaces.GameEventListener;

/**
 * The core of the game. It stores money, lives, enemies, towers and projectiles,
 * and moves everything forward in {@link #update(double)}.
 * <p>
 * This class uses no JavaFX code, so every rule here can be checked with JUnit.
 */
public class GameLogic {

    /** Starting money for custom maps; levels have their own amount. */
    public static final int START_MONEY = 150;
    public static final int START_LIVES = 10;

    private int money;
    private int lives;
    private GameStatus status = GameStatus.PLAYING;
    private WaveEvent currentEvent = WaveEvent.CALM;
    private WaveEvent forcedNextEvent = null;
    private WaveEvent previousEvent = WaveEvent.CALM;
    private final Random random = new Random();

    private final GameMap map;
    private final Level level;
    private int spawnCounter = 0;
    private final WaveManager waveManager;

    private final List<Enemy> enemies = new ArrayList<>();
    private final List<Tower> towers = new ArrayList<>();
    private final List<Projectile> projectiles = new ArrayList<>();
    private final List<GameEventListener> listeners = new ArrayList<>();

    /** Creates a new game on the default level. */
    public GameLogic() {
        this(Level.FOREST);
    }

    /**
     * Creates a new game on a level, using its map and starting money.
     *
     * @param level level to play
     */
    public GameLogic(Level level) {
        this(level.createMap(), new WaveManager(level.getEnemyScale()), level.getStartMoney(), START_LIVES, level);
    }

    /**
     * Full constructor, useful for tests.
     *
     * @param map         battlefield
     * @param waveManager wave controller
     * @param money       starting money
     * @param lives       starting lives
     */
    public GameLogic(GameMap map, WaveManager waveManager, int money, int lives) {
        this(map, waveManager, money, lives, null);
    }

    private GameLogic(GameMap map, WaveManager waveManager, int money, int lives, Level level) {
        this.level = level;
        this.map = map;
        this.waveManager = waveManager;
        this.money = money;
        this.lives = lives;
    }

    /**
     * Advances the whole game by one frame.
     *
     * @param dt seconds since the last frame
     */
    public void update(double dt) {
        if (status != GameStatus.PLAYING) {
            return;
        }

        // 1) spawn new enemies
        for (EnemyType type : waveManager.update(dt)) {
            spawnEnemy(type.create(nextPath(), waveManager.getCurrentWave(), getHpGrowth()));
        }

        // 2) move enemies; those that reach the base take lives away
        Iterator<Enemy> it = enemies.iterator();
        while (it.hasNext()) {
            Enemy e = it.next();
            e.update(dt);
            if (e.hasReachedEnd()) {
                lives = Math.max(0, lives - e.getDamageToBase());
                it.remove();
                fire(GameEvent.BASE_HIT);
                fireEffect(new VisualEffect(VisualEffect.Type.BASE_DAMAGED, e.getX(), e.getY(), 0,
                        e.getDamageToBase(), "#ff4d4d"));
            }
        }

        // 2b) special abilities that affect other enemies (Healer)
        for (Enemy e : enemies) {
            e.affectAllies(enemies, dt);
        }

        // 3) towers attack (polymorphism: each tower creates its own projectile)
        for (Tower t : towers) {
            t.setRangeModifier(currentEvent.getTowerRangeModifier());
            t.update(dt);
            if (t.isReady()) {
                Enemy target = t.findTarget(enemies);
                if (target != null) {
                    projectiles.add(t.shoot(target));
                    fire(t.getShootEvent());
                }
            }
        }

        // 4) projectiles fly and hit (polymorphism: each projectile has its own effect)
        for (Projectile p : projectiles) {
            p.update(dt);
            if (p.hasArrived()) {
                p.onHit(enemies);
                VisualEffect effect = p.getHitEffect();
                if (effect != null) {
                    fireEffect(effect);
                }
            }
        }
        projectiles.removeIf(Projectile::isFinished);

        // special announcements from enemies (boss phase 2)
        for (Enemy e : enemies) {
            VisualEffect effect = e.pollEffect();
            if (effect != null) {
                fireEffect(effect);
            }
        }

        // 5) remove dead enemies, pay the reward, add what they leave behind (Splitter)
        List<Enemy> leftBehind = new ArrayList<>();
        it = enemies.iterator();
        while (it.hasNext()) {
            Enemy e = it.next();
            if (e.isDead()) {
                int reward = calculateReward(e);
                money += reward;
                fireEffect(new VisualEffect(VisualEffect.Type.ENEMY_DIED, e.getX(), e.getY(), 0,
                        reward, e.getColor()));
                leftBehind.addAll(e.onDeath());
                it.remove();
                fire(GameEvent.ENEMY_KILLED);
            }
        }
        for (Enemy child : leftBehind) {
            spawnEnemy(child);
        }

        // 6) win / lose checks
        if (lives <= 0) {
            status = GameStatus.GAME_OVER;
            fire(GameEvent.GAME_OVER);
            return;
        }
        if (waveManager.isWaveActive() && waveManager.isSpawningDone() && enemies.isEmpty()) {
            waveManager.endWave();
            currentEvent = WaveEvent.CALM;
            money += getWaveBonus(waveManager.getCurrentWave());
            if (waveManager.isLastWave()) {
                status = GameStatus.VICTORY;
                fire(GameEvent.VICTORY);
            } else {
                fire(GameEvent.WAVE_CLEARED);
            }
        }
    }

    /**
     * Money for killing an enemy. To stop the player getting rich too fast when
     * later waves bring many enemies, each enemy is worth 3% less every wave
     * (down to 75%). Some levels also give less money.
     *
     * @param e the enemy that died
     * @return money to add
     */
    int calculateReward(Enemy e) {
        double waveFactor = getWaveRewardFactor(waveManager.getCurrentWave());
        double levelFactor = level != null ? level.getRewardScale() : 1.0;
        double reward = e.getReward() * currentEvent.getRewardMultiplier() * waveFactor * levelFactor;
        return Math.max(1, (int) Math.round(reward));
    }

    /**
     * @param wave current wave number
     * @return reward multiplier for that wave: 1.0 at wave 1, 3% less each wave, at least 0.75
     */
    public static double getWaveRewardFactor(int wave) {
        return Math.max(0.75, Math.min(1.0, 1.0 - 0.03 * (wave - 1)));
    }

    /**
     * @param wave wave number that was just cleared
     * @return bonus money for clearing it
     */
    public static int getWaveBonus(int wave) {
        return 15 + 3 * wave;
    }

    /**
     * Starts the next wave.
     *
     * @return {@code true} if a wave was started
     */
    public boolean startNextWave() {
        if (status != GameStatus.PLAYING) {
            return false;
        }
        boolean started = waveManager.startNextWave();
        if (started) {
            currentEvent = chooseEvent(waveManager.getCurrentWave());
            fire(GameEvent.WAVE_START);
        }
        return started;
    }

    /**
     * Picks the random event for a wave. The first wave is always calm so new
     * players can learn the game, and the last wave is always the boss wave.
     *
     * @param wave wave number
     * @return the event for that wave
     */
    private WaveEvent chooseEvent(int wave) {
        if (forcedNextEvent != null) {
            WaveEvent event = forcedNextEvent;
            forcedNextEvent = null;
            return event;
        }
        if (wave >= WaveManager.TOTAL_WAVES) {
            return WaveEvent.BOSS_WAVE;
        }
        if (wave <= 1) {
            return WaveEvent.CALM;
        }
        // the same special event never happens two waves in a row
        WaveEvent[] all = WaveEvent.values();
        WaveEvent event;
        do {
            event = all[random.nextInt(all.length)];
        } while (!event.isRandom() || (event == previousEvent && event != WaveEvent.CALM));
        previousEvent = event;
        return event;
    }

    /**
     * Makes the next wave use a specific event. Package-private: only for tests.
     *
     * @param event event to use
     */
    void forceNextEvent(WaveEvent event) {
        this.forcedNextEvent = event;
    }

    /**
     * Enemies take turns between the paths of the map, so every road gets attacked.
     *
     * @return the path for the next enemy
     */
    private List<Point> nextPath() {
        List<List<Point>> paths = map.getPaths();
        List<Point> path = paths.get(spawnCounter % paths.size());
        spawnCounter++;
        return path;
    }

    private double getHpGrowth() {
        return level != null ? level.getHpGrowth() : 0.3;
    }

    /** @return the level being played, or {@code null} for a custom test map */
    public Level getLevel() {
        return level;
    }

    /** Adds an enemy to the map with the current wave event applied. */
    private void spawnEnemy(Enemy enemy) {
        enemy.applyWaveModifiers(currentEvent.getEnemySpeedModifier(), currentEvent.getBonusArmor());
        enemies.add(enemy);
    }

    /** @return the event of the current wave (CALM between waves) */
    public WaveEvent getCurrentEvent() {
        return currentEvent;
    }

    /**
     * @param col tile column
     * @param row tile row
     * @return {@code true} if a tower may be built here (inside, not road, no obstacle,
     *         not next to the castle, empty)
     */
    public boolean canPlaceTower(int col, int row) {
        return map.isInside(col, row) && !map.isPath(col, row) && !map.hasObstacle(col, row)
                && !map.isCastleZone(col, row) && getTowerAt(col, row) == null;
    }

    /**
     * Builds a tower if the tile is free and the player has enough money.
     *
     * @param type kind of tower
     * @param col  tile column
     * @param row  tile row
     * @return the new tower, or {@code null} if it could not be built
     */
    public Tower placeTower(TowerType type, int col, int row) {
        if (status != GameStatus.PLAYING || !canPlaceTower(col, row) || money < type.getCost()) {
            return null;
        }
        Tower tower = type.create(col, row);
        towers.add(tower);
        money -= type.getCost();
        fireEffect(new VisualEffect(VisualEffect.Type.TOWER_BUILT, tower.getX(), tower.getY(), 0, 0, "#dfe6e9"));
        updateAlliances();
        fire(GameEvent.TOWER_PLACED);
        return tower;
    }

    /**
     * Upgrades a tower if possible and affordable.
     *
     * @param tower tower to upgrade
     * @return {@code true} if upgraded
     */
    public boolean upgradeTower(Tower tower) {
        if (tower == null || !towers.contains(tower) || !tower.canUpgrade()) {
            return false;
        }
        int cost = tower.getUpgradeCost();
        if (money < cost) {
            return false;
        }
        money -= cost;
        tower.upgrade();
        fireEffect(new VisualEffect(VisualEffect.Type.TOWER_BUILT, tower.getX(), tower.getY(), 0, 0, "#ffd32a"));
        fire(GameEvent.TOWER_UPGRADED);
        return true;
    }

    /**
     * Removes a tower and gives back part of its price.
     *
     * @param tower tower to sell
     * @return money received, or 0 if the tower was not found
     */
    public int sellTower(Tower tower) {
        if (tower == null || !towers.remove(tower)) {
            return 0;
        }
        int value = tower.getSellValue();
        money += value;
        updateAlliances();
        fire(GameEvent.TOWER_SOLD);
        return value;
    }

    /**
     * Original mechanic "Alliance": for each tower, counts how many different
     * tower types stand in the 8 tiles around it and stores it in the tower.
     */
    private void updateAlliances() {
        for (Tower t : towers) {
            Set<TowerType> neighbourTypes = EnumSet.noneOf(TowerType.class);
            for (Tower other : getNeighbours(t)) {
                if (other.getType() != t.getType()) {
                    neighbourTypes.add(other.getType());
                }
            }
            t.setAllianceCount(neighbourTypes.size());
        }
    }

    /**
     * @param tower a tower on the map
     * @return towers in the 8 tiles around it
     */
    public List<Tower> getNeighbours(Tower tower) {
        List<Tower> result = new ArrayList<>();
        for (Tower other : towers) {
            int dc = Math.abs(other.getCol() - tower.getCol());
            int dr = Math.abs(other.getRow() - tower.getRow());
            if (other != tower && dc <= 1 && dr <= 1) {
                result.add(other);
            }
        }
        return result;
    }

    /**
     * @param col tile column
     * @param row tile row
     * @return the tower on that tile, or {@code null}
     */
    public Tower getTowerAt(int col, int row) {
        for (Tower t : towers) {
            if (t.getCol() == col && t.getRow() == row) {
                return t;
            }
        }
        return null;
    }

    /**
     * Adds an enemy directly. Package-private: only used by tests in the same package.
     *
     * @param enemy enemy to add
     */
    void addEnemy(Enemy enemy) {
        spawnEnemy(enemy);
    }

    /** @param listener object that wants to hear about game events */
    public void addListener(GameEventListener listener) {
        listeners.add(listener);
    }

    private void fireEffect(VisualEffect effect) {
        for (GameEventListener l : listeners) {
            l.onVisualEffect(effect);
        }
    }

    private void fire(GameEvent event) {
        for (GameEventListener l : listeners) {
            l.onGameEvent(event);
        }
    }

    public int getMoney() {
        return money;
    }

    public int getLives() {
        return lives;
    }

    public GameStatus getStatus() {
        return status;
    }

    public GameMap getMap() {
        return map;
    }

    public WaveManager getWaveManager() {
        return waveManager;
    }

    /** @return read-only view of the enemies */
    public List<Enemy> getEnemies() {
        return Collections.unmodifiableList(enemies);
    }

    /** @return read-only view of the towers */
    public List<Tower> getTowers() {
        return Collections.unmodifiableList(towers);
    }

    /** @return read-only view of the projectiles */
    public List<Projectile> getProjectiles() {
        return Collections.unmodifiableList(projectiles);
    }
}
