package com.gempukku.swccgo.cards.set201.light;

import com.gempukku.swccgo.common.TargetingReason;
import com.gempukku.swccgo.filters.Filters;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.info;
import static org.junit.Assert.assertEquals;

/** Obi-Wan Kenobi (V): original text (2018). */
public class Card_201_004_TextStates_Tests {
    @Test
    public void ObiWanKenobiOriginalText() {
        info("201_4o", "Printed", LocalDate.of(2018, 7, 8),
                "Obi-Wan's deploy cost may not be increased. Power +1 for each Dark Jedi here. Once per game, may exchange two cards in hand with any one card in Lost Pile. Immune to attrition < 5.");
    }

    @Test
    public void ObiWanKenobiPowerCountsOnlyDarkJediHere() {
        for (String id : new String[]{"201_4o", "201_4"}) {
            var scn = scenario("L:obi=" + id, "L:luke=1_19", "D:vader=1_168");
            var obi = scn.GetLSCard("obi");
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), obi);
            assertEquals(5, scn.GetPower(obi));
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
            assertEquals(id, id.endsWith("o") ? 5 : 6, scn.GetPower(obi));
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vader"));
            assertEquals(id, id.endsWith("o") ? 6 : 7, scn.GetPower(obi));
        }
    }

    @Test
    public void ObiWanKenobiDoesNotProtectHitCharacters() {
        for (String id : new String[]{"201_4o", "201_4"}) {
            var scn = scenario("L:obi=" + id, "L:luke=1_19", "D:vader=1_168");
            var luke = scn.GetLSCard("luke");
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("obi"), luke, scn.GetDSCard("vader"));
            luke.setHit(true);
            assertEquals(id, !id.endsWith("o"), !Filters.canBeTargetedBy(scn.GetDSCard("vader"), TargetingReason.TO_BE_LOST).accepts(scn.game(), luke));
        }
    }
}
