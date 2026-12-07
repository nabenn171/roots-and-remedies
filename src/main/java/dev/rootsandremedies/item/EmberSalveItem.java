package dev.rootsandremedies.item;

import dev.rootsandremedies.registry.ModMobEffects;
import dev.rootsandremedies.enhancement.PreparationValues;

public final class EmberSalveItem extends EnvironmentalSalveItem {
    public static final int EFFECT_DURATION_TICKS = PreparationValues.EMBER_BASE_DURATION;
    public static final int ENHANCED_EFFECT_DURATION_TICKS = PreparationValues.EMBER_ENHANCED_DURATION;

    public EmberSalveItem(Properties properties) {
        super(
                properties,
                ModMobEffects.EMBER_SALVE,
                EFFECT_DURATION_TICKS,
                ENHANCED_EFFECT_DURATION_TICKS,
                "tooltip.rootsandremedies.ember_salve.protection",
                "tooltip.rootsandremedies.ember_salve.limitation",
                "tooltip.rootsandremedies.ember_salve.duration"
        );
    }
}
