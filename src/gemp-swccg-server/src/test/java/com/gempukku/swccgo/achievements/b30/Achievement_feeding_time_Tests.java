package com.gempukku.swccgo.achievements.b30;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * Feeding Time (feeding-time), Ships and places, 3 points, Dark Side.
 * Catalog wording: "You retrieve Force when a character is eaten at Jabba's Palace: Rancor Pit."
 * <p>
 * Jabba's Palace: Rancor Pit (6_166; light side: "If your character here is 'eaten,' opponent retrieves Force equal to
 * character's forfeit."). The Rancor (6_139, ferocity 8 + destiny) attacks Luke Skywalker (1_19, power 3, forfeit 7)
 * there in Dark's battle phase; Dark's attack destiny is 3 and Light draws no defense destiny, so Luke is eaten.
 */
public class Achievement_feeding_time_Tests {
    private static final String ID = "feeding-time";

    private static VirtualTableScenario table() {
        var scn = B30Table.open(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("pit", "6_166");
                    put("rancor", "6_139");
                }});
        scn.StartGame();
        var pit = scn.GetDSCard("pit");
        scn.MoveLocationToTable(pit);
        scn.MoveCardsToLocation(pit, scn.GetDSCard("rancor"), scn.GetLSCard("luke"));
        return scn;
    }

    /** In Dark's battle phase the Rancor attacks Luke: 8 + 3 = 11 against power 3. Luke is eaten. */
    private static void rancorEatsLuke(VirtualTableScenario scn) {
        scn.SkipToPhase(Phase.BATTLE);
        scn.PrepareDSDestiny(3);
        scn.DSUseCardAction(scn.GetDSCard("rancor"), "Initiate attack");
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        scn.PassAllResponsesUntil("Do you want to draw 1 destiny?");
        scn.LSChooseNo();
        scn.PassAllResponses();
        assertFalse(scn.GetLSCard("luke").getZone().isInPlay());
    }

    @Test
    public void FeedingTimeCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Feeding Time", row.name());
        assertEquals("You retrieve Force when a character is eaten at Jabba's Palace: Rancor Pit.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void LukeEatenInThePitEarnsItForDarkOnly() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3));

        rancorEatsLuke(scn);

        // Luke's forfeit is 7: Dark retrieves all three cards of its Lost Pile.
        assertEquals(0, scn.GetDSLostPileCount());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void NothingToRetrieveDoesNotEarnIt() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        assertEquals(0, scn.GetDSLostPileCount());

        rancorEatsLuke(scn);

        awards.AssertNobodyEarned(ID);
    }
}
