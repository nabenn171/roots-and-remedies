package dev.rootsandremedies.gametest;

import dev.rootsandremedies.RootsAndRemedies;
import dev.rootsandremedies.item.ManuscriptItem;
import dev.rootsandremedies.knowledge.ManuscriptDiscipline;
import dev.rootsandremedies.registry.ModItems;
import dev.rootsandremedies.trade.ManuscriptTradeEvents;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RootsAndRemedies.MOD_ID)
@PrefixGameTestTemplate(false)
public final class HerbalKnowledgeGameTests {
    private static final int STATISTICAL_ROLLS = 100_000;

    private HerbalKnowledgeGameTests() {
    }

    @GameTest(templateNamespace = "minecraft", template = "bastion/mobs/empty", timeoutTicks = 200)
    public static void registrationAssociationsRecipeAndTrades(GameTestHelper helper) {
        List<ManuscriptItem> manuscripts = ModItems.manuscriptItems();
        helper.assertTrue(manuscripts.size() == 8, "Exactly eight manuscripts must be registered");
        helper.assertTrue(manuscripts.stream().allMatch(item -> item.getDefaultInstance().getMaxStackSize() == 16),
                "Every manuscript must stack to 16");
        helper.assertTrue(ModItems.HERBALISTS_GUIDE.get().getDefaultInstance().getMaxStackSize() == 1,
                "The Herbalist's Guide must stack to one");

        Set<ResourceLocation> associated = new HashSet<>();
        for (ManuscriptDiscipline discipline : ManuscriptDiscipline.values()) {
            for (ResourceLocation preparation : discipline.preparationIds()) {
                helper.assertTrue(associated.add(preparation), preparation + " has more than one manuscript discipline");
            }
        }
        helper.assertTrue(associated.size() == 17, "The centralized mapping must cover exactly 17 preparations");

        RecipeHolder<?> holder = helper.getLevel().getRecipeManager()
                .byKey(ResourceLocation.fromNamespaceAndPath(RootsAndRemedies.MOD_ID, "herbalists_guide"))
                .orElseThrow(() -> new IllegalStateException("Herbalist's Guide recipe was not loaded"));
        CraftingRecipe recipe = (CraftingRecipe) holder.value();
        CraftingInput valid = CraftingInput.of(3, 3, List.of(
                new ItemStack(ModItems.MANUSCRIPT_RESTORATION.get()),
                new ItemStack(ModItems.MANUSCRIPT_PURIFICATION.get()),
                new ItemStack(ModItems.MANUSCRIPT_ADAPTATION.get()),
                new ItemStack(ModItems.MANUSCRIPT_TEMPERANCE.get()),
                new ItemStack(Items.BOOK),
                new ItemStack(ModItems.MANUSCRIPT_UNDEAD.get()),
                new ItemStack(ModItems.MANUSCRIPT_DETERRENCE.get()),
                new ItemStack(ModItems.MANUSCRIPT_HUSBANDRY.get()),
                new ItemStack(ModItems.MANUSCRIPT_WILDS.get())
        ));
        helper.assertTrue(recipe.matches(valid, helper.getLevel()), "The approved 3x3 guide arrangement must match");
        ItemStack result = recipe.assemble(valid, helper.getLevel().registryAccess());
        helper.assertTrue(result.is(ModItems.HERBALISTS_GUIDE.get()) && result.getCount() == 1,
                "The guide recipe must make exactly one guide");
        NonNullList<ItemStack> remainders = recipe.getRemainingItems(valid);
        helper.assertTrue(remainders.stream().allMatch(ItemStack::isEmpty),
                "The guide recipe must return no ingredients or containers");
        List<ItemStack> duplicateIngredients = new ArrayList<>(valid.items());
        duplicateIngredients.set(8, new ItemStack(ModItems.MANUSCRIPT_RESTORATION.get()));
        helper.assertTrue(!recipe.matches(CraftingInput.of(3, 3, duplicateIngredients), helper.getLevel()),
                "A duplicate manuscript must not replace a missing discipline");

        verifyTrades(helper, manuscripts);
        helper.succeed();
    }

