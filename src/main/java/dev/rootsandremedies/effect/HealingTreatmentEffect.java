package dev.rootsandremedies.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

/**
 * Hidden, mutually exclusive healing schedule shared by wraps and dressings.
 * Amplifier zero is the six-pulse, 40-tick wrap schedule; amplifier one is the
 * four-pulse, 200-tick dressing schedule.
 */
public final class HealingTreatmentEffect extends MobEffect {
    public static final int MEDICINAL_WRAP_AMPLIFIER = 0;
    public static final int WOUND_DRESSING_AMPLIFIER = 1;

    private static final int[] WRAP_PULSE_DURATIONS = {34, 28, 21, 14, 7, 1};

    public HealingTreatmentEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xD8C6A1);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int remainingDuration, int amplifier) {
        if (amplifier == MEDICINAL_WRAP_AMPLIFIER) {
            for (int pulseDuration : WRAP_PULSE_DURATIONS) {
                if (remainingDuration == pulseDuration) {
                    return true;
                }
            }
            return false;
        }

        return amplifier == WOUND_DRESSING_AMPLIFIER
                && remainingDuration >= 1
                && remainingDuration <= 151
                && (remainingDuration - 1) % 50 == 0;
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity.isAlive() && entity.getHealth() < entity.getMaxHealth()) {
            entity.heal(1.0F);
        }
        return true;
    }
}
