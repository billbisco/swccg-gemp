package com.gempukku.swccgo.achievements.b30;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Pieces Of Threepio (pieces-of-threepio), Ships and places, 1 point, Generic.
 * Catalog wording: "Your Cloud City: Incinerator retrieves a droid."
 * <p>
 * Cloud City: Incinerator (5_170 Dark's: "If you control, during your control phase, may use 2 Force to retrieve one
 * droid."; 5_81 Light's: "If you occupy, during your control phase, may use 3 Force to retrieve one droid."). The droids:
 * 5D6-RA-7 (1_163, Dark) and R2-X2 (1_24, Light). A Stormtrooper (1_194) or a Rebel Trooper (1_28) holds the site.
 */
public class Achievement_pieces_of_threepio_Tests {
    private static final String ID = "pieces-of-threepio";

    private static VirtualTableScenario table() {
        var scn = B30Table.open(
                new HashMap<>() {{
                    put("incinerator", "5_81");
                    put("droid", "1_24");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("incinerator", "5_170");
                    put("droid", "1_163");
                    put("trooper", "1_194");
                }});
        scn.StartGame();
        return scn;
    }

    @Test
    public void PiecesOfThreepioCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Pieces Of Threepio", row.name());
        assertEquals("Your Cloud City: Incinerator retrieves a droid.", row.description());
        assertEquals(1, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void DarksIncineratorRetrievingFivedesixEarnsItForDarkOnly() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        var incinerator = scn.GetDSCard("incinerator");
        scn.MoveLocationToTable(incinerator);
        scn.MoveCardsToLocation(incinerator, scn.GetDSCard("trooper"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("droid"));
        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.CONTROL);

        scn.DSUseCardAction(incinerator, "Retrieve a droid");
        scn.PassAllResponsesUntil("Choose card to retrieve");
        scn.DSChooseCard(scn.GetDSCard("droid"));
        scn.PassAllResponses();

        assertEquals(0, scn.GetDSLostPileCount());
        awards.AssertEarned(scn.DS, ID);
        assertEquals("5D6-RA-7 (Fivedesix)", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void LightsIncineratorRetrievingR2X2EarnsItForLightOnly() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        var incinerator = scn.GetLSCard("incinerator");
        scn.MoveLocationToTable(incinerator);
        scn.MoveCardsToLocation(incinerator, scn.GetLSCard("rebel"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("droid"));
        scn.LSActivateForceCheat(3);
        scn.SkipToLSTurn(Phase.CONTROL);

        scn.LSUseCardAction(incinerator, "Retrieve a droid");
        scn.PassAllResponsesUntil("Choose card to retrieve");
        scn.LSChooseCard(scn.GetLSCard("droid"));
        scn.PassAllResponses();

        assertEquals(0, scn.GetLSLostPileCount());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TheIncineratorFindingNoDroidDoesNotEarnIt() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        var incinerator = scn.GetDSCard("incinerator");
        scn.MoveLocationToTable(incinerator);
        scn.MoveCardsToLocation(incinerator, scn.GetDSCard("trooper"));
        // Only a filler card (not a droid) is in Dark's Lost Pile: nothing to retrieve.
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(1));
        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.CONTROL);

        scn.DSUseCardAction(incinerator, "Retrieve a droid");
        scn.PassAllResponses();

        assertEquals(1, scn.GetDSLostPileCount());
        awards.AssertNobodyEarned(ID);
    }
}
