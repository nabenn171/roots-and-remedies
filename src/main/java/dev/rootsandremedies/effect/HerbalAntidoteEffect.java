package dev.rootsandremedies.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/** Visible persistent remedy marker; venom prevention is handled at application time. */
public final class HerbalAntidoteEffect extends MobEffect {
    public HerbalAntidoteEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x69A843);
    }
}
