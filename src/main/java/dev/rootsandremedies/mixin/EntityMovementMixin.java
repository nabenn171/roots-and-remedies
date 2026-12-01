package dev.rootsandremedies.mixin;

import dev.rootsandremedies.registry.ModMobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Reduces only approved block penalties for players protected by Movement Salve. */
@Mixin(Entity.class)
public abstract class EntityMovementMixin {
    private static final double REMAINING_PENALTY = 0.25;

    @Shadow
    protected Vec3 stuckSpeedMultiplier;

    @Inject(method = "makeStuckInBlock", at = @At("HEAD"), cancellable = true)
    private void rootsandremedies$reduceApprovedStuckPenalty(
            BlockState state,
            Vec3 multiplier,
            CallbackInfo callback
    ) {
        Entity self = (Entity) (Object) this;
        if (!(self instanceof Player player)
                || !player.hasEffect(ModMobEffects.MOVEMENT_SALVE)
                || (!state.is(Blocks.COBWEB) && !state.is(Blocks.SWEET_BERRY_BUSH))) {
            return;
        }

        self.resetFallDistance();
        this.stuckSpeedMultiplier = reducePenalty(multiplier);
        callback.cancel();
    }

    @Inject(method = "getBlockSpeedFactor", at = @At("RETURN"), cancellable = true)
    private void rootsandremedies$reduceHoneySpeedPenalty(CallbackInfoReturnable<Float> callback) {
        Entity self = (Entity) (Object) this;
        if (!(self instanceof Player player) || !player.hasEffect(ModMobEffects.MOVEMENT_SALVE)) {
            return;
        }

        BlockState occupiedState = self.level().getBlockState(self.blockPosition());
        boolean honeyApplies = occupiedState.is(Blocks.HONEY_BLOCK)
                || (!occupiedState.is(Blocks.WATER)
                && !occupiedState.is(Blocks.BUBBLE_COLUMN)
                && occupiedState.getBlock().getSpeedFactor() == 1.0F
                && self.level().getBlockState(self.getBlockPosBelowThatAffectsMyMovement()).is(Blocks.HONEY_BLOCK));
        if (honeyApplies) {
            callback.setReturnValue((float) reducePenalty(callback.getReturnValueF()));
        }
    }

    private static Vec3 reducePenalty(Vec3 multiplier) {
        return new Vec3(
                reducePenalty(multiplier.x),
                reducePenalty(multiplier.y),
                reducePenalty(multiplier.z)
        );
    }

    private static double reducePenalty(double multiplier) {
        return 1.0 - (1.0 - multiplier) * REMAINING_PENALTY;
    }
}
