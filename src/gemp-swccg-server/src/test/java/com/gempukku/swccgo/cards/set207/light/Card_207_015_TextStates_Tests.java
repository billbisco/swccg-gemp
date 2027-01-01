package com.gempukku.swccgo.cards.set207.light;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import org.junit.Test;

import java.util.Map;

import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.assertTextState;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.forceUsed;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.isInZone;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.start;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.step;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.stepUntil;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * This Is MY Ship! (Virtual Set 7): 207_15o, the first printing (13 July 2017 to 3 June 2023), and 207_15o1, PC-E1 (to 30 December 2024).
 */
public class Card_207_015_TextStates_Tests {
    @Test
    public void ThisIsMYShipPrintedText() {
        assertTextState("207_15o", "USED: Deploy Ghost and Hera simultaneously from your hand and/or Reserve Deck (for -1 Force each). LOST: If Chopper, Ezra, Hera, Kanan, Sabine, or Zeb in a battle, they each add 1 to your total battle destiny.",
                "Printed", "2017-07-13", "2023-06-03");
        assertTextState("207_15o1", "USED: Deploy Ghost and Hera simultaneously (for -1 Force each) from your hand and/or Reserve Deck; reshuffle. LOST: If Chopper, Ezra, Hera, Kanan, Sabine, or Zeb in a battle, they each add 1 to your total battle destiny.",
                "PC-E1", "2023-06-03", "2024-12-30");
    }

    @Test
    public void ThisIsMYShipPrintedDeploysGhostAndHeraSimultaneously() {
        //test1: from hand and Reserve Deck, for 1 less each; test2: Used Interrupt; the current card has no deploy mode
        for (String id : new String[]{"207_15o", "207_15o1", "207_15"}) {
            var scn = start(Map.of("ship", id, "ghost", "207_17", "hera", "204_3", "yavin4", "1_135"), Map.of());
            var ghost = scn.GetLSCard("ghost");
            var hera = scn.GetLSCard("hera");
            scn.MoveLocationToTable(scn.GetLSCard("yavin4"));
            scn.MoveCardsToLSHand(scn.GetLSCard("ship"), hera);
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.LSActivateForceCheat(12);
            scn.SkipToPhase(Phase.DEPLOY);
            assertEquals(id, !id.equals("207_15"), scn.LSCardPlayAvailable(scn.GetLSCard("ship"), "Deploy Ghost and Hera"));
            if (id.equals("207_15"))
                continue;
            scn.MoveCardsToTopOfLSReserveDeck(ghost);
            int cost = Math.round(ghost.getBlueprint().getDeployCost() + hera.getBlueprint().getDeployCost());
            int used = forceUsed(scn, scn.LS, () -> {
                scn.LSPlayCard(scn.GetLSCard("ship"), "Deploy Ghost and Hera");
                for (int i = 0; i < 40 && !isInZone(ghost, Zone.AT_LOCATION); ++i) {
                    if (scn.LSAnyDecisionsAvailable() && scn.LSHasCardChoiceAvailable(ghost) && scn.LSGetChoiceMin() == 2)
                        scn.LSChooseCards(ghost, hera);
                    else if (scn.LSAnyDecisionsAvailable() && scn.LSHasCardChoiceAvailable(ghost))
                        scn.LSChooseCard(ghost);
                    else if (scn.LSAnyDecisionsAvailable() && scn.LSHasCardChoiceAvailable(scn.GetLSCard("yavin4")))
                        scn.LSChooseCard(scn.GetLSCard("yavin4"));
                    else
                        step(scn);
                }
                stepUntil(scn, scn::AwaitingDSDeployPhaseActions);
            });
            assertTrue(scn.IsAboardAsPilot(ghost, hera));
            assertEquals(cost - 2, used); //test1
            assertInZone(Zone.USED_PILE, scn.GetLSCard("ship")); //test2
        }
    }
}
