package dev.rootsandremedies.item;

import dev.rootsandremedies.enhancement.EnhancementHelper;
import dev.rootsandremedies.registry.ModMobEffects;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;

/** Shared non-stacking, server-authoritative healing-over-time application. */
public abstract class HealingPreparationItem extends SingleUsePreparationItem {
    private final int baseHealingDuration;
    private final int enhancedHealingDuration;
    private final int baseHealingAmplifier;
    private final int enhancedHealingAmplifier;

    protected HealingPreparationItem(
            Properties properties,
            int applicationDuration,
            int baseHealingDuration,
            int enhancedHealingDuration,
            int baseHealingAmplifier,
            int enhancedHealingAmplifier
    ) {
        // The vanilla brush motion provides continuous, recognizable feedback
        // that the preparation must remain held until application completes.
        super(properties, applicationDuration, UseAnim.BRUSH);
        this.baseHealingDuration = baseHealingDuration;
        this.enhancedHealingDuration = enhancedHealingDuration;
        this.baseHealingAmplifier = baseHealingAmplifier;
        this.enhancedHealingAmplifier = enhancedHealingAmplifier;
    }

    @Override
    protected final boolean canApply(ItemStack stack, Player player) {
        return player.getHealth() < player.getMaxHealth()
                && !player.hasEffect(ModMobEffects.HEALING_TREATMENT)
                && hasApplicationResources(stack, player);
    }

    @Override
    protected final boolean applyTreatment(ItemStack stack, Player player) {
        boolean enhanced = EnhancementHelper.isEnhanced(stack);
        MobEffectInstance treatment = new MobEffectInstance(
                ModMobEffects.HEALING_TREATMENT,
                enhanced ? enhancedHealingDuration : baseHealingDuration,
                enhanced ? enhancedHealingAmplifier : baseHealingAmplifier,
                false,
                false,
                false
        );
        if (!player.addEffect(treatment)) {
            return false;
        }

        consumeApplicationResources(stack, player);
        player.level().playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                SoundEvents.WOOL_PLACE,
                SoundSource.PLAYERS,
                0.55F,
                1.1F
        );
        return true;
    }

    protected boolean hasApplicationResources(ItemStack stack, Player player) {
        return true;
    }

    protected void consumeApplicationResources(ItemStack stack, Player player) {
    }
}
