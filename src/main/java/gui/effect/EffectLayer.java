package gui.effect;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import javafx.scene.canvas.GraphicsContext;
import logic.game.VisualEffect;

/**
 * Keeps every running effect, turns visual events from the game logic into
 * effects, and updates and draws them.
 */
public class EffectLayer {

    private final List<Effect> effects = new ArrayList<>();
    private final Random random = new Random();

    /**
     * Creates the effects for one event from the game logic.
     *
     * @param event what happened
     */
    public void show(VisualEffect event) {
        double x = event.x();
        double y = event.y();
        switch (event.type()) {
            case ENEMY_DIED -> {
                effects.add(new ParticleBurst(x, y, 10, 120, 260, event.color(), random));
                effects.add(new FloatingText(x, y, "+$" + event.value(), "#ffd43b"));
            }
            case EXPLOSION -> {
                effects.add(new ExplosionRing(x, y, event.size(), event.color()));
                effects.add(new ParticleBurst(x, y, 8, 90, 200, "#495057", random));
            }
            case SHATTER -> {
                effects.add(new ExplosionRing(x, y, event.size(), event.color()));
                effects.add(new ParticleBurst(x, y, 16, 170, 150, "#e7f5ff", random));
                effects.add(new FloatingText(x, y - 10, "SHATTER!", "#74c0fc"));
            }
            case FROST -> effects.add(new ParticleBurst(x, y, 5, 50, 0, event.color(), random));
            case BASE_DAMAGED -> effects.add(new FloatingText(x - 30, y, "-" + event.value() + " ♥", "#ff6b6b"));
            case BOSS_SHIELD -> {
                effects.add(new ExplosionRing(x, y, 60, event.color()));
                effects.add(new FloatingText(x, y - 20, "SHIELD UP!", event.color()));
            }
            case TOWER_BUILT -> effects.add(new ParticleBurst(x, y + 12, 12, 70, -40, event.color(), random));
            default -> {
                // nothing to show
            }
        }
    }

    /**
     * @param dt seconds since the last frame
     */
    public void update(double dt) {
        for (Effect e : effects) {
            e.update(dt);
        }
        effects.removeIf(Effect::isFinished);
    }

    /**
     * Draws every effect (polymorphism: each effect draws itself).
     *
     * @param gc graphics context
     */
    public void render(GraphicsContext gc) {
        for (Effect e : effects) {
            e.render(gc);
        }
    }
}
