package logic.interfaces;

import logic.game.GameEvent;

/**
 * Receives notifications when something happens in the game (Observer pattern).
 * <p>
 * The game logic does not know about sound or the screen. It only announces
 * events, and the GUI or the sound manager decide how to react. This keeps the
 * logic independent from JavaFX so it can be tested with JUnit.
 */
public interface GameEventListener {

    /**
     * Called by the game logic when an event happens.
     *
     * @param event what happened
     */
    void onGameEvent(GameEvent event);

    /**
     * Called when something should be shown on screen for a moment (explosion,
     * floating money...). Optional: the default does nothing, so listeners that
     * only care about sounds do not need to implement it.
     *
     * @param effect what to show and where
     */
    default void onVisualEffect(logic.game.VisualEffect effect) {
        // ignored by default
    }
}
