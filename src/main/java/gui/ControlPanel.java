package gui;

import java.util.EnumMap;
import java.util.Map;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.Separator;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import logic.entity.tower.Tower;
import logic.entity.tower.TowerType;
import logic.game.GameLogic;
import logic.game.GameStatus;
import logic.game.WaveEvent;
import logic.game.WaveManager;
import sound.SoundManager;

/**
 * Right-side panel: shows lives, money and wave, and holds the buttons for
 * building, upgrading, selling and controlling the game.
 */
public class ControlPanel extends VBox {

    public static final int PANEL_WIDTH = 240;

    private final GamePane owner;
    private final GameLogic logic;
    private final SoundManager soundManager;

    private final Label livesLabel = new Label();
    private final Label moneyLabel = new Label();
    private final Label waveLabel = new Label();
    private final ProgressBar waveProgress = new ProgressBar(0);
    private final Label eventLabel = new Label();
    private final ToggleGroup buildGroup = new ToggleGroup();
    private final Map<TowerType, ToggleButton> buildButtons = new EnumMap<>(TowerType.class);
    private final Label towerInfo = new Label();
    private final Button upgradeButton = new Button();
    private final Button sellButton = new Button();
    private final Button waveButton = new Button();
    private final Button pauseButton = new Button("Pause");
    private final Button speedButton = new Button("x1");
    private final Button muteButton = new Button();
    private final Button restartButton = new Button("Restart");
    /** Time of the first Restart click; a second click within 2 seconds confirms it. */
    private long restartArmedAt = 0;
    private static final long RESTART_CONFIRM_MS = 2000;

    /**
     * @param owner        game screen that receives the button actions
     * @param logic        game state to display
     * @param soundManager sound player (for the mute button and click sounds)
     */
    public ControlPanel(GamePane owner, GameLogic logic, SoundManager soundManager) {
        this.owner = owner;
        this.logic = logic;
        this.soundManager = soundManager;
        setPrefWidth(PANEL_WIDTH);
        setMinWidth(PANEL_WIDTH);
        setSpacing(4);
        setPadding(new Insets(10));
        getStyleClass().add("side-panel");

        Label title = new Label(logic.getLevel() != null
                ? "LV " + logic.getLevel().getNumber() + "  " + logic.getLevel().getDisplayName().toUpperCase()
                : "KINGDOM GUARD");
        title.getStyleClass().add("panel-title");

        livesLabel.getStyleClass().add("stat-lives");
        moneyLabel.getStyleClass().add("stat-money");
        HBox stats = new HBox(16, livesLabel, moneyLabel);
        stats.setAlignment(Pos.CENTER_LEFT);

        waveLabel.getStyleClass().add("stat-wave");
        waveProgress.setPrefWidth(PANEL_WIDTH - 20);
        eventLabel.getStyleClass().add("event-label");
        eventLabel.setWrapText(true);
        eventLabel.setMaxWidth(PANEL_WIDTH - 20);

        Label buildLabel = new Label("BUILD (click grass)");
        buildLabel.getStyleClass().add("section-label");
        VBox buildBox = new VBox(4);
        int key = 1;
        for (TowerType type : TowerType.values()) {
            ToggleButton b = new ToggleButton(key + ". " + type.getDisplayName() + "   $" + type.getCost());
            b.setToggleGroup(buildGroup);
            b.setMaxWidth(Double.MAX_VALUE);
            b.setFocusTraversable(false);
            b.getStyleClass().add("build-button");
            b.setTooltip(new Tooltip(type.getDescription()));
            b.setOnAction(e -> {
                soundManager.playClick();
                owner.setBuildType(b.isSelected() ? type : null);
                owner.requestFocus();
            });
            buildButtons.put(type, b);
            buildBox.getChildren().add(b);
            key++;
        }

        Label selectedLabel = new Label("SELECTED TOWER");
        selectedLabel.getStyleClass().add("section-label");
        towerInfo.getStyleClass().add("tower-info");
        towerInfo.setWrapText(true);
        towerInfo.setPrefHeight(46);
        upgradeButton.setOnAction(e -> owner.upgradeSelected());
        sellButton.setOnAction(e -> owner.sellSelected());
        upgradeButton.getStyleClass().add("upgrade-button");
        sellButton.getStyleClass().add("sell-button");
        upgradeButton.setPrefWidth(120);
        sellButton.setPrefWidth(90);
        HBox towerButtons = new HBox(6, upgradeButton, sellButton);

        waveButton.getStyleClass().add("wave-button");
        waveButton.setMaxWidth(Double.MAX_VALUE);
        waveButton.setOnAction(e -> owner.startWave());

        pauseButton.setOnAction(e -> {
            soundManager.playClick();
            owner.togglePause();
        });
        speedButton.setOnAction(e -> {
            soundManager.playClick();
            owner.toggleSpeed();
        });
        muteButton.setOnAction(e -> {
            soundManager.toggleMute();
            owner.requestFocus();
        });
        Button menuButton = new Button("Menu");
        menuButton.setOnAction(e -> {
            soundManager.playClick();
            owner.backToMenu();
        });
        restartButton.setOnAction(e -> {
            soundManager.playClick();
            requestRestart();
        });
        restartButton.getStyleClass().add("restart-button");
        HBox controls = new HBox(4, pauseButton, speedButton, muteButton);
        restartButton.setPrefWidth(106);
        menuButton.setPrefWidth(106);
        HBox controls2 = new HBox(4, restartButton, menuButton);
        for (Button b : new Button[]{pauseButton, speedButton, muteButton, menuButton, restartButton,
                upgradeButton, sellButton, waveButton}) {
            b.setFocusTraversable(false);
            b.getStyleClass().add("small-button");
        }

        getChildren().addAll(title, stats, waveLabel, waveProgress, eventLabel, new Separator(), buildLabel, buildBox,
                new Separator(), selectedLabel, towerInfo, towerButtons, new Separator(), waveButton, controls, controls2);

        refresh();
    }

