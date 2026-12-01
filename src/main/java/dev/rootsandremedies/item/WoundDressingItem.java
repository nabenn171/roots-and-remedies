package dev.rootsandremedies.item;

import dev.rootsandremedies.effect.HealingTreatmentEffect;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public final class WoundDressingItem extends HealingPreparationItem {
    public static final int APPLICATION_DURATION_TICKS = 40;
    public static final int HEALING_DURATION_TICKS = 200;

    public WoundDressingItem(Properties properties) {
        super(
                properties,
                APPLICATION_DURATION_TICKS,
                HEALING_DURATION_TICKS,
                HealingTreatmentEffect.WOUND_DRESSING_AMPLIFIER
        );
    }

    @Override
    protected void appendDescriptionTooltip(ItemStack stack, List<Component> tooltip) {
        tooltip.add(Component.translatable("tooltip.rootsandremedies.wound_dressing.heals")
                .withStyle(ChatFormatting.GRAY));
    }
}
