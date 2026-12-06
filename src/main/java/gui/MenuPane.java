package gui;

import application.Main;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import logic.game.Level;
import sound.SoundManager;

/**
 * Main menu: title, start button, how-to-play dialog, sound toggle and exit.
 */
public class MenuPane extends StackPane {

    private final SoundManager soundManager;
    private VBox mainBox;
    private VBox howToBox;
    private VBox levelBox;

    /**
     * @param main         application, used to switch screens
     * @param soundManager sound player
     */
    public MenuPane(Main main, SoundManager soundManager) {
        this.soundManager = soundManager;

        Canvas background = new Canvas(Main.WINDOW_WIDTH, Main.WINDOW_HEIGHT);
        drawBackground(background.getGraphicsContext2D());

        Label title = new Label("KINGDOM GUARD");
        title.getStyleClass().add("menu-title");
        Label subtitle = new Label("A Tower Defense Game");
        subtitle.getStyleClass().add("menu-subtitle");

        Button start = createButton("Start Game");
        start.setOnAction(e -> {
            soundManager.playClick();
            showPanel(levelBox);
        });

        Button howTo = createButton("How to Play");
        howTo.setOnAction(e -> {
            soundManager.playClick();
            showPanel(howToBox);
        });

        Button sound = createButton(soundLabel());
        sound.setOnAction(e -> {
            soundManager.toggleMute();
            sound.setText(soundLabel());
            soundManager.playClick();
        });

        Button exit = createButton("Exit");
        exit.setOnAction(e -> main.exitGame());

        mainBox = new VBox(12, title, subtitle, start, howTo, sound, exit);
        mainBox.setAlignment(Pos.CENTER);
        mainBox.getStyleClass().add("menu-box");
        mainBox.setMaxSize(500, 380);

        howToBox = buildHowToPlay();
        howToBox.setVisible(false);
        levelBox = buildLevelSelect(main);
        levelBox.setVisible(false);

        getChildren().addAll(background, mainBox, howToBox, levelBox);
    }

    /**
     * Shows one panel of the menu (or the main buttons when {@code panel} is null).
     * Panels are drawn inside the menu instead of separate windows, so full screen
     * mode is not interrupted.
     */
    private void showPanel(VBox panel) {
        mainBox.setVisible(panel == null);
        howToBox.setVisible(panel == howToBox);
        levelBox.setVisible(panel == levelBox);
    }

    /** Builds the level selection screen: one card per level with map preview and stars. */
    private VBox buildLevelSelect(Main main) {
        Label heading = new Label("SELECT LEVEL");
        heading.getStyleClass().add("howto-title");

        javafx.scene.layout.HBox cards = new javafx.scene.layout.HBox(10);
        cards.setAlignment(Pos.CENTER);
        for (Level level : Level.values()) {
            Label number = new Label("LEVEL " + level.getNumber());
            number.getStyleClass().add("level-number");
            Label name = new Label(level.getDisplayName().toUpperCase());
            name.getStyleClass().add("level-name");

            StarRating stars = new StarRating(level.getStars(), Level.MAX_STARS);

            Label info = new Label(level.getDescription() + "\n$" + level.getStartMoney()
                    + "  |  " + level.getPathTiles().size() + (level.getPathTiles().size() == 1 ? " road" : " roads"));
            info.getStyleClass().add("level-info");
            info.setWrapText(true);

            Button play = createButton("Play");
            play.setPrefWidth(120);
            play.setOnAction(e -> {
                soundManager.playClick();
                main.showGame(level);
            });

            VBox card = new VBox(6, number, name, new MapPreview(level, 150), stars, info, play);
            card.setAlignment(Pos.TOP_CENTER);
            card.getStyleClass().add("level-card");
            cards.getChildren().add(card);
        }

        Button back = createButton("Back");
        back.setOnAction(e -> {
            soundManager.playClick();
            showPanel(null);
        });

        VBox box = new VBox(10, heading, cards, back);
        box.setAlignment(Pos.CENTER);
        box.getStyleClass().addAll("menu-box", "level-box");
        box.setMaxSize(960, 465);
        return box;
    }

    private String soundLabel() {
        return soundManager.isMuted() ? "Sound: OFF" : "Sound: ON";
    }

    private Button createButton(String text) {
        Button b = new Button(text);
        b.getStyleClass().add("menu-button");
        b.setPrefWidth(220);
        return b;
    }

