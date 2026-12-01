package dev.rootsandremedies.item;

import dev.rootsandremedies.effect.PersistentRemedyManager;
import dev.rootsandremedies.registry.ModMobEffects;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;

public final class HerbalAntidoteItem extends MultiDosePreparationItem {
    public static final int APPLICATION_DURATION_TICKS = 32;
    public static final int EFFECT_DURATION_TICKS = 2_400;

    public HerbalAntidoteItem(Properties properties) {
        super(properties, APPLICATION_DURATION_TICKS, UseAnim.DRINK);
    }

    @Override
    protected boolean canApply(Player player) {
        return true;
    }

    @Override
    protected boolean applyTreatment(Player player) {
        PersistentRemedyManager.apply(player, ModMobEffects.HERBAL_ANTIDOTE, EFFECT_DURATION_TICKS);
        return true;
    }

    @Override
    protected void appendDescriptionTooltip(ItemStack stack, List<Component> tooltip) {
        tooltip.add(Component.translatable("tooltip.rootsandremedies.herbal_antidote.protection")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.rootsandremedies.herbal_antidote.duration")
                .withStyle(ChatFormatting.GRAY));
    }
}
