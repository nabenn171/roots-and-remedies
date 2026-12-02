package dev.rootsandremedies.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.rootsandremedies.registry.ModRecipeSerializers;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapelessRecipe;

/** Shapeless crafting with a honey bottle incorporated into the output container. */
public final class ContainedShapelessRecipe extends ShapelessRecipe {
    private final String recipeGroup;
    private final CraftingBookCategory recipeCategory;
    private final ItemStack recipeResult;
    private final NonNullList<Ingredient> recipeIngredients;

    public ContainedShapelessRecipe(
            String group,
            CraftingBookCategory category,
            ItemStack result,
            NonNullList<Ingredient> ingredients
    ) {
        super(group, category, result, ingredients);
        this.recipeGroup = group;
        this.recipeCategory = category;
        this.recipeResult = result;
        this.recipeIngredients = ingredients;
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        NonNullList<ItemStack> remainingItems = super.getRemainingItems(input);
        for (int slot = 0; slot < input.size(); slot++) {
            if (input.getItem(slot).is(Items.HONEY_BOTTLE)) {
                remainingItems.set(slot, ItemStack.EMPTY);
            }
        }
        return remainingItems;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipeSerializers.CONTAINED_SHAPELESS.get();
    }

    public static final class Serializer implements RecipeSerializer<ContainedShapelessRecipe> {
        private static final MapCodec<ContainedShapelessRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.STRING.optionalFieldOf("group", "").forGetter(recipe -> recipe.recipeGroup),
                CraftingBookCategory.CODEC.fieldOf("category").orElse(CraftingBookCategory.MISC)
                        .forGetter(recipe -> recipe.recipeCategory),
                ItemStack.STRICT_CODEC.fieldOf("result").forGetter(recipe -> recipe.recipeResult),
                Ingredient.CODEC_NONEMPTY.listOf().fieldOf("ingredients").flatXmap(
                        ingredients -> {
                            if (ingredients.isEmpty()) {
                                return DataResult.error(() -> "No ingredients for contained shapeless recipe");
                            }
                            if (ingredients.size() > 9) {
                                return DataResult.error(() -> "Too many ingredients for contained shapeless recipe");
                            }
                            return DataResult.success(NonNullList.of(
                                    Ingredient.EMPTY,
                                    ingredients.toArray(Ingredient[]::new)
                            ));
                        },
                        DataResult::success
                ).forGetter(recipe -> recipe.recipeIngredients)
        ).apply(instance, ContainedShapelessRecipe::new));

        private static final StreamCodec<RegistryFriendlyByteBuf, ContainedShapelessRecipe> STREAM_CODEC =
                StreamCodec.of(Serializer::toNetwork, Serializer::fromNetwork);

        @Override
        public MapCodec<ContainedShapelessRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, ContainedShapelessRecipe> streamCodec() {
            return STREAM_CODEC;
        }

        private static ContainedShapelessRecipe fromNetwork(RegistryFriendlyByteBuf buffer) {
            String group = buffer.readUtf();
            CraftingBookCategory category = buffer.readEnum(CraftingBookCategory.class);
            int ingredientCount = buffer.readVarInt();
            NonNullList<Ingredient> ingredients = NonNullList.withSize(ingredientCount, Ingredient.EMPTY);
            ingredients.replaceAll(ignored -> Ingredient.CONTENTS_STREAM_CODEC.decode(buffer));
            ItemStack result = ItemStack.STREAM_CODEC.decode(buffer);
            return new ContainedShapelessRecipe(group, category, result, ingredients);
        }

        private static void toNetwork(RegistryFriendlyByteBuf buffer, ContainedShapelessRecipe recipe) {
            buffer.writeUtf(recipe.recipeGroup);
            buffer.writeEnum(recipe.recipeCategory);
            buffer.writeVarInt(recipe.recipeIngredients.size());
            for (Ingredient ingredient : recipe.recipeIngredients) {
                Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, ingredient);
            }
            ItemStack.STREAM_CODEC.encode(buffer, recipe.recipeResult);
        }
    }
}
