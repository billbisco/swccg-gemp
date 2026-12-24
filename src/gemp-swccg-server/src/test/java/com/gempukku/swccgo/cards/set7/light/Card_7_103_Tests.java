package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Star Destroyer! */
public class Card_7_103_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("starDestroyer", "7_103");
                    put("a", "1_28"); // Rebel Trooper
                    put("b", "1_28"); // Rebel Trooper
                    put("xwing", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("kessel", "1_288"); // Kessel
                    put("tatooine", "1_289"); // Tatooine
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("tie", "1_304"); // TIE Fighter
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
    public void StarDestroyerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("starDestroyer").getBlueprint();
        
        assertEquals("Star Destroyer!", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(7, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Dark Side deploys the starship to Kessel while Light Side holds the Interrupt and has two cards in Used Pile. */
    private void DarkSideDeploys(VirtualTableScenario scn, PhysicalCardImpl starship) {
        var starDestroyer = scn.GetLSCard("starDestroyer");
        var a = scn.GetLSCard("a");
        var b = scn.GetLSCard("b");
        var kessel = scn.GetDSCard("kessel");
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToDSHand(starship);
        scn.MoveCardsToLSHand(starDestroyer);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(9);
        scn.MoveCardsToTopOfLSUsedPile(a, b);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(starship);
        scn.DSChooseCard(kessel);
    }

    @Test
    public void StarDestroyerMayPlaceUsedPileOnTopOfReserveDeckAfterOpponentDeploysAStarDestroyer() {
        var scn = GetScenario();
        //test1: with the Interrupt in it
        var starDestroyer = scn.GetLSCard("starDestroyer");
        var destroyer = scn.GetDSCard("destroyer");
        scn.StartGame();
        DarkSideDeploys(scn, destroyer);
        while (!scn.LSDecisionAvailable("Optional responses") || !scn.LSCardPlayAvailable(starDestroyer)) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        int reserve = scn.GetLSReserveDeckCount();
        int used = scn.GetLSUsedPileCount();
        scn.LSPlayCard(starDestroyer);
        scn.PassAllResponses();
        scn.LSChooseYes();
        scn.PassAllResponses();
        assertEquals(0, scn.GetLSUsedPileCount());
        assertEquals(reserve + used + 1, scn.GetLSReserveDeckCount()); //test1
    }

    @Test
    public void StarDestroyerMayLeaveUsedPile() {
        var scn = GetScenario();
        var starDestroyer = scn.GetLSCard("starDestroyer");
        var a = scn.GetLSCard("a");
        var b = scn.GetLSCard("b");
        var destroyer = scn.GetDSCard("destroyer");
        scn.StartGame();
        DarkSideDeploys(scn, destroyer);
        while (!scn.LSDecisionAvailable("Optional responses") || !scn.LSCardPlayAvailable(starDestroyer)) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.LSPlayCard(starDestroyer);
        scn.PassAllResponses();
        scn.LSChooseNo();
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, a, b, starDestroyer);
    }

    @Test
    public void StarDestroyerMayNotBePlayedWhenAnotherStarshipDeploys() {
        var scn = GetScenario();
        var starDestroyer = scn.GetLSCard("starDestroyer");
        var tie = scn.GetDSCard("tie");
        scn.StartGame();
        DarkSideDeploys(scn, tie);
        while (!(scn.AwaitingLSDeployPhaseActions())) {
            assertFalse(scn.LSDecisionAvailable("Optional responses") && scn.LSCardPlayAvailable(starDestroyer));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertInHand(starDestroyer);
    }

    @Test
    public void StarDestroyerMayBePlayedWhenOpponentMovesAStarDestroyer() {
        var scn = GetScenario();
        var starDestroyer = scn.GetLSCard("starDestroyer");
        var kessel = scn.GetDSCard("kessel");
        var tatooine = scn.GetDSCard("tatooine");
        var destroyer = scn.GetDSCard("destroyer");
        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(kessel, destroyer);
        scn.MoveCardsToLSHand(starDestroyer);
        scn.SkipToPhase(Phase.MOVE);
        scn.DSUseCardAction(destroyer, "hyperspeed");
        scn.DSChooseCard(tatooine);
        while (!scn.LSDecisionAvailable("Optional responses") || !scn.LSCardPlayAvailable(starDestroyer)) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.LSPlayCard(starDestroyer);
        scn.PassAllResponses();
        scn.LSExpectDecision("Do you want to place Used Pile on top of Reserve Deck?");
    }
}
