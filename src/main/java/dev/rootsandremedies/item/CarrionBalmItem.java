package dev.rootsandremedies.item;

import dev.rootsandremedies.effect.PersistentRemedyManager;
import dev.rootsandremedies.enhancement.EnhancementHelper;
import dev.rootsandremedies.enhancement.PreparationValues;
import dev.rootsandremedies.registry.ModMobEffects;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.UseAnim;

public final class CarrionBalmItem extends MultiDosePreparationItem {
    public static final int APPLICATION_DURATION_TICKS = 20;
    public static final int EFFECT_DURATION_TICKS = PreparationValues.CARRION_BASE_DURATION;
    public static final int ENHANCED_EFFECT_DURATION_TICKS = PreparationValues.CARRION_ENHANCED_DURATION;

    public CarrionBalmItem(Properties properties) {
        super(properties, APPLICATION_DURATION_TICKS, UseAnim.BRUSH);
    }

    @Override
    protected boolean canApply(ItemStack stack, Player player) {
        return true;
    }

    @Override
    protected boolean applyTreatment(ItemStack stack, Player player) {
        PersistentRemedyManager.apply(player, ModMobEffects.CARRION_BALM,
                EnhancementHelper.isEnhanced(stack) ? ENHANCED_EFFECT_DURATION_TICKS : EFFECT_DURATION_TICKS);
        player.level().playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                SoundEvents.HONEY_BLOCK_PLACE,
                SoundSource.PLAYERS,
                0.5F,
                0.85F
        );
        return true;
    }

    @Override
    protected Item getEmptyContainer() {
        return Items.BOWL;
    }

    @Override
    protected void appendDescriptionTooltip(ItemStack stack, List<Component> tooltip) {
        tooltip.add(Component.translatable("tooltip.rootsandremedies.carrion_balm.protection")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.rootsandremedies.carrion_balm.limitation")
                .withStyle(ChatFormatting.YELLOW));
        tooltip.add(EnhancementHelper.duration(stack, EFFECT_DURATION_TICKS, ENHANCED_EFFECT_DURATION_TICKS));
    }
}
