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
import dev.rootsandremedies.item.HerbalistsGuideItem;
import dev.rootsandremedies.item.ManuscriptItem;
import dev.rootsandremedies.item.MedicinalWrapItem;
import dev.rootsandremedies.item.MultiDosePreparationItem;
import dev.rootsandremedies.item.MovementSalveItem;
import dev.rootsandremedies.item.RecoveryFeedItem;
import dev.rootsandremedies.item.ShepherdsSalveItem;
import dev.rootsandremedies.item.WoundDressingItem;
import dev.rootsandremedies.knowledge.ManuscriptDiscipline;
import dev.rootsandremedies.enhancement.PreparationValues;
import java.util.List;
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
                    PreparationValues.FELINE_ENHANCED_DURATION,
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
                    PreparationValues.WOLF_ENHANCED_DURATION,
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
                    PreparationValues.HOGLIN_ENHANCED_DURATION,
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
                    PreparationValues.SILVERFISH_ENHANCED_DURATION,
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

    public static final DeferredItem<ManuscriptItem> MANUSCRIPT_RESTORATION = manuscript(
            "manuscript_restoration", ManuscriptDiscipline.RESTORATION);
    public static final DeferredItem<ManuscriptItem> MANUSCRIPT_PURIFICATION = manuscript(
            "manuscript_purification", ManuscriptDiscipline.PURIFICATION);
    public static final DeferredItem<ManuscriptItem> MANUSCRIPT_ADAPTATION = manuscript(
            "manuscript_adaptation", ManuscriptDiscipline.ADAPTATION);
    public static final DeferredItem<ManuscriptItem> MANUSCRIPT_TEMPERANCE = manuscript(
            "manuscript_temperance", ManuscriptDiscipline.TEMPERANCE);
    public static final DeferredItem<ManuscriptItem> MANUSCRIPT_UNDEAD = manuscript(
            "manuscript_undead", ManuscriptDiscipline.UNDEAD);
    public static final DeferredItem<ManuscriptItem> MANUSCRIPT_DETERRENCE = manuscript(
            "manuscript_deterrence", ManuscriptDiscipline.DETERRENCE);
    public static final DeferredItem<ManuscriptItem> MANUSCRIPT_HUSBANDRY = manuscript(
            "manuscript_husbandry", ManuscriptDiscipline.HUSBANDRY);
    public static final DeferredItem<ManuscriptItem> MANUSCRIPT_WILDS = manuscript(
            "manuscript_wilds", ManuscriptDiscipline.WILDS);

    public static final DeferredItem<HerbalistsGuideItem> HERBALISTS_GUIDE = ITEMS.register(
            "herbalists_guide",
            () -> new HerbalistsGuideItem(new Item.Properties().stacksTo(1).setNoRepair())
    );

    private static DeferredItem<ManuscriptItem> manuscript(String id, ManuscriptDiscipline discipline) {
        return ITEMS.register(id, () -> new ManuscriptItem(
                new Item.Properties().stacksTo(16).setNoRepair(), discipline));
    }

    public static List<ManuscriptItem> manuscriptItems() {
        return List.of(
                MANUSCRIPT_RESTORATION.get(),
                MANUSCRIPT_PURIFICATION.get(),
                MANUSCRIPT_ADAPTATION.get(),
                MANUSCRIPT_TEMPERANCE.get(),
                MANUSCRIPT_UNDEAD.get(),
                MANUSCRIPT_DETERRENCE.get(),
                MANUSCRIPT_HUSBANDRY.get(),
                MANUSCRIPT_WILDS.get()
        );
    }

    public static List<Item> basePreparationItems() {
        return List.of(
                CURE_ALL.get(), HERBAL_ANTIDOTE.get(), MEDICINAL_WRAP.get(), WOUND_DRESSING.get(),
                SHEPHERDS_SALVE.get(), RECOVERY_FEED.get(), MOVEMENT_SALVE.get(), EMBER_SALVE.get(),
                FROST_SALVE.get(), CARRION_BALM.get(), CREEPER_MUSK.get(), FELINE_MUSK.get(),
                WOLF_MUSK.get(), HOGLIN_REPELLENT.get(), SILVERFISH_REPELLENT.get(),
                DIVERS_TONIC.get(), ANGLERS_BAIT.get()
        );
    }

    private ModItems() {
    }

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }
}
