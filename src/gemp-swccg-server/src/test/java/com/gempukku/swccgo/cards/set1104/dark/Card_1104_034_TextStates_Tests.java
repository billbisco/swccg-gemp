package com.gempukku.swccgo.cards.set1104.dark;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import org.junit.Test;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.zone;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.toPhase;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.again;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.selectable;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;

/** Death Squadron (V), printed text of the slip: also on a Subjugated planet, immune to Rieekan. */
public class Card_1104_034_TextStates_Tests {
    @Test
    public void DeathSquadronPrintedTextDeploysOnASubjugatedPlanetSystem() {
        for (String id : new String[]{"1104_34o", "1104_34"}) {
            var scn = scenario("D:squadron=" + id, "D:tatooine=1_289", "D:dantooine=1_282", "D:hoth=3_143", "L:x=1_28");
            var squadron = scn.GetDSCard("squadron");
            var tatooine = scn.GetDSCard("tatooine");
            scn.StartGame();
            for (String system : new String[]{"tatooine", "dantooine", "hoth"})
                scn.MoveLocationToTable(scn.GetDSCard(system));
            scn.gameState().setSubjugatedPlanet("Tatooine");
            scn.MoveCardsToDSHand(squadron);
            toPhase(scn, scn.DS, Phase.DEPLOY, 6);
            scn.DSPlayCard(squadron);
            stepUntil(scn, () -> selectable(scn, scn.DS, scn.GetDSCard("hoth")) || squadron.getAttachedTo() != null);
            boolean original = id.endsWith("o");
            if (original) {
                assertTrue(selectable(scn, scn.DS, tatooine));
                assertFalse(selectable(scn, scn.DS, scn.GetDSCard("dantooine")));
                scn.DSChooseCard(tatooine);
                again(scn, scn.DS);
                assertTrue(scn.IsAttachedTo(tatooine, squadron));
            }
            else
                assertFalse(selectable(scn, scn.DS, tatooine));
        }
    }

    @Test
    public void DeathSquadronPrintedTextReducesOnlyImperialClassStarDestroyers() {
        for (String id : new String[]{"1104_34o", "1104_34"}) {
            for (String ship : new String[]{"1_302", "2_155"}) {
                var scn = scenario("D:squadron=" + id, "D:ship=" + ship, "D:hoth=3_143", "L:x=1_28");
                var hoth = scn.GetDSCard("hoth");
                var destroyer = scn.GetDSCard("ship");
                scn.StartGame();
                scn.MoveLocationToTable(hoth);
                scn.AttachCardsTo(hoth, scn.GetDSCard("squadron"));
                scn.MoveCardsToDSHand(destroyer);
                toPhase(scn, scn.DS, Phase.DEPLOY, 12);
                scn.DSPlayCard(destroyer);
                stepUntil(scn, () -> selectable(scn, scn.DS, hoth) || destroyer.getAtLocation() != null);
                if (destroyer.getAtLocation() == null)
                    scn.DSChooseCard(hoth);
                again(scn, scn.DS);
                assertEquals(hoth, destroyer.getAtLocation());
                boolean reduced = ship.equals("1_302") || !id.endsWith("o");
                assertEquals(id + " " + ship, 12 - Math.round(destroyer.getBlueprint().getDeployCost()) + (reduced ? 1 : 0), scn.GetDSForcePileCount());
            }
        }
    }

    @Test
    public void DeathSquadronPrintedTextIsImmuneToRieekanAndCanceledIfOpponentControlsTheSystem() {
        for (String id : new String[]{"1104_34o", "1104_34"}) {
            var scn = scenario("D:squadron=" + id, "D:hoth=3_143", "L:rieekan=3_10", "L:xwing=1_146");
            var squadron = scn.GetDSCard("squadron");
            var hoth = scn.GetDSCard("hoth");
            scn.StartGame();
            scn.MoveLocationToTable(hoth);
            scn.AttachCardsTo(hoth, squadron);
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("rieekan"));
            scn.SkipToLSTurn(Phase.CONTROL);
            assertEquals(id, !id.endsWith("o"), scn.LSCardActionAvailable(scn.GetLSCard("rieekan"), "Cancel"));
            scn.MoveCardsToLocation(hoth, scn.GetLSCard("xwing"));
            scn.SkipToPhase(Phase.DEPLOY);
            assertEquals(Zone.LOST_PILE, zone(squadron));
        }
    }
}
