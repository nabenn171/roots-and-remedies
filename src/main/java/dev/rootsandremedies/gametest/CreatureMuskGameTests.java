package dev.rootsandremedies.gametest;

import dev.rootsandremedies.RootsAndRemedies;
import dev.rootsandremedies.ai.CreatureRetaliationTracker;
import dev.rootsandremedies.ai.ProtectivePlayerAvoidanceGoal;
import dev.rootsandremedies.item.CreatureAvoidanceMuskItem;
import dev.rootsandremedies.item.MultiDosePreparationItem;
import dev.rootsandremedies.registry.ModItems;
import dev.rootsandremedies.registry.ModMobEffects;
import dev.rootsandremedies.registry.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.EffectCures;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RootsAndRemedies.MOD_ID)
@PrefixGameTestTemplate(false)
public final class CreatureMuskGameTests {
    private CreatureMuskGameTests() {
    }

    @GameTest(templateNamespace = "minecraft", template = "bastion/mobs/empty", timeoutTicks = 400)
    public static void creatureMusksLifecycleAvoidanceAndRetaliation(GameTestHelper helper) {
        buildPathfindingPlatform(helper);
        helper.runAfterDelay(5, () -> runCreatureMuskTests(helper));
    }

    private static void runCreatureMuskTests(GameTestHelper helper) {
        Player user = addPlayer(helper, GameType.SURVIVAL);
        verifyPreparation(helper, user, ModItems.FELINE_MUSK.get(), ModMobEffects.FELINE_MUSK, 600);
        verifyPreparation(helper, user, ModItems.WOLF_MUSK.get(), ModMobEffects.WOLF_MUSK, 600);

        user.addEffect(new MobEffectInstance(ModMobEffects.FELINE_MUSK, 600));
        Creeper creeper = helper.spawn(EntityType.CREEPER, new BlockPos(4, 2, 4));
        positionNear(user, creeper, 3.0);
        ProtectivePlayerAvoidanceGoal felineGoal = findGoal(helper, creeper, ModMobEffects.FELINE_MUSK);
        helper.assertTrue(countGoals(creeper, ModMobEffects.FELINE_MUSK) == 1, "Feline avoidance goal must be registered once");
        helper.assertTrue(countNativeAvoidanceGoals(creeper) >= 2, "Native cat and ocelot avoidance goals must remain registered");
        boolean felinePathFound = findUsablePath(felineGoal);
        helper.assertTrue(felineGoal.getPlayerToAvoid() == user, "Feline avoidance must select the protected player before path generation");
        helper.assertTrue(felinePathFound, "Creeper must produce an actual avoidance path from a protected player");
        felineGoal.start();
        helper.assertTrue(!creeper.getNavigation().isDone(), "Feline avoidance must start vanilla navigation");

        user.removeEffect(ModMobEffects.FELINE_MUSK);
        helper.assertTrue(!felineGoal.canUse(), "Unprotected players must not directly trigger Feline avoidance");
        user.addEffect(new MobEffectInstance(ModMobEffects.FELINE_MUSK, 600));

        LightningBolt lightning = EntityType.LIGHTNING_BOLT.create(helper.getLevel());
        helper.assertTrue(lightning != null, "Lightning fixture must exist");
        creeper.thunderHit(helper.getLevel(), lightning);
        helper.assertTrue(creeper.isPowered(), "Charged creeper state must remain available");
        helper.assertTrue(findUsablePath(felineGoal), "Charged creepers must use the same avoidance goal");

        creeper.invulnerableTime = 0;
        float healthBefore = creeper.getHealth();
        helper.assertTrue(
                creeper.hurt(helper.getLevel().damageSources().playerAttack(user), 1.0F),
                "Successful player damage must be accepted"
        );
        helper.assertTrue(creeper.getHealth() < healthBefore, "Retaliation requires actual health loss");
        long now = helper.getLevel().getGameTime();
        helper.assertTrue(
                CreatureRetaliationTracker.isAvoidanceSuspended(creeper, user, now),
                "Successful damage must suspend avoidance for that attacker"
        );
        helper.assertTrue(!felineGoal.canUse(), "Creature must not avoid its active retaliation attacker");

        Player secondProtected = addPlayer(helper, GameType.SURVIVAL);
        secondProtected.addEffect(new MobEffectInstance(ModMobEffects.FELINE_MUSK, 600));
        positionNear(secondProtected, creeper, 4.0);
        positionNear(user, creeper, 3.0);
        helper.assertTrue(findUsablePath(felineGoal), "Retaliation against one player must not disable another player's protection");
        helper.assertTrue(felineGoal.getPlayerToAvoid() == secondProtected, "Avoidance must skip only the retaliation attacker");

        Creeper unaffectedCreeper = helper.spawn(EntityType.CREEPER, new BlockPos(14, 2, 4));
        positionNear(user, unaffectedCreeper, 3.0);
        positionNear(secondProtected, unaffectedCreeper, 20.0);
        ProtectivePlayerAvoidanceGoal unaffectedGoal = findGoal(helper, unaffectedCreeper, ModMobEffects.FELINE_MUSK);
        helper.assertTrue(findUsablePath(unaffectedGoal), "Attacking one creeper must not disable another creeper's avoidance");

        CreatureRetaliationTracker.recordSuccessfulAttack(creeper, user, now + 100);
        helper.assertTrue(
                CreatureRetaliationTracker.isAvoidanceSuspended(creeper, user, now + 399),
                "A further successful attack must refresh the 300-tick exception"
        );
        helper.assertTrue(
                !CreatureRetaliationTracker.isAvoidanceSuspended(creeper, user, now + 400),
                "Retaliation exception must expire exactly 300 ticks after refresh"
        );
        helper.assertTrue(!CreatureRetaliationTracker.hasStoredEntries(creeper), "Expired retaliation data must be cleaned up");
        positionNear(secondProtected, creeper, 20.0);
        positionNear(user, creeper, 3.0);
        helper.assertTrue(findUsablePath(felineGoal), "Avoidance must resume after retaliation expires");

        verifyWolfVariant(helper, user, EntityType.SKELETON, new BlockPos(4, 2, -12)).discard();
        verifyWolfVariant(helper, user, EntityType.STRAY, new BlockPos(4, 2, -12)).discard();
        verifyWolfVariant(helper, user, EntityType.BOGGED, new BlockPos(4, 2, -12)).discard();
        AbstractSkeleton witherSkeleton = verifyWolfVariant(helper, user, EntityType.WITHER_SKELETON, new BlockPos(4, 2, -12));
        helper.assertTrue(EntityType.SKELETON.is(ModTags.WOLF_MUSK_AFFECTED), "Skeleton must be tagged");
        helper.assertTrue(EntityType.STRAY.is(ModTags.WOLF_MUSK_AFFECTED), "Stray must be tagged");
        helper.assertTrue(EntityType.BOGGED.is(ModTags.WOLF_MUSK_AFFECTED), "Bogged must be tagged");
        helper.assertTrue(EntityType.WITHER_SKELETON.is(ModTags.WOLF_MUSK_AFFECTED), "Wither skeleton must be tagged");
        helper.assertTrue(!EntityType.ZOMBIE.is(ModTags.WOLF_MUSK_AFFECTED), "Zombie must not be tagged");
        helper.assertTrue(countNativeAvoidanceGoals(witherSkeleton) >= 1, "Native wolf avoidance must remain registered");

        Arrow arrow = new Arrow(helper.getLevel(), user, new ItemStack(Items.ARROW), null);
        float skeletonHealth = witherSkeleton.getHealth();
        helper.assertTrue(
                witherSkeleton.hurt(helper.getLevel().damageSources().arrow(arrow, user), 1.0F),
                "Player-fired projectile damage must be accepted"
        );
        helper.assertTrue(witherSkeleton.getHealth() < skeletonHealth, "Projectile retaliation requires actual health loss");
        helper.assertTrue(
                CreatureRetaliationTracker.isAvoidanceSuspended(witherSkeleton, user),
                "Player-fired projectiles must activate the player-specific exception"
        );

        user.removeEffectsCuredBy(EffectCures.MILK);
        helper.assertTrue(!user.hasEffect(ModMobEffects.WOLF_MUSK), "Milk must remove Wolf Musk");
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
        helper.assertTrue(full.getMaxStackSize() == 1, "Creature musk must be non-stackable");
        helper.assertTrue(MultiDosePreparationItem.getRemainingDoses(full) == 3, "Creature musk must begin with three doses");
        helper.assertTrue(item.getUseDuration(full, player) == 20, "Creature musk application must take 20 ticks");
        helper.assertTrue(item.getUseAnimation(full) == UseAnim.BRUSH, "Creature musk must use the brush animation");
        ItemStack two = item.finishUsingItem(full, helper.getLevel(), player);
        helper.assertTrue(MultiDosePreparationItem.getRemainingDoses(two) == 2, "First use must leave two doses");
        helper.assertTrue(player.hasEffect(effect), "Use must apply the configured protective effect");
        helper.assertTrue(player.getEffect(effect).getDuration() == expectedDurationTicks, "Protection must use its approved duration");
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
        helper.assertTrue(MultiDosePreparationItem.getRemainingDoses(player.getOffhandItem()) == 3, "Interrupted use must preserve doses");
        helper.assertTrue(!player.hasEffect(effect), "Interrupted use must not apply protection");
    }

