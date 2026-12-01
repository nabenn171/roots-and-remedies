package dev.rootsandremedies.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/** Marker effect; player-specific acquisition range is handled by TargetingConditionsMixin. */
public final class CarrionBalmEffect extends MobEffect {
    public CarrionBalmEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x6F5A2E);
    }
}
