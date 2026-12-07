package dev.rootsandremedies.registry;

import dev.rootsandremedies.RootsAndRemedies;
import dev.rootsandremedies.recipe.ContainedShapelessRecipe;
import dev.rootsandremedies.recipe.EnhancementRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModRecipeSerializers {
    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, RootsAndRemedies.MOD_ID);

    public static final DeferredHolder<RecipeSerializer<?>, ContainedShapelessRecipe.Serializer> CONTAINED_SHAPELESS =
            SERIALIZERS.register("contained_shapeless", ContainedShapelessRecipe.Serializer::new);

    public static final DeferredHolder<RecipeSerializer<?>, EnhancementRecipe.Serializer> ENHANCEMENT =
            SERIALIZERS.register("enhancement", EnhancementRecipe.Serializer::new);

    private ModRecipeSerializers() {
    }

    public static void register(IEventBus modEventBus) {
        SERIALIZERS.register(modEventBus);
    }
}
