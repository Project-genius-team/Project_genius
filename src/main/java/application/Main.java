package application;

import gui.GamePane;
import gui.MenuPane;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import logic.game.Level;
import sound.SoundManager;

/**
 * JavaFX application. Owns the window and switches between the menu and the game.
 * <p>
 * The game is designed at a fixed size (1008 x 480). In full screen or when the
 * window is resized, the screen is scaled up to fit and the leftover space is
 * filled with black bars, so the layout never breaks.
 */
public class Main extends Application {

    public static final int WINDOW_WIDTH = 1008;
    public static final int WINDOW_HEIGHT = 480;

    private Stage stage;
    private final StackPane container = new StackPane();
    private Region currentScreen;
    private GamePane currentGame;
    private final SoundManager soundManager = new SoundManager();

    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;
        stage.setTitle("Kingdom Guard - Tower Defense");

        container.setStyle("-fx-background-color: black;");
        Scene scene = new Scene(container, WINDOW_WIDTH, WINDOW_HEIGHT);
        scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());
        scene.widthProperty().addListener((obs, oldValue, newValue) -> updateScale());
        scene.heightProperty().addListener((obs, oldValue, newValue) -> updateScale());

        // Press F at any time to switch between full screen and window.
        scene.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (e.getCode() == KeyCode.F) {
                stage.setFullScreen(!stage.isFullScreen());
                e.consume();
            }
        });
        // ESC is used in the game to cancel a selection, so it should not leave full screen.
        stage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);
        stage.setFullScreenExitHint("Press F to exit full screen");

        stage.setScene(scene);
        // the window's close button exits the same way as the Exit button
        stage.setOnCloseRequest(e -> {
            e.consume();
            exitGame();
        });
        showMenu();
        stage.setFullScreen(true);
        stage.show();
        soundManager.playBackgroundMusic();
    }

    /** Shows the main menu and stops any running game. */
    public void showMenu() {
        stopCurrentGame();
        setScreen(new MenuPane(this, soundManager));
    }

    /**
     * Starts a brand new game on a level.
     *
     * @param level level to play
     */
    public void showGame(Level level) {
        stopCurrentGame();
        currentGame = new GamePane(this, soundManager, level);
        setScreen(currentGame);
        currentGame.startLoop();
        currentGame.requestFocus();
    }

    private void stopCurrentGame() {
        if (currentGame != null) {
            currentGame.stopLoop();
            currentGame = null;
        }
    }

    /** Puts a screen in the middle of the window at its designed size, then scales it. */
    private void setScreen(Region screen) {
        screen.setMinSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        screen.setPrefSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        screen.setMaxSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        currentScreen = screen;
        container.getChildren().setAll(screen);
        updateScale();
    }

    /** Scales the current screen so it fits the window while keeping its shape. */
    private void updateScale() {
        if (currentScreen == null || stage.getScene() == null) {
            return;
        }
        double scale = Math.min(stage.getScene().getWidth() / WINDOW_WIDTH,
                stage.getScene().getHeight() / WINDOW_HEIGHT);
        currentScreen.setScaleX(scale);
        currentScreen.setScaleY(scale);
    }

    /**
     * Closes the game completely: stops the game loop and all sounds, leaves
     * full screen (exiting from full screen can hang on macOS), then ends the program.
     */
    public void exitGame() {
        stopCurrentGame();
        soundManager.shutdown();
        stage.setFullScreen(false);
        Platform.exit();
        System.exit(0);
    }

    @Override
    public void stop() {
        stopCurrentGame();
        soundManager.shutdown();
    }

    /**
     * @param args command line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }
}
