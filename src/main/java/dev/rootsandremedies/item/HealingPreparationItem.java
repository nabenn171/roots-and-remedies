package dev.rootsandremedies.item;

import dev.rootsandremedies.registry.ModMobEffects;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.UseAnim;

/** Shared non-stacking, server-authoritative healing-over-time application. */
public abstract class HealingPreparationItem extends SingleUsePreparationItem {
    private final int healingDuration;
    private final int healingAmplifier;

    protected HealingPreparationItem(
            Properties properties,
            int applicationDuration,
            int healingDuration,
            int healingAmplifier
    ) {
        // The vanilla brush motion provides continuous, recognizable feedback
        // that the preparation must remain held until application completes.
        super(properties, applicationDuration, UseAnim.BRUSH);
        this.healingDuration = healingDuration;
        this.healingAmplifier = healingAmplifier;
    }

    @Override
    protected final boolean canApply(Player player) {
        return player.getHealth() < player.getMaxHealth()
                && !player.hasEffect(ModMobEffects.HEALING_TREATMENT)
                && hasApplicationResources(player);
    }

    @Override
    protected final boolean applyTreatment(Player player) {
        MobEffectInstance treatment = new MobEffectInstance(
                ModMobEffects.HEALING_TREATMENT,
                healingDuration,
                healingAmplifier,
                false,
                false,
                false
        );
        if (!player.addEffect(treatment)) {
            return false;
        }

        consumeApplicationResources(player);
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

    protected boolean hasApplicationResources(Player player) {
        return true;
    }

    protected void consumeApplicationResources(Player player) {
    }
}
