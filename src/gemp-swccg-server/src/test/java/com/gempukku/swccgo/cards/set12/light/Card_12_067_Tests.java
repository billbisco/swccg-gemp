package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_12_067_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("reveal", "12_67");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("motti", "1_164");
                    put("sense", "1_267");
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
    public void RevealOurselvesToTheJediStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("reveal").getBlueprint();

        assertEquals("Reveal Ourselves To The Jedi", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.INTERRUPT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Dark Side holds the cards; Light Side plays the Interrupt for 5 Force and looks at them. */
    private void RevealHand(VirtualTableScenario scn, PhysicalCardImpl... hand) {
        var reveal = scn.GetLSCard("reveal");
        scn.MoveCardsToLSHand(reveal);
        scn.MoveCardsToDSHand(hand);
        scn.EnsureLSForcePile(6);
        scn.SkipToLSTurn(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(reveal);
        scn.PassAllResponses();
        assertEquals(force - 5, scn.GetLSForcePileCount());
    }

    @Test
    public void RevealOurselvesToTheJediIsPlacedInUsedPileIfOpponentHasNoDuplicates() {
        var scn = GetScenario();
        var reveal = scn.GetLSCard("reveal");
        var vader = scn.GetDSCard("vader");
        var motti = scn.GetDSCard("motti");

        scn.StartGame();
        RevealHand(scn, vader, motti);
        scn.LSDismissRevealedCards();
        scn.DSDismissRevealedCards();
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, reveal);
        assertInHand(vader, motti);
    }

    @Test
    public void RevealOurselvesToTheJediUsedPlacesRevealedCardInOpponentsUsedPile() {
        var scn = GetScenario();
        var reveal = scn.GetLSCard("reveal");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        RevealHand(scn, vader, scn.GetDSFiller(1), scn.GetDSFiller(2));
        scn.LSDismissRevealedCards();
        scn.DSDismissRevealedCards();
        scn.LSChoose("USED");
        scn.LSChooseCard(vader);
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, reveal, vader);
        assertInHand(scn.GetDSFiller(1), scn.GetDSFiller(2));
    }

    @Test
    public void RevealOurselvesToTheJediLostMakesAllDuplicatesLost() {
        var scn = GetScenario();
        var reveal = scn.GetLSCard("reveal");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        RevealHand(scn, vader, scn.GetDSFiller(1), scn.GetDSFiller(2));
        scn.LSDismissRevealedCards();
        scn.DSDismissRevealedCards();
        scn.LSChoose("LOST");
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSFiller(1));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, reveal, scn.GetDSFiller(1), scn.GetDSFiller(2));
        assertInHand(vader);
    }

    @Test
    public void RevealOurselvesToTheJediRequiresFiveForce() {
        var scn = GetScenario();
        var reveal = scn.GetLSCard("reveal");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveCardsToLSHand(reveal);
        scn.MoveCardsToDSHand(vader);
        scn.EnsureLSForcePile(6);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardPlayAvailable(reveal));
        scn.DrainLSForcePileTo(4);
        scn.LSPass();
        scn.DSPass();
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardPlayAvailable(reveal));
    }

    @Test
    public void RevealOurselvesToTheJediIsImmuneToSense() {
        var scn = GetScenario();
        var reveal = scn.GetLSCard("reveal");
        var vader = scn.GetDSCard("vader");
        var sense = scn.GetDSCard("sense");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(reveal);
        scn.MoveCardsToDSHand(sense);
        scn.MoveCardsToLocation(dsLocation, vader);
        scn.EnsureLSForcePile(6);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(reveal);
        scn.PassForceUseResponses();
        scn.DSExpectDecision("Playing");
        assertFalse(scn.DSCardPlayAvailable(sense));
    }
}
