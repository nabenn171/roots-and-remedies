package dev.rootsandremedies.mixin;

import dev.rootsandremedies.registry.ModMobEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SlimeBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

/** Reduces slime's walking damping while leaving bounce behavior untouched. */
@Mixin(SlimeBlock.class)
public abstract class SlimeBlockMixin {
    @ModifyArgs(
            method = "stepOn",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/phys/Vec3;multiply(DDD)Lnet/minecraft/world/phys/Vec3;"
            )
    )
    private void rootsandremedies$reduceSlimeWalkingPenalty(
            Args args,
            Level level,
            BlockPos pos,
            BlockState state,
            Entity entity
    ) {
        if (!(entity instanceof Player player) || !player.hasEffect(ModMobEffects.MOVEMENT_SALVE)) {
            return;
        }

        args.set(0, reducePenalty(args.<Double>get(0)));
        args.set(2, reducePenalty(args.<Double>get(2)));
    }

    private static double reducePenalty(double multiplier) {
        return 1.0 - (1.0 - multiplier) * 0.25;
    }
}
