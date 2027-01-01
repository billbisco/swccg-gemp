package com.gempukku.swccgo.cards.set1104.dark;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.logic.modifiers.IconModifier;
import org.junit.Test;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.zone;
import static org.junit.Assert.assertEquals;

/** Security Precautions (V), printed text of the slip: Imperials forfeit +1; stays until opponent controls the site. */
public class Card_1104_045_TextStates_Tests {
    @Test
    public void SecurityPrecautionsPrintedTextRaisesForfeitAndStaysUntilOpponentControlsTheSite() {
        for (String id : new String[]{"1104_45o", "1104_45"}) {
            var scn = scenario("D:precautions=" + id, "D:trooper=1_194", "D:garindan=1_177", "D:ice=3_148", "D:adjacent=104_4", "L:luke=1_19");
            var precautions = scn.GetDSCard("precautions");
            var trooper = scn.GetDSCard("trooper");
            var ice = scn.GetDSCard("ice");
            var adjacent = scn.GetDSCard("adjacent");
            scn.StartGame();
            scn.MoveLocationToTable(ice);
            scn.MoveLocationToTable(adjacent);
            scn.MoveCardsToLocation(ice, trooper, scn.GetDSCard("garindan"));
            scn.AttachCardsTo(ice, precautions);
            scn.ApplyAdHocModifier(new IconModifier(ice, ice, Icon.LIGHT_FORCE));
            boolean original = id.endsWith("o");
            int printed = Math.round(trooper.getBlueprint().getForfeit());
            assertEquals(id, printed + (original ? 1 : 0), scn.GetForfeit(trooper));
            assertEquals("not Imperial", 3, scn.GetForfeit(scn.GetDSCard("garindan")));
            scn.MoveCardsToLocation(adjacent, trooper);
            if (scn.IsAdjacentTo(ice, adjacent))
                assertEquals(id, printed + (original ? 1 : 0), scn.GetForfeit(trooper));
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), trooper, scn.GetDSCard("garindan"));
            assertEquals("elsewhere", printed, scn.GetForfeit(trooper));
            // nobody at the site
            scn.SkipToPhase(Phase.CONTROL);
            assertEquals(id, original ? Zone.ATTACHED : Zone.USED_PILE, zone(precautions));
            if (original) {
                scn.MoveCardsToLocation(ice, scn.GetLSCard("luke"));
                scn.SkipToPhase(Phase.DEPLOY);
                assertEquals(Zone.USED_PILE, zone(precautions));
            }
        }
    }
}
