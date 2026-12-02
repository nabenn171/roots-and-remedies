package dev.rootsandremedies.gametest;

import dev.rootsandremedies.RootsAndRemedies;
import dev.rootsandremedies.event.ExplorationRemedyEvents;
import dev.rootsandremedies.fishing.AnglersBaitFishing;
import dev.rootsandremedies.item.AnglersBaitItem;
import dev.rootsandremedies.item.DiversTonicItem;
import dev.rootsandremedies.item.MultiDosePreparationItem;
import dev.rootsandremedies.registry.ModItems;
import dev.rootsandremedies.registry.ModMobEffects;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import net.minecraft.core.NonNullList;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.EffectCures;
import net.neoforged.neoforge.event.entity.living.LivingBreatheEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RootsAndRemedies.MOD_ID)
@PrefixGameTestTemplate(false)
public final class ExplorationPreparationGameTests {
    private ExplorationPreparationGameTests() {
    }

    @GameTest(templateNamespace = "minecraft", template = "bastion/mobs/empty", timeoutTicks = 100)
    public static void explorationPreparationsLifecycleMechanicsAndRecipes(GameTestHelper helper) {
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        DiversTonicItem tonic = ModItems.DIVERS_TONIC.get();
        AnglersBaitItem bait = ModItems.ANGLERS_BAIT.get();

        ItemStack tonicStack = new ItemStack(tonic);
        helper.assertTrue(tonicStack.getMaxStackSize() == 16, "Diver's Tonic must stack to 16");
        helper.assertTrue(tonic.getUseDuration(tonicStack, player) == 32, "Diver's Tonic must take 32 ticks");
        helper.assertTrue(tonic.getUseAnimation(tonicStack) == UseAnim.DRINK, "Diver's Tonic must use the drinking animation");
        player.setAirSupply(123);
        ItemStack tonicResult = tonic.finishUsingItem(tonicStack, helper.getLevel(), player);
        helper.assertTrue(tonicResult.is(Items.GLASS_BOTTLE), "Diver's Tonic must return one glass bottle");
        helper.assertTrue(player.getAirSupply() == 123, "Applying Diver's Tonic must not restore oxygen");
        helper.assertTrue(player.getEffect(ModMobEffects.DIVERS_TONIC).getDuration() == 1_800,
                "Diver's Tonic must last 1,800 ticks");

        int consumedAir = 0;
        player.setAirSupply(300);
        for (int attempt = 0; attempt < 100; attempt++) {
            LivingBreatheEvent breatheEvent = new LivingBreatheEvent(player, false, 1, 4);
            ExplorationRemedyEvents.onLivingBreathe(breatheEvent);
            consumedAir += breatheEvent.getConsumeAirAmount();
        }
        helper.assertTrue(consumedAir == 50,
                "Diver's Tonic must consume exactly half of eligible positive-air opportunities");

        player.setAirSupply(0);
        LivingBreatheEvent depletedAir = new LivingBreatheEvent(player, false, 1, 4);
        ExplorationRemedyEvents.onLivingBreathe(depletedAir);
        helper.assertTrue(depletedAir.getConsumeAirAmount() == 1,
                "Diver's Tonic must not slow normal depleted-air drowning cadence");
        LivingBreatheEvent surfacing = new LivingBreatheEvent(player, true, 1, 4);
        ExplorationRemedyEvents.onLivingBreathe(surfacing);
        helper.assertTrue(surfacing.getRefillAirAmount() == 4 && surfacing.canBreathe(),
                "Diver's Tonic must not change surfacing air recovery");
        LivingBreatheEvent vanillaProtection = new LivingBreatheEvent(player, false, 0, 0);
        ExplorationRemedyEvents.onLivingBreathe(vanillaProtection);
        helper.assertTrue(vanillaProtection.getConsumeAirAmount() == 0,
                "Diver's Tonic must not add consumption when vanilla protection prevented it");

        ItemStack baitStack = new ItemStack(bait);
        helper.assertTrue(baitStack.getMaxStackSize() == 16, "Angler's Bait must stack to 16");
        helper.assertTrue(bait.getUseDuration(baitStack, player) == 20, "Angler's Bait must take 20 ticks");
        helper.assertTrue(bait.getUseAnimation(baitStack) == UseAnim.BRUSH, "Angler's Bait must use the brush animation");
        ItemStack baitResult = bait.finishUsingItem(baitStack, helper.getLevel(), player);
        helper.assertTrue(baitResult.isEmpty(), "Angler's Bait must return no container");
        helper.assertTrue(player.getEffect(ModMobEffects.ANGLERS_BAIT).getDuration() == 1_800,
                "Angler's Bait must last 1,800 ticks");
        helper.assertTrue(!player.hasEffect(ModMobEffects.DIVERS_TONIC),
                "Angler's Bait must replace a different persistent remedy");

        player.addEffect(new MobEffectInstance(ModMobEffects.ANGLERS_BAIT, 20));
        bait.finishUsingItem(new ItemStack(bait), helper.getLevel(), player);
        helper.assertTrue(player.getEffect(ModMobEffects.ANGLERS_BAIT).getDuration() == 1_800,
                "Reapplication must refresh rather than stack duration");
        player.removeEffectsCuredBy(EffectCures.MILK);
        helper.assertTrue(!player.hasEffect(ModMobEffects.ANGLERS_BAIT), "Milk must remove Angler's Bait");

        player.addEffect(new MobEffectInstance(ModMobEffects.DIVERS_TONIC, 1_800));
        ItemStack cureAllResult = ModItems.CURE_ALL.get().finishUsingItem(
                new ItemStack(ModItems.CURE_ALL.get()), helper.getLevel(), player);
        helper.assertTrue(!player.hasEffect(ModMobEffects.DIVERS_TONIC), "Cure-all must remove Diver's Tonic");
        helper.assertTrue(MultiDosePreparationItem.getRemainingDoses(cureAllResult) == 2,
                "Cure-all must consume exactly one dose when removing an exploration remedy");

        helper.assertTrue(AnglersBaitFishing.reduceWaitingPeriod(100) == 65, "100 fishing ticks must reduce to 65");
        helper.assertTrue(AnglersBaitFishing.reduceWaitingPeriod(600) == 390, "600 fishing ticks must reduce to 390");
        helper.assertTrue(AnglersBaitFishing.reduceWaitingPeriod(277) == 181, "Fishing reduction must round up");
        helper.assertTrue(AnglersBaitFishing.reduceWaitingPeriod(1) == 1, "Positive waits must never become instant");
        helper.assertTrue(AnglersBaitFishing.reduceWaitingPeriod(0) == 0, "Nonpositive waits must remain unchanged");
        verifyActualFishingInitialization(helper, player);

        player.getAbilities().instabuild = true;
        ItemStack creativeTonic = new ItemStack(tonic);
        helper.assertTrue(tonic.finishUsingItem(creativeTonic, helper.getLevel(), player) == creativeTonic,
                "Creative use must preserve Diver's Tonic");
        ItemStack creativeBait = new ItemStack(bait);
        helper.assertTrue(bait.finishUsingItem(creativeBait, helper.getLevel(), player) == creativeBait,
                "Creative use must preserve Angler's Bait");
        player.getAbilities().instabuild = false;

        player.removeAllEffects();
        ItemStack interrupted = new ItemStack(bait);
        player.setItemInHand(InteractionHand.OFF_HAND, interrupted);
        bait.use(helper.getLevel(), player, InteractionHand.OFF_HAND);
        player.stopUsingItem();
        helper.assertTrue(player.getOffhandItem() == interrupted && !player.hasEffect(ModMobEffects.ANGLERS_BAIT),
                "Interrupted offhand use must preserve the item and apply no effect");

        verifyRecipes(helper);
        helper.succeed();
    }

