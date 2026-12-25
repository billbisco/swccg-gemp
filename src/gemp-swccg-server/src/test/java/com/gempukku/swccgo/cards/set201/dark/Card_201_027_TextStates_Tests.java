package com.gempukku.swccgo.cards.set201.dark;

import com.gempukku.swccgo.cards.ModernTextStateSupport;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/** Wooof (V): the first published text (201_27o) against today's card (201_27). */
public class Card_201_027_TextStates_Tests extends ModernTextStateSupport {
    @Test
    public void WooofOriginalText() {
        var card = identity("201_27o", "Printed", "[Pilot] 3. May deploy with any cruiser using Combat Response. While aboard an [Independent] starship, opponent's battle and weapon destiny draws here are -1.",
                Icon.ALIEN, Icon.JABBAS_PALACE, Icon.PILOT, Icon.VIRTUAL_SET_1);
        characterStats(card, 2, 2, 2, 4);
    }

    private int opponentsDestiny(String id, boolean piloting) {
        var scn = table(cards("corvette=1_140", "luke=1_19"), cards("wooof=" + id, "cruiser=7_304", "destroyer=1_302", "vader=1_168", "dantooine=1_282"));
        var system = scn.GetDSCard("dantooine");
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, scn.GetDSCard("cruiser"), scn.GetDSCard("destroyer"), scn.GetLSCard("corvette"));
        scn.BoardAsPilot(scn.GetLSCard("corvette"), scn.GetLSCard("luke"));
        scn.BoardAsPilot(scn.GetDSCard("destroyer"), scn.GetDSCard("vader"));
        if (piloting) scn.BoardAsPilot(scn.GetDSCard("cruiser"), scn.GetDSCard("wooof"));
        else scn.BoardAsPassenger(scn.GetDSCard("cruiser"), scn.GetDSCard("wooof"));
        stepTo(scn, LS, Phase.BATTLE);
        scn.LSActivateForceCheat(2);
        scn.LSInitiateBattle(system);
        scn.PrepareLSDestiny(3);
        return battleDestiny(scn, LS);
    }

    @Test
    public void WooofOriginalSubtractsOneAboardAnUnpilotedIndependentStarshipToo() {
        assertEquals(3 - 1, opponentsDestiny("201_27o", true));
        assertEquals(3 - 1, opponentsDestiny("201_27o", false));
        assertEquals(3 - 1, opponentsDestiny("201_27", true));
        assertEquals(3, opponentsDestiny("201_27", false));
    }
}
