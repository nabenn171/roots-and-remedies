package dev.rootsandremedies.item;

import dev.rootsandremedies.registry.ModMobEffects;

public final class EmberSalveItem extends EnvironmentalSalveItem {
    public static final int EFFECT_DURATION_TICKS = 1_800;

    public EmberSalveItem(Properties properties) {
        super(
                properties,
                ModMobEffects.EMBER_SALVE,
                EFFECT_DURATION_TICKS,
                "tooltip.rootsandremedies.ember_salve.protection",
                "tooltip.rootsandremedies.ember_salve.limitation",
                "tooltip.rootsandremedies.ember_salve.duration"
        );
    }
}
