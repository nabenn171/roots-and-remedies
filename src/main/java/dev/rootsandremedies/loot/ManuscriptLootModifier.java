package dev.rootsandremedies.loot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.rootsandremedies.registry.ModLootModifiers;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.LootModifier;

/** Data-driven, mutually exclusive manuscript injection for approved vanilla loot sources. */
public final class ManuscriptLootModifier extends LootModifier {
    public static final MapCodec<ManuscriptLootModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            codecStart(instance)
                    .and(Rule.CODEC.listOf().fieldOf("rules").forGetter(modifier -> modifier.rules))
                    .apply(instance, ManuscriptLootModifier::new));

    private final List<Rule> rules;

    public ManuscriptLootModifier(LootItemCondition[] conditions, List<Rule> rules) {
        super(conditions);
        this.rules = List.copyOf(rules);
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        ResourceLocation queriedTable = context.getQueriedLootTableId();
        for (Rule rule : rules) {
            if (!rule.lootTable().equals(queriedTable)) {
                continue;
            }

            float roll = context.getRandom().nextFloat();
            float cumulativeChance = 0.0F;
            for (Outcome outcome : rule.outcomes()) {
                cumulativeChance += outcome.chance();
                if (roll < cumulativeChance) {
                    Item selectedItem = BuiltInRegistries.ITEM.get(outcome.item());
                    if (selectedItem != Items.AIR) {
                        if (rule.replaceGeneratedLoot()) {
                            ItemStack manuscript = new ItemStack(selectedItem);
                            if (generatedLoot.isEmpty()) {
                                generatedLoot.add(manuscript);
                            } else {
                                // The table's ordinary archaeology reward is first. Replace that slot while
                                // preserving anything an earlier additive modifier may have appended.
                                generatedLoot.set(0, manuscript);
                            }
                        } else {
                            generatedLoot.add(new ItemStack(selectedItem));
                        }
                    }
                    return generatedLoot;
                }
            }
            return generatedLoot;
        }
        return generatedLoot;
    }

    @Override
    public MapCodec<? extends ManuscriptLootModifier> codec() {
        return ModLootModifiers.MANUSCRIPT_LOOT.get();
    }

    public record Outcome(ResourceLocation item, float chance) {
        private static final Codec<Outcome> CODEC = RecordCodecBuilder.<Outcome>create(instance -> instance.group(
                ResourceLocation.CODEC.fieldOf("item").forGetter(Outcome::item),
                Codec.FLOAT.fieldOf("chance").forGetter(Outcome::chance)
        ).apply(instance, Outcome::new)).validate(outcome -> outcome.chance > 0.0F && outcome.chance <= 1.0F
                ? DataResult.success(outcome)
                : DataResult.error(() -> "Manuscript outcome chance must be greater than 0 and at most 1"));
    }

    public record Rule(ResourceLocation lootTable, boolean replaceGeneratedLoot, List<Outcome> outcomes) {
        private static final Codec<Rule> CODEC = RecordCodecBuilder.<Rule>create(instance -> instance.group(
                ResourceLocation.CODEC.fieldOf("loot_table").forGetter(Rule::lootTable),
                Codec.BOOL.optionalFieldOf("replace_generated_loot", false).forGetter(Rule::replaceGeneratedLoot),
                Outcome.CODEC.listOf().fieldOf("outcomes").forGetter(Rule::outcomes)
        ).apply(instance, Rule::new)).validate(rule -> {
            float totalChance = 0.0F;
            for (Outcome outcome : rule.outcomes()) {
                totalChance += outcome.chance();
            }
            if (rule.outcomes().isEmpty()) {
                return DataResult.error(() -> "Manuscript loot rule must contain at least one outcome");
            }
            return totalChance <= 1.000001F
                    ? DataResult.success(rule)
                    : DataResult.error(() -> "Manuscript loot rule chances exceed 1 for " + rule.lootTable());
        });
    }
}
