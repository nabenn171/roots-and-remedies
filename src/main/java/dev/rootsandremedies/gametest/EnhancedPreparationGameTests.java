package dev.rootsandremedies.gametest;

import dev.rootsandremedies.RootsAndRemedies;
import dev.rootsandremedies.enhancement.EnhancementHelper;
import dev.rootsandremedies.item.ManuscriptItem;
import dev.rootsandremedies.item.MultiDosePreparationItem;
import dev.rootsandremedies.knowledge.ManuscriptDiscipline;
import dev.rootsandremedies.registry.ModDataComponents;
import dev.rootsandremedies.registry.ModItems;
import dev.rootsandremedies.registry.ModMobEffects;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RootsAndRemedies.MOD_ID)
@PrefixGameTestTemplate(false)
public final class EnhancedPreparationGameTests {
    private static final int STATISTICAL_ROLLS = 100_000;

    private EnhancedPreparationGameTests() {
    }

    @GameTest(templateNamespace = "minecraft", template = "bastion/mobs/empty", timeoutTicks = 300)
    public static void allEnhancementRecipesAndComponents(GameTestHelper helper) {
        int successfulCombinations = 0;
        for (ManuscriptDiscipline discipline : ManuscriptDiscipline.values()) {
            ManuscriptItem manuscript = ModItems.manuscriptItems().stream()
                    .filter(candidate -> candidate.discipline() == discipline)
                    .findFirst()
                    .orElseThrow();
            ManuscriptItem wrongManuscript = ModItems.manuscriptItems().stream()
                    .filter(candidate -> candidate.discipline() != discipline)
                    .findFirst()
                    .orElseThrow();
            for (ResourceLocation preparationId : discipline.preparationIds()) {
                Item preparation = BuiltInRegistries.ITEM.get(preparationId);
                RecipeHolder<?> holder = helper.getLevel().getRecipeManager()
                        .byKey(ResourceLocation.fromNamespaceAndPath(
                                RootsAndRemedies.MOD_ID, "enhance_" + preparationId.getPath()))
                        .orElseThrow(() -> new IllegalStateException("Missing enhancement recipe for " + preparationId));
                CraftingRecipe recipe = (CraftingRecipe) holder.value();

                verifyKnowledgeInput(helper, recipe, preparation, new ItemStack(manuscript));
                successfulCombinations++;
                verifyKnowledgeInput(helper, recipe, preparation, new ItemStack(ModItems.HERBALISTS_GUIDE.get()));
                successfulCombinations++;

                CraftingInput wrong = input(new ItemStack(preparation), new ItemStack(wrongManuscript));
                helper.assertTrue(!recipe.matches(wrong, helper.getLevel()),
                        preparationId + " accepted the wrong manuscript discipline");
                CraftingInput extra = CraftingInput.of(2, 2, List.of(
                        new ItemStack(preparation), new ItemStack(manuscript),
                        new ItemStack(net.minecraft.world.item.Items.STICK), ItemStack.EMPTY));
                helper.assertTrue(!recipe.matches(extra, helper.getLevel()),
                        preparationId + " accepted an extra crafting ingredient");

                ItemStack alreadyEnhanced = EnhancementHelper.enhancedStack(preparation);
                helper.assertTrue(!recipe.matches(input(alreadyEnhanced, new ItemStack(manuscript)), helper.getLevel()),
                        preparationId + " allowed enhancement to be applied twice");
                if (preparation instanceof MultiDosePreparationItem) {
                    ItemStack partial = new ItemStack(preparation);
                    partial.set(ModDataComponents.REMAINING_DOSES.get(), 2);
                    helper.assertTrue(!recipe.matches(input(partial, new ItemStack(manuscript)), helper.getLevel()),
                            preparationId + " accepted a partially used container");
                }
            }
        }
        helper.assertTrue(successfulCombinations == 34,
                "All 17 manuscript and all 17 Herbalist's Guide combinations must succeed");
        helper.succeed();
    }

