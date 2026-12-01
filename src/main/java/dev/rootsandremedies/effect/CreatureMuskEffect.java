package dev.rootsandremedies.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/** Marker effect shared by the two player-specific creature-avoidance musks. */
public final class CreatureMuskEffect extends MobEffect {
    public CreatureMuskEffect(int color) {
        super(MobEffectCategory.BENEFICIAL, color);
    }
}
