package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.CardType;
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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Order To Engage */
public class Card_4_030_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "4_30"); // Order To Engage
                    put("rebel", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void OrderToEngageStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Order To Engage", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void OrderToEngageUsesTwoForceToDeployOnOpponentsSideOfTable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("card"));
        assertEquals(VirtualTableScenario.DS, scn.GetLSCard("card").getZoneOwner());
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }

    private VirtualTableScenario GetSetUp(boolean contested) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToSideOfTable(VirtualTableScenario.DS, scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"));
        scn.MoveCardsToLocation(contested ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetLSCard("rebel"));
        return scn;
    }

    @Test
    public void OrderToEngageMakesOpponentLoseThreeForceIfTheyDidNotBattleWhereBothPlayersHavePresence() {
        var scn = GetSetUp(true);
        scn.SkipToPhase(Phase.BATTLE);
        scn.PassBattleActions();
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSForceLossPayment());
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(3, scn.GetDSLostPileCount());
    }

    @Test
    public void OrderToEngageDoesNothingAfterBattleThereOrWithoutBothPlayersPresence() {
        var scn = GetSetUp(true);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        scn.SkipToDamageSegment(false);
        scn.PassAllResponses();
        scn.SkipToPhase(Phase.MOVE);
        assertEquals(0, scn.GetDSLostPileCount());
        scn = GetSetUp(false);
        scn.SkipToPhase(Phase.MOVE);
        assertEquals(0, scn.GetDSLostPileCount());
    }

    @Test
    public void OrderToEngageDoesNothingAtEndOfYourOwnBattlePhase() {
        var scn = GetSetUp(false);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("rebel"));
        scn.SkipToPhase(Phase.MOVE);
        assertEquals(0, scn.GetDSLostPileCount());
        assertEquals(0, scn.GetLSLostPileCount());
    }
}
