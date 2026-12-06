package gui;

import application.Main;
import gui.effect.EffectLayer;
import javafx.animation.AnimationTimer;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import logic.entity.tower.Tower;
import logic.entity.tower.TowerType;
import logic.game.GameEvent;
import logic.game.GameLogic;
import logic.game.GameMap;
import logic.game.GameStatus;
import logic.game.Level;
import logic.game.VisualEffect;
import logic.interfaces.GameEventListener;
import logic.game.WaveManager;
import sound.SoundManager;

/**
 * The game screen. It runs the game loop, handles mouse and keyboard input and
 * connects the logic with the canvas and the side panel.
 */
public class GamePane extends BorderPane {

    /** Seconds the wave event banner stays on screen. */
    public static final double BANNER_TIME = 3.0;
    /** Seconds the screen shakes when the castle is hit. */
    public static final double SHAKE_TIME = 0.35;

    private final Main main;
    private final SoundManager soundManager;
    private final Level level;
    private final GameLogic logic;
    private final GameCanvas canvas = new GameCanvas();
    private final ControlPanel controlPanel;
    private final VBox endOverlay = new VBox(14);
    private final Label endTitle = new Label();
    private final Label endDetail = new Label();
    private final AnimationTimer timer;
    private final Button nextLevelButton = new Button("Next Level");

    private TowerType selectedBuildType;
    private Tower selectedTower;
    private int hoverCol = -1;
    private int hoverRow = -1;
    private boolean paused = false;
    private int speed = 1;
    private boolean endShown = false;
    private double bannerTimer = 0;
    private double shakeTimer = 0;
    private final EffectLayer effects = new EffectLayer();
    private final java.util.Random shakeRandom = new java.util.Random();
    private double musicCheckTimer = 2.0;

    /**
     * @param main         application, used to go back to the menu
     * @param soundManager sound player
     * @param level        level to play
     */
    public GamePane(Main main, SoundManager soundManager, Level level) {
        this.main = main;
        this.soundManager = soundManager;
        this.level = level;
        this.logic = new GameLogic(level);
        logic.addListener(soundManager);
        logic.addListener(new GameEventListener() {
            @Override
            public void onGameEvent(GameEvent event) {
                if (event == GameEvent.WAVE_START) {
                    bannerTimer = BANNER_TIME;
                }
            }

            @Override
            public void onVisualEffect(VisualEffect effect) {
                effects.show(effect);
                if (effect.type() == VisualEffect.Type.BASE_DAMAGED) {
                    shakeTimer = SHAKE_TIME;
                }
            }
        });

        controlPanel = new ControlPanel(this, logic, soundManager);
        buildEndOverlay();

        StackPane center = new StackPane(canvas, endOverlay);
        setCenter(center);
        setRight(controlPanel);

        canvas.setOnMouseMoved(this::onMouseMoved);
        canvas.setOnMouseExited(e -> {
            hoverCol = -1;
            hoverRow = -1;
        });
        canvas.setOnMouseClicked(this::onMouseClicked);
        setOnKeyPressed(this::onKeyPressed);
        setFocusTraversable(true);

        timer = new AnimationTimer() {
            private long lastTime = 0;

            @Override
            public void handle(long now) {
                if (lastTime == 0) {
                    lastTime = now;
                }
                double dt = Math.min((now - lastTime) / 1_000_000_000.0, 0.05);
                lastTime = now;
                tick(dt);
            }
        };
    }

    /** One frame: update the logic (unless paused), then redraw. */
    private void tick(double dt) {
        bannerTimer = Math.max(0, bannerTimer - dt);
        musicCheckTimer -= dt;
        if (musicCheckTimer <= 0) {
            musicCheckTimer = 2.0;
            soundManager.keepMusicPlaying();
        }
        if (!paused) {
            for (int i = 0; i < speed; i++) {
                logic.update(dt);
                effects.update(dt);
            }
            shakeTimer = Math.max(0, shakeTimer - dt);
        }
        if (selectedTower != null && !logic.getTowers().contains(selectedTower)) {
            selectedTower = null;
        }
        canvas.draw(logic, this);
        controlPanel.refresh();
        checkEnd();
    }

    private void checkEnd() {
        if (endShown || logic.getStatus() == GameStatus.PLAYING) {
            return;
        }
        endShown = true;
        boolean won = logic.getStatus() == GameStatus.VICTORY;
        endTitle.setText(won ? "VICTORY!" : "GAME OVER");
        endTitle.getStyleClass().setAll(won ? "end-title-win" : "end-title-lose");
        endDetail.setText(won
                ? "You defended the kingdom through all " + WaveManager.TOTAL_WAVES + " waves!\nLives left: " + logic.getLives()
                : "The castle has fallen on wave " + logic.getWaveManager().getCurrentWave() + ".");
        boolean hasNext = won && level.next() != null;
        nextLevelButton.setVisible(hasNext);
        nextLevelButton.setManaged(hasNext);
        endOverlay.setVisible(true);
    }

