package dev.rootsandremedies.ai;

import java.util.Set;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** Per-creature, per-player 15-second avoidance suspension stored in ordinary persistent entity data. */
public final class CreatureRetaliationTracker {
    public static final int RETALIATION_DURATION_TICKS = 300;
    private static final String DATA_KEY = "rootsandremedies_avoidance_retaliation";

    private CreatureRetaliationTracker() {
    }

    public static void recordSuccessfulAttack(LivingEntity creature, Player attacker) {
        recordSuccessfulAttack(creature, attacker, creature.level().getGameTime());
    }

    public static boolean isAvoidanceSuspended(LivingEntity creature, Player player) {
        return isAvoidanceSuspended(creature, player, creature.level().getGameTime());
    }

    public static void recordSuccessfulAttack(LivingEntity creature, Player attacker, long gameTime) {
        CompoundTag entries = getPrunedEntries(creature, gameTime);
        entries.putLong(attacker.getUUID().toString(), gameTime + RETALIATION_DURATION_TICKS);
        creature.getPersistentData().put(DATA_KEY, entries);
    }

    public static boolean isAvoidanceSuspended(LivingEntity creature, Player player, long gameTime) {
        CompoundTag entries = getPrunedEntries(creature, gameTime);
        long expiry = entries.getLong(player.getUUID().toString());
        saveOrRemove(creature, entries);
        return expiry > gameTime;
    }

    public static boolean hasStoredEntries(LivingEntity creature) {
        return creature.getPersistentData().contains(DATA_KEY);
    }

    private static CompoundTag getPrunedEntries(LivingEntity creature, long gameTime) {
        CompoundTag entries = creature.getPersistentData().getCompound(DATA_KEY).copy();
        Set<String> keys = Set.copyOf(entries.getAllKeys());
        keys.stream().filter(key -> entries.getLong(key) <= gameTime).forEach(entries::remove);
        return entries;
    }

    private static void saveOrRemove(LivingEntity creature, CompoundTag entries) {
        if (entries.isEmpty()) {
            creature.getPersistentData().remove(DATA_KEY);
        } else {
            creature.getPersistentData().put(DATA_KEY, entries);
        }
    }
}
