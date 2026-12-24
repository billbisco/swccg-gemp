package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_070_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("failure", "7_70");
                    put("ridge", "3_62");
                }},
                new HashMap<>() {{
                    put("plains", "3_148");
                    put("walker", "3_155");
                    put("tempest", "8_171");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void MechanicalFailureStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("failure").getBlueprint();

        assertEquals("Mechanical Failure", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.UTINNI, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private VirtualTableScenario FailureDeployedOnRidge() {
        var scn = GetScenario();
        var failure = scn.GetLSCard("failure");
        var ridge = scn.GetLSCard("ridge");
        var plains = scn.GetDSCard("plains");
        var walker = scn.GetDSCard("walker");
        scn.StartGame();
        scn.MoveLocationToTable(ridge);
        scn.MoveLocationToTable(plains);
        scn.MoveCardsToLocation(plains, walker);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("tempest"));
        scn.MoveCardsToLSHand(failure);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(failure);
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSStartingLocation()));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        scn.LSChooseCard(ridge);
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSCard("tempest")));
        scn.LSChooseCard(walker);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(ridge, failure));
        return scn;
    }

    @Test
    public void MechanicalFailureMakesTargetedCombatVehiclePowerAndForfeitZero() {
        var scn = FailureDeployedOnRidge();
        assertEquals(0, scn.GetPower(scn.GetDSCard("walker")));
        assertEquals(0, scn.GetForfeit(scn.GetDSCard("walker")));
        assertNotEquals(0, scn.GetPower(scn.GetDSCard("tempest")));
    }

    private void WalkerReachesFailureAndDraws(VirtualTableScenario scn, int destiny) {
        scn.SkipToDSTurn(Phase.MOVE);
        scn.PrepareDSDestiny(destiny);
        scn.DSMoveCard(scn.GetDSCard("walker"), scn.GetLSCard("ridge"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("ridge"), scn.GetDSCard("walker"));
    }

    @Test
    public void MechanicalFailureIsCanceledIfDestinyDrawnOnReachingItIsMoreThanTwo() {
        var scn = FailureDeployedOnRidge();
        WalkerReachesFailureAndDraws(scn, 3);
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("failure"));
        assertNotEquals(0, scn.GetPower(scn.GetDSCard("walker")));
    }

    @Test
    public void MechanicalFailureStaysIfDestinyIsTwoAndTargetDrawsAgainNextMovePhase() {
        var scn = FailureDeployedOnRidge();
        //test1: 2 is not more than 2; no second draw in the same move phase
        //test2: the next move phase allows another draw, which cancels it
        var failure = scn.GetLSCard("failure");
        WalkerReachesFailureAndDraws(scn, 2);
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("ridge"), failure)); //test1
        assertEquals(0, scn.GetPower(scn.GetDSCard("walker")));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(failure));
        scn.SkipToLSTurn(Phase.MOVE);
        scn.PrepareDSDestiny(3);
        scn.LSPass();
        scn.DSUseCardAction(failure, "Draw destiny to cancel");
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, failure); //test2
    }
}
