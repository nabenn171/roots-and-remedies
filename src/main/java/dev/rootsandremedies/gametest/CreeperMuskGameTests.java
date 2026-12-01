package dev.rootsandremedies.gametest;

import dev.rootsandremedies.RootsAndRemedies;
import dev.rootsandremedies.CreeperMuskFuseState;
import dev.rootsandremedies.effect.PersistentRemedyManager;
import dev.rootsandremedies.item.CreeperMuskItem;
import dev.rootsandremedies.item.MultiDosePreparationItem;
import dev.rootsandremedies.registry.ModItems;
import dev.rootsandremedies.registry.ModMobEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.ai.goal.SwellGoal;
import net.minecraft.world.entity.monster.Creeper;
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
public final class CreeperMuskGameTests {
    private CreeperMuskGameTests() {
    }

    @GameTest(templateNamespace = "minecraft", template = "bastion/mobs/empty", timeoutTicks = 300)
    public static void creeperMuskLifecycleAndFusePolicy(GameTestHelper helper) {
        CreeperMuskItem musk = ModItems.CREEPER_MUSK.get();
        Player protectedPlayer = helper.makeMockPlayer(GameType.CREATIVE);

        ItemStack full = new ItemStack(musk);
        helper.assertTrue(full.getMaxStackSize() == 1, "Creeper Musk must be non-stackable");
        helper.assertTrue(MultiDosePreparationItem.getRemainingDoses(full) == 3, "New musk must contain three doses");
        helper.assertTrue(musk.getUseDuration(full, protectedPlayer) == 20, "Application must take 20 ticks");
        helper.assertTrue(musk.getUseAnimation(full) == UseAnim.BRUSH, "Creeper Musk must use the brush animation");

        protectedPlayer.getAbilities().instabuild = false;
        ItemStack twoDose = musk.finishUsingItem(full, helper.getLevel(), protectedPlayer);
        helper.assertTrue(MultiDosePreparationItem.getRemainingDoses(twoDose) == 2, "First use must leave two doses");
        helper.assertTrue(protectedPlayer.hasEffect(ModMobEffects.CREEPER_MUSK), "Use must apply Creeper Musk");
        helper.assertTrue(
                protectedPlayer.getEffect(ModMobEffects.CREEPER_MUSK).getDuration() == CreeperMuskItem.EFFECT_DURATION_TICKS,
                "Creeper Musk must last 2,400 ticks"
        );
        ItemStack oneDose = musk.finishUsingItem(twoDose, helper.getLevel(), protectedPlayer);
        helper.assertTrue(MultiDosePreparationItem.getRemainingDoses(oneDose) == 1, "Second use must leave one dose");
        ItemStack bottle = musk.finishUsingItem(oneDose, helper.getLevel(), protectedPlayer);
        helper.assertTrue(bottle.is(Items.GLASS_BOTTLE) && bottle.getCount() == 1, "Final use must return one bottle");

        protectedPlayer.getAbilities().instabuild = true;
        ItemStack creativeStack = new ItemStack(musk);
        helper.assertTrue(
                musk.finishUsingItem(creativeStack, helper.getLevel(), protectedPlayer) == creativeStack,
                "Creative use must preserve the held stack"
        );
        helper.assertTrue(MultiDosePreparationItem.getRemainingDoses(creativeStack) == 3, "Creative use must preserve doses");
        protectedPlayer.getAbilities().instabuild = false;

        protectedPlayer.removeEffect(ModMobEffects.CREEPER_MUSK);
        ItemStack interrupted = new ItemStack(musk);
        protectedPlayer.setItemInHand(InteractionHand.OFF_HAND, interrupted);
        musk.use(helper.getLevel(), protectedPlayer, InteractionHand.OFF_HAND);
        protectedPlayer.stopUsingItem();
        helper.assertTrue(
                MultiDosePreparationItem.getRemainingDoses(protectedPlayer.getOffhandItem()) == 3,
                "Interrupted offhand use must preserve all doses"
        );

        PersistentRemedyManager.apply(protectedPlayer, ModMobEffects.CARRION_BALM, 2_400);
        musk.finishUsingItem(new ItemStack(musk), helper.getLevel(), protectedPlayer);
        helper.assertTrue(protectedPlayer.hasEffect(ModMobEffects.CREEPER_MUSK), "Creeper Musk must occupy the protective slot");
        helper.assertTrue(!protectedPlayer.hasEffect(ModMobEffects.CARRION_BALM), "Creeper Musk must replace Carrion Balm");
        protectedPlayer.removeEffectsCuredBy(EffectCures.MILK);
        helper.assertTrue(!protectedPlayer.hasEffect(ModMobEffects.CREEPER_MUSK), "Milk must remove Creeper Musk");

        Player ordinaryPlayer = helper.makeMockPlayer(GameType.CREATIVE);
        ordinaryPlayer.setPos(2.0, 2.0, 2.0);
        Creeper ordinary = naturalCreeper(helper, new BlockPos(2, 2, 2), ordinaryPlayer);
        tick(ordinary, 29);
        helper.assertTrue(!ordinary.isRemoved(), "Ordinary natural fuse must not explode before 30 ticks");
        ordinary.tick();
        helper.assertTrue(ordinary.isRemoved(), "Ordinary natural fuse must still explode at 30 ticks");

        protectedPlayer.addEffect(new MobEffectInstance(ModMobEffects.CREEPER_MUSK, 2_400));
        protectedPlayer.setPos(30.0, 2.0, 2.0);
        Creeper extended = naturalCreeper(helper, new BlockPos(30, 2, 2), protectedPlayer);
        tick(extended, 30);
        helper.assertTrue(
                ((CreeperMuskFuseState) extended).rootsandremedies$isCreeperMuskFuseExtended(),
                "Natural ignition against a protected target must lock the extended fuse"
        );
        helper.assertTrue(!extended.isRemoved(), "Protected natural fuse must remain active at 30 ticks");
        float halfSwelling = extended.getSwelling(0.0F);
        helper.assertTrue(halfSwelling > 0.45F && halfSwelling < 0.60F, "Swelling presentation must use the extended duration");
        tick(extended, 29);
        helper.assertTrue(!extended.isRemoved(), "Protected natural fuse must not explode before 60 ticks");
        extended.tick();
        helper.assertTrue(extended.isRemoved(), "Protected natural fuse must still explode at 60 ticks");

        protectedPlayer.setPos(60.0, 2.0, 2.0);
        Creeper manual = helper.spawn(EntityType.CREEPER, new BlockPos(60, 2, 2));
        manual.setNoAi(true);
        manual.setTarget(protectedPlayer);
        manual.ignite();
        tick(manual, 29);
        helper.assertTrue(!manual.isRemoved(), "Manual fuse must retain its ordinary duration");
        helper.assertTrue(
                !((CreeperMuskFuseState) manual).rootsandremedies$isCreeperMuskFuseExtended(),
                "Manual ignition must not gain Creeper Musk extension"
        );
        manual.tick();
        helper.assertTrue(manual.isRemoved(), "Manual ignition must explode at the configured ordinary fuse");

        protectedPlayer.setPos(90.0, 2.0, 2.0);
        Creeper changingTarget = naturalCreeper(helper, new BlockPos(90, 2, 2), protectedPlayer);
        tick(changingTarget, 5);
        protectedPlayer.removeEffect(ModMobEffects.CREEPER_MUSK);
        changingTarget.setTarget(ordinaryPlayer);
        helper.assertTrue(
                ((CreeperMuskFuseState) changingTarget).rootsandremedies$isCreeperMuskFuseExtended(),
                "An active fuse must retain its start-of-sequence policy after target or effect changes"
        );
        changingTarget.setSwellDir(-1);
        tick(changingTarget, 6);
        helper.assertTrue(
                !((CreeperMuskFuseState) changingTarget).rootsandremedies$isCreeperMuskFuseExtended(),
                "A fully cancelled fuse must clear the locked policy"
        );
        changingTarget.setTarget(ordinaryPlayer);
        changingTarget.setSwellDir(1);
        changingTarget.tick();
        helper.assertTrue(
                !((CreeperMuskFuseState) changingTarget).rootsandremedies$isCreeperMuskFuseExtended(),
                "The next fuse must evaluate the current target and effect anew"
        );

        protectedPlayer.addEffect(new MobEffectInstance(ModMobEffects.CREEPER_MUSK, 2_400));
        Creeper unrelated = naturalCreeper(helper, new BlockPos(120, 2, 2), ordinaryPlayer);
        unrelated.tick();
        helper.assertTrue(
                !((CreeperMuskFuseState) unrelated).rootsandremedies$isCreeperMuskFuseExtended(),
                "A nearby protected player must not extend an unprotected target's fuse"
        );

        protectedPlayer.setPos(150.0, 2.0, 2.0);
        Creeper charged = helper.spawn(EntityType.CREEPER, new BlockPos(150, 2, 2));
        LightningBolt lightning = EntityType.LIGHTNING_BOLT.create(helper.getLevel());
        helper.assertTrue(lightning != null, "Lightning fixture must be available");
        charged.thunderHit(helper.getLevel(), lightning);
        helper.assertTrue(charged.isPowered(), "Charged state must be established for the compatibility check");
        charged.setNoAi(true);
        charged.setTarget(protectedPlayer);
        charged.setSwellDir(1);
        charged.tick();
        helper.assertTrue(charged.isPowered(), "Extended fuse must not remove charged-creeper state");
        CompoundTag chargedData = charged.saveWithoutId(new CompoundTag());
        helper.assertTrue(chargedData.getByte("ExplosionRadius") == 3, "Explosion radius must remain unchanged");

        protectedPlayer.setPos(180.0, 2.0, 2.0);
        Creeper configuredFuse = helper.spawn(EntityType.CREEPER, new BlockPos(180, 2, 2));
        CompoundTag configuredData = configuredFuse.saveWithoutId(new CompoundTag());
        configuredData.putShort("Fuse", (short) 12);
        configuredFuse.readAdditionalSaveData(configuredData);
        configuredFuse.setNoAi(true);
        configuredFuse.setTarget(protectedPlayer);
        configuredFuse.setSwellDir(1);
        tick(configuredFuse, 23);
        helper.assertTrue(!configuredFuse.isRemoved(), "Configured 12-tick fuse must extend to 24 ticks");
        configuredFuse.tick();
        helper.assertTrue(configuredFuse.isRemoved(), "Fuse multiplier must use the configured duration");

        helper.succeed();
    }

    private static Creeper naturalCreeper(GameTestHelper helper, BlockPos position, Player target) {
        Creeper creeper = helper.spawn(EntityType.CREEPER, position);
        creeper.setNoAi(true);
        target.setPos(creeper.getX(), creeper.getY(), creeper.getZ());
        creeper.setTarget(target);
        SwellGoal goal = new SwellGoal(creeper);
        helper.assertTrue(goal.canUse(), "Close target must allow natural creeper swelling");
        goal.start();
        goal.tick();
        helper.assertTrue(creeper.getSwellDir() > 0, "Natural swell goal must begin ignition");
        return creeper;
    }

    private static void tick(Creeper creeper, int ticks) {
        for (int index = 0; index < ticks; index++) {
            creeper.tick();
        }
    }
}
