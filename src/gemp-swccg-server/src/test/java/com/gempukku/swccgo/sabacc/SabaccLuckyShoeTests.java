package com.gempukku.swccgo.sabacc;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.gempukku.swccgo.ai.sabacc.SabaccAi;
import com.gempukku.swccgo.logic.sabacc.SabaccHandResult;
import com.gempukku.swccgo.logic.sabacc.SabaccVariant;
import com.gempukku.swccgo.sabacc.campaign.LuckyShoe;
import org.junit.Test;

import java.util.Random;

import static com.gempukku.swccgo.sabacc.SabaccTableTests.*;
import static org.junit.Assert.assertTrue;

/** The Test-only lucky shoe (swccg-guild/work#1802) deals the punter two plain cards making 9–11, and still lets them lose. */
public class SabaccLuckyShoeTests {

    private static JSONObject byId(JSONArray decks, String id) {
        for (int i = 0; i < decks.size(); i++)
            if (id.equals(decks.getJSONObject(i).getString("id")))
                return decks.getJSONObject(i);
        throw new IllegalArgumentException(id);
    }

    @Test
    public void theLuckyPunterStartsMostHandsNearElevenAndWinsMore() throws Exception {
        JSONArray decks = dealerDecks();
        Bank bank = new Bank(100_000);
        Table table = new Table(byId(decks, "rkik"), byId(decks, "iasa"), bank, new Bot(3, 10), 40, true, true,
                t -> t.withHandHook(new LuckyShoe(t.getHandHook(), SabaccVariant.DUNE_SEA, new Random(5), 1.0)))
                .withAi(DEALER, new SabaccAi())
                .withAi(PUNTER, new SabaccAi(10));
        table.start().playOut();
        int near = 0, punterWins = 0, dealerWins = 0;
        for (SabaccHandResult result : bank.results) {
            if (result.puntersCards() != null && result.puntersCards().size() >= 2) {
                int sum = result.puntersCards().get(0).value() + result.puntersCards().get(1).value();
                if (sum >= 9 && sum <= 11)
                    near++;
            }
            if (PUNTER.equals(result.winner()))
                punterWins++;
            else if (DEALER.equals(result.winner()))
                dealerWins++;
        }
        assertTrue("hands played", bank.results.size() >= 20);
        assertTrue("most lucky hands start at 9–11: " + near + "/" + bank.results.size(), near * 10 >= bank.results.size() * 7);
        assertTrue("the lucky punter wins more than the dealer: " + punterWins + " v " + dealerWins, punterWins > dealerWins);
    }
}
