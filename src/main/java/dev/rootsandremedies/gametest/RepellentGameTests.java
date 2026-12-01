package dev.rootsandremedies.gametest;

import dev.rootsandremedies.RootsAndRemedies;
import dev.rootsandremedies.ai.CreatureRetaliationTracker;
import dev.rootsandremedies.ai.HoglinRepellentAi;
import dev.rootsandremedies.item.CreatureAvoidanceMuskItem;
import dev.rootsandremedies.item.MultiDosePreparationItem;
import dev.rootsandremedies.registry.ModItems;
import dev.rootsandremedies.registry.ModMobEffects;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.monster.Endermite;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.entity.schedule.Activity;
import net.neoforged.neoforge.common.EffectCures;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RootsAndRemedies.MOD_ID)
@PrefixGameTestTemplate(false)
public final class RepellentGameTests {
    private RepellentGameTests() {
    }

    @GameTest(templateNamespace = "minecraft", template = "bastion/mobs/empty", batch = "repellents", timeoutTicks = 400)
    public static void repellentsLifecycleBrainTargetingAndRegressions(GameTestHelper helper) {
        buildPathfindingPlatform(helper);
        helper.runAfterDelay(5, () -> runRepellentTests(helper));
    }

    private static void runRepellentTests(GameTestHelper helper) {
        Player user = addPlayer(helper, GameType.SURVIVAL);
        verifyPreparation(helper, user, ModItems.HOGLIN_REPELLENT.get(), ModMobEffects.HOGLIN_REPELLENT, 900);
        verifyPreparation(helper, user, ModItems.SILVERFISH_REPELLENT.get(), ModMobEffects.SILVERFISH_REPELLENT, 1_200);
        verifyExclusivityAndRefresh(helper, user);
        verifyHoglinBrainAvoidance(helper, user);
        verifySilverfishTargeting(helper, user);
        helper.succeed();
    }

    private static void verifyPreparation(
            GameTestHelper helper,
            Player player,
            CreatureAvoidanceMuskItem item,
            Holder<MobEffect> effect,
            int expectedDurationTicks
    ) {
        player.removeAllEffects();
        ItemStack full = new ItemStack(item);
        helper.assertTrue(full.getMaxStackSize() == 1, "Repellent must be non-stackable");
        helper.assertTrue(MultiDosePreparationItem.getRemainingDoses(full) == 3, "Repellent must begin with three doses");
        helper.assertTrue(item.getUseDuration(full, player) == 20, "Repellent application must take 20 ticks");
        helper.assertTrue(item.getUseAnimation(full) == UseAnim.BRUSH, "Repellent must use the brush animation");
        ItemStack two = item.finishUsingItem(full, helper.getLevel(), player);
        helper.assertTrue(MultiDosePreparationItem.getRemainingDoses(two) == 2, "First use must leave two doses");
        helper.assertTrue(player.hasEffect(effect), "Use must apply the configured repellent effect");
        helper.assertTrue(player.getEffect(effect).getDuration() == expectedDurationTicks, "Repellent must use its approved duration");
        ItemStack one = item.finishUsingItem(two, helper.getLevel(), player);
        helper.assertTrue(MultiDosePreparationItem.getRemainingDoses(one) == 1, "Second use must leave one dose");
        helper.assertTrue(item.finishUsingItem(one, helper.getLevel(), player).is(Items.GLASS_BOTTLE), "Final use must return a bottle");

        player.getAbilities().instabuild = true;
        ItemStack creative = new ItemStack(item);
        helper.assertTrue(item.finishUsingItem(creative, helper.getLevel(), player) == creative, "Creative use must preserve the stack");
        helper.assertTrue(MultiDosePreparationItem.getRemainingDoses(creative) == 3, "Creative use must preserve doses");
        player.getAbilities().instabuild = false;

        player.removeEffect(effect);
        ItemStack interrupted = new ItemStack(item);
        player.setItemInHand(InteractionHand.OFF_HAND, interrupted);
        item.use(helper.getLevel(), player, InteractionHand.OFF_HAND);
        player.stopUsingItem();
        helper.assertTrue(MultiDosePreparationItem.getRemainingDoses(player.getOffhandItem()) == 3, "Interrupted offhand use must preserve doses");
        helper.assertTrue(!player.hasEffect(effect), "Interrupted use must not apply protection");
    }

