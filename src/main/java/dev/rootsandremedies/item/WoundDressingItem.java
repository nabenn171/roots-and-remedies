package dev.rootsandremedies.item;

import dev.rootsandremedies.effect.HealingTreatmentEffect;
import dev.rootsandremedies.enhancement.EnhancementHelper;
import dev.rootsandremedies.enhancement.PreparationValues;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public final class WoundDressingItem extends HealingPreparationItem {
    public static final int APPLICATION_DURATION_TICKS = 40;
    public static final int HEALING_DURATION_TICKS = PreparationValues.DRESSING_DURATION;

    public WoundDressingItem(Properties properties) {
        super(
                properties,
                APPLICATION_DURATION_TICKS,
                HEALING_DURATION_TICKS,
                HEALING_DURATION_TICKS,
                HealingTreatmentEffect.BASE_WOUND_DRESSING_AMPLIFIER,
                HealingTreatmentEffect.ENHANCED_WOUND_DRESSING_AMPLIFIER
        );
    }

    @Override
    protected void appendDescriptionTooltip(ItemStack stack, List<Component> tooltip) {
        int health = (int) (EnhancementHelper.isEnhanced(stack)
                ? PreparationValues.DRESSING_ENHANCED_HEAL : PreparationValues.DRESSING_BASE_HEAL);
        tooltip.add(EnhancementHelper.statistic(stack, Component.translatable(
                "tooltip.rootsandremedies.wound_dressing.heals_value", health, 10)));
    }
}
