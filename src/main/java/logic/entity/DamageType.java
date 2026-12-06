package logic.entity;

/**
 * Where damage comes from. Some enemies react differently to each type
 * (for example a shield blocks arrows but not explosions).
 */
public enum DamageType {
    /** Arrow Tower. */
    ARROW,
    /** Cannon Tower. */
    EXPLOSION,
    /** Ice Tower. */
    ICE
}