    private static void verifyKnowledgeInput(
            GameTestHelper helper, CraftingRecipe recipe, Item preparation, ItemStack knowledge
    ) {
        CraftingInput input = input(new ItemStack(preparation), knowledge);
        helper.assertTrue(recipe.matches(input, helper.getLevel()),
                preparation + " did not match its approved knowledge source");
        ItemStack result = recipe.assemble(input, helper.getLevel().registryAccess());
        helper.assertTrue(result.is(preparation) && result.getCount() == 1 && EnhancementHelper.isEnhanced(result),
                preparation + " did not produce one enhanced copy of itself");
        helper.assertTrue(!ItemStack.isSameItemSameComponents(new ItemStack(preparation), result),
                preparation + " base and enhanced stacks must remain component-distinct");
        if (preparation instanceof MultiDosePreparationItem) {
            helper.assertTrue(MultiDosePreparationItem.getRemainingDoses(result) == MultiDosePreparationItem.MAX_DOSES,
                    preparation + " enhancement result must be a full three-dose container");
            result.set(ModDataComponents.REMAINING_DOSES.get(), 2);
        }
        Tag saved = result.save(helper.getLevel().registryAccess());
        ItemStack restored = ItemStack.parse(helper.getLevel().registryAccess(), saved).orElseThrow();
        helper.assertTrue(EnhancementHelper.isEnhanced(restored),
                preparation + " enhanced state must survive item serialization");
        if (preparation instanceof MultiDosePreparationItem) {
            helper.assertTrue(MultiDosePreparationItem.getRemainingDoses(restored) == 2,
                    preparation + " enhanced and partial-dose state must survive together");
        }
        NonNullList<ItemStack> remainder = recipe.getRemainingItems(input);
        helper.assertTrue(remainder.get(1).is(knowledge.getItem()) && remainder.get(1).getCount() == 1,
                preparation + " must return exactly one reusable manuscript or guide");

        ItemStack stackedKnowledge = knowledge.copyWithCount(Math.min(knowledge.getMaxStackSize(), 8));
        NonNullList<ItemStack> stackedRemainder = recipe.getRemainingItems(
                input(new ItemStack(preparation), stackedKnowledge));
        helper.assertTrue(stackedRemainder.get(1).is(knowledge.getItem()) && stackedRemainder.get(1).getCount() == 1,
                preparation + " stacked knowledge input must return one item per craft");
        if (preparation.getDefaultMaxStackSize() > 1) {
            ItemStack stackedPreparation = new ItemStack(preparation, Math.min(8, preparation.getDefaultMaxStackSize()));
            helper.assertTrue(recipe.matches(input(stackedPreparation, knowledge.copyWithCount(1)), helper.getLevel()),
                    preparation + " stacked preparation input must still craft one result at a time");
        }
    }

    private static CraftingInput input(ItemStack preparation, ItemStack knowledge) {
        return CraftingInput.of(2, 1, List.of(preparation, knowledge));
    }