    private static void verifyRecipes(GameTestHelper helper) {
        RecipeHolder<?> tonicHolder = helper.getLevel().getRecipeManager()
                .byKey(ResourceLocation.fromNamespaceAndPath(RootsAndRemedies.MOD_ID, "divers_tonic"))
                .orElseThrow(() -> new IllegalStateException("Diver's Tonic recipe was not loaded"));
        CraftingRecipe tonicRecipe = (CraftingRecipe) tonicHolder.value();
        CraftingInput tonicInput = CraftingInput.of(2, 2, List.of(
                new ItemStack(Items.KELP),
                new ItemStack(Items.SEAGRASS),
                new ItemStack(Items.HONEY_BOTTLE),
                ItemStack.EMPTY
        ));
        helper.assertTrue(tonicRecipe.matches(tonicInput, helper.getLevel()), "Diver's Tonic recipe must match");
        ItemStack tonicOutput = tonicRecipe.assemble(tonicInput, helper.getLevel().registryAccess());
        helper.assertTrue(tonicOutput.is(ModItems.DIVERS_TONIC.get()) && tonicOutput.getCount() == 1,
                "Diver's Tonic recipe must yield one tonic");
        NonNullList<ItemStack> tonicRemainders = tonicRecipe.getRemainingItems(tonicInput);
        helper.assertTrue(tonicRemainders.stream().allMatch(ItemStack::isEmpty),
                "The incorporated honey bottle must not create a crafting remainder");

        RecipeHolder<?> baitHolder = helper.getLevel().getRecipeManager()
                .byKey(ResourceLocation.fromNamespaceAndPath(RootsAndRemedies.MOD_ID, "anglers_bait"))
                .orElseThrow(() -> new IllegalStateException("Angler's Bait recipe was not loaded"));
        CraftingRecipe baitRecipe = (CraftingRecipe) baitHolder.value();
        CraftingInput baitInput = CraftingInput.of(2, 2, List.of(
                new ItemStack(Items.SPIDER_EYE),
                new ItemStack(Items.WHEAT_SEEDS),
                new ItemStack(Items.KELP),
                ItemStack.EMPTY
        ));
        helper.assertTrue(baitRecipe.matches(baitInput, helper.getLevel()), "Angler's Bait recipe must match");
        ItemStack baitOutput = baitRecipe.assemble(baitInput, helper.getLevel().registryAccess());
        helper.assertTrue(baitOutput.is(ModItems.ANGLERS_BAIT.get()) && baitOutput.getCount() == 2,
                "Angler's Bait recipe must yield two bait items");
    }

