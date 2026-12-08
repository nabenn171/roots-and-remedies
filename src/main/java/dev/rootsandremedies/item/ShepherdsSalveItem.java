package dev.rootsandremedies.item;

import dev.rootsandremedies.advancement.ModCriteria;
import dev.rootsandremedies.enhancement.EnhancementHelper;
import dev.rootsandremedies.enhancement.PreparationValues;
import dev.rootsandremedies.registry.ModTags;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;

public final class ShepherdsSalveItem extends EntityTargetedPreparationItem {
    public ShepherdsSalveItem(Properties properties) {
        super(properties);
    }

    @Override
    protected boolean canApply(ItemStack stack, Player player, LivingEntity target) {
        return target.isAlive()
                && target.getType().is(ModTags.HEALABLE_ANIMALS)
                && target.getHealth() < target.getMaxHealth();
    }

    @Override
    protected boolean applyTreatment(ItemStack stack, Player player, LivingEntity target) {
        float healthBefore = target.getHealth();
        float fraction = EnhancementHelper.isEnhanced(stack)
                ? PreparationValues.SHEPHERDS_ENHANCED_HEAL_FRACTION
                : PreparationValues.SHEPHERDS_BASE_HEAL_FRACTION;
        target.heal(target.getMaxHealth() * fraction);
        if (target.getHealth() <= healthBefore) {
            return false;
        }

        if (player instanceof ServerPlayer serverPlayer) {
            ModCriteria.PREPARATION_ACTION.get().trigger(serverPlayer, ModCriteria.MANS_BEST_FRIEND);
        }

        target.level().playSound(
                null,
                target.getX(),
                target.getY(),
                target.getZ(),
                SoundEvents.HONEY_BLOCK_PLACE,
                SoundSource.PLAYERS,
                0.6F,
                1.15F
        );
        if (target.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                    ParticleTypes.WAX_ON,
                    target.getX(),
                    target.getY(0.6),
                    target.getZ(),
                    6,
                    target.getBbWidth() * 0.25,
                    target.getBbHeight() * 0.2,
                    target.getBbWidth() * 0.25,
                    0.02
            );
        }
        return true;
    }

    @Override
    protected void finishSuccessfulApplication(Player player, InteractionHand hand) {
        consumeOneAndReturnContainer(player, hand, new ItemStack(Items.BOWL));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        int percent = (int) ((EnhancementHelper.isEnhanced(stack)
                ? PreparationValues.SHEPHERDS_ENHANCED_HEAL_FRACTION
                : PreparationValues.SHEPHERDS_BASE_HEAL_FRACTION) * 100);
        tooltip.add(EnhancementHelper.statistic(stack,
                Component.translatable("tooltip.rootsandremedies.shepherds_salve.heals_value", percent)));
        tooltip.add(Component.translatable("tooltip.rootsandremedies.shepherds_salve.use")
                .withStyle(ChatFormatting.YELLOW));
        EnhancementHelper.appendRefinement(stack, tooltip);
    }
}
