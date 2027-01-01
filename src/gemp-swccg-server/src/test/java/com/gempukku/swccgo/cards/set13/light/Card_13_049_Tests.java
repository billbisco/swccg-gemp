package com.gempukku.swccgo.cards.set13.light;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Your Insight Serves You Well */
public class Card_13_049_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("dest", "1_19"); // Luke Skywalker
                    put("card", "13_49"); // Your Insight Serves You Well
                }},
                new HashMap<>() {{
                    put("crew", "1_266"); // Scanning Crew
                    put("insert", "4_125"); // Knowledge And Defense
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void YourInsightServesYouWellStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Your Insight Serves You Well", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEFENSIVE_SHIELD);
            add(Icon.REFLECTIONS_III);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    private VirtualTableScenario GetStarted() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        scn.EnsureDSForcePile(4);
        return scn;
    }

    @Test
    public void YourInsightServesYouWellCancelsScanningCrew() {
        var scn = GetStarted();
        scn.MoveCardsToDSHand(scn.GetDSCard("crew"));
        scn.MoveCardsToLSHand(scn.GetLSCard("dest"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(scn.GetDSCard("crew"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("crew"));
        assertInHand(scn.GetLSCard("dest"));
        assertTrue(scn.GetLSCard("card").getZone().isInPlay());
    }

    @Test
    public void YourInsightServesYouWellCancelsACardThatIsInserted() {
        var scn = GetStarted();
        scn.MoveCardsToDSHand(scn.GetDSCard("insert"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("insert"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("insert"));
    }
}
