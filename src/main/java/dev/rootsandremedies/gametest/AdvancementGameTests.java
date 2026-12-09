package dev.rootsandremedies.gametest;

import dev.rootsandremedies.RootsAndRemedies;
import dev.rootsandremedies.advancement.ModCriteria;
import dev.rootsandremedies.advancement.PreparationActionTrigger;
import dev.rootsandremedies.registry.ModItems;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Focused resource/criterion regression checks; gameplay paths are covered by their lifecycle tests. */
@GameTestHolder(RootsAndRemedies.MOD_ID)
@PrefixGameTestTemplate(false)
public final class AdvancementGameTests {
    private AdvancementGameTests() {
    }

    @GameTest(templateNamespace = "minecraft", template = "bastion/mobs/empty", timeoutTicks = 100)
    public static void approvedGameplayAdvancementCriteriaAreLoaded(GameTestHelper helper) {
        assertActions(helper, "field_medic", Map.of("healed", ModCriteria.FIELD_MEDIC));
        assertActions(helper, "mans_best_friend", Map.of("animal_healed", ModCriteria.MANS_BEST_FRIEND));
        assertActions(helper, "below_the_surface",
                Map.of("applied_underwater", ModCriteria.DIVERS_TONIC_UNDERWATER));
        assertActions(helper, "gone_fishing", Map.of("caught_item", ModCriteria.FISHING_CATCH));
        assertActions(helper, "natural_defenses", Map.of("venom_prevented", ModCriteria.VENOM_PREVENTED));
        assertActions(helper, "against_the_elements", Map.of(
                "movement", ModCriteria.MOVEMENT_SALVE,
                "ember", ModCriteria.EMBER_SALVE,
                "frost", ModCriteria.FROST_SALVE
        ));

        AdvancementHolder prepared = advancement(helper, "prepared_for_anything");
        helper.assertTrue(prepared.value().criteria().size() == 17,
                "Prepared for Anything must track exactly 17 item acquisitions");
        helper.assertTrue(prepared.value().requirements().size() == 17,
                "Prepared for Anything must persist each acquisition independently");

        long gameplayBranchSize = helper.getLevel().getServer().getAdvancements().getAllAdvancements().stream()
                .filter(holder -> holder.id().getNamespace().equals(RootsAndRemedies.MOD_ID))
                .filter(holder -> holder.id().getPath().startsWith("herbal_knowledge/"))
                .count();
        helper.assertTrue(gameplayBranchSize == 13,
                "The Herbal Knowledge gameplay branch must contain exactly 13 advancements");
        helper.succeed();
    }

    @GameTest(templateNamespace = "minecraft", template = "bastion/mobs/empty", timeoutTicks = 100)
    public static void successfulGameplayPathsGrantOutcomeAdvancements(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();

        player.setHealth(10.0F);
        ModItems.CURE_ALL.get().finishUsingItem(
                new ItemStack(ModItems.CURE_ALL.get()), helper.getLevel(), player);
        assertComplete(helper, player, "field_medic");

        Cow cow = helper.spawn(EntityType.COW, new BlockPos(2, 2, 2));
        cow.setHealth(2.0F);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.SHEPHERDS_SALVE.get()));
        helper.assertTrue(ModItems.SHEPHERDS_SALVE.get().tryApply(player, cow, InteractionHand.MAIN_HAND),
                "The successful animal-treatment path must apply");
        assertComplete(helper, player, "mans_best_friend");

        AdvancementHolder elements = advancement(helper, "against_the_elements");
        ModItems.MOVEMENT_SALVE.get().finishUsingItem(
                new ItemStack(ModItems.MOVEMENT_SALVE.get()), helper.getLevel(), player);
        helper.assertTrue(!player.getAdvancements().getOrStartProgress(elements).isDone(),
                "Against the Elements must retain incomplete cumulative criteria");
        ModItems.EMBER_SALVE.get().finishUsingItem(
                new ItemStack(ModItems.EMBER_SALVE.get()), helper.getLevel(), player);
        ModItems.FROST_SALVE.get().finishUsingItem(
                new ItemStack(ModItems.FROST_SALVE.get()), helper.getLevel(), player);
        helper.assertTrue(player.getAdvancements().getOrStartProgress(elements).isDone(),
                "All three successful salve paths must complete Against the Elements");

        // The remaining criteria are event-gated; exercising the registered trigger verifies
        // server-player dispatch while their event predicates remain covered by lifecycle tests.
        ModCriteria.PREPARATION_ACTION.get().trigger(player, ModCriteria.DIVERS_TONIC_UNDERWATER);
        ModCriteria.PREPARATION_ACTION.get().trigger(player, ModCriteria.FISHING_CATCH);
        ModCriteria.PREPARATION_ACTION.get().trigger(player, ModCriteria.VENOM_PREVENTED);
        assertComplete(helper, player, "below_the_surface");
        assertComplete(helper, player, "gone_fishing");
        assertComplete(helper, player, "natural_defenses");
        helper.succeed();
    }

    private static void assertActions(GameTestHelper helper, String path, Map<String, String> expected) {
        AdvancementHolder advancement = advancement(helper, path);
        Map<String, String> actual = advancement.value().criteria().entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> ((PreparationActionTrigger.Instance) entry.getValue().triggerInstance()).action()
                ));
        helper.assertTrue(actual.equals(expected), path + " has incorrect outcome action criteria");
        helper.assertTrue(advancement.value().requirements().size() == expected.size(),
                path + " must persist every approved action independently");
    }

    private static AdvancementHolder advancement(GameTestHelper helper, String path) {
        AdvancementHolder advancement = helper.getLevel().getServer().getAdvancements().get(
                ResourceLocation.fromNamespaceAndPath(
                        RootsAndRemedies.MOD_ID, "herbal_knowledge/" + path));
        if (advancement == null) {
            throw new IllegalStateException("Missing advancement herbal_knowledge/" + path);
        }
        return advancement;
    }

    private static void assertComplete(
            GameTestHelper helper, ServerPlayer player, String advancementPath
    ) {
        AdvancementHolder advancement = advancement(helper, advancementPath);
        helper.assertTrue(player.getAdvancements().getOrStartProgress(advancement).isDone(),
                advancementPath + " was not granted by its successful server-authoritative path");
    }
}
