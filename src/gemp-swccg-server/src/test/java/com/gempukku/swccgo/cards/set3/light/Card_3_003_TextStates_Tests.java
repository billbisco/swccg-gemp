package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.cards.textstates.TextStateTestBase;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Text states of Commander Luke Skywalker (3_3o; docs/legacy-versions.md "Text states").
 * As printed he adds 3 only to power of a starship he pilots (the errata: "anything he pilots"). "On Rogue 1" is played as
 * piloting Rogue 1, as the Glossary worded it.
 */
public class Card_3_003_TextStates_Tests extends TextStateTestBase {
    @Test
    public void CommanderLukeSkywalkerPrintedTextAndStatsAreCorrect() {
        var scn = ground(Map.of("card", "3_3o"), Map.of());
        var card = scn.GetLSCard("card");
        assertTextState(card, "3_3", "Printed",
                "Deploy only on Hoth, but may move elsewhere. Adds 3 to power of any starship he pilots. On Rogue 1, also adds 2 to maneuver. Immune to attrition < 3. Forfeit +1 to all other Rogue Squadron pilots and gunners at same Hoth site.",
                LocalDate.of(1996, 11, 1), LocalDate.of(1998, 11, 1));
        var blueprint = card.getBlueprint();
        assertEquals(Uniqueness.UNIQUE, blueprint.getUniqueness());
        assertEquals(1, blueprint.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(4, blueprint.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(4, blueprint.getPower(), VirtualTableScenario.epsilon);
        assertEquals(4, blueprint.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(7, blueprint.getForfeit(), VirtualTableScenario.epsilon);
    }

    @Test
    public void CommanderLukeSkywalkerPrintedAddsPowerOnlyToStarshipsHePilots() {
        for (String id : List.of("3_3o", "3_3")) {
            var scn = ground(Map.of("luke", id, "speeder", "3_69", "rogue1", "3_66", "xwing", "1_144", "system", "2_65"), Map.of());
            var luke = scn.GetLSCard("luke");
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("system"));
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("speeder"), scn.GetLSCard("rogue1"));
            scn.MoveCardsToLocation(scn.GetLSCard("system"), scn.GetLSCard("xwing"));
            int speeder = scn.GetPower(scn.GetLSCard("speeder"));
            int xwing = scn.GetPower(scn.GetLSCard("xwing"));
            int maneuver = scn.GetManeuver(scn.GetLSCard("rogue1"));

            scn.BoardAsPilot(scn.GetLSCard("speeder"), luke);
            assertEquals(speeder + (id.equals("3_3") ? 3 : 0), scn.GetPower(scn.GetLSCard("speeder")));
            scn.BoardAsPilot(scn.GetLSCard("rogue1"), luke);
            assertEquals(maneuver + 2, scn.GetManeuver(scn.GetLSCard("rogue1")));
            scn.BoardAsPilot(scn.GetLSCard("xwing"), luke);
            assertEquals(xwing + 3, scn.GetPower(scn.GetLSCard("xwing")));
        }
    }
}
