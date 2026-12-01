package dev.rootsandremedies.event;

import dev.rootsandremedies.registry.ModMobEffects;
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
        }
    }
}
