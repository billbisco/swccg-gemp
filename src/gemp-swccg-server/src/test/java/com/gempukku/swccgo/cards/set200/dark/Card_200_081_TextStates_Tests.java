package com.gempukku.swccgo.cards.set200.dark;

import com.gempukku.swccgo.cards.ModernTextStateSupport;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;

/** General Veers (V): the first published text (200_81o) against today's card (200_81). */
public class Card_200_081_TextStates_Tests extends ModernTextStateSupport {
    @Test
    public void GeneralVeersOriginalText() {
        var card = identity("200_81o", "Printed", "[Pilot] 3. While piloting an AT-AT, draws two battle destiny if unable to otherwise. While piloting a combat vehicle, its immunity to attrition is +2.",
                Icon.IMPERIAL, Icon.HOTH, Icon.PILOT, Icon.WARRIOR, Icon.VIRTUAL_SET_0);
        characterStats(card, 3, 3, 3, 5);
    }

    @Test
    public void GeneralVeersOriginalRaisesImmunityEvenWithYourOtherCharacterAtTheSite() {
        for (String id : List.of("200_81o", "200_81")) {
            var scn = table(cards("trooper=1_28"), cards("veers=" + id, "walker=3_157", "storm=1_194"));
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("walker"));
            scn.BoardAsPilot(scn.GetDSCard("walker"), scn.GetDSCard("veers"));
            assertEquals(6, immunity(scn, scn.GetDSCard("walker")), E);
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("storm"));
            assertEquals(id.endsWith("o") ? 6 : 4, immunity(scn, scn.GetDSCard("walker")), E);
            assertEquals(scn.GetDSCard("walker").getBlueprint().getPower() + 3, scn.GetPower(scn.GetDSCard("walker")), E);
        }
    }

    @Test
    public void GeneralVeersOriginalDrawsTwoBattleDestinyPilotingATAT() {
        var scn = table(cards("trooper=1_28"), cards("veers=200_81o", "walker=3_157"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("walker"), scn.GetLSCard("trooper"));
        scn.BoardAsPilot(scn.GetDSCard("walker"), scn.GetDSCard("veers"));
        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        assertEquals(2, scn.GetDSBattleDestinyCount());
    }
}
