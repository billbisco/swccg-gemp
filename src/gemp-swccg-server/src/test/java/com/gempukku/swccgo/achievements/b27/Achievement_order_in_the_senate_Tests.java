package com.gempukku.swccgo.achievements.b27;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Order In The Senate (order-in-the-senate), People, 3 points, Light Side.
 * Catalog wording: "Your Mas Amedda, while with Valorum, makes an opponent lose 2 Force."
 * <p>
 * Mas Amedda (12_15, Coruscant): "If with Valorum, your Force generation at this location is +1. While in a senate
 * majority, once during your control phase, if you occupy a battleground site and a battleground system, opponent
 * loses 2 Force." Light's Mas Amedda and Supreme Chancellor Valorum (12_30) are at Coruscant: Galactic Senate (12_75;
 * Light holds the senate majority), Luke Skywalker (1_19) occupies Tatooine: Marketplace and a Corellian Corvette
 * (1_140, permanent pilot) occupies Tatooine (1_127). The near miss leaves Valorum out.
 */
public class Achievement_order_in_the_senate_Tests {
    private static final String ID = "order-in-the-senate";

    private static VirtualTableScenario table(boolean valorum) {
        var scn = B27Table.open(
                new HashMap<>() {{
                    put("mas", "12_15");
                    put("valorum", "12_30");
                    put("senate", "12_75");
                    put("luke", "1_19");
                    put("tatooine", "1_127");
                    put("corvette", "1_140");
                }},
                new HashMap<>());
        scn.StartGame();
        var senate = scn.GetLSCard("senate");
        scn.MoveLocationToTable(senate);
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(senate, scn.GetLSCard("mas"));
        if (valorum)
            scn.MoveCardsToLocation(senate, scn.GetLSCard("valorum"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("corvette"));
        return scn;
    }

    /** Light's control phase: Mas Amedda makes Dark lose 2 Force from its Reserve Deck. */
    private static void masAmeddaMakesDarkLoseTwo(VirtualTableScenario scn) {
        scn.SkipToLSTurn(Phase.CONTROL);
        int reserve = scn.GetDSReserveDeckCount();
        scn.LSUseCardAction(scn.GetLSCard("mas"), "Make opponent lose 2 Force");
        scn.PassAllResponsesUntil("Choose Force to lose");
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(reserve - 2, scn.GetDSReserveDeckCount());
    }

    @Test
    public void OrderInTheSenateCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Order In The Senate", row.name());
        assertEquals("Your Mas Amedda, while with Valorum, makes an opponent lose 2 Force.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void MasAmeddaWithValorumMakingDarkLoseTwoForceEarnsItForLightOnly() {
        var scn = table(true);
        var awards = AchievementRecorder.attach(scn);

        masAmeddaMakesDarkLoseTwo(scn);

        awards.AssertEarned(scn.LS, ID);
        assertEquals("2", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void MasAmeddaWithoutValorumEarnsNothing() {
        var scn = table(false);
        var awards = AchievementRecorder.attach(scn);

        masAmeddaMakesDarkLoseTwo(scn);

        awards.AssertNobodyEarned(ID);
    }
}
