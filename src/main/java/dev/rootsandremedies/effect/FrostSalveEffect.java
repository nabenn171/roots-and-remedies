package dev.rootsandremedies.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

/** Prevents freeze accumulation without changing powder-snow collision or movement. */
public final class FrostSalveEffect extends MobEffect {
    public FrostSalveEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x72CBE8);
    }

    @Override
    public void onEffectStarted(LivingEntity entity, int amplifier) {
        entity.setTicksFrozen(0);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int remainingDuration, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        entity.setTicksFrozen(0);
        return true;
    }
}
