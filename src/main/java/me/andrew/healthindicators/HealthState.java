package me.andrew.healthindicators;

/** Extra data copied from the player onto its render state each frame. */
public interface HealthState {
    void healthindicators$set(boolean show, float health, float maxHealth, float absorption);

    boolean healthindicators$show();

    float healthindicators$health();

    float healthindicators$maxHealth();

    float healthindicators$absorption();
}
