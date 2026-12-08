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
                        // Keep each golden, glinting enhanced variant immediately beside its base item.
                        ModItems.basePreparationItems().forEach(item -> {
                            output.accept(item);
                            output.accept(EnhancementHelper.enhancedStack(item));
                        });
                        output.accept(ModItems.HERBALISTS_GUIDE.get());
                        output.accept(ModItems.MANUSCRIPT_RESTORATION.get());
                        output.accept(ModItems.MANUSCRIPT_PURIFICATION.get());
                        output.accept(ModItems.MANUSCRIPT_ADAPTATION.get());
                        output.accept(ModItems.MANUSCRIPT_TEMPERANCE.get());
                        output.accept(ModItems.MANUSCRIPT_UNDEAD.get());
                        output.accept(ModItems.MANUSCRIPT_DETERRENCE.get());
                        output.accept(ModItems.MANUSCRIPT_HUSBANDRY.get());
                        output.accept(ModItems.MANUSCRIPT_WILDS.get());
                    })
                    .build());

    private ModCreativeTabs() {
    }

    public static void register(IEventBus modEventBus) {
        TABS.register(modEventBus);
    }
}
