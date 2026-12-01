package dev.rootsandremedies.ai;

import dev.rootsandremedies.registry.ModMobEffects;
import java.util.Optional;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import net.minecraft.world.entity.player.Player;

/** Integrates Hoglin Repellent with the hoglin's existing Brain avoidance activity. */
public final class HoglinRepellentAi {
    public static final double AVOIDANCE_RADIUS = 7.0;
    private static final double AVOIDANCE_RADIUS_SQUARED = AVOIDANCE_RADIUS * AVOIDANCE_RADIUS;
    private static final String OWNED_AVOID_TARGET = "rootsandremedies_hoglin_repellent_target";

    private HoglinRepellentAi() {
    }

    public static void updateAvoidance(Hoglin hoglin) {
        Brain<Hoglin> brain = hoglin.getBrain();
        Optional<LivingEntity> currentTarget = brain.getMemory(MemoryModuleType.AVOID_TARGET);
        boolean ownsCurrentTarget = currentTarget.filter(target -> ownsTarget(hoglin, target)).isPresent();

        if (hoglin.getPersistentData().hasUUID(OWNED_AVOID_TARGET) && !ownsCurrentTarget) {
            hoglin.getPersistentData().remove(OWNED_AVOID_TARGET);
        }

        Optional<Player> protectedPlayer = findProtectedPlayer(hoglin, brain);
        if (protectedPlayer.isEmpty()) {
            if (ownsCurrentTarget) {
                brain.eraseMemory(MemoryModuleType.AVOID_TARGET);
                brain.eraseMemory(MemoryModuleType.WALK_TARGET);
                hoglin.getPersistentData().remove(OWNED_AVOID_TARGET);
            }
            return;
        }

        if (currentTarget.isPresent() && !ownsCurrentTarget) {
            return;
        }

        Player player = protectedPlayer.get();
        brain.eraseMemory(MemoryModuleType.ATTACK_TARGET);
        brain.eraseMemory(MemoryModuleType.WALK_TARGET);
        brain.setMemory(MemoryModuleType.AVOID_TARGET, player);
        hoglin.getPersistentData().putUUID(OWNED_AVOID_TARGET, player.getUUID());
    }

    public static boolean isRepellentAvoidanceActive(Hoglin hoglin) {
        return hoglin.getBrain().getMemory(MemoryModuleType.AVOID_TARGET)
                .filter(target -> ownsTarget(hoglin, target))
                .filter(Player.class::isInstance)
                .map(Player.class::cast)
                .filter(Player::isAlive)
                .filter(player -> player.hasEffect(ModMobEffects.HOGLIN_REPELLENT))
                .filter(player -> !CreatureRetaliationTracker.isAvoidanceSuspended(hoglin, player))
                .isPresent();
    }

    private static Optional<Player> findProtectedPlayer(Hoglin hoglin, Brain<Hoglin> brain) {
        NearestVisibleLivingEntities visibleEntities = brain
                .getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES)
                .orElse(NearestVisibleLivingEntities.empty());
        return visibleEntities.findClosest(entity -> entity instanceof Player player
                        && EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(player)
                        && player.hasEffect(ModMobEffects.HOGLIN_REPELLENT)
                        && hoglin.distanceToSqr(player) <= AVOIDANCE_RADIUS_SQUARED
                        && !CreatureRetaliationTracker.isAvoidanceSuspended(hoglin, player))
                .filter(Player.class::isInstance)
                .map(Player.class::cast);
    }

    private static boolean ownsTarget(Hoglin hoglin, LivingEntity target) {
        CompoundTag data = hoglin.getPersistentData();
        return data.hasUUID(OWNED_AVOID_TARGET) && data.getUUID(OWNED_AVOID_TARGET).equals(target.getUUID());
    }
}
