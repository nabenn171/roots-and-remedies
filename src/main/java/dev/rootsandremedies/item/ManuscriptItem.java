package dev.rootsandremedies.item;

import dev.rootsandremedies.knowledge.ManuscriptDiscipline;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

public final class ManuscriptItem extends Item {
    private final ManuscriptDiscipline discipline;

    public ManuscriptItem(Properties properties, ManuscriptDiscipline discipline) {
        super(properties);
        this.discipline = discipline;
    }

    public ManuscriptDiscipline discipline() {
        return discipline;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(
                "tooltip.rootsandremedies.manuscript." + discipline.id() + ".description"
        ).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.empty());
        tooltip.add(Component.translatable("tooltip.rootsandremedies.manuscript.associated")
                .withStyle(ChatFormatting.DARK_GREEN));
        for (Component preparationName : discipline.preparationNames()) {
            tooltip.add(Component.literal("• ").append(preparationName).withStyle(ChatFormatting.GRAY));
        }
        tooltip.add(Component.empty());
        tooltip.add(Component.translatable("tooltip.rootsandremedies.manuscript.combine")
                .withStyle(ChatFormatting.GREEN));
        tooltip.add(Component.translatable("tooltip.rootsandremedies.knowledge.reusable")
                .withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable("tooltip.rootsandremedies.knowledge.optional")
                .withStyle(ChatFormatting.DARK_GRAY));
    }
}
