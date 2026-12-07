package dev.rootsandremedies.item;

import dev.rootsandremedies.registry.ModMobEffects;
import dev.rootsandremedies.enhancement.PreparationValues;

public final class FrostSalveItem extends EnvironmentalSalveItem {
    public static final int EFFECT_DURATION_TICKS = PreparationValues.FROST_BASE_DURATION;
    public static final int ENHANCED_EFFECT_DURATION_TICKS = PreparationValues.FROST_ENHANCED_DURATION;

    public FrostSalveItem(Properties properties) {
        super(
                properties,
                ModMobEffects.FROST_SALVE,
                EFFECT_DURATION_TICKS,
                ENHANCED_EFFECT_DURATION_TICKS,
                "tooltip.rootsandremedies.frost_salve.protection",
                null,
                "tooltip.rootsandremedies.frost_salve.duration"
        );
    }
}
