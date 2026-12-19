package com.gempukku.swccgo.achievements.b31;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Tibrin Trade (tibrin-trade), Ships and places, 3 points, Light Side.
 * Catalog wording: "You exchange 3 cards in hand for a card in your Lost Pile with Tibrin."
 * <p>
 * Played with real cards in {@link SystemsTable}: Light's X-wing occupies Tibrin and Light exchanges its three cards in hand
 * for the Rebel Trooper in its Lost Pile. Near miss: Kirdo III's text gets Light a card instead.
 */
public class Achievement_tibrin_trade_Tests {
    private static final String ID = "tibrin-trade";

    @Test
    public void TibrinTradeCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Tibrin Trade", row.name());
        assertEquals("You exchange 3 cards in hand for a card in your Lost Pile with Tibrin.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void TibrinsExchangeEarnsItForLightOnly() {
        var scn = SystemsTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        SystemsTable.occupy(scn, scn.GetLSCard("tibrin"), scn.GetLSCard("xwing1"));
        SystemsTable.readyTibrin(scn);
        scn.SkipToLSTurn(Phase.CONTROL);

        SystemsTable.tibrinExchanges(scn);

        awards.AssertEarned(scn.LS, ID);
        assertEquals("Tibrin", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void KirdoIIITakingAKitonakEarnsNothing() {
        var scn = SystemsTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        SystemsTable.occupy(scn, scn.GetLSCard("kirdo"), scn.GetLSCard("xwing1"));
        scn.SkipToLSTurn(Phase.CONTROL);

        SystemsTable.kirdoTakesTheKitonak(scn);

        awards.AssertNobodyEarned(ID);
    }
}
