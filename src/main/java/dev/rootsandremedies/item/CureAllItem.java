package dev.rootsandremedies.item;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.neoforged.neoforge.common.EffectCures;

public final class CureAllItem extends MultiDosePreparationItem {
    private static final int APPLICATION_DURATION_TICKS = 32;
    private static final float HEALING_AMOUNT = 2.0F;

    public CureAllItem(Properties properties) {
        super(properties, APPLICATION_DURATION_TICKS, UseAnim.DRINK);
    }

    @Override
    protected boolean canApply(Player player) {
        return player.getHealth() < player.getMaxHealth()
                || player.getActiveEffects().stream().anyMatch(effect -> effect.getCures().contains(EffectCures.MILK));
    }

    @Override
    protected boolean applyTreatment(Player player) {
        boolean removedEffect = player.removeEffectsCuredBy(EffectCures.MILK);
        boolean healed = player.getHealth() < player.getMaxHealth();
        if (healed) {
            player.heal(HEALING_AMOUNT);
        }
        return removedEffect || healed;
    }

    @Override
    protected void appendDescriptionTooltip(ItemStack stack, List<Component> tooltip) {
        tooltip.add(Component.translatable("tooltip.rootsandremedies.cure_all.cleanses").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.rootsandremedies.cure_all.beneficial_warning").withStyle(ChatFormatting.YELLOW));
        tooltip.add(Component.translatable("tooltip.rootsandremedies.cure_all.heals").withStyle(ChatFormatting.GRAY));
    }
}
