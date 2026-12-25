package com.gempukku.swccgo.cards.set4.dark;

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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** 3,720 To 1 */
public class Card_4_114_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("obi", "1_21"); // Obi-Wan Kenobi
                    put("leia", "1_17"); // Leia Organa
                    put("guard", "1_26"); // Rebel Guard
                }},
                new HashMap<>() {{
                    put("card", "4_114"); // 3,720 To 1
                    put("dst", "1_170"); // Death Star Trooper
                    put("greedo", "2_89"); // Greedo
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ThreeThousandSevenHundredTwentyToOneStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("3,720 To 1", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.DAGOBAH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }
    /** Inserts the card into the opponent's Reserve Deck, then clears the cards above it. */
    private void RevealInsert(VirtualTableScenario scn) {
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertEquals(Zone.RESERVE_DECK, scn.GetDSCard("card").getZone());
        while (scn.GetDSCard("card").getZone() != Zone.TOP_OF_RESERVE_DECK) scn.MoveCardsToBottomOfLSReserveDeck(scn.GetTopOfLSReserveDeck());
        scn.LSPass();
        scn.DSPass();
        scn.PassAllResponses();
    }

    @Test
    public void ThreeThousandSevenHundredTwentyToOneMakesOpponentLoseDifferenceCountingOnlyThreeLowestDestinies() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("dst"), scn.GetDSCard("greedo"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("obi"), scn.GetLSCard("leia"), scn.GetLSCard("guard"));
        RevealInsert(scn);
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("card"));
        assertTrue(scn.AwaitingLSForceLossPayment());
        assertTrue(scn.LSDecisionAvailable("Choose Force to lose"));
        int life = scn.GetLSLifeForceRemaining();
        scn.LSPayRemainingForceLossFromReserveDeck();
        assertEquals(life - 2, scn.GetLSLifeForceRemaining());
    }

    @Test
    public void ThreeThousandSevenHundredTwentyToOneMakesOwnerLoseDifferenceWhenOwnersTotalIsLower() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("guard"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("dst"));
        RevealInsert(scn);
        assertTrue(scn.AwaitingDSForceLossPayment());
        int life = scn.GetDSLifeForceRemaining();
        scn.DSPayRemainingForceLossFromReserveDeck();
        assertEquals(life - 1, scn.GetDSLifeForceRemaining());
    }

    @Test
    public void ThreeThousandSevenHundredTwentyToOneNobodyLosesForceWhenTotalsAreEqual() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("guard"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("dst"));
        RevealInsert(scn);
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("card"));
        assertFalse(scn.AwaitingLSForceLossPayment());
        assertFalse(scn.AwaitingDSForceLossPayment());
    }
}
