package dev.rootsandremedies.event;

import dev.rootsandremedies.ai.CreatureRetaliationTracker;
import dev.rootsandremedies.ai.ProtectivePlayerAvoidanceGoal;
import dev.rootsandremedies.registry.ModMobEffects;
import dev.rootsandremedies.registry.ModTags;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

/** Registers avoidance once per server mob and records successful player retaliation exceptions. */
public final class CreatureAvoidanceEvents {
    private static final int AVOIDANCE_GOAL_PRIORITY = 3;

    private CreatureAvoidanceEvents() {
    }

    public static void onEntityJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide || !(event.getEntity() instanceof PathfinderMob mob)) {
            return;
        }
        if (mob instanceof Creeper) {
            addGoalOnce(mob, ModMobEffects.FELINE_MUSK);
        }
        if (mob.getType().is(ModTags.WOLF_MUSK_AFFECTED)) {
            addGoalOnce(mob, ModMobEffects.WOLF_MUSK);
        }
    }

    public static void onLivingDamage(LivingDamageEvent.Post event) {
        if (event.getEntity().level().isClientSide || event.getNewDamage() <= 0.0F) {
            return;
        }
        Player attacker = findPlayerAttacker(event.getSource().getEntity(), event.getSource().getDirectEntity());
        if (attacker == null) {
            return;
        }
        if (event.getEntity() instanceof Creeper && attacker.hasEffect(ModMobEffects.FELINE_MUSK)) {
            CreatureRetaliationTracker.recordSuccessfulAttack(event.getEntity(), attacker);
        } else if (event.getEntity() instanceof Hoglin && attacker.hasEffect(ModMobEffects.HOGLIN_REPELLENT)) {
            CreatureRetaliationTracker.recordSuccessfulAttack(event.getEntity(), attacker);
        } else if (event.getEntity().getType().is(ModTags.WOLF_MUSK_AFFECTED)
                && attacker.hasEffect(ModMobEffects.WOLF_MUSK)) {
            CreatureRetaliationTracker.recordSuccessfulAttack(event.getEntity(), attacker);
        }
    }

    private static void addGoalOnce(PathfinderMob mob, Holder<MobEffect> effect) {
        boolean present = mob.goalSelector.getAvailableGoals().stream()
                .map(WrappedGoal::getGoal)
                .filter(ProtectivePlayerAvoidanceGoal.class::isInstance)
                .map(ProtectivePlayerAvoidanceGoal.class::cast)
                .anyMatch(goal -> goal.usesEffect(effect));
        if (!present) {
            mob.goalSelector.addGoal(AVOIDANCE_GOAL_PRIORITY, new ProtectivePlayerAvoidanceGoal(mob, effect));
        }
    }

    private static Player findPlayerAttacker(Entity causingEntity, Entity directEntity) {
        if (causingEntity instanceof Player player) {
            return player;
        }
        if (directEntity instanceof Projectile projectile && projectile.getOwner() instanceof Player player) {
            return player;
        }
        return null;
    }
}
