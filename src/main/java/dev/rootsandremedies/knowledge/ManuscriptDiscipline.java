package dev.rootsandremedies.knowledge;

import dev.rootsandremedies.RootsAndRemedies;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/** Central manuscript-to-preparation mapping retained for future enhancement crafting. */
public enum ManuscriptDiscipline {
    RESTORATION("restoration", List.of("cure_all", "medicinal_wrap", "wound_dressing")),
    PURIFICATION("purification", List.of("herbal_antidote", "recovery_feed")),
    ADAPTATION("adaptation", List.of("movement_salve", "divers_tonic")),
    TEMPERANCE("temperance", List.of("ember_salve", "frost_salve")),
    UNDEAD("undead", List.of("carrion_balm", "wolf_musk")),
    DETERRENCE("deterrence", List.of("creeper_musk", "feline_musk", "silverfish_repellent")),
    HUSBANDRY("husbandry", List.of("shepherds_salve")),
    WILDS("wilds", List.of("anglers_bait", "hoglin_repellent"));

    private final String id;
    private final List<ResourceLocation> preparationIds;

    ManuscriptDiscipline(String id, List<String> preparationPaths) {
        this.id = id;
        this.preparationIds = preparationPaths.stream()
                .map(path -> ResourceLocation.fromNamespaceAndPath(RootsAndRemedies.MOD_ID, path))
                .toList();
    }

    public String id() {
        return id;
    }

    public List<ResourceLocation> preparationIds() {
        return preparationIds;
    }

    public List<Component> preparationNames() {
        return preparationIds.stream()
                .map(BuiltInRegistries.ITEM::get)
                .map(item -> item.getDescription())
                .toList();
    }
}
