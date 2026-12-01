package dev.rootsandremedies.gametest;

import dev.rootsandremedies.RootsAndRemedies;
import dev.rootsandremedies.item.EntityTargetedPreparationItem;
import dev.rootsandremedies.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.GameType;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RootsAndRemedies.MOD_ID)
@PrefixGameTestTemplate(false)
public final class RecoveryFeedGameTests {
    private RecoveryFeedGameTests() {
    }

    @GameTest(templateNamespace = "minecraft", template = "bastion/mobs/empty", timeoutTicks = 200)
    public static void recoveryFeedLifecycle(GameTestHelper helper) {
        EntityTargetedPreparationItem feed = ModItems.RECOVERY_FEED.get();
        helper.assertTrue(feed.getDefaultInstance().getMaxStackSize() == 16, "Recovery Feed must stack to 16");
        helper.assertTrue(
                Items.MILK_BUCKET.getCraftingRemainingItem(new ItemStack(Items.MILK_BUCKET)).is(Items.BUCKET),
                "Milk buckets must retain the vanilla empty-bucket crafting remainder"
        );

        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        Cow cow = helper.spawn(EntityType.COW, new BlockPos(2, 2, 2));
        cow.setHealth(cow.getMaxHealth());
        cow.addEffect(new MobEffectInstance(MobEffects.POISON, 200));
        cow.addEffect(new MobEffectInstance(MobEffects.WITHER, 200));
        cow.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200));
        cow.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200));
        cow.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 200));
        cow.addEffect(new MobEffectInstance(MobEffects.GLOWING, 200));
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(feed, 2));

        helper.assertTrue(
                player.interactOn(cow, InteractionHand.MAIN_HAND).consumesAction(),
                "Affected cow should accept feed through the real entity-interaction path"
        );
        helper.assertTrue(player.getMainHandItem().getCount() == 1, "Survival treatment must consume exactly one feed");
        helper.assertTrue(!cow.hasEffect(MobEffects.POISON), "Poison must be removed");
        helper.assertTrue(!cow.hasEffect(MobEffects.WITHER), "Wither must be removed");
        helper.assertTrue(!cow.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), "Slowness must be removed");
        helper.assertTrue(cow.hasEffect(MobEffects.REGENERATION), "Regeneration must remain");
        helper.assertTrue(cow.hasEffect(MobEffects.MOVEMENT_SPEED), "Speed must remain");
        helper.assertTrue(cow.hasEffect(MobEffects.GLOWING), "Neutral effects must remain");
        helper.assertTrue(cow.getHealth() == cow.getMaxHealth(), "Recovery Feed must not alter health");
        helper.assertTrue(player.getInventory().countItem(Items.GLASS_BOTTLE) == 0, "Treatment must not create a bottle");
        helper.assertTrue(player.getInventory().countItem(Items.BUCKET) == 0, "Treatment must not create a bucket");
        player.interactOn(cow, InteractionHand.MAIN_HAND);
        helper.assertTrue(player.getMainHandItem().getCount() == 1, "Invalid repeat must not consume feed");

        Cow baby = helper.spawn(EntityType.COW, new BlockPos(3, 2, 2));
        baby.setBaby(true);
        int ageBefore = baby.getAge();
        baby.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 200));
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(feed));
        helper.assertTrue(
                player.interactOn(baby, InteractionHand.OFF_HAND).consumesAction(),
                "Baby animal should accept offhand feed through the real entity-interaction path"
        );
        helper.assertTrue(player.getOffhandItem().isEmpty(), "Final Survival feed must leave an empty hand");
        helper.assertTrue(baby.getAge() == ageBefore, "Treatment must not accelerate growth");

        Cow creativeCow = helper.spawn(EntityType.COW, new BlockPos(4, 2, 2));
        creativeCow.addEffect(new MobEffectInstance(MobEffects.POISON, 200));
        player.getAbilities().instabuild = true;
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(feed, 3));
        helper.assertTrue(
                player.interactOn(creativeCow, InteractionHand.MAIN_HAND).consumesAction(),
                "Creative treatment should succeed through the real entity-interaction path"
        );
        helper.assertTrue(player.getMainHandItem().getCount() == 3, "Creative treatment must preserve feed");
        player.getAbilities().instabuild = false;

        Villager villager = helper.spawn(EntityType.VILLAGER, new BlockPos(5, 2, 2));
        villager.addEffect(new MobEffectInstance(MobEffects.POISON, 200));
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(feed));
        helper.assertTrue(!feed.tryApply(player, villager, InteractionHand.MAIN_HAND), "Ineligible entity must reject feed");
        helper.assertTrue(player.getMainHandItem().getCount() == 1, "Ineligible target must not consume feed");

        Cow protectedCow = helper.spawn(EntityType.COW, new BlockPos(6, 2, 2));
        protectedCow.addEffect(new MobEffectInstance(MobEffects.POISON, 200));
        RemovalBlocker blocker = new RemovalBlocker(protectedCow);
        NeoForge.EVENT_BUS.register(blocker);
        try {
            player.interactOn(protectedCow, InteractionHand.MAIN_HAND);
            helper.assertTrue(protectedCow.hasEffect(MobEffects.POISON), "Canceled removal must preserve the effect");
            helper.assertTrue(player.getMainHandItem().getCount() == 1, "Canceled removal must not consume feed");
        } finally {
            NeoForge.EVENT_BUS.unregister(blocker);
        }

        EntityTargetedPreparationItem shepherdsSalve = ModItems.SHEPHERDS_SALVE.get();
        Cow injuredCow = helper.spawn(EntityType.COW, new BlockPos(7, 2, 2));
        injuredCow.setHealth(2.0F);
        float expectedHealth = Math.min(2.0F + injuredCow.getMaxHealth() * 0.5F, injuredCow.getMaxHealth());
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(shepherdsSalve));
        helper.assertTrue(
                player.interactOn(injuredCow, InteractionHand.MAIN_HAND).consumesAction(),
                "Shepherd's Salve must retain its real interaction path"
        );
        helper.assertTrue(
                injuredCow.getHealth() == expectedHealth,
                "Shepherd's Salve must still heal 50% of maximum health"
        );
        helper.assertTrue(player.getMainHandItem().is(Items.GLASS_BOTTLE), "Shepherd's Salve must still return a bottle");
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(shepherdsSalve));
        injuredCow.setHealth(injuredCow.getMaxHealth());
        player.interactOn(injuredCow, InteractionHand.MAIN_HAND);
        helper.assertTrue(
                player.getMainHandItem().is(shepherdsSalve),
                "Shepherd's Salve must remain unconsumed on a healthy target"
        );

        helper.succeed();
    }

    private static final class RemovalBlocker {
        private final LivingEntity target;

        private RemovalBlocker(LivingEntity target) {
            this.target = target;
        }

        @SubscribeEvent
        public void onEffectRemove(MobEffectEvent.Remove event) {
            if (event.getEntity() == target && event.getEffect().equals(MobEffects.POISON)) {
                event.setCanceled(true);
            }
        }
    }
}
