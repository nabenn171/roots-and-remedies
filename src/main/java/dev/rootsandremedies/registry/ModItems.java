package dev.rootsandremedies.registry;

import dev.rootsandremedies.RootsAndRemedies;
import dev.rootsandremedies.item.CureAllItem;
import dev.rootsandremedies.item.AnglersBaitItem;
import dev.rootsandremedies.item.CarrionBalmItem;
import dev.rootsandremedies.item.CreeperMuskItem;
import dev.rootsandremedies.item.CreatureAvoidanceMuskItem;
import dev.rootsandremedies.item.EmberSalveItem;
import dev.rootsandremedies.item.DiversTonicItem;
import dev.rootsandremedies.item.FrostSalveItem;
import dev.rootsandremedies.item.HerbalAntidoteItem;
import dev.rootsandremedies.item.MedicinalWrapItem;
import dev.rootsandremedies.item.MultiDosePreparationItem;
import dev.rootsandremedies.item.MovementSalveItem;
import dev.rootsandremedies.item.RecoveryFeedItem;
import dev.rootsandremedies.item.ShepherdsSalveItem;
import dev.rootsandremedies.item.WoundDressingItem;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(RootsAndRemedies.MOD_ID);

    public static final DeferredItem<CureAllItem> CURE_ALL = ITEMS.register(
            "cure_all",
            () -> new CureAllItem(new Item.Properties()
                    .stacksTo(1)
                    .setNoRepair()
                    .component(ModDataComponents.REMAINING_DOSES.get(), MultiDosePreparationItem.MAX_DOSES))
    );

    public static final DeferredItem<HerbalAntidoteItem> HERBAL_ANTIDOTE = ITEMS.register(
            "herbal_antidote",
            () -> new HerbalAntidoteItem(new Item.Properties()
                    .stacksTo(1)
                    .setNoRepair()
                    .component(ModDataComponents.REMAINING_DOSES.get(), MultiDosePreparationItem.MAX_DOSES))
    );

    public static final DeferredItem<CarrionBalmItem> CARRION_BALM = ITEMS.register(
            "carrion_balm",
            () -> new CarrionBalmItem(new Item.Properties()
                    .stacksTo(1)
                    .setNoRepair()
                    .component(ModDataComponents.REMAINING_DOSES.get(), MultiDosePreparationItem.MAX_DOSES))
    );

    public static final DeferredItem<CreeperMuskItem> CREEPER_MUSK = ITEMS.register(
            "creeper_musk",
            () -> new CreeperMuskItem(new Item.Properties()
                    .stacksTo(1)
                    .setNoRepair()
                    .component(ModDataComponents.REMAINING_DOSES.get(), MultiDosePreparationItem.MAX_DOSES))
    );

    public static final DeferredItem<CreatureAvoidanceMuskItem> FELINE_MUSK = ITEMS.register(
            "feline_musk",
            () -> new CreatureAvoidanceMuskItem(
                    new Item.Properties().stacksTo(1).setNoRepair()
                            .component(ModDataComponents.REMAINING_DOSES.get(), MultiDosePreparationItem.MAX_DOSES),
                    ModMobEffects.FELINE_MUSK,
                    600,
                    "tooltip.rootsandremedies.feline_musk"
            )
    );

    public static final DeferredItem<CreatureAvoidanceMuskItem> WOLF_MUSK = ITEMS.register(
            "wolf_musk",
            () -> new CreatureAvoidanceMuskItem(
                    new Item.Properties().stacksTo(1).setNoRepair()
                            .component(ModDataComponents.REMAINING_DOSES.get(), MultiDosePreparationItem.MAX_DOSES),
                    ModMobEffects.WOLF_MUSK,
                    600,
                    "tooltip.rootsandremedies.wolf_musk"
            )
    );

    public static final DeferredItem<CreatureAvoidanceMuskItem> HOGLIN_REPELLENT = ITEMS.register(
            "hoglin_repellent",
            () -> new CreatureAvoidanceMuskItem(
                    new Item.Properties().stacksTo(1).setNoRepair()
                            .component(ModDataComponents.REMAINING_DOSES.get(), MultiDosePreparationItem.MAX_DOSES),
                    ModMobEffects.HOGLIN_REPELLENT,
                    900,
                    "tooltip.rootsandremedies.hoglin_repellent"
            )
    );

    public static final DeferredItem<CreatureAvoidanceMuskItem> SILVERFISH_REPELLENT = ITEMS.register(
            "silverfish_repellent",
            () -> new CreatureAvoidanceMuskItem(
                    new Item.Properties().stacksTo(1).setNoRepair()
                            .component(ModDataComponents.REMAINING_DOSES.get(), MultiDosePreparationItem.MAX_DOSES),
                    ModMobEffects.SILVERFISH_REPELLENT,
                    1_200,
                    "tooltip.rootsandremedies.silverfish_repellent"
            )
    );

    public static final DeferredItem<MedicinalWrapItem> MEDICINAL_WRAP = ITEMS.register(
            "medicinal_wrap",
            () -> new MedicinalWrapItem(new Item.Properties().stacksTo(16).setNoRepair())
    );

    public static final DeferredItem<WoundDressingItem> WOUND_DRESSING = ITEMS.register(
            "wound_dressing",
            () -> new WoundDressingItem(new Item.Properties().stacksTo(16).setNoRepair())
    );

    public static final DeferredItem<ShepherdsSalveItem> SHEPHERDS_SALVE = ITEMS.register(
            "shepherds_salve",
            () -> new ShepherdsSalveItem(new Item.Properties().stacksTo(16).setNoRepair())
    );

    public static final DeferredItem<RecoveryFeedItem> RECOVERY_FEED = ITEMS.register(
            "recovery_feed",
            () -> new RecoveryFeedItem(new Item.Properties().stacksTo(16).setNoRepair())
    );

    public static final DeferredItem<MovementSalveItem> MOVEMENT_SALVE = ITEMS.register(
            "movement_salve",
            () -> new MovementSalveItem(new Item.Properties().stacksTo(16).setNoRepair())
    );

    public static final DeferredItem<EmberSalveItem> EMBER_SALVE = ITEMS.register(
            "ember_salve",
            () -> new EmberSalveItem(new Item.Properties().stacksTo(16).setNoRepair())
    );

    public static final DeferredItem<FrostSalveItem> FROST_SALVE = ITEMS.register(
            "frost_salve",
            () -> new FrostSalveItem(new Item.Properties().stacksTo(16).setNoRepair())
    );

    public static final DeferredItem<DiversTonicItem> DIVERS_TONIC = ITEMS.register(
            "divers_tonic",
            () -> new DiversTonicItem(new Item.Properties().stacksTo(16).setNoRepair())
    );

    public static final DeferredItem<AnglersBaitItem> ANGLERS_BAIT = ITEMS.register(
            "anglers_bait",
            () -> new AnglersBaitItem(new Item.Properties().stacksTo(16).setNoRepair())
    );

    private ModItems() {
    }

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }
}
