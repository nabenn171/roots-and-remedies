package dev.rootsandremedies.item;

import dev.rootsandremedies.effect.PersistentRemedyManager;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;

/** Shared application, effect, sound, and container lifecycle for single-use persistent remedies. */
public abstract class PersistentSingleUsePreparationItem extends SingleUsePreparationItem {
    private final Holder<MobEffect> remedy;
    private final int effectDurationTicks;
    private final ItemStack returnedContainer;
    private final SoundEvent completionSound;
    private final float soundPitch;

    protected PersistentSingleUsePreparationItem(
            Properties properties,
            int applicationDurationTicks,
            UseAnim useAnimation,
            Holder<MobEffect> remedy,
            int effectDurationTicks,
            ItemStack returnedContainer,
            SoundEvent completionSound,
            float soundPitch
    ) {
        super(properties, applicationDurationTicks, useAnimation);
        this.remedy = remedy;
        this.effectDurationTicks = effectDurationTicks;
        this.returnedContainer = returnedContainer;
        this.completionSound = completionSound;
        this.soundPitch = soundPitch;
    }

    @Override
    protected final boolean canApply(Player player) {
        return true;
    }

    @Override
    protected final boolean applyTreatment(Player player) {
        PersistentRemedyManager.apply(player, remedy, effectDurationTicks);
        player.level().playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                completionSound,
                SoundSource.PLAYERS,
                0.5F,
                soundPitch
        );
        return true;
    }

    @Override
    protected final ItemStack getReturnedContainer() {
        return returnedContainer.copy();
    }
}
