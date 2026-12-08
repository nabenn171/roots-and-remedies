package dev.rootsandremedies;

import dev.rootsandremedies.advancement.ModCriteria;
import dev.rootsandremedies.event.AdvancementEvents;
import dev.rootsandremedies.event.VenomProtectionEvents;
import dev.rootsandremedies.event.AnimalTreatmentEvents;
import dev.rootsandremedies.event.CreatureAvoidanceEvents;
import dev.rootsandremedies.event.ExplorationRemedyEvents;
import dev.rootsandremedies.registry.ModCreativeTabs;
import dev.rootsandremedies.registry.ModDataComponents;
import dev.rootsandremedies.registry.ModMobEffects;
import dev.rootsandremedies.registry.ModItems;
import dev.rootsandremedies.registry.ModRecipeSerializers;
import dev.rootsandremedies.registry.ModLootModifiers;
import dev.rootsandremedies.trade.ManuscriptTradeEvents;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;

@Mod(RootsAndRemedies.MOD_ID)
public final class RootsAndRemedies {
    public static final String MOD_ID = "rootsandremedies";

    public RootsAndRemedies(IEventBus modEventBus) {
        ModCriteria.register(modEventBus);
        ModDataComponents.register(modEventBus);
        ModRecipeSerializers.register(modEventBus);
        ModLootModifiers.register(modEventBus);
        ModMobEffects.register(modEventBus);
        ModItems.register(modEventBus);
        ModCreativeTabs.register(modEventBus);
        NeoForge.EVENT_BUS.addListener(VenomProtectionEvents::onEffectApplicable);
        NeoForge.EVENT_BUS.addListener(AnimalTreatmentEvents::onEntityInteract);
        NeoForge.EVENT_BUS.addListener(CreatureAvoidanceEvents::onEntityJoin);
        NeoForge.EVENT_BUS.addListener(CreatureAvoidanceEvents::onLivingDamage);
        NeoForge.EVENT_BUS.addListener(ExplorationRemedyEvents::onLivingBreathe);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, AdvancementEvents::onItemFished);
        NeoForge.EVENT_BUS.addListener(ManuscriptTradeEvents::onVillagerTrades);
        NeoForge.EVENT_BUS.addListener(ManuscriptTradeEvents::onEntityJoin);
    }
}
