package dev.rootsandremedies.advancement;

import dev.rootsandremedies.RootsAndRemedies;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModCriteria {
    public static final String FIELD_MEDIC = "field_medic";
    public static final String MANS_BEST_FRIEND = "mans_best_friend";
    public static final String DIVERS_TONIC_UNDERWATER = "divers_tonic_underwater";
    public static final String FISHING_CATCH = "fishing_catch";
    public static final String VENOM_PREVENTED = "venom_prevented";
    public static final String MOVEMENT_SALVE = "movement_salve";
    public static final String EMBER_SALVE = "ember_salve";
    public static final String FROST_SALVE = "frost_salve";

    private static final DeferredRegister<CriterionTrigger<?>> TRIGGERS =
            DeferredRegister.create(Registries.TRIGGER_TYPE, RootsAndRemedies.MOD_ID);

    public static final DeferredHolder<CriterionTrigger<?>, PreparationActionTrigger> PREPARATION_ACTION =
            TRIGGERS.register("preparation_action", PreparationActionTrigger::new);

    private ModCriteria() {
    }

    public static void register(IEventBus modEventBus) {
        TRIGGERS.register(modEventBus);
    }
}
