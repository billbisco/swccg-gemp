package com.gempukku.swccgo.cards.set203.light;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.assertTextState;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.offered;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.offeredBefore;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.start;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.step;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.stepUntil;
import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Diplomatic Mission To Alderaan / A Weakness Can Be Found (Virtual Set 3): 203_19o (first published, 7 December 2015),
 * 203_19o1 (errata of 27 July 2016, 7 side) and 203_19o2 (errata of 25 September 2017, to 30 December 2024).
 */
public class Card_203_019_TextStates_Tests {
    private static final String FRONT_2016 = "Deploy Tatooine (with Tantive IV, non-[Reflections II] R2-D2, and Stolen Data Tapes there) and Dune Sea. For remainder of game, you may not deploy Sandwhirl or [Episode I] Jedi. While this side up, your Force drains at Tatooine system are -1. Once per turn, may [download] Alderaan or a Tatooine battleground site. While with Devastator, Tantive IV may be forfeited to satisfy all battle damage against you. Flip this card if Stolen Data Tapes 'delivered' and Rebels control two battlegrounds (a site and a system).";
    private static final String FRONT_2017 = "Deploy Tatooine system (with Tantive IV, non-[Reflections II] R2-D2, and Stolen Data Tapes there) and Dune Sea. For remainder of game, you may not deploy Sandwhirl or [Episode I] Jedi. While this side up, your Force drains at Tatooine system are -1. Once per turn, may [download] Alderaan or a Tatooine battleground site. Until the start of your first turn, Tantive IV may be forfeited to cancel all remaining battle damage. Flip this card if Stolen Data Tapes 'delivered' and Rebels control two battlegrounds (a site and a system).";
    private static final String BACK_2015 = "While this side up, your total battle destiny is +X, where X = number of battlegrounds occupied by Rebels of ability < 4. Once per turn, may deploy a Tatooine battleground site from Reserve Deck; reshuffle. Once per turn, if you just won a battle, may retrieve 1 Force. Flip this card if you do not occupy a battleground site and a battleground system (or you do not control any locations).";
    private static final String BACK_2016 = "While this side up, your total battle destiny is +X, where X = number of battlegrounds occupied by Rebels of ability < 4. Once per turn, may [download] Alderaan or a Tatooine battleground site. Once per turn, if you just won a battle, may retrieve 1 Force. Flip this card if you do not occupy a battleground site and a battleground system (or you do not control any locations).";

