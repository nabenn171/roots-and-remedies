package dev.rootsandremedies.gametest;

import dev.rootsandremedies.RootsAndRemedies;
import dev.rootsandremedies.effect.PersistentRemedyManager;
import dev.rootsandremedies.item.CarrionBalmItem;
import dev.rootsandremedies.item.MultiDosePreparationItem;
import dev.rootsandremedies.registry.ModItems;
import dev.rootsandremedies.registry.ModMobEffects;
import dev.rootsandremedies.registry.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.monster.Skeleton;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.monster.ZombifiedPiglin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.common.EffectCures;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RootsAndRemedies.MOD_ID)
@PrefixGameTestTemplate(false)
public final class CarrionBalmGameTests {
    private CarrionBalmGameTests() {
    }

    @GameTest(templateNamespace = "minecraft", template = "bastion/mobs/empty", timeoutTicks = 200)
    public static void carrionBalmLifecycleAndDetection(GameTestHelper helper) {
        CarrionBalmItem balm = ModItems.CARRION_BALM.get();
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);

        ItemStack full = new ItemStack(balm);
        helper.assertTrue(full.getMaxStackSize() == 1, "Carrion Balm must be non-stackable");
        helper.assertTrue(MultiDosePreparationItem.getRemainingDoses(full) == 3, "New balm must contain three doses");
        helper.assertTrue(balm.getUseDuration(full, player) == 20, "Application must take 20 ticks");
        helper.assertTrue(balm.getUseAnimation(full) == UseAnim.BRUSH, "Carrion Balm must use the brush animation");
        helper.assertTrue(MultiDosePreparationItem.getDoseModelState(full) == 0.0F, "Full model state must be zero");

        ItemStack twoDose = balm.finishUsingItem(full, helper.getLevel(), player);
        helper.assertTrue(twoDose != full, "Partial consumption must return a replacement stack");
        helper.assertTrue(MultiDosePreparationItem.getRemainingDoses(twoDose) == 2, "First use must leave two doses");
        helper.assertTrue(MultiDosePreparationItem.getDoseModelState(twoDose) == 0.5F, "Two-dose model state must be 0.5");
        helper.assertTrue(player.hasEffect(ModMobEffects.CARRION_BALM), "First use must apply Carrion Balm");
        helper.assertTrue(
                player.getEffect(ModMobEffects.CARRION_BALM).getDuration() == CarrionBalmItem.EFFECT_DURATION_TICKS,
                "Carrion Balm must last 2,400 ticks"
        );

        ItemStack oneDose = balm.finishUsingItem(twoDose, helper.getLevel(), player);
        helper.assertTrue(MultiDosePreparationItem.getRemainingDoses(oneDose) == 1, "Second use must leave one dose");
        helper.assertTrue(MultiDosePreparationItem.getDoseModelState(oneDose) == 1.0F, "One-dose model state must be 1.0");
        helper.assertTrue(
                player.getEffect(ModMobEffects.CARRION_BALM).getDuration() == CarrionBalmItem.EFFECT_DURATION_TICKS,
                "Reapplication must refresh rather than stack duration"
        );
        ItemStack bottle = balm.finishUsingItem(oneDose, helper.getLevel(), player);
        helper.assertTrue(bottle.is(Items.GLASS_BOTTLE) && bottle.getCount() == 1, "Final use must return one bottle");

        player.getAbilities().instabuild = true;
        ItemStack creativeStack = new ItemStack(balm);
        ItemStack creativeResult = balm.finishUsingItem(creativeStack, helper.getLevel(), player);
        helper.assertTrue(creativeResult == creativeStack, "Creative use must preserve the held stack");
        helper.assertTrue(MultiDosePreparationItem.getRemainingDoses(creativeResult) == 3, "Creative use must preserve all doses");
        player.getAbilities().instabuild = false;

        player.removeEffect(ModMobEffects.CARRION_BALM);
        ItemStack interruptedStack = new ItemStack(balm);
        player.setItemInHand(InteractionHand.OFF_HAND, interruptedStack);
        balm.use(helper.getLevel(), player, InteractionHand.OFF_HAND);
        player.stopUsingItem();
        helper.assertTrue(
                MultiDosePreparationItem.getRemainingDoses(player.getOffhandItem()) == 3,
                "Interrupted offhand application must preserve all doses"
        );
        helper.assertTrue(!player.hasEffect(ModMobEffects.CARRION_BALM), "Interrupted application must not grant protection");

