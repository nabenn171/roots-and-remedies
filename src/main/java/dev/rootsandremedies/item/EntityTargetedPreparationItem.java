package dev.rootsandremedies.item;

import dev.rootsandremedies.enhancement.EnhancementHelper;
import net.minecraft.network.chat.Component;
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
        ItemStack stack = player.getItemInHand(hand);
        if (!canApply(stack, player, target)) {
            return false;
        }

        if (player.level().isClientSide) {
            return true;
        }

        if (!applyTreatment(stack, player, target)) {
            return false;
        }

        finishSuccessfulApplication(player, hand);
        return true;
    }

    @Override
    public Component getName(ItemStack stack) {
        Component baseName = super.getName(stack);
        return EnhancementHelper.isEnhanced(stack) ? EnhancementHelper.enhancedName(baseName) : baseName;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return EnhancementHelper.isEnhanced(stack) || super.isFoil(stack);
    }

    protected abstract boolean canApply(ItemStack stack, Player player, LivingEntity target);

    protected abstract boolean applyTreatment(ItemStack stack, Player player, LivingEntity target);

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
