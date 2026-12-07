package dev.rootsandremedies.item;

import dev.rootsandremedies.enhancement.EnhancementHelper;
import dev.rootsandremedies.enhancement.PreparationValues;
import dev.rootsandremedies.registry.ModTags;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** Removes removable harmful effects from eligible animals without disturbing other effects. */
public final class RecoveryFeedItem extends EntityTargetedPreparationItem {
    public RecoveryFeedItem(Properties properties) {
        super(properties);
    }

    @Override
    protected boolean canApply(ItemStack stack, Player player, LivingEntity target) {
        return target.isAlive()
                && target.getType().is(ModTags.HEALABLE_ANIMALS)
                && target.getActiveEffects().stream().anyMatch(RecoveryFeedItem::isHarmful);
    }

    @Override
    protected boolean applyTreatment(ItemStack stack, Player player, LivingEntity target) {
        List<Holder<MobEffect>> harmfulEffects = target.getActiveEffects().stream()
                .filter(RecoveryFeedItem::isHarmful)
                .map(MobEffectInstance::getEffect)
                .toList();

        boolean removedAny = false;
        for (Holder<MobEffect> effect : harmfulEffects) {
            // LivingEntity#removeEffect fires NeoForge's cancellable removal event.
            removedAny |= target.removeEffect(effect);
        }

        if (!removedAny) {
            return false;
        }

        if (EnhancementHelper.isEnhanced(stack) && target.getHealth() < target.getMaxHealth()) {
            target.heal(PreparationValues.RECOVERY_FEED_ENHANCED_HEAL);
        }

        target.level().playSound(
                null,
                target.getX(),
                target.getY(),
                target.getZ(),
                SoundEvents.GENERIC_EAT,
                SoundSource.PLAYERS,
                0.65F,
                1.1F
        );
        if (target.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                    ParticleTypes.HAPPY_VILLAGER,
                    target.getX(),
                    target.getY(0.6),
                    target.getZ(),
                    5,
                    target.getBbWidth() * 0.25,
                    target.getBbHeight() * 0.2,
                    target.getBbWidth() * 0.25,
                    0.02
            );
        }
        return true;
    }

    private static boolean isHarmful(MobEffectInstance effect) {
        return effect.getEffect().value().getCategory() == MobEffectCategory.HARMFUL;
    }

    @Override
    protected void finishSuccessfulApplication(Player player, InteractionHand hand) {
        consumeOne(player, hand);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.rootsandremedies.recovery_feed.cleanses")
                .withStyle(ChatFormatting.GRAY));
        if (EnhancementHelper.isEnhanced(stack)) {
            tooltip.add(EnhancementHelper.statistic(stack,
                    Component.translatable("tooltip.rootsandremedies.recovery_feed.heals_value", 4)));
        }
        tooltip.add(Component.translatable("tooltip.rootsandremedies.recovery_feed.use")
                .withStyle(ChatFormatting.YELLOW));
        EnhancementHelper.appendRefinement(stack, tooltip);
    }
}
