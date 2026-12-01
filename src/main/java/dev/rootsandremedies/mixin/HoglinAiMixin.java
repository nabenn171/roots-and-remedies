package dev.rootsandremedies.mixin;

import dev.rootsandremedies.ai.HoglinRepellentAi;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import net.minecraft.world.entity.monster.hoglin.HoglinAi;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Adds player repellent as an owner-managed target of the existing hoglin AVOID activity. */
@Mixin(HoglinAi.class)
public abstract class HoglinAiMixin {
    @Inject(method = "updateActivity", at = @At("HEAD"))
    private static void rootsandremedies$updateRepellentAvoidance(Hoglin hoglin, CallbackInfo callback) {
        HoglinRepellentAi.updateAvoidance(hoglin);
    }

    @Inject(method = "wantsToStopFleeing", at = @At("HEAD"), cancellable = true)
    private static void rootsandremedies$preserveRepellentAvoidance(
            Hoglin hoglin,
            CallbackInfoReturnable<Boolean> callback
    ) {
        if (HoglinRepellentAi.isRepellentAvoidanceActive(hoglin)) {
            callback.setReturnValue(false);
        }
    }
}
