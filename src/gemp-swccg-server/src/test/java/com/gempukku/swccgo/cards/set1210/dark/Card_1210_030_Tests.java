package com.gempukku.swccgo.cards.set1210.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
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

public class Card_1210_030_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("signal", "6_77");
                    put("podracer", "11_47");
                }},
                new HashMap<>() {{
                    put("disturbance", "1210_30");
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
    public void ADisturbanceInTheForceStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("disturbance").getBlueprint();

        assertEquals("A Disturbance In The Force", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.LEGACY_BLOCK_1);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_1, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void ADisturbanceInTheForceDeploysOnTable() {
        var scn = new VirtualTableScenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("disturbance", "1210_30");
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
        var disturbance = scn.GetDSCard("disturbance");

        scn.StartGame();
        scn.MoveCardsToDSHand(disturbance);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureDSForcePile(3);

        assertTrue(scn.DSCardPlayAvailable(disturbance));
        scn.DSPlayCard(disturbance);
        scn.PassAllResponses();

        assertInZone(Zone.SIDE_OF_TABLE, disturbance);
    }

    /** Light Side fails a search of its Reserve Deck with its search Interrupt and Dark Side verifies that Reserve Deck. */
    private VirtualTableScenario DSVerifiedLSReserveDeck() {
        var scn = GetScenario();
        var signal = scn.GetLSCard("signal");
        scn.StartGame();
        // Light Side declines to use its search Interrupt as a Starting Interrupt
        scn.LSExpectDecision("Choose starting interrupt");
        scn.LSPass();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("disturbance"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(1), scn.GetDSFiller(2));
        scn.MoveCardsToLSHand(signal);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        assertTrue(scn.LSCardPlayAvailable(signal));
        scn.LSPlayCard(signal);
        scn.PassAllResponses();
        assertTrue(scn.LSDecisionAvailable("Verify Reserve Deck"));
        scn.LSPass();
        assertTrue(scn.DSDecisionAvailable("Verify Reserve Deck"));
        scn.DSPass();
        scn.LSPass();
        assertTrue(scn.DSDecisionAvailable("Just verified"));
        return scn;
    }

    @Test
    public void ADisturbanceInTheForceRetrievesOneForceAfterVerifyingOpponentsReserveDeck() {
        var scn = DSVerifiedLSReserveDeck();
        var disturbance = scn.GetDSCard("disturbance");
        var lost = scn.GetTopOfDSLostPile();
        assertTrue(scn.DSCardActionAvailable(disturbance, "Retrieve 1 Force"));
        scn.DSUseCardAction(disturbance, "Retrieve 1 Force");
        scn.PassResponses("FORCE_RETRIEVAL_INITIATED");
        scn.PassResponses("FORCE_RETRIEVAL_ABOUT_TO_RETRIEVE");
        scn.PassResponses("RETRIEVED_FORCE");
        scn.PassResponses("FORCE_RETRIEVAL_COMPLETED");

        assertEquals(1, scn.GetDSLostPileCount());
        assertTrue(scn.GetDSUsedPile().contains(lost));
        //test1: "or": after the retrieval the other choice is not offered in the same window
        scn.LSPass();
        assertTrue(scn.DSDecisionAvailable("VERIFY_CARD_PILE"));
        assertFalse(scn.DSCardActionAvailable(disturbance));
    }

    @Test
    public void ADisturbanceInTheForcePlacesAPodracerGameTextCardOutOfPlayFromOpponentsReserveDeck() {
        var scn = DSVerifiedLSReserveDeck();
        var disturbance = scn.GetDSCard("disturbance");
        var podracer = scn.GetLSCard("podracer");
        scn.MoveCardsToTopOfLSReserveDeck(podracer);
        assertTrue(scn.DSCardActionAvailable(disturbance, "Place podracer card out of play"));
        scn.DSUseCardAction(disturbance, "Place podracer card out of play");
        assertTrue(scn.DSHasCardChoiceAvailable(podracer));
        scn.DSChooseCard(podracer);
        scn.PassAllResponses();
        assertEquals(Zone.OUT_OF_PLAY, podracer.getZone());
        assertEquals(2, scn.GetDSLostPileCount());
    }
}
