package dev.rootsandremedies.item;

import dev.rootsandremedies.enhancement.EnhancementHelper;
import java.util.List;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/**
 * Shared hold-to-apply lifecycle for self-applied preparations.
 * Treatment and resource changes happen only after server-side revalidation.
 */
public abstract class PreparationItem extends Item {
    private final int applicationDuration;
    private final UseAnim useAnimation;

    protected PreparationItem(Properties properties, int applicationDuration, UseAnim useAnimation) {
        super(properties);
        this.applicationDuration = applicationDuration;
        this.useAnimation = useAnimation;
    }

    @Override
    public final InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        // The client owns the visible hold-to-use animation, but it must not be
        // authoritative for eligibility. Client-side health, food, and effect
        // state can briefly differ from the server and previously prevented the
        // use lifecycle from starting at all. The server performs the real
        // validation here and again at completion.
        if (level.isClientSide) {
            return ItemUtils.startUsingInstantly(level, player, hand);
        }

        return canApply(stack, player)
                ? ItemUtils.startUsingInstantly(level, player, hand)
                : InteractionResultHolder.fail(stack);
    }

    @Override
    public final ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity livingEntity) {
        if (level.isClientSide || !(livingEntity instanceof Player player) || !canApply(stack, player)) {
            return stack;
        }

        if (!applyTreatment(stack, player)) {
            return stack;
        }

        if (player instanceof ServerPlayer serverPlayer) {
            CriteriaTriggers.CONSUME_ITEM.trigger(serverPlayer, stack);
            serverPlayer.awardStat(Stats.ITEM_USED.get(this));
        }

        return finishSuccessfulApplication(stack, player);
    }

    @Override
    public final int getUseDuration(ItemStack stack, LivingEntity entity) {
        return applicationDuration;
    }

    @Override
    public final UseAnim getUseAnimation(ItemStack stack) {
        return useAnimation;
    }

    @Override
    public final void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        appendDescriptionTooltip(stack, tooltip);
        EnhancementHelper.appendRefinement(stack, tooltip);
        appendUsageTooltip(stack, tooltip);
    }

    @Override
    public Component getName(ItemStack stack) {
        Component baseName = super.getName(stack);
        return EnhancementHelper.isEnhanced(stack) ? EnhancementHelper.enhancedName(baseName) : baseName;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return EnhancementHelper.isEnhanced(stack) || super.isFoil(stack);
    }

    protected abstract boolean canApply(ItemStack stack, Player player);

    /** Returns true only when the server actually applied a treatment benefit. */
    protected abstract boolean applyTreatment(ItemStack stack, Player player);

    protected abstract ItemStack finishSuccessfulApplication(ItemStack stack, Player player);

    protected abstract void appendDescriptionTooltip(ItemStack stack, List<Component> tooltip);

    protected void appendUsageTooltip(ItemStack stack, List<Component> tooltip) {
    }
}
