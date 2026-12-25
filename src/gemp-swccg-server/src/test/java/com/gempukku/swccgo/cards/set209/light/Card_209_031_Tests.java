package com.gempukku.swccgo.cards.set209.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Red 5 */
public class Card_209_031_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "209_31"); // Red 5
                    put("luke", "9_24"); // Luke Skywalker, Jedi Knight
                    put("biggs", "1_3"); // Biggs Darklighter
                    put("red1", "1_144"); // Red 1
                    put("hallway", "14_51"); // Naboo: Theed Palace Hallway
                }},
                new HashMap<>() {{
                    put("system", "1_282"); // Dantooine
                    put("tie", "1_304"); // TIE Fighter
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void Red5VStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Red 5", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(5, card.getHyperspeed(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.VIRTUAL_SET_9);
            add(Icon.STARSHIP);
            add(Icon.A_NEW_HOPE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.RED_SQUADRON);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.RED_5);
        }});
    }

    @Test
    public void Red5VHasExtraManeuverAndImmunityToAttritionOnlyWhileLukeIsPiloting() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("system"));
        scn.MoveCardsToLocation(scn.GetDSCard("system"), scn.GetLSCard("card"));
        scn.BoardAsPilot(scn.GetLSCard("card"), scn.GetLSCard("biggs"));
        assertEquals(4, scn.GetManeuver(scn.GetLSCard("card")));
        assertFalse(scn.IsImmuneToAttrition(scn.GetLSCard("card")));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("biggs"));
        scn.BoardAsPilot(scn.GetLSCard("card"), scn.GetLSCard("luke"));
        assertEquals(4 + 2, scn.GetManeuver(scn.GetLSCard("card")));
        assertTrue(scn.IsImmuneToAttrition(scn.GetLSCard("card")));
    }

    /** Luke pilots the given X-wing at Dantooine while an Objective keeps Light Side from draining and battling where it has a Jedi. */
    private void PilotWithObjective(VirtualTableScenario scn, PhysicalCardImpl starship) {
        scn.MoveLocationToTable(scn.GetDSCard("system"));
        scn.MoveLocationToTable(scn.GetLSCard("hallway"));
        scn.MoveCardsToLocation(scn.GetLSCard("hallway"), scn.GetDSCard("vader"));
        scn.SkipToLSTurn();
        var objective = (PhysicalCardImpl) scn.gameState().createPhysicalCard(scn.LS, VirtualTableScenario._cardLibrary, "13_46"); // We'll Handle This
        scn.gameState().addCardToZone(objective, Zone.HAND, scn.LS, true, false, false);
        scn.MoveCardsToLSSideOfTable(objective);
        objective.setObjectiveDeploymentComplete(true);
        scn.gameState().flipCard(scn.game(), objective, true);
        scn.MoveCardsToLocation(scn.GetDSCard("system"), starship);
        scn.BoardAsPilot(starship, scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.CONTROL);
    }

    @Test
    public void Red5VLetsOwnerForceDrainAndInitiateBattleHereRegardlessOfObjectiveRestrictions() {
        var scn = GetScenario();
        scn.StartGame();
        PilotWithObjective(scn, scn.GetLSCard("card"));
        assertTrue(scn.LSForceDrainAvailable(scn.GetDSCard("system")));
        scn.MoveCardsToLocation(scn.GetDSCard("system"), scn.GetDSCard("tie"));
        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(scn.LSCanInitiateBattle(scn.GetDSCard("system")));
    }

    @Test
    public void Red5VLeavesObjectiveRestrictionsForOtherStarships() {
        var scn = GetScenario();
        scn.StartGame();
        PilotWithObjective(scn, scn.GetLSCard("red1"));
        assertFalse(scn.LSForceDrainAvailable(scn.GetDSCard("system")));
        scn.MoveCardsToLocation(scn.GetDSCard("system"), scn.GetDSCard("tie"));
        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(scn.LSCanInitiateBattle(scn.GetDSCard("system")));
    }
}
