package dev.rootsandremedies.event;

import dev.rootsandremedies.registry.ModMobEffects;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.living.LivingBreatheEvent;

/** Server-authoritative behavior hooks for exploration preparations. */
public final class ExplorationRemedyEvents {
    private static final String DIVERS_TONIC_SKIP_NEXT = "rootsandremedies:divers_tonic_skip_next";

    private ExplorationRemedyEvents() {
    }

    public static void onLivingBreathe(LivingBreatheEvent event) {
        if (!(event.getEntity() instanceof Player player)
                || player.level().isClientSide
                || !player.hasEffect(ModMobEffects.DIVERS_TONIC)
                || event.canBreathe()
                || event.getConsumeAirAmount() <= 0
                || player.getAirSupply() <= 0) {
            return;
        }

        // NeoForge supplies the amount remaining after vanilla Respiration/Oxygen Bonus logic.
        // Alternate only those actual one-point consumption opportunities for an exact 50%
        // long-run reduction without changing maximum air, refill behavior, or drowning cadence.
        CompoundTag persistentData = player.getPersistentData();
        boolean skipThisConsumption = persistentData.getBoolean(DIVERS_TONIC_SKIP_NEXT);
        persistentData.putBoolean(DIVERS_TONIC_SKIP_NEXT, !skipThisConsumption);
        if (skipThisConsumption) {
            event.setConsumeAirAmount(0);
        }
    }
}
