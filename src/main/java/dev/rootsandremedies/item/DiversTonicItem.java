package dev.rootsandremedies.item;

import dev.rootsandremedies.advancement.ModCriteria;
import dev.rootsandremedies.registry.ModMobEffects;
import dev.rootsandremedies.enhancement.EnhancementHelper;
import dev.rootsandremedies.enhancement.PreparationValues;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.UseAnim;

public final class DiversTonicItem extends PersistentSingleUsePreparationItem {
    public static final int APPLICATION_DURATION_TICKS = 32;
    public static final int EFFECT_DURATION_TICKS = PreparationValues.DIVERS_TONIC_BASE_DURATION;
    public static final int ENHANCED_EFFECT_DURATION_TICKS = PreparationValues.DIVERS_TONIC_ENHANCED_DURATION;

    public DiversTonicItem(Properties properties) {
        super(
                properties,
                APPLICATION_DURATION_TICKS,
                UseAnim.DRINK,
                ModMobEffects.DIVERS_TONIC,
                EFFECT_DURATION_TICKS,
                ENHANCED_EFFECT_DURATION_TICKS,
                new ItemStack(Items.GLASS_BOTTLE),
                SoundEvents.GENERIC_DRINK,
                1.0F
        );
    }

    @Override
    protected void afterEffectApplied(ItemStack stack, Player player) {
        if (player.isUnderWater() && player instanceof ServerPlayer serverPlayer) {
            ModCriteria.PREPARATION_ACTION.get().trigger(serverPlayer, ModCriteria.DIVERS_TONIC_UNDERWATER);
        }
    }

    @Override
    protected void appendDescriptionTooltip(ItemStack stack, List<Component> tooltip) {
        tooltip.add(Component.translatable("tooltip.rootsandremedies.divers_tonic.protection")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(EnhancementHelper.duration(stack, EFFECT_DURATION_TICKS, ENHANCED_EFFECT_DURATION_TICKS));
    }
}
