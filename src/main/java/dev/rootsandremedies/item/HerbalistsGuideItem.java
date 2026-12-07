package dev.rootsandremedies.item;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

public final class HerbalistsGuideItem extends Item {
    public HerbalistsGuideItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.rootsandremedies.herbalists_guide.enhances")
                .withStyle(ChatFormatting.DARK_GREEN));
        tooltip.add(Component.translatable("tooltip.rootsandremedies.knowledge.reusable")
                .withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable("tooltip.rootsandremedies.knowledge.optional")
                .withStyle(ChatFormatting.DARK_GRAY));
    }
}
