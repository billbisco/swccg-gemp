package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.cards.textstates.TextStateTestBase;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import java.time.LocalDate;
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

    private static VirtualTableScenario piloting(String id, String shipId) {
        var scn = ground(Map.of("luke", id, "ship", shipId, "system", "2_65"), Map.of());
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("system"));
        scn.MoveCardsToLocation(shipId.startsWith("3_") ? scn.GetDSStartingLocation() : scn.GetLSCard("system"), scn.GetLSCard("ship"));
        scn.BoardAsPilot(scn.GetLSCard("ship"), scn.GetLSCard("luke"));
        return scn;
    }

    private static int power(VirtualTableScenario scn) {
        return scn.GetPower(scn.GetLSCard("ship"));
    }

    @Test
    public void CommanderLukeSkywalkerPrintedAddsPowerOnlyToStarshipsHePilots() {
        // Snowspeeder 3_69 (power 3), Red 1 1_144 (power 3)
        assertEquals(3, power(piloting("3_3o", "3_69")));
        assertEquals(6, power(piloting("3_3", "3_69")));
        assertEquals(6, power(piloting("3_3o", "1_144")));
        assertEquals(6, power(piloting("3_3", "1_144")));
    }

    @Test
    public void CommanderLukeSkywalkerPrintedAddsTwoToManeuverOfRogue1() {
        var scn = piloting("3_3o", "3_66");
        assertEquals(4 + 2, scn.GetManeuver(scn.GetLSCard("ship")));
    }
}
