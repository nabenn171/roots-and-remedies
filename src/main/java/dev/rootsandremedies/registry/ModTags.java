package dev.rootsandremedies.registry;

import dev.rootsandremedies.RootsAndRemedies;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityType;

public final class ModTags {
    public static final TagKey<MobEffect> PERSISTENT_PROTECTIVE_REMEDIES = TagKey.create(
            Registries.MOB_EFFECT,
            ResourceLocation.fromNamespaceAndPath(RootsAndRemedies.MOD_ID, "persistent_protective_remedies")
    );

    public static final TagKey<EntityType<?>> HEALABLE_ANIMALS = TagKey.create(
            Registries.ENTITY_TYPE,
            ResourceLocation.fromNamespaceAndPath(RootsAndRemedies.MOD_ID, "healable_animals")
    );

    public static final TagKey<EntityType<?>> CARRION_BALM_AFFECTED = TagKey.create(
            Registries.ENTITY_TYPE,
            ResourceLocation.fromNamespaceAndPath(RootsAndRemedies.MOD_ID, "carrion_balm_affected")
    );

    public static final TagKey<EntityType<?>> WOLF_MUSK_AFFECTED = TagKey.create(
            Registries.ENTITY_TYPE,
            ResourceLocation.fromNamespaceAndPath(RootsAndRemedies.MOD_ID, "wolf_musk_affected")
    );

    private ModTags() {
    }
}
