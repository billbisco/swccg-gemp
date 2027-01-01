package com.gempukku.swccgo.cards.set203.light;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.assertTextState;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.isInZone;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.offeredBefore;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.start;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.stepUntil;
import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * R2-D2 & C-3PO (Virtual Set 3): 203_11o (first printing, 4 December 2015; reconstructed from the errata notice) and
 * 203_11o1 (errata of 20 April 2016, to 8 October 2022).
 */
public class Card_203_011_TextStates_Tests {
    private static VirtualTableScenario table(String droidsId) {
        return start(new HashMap<>() {{
                    put("droids", droidsId);
                    put("tapes", "203_14"); // Stolen Data Tapes
                    put("dune", "1_130");
                    put("tatooine", "1_127");
                    put("ywing", "1_147");
                }}, Map.of("tie1", "1_304", "tie2", "2_153", "stun", "1_268", "bolt", "1_205", "firepower", "7_228", "fett", "15_157"));
    }

    /** Dark Side makes Light Side forfeit the droids' Y-wing at Tatooine, with Stolen Data Tapes on the given card. */
    private static VirtualTableScenario loseYwing(String droidsId, String tapesOn) {
        var scn = table(droidsId);
        var ywing = scn.GetLSCard("ywing");
        scn.MoveLocationToTable(scn.GetLSCard("dune"));
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), ywing, scn.GetDSCard("tie1"), scn.GetDSCard("tie2"));
        scn.BoardAsPassenger(ywing, scn.GetLSCard("droids"));
        scn.AttachCardsTo(scn.GetLSCard(tapesOn), scn.GetLSCard("tapes"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetLSCard("tatooine"));
        scn.PassAllResponses();
        scn.SkipToDamageSegment(false);
        scn.LSChooseCard(ywing);
        scn.LSChooseYes();
        return scn;
    }

    @Test
    public void R2D2AndC3POOlderTexts() {
        assertTextState("203_11o", "If about to leave table (even from Overwhelmed) from Tatooine system and Stolen Data Tapes deployed on this character, may instead be relocated to Dune Sea. Immune to devices and opponent's Interrupts.",
                "Printed", "2015-12-04", "2016-04-20");
        assertTextState("203_11o1", "If about to leave table (even from Overwhelmed) from Tatooine system and Stolen Data Tapes deployed on this character, may instead be relocated to Dune Sea. Immune to A Gift, Firepower, devices, and opponent's Interrupts.",
                "PC-E1", "2016-04-20", "2022-10-08");
    }

    @Test
    public void R2D2AndC3POOlderTextsMayRelocateToDuneSea() {
        //test1: offered to the player, and relocated if used; test2: may be declined (the current card must relocate)
        for (String id : new String[]{"203_11o", "203_11o1"}) {
            var scn = loseYwing(id, "droids");
            var droids = scn.GetLSCard("droids");
            assertTrue(offeredBefore(scn, scn.LS, droids, "Relocate to Dune Sea", () -> !scn.IsActiveBattle())); //test1
            scn.LSUseCardAction(droids, "Relocate to Dune Sea");
            stepUntil(scn, () -> isInZone(scn.GetLSCard("ywing"), Zone.LOST_PILE));
            assertAtLocation(scn.GetLSCard("dune"), droids);

            var declined = loseYwing(id, "droids");
            stepUntil(declined, () -> !declined.IsActiveBattle());
            assertInZone(Zone.LOST_PILE, declined.GetLSCard("droids")); //test2
        }
        var current = loseYwing("203_11", "droids");
        stepUntil(current, () -> !current.IsActiveBattle());
        assertAtLocation(current.GetLSCard("dune"), current.GetLSCard("droids")); //test2
    }

    @Test
    public void R2D2AndC3POOlderTextsNeedTheTapesDeployedOnThem() {
        // Stolen Data Tapes at Dune Sea is enough for the current card only
        for (String id : new String[]{"203_11o", "203_11o1"}) {
            var scn = loseYwing(id, "dune");
            assertFalse(offeredBefore(scn, scn.LS, scn.GetLSCard("droids"), "Relocate to Dune Sea", () -> !scn.IsActiveBattle()));
            assertInZone(Zone.LOST_PILE, scn.GetLSCard("droids"));
        }
        var current = loseYwing("203_11", "dune");
        stepUntil(current, () -> !current.IsActiveBattle());
        assertAtLocation(current.GetLSCard("dune"), current.GetLSCard("droids"));
    }

    @Test
    public void R2D2AndC3POImmunities() {
        //test1: Firepower only from the 2016 errata to 2022; test2: A Gift from the 2016 errata on; test3: opponent's Interrupts always
        for (String id : new String[]{"203_11o", "203_11o1", "203_11"}) {
            var scn = table(id);
            var droids = scn.GetLSCard("droids");
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), droids);
            assertEquals(id, id.equals("203_11o1"), scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), droids, "Firepower")); //test1
            assertEquals(id, !id.equals("203_11o"), scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), droids, "A Gift")); //test2
            scn.MoveCardsToDSHand(scn.GetDSCard("stun"));
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("fett"));
            scn.SkipToPhase(Phase.CONTROL);
            scn.EnsureDSForcePile(6);
            assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("stun"))); //test3
        }
    }
}