        PersistentRemedyManager.apply(player, ModMobEffects.MOVEMENT_SALVE, 3_600);
        balm.finishUsingItem(new ItemStack(balm), helper.getLevel(), player);
        helper.assertTrue(player.hasEffect(ModMobEffects.CARRION_BALM), "Carrion Balm must occupy the protective slot");
        helper.assertTrue(!player.hasEffect(ModMobEffects.MOVEMENT_SALVE), "Carrion Balm must replace another remedy");
        player.removeEffectsCuredBy(EffectCures.MILK);
        helper.assertTrue(!player.hasEffect(ModMobEffects.CARRION_BALM), "Milk must remove Carrion Balm");

        helper.assertTrue(EntityType.ZOMBIE.is(ModTags.CARRION_BALM_AFFECTED), "Zombie must be eligible");
        helper.assertTrue(EntityType.SKELETON.is(ModTags.CARRION_BALM_AFFECTED), "Skeleton must be eligible");
        helper.assertTrue(EntityType.WITHER_SKELETON.is(ModTags.CARRION_BALM_AFFECTED), "Wither skeleton must be eligible");
        helper.assertTrue(!EntityType.WITHER.is(ModTags.CARRION_BALM_AFFECTED), "Wither must be excluded");
        helper.assertTrue(!EntityType.PHANTOM.is(ModTags.CARRION_BALM_AFFECTED), "Phantom must be excluded");
        helper.assertTrue(!EntityType.ZOMBIFIED_PIGLIN.is(ModTags.CARRION_BALM_AFFECTED), "Zombified piglin must be excluded");

        Zombie zombie = helper.spawn(EntityType.ZOMBIE, new BlockPos(2, 2, 2));
        Skeleton skeleton = helper.spawn(EntityType.SKELETON, new BlockPos(3, 2, 2));
        ZombifiedPiglin piglin = helper.spawn(EntityType.ZOMBIFIED_PIGLIN, new BlockPos(4, 2, 2));
        TargetingConditions fortyBlockAcquisition = TargetingConditions.forCombat().range(40.0).ignoreLineOfSight();

        player.setPos(zombie.getX() + 30.0, zombie.getY(), zombie.getZ());
        helper.assertTrue(
                fortyBlockAcquisition.test(zombie, player),
                "Unprotected player must remain detectable at 30 of 40 blocks"
        );
        player.addEffect(new MobEffectInstance(ModMobEffects.CARRION_BALM, 200));
        helper.assertTrue(
                !fortyBlockAcquisition.test(zombie, player),
                "Protected player must be outside the reduced 16-block zombie range"
        );
        player.setPos(zombie.getX() + 15.0, zombie.getY(), zombie.getZ());
        helper.assertTrue(
                fortyBlockAcquisition.test(zombie, player),
                "Protected player must remain detectable inside 16 blocks"
        );

        player.setPos(skeleton.getX() + 30.0, skeleton.getY(), skeleton.getZ());
        helper.assertTrue(
                !fortyBlockAcquisition.test(skeleton, player),
                "Eligible skeleton must use the reduced player-specific range"
        );
        player.setPos(piglin.getX() + 30.0, piglin.getY(), piglin.getZ());
        helper.assertTrue(
                fortyBlockAcquisition.test(piglin, player),
                "Excluded undead must retain ordinary detection range"
        );

        Player unprotectedPlayer = helper.makeMockPlayer(GameType.SURVIVAL);
        unprotectedPlayer.setPos(zombie.getX() + 30.0, zombie.getY(), zombie.getZ());
        helper.assertTrue(
                fortyBlockAcquisition.test(zombie, unprotectedPlayer),
                "One player's balm must not protect another player"
        );

        player.setPos(zombie.getX() + 30.0, zombie.getY(), zombie.getZ());
        zombie.setTarget(player);
        NearestAttackableTargetGoal<Player> continuationGoal =
                new NearestAttackableTargetGoal<>(zombie, Player.class, 0, false, false, null);
        helper.assertTrue(
                continuationGoal.canContinueToUse(),
                "Existing target must remain valid at ordinary follow range"
        );

        zombie.setTarget(null);
        zombie.tickCount = 1;
        zombie.setLastHurtByMob(player);
        HurtByTargetGoal retaliationGoal = new HurtByTargetGoal(zombie);
        helper.assertTrue(retaliationGoal.canUse(), "Carrion Balm must not suppress retaliation targeting");

        player.removeEffect(ModMobEffects.CARRION_BALM);
        helper.assertTrue(
                fortyBlockAcquisition.test(zombie, player),
                "Removing Carrion Balm must restore ordinary acquisition range"
        );

        helper.succeed();
    }
}
