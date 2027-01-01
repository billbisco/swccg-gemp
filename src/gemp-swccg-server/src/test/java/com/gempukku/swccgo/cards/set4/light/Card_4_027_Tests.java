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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Never Tell Me The Odds */
public class Card_4_027_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "4_27"); // Never Tell Me The Odds
                    put("guard", "1_26"); // Rebel Guard
                    put("dodonna", "1_10"); // General Dodonna
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("motti", "1_164"); // Admiral Motti
                    put("storm", "1_194"); // Stormtrooper
                    put("dst", "1_170"); // Death Star Trooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void NeverTellMeTheOddsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Never Tell Me The Odds", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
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
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertEquals(Zone.RESERVE_DECK, scn.GetLSCard("card").getZone());
        while (scn.GetLSCard("card").getZone() != Zone.TOP_OF_RESERVE_DECK) scn.MoveCardsToBottomOfDSReserveDeck(scn.GetTopOfDSReserveDeck());
        scn.DSPass();
        scn.LSPass();
        scn.PassAllResponses();
    }

    @Test
    public void NeverTellMeTheOddsMakesOpponentLoseDifferenceCountingOnlyThreeLowestDestinies() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("guard"), scn.GetLSCard("dodonna"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vader"), scn.GetDSCard("motti"), scn.GetDSCard("storm"), scn.GetDSCard("dst"));
        RevealInsert(scn);
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("card"));
        assertTrue(scn.AwaitingDSForceLossPayment());
        assertTrue(scn.DSDecisionAvailable("Choose Force to lose"));
        int life = scn.GetDSLifeForceRemaining();
        scn.DSPayRemainingForceLossFromReserveDeck();
        assertEquals(life - 2, scn.GetDSLifeForceRemaining());
    }

    @Test
    public void NeverTellMeTheOddsMakesOwnerLoseDifferenceWhenOwnersTotalIsLower() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vader"), scn.GetDSCard("dst"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("guard"));
        RevealInsert(scn);
        assertTrue(scn.AwaitingLSForceLossPayment());
        int life = scn.GetLSLifeForceRemaining();
        scn.LSPayRemainingForceLossFromReserveDeck();
        assertEquals(life - 1, scn.GetLSLifeForceRemaining());
    }

    @Test
    public void NeverTellMeTheOddsNobodyLosesForceWhenTotalsAreEqual() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("dst"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("guard"));
        RevealInsert(scn);
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("card"));
        assertFalse(scn.AwaitingLSForceLossPayment());
        assertFalse(scn.AwaitingDSForceLossPayment());
    }
}