    @GameTest(templateNamespace = "minecraft", template = "bastion/mobs/empty", timeoutTicks = 320)
    public static void approvedEnhancedValuesUseGameplayPaths(GameTestHelper helper) {
        Player curePlayer = helper.makeMockPlayer(GameType.SURVIVAL);
        curePlayer.setHealth(10.0F);
        ItemStack enhancedCure = EnhancementHelper.enhancedStack(ModItems.CURE_ALL.get());
        ItemStack partialCure = ModItems.CURE_ALL.get().finishUsingItem(enhancedCure, helper.getLevel(), curePlayer);
        helper.assertTrue(curePlayer.getHealth() == 13.0F, "Enhanced Cure-all must restore exactly 3 HP");
        helper.assertTrue(EnhancementHelper.isEnhanced(partialCure)
                        && MultiDosePreparationItem.getRemainingDoses(partialCure) == 2,
                "Enhanced identity must survive partial multi-dose consumption");

        Player baseWrapPlayer = healingPlayer(helper, 3);
        ModItems.MEDICINAL_WRAP.get().finishUsingItem(
                new ItemStack(ModItems.MEDICINAL_WRAP.get()), helper.getLevel(), baseWrapPlayer);
        MobEffectInstance baseWrap = baseWrapPlayer.getEffect(ModMobEffects.HEALING_TREATMENT);
        helper.assertTrue(baseWrap != null && baseWrap.getDuration() == 60 && baseWrap.getAmplifier() == 0,
                "Base Medicinal Wrap must schedule 6 HP over 60 ticks");
        helper.assertTrue(baseWrapPlayer.getFoodData().getFoodLevel() == 0,
                "Base Medicinal Wrap must cost three food reserve points");

        Player enhancedWrapPlayer = healingPlayer(helper, 2);
        ModItems.MEDICINAL_WRAP.get().finishUsingItem(
                EnhancementHelper.enhancedStack(ModItems.MEDICINAL_WRAP.get()), helper.getLevel(), enhancedWrapPlayer);
        MobEffectInstance enhancedWrap = enhancedWrapPlayer.getEffect(ModMobEffects.HEALING_TREATMENT);
        helper.assertTrue(enhancedWrap != null && enhancedWrap.getDuration() == 40 && enhancedWrap.getAmplifier() == 1,
                "Enhanced Medicinal Wrap must schedule 6 HP over 40 ticks");
        helper.assertTrue(enhancedWrapPlayer.getFoodData().getFoodLevel() == 0,
                "Enhanced Medicinal Wrap must cost two food reserve points");

        Player dressingPlayer = healingPlayer(helper, 0);
        ModItems.WOUND_DRESSING.get().finishUsingItem(
                EnhancementHelper.enhancedStack(ModItems.WOUND_DRESSING.get()), helper.getLevel(), dressingPlayer);
        MobEffectInstance dressing = dressingPlayer.getEffect(ModMobEffects.HEALING_TREATMENT);
        helper.assertTrue(dressing != null && dressing.getDuration() == 200 && dressing.getAmplifier() == 3,
                "Enhanced Wound Dressing must schedule 6 HP over 200 ticks");

        Player animalPlayer = helper.makeMockPlayer(GameType.SURVIVAL);
        Cow salveCow = helper.spawn(EntityType.COW, new BlockPos(2, 2, 2));
        salveCow.setHealth(2.0F);
        float expectedSalveHealth = Math.min(
                salveCow.getMaxHealth(), 2.0F + salveCow.getMaxHealth() * 0.75F);
        animalPlayer.setItemInHand(InteractionHand.MAIN_HAND,
                EnhancementHelper.enhancedStack(ModItems.SHEPHERDS_SALVE.get()));
        helper.assertTrue(ModItems.SHEPHERDS_SALVE.get().tryApply(
                        animalPlayer, salveCow, InteractionHand.MAIN_HAND),
                "Enhanced Shepherd's Salve must apply to an injured eligible animal");
        helper.assertTrue(salveCow.getHealth() == expectedSalveHealth,
                "Enhanced Shepherd's Salve must restore 75% of the target's maximum HP");

        Cow feedCow = helper.spawn(EntityType.COW, new BlockPos(3, 2, 2));
        feedCow.setHealth(4.0F);
        feedCow.addEffect(new MobEffectInstance(MobEffects.POISON, 200));
        animalPlayer.setItemInHand(InteractionHand.MAIN_HAND,
                EnhancementHelper.enhancedStack(ModItems.RECOVERY_FEED.get()));
        helper.assertTrue(ModItems.RECOVERY_FEED.get().tryApply(
                        animalPlayer, feedCow, InteractionHand.MAIN_HAND),
                "Enhanced Recovery Feed must apply when a harmful effect is removable");
        helper.assertTrue(!feedCow.hasEffect(MobEffects.POISON) && feedCow.getHealth() == 8.0F,
                "Enhanced Recovery Feed must remove the harmful effect and restore exactly 4 HP");

        List<PersistentExpectation> persistent = List.of(
                new PersistentExpectation(ModItems.HERBAL_ANTIDOTE.get(), ModMobEffects.HERBAL_ANTIDOTE, 1_200),
                new PersistentExpectation(ModItems.MOVEMENT_SALVE.get(), ModMobEffects.MOVEMENT_SALVE, 3_600),
                new PersistentExpectation(ModItems.DIVERS_TONIC.get(), ModMobEffects.DIVERS_TONIC, 3_000),
                new PersistentExpectation(ModItems.EMBER_SALVE.get(), ModMobEffects.EMBER_SALVE, 3_000),
                new PersistentExpectation(ModItems.FROST_SALVE.get(), ModMobEffects.FROST_SALVE, 4_200),
                new PersistentExpectation(ModItems.CARRION_BALM.get(), ModMobEffects.CARRION_BALM, 1_200),
                new PersistentExpectation(ModItems.WOLF_MUSK.get(), ModMobEffects.WOLF_MUSK, 900),
                new PersistentExpectation(ModItems.CREEPER_MUSK.get(), ModMobEffects.CREEPER_MUSK, 1_200),
                new PersistentExpectation(ModItems.FELINE_MUSK.get(), ModMobEffects.FELINE_MUSK, 900),
                new PersistentExpectation(ModItems.SILVERFISH_REPELLENT.get(), ModMobEffects.SILVERFISH_REPELLENT, 1_800),
                new PersistentExpectation(ModItems.ANGLERS_BAIT.get(), ModMobEffects.ANGLERS_BAIT, 2_700),
                new PersistentExpectation(ModItems.HOGLIN_REPELLENT.get(), ModMobEffects.HOGLIN_REPELLENT, 1_200)
        );
        for (PersistentExpectation expectation : persistent) {
            Player effectPlayer = helper.makeMockPlayer(GameType.SURVIVAL);
            expectation.item().finishUsingItem(
                    EnhancementHelper.enhancedStack(expectation.item()), helper.getLevel(), effectPlayer);
            MobEffectInstance effect = effectPlayer.getEffect(expectation.effect());
            helper.assertTrue(effect != null && effect.getDuration() == expectation.duration(),
                    expectation.item() + " did not apply its approved enhanced duration");
        }

        runHealingSchedule(baseWrapPlayer, 60, 0);
        runHealingSchedule(enhancedWrapPlayer, 40, 1);
        runHealingSchedule(dressingPlayer, 200, 3);
        helper.assertTrue(baseWrapPlayer.getHealth() == 16.0F,
                "Base Medicinal Wrap must deliver exactly 6 HP");
        helper.assertTrue(enhancedWrapPlayer.getHealth() == 16.0F,
                "Enhanced Medicinal Wrap must deliver exactly 6 HP");
        helper.assertTrue(dressingPlayer.getHealth() == 16.0F,
                "Enhanced Wound Dressing must deliver exactly 6 HP");
        helper.succeed();
    }

