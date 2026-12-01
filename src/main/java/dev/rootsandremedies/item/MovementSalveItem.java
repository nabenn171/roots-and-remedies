package dev.rootsandremedies.item;

import dev.rootsandremedies.registry.ModMobEffects;

public final class MovementSalveItem extends EnvironmentalSalveItem {
    public static final int EFFECT_DURATION_TICKS = 2_400;

    public MovementSalveItem(Properties properties) {
        super(
                properties,
                ModMobEffects.MOVEMENT_SALVE,
                EFFECT_DURATION_TICKS,
                "tooltip.rootsandremedies.movement_salve.protection",
                null,
                "tooltip.rootsandremedies.movement_salve.duration"
        );
    }
}
