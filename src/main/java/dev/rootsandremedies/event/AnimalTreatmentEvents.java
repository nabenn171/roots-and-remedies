package dev.rootsandremedies.event;

import dev.rootsandremedies.item.EntityTargetedPreparationItem;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/** Intercepts valid targeted treatments before an animal's own right-click behavior. */
public final class AnimalTreatmentEvents {
    private AnimalTreatmentEvents() {
    }

    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        ItemStack heldStack = event.getEntity().getItemInHand(event.getHand());
        if (!(heldStack.getItem() instanceof EntityTargetedPreparationItem preparation)
                || !(event.getTarget() instanceof LivingEntity target)
                || !preparation.tryApply(event.getEntity(), target, event.getHand())) {
            return;
        }

        event.setCancellationResult(InteractionResult.sidedSuccess(event.getEntity().level().isClientSide));
        event.setCanceled(true);
    }
}
