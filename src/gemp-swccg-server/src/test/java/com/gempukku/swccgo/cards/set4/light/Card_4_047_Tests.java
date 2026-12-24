package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Closer?! */
public class Card_4_047_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("closer", "4_47"); // Closer?!
                    put("xwing", "1_146"); // X-wing
                    put("ywing", "1_147"); // Y-wing
                    put("wedge", "2_23"); // Wedge Antilles
                    put("tatooine", "1_127"); // Tatooine
                    put("alderaan", "1_121"); // Alderaan
                    put("field", "4_81"); // Asteroid Field
                }},
                new HashMap<>() {{
                    put("rogue", "4_130"); // Rogue Asteroid
                    put("closeCall", "4_138"); // Close Call
                    put("tie", "1_304"); // TIE Fighter
                    put("field2", "4_155"); // Asteroid Field
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void CloserStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("closer").getBlueprint();

        assertEquals("Closer?!", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(6, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.DAGOBAH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private void PlaceAt(VirtualTableScenario scn, PhysicalCardImpl location, String system) {
        scn.MoveLocationToTable(location, scn.gameState().getLocationPlacement(scn.game(), location, system, null).getFirst());
    }

    /** Tatooine and Alderaan, each with an asteroid sector; Closer?! in hand. */
    private VirtualTableScenario GetAsteroidScenario() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveLocationToTable(scn.GetLSCard("alderaan"));
        PlaceAt(scn, scn.GetLSCard("field"), "Tatooine");
        PlaceAt(scn, scn.GetDSCard("field2"), "Alderaan");
        scn.MoveCardsToLSHand(scn.GetLSCard("closer"));
        return scn;
    }

    private void SkipToYourMovePhase(VirtualTableScenario scn, int force) {
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(force);
        scn.DrainLSForcePileTo(force);
        scn.SkipToPhase(Phase.MOVE);
    }

    @Test
    public void CloserRelocatesStarshipFromPlanetSystemToRelatedAsteroidSectorForOneForce() {
        var scn = GetAsteroidScenario();
        var xwing = scn.GetLSCard("xwing");
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), xwing, scn.GetDSCard("tie"));
        SkipToYourMovePhase(scn, 2);

        scn.LSPlayCard(scn.GetLSCard("closer"), "Relocate starship");
        assertTrue(scn.LSHasCardChoiceAvailable(xwing));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetDSCard("tie")));
        scn.LSChooseCard(xwing);
        // only the asteroid sector that is related to Tatooine
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard("field")));
        assertEquals(1, scn.LSGetCardChoiceCount());
        scn.LSChooseCard(scn.GetLSCard("field"));
        scn.PassAllResponses();

        assertAtLocation(scn.GetLSCard("field"), xwing);
        assertEquals(1, scn.GetLSForcePileCount());
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("closer"));
    }

    @Test
    public void CloserRelocatesStarshipFromAsteroidSectorToRelatedPlanetSystem() {
        var scn = GetAsteroidScenario();
        var xwing = scn.GetLSCard("xwing");
        scn.MoveCardsToLocation(scn.GetDSCard("field2"), xwing);
        SkipToYourMovePhase(scn, 1);

        scn.LSPlayCard(scn.GetLSCard("closer"), "Relocate starship");
        scn.LSChooseCard(xwing);
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard("alderaan")));
        assertEquals(1, scn.LSGetCardChoiceCount());
        scn.LSChooseCard(scn.GetLSCard("alderaan"));
        scn.PassAllResponses();

        assertAtLocation(scn.GetLSCard("alderaan"), xwing);
        assertEquals(0, scn.GetLSForcePileCount());
    }

    @Test
    public void CloserIsFreeOnlyWithSmugglerAboard() {
        var scn = GetAsteroidScenario();
        var ywing = scn.GetLSCard("ywing");
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), ywing, scn.GetLSCard("xwing"));
        scn.BoardAsPassenger(ywing, scn.GetLSCard("wedge"));
        SkipToYourMovePhase(scn, 0);

        scn.LSPlayCard(scn.GetLSCard("closer"), "Relocate starship");
        // the X-wing would need 1 Force
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSCard("xwing")));
        scn.LSChooseCard(ywing);
        scn.LSChooseCard(scn.GetLSCard("field"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("field"), ywing);
    }

    @Test
    public void CloserMayNotRelocateWithoutForceOrSmuggler() {
        var scn = GetAsteroidScenario();
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("xwing"));
        SkipToYourMovePhase(scn, 0);

        assertTrue(scn.AwaitingLSMovePhaseActions());
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("closer")));
    }

    @Test
    public void CloserRelocatesOnlyDuringYourMovePhase() {
        var scn = GetAsteroidScenario();
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("xwing"));
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.MOVE);
        scn.DSPass();
        assertTrue(scn.AwaitingLSMovePhaseActions());
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("closer")));

        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("closer")));
    }

    @Test
    public void CloserCancelsRogueAsteroidOnTable() {
        var scn = GetAsteroidScenario();
        var rogue = scn.GetDSCard("rogue");
        scn.AttachCardsTo(scn.GetLSCard("field"), rogue);
        scn.SkipToLSTurn(Phase.CONTROL);

        scn.LSPlayCard(scn.GetLSCard("closer"), "Cancel");
        if (TK(119, scn.LSHasCardChoiceAvailable(rogue)))
            scn.LSChooseCard(rogue);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, rogue);
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("closer"));
    }

    @Test
    public void CloserCancelsRogueAsteroidBeingDeployed() {
        var scn = GetAsteroidScenario();
        var rogue = scn.GetDSCard("rogue");
        scn.MoveCardsToDSHand(rogue);
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(rogue);
        scn.DSChooseCard(scn.GetLSCard("field"));
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("closer"), "Cancel"));
        scn.LSPlayCard(scn.GetLSCard("closer"), "Cancel");
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, rogue);
    }

    @Test
    public void CloserCancelsCloseCall() {
        var scn = GetAsteroidScenario();
        var closeCall = scn.GetDSCard("closeCall");
        scn.MoveCardsToDSHand(closeCall);
        scn.EnsureDSForcePile(4);
        scn.LSActivateForceCheat(2);
        scn.LSUseForceCheat(1);
        scn.SkipToPhase(Phase.CONTROL);
        int reserve = scn.GetLSReserveDeckCount();
        scn.DSPlayCard(closeCall);
        scn.PassResponses("FORCE_LOSS_INITIATED");
        scn.PassForceDrainPendingResponses();
        scn.DSPayForceLossFromReserveDeck();
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("closer"), "Cancel"));
        scn.LSPlayCard(scn.GetLSCard("closer"), "Cancel");
        scn.PassAllResponses();

        assertInZone(Zone.LOST_PILE, closeCall);
        // no card was revealed and lost
        assertEquals(reserve, scn.GetLSReserveDeckCount());
        assertEquals(0, scn.GetLSLostPileCount());
    }

    private static boolean TK(int n, boolean b) { System.out.println("\nTK 4_47 " + n + " " + b); return b; }
}