    private static StartingSetup objective(String id) {
        return new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>(Map.of("objective", id, "tatooine", "1_127", "tantive", "2_73", "r2", "2_14", "tapes", "203_14", "dune", "1_130"));
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            // Sides of the system for its sites, and the cards the Objective deploys
            for (int i = 0; i < 12 && scn.LSAnyDecisionsAvailable(); ++i) {
                if (scn.LSDecisionAvailable("On which side"))
                    scn.LSChoose("Left");
                else if (scn.LSDecisionAvailable("to deploy") || scn.LSDecisionAvailable("Choose where"))
                    step(scn);
                else
                    return;
            }
        }
    };
    }

    private static VirtualTableScenario game(String id) {
        return start(new HashMap<>() {{
                    put("strike", "9_41"); // Strike Planning
                    put("order", "9_2"); // Combined Fleet Action (Admiral's Order)
                    put("alderaan", "1_121");
                    put("cantina", "1_128"); // Tatooine: Cantina
                    put("rebel", "1_28");
                    put("extra", "1_28");
                    put("pilot", "1_27");
                    put("fighter", "1_146");
                }}, Map.of("devastator", "1_301", "vader", "1_168", "tarkin", "1_179", "motti", "1_164"), objective(id), StartingSetup.DefaultDSGroundLocation);
    }

    @Test
    public void DiplomaticMissionToAlderaanOlderTexts() {
        assertTextState("203_19o", FRONT_2016, "Printed", "2015-12-07", "2016-07-27");
        assertTextState("203_19o_BACK", BACK_2015, "Printed", "2015-12-07", "2016-07-27");
        assertTextState("203_19o1", FRONT_2016, "PC-E1", "2016-07-27", "2017-09-25");
        assertTextState("203_19o1_BACK", BACK_2016, "PC-E1", "2016-07-27", "2017-09-25");
        assertTextState("203_19o2", FRONT_2017, "PC-E2", "2017-09-25", "2024-12-30");
        assertTextState("203_19o2_BACK", BACK_2016, "PC-E2", "2017-09-25", "2024-12-30");
    }

    @Test
    public void DiplomaticMissionToAlderaanDeploysItsCards() {
        for (String id : new String[]{"203_19o", "203_19o1", "203_19o2"}) {
            var scn = game(id);
            assertAtLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("tantive"));
            assertTrue(scn.IsAttachedTo(scn.GetLSCard("r2"), scn.GetLSCard("tapes")));
            assertInZone(Zone.LOCATIONS, scn.GetLSCard("dune"));
        }
    }

    @Test
    public void DiplomaticMissionToAlderaanOlderTextsAllowStrikePlanningAndAdmiralsOrders() {
        for (String id : new String[]{"203_19o", "203_19o1", "203_19o2", "203_19"}) {
            var scn = game(id);
            scn.MoveCardsToLSHand(scn.GetLSCard("strike"), scn.GetLSCard("order"));
            scn.SkipToLSTurn(Phase.DEPLOY);
            assertEquals(id, !id.equals("203_19"), scn.LSDeployAvailable(scn.GetLSCard("strike")));
            assertEquals(id, !id.equals("203_19"), scn.LSDeployAvailable(scn.GetLSCard("order")));
        }
    }

    private static float drainAtTatooine(String id) {
        var scn = game(id);
        scn.ApplyAdHocModifier(new com.gempukku.swccgo.logic.modifiers.ForceDrainModifier(scn.GetLSCard("tatooine"), Filters.Tatooine_system, 5, scn.LS));
        return scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetLSCard("tatooine"), scn.LS);
    }

    @Test
    public void DiplomaticMissionToAlderaanOlderTextsReduceYourForceDrainsAtTatooineByOneOnly() {
        float now = drainAtTatooine("203_19");
        for (String id : new String[]{"203_19o", "203_19o1", "203_19o2"})
            assertEquals(id, now + 1, drainAtTatooine(id), 0.001);
    }

    /** Is forfeiting Tantive IV against all battle damage offered in Dark Side's second turn (after Light Side's first)? */
    private static boolean mayForfeitTantive(String id, boolean firstTurn, boolean devastator) {
        var scn = game(id);
        var tatooine = scn.GetLSCard("tatooine");
        if (!firstTurn) {
            scn.SkipToLSTurn();
            scn.SkipToDSTurn();
        }
        scn.MoveCardsToLocation(tatooine, scn.GetDSCard("devastator"));
        scn.BoardAsPilot(scn.GetDSCard("devastator"), scn.GetDSCard("vader"), scn.GetDSCard("tarkin"), scn.GetDSCard("motti"));
        if (!devastator) {
            scn.MoveCardsToLocation(tatooine, scn.GetDSCard("vader"));
        }
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(tatooine);
        return offeredBefore(scn, scn.LS, scn.GetLSCard("objective"), "Forfeit Tantive IV", () -> !scn.IsActiveBattle());
    }

    @Test
    public void DiplomaticMissionToAlderaanBefore2017MayForfeitTantiveIVWithDevastatorAtAnyTime() {
        //test1: before Light Side's first turn all texts allow it; test2: later only the texts before September 2017 do
        for (String id : new String[]{"203_19o", "203_19o1", "203_19o2", "203_19"})
            assertTrue(id, mayForfeitTantive(id, true, true)); //test1
        assertTrue(mayForfeitTantive("203_19o", false, true)); //test2
        assertTrue(mayForfeitTantive("203_19o1", false, true));
        assertFalse(mayForfeitTantive("203_19o2", false, true));
    }

    /** Delivers the tapes to Alderaan and controls Tatooine and Dune Sea with Rebels: the Objective flips. */
    private static VirtualTableScenario flipped(String id) {
        var scn = game(id);
        scn.MoveLocationToTable(scn.GetLSCard("alderaan"));
        scn.MoveCardsToLocation(scn.GetLSCard("alderaan"), scn.GetLSCard("tantive"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("fighter"));
        scn.BoardAsPilot(scn.GetLSCard("fighter"), scn.GetLSCard("pilot"));
        scn.MoveCardsToLocation(scn.GetLSCard("dune"), scn.GetLSCard("rebel"));
        stepUntil(scn, () -> scn.GetLSCard("objective").isFlipped());
        return scn;
    }

    @Test
    public void AWeaknessCanBeFoundFirstTextDownloadsATatooineSiteOnlyWithItsOwnLimit() {
        //test1: Alderaan is not offered by the first text; test2: one limit for both sides since July 2016, not before
        for (String id : new String[]{"203_19o", "203_19o1", "203_19o2"}) {
            var scn = game(id);
            var objective = scn.GetLSCard("objective");
            scn.MoveCardsToLSHand(scn.GetLSCard("extra"));
            scn.SkipToLSTurn(Phase.DEPLOY);
            scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("cantina"), scn.GetLSCard("alderaan"));
            scn.LSUseCardAction(objective, "Deploy card from Reserve Deck");
            assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard("alderaan")));
            scn.LSChooseCard(scn.GetLSCard("alderaan"));
            stepUntil(scn, () -> scn.AwaitingLSDeployPhaseActions() || scn.AwaitingDSDeployPhaseActions());
            scn.MoveCardsToLocation(scn.GetLSCard("alderaan"), scn.GetLSCard("tantive"));
            scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("fighter"));
            scn.BoardAsPilot(scn.GetLSCard("fighter"), scn.GetLSCard("pilot"));
            scn.MoveCardsToLocation(scn.GetLSCard("dune"), scn.GetLSCard("rebel"));
            // the next deployment lets GEMP notice the delivered tapes and flips the Objective in this deploy phase
            scn.DSPass();
            scn.LSDeployCardAndPassResponses(scn.GetLSCard("extra"), scn.GetLSCard("dune"));
            stepUntil(scn, () -> objective.isFlipped());
            stepUntil(scn, scn::AwaitingLSDeployPhaseActions);
            assertEquals(Phase.DEPLOY, scn.GetCurrentPhase());
            assertEquals(1, scn.GetLSTurnCount());
            assertEquals(id, id.equals("203_19o"), offered(scn, scn.LS, objective, "Deploy card from Reserve Deck")); //test2
        }
        var scn = flipped("203_19o");
        stepUntil(scn, scn::AwaitingLSDeployPhaseActions);
        if (!offered(scn, scn.LS, scn.GetLSCard("objective"), "Deploy card from Reserve Deck")) {
            step(scn); // Dark Side's deploy phase: go on to Light Side's
            stepUntil(scn, scn::AwaitingLSDeployPhaseActions);
        }
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("cantina"), scn.GetLSCard("alderaan"));
        scn.LSUseCardAction(scn.GetLSCard("objective"), "Deploy card from Reserve Deck");
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard("cantina"))); //test1
        assertEquals(1, scn.LSGetSelectableCount());
    }
}
