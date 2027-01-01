package com.gempukku.swccgo.cards.set11.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** I Will Find Them Quickly, Master */
public class Card_11_071_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("amidala", "14_25"); // Queen Amidala
                    put("quigon", "11_10"); // Qui-Gon Jinn
                }},
                new HashMap<>() {{
                    put("card", "11_71"); // I Will Find Them Quickly, Master
                    put("maul", "11_54"); // Darth Maul
                    put("trace", "11_80"); // If The Trace Was Correct
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void IWillFindThemQuicklyMasterStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("I Will Find Them Quickly, Master", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.TATOOINE);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void IWillFindThemQuicklyMasterDeploysOnTableForFree() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("card"));
        assertEquals(force, scn.GetDSForcePileCount());
        assertTrue(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), scn.GetDSCard("card"), "Alter"));
    }
    @Test
    public void IWillFindThemQuicklyMasterLetsOpponentDeployAmidalaFromReserveDeck() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetLSCard("amidala"));
        scn.LSUseCardAction(scn.GetDSCard("card"), "Deploy Amidala");
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("amidala"));
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetLSCard("amidala"));
    }

    /** Amidala, perhaps with Qui-Gon, is where Maul arrives. */
    private VirtualTableScenario GetMaulWithAmidala(boolean jedi) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("amidala"));
        if (jedi) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("quigon"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.GetLSCard("amidala").isCaptive());
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("maul"));
        scn.DSPass();
        scn.LSPass();
        for (int i = 0; i < 10 && scn.GetCurrentDecision().getText().contains("esponses"); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        return scn;
    }
    @Test
    public void IWillFindThemQuicklyMasterCapturesAmidalaWhenMaulPresentWithHerAndNoJediThere() {
        var scn = GetMaulWithAmidala(false);
        if (!scn.GetLSCard("amidala").isCaptive()) scn.DSChooseOption("Seize");
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("amidala").isCaptive());
    }
    @Test
    public void IWillFindThemQuicklyMasterDoesNotCaptureAmidalaWhileOpponentHasJediThere() {
        var scn = GetMaulWithAmidala(true);
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.GetLSCard("amidala").isCaptive());
    }
    @Test
    public void IWillFindThemQuicklyMasterTakesIfTheTraceWasCorrectIntoHandOncePerGame() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetDSCard("trace"));
        scn.DSUseCardAction(scn.GetDSCard("card"), "Take card into hand");
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("trace"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("trace"));
        if (scn.LSAnyDecisionsAvailable()) scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }
}