    private static <T extends AbstractSkeleton> T verifyWolfVariant(
            GameTestHelper helper,
            Player player,
            EntityType<T> type,
            BlockPos position
    ) {
        player.removeAllEffects();
        player.addEffect(new MobEffectInstance(ModMobEffects.WOLF_MUSK, 600));
        T skeleton = helper.spawn(type, position);
        positionNear(player, skeleton, 3.0);
        ProtectivePlayerAvoidanceGoal goal = findGoal(helper, skeleton, ModMobEffects.WOLF_MUSK);
        helper.assertTrue(countGoals(skeleton, ModMobEffects.WOLF_MUSK) == 1, "Wolf avoidance goal must be registered once");
        helper.assertTrue(findUsablePath(goal), type + " must produce an actual Wolf Musk avoidance path");
        goal.start();
        helper.assertTrue(!skeleton.getNavigation().isDone(), type + " must start vanilla avoidance navigation");
        return skeleton;
    }

    private static Player addPlayer(GameTestHelper helper, GameType gameType) {
        Player player = helper.makeMockPlayer(gameType);
        helper.assertTrue(helper.getLevel().addFreshEntity(player), "Mock player must join the test level for entity queries");
        return player;
    }

    private static void positionNear(Player player, PathfinderMob mob, double horizontalOffset) {
        mob.setOnGround(true);
        player.setPos(mob.getX() + horizontalOffset, mob.getY(), mob.getZ());
    }

