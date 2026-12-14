package dev.rootsandremedies.gametest;

import dev.rootsandremedies.RootsAndRemedies;
import dev.rootsandremedies.enhancement.EnhancementHelper;
import dev.rootsandremedies.item.MultiDosePreparationItem;
import dev.rootsandremedies.recipe.ContainedShapelessRecipe;
import dev.rootsandremedies.registry.ModDataComponents;
import dev.rootsandremedies.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Complete container-conservation regression for ordinary and enhanced Cure-all. */
@GameTestHolder(RootsAndRemedies.MOD_ID)
@PrefixGameTestTemplate(false)
public final class CureAllContainerGameTests {
    private CureAllContainerGameTests() {
    }

    @GameTest(templateNamespace = "minecraft", template = "bastion/mobs/empty", timeoutTicks = 200)
    public static void cureAllCraftingAndConsumptionConserveContainers(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        player.setGameMode(GameType.SURVIVAL);

        RecipeHolder<?> holder = helper.getLevel().getRecipeManager()
                .byKey(ResourceLocation.fromNamespaceAndPath(RootsAndRemedies.MOD_ID, "cure_all"))
                .orElseThrow(() -> new IllegalStateException("Cure-all recipe was not loaded"));
        helper.assertTrue(holder.value() instanceof ContainedShapelessRecipe,
                "Cure-all must use the contained shapeless recipe remainder policy");

        CraftingMenu ordinaryMenu = menu(helper, player, 1);
        placeCureAllIngredients(ordinaryMenu, 1);
        ordinaryMenu.clicked(0, 0, ClickType.PICKUP, player);
        ItemStack ordinaryCure = ordinaryMenu.getCarried().copy();
        ordinaryMenu.setCarried(ItemStack.EMPTY);
        assertCureAllCraft(helper, ordinaryMenu, ordinaryCure);
        helper.assertTrue(consumeAllDoses(helper, player, ordinaryCure).is(Items.GLASS_BOTTLE),
                "One incorporated honey bottle must become exactly one bottle after the final dose");

        player.getInventory().clearContent();
        CraftingMenu shiftMenu = menu(helper, player, 2);
        placeCureAllIngredients(shiftMenu, 3);
        ItemStack firstShiftResult = shiftMenu.quickMoveStack(player, 0);
        helper.assertTrue(firstShiftResult.is(ModItems.CURE_ALL.get()),
                "Shift-click must craft the first Cure-all");
        helper.assertTrue(shiftMenu.getSlot(1).getItem().is(Items.BUCKET)
                        && shiftMenu.getSlot(2).getItem().isEmpty(),
                "Shift-click must return only the bucket");
        shiftMenu.getSlot(1).set(ItemStack.EMPTY);
        shiftMenu.getSlot(1).set(new ItemStack(Items.MILK_BUCKET));
        shiftMenu.getSlot(2).set(new ItemStack(Items.HONEY_BOTTLE));
        ItemStack secondShiftResult = shiftMenu.quickMoveStack(player, 0);
        helper.assertTrue(secondShiftResult.is(ModItems.CURE_ALL.get())
                        && player.getInventory().countItem(ModItems.CURE_ALL.get()) == 2,
                "Refilled stacked ingredients must support repeated shift-click crafting");
        helper.assertTrue(shiftMenu.getSlot(3).getItem().getCount() == 1
                        && shiftMenu.getSlot(4).getItem().getCount() == 1,
                "Repeated crafting must consume one flower and nugget per Cure-all");
        helper.assertTrue(shiftMenu.getSlot(1).getItem().is(Items.BUCKET)
                        && shiftMenu.getSlot(2).getItem().isEmpty(),
                "Repeated crafting must not generate a glass bottle");

        player.getInventory().clearContent();
        fillInventory(player);
        CraftingMenu fullMenu = menu(helper, player, 3);
        placeCureAllIngredients(fullMenu, 1);
        helper.assertTrue(fullMenu.quickMoveStack(player, 0).isEmpty(),
                "A full inventory must reject shift-click without consuming ingredients");
        helper.assertTrue(fullMenu.getSlot(1).getItem().is(Items.MILK_BUCKET)
                        && fullMenu.getSlot(2).getItem().is(Items.HONEY_BOTTLE),
                "Failed full-inventory shift-click must preserve both container ingredients");
        fullMenu.clicked(0, 0, ClickType.PICKUP, player);
        ItemStack fullInventoryCure = fullMenu.getCarried().copy();
        fullMenu.setCarried(ItemStack.EMPTY);
        assertCureAllCraft(helper, fullMenu, fullInventoryCure);

        player.getInventory().clearContent();
        ItemStack enhancedCure = enhanceInMenu(
                helper, player, new ItemStack(ModItems.MANUSCRIPT_RESTORATION.get()), 4);
        helper.assertTrue(EnhancementHelper.isEnhanced(enhancedCure),
                "Manuscript crafting must produce enhanced Cure-all");
        helper.assertTrue(consumeAllDoses(helper, player, enhancedCure).is(Items.GLASS_BOTTLE),
                "Enhanced Cure-all must return exactly one bottle after its final dose");

        ItemStack guideEnhancedCure = enhanceInMenu(
                helper, player, new ItemStack(ModItems.HERBALISTS_GUIDE.get()), 5);
        helper.assertTrue(EnhancementHelper.isEnhanced(guideEnhancedCure),
                "Guide crafting must produce enhanced Cure-all while preserving the guide");

        player.getAbilities().instabuild = true;
        ItemStack creativeDose = new ItemStack(ModItems.CURE_ALL.get());
        creativeDose.set(ModDataComponents.REMAINING_DOSES.get(), 1);
        player.setHealth(1.0F);
        ItemStack creativeResult = ModItems.CURE_ALL.get()
                .finishUsingItem(creativeDose, helper.getLevel(), player);
        helper.assertTrue(creativeResult == creativeDose
                        && MultiDosePreparationItem.getRemainingDoses(creativeResult) == 1,
                "Creative use must preserve the final Cure-all dose");
        helper.assertTrue(player.getInventory().countItem(Items.GLASS_BOTTLE) == 0,
                "Creative use must not generate a glass bottle");

        helper.succeed();
    }

