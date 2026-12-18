package com.gempukku.swccgo.achievements.b01;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Double Or Nothing (the-modal-nodes, id kept from the old name The Modal Nodes), People, 3 points, Generic.
 * Catalog wording: "You win a 'wager'."
 * <p>
 * Bill, 18 Dec 2026: winning a 'wager' at all is the achievement; no other Bith are needed. Whoever wins earns it, also
 * when it was the opponent's card that made the wager. The four 'wager' cards:
 * <ul>
 *   <li>Figrin D'an (1_9, Light): Light draws three destiny, Dark two; the higher total wins.</li>
 *   <li>Barquin D'an (7_166, Dark): both draw two, +1 to Dark's total for each of its gamblers at the same site
 *       (Barquin himself is one).</li>
 *   <li>Vedain (6_127, Dark): at a Jabba's Palace site, 2 Force: both draw one destiny; the lower number loses 1 Force.</li>
 *   <li>Jabba Desilijic Tiure (13_71, Dark): at Podrace Arena (11_94): both draw one destiny; the lower total loses 1
 *       Force.</li>
 * </ul>
 * The destiny draws are stacked on the Reserve Decks.
 */
public class Achievement_the_modal_nodes_Tests {
    private static final String ID = "the-modal-nodes";

    private static VirtualTableScenario table() {
        return B01Table.open(
                new HashMap<>() {{
                    put("figrin", "1_009");
                }},
                new HashMap<>() {{
                    put("barquin", "7_166");
                    put("vedain", "6_127");
                    put("chamber", "6_162");    // Jabba's Palace: Audience Chamber
                    put("jabba", "13_71");
                    put("arena", "11_94");      // Tatooine: Podrace Arena
                }});
    }

    @Test
    public void DoubleOrNothingCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Double Or Nothing", row.name());
        assertEquals("You win a 'wager'.", row.description());
        assertEquals(3, row.points());
        assertEquals("People", row.group());
        assertEquals("Generic", row.side());
    }

    /** Light's Figrin D'an makes the wager; Light's three destiny and Dark's two are stacked. */
    private static void figrinWagers(VirtualTableScenario scn, int light1, int light2, int light3, int dark1, int dark2) {
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("figrin"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(1);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSDestiny(light1), scn.GetLSDestiny(light2), scn.GetLSDestiny(light3));
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSDestiny(dark1), scn.GetDSDestiny(dark2));
        scn.LSUseCardAction(scn.GetLSCard("figrin"), "wager");
    }

    @Test
    public void FigrinWinningAloneEarnsItForLightOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // No other Bith at the site. 3 + 4 + 5 = 12 beats 1 + 2 = 3. Light declines the retrieval.
        figrinWagers(scn, 3, 4, 5, 1, 2);
        scn.PassAllResponsesUntil("Do you want to retrieve a random card from your Lost Pile?");
        scn.LSChooseNo();
        scn.PassAllResponsesUntil("Choose Control action or Pass");

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void FigrinLosingTheWagerEarnsItForTheWinnerOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // 0 + 1 + 2 = 3 loses to 6 + 7 = 13: Dark wins Light's wager (and declines the retrieval); Light, the loser,
        // earns nothing.
        figrinWagers(scn, 0, 1, 2, 6, 7);
        scn.PassAllResponsesUntil("Do you want to retrieve a random card from your Lost Pile?");
        scn.DSChooseNo();
        scn.PassAllResponsesUntil("Choose Control action or Pass");

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void BarquinWinningAloneEarnsItForDarkOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("barquin"));

        // Dark 6 + 7 (+1 for Barquin, a gambler) beats Light 0 + 1. Dark declines the retrieval.
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(1);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSDestiny(6), scn.GetDSDestiny(7));
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSDestiny(0), scn.GetLSDestiny(1));
        scn.DSUseCardAction(scn.GetDSCard("barquin"), "wager");
        scn.PassAllResponsesUntil("Do you want to retrieve a card from your Lost Pile?");
        scn.DSChooseNo();
        scn.PassAllResponsesUntil("Choose Control action or Pass");

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    /** Vedain at the Audience Chamber makes the wager in Dark's control phase (2 Force); Dark draws first. */
    private static void vedainWagers(VirtualTableScenario scn, int dark, int light) {
        var chamber = scn.GetDSCard("chamber");
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(chamber, scn.GetDSCard("vedain"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(2);
        scn.PrepareLSDestiny(light);
        scn.PrepareDSDestiny(dark);
        scn.DSUseCardAction(scn.GetDSCard("vedain"), "wager");
        scn.PassAllResponses();
    }

    @Test
    public void VedainWinningTheWagerEarnsItForDarkOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Dark 5 against Light 1: Light loses 1 Force.
        vedainWagers(scn, 5, 1);
        assertTrue(scn.AwaitingLSForceLossPayment());
        int lostBefore = scn.GetLSLostPileCount();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(1, scn.GetLSLostPileCount() - lostBefore);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void VedainLosingTheWagerEarnsItForLightOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Dark 1 against Light 5: Dark loses 1 Force; Light won the wager.
        vedainWagers(scn, 1, 5);
        assertTrue(scn.AwaitingDSForceLossPayment());
        int lostBefore = scn.GetDSLostPileCount();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(1, scn.GetDSLostPileCount() - lostBefore);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ATiedVedainWagerEarnsItForNobody() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // 3 against 3: a tie, nobody loses Force.
        vedainWagers(scn, 3, 3);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void JabbaDesilijicTiureWinningTheWagerEarnsItForDarkOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var arena = scn.GetDSCard("arena");
        scn.MoveLocationToTable(arena);
        scn.MoveCardsToLocation(arena, scn.GetDSCard("jabba"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareLSDestiny(2);
        scn.PrepareDSDestiny(5);

        // Dark 5 against Light 2 (nobody has won a Podrace): Light loses 1 Force.
        scn.DSUseCardAction(scn.GetDSCard("jabba"), "Wager");
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSForceLossPayment());
        int lostBefore = scn.GetLSLostPileCount();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(1, scn.GetLSLostPileCount() - lostBefore);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }
}