    /**
     * Restarts the level after a second click (or second R key press) within
     * 2 seconds, so the player does not lose a game by accident.
     */
    public void requestRestart() {
        long now = System.currentTimeMillis();
        if (now - restartArmedAt <= RESTART_CONFIRM_MS) {
            restartArmedAt = 0;
            owner.restart();
        } else {
            restartArmedAt = now;
            restartButton.setText("Sure? Click again");
        }
        owner.requestFocus();
    }

    /**
     * Highlights the chosen build button.
     *
     * @param type tower type, or {@code null} for none
     */
    public void showBuildType(TowerType type) {
        buildGroup.selectToggle(type == null ? null : buildButtons.get(type));
    }

    /** Updates every label and button from the current game state. Called each frame. */
    public void refresh() {
        livesLabel.setText("♥ " + logic.getLives());
        moneyLabel.setText("$ " + logic.getMoney());

        WaveManager waves = logic.getWaveManager();
        waveLabel.setText("Wave " + waves.getCurrentWave() + " / " + WaveManager.TOTAL_WAVES
                + "   Enemies: " + (logic.getEnemies().size() + waves.getRemainingToSpawn()));
        waveProgress.setProgress((double) waves.getCurrentWave() / WaveManager.TOTAL_WAVES);

        WaveEvent event = logic.getCurrentEvent();
        if (waves.isWaveActive()) {
            eventLabel.setText("Event: " + event.getDisplayName() + " - " + event.getDescription());
        } else {
            eventLabel.setText("Event: random, revealed when the wave starts");
        }

        boolean playing = logic.getStatus() == GameStatus.PLAYING;
        for (Map.Entry<TowerType, ToggleButton> entry : buildButtons.entrySet()) {
            entry.getValue().setDisable(!playing || logic.getMoney() < entry.getKey().getCost());
        }

        Tower t = owner.getSelectedTower();
        if (t == null) {
            towerInfo.setText("Click a tower on the map to see it here.");
            upgradeButton.setText("Upgrade");
            sellButton.setText("Sell");
            upgradeButton.setDisable(true);
            sellButton.setDisable(true);
        } else {
            String alliance = t.getAllianceCount() > 0
                    ? String.format("   Alliance +%.0f%%", (t.getDamageMultiplier() - 1) * 100) : "";
            towerInfo.setText(String.format("%s  (Lv %d/%d)%nDamage %d%s%nRange %.0f   Shots/s %.1f",
                    t.getType().getDisplayName(), t.getLevel(), Tower.MAX_LEVEL,
                    t.getEffectiveDamage(), alliance, t.getRange(), 1.0 / t.getFireInterval()));
            if (t.canUpgrade()) {
                upgradeButton.setText("Upgrade $" + t.getUpgradeCost());
                upgradeButton.setDisable(!playing || logic.getMoney() < t.getUpgradeCost());
            } else {
                upgradeButton.setText("MAX LEVEL");
                upgradeButton.setDisable(true);
            }
            sellButton.setText("Sell $" + t.getSellValue());
            sellButton.setDisable(!playing);
        }

        if (!playing) {
            waveButton.setText("Game ended");
            waveButton.setDisable(true);
        } else if (waves.isWaveActive()) {
            waveButton.setText("Wave in progress...");
            waveButton.setDisable(true);
        } else {
            waveButton.setText("Start Wave " + (waves.getCurrentWave() + 1) + "  [Space]");
            waveButton.setDisable(false);
        }
        pauseButton.setText(owner.isPaused() ? "Resume" : "Pause");
        speedButton.setText("x" + owner.getSpeed());
        muteButton.setText(soundManager.isMuted() ? "Unmute" : "Mute");
        if (restartArmedAt != 0 && System.currentTimeMillis() - restartArmedAt > RESTART_CONFIRM_MS) {
            restartArmedAt = 0;
        }
        restartButton.setText(restartArmedAt != 0 ? "Sure? Click again" : "Restart  [R]");
    }
}
