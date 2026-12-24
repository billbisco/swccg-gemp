package com.gempukku.swccgo.cards.set1117.dark;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import java.util.ArrayList;
import java.util.HashMap;
import org.junit.Test;

public class Card_1117_014_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("falcon", "1_143");
                    put("luke", "1_19");
                    put("coruscant", "7_116");
                    put("corDock", "12_74");
                }},
                new HashMap<>() {{
                    put("fighter", "1117_14");
                    put("blackLeader", "1117_12");
                    put("galen", "1117_13");
                    put("pilot", "1_180");
                    put("vader", "1_168");
                    put("trace", "1117_18");
                    put("tatooine", "1_289");
                    put("moseisley", "1_295");
                    put("yavin", "1_296");
                    put("jungle", "1_298");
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

    private static final String HYPERSPEED_AND_LAND = "Use hyperspeed and land";

    @Test
    public void GalensFighterStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("fighter").getBlueprint();
        assertEquals("Galen's Fighter", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertNull(card.getArmor());
        assertEquals(5, card.getHyperspeed(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals(2, card.getPilotCapacity());
        assertEquals(2, card.getPassengerCapacity());
        assertEquals("", card.getLore());
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_17, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.TRANSPORT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.STARSHIP);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private int BattleDestiniesWithVaderPilotingAndBlackLeader(boolean piloting) {
        var scn = GetScenario();
        var system = scn.GetDSCard("tatooine");
        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, scn.GetDSCard("fighter"), scn.GetLSCard("falcon"));
        scn.BoardAsPilot(scn.GetDSCard("fighter"), scn.GetDSCard("vader"));
        if (piloting) scn.BoardAsPilot(scn.GetDSCard("fighter"), scn.GetDSCard("blackLeader"));
        else scn.BoardAsPassenger(scn.GetDSCard("fighter"), scn.GetDSCard("blackLeader"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("luke"));
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(system);
        scn.PassBattleStartResponses();
        return scn.GetDSBattleDestinyCount();
    }

    @Test
    public void GalensFighterAddsOneBattleDestinyIfBlackLeaderPiloting() {
        assertEquals(2, BattleDestiniesWithVaderPilotingAndBlackLeader(true));
    }

    @Test
    public void GalensFighterDoesNotAddBattleDestinyIfBlackLeaderOnlyAPassenger() {
        assertEquals(1, BattleDestiniesWithVaderPilotingAndBlackLeader(false));
    }

    private float ImmunityOfFighter(VirtualTableScenario scn) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("fighter"));
    }

    @Test
    public void GalensFighterIsImmuneToAttritionLessThanSevenOnlyIfGalenOnTableEvenWhileLanded() {
        //test1: no Galen on table
        //test2: Galen elsewhere on table, piloted in space
        //test3: landed and unpiloted
        var scn = GetScenario();
        var fighter = scn.GetDSCard("fighter");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), fighter);
        scn.BoardAsPilot(fighter, scn.GetDSCard("pilot"));
        assertEquals(0, ImmunityOfFighter(scn), scn.epsilon); //test1
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("galen"));
        assertEquals(7, ImmunityOfFighter(scn), scn.epsilon); //test2
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("pilot"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), fighter);
        assertEquals(7, ImmunityOfFighter(scn), scn.epsilon); //test3
    }

    /** Fighter takes off from Mos Eisley to Tatooine with the given Force left once it has taken off. */
    private VirtualTableScenario TakingOff(int forceLeft, boolean movesForFree) {
        var scn = GetScenario();
        var fighter = scn.GetDSCard("fighter");
        scn.StartGame();
        for (String location : new String[]{"tatooine", "moseisley", "yavin", "jungle"}) scn.MoveLocationToTable(scn.GetDSCard(location));
        scn.MoveLocationToTable(scn.GetLSCard("coruscant"));
        scn.MoveLocationToTable(scn.GetLSCard("corDock"));
        scn.MoveCardsToLocation(scn.GetDSCard("moseisley"), fighter);
        scn.BoardAsPilot(fighter, scn.GetDSCard("pilot"));
        if (movesForFree) scn.MoveCardsToDSSideOfTable(scn.GetDSCard("trace"));
        scn.SkipToDSTurn(Phase.BATTLE);
        int force = forceLeft + (movesForFree ? 0 : 1);
        scn.EnsureDSForcePile(force);
        scn.DrainDSForcePileTo(force);
        scn.SkipToPhase(Phase.MOVE);
        scn.DSUseCardAction(fighter, "Take off");
        scn.DSChooseCard(scn.GetDSCard("tatooine"));
        return scn;
    }

    private VirtualTableScenario JustTookOff(int forceLeft, boolean movesForFree) {
        var scn = TakingOff(forceLeft, movesForFree);
        var fighter = scn.GetDSCard("fighter");
        PassResponsesUntil(scn, "Took ");
        assertAtLocation(scn.GetDSCard("tatooine"), fighter);
        assertEquals(forceLeft, scn.GetDSForcePileCount());
        return scn;
    }

    @Test
    public void GalensFighterThatJustTookOffMayUseItsHyperspeedAndLand() {
        //test1: exterior site related to a system within hyperspeed range may be chosen
        //test2: site related to the system it is at, or to a system out of range, may not
        //test3: it ends at the chosen site having used 1 Force for each move
        var scn = JustTookOff(2, false);
        var fighter = scn.GetDSCard("fighter");
        assertTrue(scn.DSCardActionAvailable(fighter, HYPERSPEED_AND_LAND));
        scn.DSUseCardAction(fighter, HYPERSPEED_AND_LAND);
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSCard("jungle"))); //test1
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("moseisley"))); //test2
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetLSCard("corDock"))); //test2
        scn.DSChooseCard(scn.GetDSCard("jungle"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("jungle"), fighter); //test3
        assertEquals(0, scn.GetDSForcePileCount()); //test3
    }

    @Test
    public void GalensFighterMayDeclineToUseHyperspeedAndLand() {
        var scn = JustTookOff(2, false);
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("fighter"), HYPERSPEED_AND_LAND));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("fighter"));
        assertEquals(2, scn.GetDSForcePileCount());
    }

    @Test
    public void GalensFighterMayNotUseHyperspeedAndLandWithForceForOnlyOneOfTheMoves() {
        var scn = TakingOff(1, false);
        assertFalse(OfferedDuringResponses(scn, HYPERSPEED_AND_LAND));
        assertAtLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("fighter"));
        assertEquals(1, scn.GetDSForcePileCount());
    }

    @Test
    public void GalensFighterMayUseHyperspeedAndLandWithoutForceWhileItMovesForFree() {
        var scn = JustTookOff(0, true);
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("fighter"), HYPERSPEED_AND_LAND));
        scn.DSUseCardAction(scn.GetDSCard("fighter"), HYPERSPEED_AND_LAND);
        scn.DSChooseCard(scn.GetDSCard("jungle"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("jungle"), scn.GetDSCard("fighter"));
    }

    /** Passes every optional response, returning whether the action was offered at any of them. */
    private boolean OfferedDuringResponses(VirtualTableScenario scn, String action) {
        boolean offered = false;
        while (scn.GetCurrentDecision().getText().contains("Optional responses")) {
            offered |= scn.DSAnyDecisionsAvailable() && scn.DSActionAvailable(action);
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return offered;
    }

    /** Passes optional responses up to the one for the named result. */
    private void PassResponsesUntil(VirtualTableScenario scn, String result) {
        while (!scn.GetCurrentDecision().getText().contains(result)) {
            assertTrue(scn.GetCurrentDecision().getText().contains("Optional responses"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
    }
}