    private static void verifyExclusivityAndRefresh(GameTestHelper helper, Player player) {
        player.removeAllEffects();
        CreatureAvoidanceMuskItem hoglinItem = ModItems.HOGLIN_REPELLENT.get();
        CreatureAvoidanceMuskItem silverfishItem = ModItems.SILVERFISH_REPELLENT.get();
        hoglinItem.finishUsingItem(new ItemStack(hoglinItem), helper.getLevel(), player);
        helper.assertTrue(player.hasEffect(ModMobEffects.HOGLIN_REPELLENT), "Hoglin Repellent must enter the persistent remedy slot");
        silverfishItem.finishUsingItem(new ItemStack(silverfishItem), helper.getLevel(), player);
        helper.assertTrue(!player.hasEffect(ModMobEffects.HOGLIN_REPELLENT), "A different repellent must replace the previous remedy");
        helper.assertTrue(player.hasEffect(ModMobEffects.SILVERFISH_REPELLENT), "Replacement repellent must be active");
        player.removeEffect(ModMobEffects.SILVERFISH_REPELLENT);
        player.addEffect(new MobEffectInstance(ModMobEffects.SILVERFISH_REPELLENT, 20));
        silverfishItem.finishUsingItem(new ItemStack(silverfishItem), helper.getLevel(), player);
        helper.assertTrue(player.getEffect(ModMobEffects.SILVERFISH_REPELLENT).getDuration() == 1_200, "Reapplication must refresh duration");
        player.removeEffectsCuredBy(EffectCures.MILK);
        helper.assertTrue(!player.hasEffect(ModMobEffects.SILVERFISH_REPELLENT), "Milk must remove the repellent");
    }

    private static void verifyHoglinBrainAvoidance(GameTestHelper helper, Player player) {
        player.removeAllEffects();
        player.addEffect(new MobEffectInstance(ModMobEffects.HOGLIN_REPELLENT, 900));
        Hoglin adult = helper.spawn(EntityType.HOGLIN, new BlockPos(8, 2, 8));
        adult.setOnGround(true);
        player.setPos(adult.getX() + 3.0, adult.getY(), adult.getZ());
        setVisiblePlayer(adult, player);
        HoglinRepellentAi.updateAvoidance(adult);
        helper.assertTrue(
                adult.getBrain().getMemory(MemoryModuleType.AVOID_TARGET).orElse(null) == player,
                "Adult hoglin Brain must select the protected player as its avoid target"
        );
        helper.assertTrue(HoglinRepellentAi.isRepellentAvoidanceActive(adult), "Adult repellent avoidance must be active");
        helper.assertTrue(startHoglinAvoidancePath(helper.getLevel(), adult, player), "Adult hoglin must create an actual away walk target or navigation path");

        Hoglin baby = helper.spawn(EntityType.HOGLIN, new BlockPos(24, 2, 8));
        baby.setBaby(true);
        baby.setOnGround(true);
        player.setPos(baby.getX() + 3.0, baby.getY(), baby.getZ());
        setVisiblePlayer(baby, player);
        HoglinRepellentAi.updateAvoidance(baby);
        helper.assertTrue(HoglinRepellentAi.isRepellentAvoidanceActive(baby), "Baby hoglin must use the same repellent avoidance");
        helper.assertTrue(startHoglinAvoidancePath(helper.getLevel(), baby, player), "Baby hoglin must create an actual away walk target or navigation path");

        player.removeEffect(ModMobEffects.HOGLIN_REPELLENT);
        setVisiblePlayer(adult, player);
        HoglinRepellentAi.updateAvoidance(adult);
        helper.assertTrue(adult.getBrain().getMemory(MemoryModuleType.AVOID_TARGET).isEmpty(), "Removing protection must clear only repellent-owned avoidance");

        adult.getBrain().setMemory(MemoryModuleType.NEAREST_REPELLENT, adult.blockPosition().offset(2, 0, 0));
        HoglinRepellentAi.updateAvoidance(adult);
        helper.assertTrue(adult.getBrain().hasMemoryValue(MemoryModuleType.NEAREST_REPELLENT), "Native warped-fungus memory must remain untouched");

        player.addEffect(new MobEffectInstance(ModMobEffects.HOGLIN_REPELLENT, 900));
        setVisiblePlayer(adult, player);
        HoglinRepellentAi.updateAvoidance(adult);
        adult.invulnerableTime = 0;
        helper.assertTrue(adult.hurt(helper.getLevel().damageSources().playerAttack(player), 1.0F), "Successful hoglin damage must be accepted");
        long now = helper.getLevel().getGameTime();
        helper.assertTrue(CreatureRetaliationTracker.isAvoidanceSuspended(adult, player, now), "Hoglin retaliation exception must be recorded");
        HoglinRepellentAi.updateAvoidance(adult);
        helper.assertTrue(!HoglinRepellentAi.isRepellentAvoidanceActive(adult), "Attacked hoglin must stop avoiding that attacker");

        Hoglin other = helper.spawn(EntityType.HOGLIN, new BlockPos(40, 2, 8));
        other.setOnGround(true);
        player.setPos(other.getX() + 3.0, other.getY(), other.getZ());
        setVisiblePlayer(other, player);
        HoglinRepellentAi.updateAvoidance(other);
        helper.assertTrue(HoglinRepellentAi.isRepellentAvoidanceActive(other), "Attacking one hoglin must not disable another hoglin's protection");
        Arrow arrow = new Arrow(helper.getLevel(), player, new ItemStack(Items.ARROW), null);
        other.invulnerableTime = 0;
        helper.assertTrue(
                other.hurt(helper.getLevel().damageSources().arrow(arrow, player), 1.0F),
                "Player-fired projectile damage must be accepted"
        );
        helper.assertTrue(
                CreatureRetaliationTracker.isAvoidanceSuspended(other, player),
                "Player-fired projectiles must activate the hoglin retaliation exception"
        );

        CreatureRetaliationTracker.recordSuccessfulAttack(adult, player, now + 100);
        helper.assertTrue(CreatureRetaliationTracker.isAvoidanceSuspended(adult, player, now + 399), "Further damage must refresh the exception");
        helper.assertTrue(!CreatureRetaliationTracker.isAvoidanceSuspended(adult, player, now + 400), "Exception must expire exactly 300 ticks after refresh");
        player.setPos(adult.getX() + 3.0, adult.getY(), adult.getZ());
        setVisiblePlayer(adult, player);
        HoglinRepellentAi.updateAvoidance(adult);
        helper.assertTrue(HoglinRepellentAi.isRepellentAvoidanceActive(adult), "Hoglin avoidance must resume after exception expiry");

        helper.assertTrue(!((Object) helper.spawn(EntityType.ZOGLIN, new BlockPos(44, 2, 8)) instanceof Hoglin), "Zoglins must remain outside Hoglin Brain integration");
        helper.assertTrue(!((Object) helper.spawn(EntityType.PIGLIN, new BlockPos(48, 2, 8)) instanceof Hoglin), "Piglins must remain outside Hoglin Brain integration");
    }

