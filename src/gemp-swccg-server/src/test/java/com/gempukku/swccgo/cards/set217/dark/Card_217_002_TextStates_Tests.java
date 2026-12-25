package com.gempukku.swccgo.cards.set217.dark;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Title;
import org.junit.Test;

import java.time.LocalDate;
import java.util.List;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.info;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.immune;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** BB-9E: the December 2021 and April 2022 texts. */
public class Card_217_002_TextStates_Tests {
    @Test
    public void BB9EOlderTextsAndDestiny() {
        for (var card : List.of(
                info("217_2o", "Printed", LocalDate.of(2021, 12, 21),
                "While present with your leader or First Order character, cancels BB-8's and/or Rose's game text at same and related sites. During your move phase, may place in Used Pile; 'break cover' of all Undercover spies here (if any)."),
                info("217_2o1", "PC-E1", LocalDate.of(2022, 4, 21),
                "Deploys -1 to same site as BB-8. Cancels game text of BB-8 and/or Rose at same site. During your move phase, may place in Used Pile; 'break cover' of all Undercover spies here (if any). Immune to Restraining Bolt and Sorry About The Mess."))) {
            assertEquals(0.5, card.getDestiny(), 0.001);
            assertEquals(5.5, card.getAlternateDestiny(), 0.001);
        }
    }

    @Test
    public void BB9ECancelsGameTextOfBB8AndRoseByText() {
        for (String id : new String[]{"217_2o", "217_2o1", "217_2"}) {
            var scn = scenario("D:bb9e=" + id, "D:officer=204_39", "D:next=5_172", "L:bb8=204_1", "L:rose=209_11");
            var bb9e = scn.GetDSCard("bb9e");
            var bb8 = scn.GetLSCard("bb8");
            var rose = scn.GetLSCard("rose");
            var site = scn.GetLSStartingLocation();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetDSCard("next"));
            scn.MoveCardsToLocation(site, bb8);
            scn.MoveCardsToLocation(scn.GetDSCard("next"), rose);
            scn.MoveCardsToDSHand(bb9e);
            scn.SkipToPhase(Phase.DEPLOY);
            assertFalse(bb8.isGameTextCanceled());
            // PC-E1 deploys -1 to the same site as BB-8
            assertEquals(2, scn.game().getModifiersQuerying().getDeployCost(scn.gameState(), bb9e, bb9e, scn.GetDSStartingLocation(), false, null, false, 0, null, false), 0.001);
            assertEquals(id, id.endsWith("o1") ? 1 : 2, scn.game().getModifiersQuerying().getDeployCost(scn.gameState(), bb9e, bb9e, site, false, null, false, 0, null, false), 0.001);
            scn.EnsureDSForcePile(6);
            scn.DSDeployCard(bb9e);
            scn.DSChooseCard(site);
            stepUntil(scn, () -> scn.AwaitingLSDeployPhaseActions());
            assertEquals(id, id.endsWith("o1"), bb8.isGameTextCanceled());
            assertFalse(id, rose.isGameTextCanceled());
            // The original needs your leader or First Order character present, and reaches related sites
            scn.MoveCardsToLocation(site, scn.GetDSCard("officer"));
            stepUntil(scn, () -> scn.GetCurrentPhase() == Phase.BATTLE);
            assertEquals(id, !id.equals("217_2"), bb8.isGameTextCanceled());
            assertEquals(id, id.equals("217_2o"), rose.isGameTextCanceled());
            assertEquals(id, !id.equals("217_2o"), immune(scn, bb9e, Title.Restraining_Bolt));
            assertEquals(id, id.equals("217_2o1"), immune(scn, bb9e, Title.Sorry_About_The_Mess));
        }
    }
}
