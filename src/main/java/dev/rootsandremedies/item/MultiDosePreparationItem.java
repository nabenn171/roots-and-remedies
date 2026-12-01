package dev.rootsandremedies.item;

import dev.rootsandremedies.registry.ModDataComponents;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.UseAnim;

/** Shared three-dose container behavior for all planned multi-dose preparations. */
public abstract class MultiDosePreparationItem extends PreparationItem {
    public static final int MAX_DOSES = 3;

    protected MultiDosePreparationItem(Properties properties, int applicationDuration, UseAnim useAnimation) {
        super(properties, applicationDuration, useAnimation);
    }

    public static int getRemainingDoses(ItemStack stack) {
        return Mth.clamp(stack.getOrDefault(ModDataComponents.REMAINING_DOSES.get(), MAX_DOSES), 1, MAX_DOSES);
    }

    /**
     * Returns 0 for a full container, 0.5 for two doses, and 1 for one dose.
     * This value is consumed by the client-only item model predicate.
     */
    public static float getDoseModelState(ItemStack stack) {
        return (float) (MAX_DOSES - getRemainingDoses(stack)) / (MAX_DOSES - 1);
    }

    @Override
    protected final ItemStack finishSuccessfulApplication(ItemStack stack, Player player) {
        if (player.hasInfiniteMaterials()) {
            return stack;
        }

        int remainingDoses = getRemainingDoses(stack);
        if (remainingDoses > 1) {
            // LivingEntity.completeUsingItem replaces the held slot only when the
            // returned stack is a different object. Return a component-preserving
            // copy so the new dose count follows that explicit inventory sync path.
            ItemStack updatedStack = stack.copy();
            updatedStack.set(ModDataComponents.REMAINING_DOSES.get(), remainingDoses - 1);
            return updatedStack;
        }

        return new ItemStack(getEmptyContainer());
    }

    /** The empty vessel returned after the final dose. Bottled remedies use glass by default. */
    protected Item getEmptyContainer() {
        return Items.GLASS_BOTTLE;
    }

    @Override
    protected final void appendUsageTooltip(ItemStack stack, List<Component> tooltip) {
        tooltip.add(Component.translatable(
                "tooltip.rootsandremedies.remaining_doses",
                getRemainingDoses(stack),
                MAX_DOSES
        ).withStyle(ChatFormatting.GRAY));
    }
}
