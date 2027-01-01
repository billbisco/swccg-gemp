package com.gempukku.swccgo.cards.set1103.light;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import org.junit.Test;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.immune;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.again;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.selectable;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** They're On Dantooine (V), printed text of the slip: takes a squadron into hand for 1 Force. */
public class Card_1103_022_TextStates_Tests {
    @Test
    public void TheyreOnDantooinePrintedTextTakesASquadronIntoHandForOneForceOncePerControlPhase() {
        for (String id : new String[]{"1103_22o", "1103_22"}) {
            var scn = scenario("L:dantooine=" + id, "L:squadron=7_150", "D:x=1_194");
            var dantooine = scn.GetLSCard("dantooine");
            var squadron = scn.GetLSCard("squadron");
            scn.StartGame();
            scn.MoveCardsToLSSideOfTable(dantooine);
            scn.SkipToLSTurn(Phase.CONTROL);
            boolean original = id.endsWith("o");
            assertEquals(id, original, scn.LSCardActionAvailable(dantooine, "Take squadron into hand"));
            assertEquals(id, original, immune(scn, dantooine, "Point Man"));
            assertEquals(id, !original, scn.game().getModifiersQuerying().mayNotBeCanceled(scn.gameState(), dantooine));
            if (original) {
                scn.MoveCardsToTopOfLSReserveDeck(squadron);
                int force = scn.GetLSForcePileCount();
                scn.LSUseCardAction(dantooine, "Take squadron into hand");
                stepUntil(scn, () -> selectable(scn, scn.LS, squadron));
                scn.LSChooseCard(squadron);
                again(scn, scn.LS);
                assertEquals(Zone.HAND, squadron.getZone());
                assertEquals(force - 1, scn.GetLSForcePileCount());
                assertFalse(scn.LSCardActionAvailable(dantooine, "Take squadron into hand"));
            }
        }
    }
}
