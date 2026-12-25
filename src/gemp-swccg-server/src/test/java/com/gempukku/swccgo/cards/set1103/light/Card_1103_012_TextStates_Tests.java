package com.gempukku.swccgo.cards.set1103.light;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.CancelGameTextUntilEndOfTurnEffect;
import org.junit.Test;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.settle;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Leia (V), printed text of the slip: game text never canceled; cancels only an opponent's leader. */
public class Card_1103_012_TextStates_Tests {
    @Test
    public void LeiaPrintedTextMayNotHaveHerGameTextCanceledAnywhere() {
        for (String id : new String[]{"1103_12o", "1103_12"}) {
            var scn = scenario("L:leia=" + id, "D:vader=1_168");
            var leia = scn.GetLSCard("leia");
            var vader = scn.GetDSCard("vader");
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), leia, vader);
            scn.SkipToPhase(Phase.CONTROL);
            scn.DSExecuteAdHocEffect(vader, new CancelGameTextUntilEndOfTurnEffect(new TopLevelGameTextAction(vader, vader.getCardId()), leia));
            settle(scn);
            assertEquals(id, !id.endsWith("o"), leia.isGameTextCanceled());
        }
    }

    @Test
    public void LeiaPrintedTextDeploysForTwoAndCancelsOnlyOpponentsLeaderPresent() {
        for (String id : new String[]{"1103_12o", "1103_12"}) {
            for (boolean opponentsLeader : new boolean[]{true, false}) {
                // Tarkin (leader of ability 3) or your own General Rieekan
                var scn = scenario("L:leia=" + id, "L:rieekan=3_10", "D:tarkin=1_179", "D:trooper=1_194");
                var leia = scn.GetLSCard("leia");
                var tarkin = scn.GetDSCard("tarkin");
                var site = scn.GetLSStartingLocation();
                scn.StartGame();
                assertEquals(id, id.endsWith("o") ? 2 : 3, scn.GetDeployCost(leia));
                scn.MoveCardsToLocation(site, leia, scn.GetDSCard("trooper"), opponentsLeader ? tarkin : scn.GetLSCard("rieekan"));
                scn.SkipToLSTurn(Phase.BATTLE);
                scn.LSInitiateBattle(site);
                stepUntil(scn, () -> scn.AwaitingLSWeaponsSegmentActions());
                assertEquals(id, opponentsLeader || !id.endsWith("o"), scn.LSCardActionAvailable(leia, "Cancel a leader's game text"));
                if (opponentsLeader) {
                    scn.LSUseCardAction(leia, "Cancel a leader's game text");
                    scn.LSChooseCard(tarkin);
                    stepUntil(scn, tarkin::isGameTextCanceled);
                    stepUntil(scn, () -> scn.GetCurrentPhase() == Phase.MOVE);
                    assertTrue("for remainder of turn", tarkin.isGameTextCanceled());
                }
            }
        }
    }
}
