package dev.rootsandremedies.advancement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;

/** A focused criterion fired only from completed, server-authoritative preparation outcomes. */
public final class PreparationActionTrigger extends SimpleCriterionTrigger<PreparationActionTrigger.Instance> {
    @Override
    public Codec<Instance> codec() {
        return Instance.CODEC;
    }

    public void trigger(ServerPlayer player, String action) {
        trigger(player, instance -> instance.action().equals(action));
    }

    public record Instance(Optional<ContextAwarePredicate> player, String action) implements SimpleInstance {
        public static final Codec<Instance> CODEC = RecordCodecBuilder.create(builder -> builder.group(
                EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(Instance::player),
                Codec.STRING.fieldOf("action").forGetter(Instance::action)
        ).apply(builder, Instance::new));
    }
}
