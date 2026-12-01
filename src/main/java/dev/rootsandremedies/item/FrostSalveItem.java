package dev.rootsandremedies.item;

import dev.rootsandremedies.registry.ModMobEffects;

public final class FrostSalveItem extends EnvironmentalSalveItem {
    public static final int EFFECT_DURATION_TICKS = 3_000;

    public FrostSalveItem(Properties properties) {
        super(
                properties,
                ModMobEffects.FROST_SALVE,
                EFFECT_DURATION_TICKS,
                "tooltip.rootsandremedies.frost_salve.protection",
                null,
                "tooltip.rootsandremedies.frost_salve.duration"
        );
    }
}
