package dev.rootsandremedies.client;

import dev.rootsandremedies.RootsAndRemedies;
import dev.rootsandremedies.item.MultiDosePreparationItem;
import dev.rootsandremedies.registry.ModItems;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

@EventBusSubscriber(modid = RootsAndRemedies.MOD_ID, value = Dist.CLIENT)
public final class ClientSetup {
    private static final ResourceLocation REMAINING_DOSES =
            ResourceLocation.fromNamespaceAndPath(RootsAndRemedies.MOD_ID, "remaining_doses");

    private ClientSetup() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ItemProperties.register(
                    ModItems.CURE_ALL.get(),
                    REMAINING_DOSES,
                    (stack, level, entity, seed) -> MultiDosePreparationItem.getDoseModelState(stack)
            );
            ItemProperties.register(
                    ModItems.HERBAL_ANTIDOTE.get(),
                    REMAINING_DOSES,
                    (stack, level, entity, seed) -> MultiDosePreparationItem.getDoseModelState(stack)
            );
            ItemProperties.register(
                    ModItems.CARRION_BALM.get(),
                    REMAINING_DOSES,
                    (stack, level, entity, seed) -> MultiDosePreparationItem.getDoseModelState(stack)
            );
            ItemProperties.register(
                    ModItems.CREEPER_MUSK.get(),
                    REMAINING_DOSES,
                    (stack, level, entity, seed) -> MultiDosePreparationItem.getDoseModelState(stack)
            );
            ItemProperties.register(
                    ModItems.FELINE_MUSK.get(),
                    REMAINING_DOSES,
                    (stack, level, entity, seed) -> MultiDosePreparationItem.getDoseModelState(stack)
            );
            ItemProperties.register(
                    ModItems.WOLF_MUSK.get(),
                    REMAINING_DOSES,
                    (stack, level, entity, seed) -> MultiDosePreparationItem.getDoseModelState(stack)
            );
            ItemProperties.register(
                    ModItems.HOGLIN_REPELLENT.get(),
                    REMAINING_DOSES,
                    (stack, level, entity, seed) -> MultiDosePreparationItem.getDoseModelState(stack)
            );
            ItemProperties.register(
                    ModItems.SILVERFISH_REPELLENT.get(),
                    REMAINING_DOSES,
                    (stack, level, entity, seed) -> MultiDosePreparationItem.getDoseModelState(stack)
            );
        });
    }
}
