package com.gempukku.swccgo.cards.set1103.light;

import com.gempukku.swccgo.common.Phase;
import org.junit.Test;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.offered;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static org.junit.Assert.assertEquals;

/** R2-D2 (V), printed text of the slip: your destiny draws may not be canceled with C-3PO. */
public class Card_1103_016_TextStates_Tests {
    @Test
    public void R2D2PrintedTextWithC3POProtectsYourDestinyDrawsFromBeingCanceled() {
        for (boolean withThreepio : new boolean[]{true, false}) {
            for (String id : new String[]{"1103_16o", "1103_16"}) {
                // Grand Moff Tarkin with Vader may cancel one opponent's destiny just drawn
                var scn = scenario("L:r2=" + id, "L:threepio=1_5", "L:luke=1_19", "D:tarkin=1_179", "D:vader=1_168");
                var tarkin = scn.GetDSCard("tarkin");
                var site = scn.GetLSStartingLocation();
                scn.StartGame();
                assertEquals(id, id.endsWith("o") ? 1 : 3, scn.GetDeployCost(scn.GetLSCard("r2")));
                scn.MoveCardsToLocation(site, scn.GetLSCard("r2"), scn.GetLSCard("luke"), tarkin, scn.GetDSCard("vader"));
                if (withThreepio)
                    scn.MoveCardsToLocation(site, scn.GetLSCard("threepio"));
                scn.SkipToLSTurn(Phase.BATTLE);
                scn.LSInitiateBattle(site);
                boolean[] canceled = new boolean[1];
                stepUntil(scn, () -> (canceled[0] |= offered(scn, scn.DS, "Cancel opponent's destiny")) || scn.AwaitingLSBattleDamagePayment() || !scn.IsActiveBattle());
                assertEquals(id + " with C-3PO: " + withThreepio, !withThreepio || !id.endsWith("o"), canceled[0]);
            }
        }
    }
}
