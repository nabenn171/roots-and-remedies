package dev.rootsandremedies.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.rootsandremedies.registry.ModMobEffects;
import dev.rootsandremedies.registry.ModTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Reduces only ranged target acquisition checks against Carrion Balm players. */
@Mixin(TargetingConditions.class)
public abstract class TargetingConditionsMixin {
    private static final double DETECTION_RANGE_MULTIPLIER = 0.4;

    @Shadow
    private double range;

    @Inject(method = "test", at = @At("HEAD"), cancellable = true)
    private void rootsandremedies$preventSilverfishInitialAcquisition(
            LivingEntity attacker,
            LivingEntity target,
            CallbackInfoReturnable<Boolean> callback
    ) {
        if (this.range > 0.0
                && attacker instanceof Silverfish
                && target instanceof Player player
                && player.hasEffect(ModMobEffects.SILVERFISH_REPELLENT)) {
            callback.setReturnValue(false);
        }
    }

    @ModifyExpressionValue(
            method = "test",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/world/entity/ai/targeting/TargetingConditions;range:D",
                    ordinal = 1
            )
    )
    private double rootsandremedies$reduceCarrionBalmAcquisitionRange(
            double originalRange,
            LivingEntity attacker,
            LivingEntity target
    ) {
        if (attacker != null
                && attacker.getType().is(ModTags.CARRION_BALM_AFFECTED)
                && target instanceof Player player
                && player.hasEffect(ModMobEffects.CARRION_BALM)) {
            return originalRange * DETECTION_RANGE_MULTIPLIER;
        }
        return originalRange;
    }
}
