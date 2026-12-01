package dev.rootsandremedies.item;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;

/** Shared successful-consumption behavior for stackable single-use preparations. */
public abstract class SingleUsePreparationItem extends PreparationItem {
    protected SingleUsePreparationItem(Properties properties, int applicationDuration, UseAnim useAnimation) {
        super(properties, applicationDuration, useAnimation);
    }

    @Override
    protected final ItemStack finishSuccessfulApplication(ItemStack stack, Player player) {
        return ContainerReturnHelper.consumeOne(stack, player, getReturnedContainer());
    }

    protected ItemStack getReturnedContainer() {
        return ItemStack.EMPTY;
    }
}
