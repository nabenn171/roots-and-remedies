package dev.rootsandremedies.item;

import dev.rootsandremedies.effect.PersistentRemedyManager;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.UseAnim;

/** Shared one-second application and bottle return for environmental salves. */
public abstract class EnvironmentalSalveItem extends SingleUsePreparationItem {
    public static final int APPLICATION_DURATION_TICKS = 20;

    private final Holder<MobEffect> remedy;
    private final int effectDurationTicks;
    private final String descriptionKey;
    private final String limitationKey;
    private final String durationKey;

    protected EnvironmentalSalveItem(
            Properties properties,
            Holder<MobEffect> remedy,
            int effectDurationTicks,
            String descriptionKey,
            String limitationKey,
            String durationKey
    ) {
        super(properties, APPLICATION_DURATION_TICKS, UseAnim.BRUSH);
        this.remedy = remedy;
        this.effectDurationTicks = effectDurationTicks;
        this.descriptionKey = descriptionKey;
        this.limitationKey = limitationKey;
        this.durationKey = durationKey;
    }

    @Override
    protected final boolean canApply(Player player) {
        return true;
    }

    @Override
    protected final boolean applyTreatment(Player player) {
        PersistentRemedyManager.apply(player, remedy, effectDurationTicks);
        player.level().playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                SoundEvents.HONEY_BLOCK_PLACE,
                SoundSource.PLAYERS,
                0.5F,
                1.2F
        );
        return true;
    }

    @Override
    protected final ItemStack getReturnedContainer() {
        return new ItemStack(Items.GLASS_BOTTLE);
    }

    @Override
    protected final void appendDescriptionTooltip(ItemStack stack, List<Component> tooltip) {
        tooltip.add(Component.translatable(descriptionKey).withStyle(ChatFormatting.GRAY));
        if (limitationKey != null) {
            tooltip.add(Component.translatable(limitationKey).withStyle(ChatFormatting.YELLOW));
        }
        tooltip.add(Component.translatable(durationKey).withStyle(ChatFormatting.GRAY));
    }
}
