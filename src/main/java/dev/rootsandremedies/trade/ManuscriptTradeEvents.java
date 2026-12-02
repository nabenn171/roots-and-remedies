package dev.rootsandremedies.trade;

import dev.rootsandremedies.registry.ModItems;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;

/** Supported NeoForge hooks for manuscript purchasing and selling. */
public final class ManuscriptTradeEvents {
    public static final float LIBRARIAN_LISTING_CHANCE = 0.5F;
    public static final float WANDERING_TRADER_OFFER_CHANCE = 0.10F;
    private static final String WANDERING_TRADE_ROLLED = "rootsandremedies:manuscript_trade_rolled";

    private ManuscriptTradeEvents() {
    }

    public static void onVillagerTrades(VillagerTradesEvent event) {
        if (event.getType() == VillagerProfession.LIBRARIAN) {
            event.getTrades().get(4).add(ManuscriptTradeEvents::createLibrarianOffer);
        }
    }

    public static void onEntityJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof WanderingTrader trader)) {
            return;
        }

        if (trader.getPersistentData().getBoolean(WANDERING_TRADE_ROLLED)) {
            return;
        }
        trader.getPersistentData().putBoolean(WANDERING_TRADE_ROLLED, true);

        MerchantOffer offer = createWanderingOffer(trader.getRandom());
        if (offer != null) {
            trader.getOffers().add(offer);
        }
    }

    @Nullable
    public static MerchantOffer createLibrarianOffer(Entity trader, RandomSource random) {
        if (random.nextFloat() >= LIBRARIAN_LISTING_CHANCE) {
            return null;
        }
        Item manuscript = randomManuscript(random);
        int emeraldPayment = 5 + random.nextInt(4);
        return new MerchantOffer(
                new ItemCost(manuscript, 1),
                new ItemStack(Items.EMERALD, emeraldPayment),
                4,
                30,
                0.05F
        );
    }

    @Nullable
    public static MerchantOffer createWanderingOffer(RandomSource random) {
        if (random.nextFloat() >= WANDERING_TRADER_OFFER_CHANCE) {
            return null;
        }
        return new MerchantOffer(
                new ItemCost(Items.EMERALD, 24),
                new ItemStack(randomManuscript(random)),
                1,
                1,
                0.0F
        );
    }

    public static Item randomManuscript(RandomSource random) {
        List<? extends Item> manuscripts = ModItems.manuscriptItems();
        return manuscripts.get(random.nextInt(manuscripts.size()));
    }
}
