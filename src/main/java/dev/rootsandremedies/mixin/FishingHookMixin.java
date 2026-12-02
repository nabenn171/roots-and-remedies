package dev.rootsandremedies.mixin;

import dev.rootsandremedies.fishing.AnglersBaitFishing;
import dev.rootsandremedies.registry.ModMobEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FishingHook.class)
public abstract class FishingHookMixin {
    @Shadow
    private int nibble;

    @Shadow
    private int timeUntilLured;

    @Shadow
    private int timeUntilHooked;

    @Unique
    private boolean rootsandremedies$waitingPeriodWasUninitialized;

    @Inject(method = "catchingFish", at = @At("HEAD"))
    private void rootsandremedies$recordWaitingPeriodState(BlockPos pos, CallbackInfo callbackInfo) {
        rootsandremedies$waitingPeriodWasUninitialized = nibble <= 0
                && timeUntilHooked <= 0
                && timeUntilLured <= 0;
    }

    @Inject(method = "catchingFish", at = @At("TAIL"))
    private void rootsandremedies$reduceNewWaitingPeriod(BlockPos pos, CallbackInfo callbackInfo) {
        if (!rootsandremedies$waitingPeriodWasUninitialized || timeUntilLured <= 0) {
            return;
        }

        FishingHook hook = (FishingHook) (Object) this;
        if (hook.getOwner() instanceof Player player && player.hasEffect(ModMobEffects.ANGLERS_BAIT)) {
            // This runs after vanilla chooses 100-600 ticks and subtracts Lure. Later rain/sky
            // decrements, approach timing, bite timing, loot, durability, and open-water state
            // remain entirely vanilla. The initialization guard prevents repeated scaling.
            timeUntilLured = AnglersBaitFishing.reduceWaitingPeriod(timeUntilLured);
        }
    }
}
