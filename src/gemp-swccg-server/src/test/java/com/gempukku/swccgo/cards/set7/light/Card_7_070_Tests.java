package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Mechanical Failure */
public class Card_7_070_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("canyon", "6_86"); // Tatooine: Hutt Canyon
                    put("desert", "6_85"); // Tatooine: Desert
                    put("card", "7_70"); // Mechanical Failure
                }},
                new HashMap<>() {{
                    put("atst", "3_156"); // Blizzard Scout 1
                    put("driver", "1_180"); // Imperial Pilot
                    put("other", "3_156"); // Blizzard Scout 1
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void MechanicalFailureStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Mechanical Failure", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    /** Mechanical Failure at the Marketplace targets the AT-ST at the Hutt Canyon next to it. */
    private VirtualTableScenario GetTargeted() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("canyon"));
        assertTrue(scn.IsAdjacentTo(scn.GetLSCard("canyon"), scn.GetDSStartingLocation()));
        scn.MoveCardsToLocation(scn.GetLSCard("canyon"), scn.GetDSCard("atst"));
        scn.BoardAsPilot(scn.GetDSCard("atst"), scn.GetDSCard("driver"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.GetPower(scn.GetDSCard("atst")) > 0);
        scn.LSDeployCard(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetDSStartingLocation());
        scn.LSChooseCard(scn.GetDSCard("atst"));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void MechanicalFailureMakesTheTargetsPowerAndForfeitZero() {
        var scn = GetTargeted();
        assertEquals(0, scn.GetPower(scn.GetDSCard("atst")));
        assertEquals(0, scn.GetForfeit(scn.GetDSCard("atst")));
    }

    private VirtualTableScenario Reach(int destiny) {
        var scn = GetTargeted();
        scn.SkipToDSTurn(Phase.MOVE);
        scn.PrepareDSDestiny(destiny);
        scn.DSMoveCard(scn.GetDSCard("atst"), scn.GetDSStartingLocation());
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void MechanicalFailureIsCanceledIfTheDestinyIsMoreThanTwoWhenReached() {
        var scn = Reach(3);
        assertFalse(scn.GetLSCard("card").getZone().isInPlay());
        assertTrue(scn.GetPower(scn.GetDSCard("atst")) > 0);
    }

    @Test
    public void MechanicalFailureTargetDrawsAgainNextMovePhaseIfTheDestinyIsTwo() {
        var scn = Reach(2);
        assertTrue(scn.GetLSCard("card").getZone().isInPlay());
        assertEquals(0, scn.GetPower(scn.GetDSCard("atst")));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetLSCard("card")));
        scn.SkipToLSTurn(Phase.MOVE);
        scn.PrepareDSDestiny(3);
        scn.LSPass();
        scn.DSUseCardAction(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertFalse(scn.GetLSCard("card").getZone().isInPlay());
    }
}
