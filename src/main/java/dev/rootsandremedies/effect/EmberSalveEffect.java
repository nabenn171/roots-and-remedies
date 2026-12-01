package dev.rootsandremedies.effect;

import dev.rootsandremedies.RootsAndRemedies;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** Reduces each new or renewed vanilla ignition duration to 25%. */
public final class EmberSalveEffect extends MobEffect {
    public EmberSalveEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xE26A2C);
        addAttributeModifier(
                Attributes.BURNING_TIME,
                ResourceLocation.fromNamespaceAndPath(RootsAndRemedies.MOD_ID, "ember_salve_burning_time"),
                -0.75,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
        );
    }
}