    private static ProtectivePlayerAvoidanceGoal findGoal(
            GameTestHelper helper,
            PathfinderMob mob,
            Holder<MobEffect> effect
    ) {
        return mob.goalSelector.getAvailableGoals().stream()
                .map(WrappedGoal::getGoal)
                .filter(ProtectivePlayerAvoidanceGoal.class::isInstance)
                .map(ProtectivePlayerAvoidanceGoal.class::cast)
                .filter(goal -> goal.usesEffect(effect))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Expected creature avoidance goal was not registered"));
    }

    private static long countGoals(PathfinderMob mob, Holder<MobEffect> effect) {
        return mob.goalSelector.getAvailableGoals().stream()
                .map(WrappedGoal::getGoal)
                .filter(ProtectivePlayerAvoidanceGoal.class::isInstance)
                .map(ProtectivePlayerAvoidanceGoal.class::cast)
                .filter(goal -> goal.usesEffect(effect))
                .count();
    }

    private static long countNativeAvoidanceGoals(PathfinderMob mob) {
        return mob.goalSelector.getAvailableGoals().stream()
                .map(WrappedGoal::getGoal)
                .filter(goal -> goal.getClass() == AvoidEntityGoal.class)
                .count();
    }

    private static boolean findUsablePath(ProtectivePlayerAvoidanceGoal goal) {
        for (int attempt = 0; attempt < 100; attempt++) {
            if (goal.canUse()) {
                return true;
            }
        }
        return false;
    }

    private static void buildPathfindingPlatform(GameTestHelper helper) {
        for (int x = -20; x <= 20; x++) {
            for (int z = -30; z <= 20; z++) {
                helper.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
            }
        }
    }
}
