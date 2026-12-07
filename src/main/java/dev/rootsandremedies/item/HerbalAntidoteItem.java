package dev.rootsandremedies.item;

import dev.rootsandremedies.effect.PersistentRemedyManager;
import dev.rootsandremedies.enhancement.EnhancementHelper;
import dev.rootsandremedies.enhancement.PreparationValues;
import dev.rootsandremedies.registry.ModMobEffects;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;

public final class HerbalAntidoteItem extends MultiDosePreparationItem {
    public static final int APPLICATION_DURATION_TICKS = 32;
    public static final int EFFECT_DURATION_TICKS = PreparationValues.HERBAL_ANTIDOTE_BASE_DURATION;
    public static final int ENHANCED_EFFECT_DURATION_TICKS = PreparationValues.HERBAL_ANTIDOTE_ENHANCED_DURATION;

    public HerbalAntidoteItem(Properties properties) {
        super(properties, APPLICATION_DURATION_TICKS, UseAnim.DRINK);
    }

    @Override
    protected boolean canApply(ItemStack stack, Player player) {
        return true;
    }

    @Override
    protected boolean applyTreatment(ItemStack stack, Player player) {
        PersistentRemedyManager.apply(player, ModMobEffects.HERBAL_ANTIDOTE,
                EnhancementHelper.isEnhanced(stack) ? ENHANCED_EFFECT_DURATION_TICKS : EFFECT_DURATION_TICKS);
        return true;
    }

    @Override
    protected void appendDescriptionTooltip(ItemStack stack, List<Component> tooltip) {
        tooltip.add(Component.translatable("tooltip.rootsandremedies.herbal_antidote.protection")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(EnhancementHelper.duration(stack, EFFECT_DURATION_TICKS, ENHANCED_EFFECT_DURATION_TICKS));
    }
}
