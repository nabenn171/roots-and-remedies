package dev.rootsandremedies.item;

import dev.rootsandremedies.effect.PersistentRemedyManager;
import dev.rootsandremedies.registry.ModMobEffects;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;

public final class CarrionBalmItem extends MultiDosePreparationItem {
    public static final int APPLICATION_DURATION_TICKS = 20;
    public static final int EFFECT_DURATION_TICKS = 2_400;

    public CarrionBalmItem(Properties properties) {
        super(properties, APPLICATION_DURATION_TICKS, UseAnim.BRUSH);
    }

    @Override
    protected boolean canApply(Player player) {
        return true;
    }

    @Override
    protected boolean applyTreatment(Player player) {
        PersistentRemedyManager.apply(player, ModMobEffects.CARRION_BALM, EFFECT_DURATION_TICKS);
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
    protected void appendDescriptionTooltip(ItemStack stack, List<Component> tooltip) {
        tooltip.add(Component.translatable("tooltip.rootsandremedies.carrion_balm.protection")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.rootsandremedies.carrion_balm.limitation")
                .withStyle(ChatFormatting.YELLOW));
        tooltip.add(Component.translatable("tooltip.rootsandremedies.carrion_balm.duration")
                .withStyle(ChatFormatting.GRAY));
    }
}
