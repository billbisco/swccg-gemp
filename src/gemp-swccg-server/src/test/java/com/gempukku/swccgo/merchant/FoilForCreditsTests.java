package com.gempukku.swccgo.merchant;

import com.gempukku.swccgo.collection.TestCollections;
import com.gempukku.swccgo.credits.CreditTable;
import com.gempukku.swccgo.db.MerchantDAO;
import com.gempukku.swccgo.db.PlayerDAO;
import com.gempukku.swccgo.db.vo.CollectionType;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

/** A foil for credits alone, beside the trade for four copies (#2003). */
public class FoilForCreditsTests {
    @Test
    public void aFoilCostsWhatTheTableSaysAndNeedsNoCopies() throws Exception {
        TestCollections collections = new TestCollections(mock(PlayerDAO.class));
        MerchantService merchant = new MerchantService(new SwccgCardBlueprintLibrary(), collections.manager, mock(MerchantDAO.class));
        Player rey = new Player(7, "Rey", "x", "u", null, null, null, null);
        int price = CreditTable.get().foilStraight;
        collections.manager.addCurrencyToPlayerCollection(false, "test", rey, CollectionType.MY_CARDS, price + 100);
        collections.history.clear();
        //test1: an old price, a foil of a foil, a pack and a card that nobody knows
        assertThrows(MerchantException.class, () -> merchant.buyFoil(rey, "1_19", 1));
        for (String wrong : new String[]{"1_19*", "Premiere - Booster Pack", "1_99999"})
            assertThrows(MerchantException.class, () -> merchant.buyFoil(rey, wrong, price), wrong);
        assertEquals(List.of(), collections.history);
        //test2: paid, and there
        merchant.buyFoil(rey, "1_19", price);
        assertEquals(100, collections.credits(rey));
        assertEquals(1, collections.manager.getPlayerCollection(rey, "permanent").getItemCount("1_19*"));
        assertEquals(List.of("Rey -" + price + " Items bought", "Rey +0 Items bought"), collections.history);
        //test3: not enough
        assertThrows(MerchantException.class, () -> merchant.buyFoil(rey, "1_19", price));
        assertEquals(100, collections.credits(rey));
    }
}
