package dev.rootsandremedies.item;

import dev.rootsandremedies.registry.ModMobEffects;
import dev.rootsandremedies.enhancement.PreparationValues;

public final class MovementSalveItem extends EnvironmentalSalveItem {
    public static final int EFFECT_DURATION_TICKS = PreparationValues.MOVEMENT_BASE_DURATION;
    public static final int ENHANCED_EFFECT_DURATION_TICKS = PreparationValues.MOVEMENT_ENHANCED_DURATION;

    public MovementSalveItem(Properties properties) {
        super(
                properties,
                ModMobEffects.MOVEMENT_SALVE,
                EFFECT_DURATION_TICKS,
                ENHANCED_EFFECT_DURATION_TICKS,
                "tooltip.rootsandremedies.movement_salve.protection",
                null,
                "tooltip.rootsandremedies.movement_salve.duration"
        );
    }
}
