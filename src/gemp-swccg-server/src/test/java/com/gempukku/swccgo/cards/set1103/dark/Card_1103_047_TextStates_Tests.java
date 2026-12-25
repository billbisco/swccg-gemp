package com.gempukku.swccgo.cards.set1103.dark;

import com.gempukku.swccgo.common.Phase;
import org.junit.Test;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.toPhase;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.again;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.selectable;
import static org.junit.Assert.assertEquals;

/** Tarkin (V), printed text of the slip: On The Edge retrieval -2; no spies of either player to Death Star. */
public class Card_1103_047_TextStates_Tests {
    @Test
    public void TarkinPrintedTextSubtractsTwoFromForceRetrievedFromOnTheEdge() {
        for (String id : new String[]{"1103_47o", "1103_47"}) {
            var scn = scenario("D:tarkin=" + id, "L:edge=1_101", "L:luke=1_19", "L:l1=1_28", "L:l2=1_28", "L:l3=1_28", "L:l4=1_28", "L:l5=1_28");
            var edge = scn.GetLSCard("edge");
            var luke = scn.GetLSCard("luke");
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("tarkin"));
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke);
            scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("l1"), scn.GetLSCard("l2"), scn.GetLSCard("l3"), scn.GetLSCard("l4"), scn.GetLSCard("l5"));
            scn.MoveCardsToLSHand(edge);
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.PrepareLSDestiny(6);
            scn.LSPlayCard(edge);
            stepUntil(scn, () -> selectable(scn, scn.LS, luke));
            scn.LSChooseCard(luke);
            stepUntil(scn, () -> scn.LSDecisionAvailable("Choose a number") || scn.LSDecisionAvailable("number"));
            scn.LSDecided(4);
            again(scn, scn.LS);
            assertEquals(scn.GetLSStartingLocation(), luke.getAtLocation());
            assertEquals(id, id.endsWith("o") ? 3 : 1, scn.GetLSLostPile().stream().filter(card -> card.getBlueprintId(true).equals("1_28")).count());
            // from another card nothing is subtracted
            assertEquals(4, scn.game().getModifiersQuerying().getForceToRetrieve(scn.gameState(), scn.LS, luke, 4), 0.001);
        }
    }

    @Test
    public void TarkinPrintedTextStopsYourOwnSpiesFromDeployingToDeathStarToo() {
        for (String id : new String[]{"1103_47o", "1103_47"}) {
            var scn = scenario("D:tarkin=" + id, "D:garindan=1_177", "D:detention=1_284", "L:x=1_28");
            var garindan = scn.GetDSCard("garindan");
            var detention = scn.GetDSCard("detention");
            scn.StartGame();
            assertEquals(id, id.endsWith("o") ? 5 : 4, scn.GetPower(scn.GetDSCard("tarkin")));
            assertEquals(id, id.endsWith("o") ? 3 : 4, scn.GetDeployCost(scn.GetDSCard("tarkin")));
            scn.MoveLocationToTable(detention);
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("tarkin"));
            scn.MoveCardsToDSHand(garindan);
            toPhase(scn, scn.DS, Phase.DEPLOY, 6);
            scn.DSPlayCard(garindan);
            stepUntil(scn, () -> selectable(scn, scn.DS, scn.GetDSStartingLocation()));
            assertEquals(id, !id.endsWith("o"), selectable(scn, scn.DS, detention));
        }
    }
}
