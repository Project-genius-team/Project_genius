package logic.interfaces;

import java.util.List;

import logic.entity.enemy.Enemy;
import logic.entity.projectile.Projectile;

/**
 * An object that is able to attack enemies (all towers).
 */
public interface Attackable {

    /**
     * Chooses which enemy to shoot.
     *
     * @param enemies all enemies currently on the map
     * @return the chosen enemy, or {@code null} if none is in range
     */
    Enemy findTarget(List<? extends Enemy> enemies);

    /** @return {@code true} when the attack cooldown has finished */
    boolean isReady();

    /**
     * Fires at the target.
     *
     * @param target enemy to attack
     * @return the projectile that was created
     */
    Projectile shoot(Enemy target);
}
