package application;

/**
 * Entry point for the exported JAR and for running from IntelliJ.
 * <p>
 * JavaFX refuses to start from a class that extends Application when JavaFX is on
 * the classpath instead of the module path. Starting from this plain class avoids
 * the "JavaFX runtime components are missing" error.
 */
public class Launcher {

    /**
     * @param args command line arguments
     */
    public static void main(String[] args) {
        Main.main(args);
    }
}
