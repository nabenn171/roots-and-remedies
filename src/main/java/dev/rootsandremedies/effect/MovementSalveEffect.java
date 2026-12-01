package dev.rootsandremedies.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/** Marker effect; block-specific movement handling is applied by narrow mixins. */
public final class MovementSalveEffect extends MobEffect {
    public MovementSalveEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x36A69A);
    }
}
