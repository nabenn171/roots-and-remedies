package dev.rootsandremedies.gametest;

import dev.rootsandremedies.RootsAndRemedies;
import dev.rootsandremedies.item.EmberSalveItem;
import dev.rootsandremedies.item.EnvironmentalSalveItem;
import dev.rootsandremedies.item.FrostSalveItem;
import dev.rootsandremedies.item.HerbalAntidoteItem;
import dev.rootsandremedies.item.MovementSalveItem;
import dev.rootsandremedies.item.MultiDosePreparationItem;
import dev.rootsandremedies.registry.ModDataComponents;
import dev.rootsandremedies.registry.ModItems;
import dev.rootsandremedies.registry.ModMobEffects;
import net.minecraft.core.Holder;
import net.minecraft.nbt.Tag;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RootsAndRemedies.MOD_ID)
@PrefixGameTestTemplate(false)
public final class BalancingGameTests {
    private BalancingGameTests() {
    }

    @GameTest(templateNamespace = "minecraft", template = "bastion/mobs/empty", timeoutTicks = 100)
    public static void balancedDurationsAndContainerReturns(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);

        verifySalve(helper, player, ModItems.MOVEMENT_SALVE.get(), ModMobEffects.MOVEMENT_SALVE,
                MovementSalveItem.EFFECT_DURATION_TICKS);
        verifySalve(helper, player, ModItems.EMBER_SALVE.get(), ModMobEffects.EMBER_SALVE,
                EmberSalveItem.EFFECT_DURATION_TICKS);
        verifySalve(helper, player, ModItems.FROST_SALVE.get(), ModMobEffects.FROST_SALVE,
                FrostSalveItem.EFFECT_DURATION_TICKS);

        ItemStack antidote = new ItemStack(ModItems.HERBAL_ANTIDOTE.get());
        ItemStack antidoteAfterUse = ModItems.HERBAL_ANTIDOTE.get().finishUsingItem(antidote, helper.getLevel(), player);
        helper.assertTrue(MultiDosePreparationItem.getRemainingDoses(antidoteAfterUse) == 2,
                "Herbal Antidote must retain its multi-dose lifecycle");
        helper.assertTrue(player.getEffect(ModMobEffects.HERBAL_ANTIDOTE).getDuration()
                        == HerbalAntidoteItem.EFFECT_DURATION_TICKS,
                "Herbal Antidote must last 900 ticks");
        Tag savedPartialStack = antidoteAfterUse.save(helper.getLevel().registryAccess());
        ItemStack restoredPartialStack = ItemStack.parse(helper.getLevel().registryAccess(), savedPartialStack)
                .orElseThrow(() -> new IllegalStateException("Partial preparation did not deserialize"));
        helper.assertTrue(MultiDosePreparationItem.getRemainingDoses(restoredPartialStack) == 2,
                "Partial dose data must persist through item serialization");

        ItemStack finalAntidoteDose = new ItemStack(ModItems.HERBAL_ANTIDOTE.get());
        finalAntidoteDose.set(ModDataComponents.REMAINING_DOSES.get(), 1);
        helper.assertTrue(
                ModItems.HERBAL_ANTIDOTE.get().finishUsingItem(finalAntidoteDose, helper.getLevel(), player)
                        .is(Items.GLASS_BOTTLE),
                "A bottled preparation must still return a glass bottle after its final dose"
        );

        player.getAbilities().instabuild = true;
        ItemStack creativeSalve = new ItemStack(ModItems.MOVEMENT_SALVE.get());
        ItemStack creativeResult = ModItems.MOVEMENT_SALVE.get()
                .finishUsingItem(creativeSalve, helper.getLevel(), player);
        helper.assertTrue(creativeResult == creativeSalve, "Creative salve use must preserve the held stack");
        helper.assertTrue(player.getInventory().countItem(Items.BOWL) == 0,
                "Creative salve use must not create a bowl");

        helper.succeed();
    }

    private static void verifySalve(
            GameTestHelper helper,
            Player player,
            EnvironmentalSalveItem salve,
            Holder<MobEffect> effect,
            int expectedDurationTicks
    ) {
        player.removeAllEffects();
        ItemStack result = salve.finishUsingItem(new ItemStack(salve), helper.getLevel(), player);
        helper.assertTrue(result.is(Items.BOWL) && result.getCount() == 1,
                "A single-use salve must return exactly one bowl");
        helper.assertTrue(player.hasEffect(effect), "Salve use must apply its configured protective effect");
        helper.assertTrue(player.getEffect(effect).getDuration() == expectedDurationTicks,
                "Salve must use its approved duration");
    }
}
