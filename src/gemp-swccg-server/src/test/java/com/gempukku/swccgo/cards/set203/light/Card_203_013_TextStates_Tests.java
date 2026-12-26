package com.gempukku.swccgo.cards.set203.light;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import org.junit.Test;

import java.util.Map;

import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.assertTextState;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.isInZone;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.start;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;

/**
 * Planetary Defenses (V) (Virtual Set 3): 203_13o, the first text (Set 3 sheet, 1 August 2016, to 26 October 2018).
 */
public class Card_203_013_TextStates_Tests {
    @Test
    public void PlanetaryDefensesPrintedText() {
        assertTextState("203_13o", "Plays on any site. This location may not be targeted by Proton Bombs. Unless Death Star: Docking Bay 327 on table, Commence Primary Ignition is canceled.",
                "Printed", "2016-08-01", "2018-10-26");
    }

    @Test
    public void PlanetaryDefensesPrintedDoesNotCancelProgramTrap() {
        for (String id : new String[]{"203_13o", "203_13"}) {
            var scn = start(Map.of("defenses", id), Map.of("trap", "2_124", "droid", "1_186"));
            var site = scn.GetDSStartingLocation();
            scn.MoveCardsToLocation(site, scn.GetDSCard("droid"));
            scn.AttachCardsTo(site, scn.GetLSCard("defenses"));
            scn.AttachCardsTo(scn.GetDSCard("droid"), scn.GetDSCard("trap"));
            scn.SkipToPhase(Phase.CONTROL);
            assertEquals(id, id.equals("203_13"), isInZone(scn.GetDSCard("trap"), Zone.LOST_PILE));
        }
    }

    @Test
    public void PlanetaryDefensesPrintedCancelsCommencePrimaryIgnition() {
        var scn = start(Map.of("defenses", "203_13o"), Map.of("ignition", "2_130"));
        scn.AttachCardsTo(scn.GetDSStartingLocation(), scn.GetLSCard("defenses"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("ignition"));
        scn.SkipToPhase(Phase.CONTROL);
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("ignition"));
    }
}