    private void buildEndOverlay() {
        endDetail.getStyleClass().add("end-detail");
        Button again = new Button("Play Again");
        again.getStyleClass().add("menu-button");
        again.setOnAction(e -> {
            soundManager.playClick();
            main.showGame(level);
        });
        nextLevelButton.getStyleClass().add("menu-button");
        nextLevelButton.setOnAction(e -> {
            soundManager.playClick();
            main.showGame(level.next());
        });
        Button menu = new Button("Main Menu");
        menu.getStyleClass().add("menu-button");
        menu.setOnAction(e -> {
            soundManager.playClick();
            main.showMenu();
        });
        HBox buttons = new HBox(12, again, nextLevelButton, menu);
        buttons.setAlignment(Pos.CENTER);
        endOverlay.getChildren().addAll(endTitle, endDetail, buttons);
        endOverlay.setAlignment(Pos.CENTER);
        endOverlay.getStyleClass().add("end-overlay");
        endOverlay.setVisible(false);
    }

    private void onMouseMoved(MouseEvent e) {
        hoverCol = (int) (e.getX() / GameMap.TILE_SIZE);
        hoverRow = (int) (e.getY() / GameMap.TILE_SIZE);
    }

    private void onMouseClicked(MouseEvent e) {
        requestFocus();
        if (logic.getStatus() != GameStatus.PLAYING) {
            return;
        }
        if (e.getButton() == MouseButton.SECONDARY) {
            cancelSelection();
            return;
        }
        int col = (int) (e.getX() / GameMap.TILE_SIZE);
        int row = (int) (e.getY() / GameMap.TILE_SIZE);

        Tower clicked = logic.getTowerAt(col, row);
        if (clicked != null) {
            selectedTower = clicked;
            setBuildType(null);
            return;
        }
        if (selectedBuildType != null) {
            Tower built = logic.placeTower(selectedBuildType, col, row);
            if (built != null && !e.isShiftDown()) {
                setBuildType(null);
            }
            return;
        }
        selectedTower = null;
    }

    private void onKeyPressed(KeyEvent e) {
        KeyCode code = e.getCode();
        switch (code) {
            case DIGIT1 -> setBuildType(TowerType.ARROW);
            case DIGIT2 -> setBuildType(TowerType.CANNON);
            case DIGIT3 -> setBuildType(TowerType.ICE);
            case SPACE -> startWave();
            case P -> togglePause();
            case U -> upgradeSelected();
            case S -> sellSelected();
            case ESCAPE -> cancelSelection();
            case R -> controlPanel.requestRestart();
            default -> {
                // ignore other keys
            }
        }
    }

    /** Clears both the build choice and the selected tower. */
    public void cancelSelection() {
        setBuildType(null);
        selectedTower = null;
    }

    /**
     * Chooses a tower to build, or {@code null} for none.
     *
     * @param type tower type
     */
    public void setBuildType(TowerType type) {
        selectedBuildType = type;
        if (type != null) {
            selectedTower = null;
        }
        controlPanel.showBuildType(type);
    }

    /** Starts the next wave. */
    public void startWave() {
        logic.startNextWave();
        requestFocus();
    }

    /** Upgrades the selected tower if possible. */
    public void upgradeSelected() {
        logic.upgradeTower(selectedTower);
        requestFocus();
    }

    /** Sells the selected tower. */
    public void sellSelected() {
        if (selectedTower != null) {
            logic.sellTower(selectedTower);
            selectedTower = null;
        }
        requestFocus();
    }

    /** Pauses or resumes. */
    public void togglePause() {
        if (logic.getStatus() == GameStatus.PLAYING) {
            paused = !paused;
        }
        requestFocus();
    }

    /** Switches between normal speed and double speed. */
    public void toggleSpeed() {
        speed = speed == 1 ? 2 : 1;
        requestFocus();
    }

    /** Starts the same level again from wave 1. */
    public void restart() {
        main.showGame(level);
    }

    /** Leaves the game and returns to the menu. */
    public void backToMenu() {
        main.showMenu();
    }

    /** Starts the game loop. */
    public void startLoop() {
        timer.start();
    }

    /** Stops the game loop. */
    public void stopLoop() {
        timer.stop();
    }

    public TowerType getSelectedBuildType() {
        return selectedBuildType;
    }

    public Tower getSelectedTower() {
        return selectedTower;
    }

    public int getHoverCol() {
        return hoverCol;
    }

    public int getHoverRow() {
        return hoverRow;
    }

    public boolean isPaused() {
        return paused;
    }

    public Level getLevel() {
        return level;
    }

    public int getSpeed() {
        return speed;
    }

    /** @return the effects drawn on top of the game */
    public EffectLayer getEffects() {
        return effects;
    }

    /** @return how much the screen is shaking right now, from 0 to 1 */
    public double getShakeAmount() {
        return shakeTimer / SHAKE_TIME;
    }

    /** @return a random offset for the screen shake, in pixels */
    public double nextShakeOffset() {
        return (shakeRandom.nextDouble() * 2 - 1) * 6 * getShakeAmount();
    }

    /** @return seconds left for the wave event banner */
    public double getBannerTimer() {
        return bannerTimer;
    }
}
