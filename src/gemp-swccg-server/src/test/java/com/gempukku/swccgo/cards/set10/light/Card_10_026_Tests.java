package com.gempukku.swccgo.cards.set10.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/** Watch Your Step / This Place Can Be A Little Rough */
public class Card_10_026_Tests {
    /** The Objective, and the cards that it deploys at the start of the game. */
    private static final StartingSetup OBJECTIVE = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("objective", "10_26"); // Watch Your Step
                put("cantina", "1_128"); // Tatooine: Cantina
                put("bay", "1_129"); // Tatooine: Docking Bay 94
                put("tatooine", "1_127"); // Tatooine
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            scn.LSExpectDecision("On which side");
            scn.LSChoose("Left");
        }
    };

    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("han", "1_11"); // Han Solo
                    put("chewie", "2_3"); // Chewbacca
                    put("wedge", "2_23"); // Wedge Antilles
                    put("leia", "1_17"); // Leia Organa
                    put("falcon", "1_143"); // Millennium Falcon
                    put("xwing", "1_146"); // X-wing
                    put("droid", "1_24"); // R2-X2 (Artoo-Extoo)
                    put("kessel", "1_126"); // Kessel
                    put("corellia", "2_61"); // Corellia
                    put("alderaan", "1_121"); // Alderaan
                    put("run1", "1_52"); // Kessel Run
                    put("alter", "1_71"); // Alter
                    put("eyes", "5_56"); // Keep Your Eyes Open
                    put("attack", "7_84"); // Balanced Attack
                    put("attack2", "7_84"); // Balanced Attack
                    put("obi", "1_21"); // Obi-Wan Kenobi
                }},
                new HashMap<>() {{
                    put("tie", "1_304"); // TIE Fighter
                    put("vader", "1_168"); // Darth Vader
                    put("alter", "1_234"); // Alter
                    put("effect", "8_117"); // Aratech Corporation
                    put("square", "7_278"); // Coruscant: Imperial Square
                }},
                20, 20,
                OBJECTIVE, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void WatchYourStepStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("objective").getBlueprint();

        assertEquals("Watch Your Step", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertNull(card.getUniqueness());
        assertEquals(0, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.OBJECTIVE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.OBJECTIVE);
            add(Icon.REFLECTIONS_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Is the card offered in the pending Light Side choice from a card pile, and may it be chosen? */
    private boolean LSMayChoose(VirtualTableScenario scn, PhysicalCardImpl card) {
        var shown = scn.LSGetADParamAsList("blueprintId");
        var selectable = scn.LSGetADParamAsList("selectable");
        for (int i = 0; i < shown.size(); ++i) {
            if (shown.get(i).equals(card.getBlueprintId(true)) && selectable.get(i).equals("true"))
                return true;
        }
        return false;
    }

    /** Han at the Cantina and Chewbacca at Docking Bay 94, both battlegrounds; Dark's first control phase. */
    private VirtualTableScenario GetFlippedScenario() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSCard("cantina"), scn.GetLSCard("han"));
        scn.MoveCardsToLocation(scn.GetLSCard("bay"), scn.GetLSCard("chewie"));
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.GetLSCard("objective").isFlipped());
        return scn;
    }

    private VirtualTableScenario GetScenarioWithSide(boolean flipped) {
        if (flipped)
            return GetFlippedScenario();
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private float GetForceGeneration(VirtualTableScenario scn, PhysicalCardImpl location, String player) {
        return scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), location, player);
    }

    @Test
    public void WatchYourStepDeploysItsLocations() {
        var scn = GetScenario();
        scn.StartGame();
        assertInZone(Zone.LOCATIONS, scn.GetLSCard("cantina"), scn.GetLSCard("bay"), scn.GetLSCard("tatooine"));
        assertFalse(scn.GetLSCard("objective").isFlipped());
    }

    @Test
    public void WatchYourStepStopsOpponentsForceGenerationAtYourCantina() {
        for (boolean flipped : new boolean[]{false, true}) {
            var scn = GetScenarioWithSide(flipped);
            assertEquals(0, GetForceGeneration(scn, scn.GetLSCard("cantina"), scn.DS), scn.epsilon);
            assertEquals(2, GetForceGeneration(scn, scn.GetLSCard("cantina"), scn.LS), scn.epsilon);
            assertEquals(1, GetForceGeneration(scn, scn.GetLSCard("bay"), scn.DS), scn.epsilon);
        }
    }

    /** What Light pays for the card on its first turn. */
    private int GetPaidDeployCost(String name, String location) {
        var scn = GetScenario();
        var card = scn.GetLSCard(name);
        scn.StartGame();
        scn.MoveCardsToLSHand(card);
        scn.SkipToLSTurn();
        scn.LSActivateForceCheat(8);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(card, scn.GetLSCard(location));
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void WatchYourStepMakesYourCardsWithAbilityDeployPlusSixWithExceptions() {
        assertEquals(3 + 6, GetPaidDeployCost("leia", "bay"));
        assertEquals(2 + 6, GetPaidDeployCost("xwing", "tatooine")); // permanent pilot
        assertEquals(3, GetPaidDeployCost("luke", "bay"));
        assertEquals(3, GetPaidDeployCost("han", "bay")); // smuggler
        assertEquals(1, GetPaidDeployCost("droid", "bay")); // no ability
        assertEquals(3, GetPaidDeployCost("falcon", "bay"));
    }

    @Test
    public void WatchYourStepCancelsOpponentsGameTextOnKessel() {
        for (boolean flipped : new boolean[]{false, true}) {
            var scn = GetScenarioWithSide(flipped);
            var q = scn.game().getModifiersQuerying();
            var kessel = scn.GetLSCard("kessel");
            scn.MoveLocationToTable(kessel);
            scn.SkipToPhase(Phase.DEPLOY);
            assertTrue(q.isLocationGameTextCanceledForPlayer(scn.gameState(), kessel, scn.DS));
            assertFalse(q.isLocationGameTextCanceledForPlayer(scn.gameState(), kessel, scn.LS));
            assertFalse(q.isLocationGameTextCanceledForPlayer(scn.gameState(), scn.GetLSCard("tatooine"), scn.DS));
        }
    }

    @Test
    public void WatchYourStepTakesCorelliaOrKesselIntoHandOncePerDeployPhase() {
        var scn = GetScenario();
        var objective = scn.GetLSCard("objective");
        var kessel = scn.GetLSCard("kessel");
        scn.StartGame();
        scn.MoveCardsToBottomOfLSReserveDeck(kessel, scn.GetLSCard("corellia"), scn.GetLSCard("alderaan"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSUseCardAction(objective, "Take Corellia or Kessel");
        assertTrue(LSMayChoose(scn, kessel));
        assertTrue(LSMayChoose(scn, scn.GetLSCard("corellia")));
        assertFalse(LSMayChoose(scn, scn.GetLSCard("alderaan")));
        scn.LSChooseCard(kessel);
        scn.PassAllResponses();
        assertInHand(kessel);
        scn.DSPass();
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardActionAvailable(objective));
    }

    @Test
    public void WatchYourStepFlipsWithSmugglersOccupyingTwoBattlegroundsOrTwoKesselRuns() {
        //test1: one battleground with a smuggler, one with another character
        //test2: two battlegrounds with smugglers, one of them together with an opponent's character
        //test3: one completed Kessel Run
        //test4: two completed Kessel Runs
        for (int test = 1; test <= 4; ++test) {
            var scn = GetScenario();
            scn.StartGame();
            if (test <= 2) {
                scn.MoveCardsToLocation(scn.GetLSCard("cantina"), scn.GetLSCard("han"));
                scn.MoveCardsToLocation(scn.GetLSCard("bay"), scn.GetLSCard(test == 1 ? "luke" : "chewie"));
            }
            if (test == 2)
                scn.MoveCardsToLocation(scn.GetLSCard("bay"), scn.GetDSFiller(1));
            for (int runs = 3; runs <= test; ++runs)
                scn.game().getModifiersQuerying().completedUtinniEffect(scn.LS, scn.GetLSCard("run1"));
            scn.SkipToPhase(Phase.CONTROL);
            assertEquals(test == 2 || test == 4, scn.GetLSCard("objective").isFlipped());
        }
    }

    @Test
    public void ThisPlaceCanBeALittleRoughAddsForceGenerationAtSystemsControlledWithSmuggler() {
        var scn = GetFlippedScenario();
        var tatooine = scn.GetLSCard("tatooine");
        var falcon = scn.GetLSCard("falcon");
        assertEquals(2, GetForceGeneration(scn, tatooine, scn.LS), scn.epsilon);
        scn.MoveCardsToLocation(tatooine, falcon);
        scn.BoardAsPilot(falcon, scn.GetLSCard("wedge"));
        assertEquals(3, GetForceGeneration(scn, tatooine, scn.LS), scn.epsilon);
        scn.MoveCardsToLocation(tatooine, scn.GetDSCard("tie"));
        assertEquals(2, GetForceGeneration(scn, tatooine, scn.LS), scn.epsilon);
        // a site that Han controls
        assertEquals(2, GetForceGeneration(scn, scn.GetLSCard("cantina"), scn.LS), scn.epsilon);
    }

    @Test
    public void ThisPlaceCanBeALittleRoughLimitsOpponentsForceGenerationAtNonBattlegrounds() {
        var scn = GetFlippedScenario();
        var square = scn.GetDSCard("square"); // two Dark Side icons only
        scn.MoveLocationToTable(square);
        assertEquals(1, GetForceGeneration(scn, square, scn.DS), scn.epsilon);
        var front = GetScenarioWithSide(false);
        front.MoveLocationToTable(front.GetDSCard("square"));
        assertEquals(2, GetForceGeneration(front, front.GetDSCard("square"), front.DS), front.epsilon);
    }

    @Test
    public void ThisPlaceCanBeALittleRoughImprovesSmugglers() {
        //test1: one smuggler (and Luke) in battle
        //test2: two smugglers in battle
        for (int test = 1; test <= 2; ++test) {
            var scn = GetFlippedScenario();
            var bay = scn.GetLSCard("bay");
            assertEquals(6 + 2, scn.GetForfeit(scn.GetLSCard("chewie")));
            scn.MoveCardsToLocation(bay, scn.GetLSCard(test == 1 ? "luke" : "wedge"), scn.GetDSCard("vader"));
            assertEquals(7, scn.GetForfeit(scn.GetLSCard("luke")));
            scn.EnsureDSForcePile(2);
            scn.SkipToPhase(Phase.BATTLE);
            scn.DSInitiateBattle(bay);
            scn.PassAllResponses();
            assertEquals(test, scn.GetLSBattleDestinyCount());
        }
    }

    @Test
    public void ThisPlaceCanBeALittleRoughPlaysInterruptFromLostPileOncePerTurnAndPlacesItOutOfPlay() {
        var scn = GetFlippedScenario();
        var objective = scn.GetLSCard("objective");
        var attack = scn.GetLSCard("attack");
        scn.MoveCardsToTopOfOwnLostPile(attack, scn.GetLSCard("eyes"));
        scn.MoveCardsToBottomOfLSReserveDeck(scn.GetLSCard("obi"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(objective, "Play an Interrupt from Lost Pile");
        assertTrue(LSMayChoose(scn, attack));
        assertFalse(LSMayChoose(scn, scn.GetLSCard("eyes"))); // Keep Your Eyes Open may not be played
        scn.LSChooseCard(attack);
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("obi"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("obi"));
        assertInZone(Zone.OUT_OF_PLAY, attack);

        scn.MoveCardsToTopOfOwnLostPile(scn.GetLSCard("attack2"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardActionAvailable(objective));
    }

    @Test
    public void ThisPlaceCanBeALittleRoughStopsSenseAlterAndKeepYourEyesOpenOfBothPlayers() {
        for (boolean flipped : new boolean[]{false, true}) {
            var scn = GetScenarioWithSide(flipped);
            scn.MoveCardsToLocation(scn.GetLSCard("bay"), scn.GetDSCard("vader"));
            scn.MoveCardsToLocation(scn.GetLSCard("cantina"), scn.GetLSCard("luke"));
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("effect"));
            scn.MoveCardsToTopOfOwnLostPile(scn.GetLSFiller(1));
            scn.MoveCardsToDSHand(scn.GetDSCard("alter"));
            scn.MoveCardsToLSHand(scn.GetLSCard("alter"), scn.GetLSCard("eyes"));
            scn.SkipToPhase(Phase.DEPLOY);
            assertEquals(!flipped, scn.DSCardPlayAvailable(scn.GetDSCard("alter")));
            scn.DSPass();
            assertTrue(scn.AwaitingLSDeployPhaseActions());
            assertEquals(!flipped, scn.LSCardPlayAvailable(scn.GetLSCard("eyes")));
            assertEquals(!flipped, scn.LSCardPlayAvailable(scn.GetLSCard("alter")));
        }
    }

    @Test
    public void ThisPlaceCanBeALittleRoughFlipsBackWithoutTwoBattlegroundsUnlessTwoKesselRunsCompleted() {
        for (boolean runs : new boolean[]{false, true}) {
            var scn = GetFlippedScenario();
            // occupying is enough, a smuggler is no longer needed
            scn.MoveCardsToLSHand(scn.GetLSCard("chewie"));
            scn.MoveCardsToLocation(scn.GetLSCard("bay"), scn.GetLSCard("luke"));
            scn.SkipToPhase(Phase.DEPLOY);
            assertTrue(scn.GetLSCard("objective").isFlipped());
            if (runs) {
                scn.game().getModifiersQuerying().completedUtinniEffect(scn.LS, scn.GetLSCard("run1"));
                scn.game().getModifiersQuerying().completedUtinniEffect(scn.LS, scn.GetLSCard("run1"));
            }
            scn.MoveCardsToLSHand(scn.GetLSCard("luke"));
            scn.SkipToPhase(Phase.BATTLE);
            assertEquals(runs, scn.GetLSCard("objective").isFlipped());
        }
    }
}
