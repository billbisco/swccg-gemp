package com.gempukku.swccgo.cards.set1210.light;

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

public class Card_1210_119_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("tremor", "1210_119");
                }},
                new HashMap<>() {{
                    put("signal", "6_160");
                    put("podracer", "11_96");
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
    public void ATremorInTheForceStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("tremor").getBlueprint();

        assertEquals("A Tremor In The Force", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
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
    public void ATremorInTheForceDeploysOnTable() {
        var scn = GetScenario();
        var tremor = scn.GetLSCard("tremor");

        scn.StartGame();
        scn.MoveCardsToLSHand(tremor);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(3);

        assertTrue(scn.LSCardPlayAvailable(tremor));
        scn.LSPlayCard(tremor);
        scn.PassAllResponses();

        assertInZone(Zone.SIDE_OF_TABLE, tremor);
    }

    /** Dark Side fails a search of its Reserve Deck with Twi'lek Advisor and Light Side verifies that Reserve Deck. */
    private VirtualTableScenario LSVerifiedDSReserveDeck() {
        var scn = GetScenario();
        var signal = scn.GetDSCard("signal");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("tremor"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(1), scn.GetLSFiller(2));
        scn.MoveCardsToDSHand(signal);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        assertTrue(scn.DSCardPlayAvailable(signal));
        scn.DSPlayCard(signal);
        scn.PassAllResponses();
        assertTrue(scn.DSDecisionAvailable("Verify Reserve Deck"));
        scn.DSPass();
        assertTrue(scn.LSDecisionAvailable("Verify Reserve Deck"));
        scn.LSPass();
        scn.DSPass();
        assertTrue(scn.LSDecisionAvailable("Just verified"));
        return scn;
    }

    @Test
    public void ATremorInTheForceRetrievesOneForceAfterVerifyingOpponentsReserveDeck() {
        var scn = LSVerifiedDSReserveDeck();
        var tremor = scn.GetLSCard("tremor");
        var lost = scn.GetTopOfLSLostPile();
        assertTrue(scn.LSCardActionAvailable(tremor, "Retrieve 1 Force"));
        scn.LSUseCardAction(tremor, "Retrieve 1 Force");
        scn.PassResponses("FORCE_RETRIEVAL_INITIATED");
        scn.PassResponses("FORCE_RETRIEVAL_ABOUT_TO_RETRIEVE");
        scn.PassResponses("RETRIEVED_FORCE");
        scn.PassResponses("FORCE_RETRIEVAL_COMPLETED");

        assertEquals(1, scn.GetLSLostPileCount());
        assertTrue(scn.GetLSUsedPile().contains(lost));
        //test1: "or": after the retrieval the other choice is not offered in the same window
        scn.DSPass();
        assertTrue(scn.LSDecisionAvailable("VERIFY_CARD_PILE"));
        assertFalse(scn.LSCardActionAvailable(tremor));
    }

    @Test
    public void ATremorInTheForcePlacesAPodracerGameTextCardOutOfPlayFromOpponentsReserveDeck() {
        var scn = LSVerifiedDSReserveDeck();
        var tremor = scn.GetLSCard("tremor");
        var podracer = scn.GetDSCard("podracer");
        scn.MoveCardsToTopOfDSReserveDeck(podracer);
        assertTrue(scn.LSCardActionAvailable(tremor, "Place podracer card out of play"));
        scn.LSUseCardAction(tremor, "Place podracer card out of play");
        assertTrue(scn.LSHasCardChoiceAvailable(podracer));
        scn.LSChooseCard(podracer);
        scn.PassAllResponses();
        assertEquals(Zone.OUT_OF_PLAY, podracer.getZone());
        assertEquals(2, scn.GetLSLostPileCount());
    }
}
