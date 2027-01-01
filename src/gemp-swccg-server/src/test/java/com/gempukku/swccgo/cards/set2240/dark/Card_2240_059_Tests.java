package com.gempukku.swccgo.cards.set2240.dark;

import com.gempukku.swccgo.cards.LegacyVersionAsserts;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/** Original Rogue Shadow (Dec 2009 sheet, printed as Galen's Fighter), a version of 1240_59. */
public class Card_2240_059_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("falcon", "1_143");
                    put("luke", "1_19");
                    put("coruscant", "7_116");
                    put("corDock", "12_74");
                }},
                new HashMap<>() {{
                    put("fighter", "2240_59");
                    put("blackLeader", "2240_2");
                    put("galen", "1117_13");
                    put("pilot", "1_180");
                    put("vader", "1_168");
                    put("trace", "2240_40");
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
    public void RogueShadowStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("fighter").getBlueprint();
        assertEquals("Rogue Shadow", card.getTitle());
        assertEquals("Galen's Fighter", card.getDisplayTitle());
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
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.TRANSPORT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.LEGACY_BLOCK_4);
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
    public void RogueShadowAddsOneBattleDestinyIfBlackLeaderPiloting() {
        assertEquals(2, BattleDestiniesWithVaderPilotingAndBlackLeader(true));
    }

    @Test
    public void RogueShadowDoesNotAddBattleDestinyIfBlackLeaderOnlyAPassenger() {
        assertEquals(1, BattleDestiniesWithVaderPilotingAndBlackLeader(false));
    }

    private float ImmunityOfFighter(VirtualTableScenario scn) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("fighter"));
    }

    @Test
    public void RogueShadowIsImmuneToAttritionLessThanSevenOnlyIfGalenOnTableEvenWhileLanded() {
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
    public void RogueShadowThatJustTookOffMayUseItsHyperspeedAndLand() {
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
    public void RogueShadowMayDeclineToUseHyperspeedAndLand() {
        var scn = JustTookOff(2, false);
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("fighter"), HYPERSPEED_AND_LAND));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("fighter"));
        assertEquals(2, scn.GetDSForcePileCount());
    }

    @Test
    public void RogueShadowMayNotUseHyperspeedAndLandWithForceForOnlyOneOfTheMoves() {
        var scn = TakingOff(1, false);
        assertFalse(OfferedDuringResponses(scn, HYPERSPEED_AND_LAND));
        assertAtLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("fighter"));
        assertEquals(1, scn.GetDSForcePileCount());
    }

    @Test
    public void RogueShadowMayUseHyperspeedAndLandWithoutForceWhileItMovesForFree() {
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



    protected VirtualTableScenario GetVersionScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("shadow", "2240_59");
                    put("current", "1240_59");
                }},
                10, 10,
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
    public void RogueShadowIsTheSameCardWithTheOldText() {
        var scn = GetVersionScenario();
        LegacyVersionAsserts.assertVersionOf(scn.GetDSCard("current").getBlueprint(), scn.GetDSCard("shadow").getBlueprint(),
                "May add 2 pilots and 2 passengers. If Black Leader piloting, adds one battle destiny. If it just took off, may use its hyperspeed and land. Immune to attrition < 7 if Galen on table, even while landed.",
                "1240_59", "", LocalDate.of(2009, 12, 7), LocalDate.of(2013, 4, 27));
    }
}
