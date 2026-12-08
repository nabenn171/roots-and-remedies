package dev.rootsandremedies.gametest;

import dev.rootsandremedies.RootsAndRemedies;
import dev.rootsandremedies.advancement.ModCriteria;
import dev.rootsandremedies.advancement.PreparationActionTrigger;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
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
}
