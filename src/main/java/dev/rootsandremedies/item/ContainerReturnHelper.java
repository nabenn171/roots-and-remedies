package dev.rootsandremedies.item;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Shared successful-use consumption and container-return behavior. */
final class ContainerReturnHelper {
    private ContainerReturnHelper() {
    }

    static ItemStack consumeOne(ItemStack stack, Player player, ItemStack container) {
        if (player.hasInfiniteMaterials()) {
            return stack;
        }

        if (stack.getCount() == 1) {
            return container;
        }

        ItemStack remaining = stack.copyWithCount(stack.getCount() - 1);
        if (!container.isEmpty() && !player.getInventory().add(container)) {
            player.drop(container, false);
        }
        return remaining;
    }
}
