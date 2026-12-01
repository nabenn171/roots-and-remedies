package dev.rootsandremedies.item;

import dev.rootsandremedies.effect.HealingTreatmentEffect;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.ItemStack;

public final class MedicinalWrapItem extends HealingPreparationItem {
    public static final int APPLICATION_DURATION_TICKS = 20;
    public static final int HEALING_DURATION_TICKS = 40;
    public static final float FOOD_RESERVE_COST = 3.0F;

    public MedicinalWrapItem(Properties properties) {
        super(
                properties,
                APPLICATION_DURATION_TICKS,
                HEALING_DURATION_TICKS,
                HealingTreatmentEffect.MEDICINAL_WRAP_AMPLIFIER
        );
    }

    @Override
    protected boolean hasApplicationResources(Player player) {
        FoodData foodData = player.getFoodData();
        return foodData.getSaturationLevel() + foodData.getFoodLevel() >= FOOD_RESERVE_COST;
    }

    @Override
    protected void consumeApplicationResources(Player player) {
        FoodData foodData = player.getFoodData();
        float saturationCost = Math.min(foodData.getSaturationLevel(), FOOD_RESERVE_COST);
        foodData.setSaturation(foodData.getSaturationLevel() - saturationCost);

        float remainingCost = FOOD_RESERVE_COST - saturationCost;
        if (remainingCost > 0.0F) {
            // Hunger is integer-valued. After exhausting fractional saturation,
            // round the remaining charge up so the treatment never undercharges.
            int hungerCost = (int) Math.ceil(remainingCost - 1.0E-5F);
            foodData.setFoodLevel(Math.max(0, foodData.getFoodLevel() - hungerCost));
        }
    }

    @Override
    protected void appendDescriptionTooltip(ItemStack stack, List<Component> tooltip) {
        tooltip.add(Component.translatable("tooltip.rootsandremedies.medicinal_wrap.heals")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.rootsandremedies.medicinal_wrap.cost")
                .withStyle(ChatFormatting.YELLOW));
    }
}
