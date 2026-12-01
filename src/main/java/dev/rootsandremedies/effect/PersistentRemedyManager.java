package dev.rootsandremedies.effect;

import dev.rootsandremedies.registry.ModTags;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;

/** Enforces the single persistent Roots & Remedies protective-remedy slot. */
public final class PersistentRemedyManager {
    private PersistentRemedyManager() {
    }

    public static void apply(Player player, Holder<MobEffect> remedy, int durationTicks) {
        List<Holder<MobEffect>> replacedRemedies = player.getActiveEffects().stream()
                .map(MobEffectInstance::getEffect)
                .filter(activeEffect -> activeEffect.is(ModTags.PERSISTENT_PROTECTIVE_REMEDIES))
                .filter(activeEffect -> !activeEffect.equals(remedy))
                .toList();

        replacedRemedies.forEach(player::removeEffect);
        player.addEffect(new MobEffectInstance(remedy, durationTicks, 0, false, false, true));
    }
}
