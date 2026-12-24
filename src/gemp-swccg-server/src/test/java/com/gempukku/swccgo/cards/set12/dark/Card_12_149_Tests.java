package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_12_149_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper1", "1_28");
                    put("trooper2", "1_28");
                    put("luke", "1_19");
                    put("sense", "1_109");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("kill", "12_149");
                    put("vader", "1_168");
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
    public void KillThemImmediatelyStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("kill").getBlueprint();

        assertEquals("Kill Them Immediately", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private void Play(VirtualTableScenario scn, PhysicalCardImpl... hand) {
        var kill = scn.GetDSCard("kill");
        scn.StartGame();
        scn.MoveCardsToDSHand(kill);
        scn.MoveCardsToLSHand(hand);
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(kill);
        scn.PassAllResponses();
        assertEquals(force - 5, scn.GetDSForcePileCount());
        scn.DSDismissRevealedCards();
        scn.PassAllResponses();
    }

    @Test
    public void KillThemImmediatelyUsedPlacesRevealedCardInOpponentsUsedPile() {
        var scn = GetScenario();
        var trooper1 = scn.GetLSCard("trooper1");
        var trooper2 = scn.GetLSCard("trooper2");
        var luke = scn.GetLSCard("luke");
        var kill = scn.GetDSCard("kill");

        Play(scn, trooper1, trooper2, luke);
        scn.DSChooseOption("Used");
        scn.PassAllResponses();
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, luke);
        assertInHand(trooper1, trooper2);
        assertTrue(scn.GetDSUsedPile().contains(kill));
    }

    @Test
    public void KillThemImmediatelyLostLosesAllDuplicates() {
        var scn = GetScenario();
        var trooper1 = scn.GetLSCard("trooper1");
        var trooper2 = scn.GetLSCard("trooper2");
        var luke = scn.GetLSCard("luke");
        var kill = scn.GetDSCard("kill");

        Play(scn, trooper1, trooper2, luke);
        scn.DSChooseOption("Lost");
        scn.PassAllResponses();
        scn.LSChooseCard(trooper1);
        scn.PassAllResponses();
        assertTrue(scn.GetLSLostPile().contains(trooper1));
        assertTrue(scn.GetLSLostPile().contains(trooper2));
        assertInHand(luke);
        assertInZone(Zone.TOP_OF_LOST_PILE, kill);
    }

    @Test
    public void KillThemImmediatelyIsPlacedInUsedPileWhenOpponentHasNoDuplicates() {
        var scn = GetScenario();
        var trooper1 = scn.GetLSCard("trooper1");
        var luke = scn.GetLSCard("luke");
        var kill = scn.GetDSCard("kill");

        Play(scn, trooper1, luke);
        assertTrue(scn.GetDSUsedPile().contains(kill));
        assertInHand(trooper1, luke);
        assertTrue(scn.AwaitingLSControlPhaseActions());
    }

    @Test
    public void KillThemImmediatelyIsImmuneToSense() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var sense = scn.GetLSCard("sense");
        var han = scn.GetLSCard("han");
        var kill = scn.GetDSCard("kill");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), han);
        scn.MoveCardsToDSHand(kill);
        scn.MoveCardsToLSHand(sense, luke);
        scn.LSActivateForceCheat(3);
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(kill);
        scn.PassForceUseResponses();
        scn.LSExpectDecision("optional response");
        assertFalse(scn.LSCardPlayAvailable(sense));
    }
}
