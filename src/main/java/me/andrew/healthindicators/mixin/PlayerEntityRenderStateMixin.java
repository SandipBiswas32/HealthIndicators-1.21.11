package me.andrew.healthindicators.mixin;

import me.andrew.healthindicators.HealthState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(PlayerEntityRenderState.class)
public class PlayerEntityRenderStateMixin implements HealthState {
    @Unique private boolean show;
    @Unique private float health;
    @Unique private float maxHealth;
    @Unique private float absorption;

    @Override
    public void healthindicators$set(boolean show, float health, float maxHealth, float absorption) {
        this.show = show;
        this.health = health;
        this.maxHealth = maxHealth;
        this.absorption = absorption;
    }

    @Override
    public boolean healthindicators$show() {
        return show;
    }

    @Override
    public float healthindicators$health() {
        return health;
    }

    @Override
    public float healthindicators$maxHealth() {
        return maxHealth;
    }

    @Override
    public float healthindicators$absorption() {
        return absorption;
    }
}
