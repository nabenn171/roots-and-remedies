package dev.rootsandremedies.item;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Shared server-authoritative lifecycle for preparations applied directly to entities. */
public abstract class EntityTargetedPreparationItem extends Item {
    protected EntityTargetedPreparationItem(Properties properties) {
        super(properties);
    }

    public final boolean tryApply(Player player, LivingEntity target, InteractionHand hand) {
        if (!canApply(player, target)) {
            return false;
        }

        if (player.level().isClientSide) {
            return true;
        }

        if (!applyTreatment(player, target)) {
            return false;
        }

        finishSuccessfulApplication(player, hand);
        return true;
    }

    protected abstract boolean canApply(Player player, LivingEntity target);

    protected abstract boolean applyTreatment(Player player, LivingEntity target);

    protected abstract void finishSuccessfulApplication(Player player, InteractionHand hand);

    /** Consumes one held item and returns exactly one container in Survival. */
    protected final void consumeOneAndReturnContainer(Player player, InteractionHand hand, ItemStack container) {
        player.setItemInHand(
                hand,
                ContainerReturnHelper.consumeOne(player.getItemInHand(hand), player, container)
        );
    }

    /** Consumes one held item without creating a container in Survival. */
    protected final void consumeOne(Player player, InteractionHand hand) {
        player.setItemInHand(
                hand,
                ContainerReturnHelper.consumeOne(player.getItemInHand(hand), player, ItemStack.EMPTY)
        );
    }
}
