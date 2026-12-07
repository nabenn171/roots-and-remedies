package dev.rootsandremedies.enhancement;

import dev.rootsandremedies.registry.ModDataComponents;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Shared enhanced-state, naming, glint, and tooltip presentation. */
public final class EnhancementHelper {
    private EnhancementHelper() {
    }

    public static boolean isEnhanced(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.ENHANCED.get(), false);
    }

    public static ItemStack enhancedStack(Item item) {
        ItemStack stack = new ItemStack(item);
        stack.set(ModDataComponents.ENHANCED.get(), true);
        return stack;
    }

    public static Component enhancedName(Component baseName) {
        return Component.translatable("item.rootsandremedies.enhanced", baseName).withStyle(ChatFormatting.GOLD);
    }

    public static Component statistic(ItemStack stack, Component statistic) {
        return statistic.copy().withStyle(isEnhanced(stack) ? ChatFormatting.GREEN : ChatFormatting.GRAY);
    }

    public static void appendRefinement(ItemStack stack, List<Component> tooltip) {
        if (isEnhanced(stack)) {
            tooltip.add(Component.translatable("tooltip.rootsandremedies.enhanced.refined")
                    .withStyle(ChatFormatting.GOLD));
        }
    }

    public static Component duration(ItemStack stack, int baseTicks, int enhancedTicks) {
        int ticks = isEnhanced(stack) ? enhancedTicks : baseTicks;
        int totalSeconds = ticks / 20;
        return statistic(stack, Component.translatable(
                "tooltip.rootsandremedies.duration_value",
                "%d:%02d".formatted(totalSeconds / 60, totalSeconds % 60)
        ));
    }
}
