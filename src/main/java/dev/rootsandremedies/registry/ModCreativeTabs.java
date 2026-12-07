package dev.rootsandremedies.registry;

import dev.rootsandremedies.RootsAndRemedies;
import dev.rootsandremedies.enhancement.EnhancementHelper;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModCreativeTabs {
    private static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, RootsAndRemedies.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> ROOTS_AND_REMEDIES =
            TABS.register("roots_and_remedies", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.rootsandremedies"))
                    .icon(() -> ModItems.CURE_ALL.get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.CURE_ALL.get());
                        output.accept(ModItems.HERBAL_ANTIDOTE.get());
                        output.accept(ModItems.MEDICINAL_WRAP.get());
                        output.accept(ModItems.WOUND_DRESSING.get());
                        output.accept(ModItems.SHEPHERDS_SALVE.get());
                        output.accept(ModItems.RECOVERY_FEED.get());
                        output.accept(ModItems.MOVEMENT_SALVE.get());
                        output.accept(ModItems.EMBER_SALVE.get());
                        output.accept(ModItems.FROST_SALVE.get());
                        output.accept(ModItems.CARRION_BALM.get());
                        output.accept(ModItems.CREEPER_MUSK.get());
                        output.accept(ModItems.FELINE_MUSK.get());
                        output.accept(ModItems.WOLF_MUSK.get());
                        output.accept(ModItems.HOGLIN_REPELLENT.get());
                        output.accept(ModItems.SILVERFISH_REPELLENT.get());
                        output.accept(ModItems.DIVERS_TONIC.get());
                        output.accept(ModItems.ANGLERS_BAIT.get());
                        output.accept(ModItems.MANUSCRIPT_RESTORATION.get());
                        output.accept(ModItems.MANUSCRIPT_PURIFICATION.get());
                        output.accept(ModItems.MANUSCRIPT_ADAPTATION.get());
                        output.accept(ModItems.MANUSCRIPT_TEMPERANCE.get());
                        output.accept(ModItems.MANUSCRIPT_UNDEAD.get());
                        output.accept(ModItems.MANUSCRIPT_DETERRENCE.get());
                        output.accept(ModItems.MANUSCRIPT_HUSBANDRY.get());
                        output.accept(ModItems.MANUSCRIPT_WILDS.get());
                        output.accept(ModItems.HERBALISTS_GUIDE.get());
                        ModItems.basePreparationItems().forEach(item -> output.accept(EnhancementHelper.enhancedStack(item)));
                    })
                    .build());

    private ModCreativeTabs() {
    }

    public static void register(IEventBus modEventBus) {
        TABS.register(modEventBus);
    }
}