    private static void verifyTrades(GameTestHelper helper, List<ManuscriptItem> manuscripts) {
        RandomSource librarianRandom = RandomSource.create(4_202_001L);
        int actualLibrarianOffers = 0;
        for (int trial = 0; trial < STATISTICAL_ROLLS; trial++) {
            ArrayList<Integer> listings = new ArrayList<>(List.of(0, 1, 2, 3));
            int accepted = 0;
            while (accepted < 2 && !listings.isEmpty()) {
                int listing = listings.remove(librarianRandom.nextInt(listings.size()));
                if (listing != 3) {
                    accepted++;
                    continue;
                }
                MerchantOffer offer = ManuscriptTradeEvents.createLibrarianOffer(
                        helper.makeMockPlayer(GameType.SURVIVAL), librarianRandom);
                if (offer != null) {
                    accepted++;
                    actualLibrarianOffers++;
                    helper.assertTrue(offer.getResult().is(Items.EMERALD)
                                    && offer.getResult().getCount() >= 5 && offer.getResult().getCount() <= 8,
                            "Librarians must pay 5-8 emeralds");
                    helper.assertTrue(offer.getMaxUses() == 4, "Librarian manuscript purchases must allow four uses");
                    helper.assertTrue(!offer.satisfiedBy(new ItemStack(Items.PAPER), ItemStack.EMPTY),
                            "Non-manuscripts must not satisfy a librarian manuscript offer");
                }
            }
        }
        double librarianFrequency = actualLibrarianOffers / (double) STATISTICAL_ROLLS;
        helper.assertTrue(Math.abs(librarianFrequency - 0.25) < 0.01,
                "Actual expert librarian manuscript-offer frequency must be approximately 25%");

        RandomSource wanderingRandom = RandomSource.create(9_114_607L);
        int wanderingOffers = 0;
        Map<Item, Integer> selectedTypes = new HashMap<>();
        for (int trial = 0; trial < STATISTICAL_ROLLS; trial++) {
            MerchantOffer offer = ManuscriptTradeEvents.createWanderingOffer(wanderingRandom);
            if (offer == null) {
                continue;
            }
            wanderingOffers++;
            helper.assertTrue(offer.getCostA().is(Items.EMERALD) && offer.getCostA().getCount() == 24,
                    "Wandering trader manuscripts must cost 24 emeralds");
            helper.assertTrue(offer.getMaxUses() == 1, "A wandering manuscript offer must permit one purchase");
            selectedTypes.merge(offer.getResult().getItem(), 1, Integer::sum);
        }
        double wanderingFrequency = wanderingOffers / (double) STATISTICAL_ROLLS;
        helper.assertTrue(Math.abs(wanderingFrequency - 0.10) < 0.005,
                "Actual wandering trader manuscript availability must be approximately 10%");
        helper.assertTrue(selectedTypes.keySet().containsAll(manuscripts), "All manuscript types must be trader-eligible");
        for (ManuscriptItem manuscript : manuscripts) {
            double unconditionalFrequency = selectedTypes.getOrDefault(manuscript, 0) / (double) STATISTICAL_ROLLS;
            helper.assertTrue(Math.abs(unconditionalFrequency - 0.0125) < 0.002,
                    "Each wandering manuscript must be selected at approximately 1.25%");
            System.out.printf("[Roots & Remedies] wandering selection %s observed=%.4f%n",
                    manuscript.getDescriptionId(), unconditionalFrequency);
        }
        System.out.printf("[Roots & Remedies] trade sampling: librarian=%.4f, wandering=%.4f%n",
                librarianFrequency, wanderingFrequency);
    }

