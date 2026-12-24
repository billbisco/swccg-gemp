package com.gempukku.swccgo.cards.set9.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Combat Response */
public class Card_9_121_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("card", "9_121"); // Combat Response
                    put("black2", "1_299"); // Black 2
                    put("pilot2", "1_173"); // DS-61-2
                    put("pilot3", "1_174"); // DS-61-3
                    put("tatooine", "1_289"); // Tatooine
                    put("tie", "1_304"); // TIE Fighter
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void CombatResponseStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Combat Response", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.DEATH_STAR_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void CombatResponseDeploysMatchingPilotFromReserveDeckSimultaneouslyWithStarfighterFromHand() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToDSHand(scn.GetDSCard("black2"));
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetDSCard("pilot2"), scn.GetDSCard("pilot3"));
        scn.DSUseCardAction(scn.GetDSCard("card"));
        scn.PassAllResponses();
        if (scn.DSDecisionAvailable("from hand")) scn.DSChooseCard(scn.GetDSCard("black2"));
        scn.PassAllResponses();
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("pilot3")));
        scn.DSChooseCard(scn.GetDSCard("pilot2"));
        scn.PassAllResponses();
        if (scn.DSAnyDecisionsAvailable() && scn.DSHasCardChoiceAvailable(scn.GetDSCard("tatooine"))) scn.DSChooseCard(scn.GetDSCard("tatooine"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("black2"));
        assertTrue(scn.IsAboardAsPilot(scn.GetDSCard("black2"), scn.GetDSCard("pilot2")));
    }
    @Test
    public void CombatResponseDeploysMatchingStarfighterFromReserveDeckSimultaneouslyWithPilotFromHand() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToDSHand(scn.GetDSCard("pilot2"));
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetDSCard("black2"));
        scn.DSUseCardAction(scn.GetDSCard("card"));
        scn.PassAllResponses();
        if (scn.DSDecisionAvailable("from hand")) scn.DSChooseCard(scn.GetDSCard("pilot2"));
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("black2"));
        scn.PassAllResponses();
        if (scn.DSAnyDecisionsAvailable() && scn.DSHasCardChoiceAvailable(scn.GetDSCard("tatooine"))) scn.DSChooseCard(scn.GetDSCard("tatooine"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("black2"));
        assertTrue(scn.IsAboardAsPilot(scn.GetDSCard("black2"), scn.GetDSCard("pilot2")));
        assertTrue(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), scn.GetDSCard("card"), "Alter"));
    }
    @Test
    public void CombatResponseMayNotRevealStarfighterWithPermanentPilotOrOutsideDeployPhase() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("tie"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToHand(scn.GetDSCard("tie"));
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }
}
