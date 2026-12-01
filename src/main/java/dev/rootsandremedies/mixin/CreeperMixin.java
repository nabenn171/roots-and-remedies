package dev.rootsandremedies.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.rootsandremedies.CreeperMuskFuseState;
import dev.rootsandremedies.registry.ModMobEffects;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Doubles a locked natural fuse without changing explosion properties or the configured fuse field. */
@Mixin(Creeper.class)
public abstract class CreeperMixin implements CreeperMuskFuseState {
    @Unique
    private static final EntityDataAccessor<Boolean> ROOTSANDREMEDIES_CREEPER_MUSK_FUSE =
            SynchedEntityData.defineId(Creeper.class, EntityDataSerializers.BOOLEAN);

    @Shadow
    private int swell;

    @Inject(method = "defineSynchedData", at = @At("TAIL"))
    private void rootsandremedies$defineCreeperMuskFuseData(
            SynchedEntityData.Builder builder,
            CallbackInfo callbackInfo
    ) {
        builder.define(ROOTSANDREMEDIES_CREEPER_MUSK_FUSE, false);
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void rootsandremedies$lockNaturalFusePolicy(CallbackInfo callbackInfo) {
        Creeper creeper = (Creeper) (Object) this;
        if (creeper.level().isClientSide || this.swell > 0) {
            return;
        }

        boolean extended = false;
        if (!creeper.isIgnited() && creeper.getSwellDir() > 0) {
            LivingEntity target = creeper.getTarget();
            extended = target instanceof Player player && player.hasEffect(ModMobEffects.CREEPER_MUSK);
        }
        creeper.getEntityData().set(ROOTSANDREMEDIES_CREEPER_MUSK_FUSE, extended);
    }

    @ModifyExpressionValue(
            method = {"tick", "getSwelling"},
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/world/entity/monster/Creeper;maxSwell:I"
            )
    )
    private int rootsandremedies$extendLockedNaturalFuse(int configuredFuse) {
        return rootsandremedies$isCreeperMuskFuseExtended() ? configuredFuse * 2 : configuredFuse;
    }

    @Override
    public boolean rootsandremedies$isCreeperMuskFuseExtended() {
        Creeper creeper = (Creeper) (Object) this;
        return creeper.getEntityData().get(ROOTSANDREMEDIES_CREEPER_MUSK_FUSE);
    }
}
