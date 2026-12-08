package dev.rootsandremedies.event;

import dev.rootsandremedies.advancement.ModCriteria;
import dev.rootsandremedies.registry.ModMobEffects;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.entity.monster.CaveSpider;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;

/** Cancels only Poison applications whose source is vanilla bee/spider venom. */
public final class VenomProtectionEvents {
    private VenomProtectionEvents() {
    }

    public static void onEffectApplicable(MobEffectEvent.Applicable event) {
        if (!event.getEffectInstance().is(MobEffects.POISON)
                || !event.getEntity().hasEffect(ModMobEffects.HERBAL_ANTIDOTE)) {
            return;
        }

        Entity source = event.getEffectSource();
        if (source instanceof Bee || source instanceof CaveSpider) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
            if (event.getEntity() instanceof ServerPlayer player) {
                ModCriteria.PREPARATION_ACTION.get().trigger(player, ModCriteria.VENOM_PREVENTED);
                player.serverLevel().sendParticles(
                        ParticleTypes.EFFECT,
                        player.getX(), player.getY(0.6), player.getZ(),
                        3, 0.18, 0.3, 0.18, 0.02
                );
                player.level().playSound(
                        null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.BREWING_STAND_BREW, SoundSource.PLAYERS, 0.35F, 1.3F
                );
            }
        }
    }
}
