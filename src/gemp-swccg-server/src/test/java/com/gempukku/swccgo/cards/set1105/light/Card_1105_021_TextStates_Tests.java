package com.gempukku.swccgo.cards.set1105.light;

import com.gempukku.swccgo.common.JediTestStatus;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.TargetId;
import com.gempukku.swccgo.filters.Filters;
import org.junit.Test;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.toPhase;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.again;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.selectable;
import static org.junit.Assert.assertEquals;

/** Son Of Skywalker (V), printed text of the slip: deploy 4, -2 to Dagobah, immunity by completed Jedi Tests. */
public class Card_1105_021_TextStates_Tests {
    @Test
    public void SonOfSkywalkerPrintedTextDeployCostToDagobahAndElsewhere() {
        for (boolean toDagobah : new boolean[]{true, false}) {
            for (String id : new String[]{"1105_21o", "1105_21"}) {
                var scn = scenario("L:luke=" + id, "L:hut=4_89", "D:x=1_194");
                var luke = scn.GetLSCard("luke");
                var destination = toDagobah ? scn.GetLSCard("hut") : scn.GetLSStartingLocation();
                scn.StartGame();
                scn.MoveLocationToTable(scn.GetLSCard("hut"));
                scn.MoveCardsToLSHand(luke);
                toPhase(scn, scn.LS, Phase.DEPLOY, 8);
                scn.LSPlayCard(luke);
                stepUntil(scn, () -> selectable(scn, scn.LS, destination));
                scn.LSChooseCard(destination);
                again(scn, scn.LS);
                assertEquals(destination, luke.getAtLocation());
                assertEquals(id + " to Dagobah: " + toDagobah, 8 - (id.endsWith("o") ? (toDagobah ? 2 : 4) : (toDagobah ? 2 : 5)), scn.GetLSForcePileCount());
            }
        }
    }

    @Test
    public void SonOfSkywalkerPrintedTextImmunityGrowsWithCompletedJediTests() {
        for (String id : new String[]{"1105_21o", "1105_21"}) {
            var scn = scenario("L:luke=" + id, "L:t1=4_77", "L:t2=4_75", "L:t3=4_76", "D:x=1_194");
            var luke = scn.GetLSCard("luke");
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke);
            for (int completed = 0; completed <= 3; ++completed) {
                if (completed > 0) {
                    var test = scn.GetLSCard("t" + completed);
                    scn.AttachCardsTo(luke, test);
                    test.setTargetedCard(TargetId.JEDI_TEST_APPRENTICE, null, luke, Filters.sameCardId(luke));
                    test.setJediTestStatus(JediTestStatus.COMPLETED);
                }
                assertEquals(id + ", " + completed + " completed", id.endsWith("o") ? completed : 4,
                        scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), luke), 0.001);
            }
        }
    }
}