    private static Player healingPlayer(GameTestHelper helper, int foodLevel) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setHealth(10.0F);
        player.getFoodData().setFoodLevel(foodLevel);
        player.getFoodData().setSaturation(0.0F);
        return player;
    }

    private static void runHealingSchedule(Player player, int duration, int amplifier) {
        MobEffect healing = ModMobEffects.HEALING_TREATMENT.value();
        for (int remaining = duration; remaining >= 1; remaining--) {
            if (healing.shouldApplyEffectTickThisTick(remaining, amplifier)) {
                healing.applyEffectTick(player, amplifier);
            }
        }
    }

    @GameTest(templateNamespace = "minecraft", template = "bastion/mobs/empty", timeoutTicks = 500)
    public static void basePreparationLootMatchesConditionalDistribution(GameTestHelper helper) {
        Map<String, LootExpectation> expected = Map.ofEntries(
                entry("chests/village/village_temple", 0.15, 0.04, "cure_all", "herbal_antidote"),
                entry("chests/simple_dungeon", 0.22, 0.05, "wound_dressing", "medicinal_wrap", "carrion_balm"),
                entry("chests/woodland_mansion", 0.25, 0.04, "feline_musk", "wolf_musk"),
                entry("chests/igloo_chest", 0.45, 0.05, "frost_salve"),
                entry("chests/shipwreck_supply", 0.20, 0.05, "divers_tonic", "anglers_bait"),
                entry("chests/ruined_portal", 0.08, 0.04, "ember_salve"),
                entry("chests/abandoned_mineshaft", 0.10, 0.04, "movement_salve", "silverfish_repellent"),
                entry("chests/jungle_temple", 0.30, 0.04, "herbal_antidote", "creeper_musk"),
                entry("chests/pillager_outpost", 0.15, 0.03, "medicinal_wrap", "wound_dressing"),
                entry("chests/village/village_shepherd", 0.15, 0.04, "shepherds_salve", "recovery_feed"),
                entry("chests/bastion_hoglin_stable", 0.0, 0.04, "hoglin_repellent")
        );
        Set<Item> manuscripts = new HashSet<>(ModItems.manuscriptItems());
        Set<Item> allPreparations = new HashSet<>(ModItems.basePreparationItems());
        LootParams params = new LootParams.Builder(helper.getLevel())
                .withParameter(LootContextParams.ORIGIN, BlockPos.ZERO.getCenter())
                .create(LootContextParamSets.CHEST);

        for (Map.Entry<String, LootExpectation> source : expected.entrySet()) {
            ResourceLocation id = ResourceLocation.withDefaultNamespace(source.getKey());
            LootTable table = helper.getLevel().getServer().reloadableRegistries().getLootTable(
                    ResourceKey.create(Registries.LOOT_TABLE, id));
            Map<Item, Integer> observed = new HashMap<>();
            boolean ordinaryLootObserved = false;
            int noRootsReward = 0;
            for (int roll = 0; roll < STATISTICAL_ROLLS; roll++) {
                List<ItemStack> generated = table.getRandomItems(params, 39_000_007L + roll);
                int rootsRewards = 0;
                for (ItemStack stack : generated) {
                    if (manuscripts.contains(stack.getItem()) || allPreparations.contains(stack.getItem())) {
                        rootsRewards += stack.getCount();
                    }
                    if (allPreparations.contains(stack.getItem())) {
                        helper.assertTrue(!EnhancementHelper.isEnhanced(stack),
                                id + " generated an enhanced preparation");
                        observed.merge(stack.getItem(), stack.getCount(), Integer::sum);
                    } else if (!manuscripts.contains(stack.getItem()) && !stack.isEmpty()) {
                        ordinaryLootObserved = true;
                    }
                }
                helper.assertTrue(rootsRewards <= 1, id + " generated more than one Roots & Remedies reward");
                if (rootsRewards == 0) {
                    noRootsReward++;
                }
            }
            LootExpectation expectation = source.getValue();
            double expectedEach = (1.0 - expectation.manuscriptChance())
                    * expectation.conditionalChance() / expectation.preparations().size();
            for (Item preparation : expectation.preparations()) {
                double actual = observed.getOrDefault(preparation, 0) / (double) STATISTICAL_ROLLS;
                double tolerance = Math.max(0.0015,
                        6.0 * Math.sqrt(expectedEach * (1.0 - expectedEach) / STATISTICAL_ROLLS));
                helper.assertTrue(Math.abs(actual - expectedEach) <= tolerance,
                        id + " conditional preparation frequency was outside statistical tolerance");
                System.out.printf("[Roots & Remedies] preparation loot %s %s expected=%.5f observed=%.5f%n",
                        id, BuiltInRegistries.ITEM.getKey(preparation), expectedEach, actual);
            }
            double expectedNoReward = 1.0 - expectation.manuscriptChance()
                    - (1.0 - expectation.manuscriptChance()) * expectation.conditionalChance();
            double actualNoReward = noRootsReward / (double) STATISTICAL_ROLLS;
            helper.assertTrue(Math.abs(actualNoReward - expectedNoReward) < 0.01,
                    id + " no-Roots-reward frequency was incorrect");
            System.out.printf("[Roots & Remedies] preparation loot %s no_reward expected=%.5f observed=%.5f%n",
                    id, expectedNoReward, actualNoReward);
            helper.assertTrue(ordinaryLootObserved, id + " did not preserve ordinary vanilla loot");
        }

        LootTable unapproved = helper.getLevel().getServer().reloadableRegistries().getLootTable(
                ResourceKey.create(Registries.LOOT_TABLE,
                        ResourceLocation.withDefaultNamespace("chests/spawn_bonus_chest")));
        for (int roll = 0; roll < 10_000; roll++) {
            helper.assertTrue(unapproved.getRandomItems(params, 91_000L + roll).stream()
                            .noneMatch(stack -> allPreparations.contains(stack.getItem())),
                    "An unapproved loot table generated a preparation");
        }
        helper.succeed();
    }

    private static Map.Entry<String, LootExpectation> entry(
            String table, double manuscriptChance, double conditionalChance, String... preparationPaths
    ) {
        List<Item> preparations = java.util.Arrays.stream(preparationPaths)
                .map(path -> BuiltInRegistries.ITEM.get(
                        ResourceLocation.fromNamespaceAndPath(RootsAndRemedies.MOD_ID, path)))
                .toList();
        return Map.entry(table, new LootExpectation(manuscriptChance, conditionalChance, preparations));
    }

    private record LootExpectation(double manuscriptChance, double conditionalChance, List<Item> preparations) {
    }

    private record PersistentExpectation(Item item, Holder<MobEffect> effect, int duration) {
    }
}
