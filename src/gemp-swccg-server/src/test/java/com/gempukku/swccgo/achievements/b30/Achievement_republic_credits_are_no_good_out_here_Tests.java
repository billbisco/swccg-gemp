package com.gempukku.swccgo.achievements.b30;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Republic Credits Are No Good Out Here (republic-credits-are-no-good-out-here), Ships and places, 3 points, Generic.
 * Catalog wording: "You retrieve Force with Tatooine: Marketplace 3 times in one game."
 * <p>
 * Dark's starting site is Tatooine: Marketplace (12_176; dark side: "If you occupy, once during each of your control
 * phases may use 3 Force to retrieve 1 Force."; light side: the same for 5 Force). A Stormtrooper (1_194) or a Rebel
 * Trooper (1_28) occupies it; three filler cards wait in each Lost Pile.
 */
public class Achievement_republic_credits_are_no_good_out_here_Tests {
    private static final String ID = "republic-credits-are-no-good-out-here";

    private static VirtualTableScenario table() {
        var scn = B30Table.open(
                new HashMap<>() {{
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                }});
        scn.StartGame();
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(1), scn.GetLSFiller(2), scn.GetLSFiller(3));
        return scn;
    }

    /** Dark, in its control phase (with 3 Force activated before it began), uses 3 Force to retrieve 1 Force. */
    private static void darkRetrieves(VirtualTableScenario scn) {
        int lost = scn.GetDSLostPileCount();
        scn.DSUseCardAction(scn.GetDSStartingLocation(), "Retrieve 1 Force");
        scn.PassAllResponses();
        assertEquals(lost - 1, scn.GetDSLostPileCount());
    }

    /** Light, in its control phase (with 5 Force activated before it began), uses 5 Force to retrieve 1 Force. */
    private static void lightRetrieves(VirtualTableScenario scn) {
        int lost = scn.GetLSLostPileCount();
        scn.LSUseCardAction(scn.GetDSStartingLocation(), "Retrieve 1 Force");
        scn.PassAllResponses();
        assertEquals(lost - 1, scn.GetLSLostPileCount());
    }

    /** Dark retrieves in each of its first {@code turns} control phases. */
    private static void darkRetrievesInTurns(VirtualTableScenario scn, int turns) {
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"));
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.CONTROL);
        darkRetrieves(scn);
        for (int turn = 2; turn <= turns; turn++) {
            scn.DSActivateForceCheat(3);
            scn.SkipToDSTurn(Phase.CONTROL);
            darkRetrieves(scn);
        }
    }

    @Test
    public void RepublicCreditsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Republic Credits Are No Good Out Here", row.name());
        assertEquals("You retrieve Force with Tatooine: Marketplace 3 times in one game.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void ThreeMarketplaceRetrievalsEarnItOnceForDarkOnly() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);

        darkRetrievesInTurns(scn, 3);

        assertEquals(1, awards.Count(scn.DS, ID));
        assertEquals("3", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ThreeMarketplaceRetrievalsEarnItForLightOnly() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("rebel"));

        for (int turn = 1; turn <= 3; turn++) {
            scn.LSActivateForceCheat(5);
            scn.SkipToLSTurn(Phase.CONTROL);
            lightRetrieves(scn);
        }

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TwoMarketplaceRetrievalsDoNotEarnIt() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);

        darkRetrievesInTurns(scn, 2);

        awards.AssertNobodyEarned(ID);
    }
}
