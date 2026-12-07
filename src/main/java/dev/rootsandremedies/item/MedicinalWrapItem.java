package dev.rootsandremedies.item;

import dev.rootsandremedies.effect.HealingTreatmentEffect;
import dev.rootsandremedies.enhancement.EnhancementHelper;
import dev.rootsandremedies.enhancement.PreparationValues;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.ItemStack;

public final class MedicinalWrapItem extends HealingPreparationItem {
    public static final int APPLICATION_DURATION_TICKS = 20;
    public static final int HEALING_DURATION_TICKS = PreparationValues.WRAP_BASE_DURATION;
    public static final int ENHANCED_HEALING_DURATION_TICKS = PreparationValues.WRAP_ENHANCED_DURATION;
    public static final float FOOD_RESERVE_COST = PreparationValues.WRAP_BASE_FOOD_COST;
    public static final float ENHANCED_FOOD_RESERVE_COST = PreparationValues.WRAP_ENHANCED_FOOD_COST;

    public MedicinalWrapItem(Properties properties) {
        super(
                properties,
                APPLICATION_DURATION_TICKS,
                HEALING_DURATION_TICKS,
                ENHANCED_HEALING_DURATION_TICKS,
                HealingTreatmentEffect.BASE_MEDICINAL_WRAP_AMPLIFIER,
                HealingTreatmentEffect.ENHANCED_MEDICINAL_WRAP_AMPLIFIER
        );
    }

    @Override
    protected boolean hasApplicationResources(ItemStack stack, Player player) {
        FoodData foodData = player.getFoodData();
        return foodData.getSaturationLevel() + foodData.getFoodLevel() >= cost(stack);
    }

    @Override
    protected void consumeApplicationResources(ItemStack stack, Player player) {
        FoodData foodData = player.getFoodData();
        float cost = cost(stack);
        float saturationCost = Math.min(foodData.getSaturationLevel(), cost);
        foodData.setSaturation(foodData.getSaturationLevel() - saturationCost);

        float remainingCost = cost - saturationCost;
        if (remainingCost > 0.0F) {
            // Hunger is integer-valued. After exhausting fractional saturation,
            // round the remaining charge up so the treatment never undercharges.
            int hungerCost = (int) Math.ceil(remainingCost - 1.0E-5F);
            foodData.setFoodLevel(Math.max(0, foodData.getFoodLevel() - hungerCost));
        }
    }

    @Override
    protected void appendDescriptionTooltip(ItemStack stack, List<Component> tooltip) {
        int seconds = (EnhancementHelper.isEnhanced(stack)
                ? ENHANCED_HEALING_DURATION_TICKS : HEALING_DURATION_TICKS) / 20;
        tooltip.add(EnhancementHelper.statistic(stack, Component.translatable(
                "tooltip.rootsandremedies.medicinal_wrap.heals_value", 6, seconds)));
        tooltip.add(EnhancementHelper.statistic(stack, Component.translatable(
                "tooltip.rootsandremedies.medicinal_wrap.cost_value", (int) cost(stack))));
    }

    private static float cost(ItemStack stack) {
        return EnhancementHelper.isEnhanced(stack) ? ENHANCED_FOOD_RESERVE_COST : FOOD_RESERVE_COST;
    }
}
