package dev.rootsandremedies.registry;

import dev.rootsandremedies.RootsAndRemedies;
import dev.rootsandremedies.effect.EmberSalveEffect;
import dev.rootsandremedies.effect.CarrionBalmEffect;
import dev.rootsandremedies.effect.CreeperMuskEffect;
import dev.rootsandremedies.effect.CreatureMuskEffect;
import dev.rootsandremedies.effect.FrostSalveEffect;
import dev.rootsandremedies.effect.HealingTreatmentEffect;
import dev.rootsandremedies.effect.HerbalAntidoteEffect;
import dev.rootsandremedies.effect.MovementSalveEffect;
import dev.rootsandremedies.effect.ExplorationRemedyEffect;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModMobEffects {
    private static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(Registries.MOB_EFFECT, RootsAndRemedies.MOD_ID);

    public static final DeferredHolder<MobEffect, HealingTreatmentEffect> HEALING_TREATMENT =
            EFFECTS.register("healing_treatment", HealingTreatmentEffect::new);

    public static final DeferredHolder<MobEffect, HerbalAntidoteEffect> HERBAL_ANTIDOTE =
            EFFECTS.register("herbal_antidote", HerbalAntidoteEffect::new);

    public static final DeferredHolder<MobEffect, MovementSalveEffect> MOVEMENT_SALVE =
            EFFECTS.register("movement_salve", MovementSalveEffect::new);

    public static final DeferredHolder<MobEffect, EmberSalveEffect> EMBER_SALVE =
            EFFECTS.register("ember_salve", EmberSalveEffect::new);

    public static final DeferredHolder<MobEffect, FrostSalveEffect> FROST_SALVE =
            EFFECTS.register("frost_salve", FrostSalveEffect::new);

    public static final DeferredHolder<MobEffect, CarrionBalmEffect> CARRION_BALM =
            EFFECTS.register("carrion_balm", CarrionBalmEffect::new);

    public static final DeferredHolder<MobEffect, CreeperMuskEffect> CREEPER_MUSK =
            EFFECTS.register("creeper_musk", CreeperMuskEffect::new);

    public static final DeferredHolder<MobEffect, CreatureMuskEffect> FELINE_MUSK =
            EFFECTS.register("feline_musk", () -> new CreatureMuskEffect(0xB89A67));

    public static final DeferredHolder<MobEffect, CreatureMuskEffect> WOLF_MUSK =
            EFFECTS.register("wolf_musk", () -> new CreatureMuskEffect(0x60748B));

    public static final DeferredHolder<MobEffect, CreatureMuskEffect> HOGLIN_REPELLENT =
            EFFECTS.register("hoglin_repellent", () -> new CreatureMuskEffect(0xA14E73));

    public static final DeferredHolder<MobEffect, CreatureMuskEffect> SILVERFISH_REPELLENT =
            EFFECTS.register("silverfish_repellent", () -> new CreatureMuskEffect(0x7383A8));

    public static final DeferredHolder<MobEffect, ExplorationRemedyEffect> DIVERS_TONIC =
            EFFECTS.register("divers_tonic", () -> new ExplorationRemedyEffect(0x25C9D0));

    public static final DeferredHolder<MobEffect, ExplorationRemedyEffect> ANGLERS_BAIT =
            EFFECTS.register("anglers_bait", () -> new ExplorationRemedyEffect(0x8B6739));

    private ModMobEffects() {
    }

    public static void register(IEventBus modEventBus) {
        EFFECTS.register(modEventBus);
    }
}
