package com.gempukku.swccgo.achievements.b01;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * The Modal Nodes (the-modal-nodes), People, 3 points, Generic.
 * Catalog wording: "Your Figrin D'an or Barquin D'an wins a 'wager' while 2 or more other Bith are at the same site."
 * <p>
 * <b>Retired</b> (18 Dec 2026): Bill asked for any won 'wager' to be the achievement, with no Bith needed. The existing
 * row The Wager (the-wager, "You win a wager.") already is exactly that, so this row is retired rather than duplicated.
 * The catalog keeps it flagged {@code "retired": true} so awards stored before then still show; these tests prove the
 * moment now earns The Wager and no longer earns this row.
 * <p>
 * Figrin D'an (Light): 'wager' in the control phase, Light draws three destiny and Dark two. Barquin D'an (Dark):
 * 'wager' in the control phase, both draw two. The destiny draws are stacked on the Reserve Decks.
 */
public class Achievement_the_modal_nodes_Tests {
    private static final String ID = "the-modal-nodes";
    private static final String THE_WAGER = "the-wager";

    private static VirtualTableScenario table() {
        return B01Table.open(
                new HashMap<>() {{
                    put("figrin", "1_009");
                    put("doikk", "2_007");
                    put("nalan", "2_013");
                }},
                new HashMap<>() {{
                    put("barquin", "7_166");
                    put("techmor", "2_105");
                    put("lirin", "2_094");
                }});
    }

    @Test
    public void TheModalNodesCatalogRowIsRetired() {
        var row = AchievementCatalog.allEntries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("The Modal Nodes", row.name());
        assertEquals("Your Figrin D'an or Barquin D'an wins a 'wager' while 2 or more other Bith are at the same site.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Generic", row.side());
        assertTrue(row.retired());
        assertFalse(AchievementCatalog.ids().contains(ID));
    }

    /** Light's Figrin D'an makes the wager; Light's three destiny and Dark's two are stacked. */
    private static void figrinWagers(VirtualTableScenario scn, int light1, int light2, int light3, int dark1, int dark2) {
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(1);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSDestiny(light1), scn.GetLSDestiny(light2), scn.GetLSDestiny(light3));
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSDestiny(dark1), scn.GetDSDestiny(dark2));
        scn.LSUseCardAction(scn.GetLSCard("figrin"), "wager");
    }

    @Test
    public void FigrinWinningWithTwoOtherBithNowEarnsOnlyTheWagerForLight() {
        var scn = table();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("figrin"), scn.GetLSCard("doikk"), scn.GetLSCard("nalan"));

        // 3 + 4 + 5 = 12 beats 1 + 2 = 3. Light declines the retrieval.
        figrinWagers(scn, 3, 4, 5, 1, 2);
        scn.PassAllResponsesUntil("Do you want to retrieve a random card from your Lost Pile?");
        scn.LSChooseNo();
        scn.PassAllResponsesUntil("Choose Control action or Pass");

        awards.AssertNobodyEarned(ID);
        awards.AssertEarned(scn.LS, THE_WAGER);
        awards.AssertNotEarned(scn.DS, THE_WAGER);
    }

    @Test
    public void FigrinWinningWithOnlyOneOtherBithDoesNotEarnIt() {
        var scn = table();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("figrin"), scn.GetLSCard("doikk"));

        figrinWagers(scn, 3, 4, 5, 1, 2);
        scn.PassAllResponsesUntil("Do you want to retrieve a random card from your Lost Pile?");
        scn.LSChooseNo();
        scn.PassAllResponsesUntil("Choose Control action or Pass");

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void FigrinLosingTheWagerEarnsItForNobody() {
        var scn = table();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("figrin"), scn.GetLSCard("doikk"), scn.GetLSCard("nalan"));

        // 0 + 1 + 2 = 3 loses to 6 + 7 = 13: Dark wins the wager, but it is Light's Figrin's wager.
        figrinWagers(scn, 0, 1, 2, 6, 7);
        scn.PassAllResponsesUntil("Do you want to retrieve a random card from your Lost Pile?");
        scn.DSChooseNo();
        scn.PassAllResponsesUntil("Choose Control action or Pass");

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void BarquinWinningWithTwoOtherBithNowEarnsOnlyTheWagerForDark() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("barquin"), scn.GetDSCard("techmor"), scn.GetDSCard("lirin"));

        // Dark 6 + 7 (+1 for Barquin, a gambler) beats Light 0 + 1. Dark declines the retrieval.
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(1);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSDestiny(6), scn.GetDSDestiny(7));
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSDestiny(0), scn.GetLSDestiny(1));
        scn.DSUseCardAction(scn.GetDSCard("barquin"), "wager");
        scn.PassAllResponsesUntil("Do you want to retrieve a card from your Lost Pile?");
        scn.DSChooseNo();
        scn.PassAllResponsesUntil("Choose Control action or Pass");

        awards.AssertNobodyEarned(ID);
        awards.AssertEarned(scn.DS, THE_WAGER);
        awards.AssertNotEarned(scn.LS, THE_WAGER);
    }
}
