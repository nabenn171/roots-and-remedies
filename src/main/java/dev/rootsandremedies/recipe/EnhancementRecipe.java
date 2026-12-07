package dev.rootsandremedies.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.rootsandremedies.enhancement.EnhancementHelper;
import dev.rootsandremedies.item.MultiDosePreparationItem;
import dev.rootsandremedies.registry.ModItems;
import dev.rootsandremedies.registry.ModRecipeSerializers;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.level.Level;

/** Two-input enhancement recipe with full-dose validation and reusable knowledge. */
public final class EnhancementRecipe extends ShapelessRecipe {
    private final Item basePreparation;
    private final Item manuscript;
    private final ItemStack result;

    public EnhancementRecipe(Item basePreparation, Item manuscript) {
        super(
                "rootsandremedies_enhancement",
                CraftingBookCategory.MISC,
                EnhancementHelper.enhancedStack(basePreparation),
                NonNullList.of(
                        Ingredient.EMPTY,
                        Ingredient.of(basePreparation),
                        Ingredient.of(manuscript, ModItems.HERBALISTS_GUIDE.get())
                )
        );
        this.basePreparation = basePreparation;
        this.manuscript = manuscript;
        this.result = EnhancementHelper.enhancedStack(basePreparation);
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        if (!super.matches(input, level)) {
            return false;
        }
        for (ItemStack stack : input.items()) {
            if (!stack.is(basePreparation)) {
                continue;
            }
            if (EnhancementHelper.isEnhanced(stack)) {
                return false;
            }
            return !(stack.getItem() instanceof MultiDosePreparationItem)
                    || MultiDosePreparationItem.getRemainingDoses(stack) == MultiDosePreparationItem.MAX_DOSES;
        }
        return false;
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        return result.copy();
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return result;
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        NonNullList<ItemStack> remaining = NonNullList.withSize(input.size(), ItemStack.EMPTY);
        for (int slot = 0; slot < input.size(); slot++) {
            ItemStack stack = input.getItem(slot);
            if (stack.is(manuscript) || stack.is(ModItems.HERBALISTS_GUIDE.get())) {
                remaining.set(slot, stack.copyWithCount(1));
            }
        }
        return remaining;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipeSerializers.ENHANCEMENT.get();
    }

    public static final class Serializer implements RecipeSerializer<EnhancementRecipe> {
        private static final MapCodec<EnhancementRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                BuiltInRegistries.ITEM.byNameCodec().fieldOf("base").forGetter(recipe -> recipe.basePreparation),
                BuiltInRegistries.ITEM.byNameCodec().fieldOf("manuscript").forGetter(recipe -> recipe.manuscript)
        ).apply(instance, EnhancementRecipe::new));

        private static final StreamCodec<RegistryFriendlyByteBuf, EnhancementRecipe> STREAM_CODEC =
                StreamCodec.of(Serializer::encode, Serializer::decode);

        @Override
        public MapCodec<EnhancementRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, EnhancementRecipe> streamCodec() {
            return STREAM_CODEC;
        }

        private static EnhancementRecipe decode(RegistryFriendlyByteBuf buffer) {
            Item base = BuiltInRegistries.ITEM.get(ResourceLocation.parse(buffer.readUtf()));
            Item manuscript = BuiltInRegistries.ITEM.get(ResourceLocation.parse(buffer.readUtf()));
            return new EnhancementRecipe(base, manuscript);
        }

        private static void encode(RegistryFriendlyByteBuf buffer, EnhancementRecipe recipe) {
            buffer.writeUtf(BuiltInRegistries.ITEM.getKey(recipe.basePreparation).toString());
            buffer.writeUtf(BuiltInRegistries.ITEM.getKey(recipe.manuscript).toString());
        }
    }
}
