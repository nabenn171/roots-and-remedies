package dev.rootsandremedies.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/** Marker effect; the locked natural-fuse policy is handled by CreeperMixin. */
public final class CreeperMuskEffect extends MobEffect {
    public CreeperMuskEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x496B4A);
    }
}
