package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.CardSubtype;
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

/** Lost In Space */
public class Card_4_127_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("xwing", "1_146"); // X-wing
                    put("cruiser", "9_79"); // Mon Calamari Star Cruiser
                    put("leia", "1_17"); // Leia Organa
                    put("transport", "3_65"); // Medium Transport
                }},
                new HashMap<>() {{
                    put("space", "4_127"); // Lost In Space
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("destroyer2", "2_155"); // Victory-Class Star Destroyer
                    put("tie", "1_304"); // TIE Fighter
                    put("dspilot", "1_180"); // Imperial Pilot
                    put("tatooine", "1_289"); // Tatooine
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void LostInSpaceStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("space").getBlueprint();

        assertEquals("Lost In Space", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.IMMEDIATE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.DAGOBAH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Light forfeits (or loses) a character at the Tatooine system in Dark's battle phase. */
    private VirtualTableScenario GetLossScenario(String character) {
        var scn = GetScenario();
        var tatooine = scn.GetDSCard("tatooine");
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, scn.GetDSCard("destroyer"), scn.GetLSCard("cruiser"));
        scn.BoardAsPassenger(scn.GetLSCard("cruiser"), scn.GetLSCard(character));
        scn.BoardAsPilot(scn.GetDSCard("destroyer"), scn.GetDSCard("dspilot"));
        scn.MoveCardsToDSHand(scn.GetDSCard("space"));
        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(tatooine);
        scn.SkipToDamageSegment(false);
        scn.LSChooseCard(scn.GetLSCard(character));
        return scn;
    }

    /** Luke is stacked on Lost In Space at Tatooine; it is still the battle. */
    private VirtualTableScenario GetSpaceScenario() {
        var scn = GetLossScenario("luke");
        scn.DSPlayCard(scn.GetDSCard("space"));
        scn.DSChooseCard(scn.GetDSCard("tatooine"));
        scn.PassAllResponses();
        return scn;
    }

    /** Luke is stacked on Lost In Space, and the given ships are at Tatooine; Dark's move phase. */
    private VirtualTableScenario GetMoveScenario(boolean lightShip, boolean darkShip) {
        var scn = GetScenario();
        var tatooine = scn.GetDSCard("tatooine");
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.AttachCardsTo(tatooine, scn.GetDSCard("space"));
        scn.StackCardsOn(scn.GetDSCard("space"), scn.GetLSCard("luke"));
        // starfighters neither rescue nor capture
        scn.MoveCardsToLocation(tatooine, scn.GetLSCard("xwing"), scn.GetDSCard("tie"));
        if (lightShip)
            scn.MoveCardsToLocation(tatooine, scn.GetLSCard("cruiser"));
        if (darkShip)
            scn.MoveCardsToLocation(tatooine, scn.GetDSCard("destroyer"));
        scn.SkipToPhase(Phase.MOVE);
        return scn;
    }

    @Test
    public void LostInSpaceDeploysOnSystemWherePilotWasJustLostAndStacksPilot() {
        var scn = GetSpaceScenario();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("tatooine"), scn.GetDSCard("space")));
        assertTrue(scn.IsStackedOn(scn.GetDSCard("space"), scn.GetLSCard("luke")));
    }

    @Test
    public void LostInSpaceDoesNotDeployForCharacterWhoIsNoPilot() {
        var scn = GetLossScenario("leia");
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("leia"));
        assertFalse(scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(scn.GetDSCard("space")));
    }

    @Test
    public void LostInSpaceMayStackYourOwnPilot() {
        var scn = GetScenario();
        var tatooine = scn.GetDSCard("tatooine");
        var pilot = scn.GetDSCard("dspilot");
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, scn.GetDSCard("destroyer2"), scn.GetLSCard("cruiser"), scn.GetLSCard("xwing"));
        scn.BoardAsPilot(scn.GetDSCard("destroyer2"), pilot);
        scn.MoveCardsToDSHand(scn.GetDSCard("space"));
        scn.LSActivateForceCheat(2);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(tatooine);
        scn.SkipToDamageSegment(false);
        scn.DSChooseCard(pilot);
        scn.LSPass();
        scn.DSPlayCard(scn.GetDSCard("space"));
        scn.DSChooseCard(scn.GetDSCard("tatooine"));
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(scn.GetDSCard("space"), pilot));
    }

    @Test
    public void LostInSpacePilotMayBeRescuedByOwnersCapitalStarshipDuringAnyMovePhase() {
        for (boolean lightTurn : new boolean[]{false, true}) {
            for (String seat : new String[]{"Pilot", "Passenger"}) {
                var scn = GetMoveScenario(true, false);
                var space = scn.GetDSCard("space");
                var luke = scn.GetLSCard("luke");
                var cruiser = scn.GetLSCard("cruiser");
                assertFalse(scn.DSCardActionAvailable(space));
                if (lightTurn)
                    scn.SkipToLSTurn(Phase.MOVE);
                else
                    scn.DSPass();
                scn.LSUseCardAction(space, "Rescue");
                scn.LSChooseCard(cruiser);
                scn.LSChoose(seat);
                scn.PassAllResponses();
                assertEquals(seat.equals("Pilot"), scn.IsAboardAsPilot(cruiser, luke));
                assertEquals(seat.equals("Passenger"), scn.IsAboardAsPassenger(cruiser, luke));
                assertInZone(Zone.TOP_OF_LOST_PILE, space);
            }
        }
    }

    @Test
    public void LostInSpaceIsNoUseForStarfighters() {
        var scn = GetMoveScenario(false, false);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("space")));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetDSCard("space")));
        assertTrue(scn.IsStackedOn(scn.GetDSCard("space"), scn.GetLSCard("luke")));
    }

    @Test
    public void LostInSpacePilotMayBeCapturedByYourCapitalStarship() {
        for (boolean lightTurn : new boolean[]{false, true}) {
            var scn = GetMoveScenario(false, true);
            var space = scn.GetDSCard("space");
            var luke = scn.GetLSCard("luke");
            if (lightTurn) {
                scn.SkipToLSTurn(Phase.MOVE);
                assertFalse(scn.LSCardActionAvailable(space));
                scn.LSPass();
            }
            scn.DSUseCardAction(space, "Capture");
            scn.PassAllResponses();
            // nobody at Tatooine may escort Luke
            assertInZone(Zone.USED_PILE, luke);
            assertInZone(Zone.TOP_OF_LOST_PILE, space);
        }
    }

    @Test
    public void LostInSpaceCapturedPilotMayBeSeizedByEscortAboard() {
        var scn = GetMoveScenario(false, true);
        var space = scn.GetDSCard("space");
        var trooper = scn.GetDSCard("trooper");
        scn.BoardAsPassenger(scn.GetDSCard("destroyer"), trooper);
        scn.DSUseCardAction(space, "Capture");
        scn.PassAllResponses();
        scn.DSChoose("Seize");
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("luke").isCaptive());
        assertTrue(scn.IsAttachedTo(trooper, scn.GetLSCard("luke")));
        assertInZone(Zone.TOP_OF_LOST_PILE, space);
    }

    @Test
    public void LostInSpacePilotMayBeTargetedByWeaponsExceptDuringBattle() {
        var scn = GetLossScenario("luke");
        scn.DSPlayCard(scn.GetDSCard("space"));
        scn.DSChooseCard(scn.GetDSCard("tatooine"));
        for (int i = 0; i < 10 && !scn.IsStackedOn(scn.GetDSCard("space"), scn.GetLSCard("luke")); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        var luke = scn.GetLSCard("luke");
        var q = scn.game().getModifiersQuerying();
        assertTrue(scn.IsActiveBattle());
        assertFalse(q.canBeTargetedByWeaponsAsIfPresent(scn.gameState(), luke));
        assertFalse(q.canBeTargetedByWeaponsAsStarfighter(scn.gameState(), luke));
        scn.SkipToPhase(Phase.MOVE);
        assertTrue(q.canBeTargetedByWeaponsAsIfPresent(scn.gameState(), luke));
        assertTrue(q.canBeTargetedByWeaponsAsStarfighter(scn.gameState(), luke));
        assertEquals(0, q.getDefenseValue(scn.gameState(), luke), scn.epsilon);
    }
}
