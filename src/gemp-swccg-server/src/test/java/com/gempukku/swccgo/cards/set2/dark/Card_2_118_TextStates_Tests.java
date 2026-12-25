package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.cards.textstates.TextStateTestBase;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Text states of Come With Me (2_118o; docs/legacy-versions.md "Text states").
 * As printed 1 pilot may be added however many permanent pilots are removed (the current text: one for each).
 */
public class Card_2_118_TextStates_Tests extends TextStateTestBase {
    @Test
    public void ComeWithMePrintedTextAndStatsAreCorrect() {
        var scn = ground(Map.of(), Map.of("card", "2_118o"));
        var card = scn.GetDSCard("card");
        assertTextState(card, "2_118", "Printed",
                "Use 1 Force to attempt to eliminate a starfighter's permanent pilot. Draw destiny. If destiny > 2, deploy on starfighter to remove permanent pilot. May now add 1 pilot. Must have pilot aboard to use power, maneuver or hyperspeed. (Immune to Alter.)",
                LocalDate.of(1996, 7, 1), LocalDate.of(1998, 11, 1));
        var blueprint = card.getBlueprint();
        assertEquals(Uniqueness.UNRESTRICTED, blueprint.getUniqueness());
        assertEquals(4, blueprint.getDestiny(), VirtualTableScenario.epsilon);
    }

    @Test
    public void ComeWithMePrintedAddsOnePilotHoweverManyAreRemoved() {
        for (String id : List.of("2_118o", "2_118")) {
            var scn = space(Map.of(), Map.of("effect", id, "ship", "221_42", "pilot", "1_180", "pilot2", "1_180", "pilot3", "1_180"));
            var ship = scn.GetDSCard("ship");
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), ship);
            int removed = scn.game().getModifiersQuerying().getPermanentPilotsAboard(scn.gameState(), ship).size();
            assertEquals(2, removed);
            scn.MoveCardsToDSHand(scn.GetDSCard("effect"), scn.GetDSCard("pilot"), scn.GetDSCard("pilot2"), scn.GetDSCard("pilot3"));
            scn.DSActivateForceCheat(8);
            scn.SkipToDSTurn(Phase.DEPLOY);
            scn.PrepareDSDestiny(3);
            scn.DSDeployCard(scn.GetDSCard("effect"));
            scn.DSChooseCard(ship);
            scn.PassAllResponses();
            assertTrue(scn.IsAttachedTo(ship, scn.GetDSCard("effect")));
            assertTrue(scn.game().getModifiersQuerying().getPermanentPilotsAboard(scn.gameState(), ship).isEmpty());
            scn.LSPass();
            // The starship itself has room for 1 pilot
            for (String name : List.of("pilot", "pilot2", "pilot3")) {
                boolean mayBoard = !name.equals("pilot3") || id.equals("2_118");
                boolean offered = false;
                if (scn.DSDeployAvailable(scn.GetDSCard(name))) {
                    scn.DSDeployCard(scn.GetDSCard(name));
                    offered = scn.DSHasCardChoiceAvailable(ship);
                    if (offered) {
                        scn.DSChooseCard(ship);
                        scn.PassAllResponses();
                        scn.LSPass();
                    }
                }
                assertEquals(name, mayBoard, offered);
            }
        }
    }
}
