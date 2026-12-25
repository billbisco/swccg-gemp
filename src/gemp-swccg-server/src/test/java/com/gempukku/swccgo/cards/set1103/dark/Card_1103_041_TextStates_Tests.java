package com.gempukku.swccgo.cards.set1103.dark;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.logic.modifiers.AddsBattleDestinyModifier;
import org.junit.Test;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.zone;
import static org.junit.Assert.assertEquals;

/** Oo-ta Goo-ta, Solo? (V), printed text of the slip: two battle destiny if not able to otherwise. */
public class Card_1103_041_TextStates_Tests {
    @Test
    public void OotaGootaSoloPrintedTextDrawsTwoBattleDestinyOnlyIfNotAbleToOtherwise() {
        for (boolean withVader : new boolean[]{false, true}) {
            for (String id : new String[]{"1103_41o", "1103_41"}) {
                var scn = scenario("D:oota=" + id, "D:greedo=1210_11", "D:vader=1_168", "L:luke=1_19");
                var oota = scn.GetDSCard("oota");
                var site = scn.GetLSStartingLocation();
                scn.StartGame();
                scn.MoveCardsToDSHand(oota);
                scn.MoveCardsToLocation(site, scn.GetDSCard("greedo"), scn.GetLSCard("luke"));
                if (withVader) {
                    // Ability for one battle destiny and one more added
                    scn.MoveCardsToLocation(site, scn.GetDSCard("vader"));
                    scn.ApplyAdHocModifier(new AddsBattleDestinyModifier(scn.GetDSCard("vader"), 1));
                }
                scn.SkipToDSTurn(Phase.BATTLE);
                scn.DSInitiateBattle(site);
                stepUntil(scn, () -> scn.AwaitingDSWeaponsSegmentActions());
                assertEquals(withVader ? 2 : 0, scn.GetDSBattleDestinyCount());
                scn.DSPlayCard(oota, "battle destiny");
                stepUntil(scn, () -> zone(oota) == Zone.LOST_PILE);
                assertEquals(id + " with Vader: " + withVader, id.endsWith("o") ? 2 : (withVader ? 3 : 1), scn.GetDSBattleDestinyCount());
            }
        }
    }
}
