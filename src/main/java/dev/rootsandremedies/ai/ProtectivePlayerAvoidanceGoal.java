package dev.rootsandremedies.ai;

import javax.annotation.Nullable;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.player.Player;

/** Vanilla pathfinding avoidance filtered by player effect and per-creature retaliation state. */
public final class ProtectivePlayerAvoidanceGoal extends AvoidEntityGoal<Player> {
    public static final float AVOIDANCE_RADIUS = 6.0F;
    private final Holder<MobEffect> protectiveEffect;

    public ProtectivePlayerAvoidanceGoal(PathfinderMob mob, Holder<MobEffect> protectiveEffect) {
        super(
                mob,
                Player.class,
                entity -> entity instanceof Player player
                        && player.hasEffect(protectiveEffect)
                        && !CreatureRetaliationTracker.isAvoidanceSuspended(mob, player),
                AVOIDANCE_RADIUS,
                1.0,
                1.2,
                EntitySelector.NO_CREATIVE_OR_SPECTATOR::test
        );
        this.protectiveEffect = protectiveEffect;
    }

    public boolean usesEffect(Holder<MobEffect> effect) {
        return this.protectiveEffect.equals(effect);
    }

    @Nullable
    public Player getPlayerToAvoid() {
        return this.toAvoid;
    }
}