    private VBox buildHowToPlay() {
        Label heading = new Label("HOW TO PLAY");
        heading.getStyleClass().add("howto-title");

        Label goal = new Label(
                "Enemies walk along the dirt road toward your castle.\n"
                        + "Build towers on the grass to stop them. Survive all 10 waves to win!");
        goal.getStyleClass().add("howto-text");
        goal.setWrapText(true);

        Label towers = new Label(
                "TOWERS\n"
                        + "Arrow ($50) - fast, one enemy\n"
                        + "Cannon ($100) - area damage\n"
                        + "Ice ($80) - slows enemies\n"
                        + "Click a tower to upgrade\n"
                        + "(max Lv 3) or sell it.");
        towers.getStyleClass().add("howto-text");

        Label enemies = new Label(
                "ENEMIES\n"
                        + "Fast - resists ice slow\n"
                        + "Tank - armor reduces every hit\n"
                        + "Splitter - splits into 2 mini slimes\n"
                        + "Healer - heals enemies around it\n"
                        + "Shield - blocks arrows until the\n"
                        + "   shield is broken by cannon/ice\n"
                        + "Boss - wave 10: armor, regeneration\n"
                        + "   and a shield that returns at 50% HP");
        enemies.getStyleClass().add("howto-text");

        Label special = new Label(
                "SPECIAL RULES\n"
                        + "ALLIANCE: a tower next to other tower\n"
                        + "types gets +8% damage per type.\n"
                        + "SHATTER: cannonballs deal 1.5x damage\n"
                        + "to enemies slowed by ice.\n"
                        + "No towers on the stone yard\n"
                        + "in front of the castle.\n"
                        + "EVENTS: each wave may bring Rush, Fog,\n"
                        + "Armored or Gold Rush.");
        special.getStyleClass().add("howto-text");

        javafx.scene.layout.HBox columns = new javafx.scene.layout.HBox(26, towers, enemies, special);
        columns.setAlignment(Pos.CENTER);

        Label keys = new Label("Keys:  1/2/3 choose tower   SPACE start wave   U upgrade   S sell   P pause   R restart   ESC cancel   F full screen");
        keys.getStyleClass().add("howto-keys");

        Button back = createButton("Back");
        back.setOnAction(e -> {
            soundManager.playClick();
            showPanel(null);
        });

        VBox box = new VBox(12, heading, goal, columns, keys, back);
        box.setAlignment(Pos.CENTER);
        box.getStyleClass().add("menu-box");
        box.setMaxSize(980, 450);
        return box;
    }

    /** Draws a simple landscape with a castle. */
    private void drawBackground(GraphicsContext gc) {
        double w = Main.WINDOW_WIDTH;
        double h = Main.WINDOW_HEIGHT;
        String[] sky = {"#1e3799", "#2850a8", "#3c6cc0", "#5a8bd6", "#7fa8e6", "#a7c7f2"};
        double band = h * 0.7 / sky.length;
        for (int i = 0; i < sky.length; i++) {
            gc.setFill(Color.web(sky[i]));
            gc.fillRect(0, i * band, w, band + 1);
        }
        gc.setFill(Color.web("#fff6c2"));
        gc.fillOval(w - 170, 50, 70, 70);

        gc.setFill(Color.web("#3d8b3d"));
        gc.fillOval(-120, h * 0.55, 600, 300);
        gc.setFill(Color.web("#2f7a2f"));
        gc.fillOval(w - 520, h * 0.58, 700, 300);
        gc.setFill(Color.web("#256325"));
        gc.fillRect(0, h * 0.8, w, h * 0.2);

        // castle
        double cx = w - 230;
        double base = h * 0.8;
        gc.setFill(Color.web("#5d5d6e"));
        gc.fillRect(cx, base - 120, 160, 120);
        gc.fillRect(cx - 30, base - 170, 50, 170);
        gc.fillRect(cx + 140, base - 170, 50, 170);
        for (int i = 0; i < 4; i++) {
            gc.fillRect(cx - 30 + i * 14, base - 182, 9, 14);
            gc.fillRect(cx + 140 + i * 14, base - 182, 9, 14);
            gc.fillRect(cx + 10 + i * 40, base - 132, 18, 14);
        }
        gc.setFill(Color.web("#3b2a1a"));
        gc.fillRoundRect(cx + 55, base - 60, 50, 60, 40, 40);
        gc.setFill(Color.web("#c0392b"));
        gc.fillPolygon(new double[]{cx - 5, cx - 5, cx + 25}, new double[]{base - 215, base - 195, base - 205}, 3);
        gc.fillPolygon(new double[]{cx + 165, cx + 165, cx + 195}, new double[]{base - 215, base - 195, base - 205}, 3);
        gc.setStroke(Color.web("#222"));
        gc.setLineWidth(2);
        gc.strokeLine(cx - 5, base - 215, cx - 5, base - 170);
        gc.strokeLine(cx + 165, base - 215, cx + 165, base - 170);
    }
}