    @GameTest(templateNamespace = "minecraft", template = "bastion/mobs/empty", timeoutTicks = 400)
    public static void actualLootTablesMatchConfiguredDistribution(GameTestHelper helper) {
        Map<ResourceLocation, Map<Item, Double>> expected = new java.util.LinkedHashMap<>();
        add(expected, "chests/village/village_temple", ModItems.MANUSCRIPT_RESTORATION.get(), 0.10,
                ModItems.MANUSCRIPT_PURIFICATION.get(), 0.05);
        add(expected, "chests/simple_dungeon", ModItems.MANUSCRIPT_RESTORATION.get(), 0.07,
                ModItems.MANUSCRIPT_UNDEAD.get(), 0.15);
        add(expected, "chests/woodland_mansion", ModItems.MANUSCRIPT_RESTORATION.get(), 0.15,
                ModItems.MANUSCRIPT_HUSBANDRY.get(), 0.10);
        add(expected, "chests/igloo_chest", ModItems.MANUSCRIPT_PURIFICATION.get(), 0.25,
                ModItems.MANUSCRIPT_TEMPERANCE.get(), 0.20);
        add(expected, "chests/desert_pyramid", ModItems.MANUSCRIPT_PURIFICATION.get(), 0.05,
                ModItems.MANUSCRIPT_TEMPERANCE.get(), 0.05);
        add(expected, "chests/shipwreck_supply", ModItems.MANUSCRIPT_ADAPTATION.get(), 0.15,
                ModItems.MANUSCRIPT_WILDS.get(), 0.05);
        add(expected, "chests/underwater_ruin_big", ModItems.MANUSCRIPT_ADAPTATION.get(), 0.08);
        add(expected, "chests/underwater_ruin_small", ModItems.MANUSCRIPT_ADAPTATION.get(), 0.08);
        add(expected, "chests/buried_treasure", ModItems.MANUSCRIPT_ADAPTATION.get(), 0.10);
        add(expected, "chests/ruined_portal", ModItems.MANUSCRIPT_TEMPERANCE.get(), 0.08);
        add(expected, "chests/stronghold_library", ModItems.MANUSCRIPT_UNDEAD.get(), 0.25);
        add(expected, "chests/ancient_city", ModItems.MANUSCRIPT_UNDEAD.get(), 0.10);
        add(expected, "chests/abandoned_mineshaft", ModItems.MANUSCRIPT_DETERRENCE.get(), 0.10);
        add(expected, "chests/jungle_temple", ModItems.MANUSCRIPT_DETERRENCE.get(), 0.20,
                ModItems.MANUSCRIPT_WILDS.get(), 0.10);
        add(expected, "chests/pillager_outpost", ModItems.MANUSCRIPT_DETERRENCE.get(), 0.15);
        add(expected, "chests/village/village_butcher", ModItems.MANUSCRIPT_HUSBANDRY.get(), 0.15);
        add(expected, "chests/village/village_shepherd", ModItems.MANUSCRIPT_HUSBANDRY.get(), 0.15);
        add(expected, "archaeology/trail_ruins_rare", ModItems.MANUSCRIPT_WILDS.get(), 0.07);

        Set<Item> manuscriptSet = new HashSet<>(ModItems.manuscriptItems());
        LootParams chestParams = new LootParams.Builder(helper.getLevel())
                .withParameter(LootContextParams.ORIGIN, BlockPos.ZERO.getCenter())
                .create(LootContextParamSets.CHEST);
        for (Map.Entry<ResourceLocation, Map<Item, Double>> source : expected.entrySet()) {
            LootTable table = helper.getLevel().getServer().reloadableRegistries().getLootTable(
                    ResourceKey.create(Registries.LOOT_TABLE, source.getKey()));
            Map<Item, Integer> observed = new HashMap<>();
            int noManuscript = 0;
            int maxManuscripts = 0;
            boolean ordinaryLootObserved = false;
            for (int roll = 0; roll < STATISTICAL_ROLLS; roll++) {
                List<ItemStack> generated = table.getRandomItems(chestParams, 17_000_003L + roll);
                if (source.getKey().getPath().startsWith("archaeology/")) {
                    helper.assertTrue(generated.size() == 1 && generated.getFirst().getCount() == 1,
                            "Rare trail-ruins archaeology must yield exactly one reward");
                }
                int manuscriptCount = 0;
                for (ItemStack stack : generated) {
                    if (manuscriptSet.contains(stack.getItem())) {
                        manuscriptCount += stack.getCount();
                        observed.merge(stack.getItem(), stack.getCount(), Integer::sum);
                    } else if (!stack.isEmpty()) {
                        ordinaryLootObserved = true;
                    }
                }
                maxManuscripts = Math.max(maxManuscripts, manuscriptCount);
                if (manuscriptCount == 0) {
                    noManuscript++;
                }
            }
            helper.assertTrue(maxManuscripts <= 1, source.getKey() + " generated more than one manuscript");
            for (Map.Entry<Item, Double> outcome : source.getValue().entrySet()) {
                double frequency = observed.getOrDefault(outcome.getKey(), 0) / (double) STATISTICAL_ROLLS;
                double tolerance = Math.max(0.002, 6.0 * Math.sqrt(outcome.getValue() * (1.0 - outcome.getValue()) / STATISTICAL_ROLLS));
                helper.assertTrue(Math.abs(frequency - outcome.getValue()) <= tolerance,
                        source.getKey() + " manuscript frequency was outside statistical tolerance");
                System.out.printf("[Roots & Remedies] loot %s %s expected=%.4f observed=%.4f%n",
                        source.getKey(), outcome.getKey(), outcome.getValue(), frequency);
            }
            double expectedNone = 1.0 - source.getValue().values().stream().mapToDouble(Double::doubleValue).sum();
            double observedNone = noManuscript / (double) STATISTICAL_ROLLS;
            helper.assertTrue(Math.abs(observedNone - expectedNone) < 0.01,
                    source.getKey() + " no-manuscript frequency was incorrect");
            helper.assertTrue(ordinaryLootObserved, source.getKey() + " did not preserve any ordinary reward");
        }

        LootTable unapproved = helper.getLevel().getServer().reloadableRegistries().getLootTable(
                ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.withDefaultNamespace("chests/spawn_bonus_chest")));
        for (int roll = 0; roll < 10_000; roll++) {
            helper.assertTrue(unapproved.getRandomItems(chestParams, 81_000L + roll).stream()
                            .noneMatch(stack -> manuscriptSet.contains(stack.getItem())),
                    "An unapproved loot table generated a manuscript");
        }
        helper.succeed();
    }

    private static void add(Map<ResourceLocation, Map<Item, Double>> sources, String path, Item item, double chance) {
        sources.put(ResourceLocation.withDefaultNamespace(path), Map.of(item, chance));
    }

    private static void add(Map<ResourceLocation, Map<Item, Double>> sources, String path,
                            Item first, double firstChance, Item second, double secondChance) {
        sources.put(ResourceLocation.withDefaultNamespace(path), Map.of(first, firstChance, second, secondChance));
    }
}
