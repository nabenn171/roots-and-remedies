package dev.rootsandremedies.item;

import dev.rootsandremedies.effect.PersistentRemedyManager;
import dev.rootsandremedies.enhancement.EnhancementHelper;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;

/** Shared three-dose application behavior for creature musks and repellents. */
public final class CreatureAvoidanceMuskItem extends MultiDosePreparationItem {
    public static final int APPLICATION_DURATION_TICKS = 20;
    private final Holder<MobEffect> effect;
    private final int baseEffectDurationTicks;
    private final int enhancedEffectDurationTicks;
    private final String tooltipPrefix;

    public CreatureAvoidanceMuskItem(
            Properties properties,
            Holder<MobEffect> effect,
            int baseEffectDurationTicks,
            int enhancedEffectDurationTicks,
            String tooltipPrefix
    ) {
        super(properties, APPLICATION_DURATION_TICKS, UseAnim.BRUSH);
        this.effect = effect;
        this.baseEffectDurationTicks = baseEffectDurationTicks;
        this.enhancedEffectDurationTicks = enhancedEffectDurationTicks;
        this.tooltipPrefix = tooltipPrefix;
    }

    @Override
    protected boolean canApply(ItemStack stack, Player player) {
        return true;
    }

    @Override
    protected boolean applyTreatment(ItemStack stack, Player player) {
        PersistentRemedyManager.apply(player, this.effect, EnhancementHelper.isEnhanced(stack)
                ? this.enhancedEffectDurationTicks : this.baseEffectDurationTicks);
        player.level().playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                SoundEvents.HONEY_BLOCK_PLACE,
                SoundSource.PLAYERS,
                0.5F,
                0.8F
        );
        return true;
    }

    @Override
    protected void appendDescriptionTooltip(ItemStack stack, List<Component> tooltip) {
        tooltip.add(Component.translatable(this.tooltipPrefix + ".protection").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable(this.tooltipPrefix + ".retaliation").withStyle(ChatFormatting.YELLOW));
        tooltip.add(EnhancementHelper.duration(stack, baseEffectDurationTicks, enhancedEffectDurationTicks));
    }
}
