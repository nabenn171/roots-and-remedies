package dev.rootsandremedies.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/** Beneficial marker effect for player-bound exploration and utility preparations. */
public final class ExplorationRemedyEffect extends MobEffect {
    public ExplorationRemedyEffect(int color) {
        super(MobEffectCategory.BENEFICIAL, color);
    }
}
