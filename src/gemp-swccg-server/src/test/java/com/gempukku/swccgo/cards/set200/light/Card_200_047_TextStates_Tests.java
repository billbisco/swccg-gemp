package com.gempukku.swccgo.cards.set200.light;

import com.gempukku.swccgo.cards.ModernTextStateSupport;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Wokling (V): the first published text (200_47o) and its first errata (200_47o1) against today's card (200_47). */
public class Card_200_047_TextStates_Tests extends ModernTextStateSupport {
    private VirtualTableScenario start(String id, boolean throneRoom) {
        var scn = table(cards("wokling=" + id, "throne=1_138", "beggar=1_44", "luke=1_5"), cards("storm=1_194"));
        if (throneRoom) scn.MoveLocationToTable(scn.GetLSCard("throne"));
        return scn;
    }

    @Test
    public void WoklingOlderTexts() {
        String shared = "Your total Force generation is +1. Once per game, may use 3 Force to [upload] an Effect that has no deploy cost and deploys on another card. May place this Effect out of play to retrieve 1 Force. [Immune to Alter.]";
        identity("200_47o", "Printed", "Deploy on table. " + shared, Icon.EFFECT, Icon.ENDOR, Icon.VIRTUAL_SET_0);
        identity("200_47o1", "PC-E1", "Unless Massassi Throne Room on table, deploy on table. " + shared, Icon.EFFECT, Icon.ENDOR, Icon.VIRTUAL_SET_0);
    }

    @Test
    public void WoklingOriginalDeploysWithMassassiThroneRoomOnTableFirstErrataDoesNot() {
        for (boolean throneRoom : new boolean[]{true, false}) {
            for (String id : List.of("200_47o", "200_47o1", "200_47")) {
                var scn = start(id, throneRoom);
                scn.MoveCardsToLSHand(scn.GetLSCard("wokling"));
                scn.SkipToLSTurn(Phase.DEPLOY);
                assertEquals(!throneRoom || id.equals("200_47o"), scn.LSDeployAvailable(scn.GetLSCard("wokling")));
            }
        }
    }

    private float generation(String id, boolean onTable) {
        var scn = start(id, true);
        if (onTable) scn.MoveCardsToLSSideOfTable(scn.GetLSCard("wokling"));
        return querying(scn).getTotalForceGeneration(scn.gameState(), LS);
    }

    @Test
    public void WoklingOlderTextsAddOneToTotalForceGeneration() {
        float plain = generation("200_47o", false);
        assertEquals(plain + 1, generation("200_47o", true), E);
        assertEquals(plain + 1, generation("200_47o1", true), E);
    }

    @Test
    public void WoklingOlderTextsTakeAnEffectAndRetrieveForce() {
        for (String id : List.of("200_47o", "200_47o1")) {
            var scn = start(id, false);
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("wokling"));
            scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("luke"));
            stepTo(scn, LS, Phase.CONTROL);
            scn.EnsureLSForcePile(4);
            assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("wokling"), "Take an Effect"));
            scn.LSUseCardAction(scn.GetLSCard("wokling"), "Place out of play to retrieve 1 Force");
            settle(scn);
            assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("wokling"));
            assertEquals(0, scn.GetLSLostPileCount());
        }
    }
}
