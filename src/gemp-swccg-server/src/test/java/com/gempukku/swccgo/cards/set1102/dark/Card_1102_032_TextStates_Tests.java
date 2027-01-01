package com.gempukku.swccgo.cards.set1102.dark;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.toPhase;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.again;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.selectable;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Fear Will Keep Them In Line (V), printed text of the slip: any number of copies. */
public class Card_1102_032_TextStates_Tests {
    @Test
    public void FearWillKeepThemInLinePrintedTextTwoCopiesDeployAndEachMakesOpponentLoseTwoForce() {
        for (String id : new String[]{"1102_32o", "1102_32"}) {
            var scn = scenario("D:fear=" + id, "D:fear2=" + id, "D:deathstar=2_143", "D:devastator=1_301", "L:corellia=2_61");
            var fear = scn.GetDSCard("fear");
            var fear2 = scn.GetDSCard("fear2");
            var deathstar = scn.GetDSCard("deathstar");
            scn.StartGame();
            scn.MoveLocationToTable(deathstar);
            scn.MoveLocationToTable(scn.GetLSCard("corellia"));
            scn.AttachCardsTo(deathstar, fear);
            scn.MoveCardsToDSHand(fear2);
            toPhase(scn, scn.DS, Phase.DEPLOY, 6);
            boolean original = id.endsWith("o");
            assertEquals(id, original, scn.DSCardPlayAvailable(fear2));
            if (!original)
                continue;
            scn.DSPlayCard(fear2);
            stepUntil(scn, () -> selectable(scn, scn.DS, deathstar) || fear2.getAttachedTo() != null);
            if (fear2.getAttachedTo() == null)
                scn.DSChooseCard(deathstar);
            again(scn, scn.DS);
            assertTrue(scn.IsAttachedTo(deathstar, fear2));
            scn.MoveCardsToLocation(scn.GetLSCard("corellia"), scn.GetDSCard("devastator"));
            scn.SkipToLSTurn();
            scn.SkipToDSTurn(Phase.CONTROL);
            int life = scn.GetLSLifeForceRemaining();
            for (var copy : new PhysicalCardImpl[]{fear, fear2}) {
                scn.DSUseCardAction(copy, "Make opponent lose");
                again(scn, scn.DS);
            }
            assertEquals(life - 4, scn.GetLSLifeForceRemaining());
        }
    }
}
