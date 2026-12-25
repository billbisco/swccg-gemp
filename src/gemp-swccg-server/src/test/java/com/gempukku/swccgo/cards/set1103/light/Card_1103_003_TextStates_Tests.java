package com.gempukku.swccgo.cards.set1103.light;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.RetrieveForceEffect;
import org.junit.Test;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.immune;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.settle;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.asked;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.zone;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.toPhase;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.again;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.selectable;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;

/** Cell 2187 (V), printed text of the slip: Artoo at -2, no retrieval in the turn of the release. */
public class Card_1103_003_TextStates_Tests {
    @Test
    public void Cell2187PrintedTextDeploysSpyArtooForTwoLessNotFree() {
        for (String id : new String[]{"1103_3o", "1103_3"}) {
            var scn = scenario("L:cell=" + id, "L:r2=2_14", "D:x=1_194");
            var cell = scn.GetLSCard("cell");
            var r2 = scn.GetLSCard("r2");
            scn.StartGame();
            scn.MoveCardsToLSSideOfTable(cell);
            toPhase(scn, scn.LS, Phase.DEPLOY, 5);
            scn.MoveCardsToTopOfLSReserveDeck(r2);
            scn.LSUseCardAction(cell, "Deploy spy R2-D2");
            stepUntil(scn, () -> selectable(scn, scn.LS, r2));
            scn.LSChooseCard(r2);
            stepUntil(scn, () -> selectable(scn, scn.LS, scn.GetLSStartingLocation()));
            scn.LSChooseCard(scn.GetLSStartingLocation());
            again(scn, scn.LS);
            assertEquals(scn.GetLSStartingLocation(), r2.getAtLocation());
            assertEquals(id, id.endsWith("o") ? 5 - (Math.round(r2.getBlueprint().getDeployCost()) - 2) : 5, scn.GetLSForcePileCount());
        }
    }

    @Test
    public void Cell2187PrintedTextReleasesLeiaAtTheCostOfRetrievalThisTurn() {
        for (String id : new String[]{"1103_3o", "1103_3"}) {
            var scn = scenario("L:cell=" + id, "L:r2=2_14", "L:leia=1_17", "L:lost=1_28", "D:trooper=1_194");
            var cell = scn.GetLSCard("cell");
            var leia = scn.GetLSCard("leia");
            var lost = scn.GetLSCard("lost");
            var site = scn.GetLSStartingLocation();
            scn.StartGame();
            scn.MoveCardsToLSSideOfTable(cell);
            scn.MoveCardsToLocation(site, scn.GetLSCard("r2"), scn.GetDSCard("trooper"));
            scn.CaptureCardWith(scn.GetDSCard("trooper"), leia);
            scn.MoveCardsToTopOfLSLostPile(lost);
            toPhase(scn, scn.LS, Phase.CONTROL, 4);
            int force = scn.GetLSForcePileCount();
            scn.LSUseCardAction(cell, "Release");
            stepUntil(scn, () -> asked(scn, scn.LS, "Rally"));
            scn.LSChooseRally();
            again(scn, scn.LS);
            assertFalse(leia.isCaptive());
            assertEquals(site, leia.getAtLocation());
            assertEquals(force - 1, scn.GetLSForcePileCount());
            boolean original = id.endsWith("o");
            retrieveOne(scn, cell);
            assertEquals(id, original ? Zone.LOST_PILE : Zone.USED_PILE, zone(lost));
            if (original) {
                // only this turn
                scn.SkipToDSTurn(Phase.CONTROL);
                scn.DSPass();
                retrieveOne(scn, cell);
                assertEquals(Zone.USED_PILE, zone(lost));
            }
        }
    }

    private static void retrieveOne(VirtualTableScenario scn, PhysicalCardImpl source) {
        scn.LSExecuteAdHocEffect(source, new RetrieveForceEffect(new TopLevelGameTextAction(source, source.getCardId()), scn.LS, 1));
        settle(scn);
    }

    @Test
    public void Cell2187PrintedTextMayBeCanceledButNotByThisIsSomeRescue() {
        for (String id : new String[]{"1103_3o", "1103_3"}) {
            var scn = scenario("L:cell=" + id, "D:x=1_194");
            var cell = scn.GetLSCard("cell");
            scn.StartGame();
            scn.MoveCardsToLSSideOfTable(cell);
            assertEquals(id, !id.endsWith("o"), scn.game().getModifiersQuerying().mayNotBeCanceled(scn.gameState(), cell));
            assertTrue(immune(scn, cell, "Alter"));
            assertEquals(id, id.endsWith("o"), immune(scn, cell, "This Is Some Rescue!"));
        }
    }
}
