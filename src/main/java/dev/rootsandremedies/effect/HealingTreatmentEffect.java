package dev.rootsandremedies.effect;

import dev.rootsandremedies.advancement.ModCriteria;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

/**
 * Hidden, mutually exclusive healing schedule shared by wraps and dressings.
 * Amplifiers select the four approved base/enhanced schedules.
 */
public final class HealingTreatmentEffect extends MobEffect {
    public static final int BASE_MEDICINAL_WRAP_AMPLIFIER = 0;
    public static final int ENHANCED_MEDICINAL_WRAP_AMPLIFIER = 1;
    public static final int BASE_WOUND_DRESSING_AMPLIFIER = 2;
    public static final int ENHANCED_WOUND_DRESSING_AMPLIFIER = 3;

    private static final int[] BASE_WRAP_PULSES = {51, 41, 31, 21, 11, 1};
    private static final int[] ENHANCED_WRAP_PULSES = {34, 28, 21, 14, 7, 1};

    public HealingTreatmentEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xD8C6A1);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int remainingDuration, int amplifier) {
        int[] pulses = amplifier == BASE_MEDICINAL_WRAP_AMPLIFIER
                ? BASE_WRAP_PULSES
                : amplifier == ENHANCED_MEDICINAL_WRAP_AMPLIFIER ? ENHANCED_WRAP_PULSES : null;
        if (pulses != null) {
            for (int pulseDuration : pulses) {
                if (remainingDuration == pulseDuration) {
                    return true;
                }
            }
            return false;
        }

        if (amplifier == BASE_WOUND_DRESSING_AMPLIFIER) {
            return remainingDuration >= 1 && remainingDuration <= 151 && (remainingDuration - 1) % 50 == 0;
        }
        return amplifier == ENHANCED_WOUND_DRESSING_AMPLIFIER
                && remainingDuration >= 1 && remainingDuration <= 166 && (remainingDuration - 1) % 33 == 0;
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity.isAlive() && entity.getHealth() < entity.getMaxHealth()) {
            float healthBefore = entity.getHealth();
            entity.heal(1.0F);
            if (entity.getHealth() > healthBefore && entity instanceof ServerPlayer player) {
                ModCriteria.PREPARATION_ACTION.get().trigger(player, ModCriteria.FIELD_MEDIC);
            }
        }
        return true;
    }
}
