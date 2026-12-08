package dev.rootsandremedies.event;

import dev.rootsandremedies.advancement.ModCriteria;
import dev.rootsandremedies.registry.ModMobEffects;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.entity.player.ItemFishedEvent;

/** Outcome-based events which do not already pass through a preparation item completion method. */
public final class AdvancementEvents {
    private AdvancementEvents() {
    }

    public static void onItemFished(ItemFishedEvent event) {
        if (!event.isCanceled()
                && !event.getDrops().isEmpty()
                && event.getEntity() instanceof ServerPlayer player
                && player.hasEffect(ModMobEffects.ANGLERS_BAIT)) {
            ModCriteria.PREPARATION_ACTION.get().trigger(player, ModCriteria.FISHING_CATCH);
        }
    }
}