    private static void verifyActualFishingInitialization(GameTestHelper helper, net.minecraft.world.entity.player.Player player) {
        try {
            Method catchingFish = FishingHook.class.getDeclaredMethod("catchingFish", BlockPos.class);
            catchingFish.setAccessible(true);
            Field timeUntilLured = FishingHook.class.getDeclaredField("timeUntilLured");
            timeUntilLured.setAccessible(true);
            BlockPos waterPosition = new BlockPos(1, 2, 1);
            helper.setBlock(waterPosition, Blocks.WATER);

            int[] lureReductions = {0, 100, 200, 300};
            for (int lureLevel = 0; lureLevel < lureReductions.length; lureLevel++) {
                long randomSeed = 7_311L + lureLevel;
                int vanillaWait = initializeFishingWait(
                        helper, player, catchingFish, timeUntilLured, waterPosition,
                        lureReductions[lureLevel], false, randomSeed);
                while (vanillaWait <= 0 && randomSeed < 8_311L + lureLevel) {
                    randomSeed++;
                    vanillaWait = initializeFishingWait(
                            helper, player, catchingFish, timeUntilLured, waterPosition,
                            lureReductions[lureLevel], false, randomSeed);
                }
                helper.assertTrue(vanillaWait > 0,
                        "The controlled Lure comparison must find a positive vanilla waiting period");

                int protectedWait = initializeFishingWait(
                        helper, player, catchingFish, timeUntilLured, waterPosition,
                        lureReductions[lureLevel], true, randomSeed);
                int roundingDifference = protectedWait * 100 - vanillaWait * 65;
                helper.assertTrue(protectedWait == AnglersBaitFishing.reduceWaitingPeriod(vanillaWait),
                        "The live FishingHook initializer must apply the 35% reduction after Lure");
                helper.assertTrue(protectedWait > 0 && protectedWait <= vanillaWait,
                        "Angler's Bait must preserve a valid positive wait for Lure level " + lureLevel);
                helper.assertTrue(roundingDifference >= 0 && roundingDifference < 100,
                        "The treated wait must be the rounded-up 65% value for Lure level " + lureLevel);
                System.out.printf(
                        "[Roots & Remedies] Angler comparison Lure %d: untreated=%d, treated=%d%n",
                        lureLevel, vanillaWait, protectedWait);
            }

            player.addEffect(new MobEffectInstance(ModMobEffects.ANGLERS_BAIT, 1_800));
            FishingHook onceOnlyHook = new FishingHook(player, helper.getLevel(), 0, 0);
            onceOnlyHook.getRandom().setSeed(7_311L);
            onceOnlyHook.setPos(waterPosition.getX() + 0.5, waterPosition.getY() + 0.5, waterPosition.getZ() + 0.5);
            catchingFish.invoke(onceOnlyHook, waterPosition);
            int initializedWait = timeUntilLured.getInt(onceOnlyHook);
            catchingFish.invoke(onceOnlyHook, waterPosition);
            int nextTickWait = timeUntilLured.getInt(onceOnlyHook);
            helper.assertTrue(initializedWait > 20 && nextTickWait <= initializedWait && nextTickWait >= initializedWait - 2,
                    "An initialized protected wait must receive only vanilla per-tick progress, not another 35% reduction");

            int nonpositiveVanillaWait = initializeFishingWait(
                    helper, player, catchingFish, timeUntilLured, waterPosition,
                    1_000, false, 18_421L);
            int nonpositiveProtectedWait = initializeFishingWait(
                    helper, player, catchingFish, timeUntilLured, waterPosition,
                    1_000, true, 18_421L);
            helper.assertTrue(nonpositiveVanillaWait <= 0 && nonpositiveProtectedWait == nonpositiveVanillaWait,
                    "Angler's Bait must preserve vanilla nonpositive waiting-period handling");
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Unable to inspect FishingHook wait initialization", exception);
        } finally {
            player.removeEffect(ModMobEffects.ANGLERS_BAIT);
        }
    }

    private static int initializeFishingWait(
            GameTestHelper helper,
            net.minecraft.world.entity.player.Player player,
            Method catchingFish,
            Field timeUntilLured,
            BlockPos waterPosition,
            int lureSpeed,
            boolean protectedByBait,
            long randomSeed
    ) throws ReflectiveOperationException {
        if (protectedByBait) {
            player.addEffect(new MobEffectInstance(ModMobEffects.ANGLERS_BAIT, 1_800));
        } else {
            player.removeEffect(ModMobEffects.ANGLERS_BAIT);
        }
        FishingHook hook = new FishingHook(player, helper.getLevel(), 0, lureSpeed);
        hook.getRandom().setSeed(randomSeed);
        hook.setPos(waterPosition.getX() + 0.5, waterPosition.getY() + 0.5, waterPosition.getZ() + 0.5);
        catchingFish.invoke(hook, waterPosition);
        return timeUntilLured.getInt(hook);
    }
}
