package com.gempukku.swccgo.cards.set218.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_218_008_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("alpha", "218_8");
                    put("stele", "200_85"); // Maarek Stele, The Emperor's Reach
                    put("ds613", "225_18"); // DS-61-3 (another pilot)
                    put("defender", "7_308"); // TIE Defender Mark I
                    put("elsewhere", "7_308"); // TIE Defender Mark I
                    put("tie", "1_304"); // TIE Fighter
                    put("fighters", "9_94"); // Fighters Coming In
                    put("dantooine", "1_282"); // Dantooine
                    put("tatooine", "1_289"); // Tatooine
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void Alpha1StatsAreCorrect() {
        /**
         * Title: Alpha 1
         * Side: Dark
         * Type: Starship
         * Subtype: STARFIGHTER
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 2
         * Power: 3
         * Maneuver: 4
         * Hyperspeed: 3
         * Forfeit: 4
         * Icons: Starship, Nav Computer, Virtual Set 18
         * Set: Virtual Set 18
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("alpha").getBlueprint();

        assertEquals("Alpha 1", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(3, card.getHyperspeed(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(ExpansionSet.SET_18, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.NAV_COMPUTER);
            add(Icon.VIRTUAL_SET_18);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.TIE_DEFENDER);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Piloted(String pilot) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("fighters"));
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard("alpha"), scn.GetDSCard("defender"), scn.GetDSCard("tie"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("elsewhere"));
        scn.BoardAsPilot(scn.GetDSCard("alpha"), scn.GetDSCard(pilot));
        scn.SkipToPhase(Phase.CONTROL);
        return scn;
    }

    @Test
    public void Alpha1HasRoomForOnePilot() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard("alpha"));
        scn.MoveCardsToDSHand(scn.GetDSCard("stele"), scn.GetDSCard("ds613"));
        DSReady(scn, 10);
        scn.DSDeployCard(scn.GetDSCard("ds613"));
        scn.DSChooseCard(scn.GetDSCard("alpha"));
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(scn.GetDSCard("alpha"), scn.GetDSCard("ds613")));
        assertEquals(0, scn.GetPassengerCapacity(scn.GetDSCard("alpha")));
        scn.LSPass();
        scn.DSDeployCard(scn.GetDSCard("stele"));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("alpha")));
        assertTrue(scn.IsMatchingPilot(scn.GetDSCard("alpha"), scn.GetDSCard("stele")));
    }

    @Test
    public void Alpha1ImmuneToAttritionLessThanFiveWhileStelePiloting() {
        //test1: < 5, and 2 more from Fighters Coming In; test2: another pilot: only the < 4 of Fighters Coming In
        assertEquals(5 + 2, Immunity("stele"), 0.001); //test1
        assertEquals(4, Immunity("ds613"), 0.001); //test2
    }

    private float Immunity(String pilot) {
        var scn = Piloted(pilot);
        return AttritionImmunity(scn, scn.GetDSCard("alpha"));
    }

    @Test
    public void Alpha1ProtectsGameTextOfFightersComingInWhileStelePiloting() {
        for (String pilot : List.of("stele", "ds613")) {
            var scn = Piloted(pilot);
            assertEquals(pilot.equals("stele"), scn.game().getModifiersQuerying().isProhibitedFromHavingGameTextCanceled(scn.gameState(), scn.GetDSCard("fighters")));
        }
    }

    @Test
    public void Alpha1PreventsReductionOfPowerOfYourTIEDefendersHereWhileStelePiloting() {
        //test1: Fighters Coming In makes a starship without a pilot character power -2; test2: not a TIE Defender here
        //test3: another TIE here is reduced; test4: a TIE Defender elsewhere is reduced
        var other = Piloted("ds613");
        assertEquals(1, other.GetPower(other.GetDSCard("defender"))); //test1
        var scn = Piloted("stele");
        assertEquals(3, scn.GetPower(scn.GetDSCard("defender"))); //test2
        assertEquals(other.GetPower(other.GetDSCard("tie")), scn.GetPower(scn.GetDSCard("tie"))); //test3
        assertEquals(1, scn.GetPower(scn.GetDSCard("elsewhere"))); //test4
    }

    private float AttritionImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    private void DSReady(VirtualTableScenario scn, int force) {
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
    }
}
