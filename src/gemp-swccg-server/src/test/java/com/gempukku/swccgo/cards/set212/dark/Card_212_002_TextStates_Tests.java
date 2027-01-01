package com.gempukku.swccgo.cards.set212.dark;

import com.gempukku.swccgo.common.Phase;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.info;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.settle;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.offered;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.toPhase;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.selectable;
import static org.junit.Assert.assertEquals;

/** Moff Gideon: original text (2020). */
public class Card_212_002_TextStates_Tests {
    @Test
    public void MoffGideonOriginalText() {
        info("212_2o", "Printed", LocalDate.of(2020, 5, 12),
                "[Pilot] 2. Rebels here (and at adjacent sites if your E-web blaster here) are power -1. When deployed, may [download] an E-web blaster or an Imperial stormtrooper for -3 Force.");
    }

    @Test
    public void MoffGideonDeploysAnEWebBlasterAnywhereForThreeForceLess() {
        for (String id : new String[]{"212_2o", "212_2"}) {
            var scn = scenario("D:gideon=" + id, "D:eweb=3_159", "D:sandy=1_194", "L:x=1_28");
            var gideon = scn.GetDSCard("gideon");
            var eweb = scn.GetDSCard("eweb");
            scn.StartGame();
            scn.MoveCardsToDSHand(gideon);
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("sandy"));
            toPhase(scn, scn.DS, Phase.DEPLOY, 8);
            scn.DSDeployCard(gideon);
            scn.DSChooseCard(scn.GetDSStartingLocation());
            stepUntil(scn, () -> offered(scn, scn.DS, gideon, "Deploy an E-web"));
            scn.MoveCardsToTopOfDSReserveDeck(eweb); // it may have been activated
            int force = scn.GetDSForcePileCount();
            scn.DSUseCardAction(gideon, "Deploy an E-web");
            stepUntil(scn, () -> scn.DSHasCardChoiceAvailable(eweb));
            scn.DSChooseCard(eweb);
            for (int i = 0; i < 4 && !scn.DSHasCardChoiceAvailable(scn.GetDSStartingLocation()) && !eweb.getZone().isInPlay(); ++i)
                scn.PlayerPass(scn.GetDecidingPlayer());
            boolean original = id.endsWith("o");
            assertEquals(id, original, selectable(scn, scn.DS, scn.GetLSStartingLocation()));
            if (original)
                scn.DSChooseCard(scn.GetLSStartingLocation());
            stepUntil(scn, () -> eweb.getZone().isInPlay());
            settle(scn);
            assertEquals(original ? scn.GetLSStartingLocation() : scn.GetDSStartingLocation(), scn.game().getModifiersQuerying().getLocationHere(scn.gameState(), eweb));
            assertEquals(id, force - (original ? 0 : 1), scn.GetDSForcePileCount());
        }
    }
}
