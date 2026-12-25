package com.gempukku.swccgo.cards.set1104.light;

import com.gempukku.swccgo.common.Phase;
import org.junit.Test;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.toPhase;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.again;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.selectable;
import static org.junit.Assert.assertEquals;

/** Commander Luke Skywalker (V), printed text of the slip: deploys -2 on Rogue 1. */
public class Card_1104_003_TextStates_Tests {
    @Test
    public void CommanderLukeSkywalkerPrintedTextDeploysForTwoLessOnRogue1() {
        for (boolean onRogue1 : new boolean[]{true, false}) {
            for (String id : new String[]{"1104_3o", "1104_3"}) {
                var scn = scenario("L:luke=" + id, "L:rogue1=3_66", "L:site=1_130", "D:x=1_194");
                var luke = scn.GetLSCard("luke");
                var rogue1 = scn.GetLSCard("rogue1");
                var site = scn.GetLSCard("site");
                scn.StartGame();
                scn.MoveLocationToTable(site);
                scn.MoveCardsToLocation(site, rogue1);
                scn.MoveCardsToLSHand(luke);
                toPhase(scn, scn.LS, Phase.DEPLOY, 8);
                scn.LSPlayCard(luke);
                stepUntil(scn, () -> selectable(scn, scn.LS, rogue1));
                scn.LSChooseCard(onRogue1 ? rogue1 : site);
                again(scn, scn.LS);
                assertEquals(onRogue1, scn.IsAboard(rogue1, luke));
                assertEquals(id, onRogue1 && id.endsWith("o") ? 8 - 2 : 8 - 4, scn.GetLSForcePileCount());
                assertEquals(id, id.endsWith("o") ? 0 : 3, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), luke), 0.001);
            }
        }
    }
}
