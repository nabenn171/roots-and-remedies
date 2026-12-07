package dev.rootsandremedies.item;

import dev.rootsandremedies.registry.ModMobEffects;
import dev.rootsandremedies.enhancement.EnhancementHelper;
import dev.rootsandremedies.enhancement.PreparationValues;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;

public final class AnglersBaitItem extends PersistentSingleUsePreparationItem {
    public static final int APPLICATION_DURATION_TICKS = 20;
    public static final int EFFECT_DURATION_TICKS = PreparationValues.ANGLERS_BAIT_BASE_DURATION;
    public static final int ENHANCED_EFFECT_DURATION_TICKS = PreparationValues.ANGLERS_BAIT_ENHANCED_DURATION;

    public AnglersBaitItem(Properties properties) {
        super(
                properties,
                APPLICATION_DURATION_TICKS,
                UseAnim.BRUSH,
                ModMobEffects.ANGLERS_BAIT,
                EFFECT_DURATION_TICKS,
                ENHANCED_EFFECT_DURATION_TICKS,
                ItemStack.EMPTY,
                SoundEvents.HONEY_BLOCK_PLACE,
                1.15F
        );
    }

    @Override
    protected void appendDescriptionTooltip(ItemStack stack, List<Component> tooltip) {
        tooltip.add(Component.translatable("tooltip.rootsandremedies.anglers_bait.benefit")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.rootsandremedies.anglers_bait.limitation")
                .withStyle(ChatFormatting.YELLOW));
        tooltip.add(EnhancementHelper.duration(stack, EFFECT_DURATION_TICKS, ENHANCED_EFFECT_DURATION_TICKS));
    }
}