    private static CraftingMenu menu(GameTestHelper helper, ServerPlayer player, int containerId) {
        BlockPos relativeTable = new BlockPos(1, 1, 1);
        helper.setBlock(relativeTable, Blocks.CRAFTING_TABLE);
        CraftingMenu menu = new CraftingMenu(
                containerId,
                player.getInventory(),
                ContainerLevelAccess.create(helper.getLevel(), helper.absolutePos(relativeTable))
        );
        player.containerMenu = menu;
        return menu;
    }

    private static void placeCureAllIngredients(CraftingMenu menu, int stackableCount) {
        menu.getSlot(1).set(new ItemStack(Items.MILK_BUCKET));
        menu.getSlot(2).set(new ItemStack(Items.HONEY_BOTTLE));
        menu.getSlot(3).set(new ItemStack(Items.OXEYE_DAISY, stackableCount));
        menu.getSlot(4).set(new ItemStack(Items.GOLD_NUGGET, stackableCount));
    }

    private static void assertCureAllCraft(GameTestHelper helper, CraftingMenu menu, ItemStack output) {
        helper.assertTrue(output.is(ModItems.CURE_ALL.get()) && output.getCount() == 1
                        && MultiDosePreparationItem.getRemainingDoses(output) == 3,
                "Crafting must produce exactly one full three-dose Cure-all");
        helper.assertTrue(menu.getSlot(1).getItem().is(Items.BUCKET)
                        && menu.getSlot(1).getItem().getCount() == 1,
                "Crafting must return exactly one empty bucket");
        helper.assertTrue(menu.getSlot(2).getItem().isEmpty(),
                "Crafting must incorporate the honey bottle without returning glass");
    }

    private static ItemStack consumeAllDoses(GameTestHelper helper, ServerPlayer player, ItemStack cure) {
        ItemStack result = cure;
        for (int expectedDoses = 2; expectedDoses >= 1; expectedDoses--) {
            player.setHealth(1.0F);
            result = ModItems.CURE_ALL.get().finishUsingItem(result, helper.getLevel(), player);
            helper.assertTrue(result.is(ModItems.CURE_ALL.get())
                            && MultiDosePreparationItem.getRemainingDoses(result) == expectedDoses,
                    "Cure-all did not preserve its expected partial dose count");
        }
        player.setHealth(1.0F);
        ItemStack bottle = ModItems.CURE_ALL.get().finishUsingItem(result, helper.getLevel(), player);
        helper.assertTrue(bottle.is(Items.GLASS_BOTTLE) && bottle.getCount() == 1,
                "The final Cure-all dose must return exactly one glass bottle");
        return bottle;
    }

    private static ItemStack enhanceInMenu(
            GameTestHelper helper, ServerPlayer player, ItemStack knowledge, int containerId
    ) {
        Item knowledgeItem = knowledge.getItem();
        CraftingMenu menu = menu(helper, player, containerId);
        menu.getSlot(1).set(new ItemStack(ModItems.CURE_ALL.get()));
        menu.getSlot(2).set(knowledge);
        menu.clicked(0, 0, ClickType.PICKUP, player);
        ItemStack result = menu.getCarried().copy();
        menu.setCarried(ItemStack.EMPTY);
        helper.assertTrue(menu.getSlot(1).getItem().isEmpty(),
                "Enhancement crafting must consume the base Cure-all");
        helper.assertTrue(menu.getSlot(2).getItem().is(knowledgeItem)
                        && menu.getSlot(2).getItem().getCount() == 1,
                "Enhancement crafting must preserve exactly one manuscript or guide");
        return result;
    }

    private static void fillInventory(ServerPlayer player) {
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            player.getInventory().setItem(slot, new ItemStack(Items.COBBLESTONE, 64));
        }
    }
}