    private static void verifySilverfishTargeting(GameTestHelper helper, Player player) {
        player.removeAllEffects();
        Silverfish silverfish = helper.spawn(EntityType.SILVERFISH, new BlockPos(56, 2, 8));
        silverfish.setOnGround(true);
        player.setPos(silverfish.getX() + 3.0, silverfish.getY(), silverfish.getZ());
        TargetingConditions naturalAcquisition = TargetingConditions.forCombat().range(16.0).ignoreLineOfSight();
        NearestAttackableTargetGoal<Player> naturalGoal =
                new NearestAttackableTargetGoal<>(silverfish, Player.class, 0, false, false, null);
        helper.assertTrue(naturalAcquisition.test(silverfish, player), "Silverfish initial-acquisition conditions must accept an unprotected player");
        silverfish.setTarget(player);

        player.addEffect(new MobEffectInstance(ModMobEffects.SILVERFISH_REPELLENT, 1_200));
        helper.assertTrue(naturalGoal.canContinueToUse(), "Applying repellent must not interrupt existing combat");
        silverfish.setTarget(null);
        helper.assertTrue(!naturalAcquisition.test(silverfish, player), "Silverfish initial-acquisition conditions must reject a protected player");

        HurtByTargetGoal retaliation = new HurtByTargetGoal(silverfish).setAlertOthers();
        silverfish.tickCount = 1;
        silverfish.invulnerableTime = 0;
        helper.assertTrue(silverfish.hurt(helper.getLevel().damageSources().playerAttack(player), 1.0F), "Protected player damage must be accepted");
        helper.assertTrue(retaliation.canUse(), "Range-less retaliation must remain available");
        retaliation.start();
        helper.assertTrue(silverfish.getTarget() == player, "Silverfish must retaliate against a protected attacker");

        Endermite endermite = helper.spawn(EntityType.ENDERMITE, new BlockPos(64, 2, 8));
        helper.assertTrue(naturalAcquisition.test(endermite, player), "Silverfish Repellent must not affect endermites");

        player.removeEffect(ModMobEffects.SILVERFISH_REPELLENT);
        silverfish.setTarget(null);
        helper.assertTrue(naturalAcquisition.test(silverfish, player), "Natural targeting must resume after protection is removed");
    }

    private static void setVisiblePlayer(Hoglin hoglin, Player player) {
        hoglin.getBrain().setMemory(
                MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES,
                new NearestVisibleLivingEntities(hoglin, List.of(player))
        );
    }

    private static boolean startHoglinAvoidancePath(ServerLevel level, Hoglin hoglin, Player player) {
        Brain<Hoglin> brain = hoglin.getBrain();
        brain.setActiveActivityIfPossible(Activity.AVOID);
        for (int attempt = 0; attempt < 20; attempt++) {
            setVisiblePlayer(hoglin, player);
            brain.tick(level, hoglin);
            Optional<WalkTarget> walkTarget = brain.getMemory(MemoryModuleType.WALK_TARGET);
            if (walkTarget.isPresent()
                    && walkTarget.get().getTarget().currentPosition().distanceToSqr(player.position())
                    > hoglin.position().distanceToSqr(player.position())) {
                return true;
            }
            if (!hoglin.getNavigation().isDone()) {
                return true;
            }
        }
        return false;
    }

    private static Player addPlayer(GameTestHelper helper, GameType gameType) {
        Player player = helper.makeMockPlayer(gameType);
        helper.assertTrue(helper.getLevel().addFreshEntity(player), "Mock player must join the test level for entity queries");
        return player;
    }

    private static void buildPathfindingPlatform(GameTestHelper helper) {
        for (int x = -20; x <= 90; x++) {
            for (int z = -20; z <= 20; z++) {
                helper.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
            }
        }
    }
}
