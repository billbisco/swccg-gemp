package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_3_002_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("cal", "3_2");
                    put("speeder", "3_69");
                    put("snowtrench", "3_63");
                }},
                new HashMap<>() {{
                    put("perimeter", "3_144");
                    put("ridge", "3_149");
                    put("plains", "3_148");
                    put("atst", "8_171");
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
    public void CalAlderStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("cal").getBlueprint();

        assertEquals("Cal Alder", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{ add(Persona.CAL); }});
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.HOTH);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCOUT);
        }});
    }

    private void MoveSpeeder(VirtualTableScenario scn, PhysicalCardImpl from, PhysicalCardImpl to, int expectedForce) {
        var speeder = scn.GetLSCard("speeder");
        scn.SkipToLSTurn(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSMoveCard(speeder, to);
        scn.PassAllResponses();
        assertAtLocation(to, speeder);
        assertEquals(force - expectedForce, scn.GetLSForcePileCount());
    }

    private void PutHothSitesOnTable(VirtualTableScenario scn) {
        var perimeter = scn.GetDSCard("perimeter");
        var ridge = scn.GetDSCard("ridge");
        var plains = scn.GetDSCard("plains");
        scn.StartGame();
        scn.MoveLocationToTable(perimeter);
        scn.MoveLocationToTable(ridge);
        scn.MoveLocationToTable(plains);
        scn.LSActivateForceCheat(3);
    }

    @Test
    public void CalAlderPowerIsPlusOneAtDefensivePerimeter() {
        var scn = GetScenario();
        var cal = scn.GetLSCard("cal");
        var perimeter = scn.GetDSCard("perimeter");

        scn.StartGame();
        scn.MoveLocationToTable(perimeter);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), cal);
        assertEquals(2, scn.GetPower(cal));
        scn.MoveCardsToLocation(perimeter, cal);
        assertEquals(3, scn.GetPower(cal));
    }

    @Test
    public void CalAlderYourVehicleMovesForFreeTowardHisSite() {
        var scn = GetScenario();
        var cal = scn.GetLSCard("cal");
        var speeder = scn.GetLSCard("speeder");
        var perimeter = scn.GetDSCard("perimeter");
        var ridge = scn.GetDSCard("ridge");

        PutHothSitesOnTable(scn);
        scn.MoveCardsToLocation(perimeter, cal);
        scn.MoveCardsToLocation(ridge, speeder);
        MoveSpeeder(scn, ridge, perimeter, 0);
    }

    @Test
    public void CalAlderYourVehicleMovesForFreePastHisSite() {
        var scn = GetScenario();
        var perimeter = scn.GetDSCard("perimeter");
        var ridge = scn.GetDSCard("ridge");
        var plains = scn.GetDSCard("plains");

        PutHothSitesOnTable(scn);
        var order = new ArrayList<>(java.util.List.of(perimeter, ridge, plains));
        order.sort(java.util.Comparator.comparingInt(x -> x.getLocationZoneIndex()));
        scn.MoveCardsToLocation(order.get(1), scn.GetLSCard("cal"));
        scn.MoveCardsToLocation(order.get(0), scn.GetLSCard("speeder"));
        MoveSpeeder(scn, order.get(0), order.get(2), 0);
    }

    @Test
    public void CalAlderYourVehicleDoesNotMoveForFreeAwayFromHisSite() {
        var scn = GetScenario();
        var cal = scn.GetLSCard("cal");
        var speeder = scn.GetLSCard("speeder");
        var perimeter = scn.GetDSCard("perimeter");
        var ridge = scn.GetDSCard("ridge");
        var plains = scn.GetDSCard("plains");

        PutHothSitesOnTable(scn);
        scn.MoveCardsToLocation(perimeter, cal);
        scn.MoveCardsToLocation(ridge, speeder);
        MoveSpeeder(scn, ridge, plains, 1);
    }
}
