package com.gempukku.swccgo.cards.set218.dark;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.info;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.settle;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.offered;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.toPhase;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;

/** Crush The Rebellion (V): original text (2022). */
public class Card_218_009_TextStates_Tests {
    @Test
    public void CrushTheRebellionOriginalText() {
        info("218_9o", "Printed", LocalDate.of(2022, 4, 21),
                "If Visage Of The Emperor on table, deploy on table. At Mustafar, Devastator is deploy -3 and immune to attrition < 6. Once per turn, may [download] Devastator, Mustafar, or a private platform. [Immune to Alter.]");
    }

    @Test
    public void CrushTheRebellionDeploysWithVisageOfTheEmperor() {
        for (String id : new String[]{"218_9o", "218_9"}) {
            var scn = scenario("D:crush=" + id, "D:castle=209_50", "D:visage=213_16", "L:x=1_28");
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetDSCard("castle"));
            scn.MoveCardsToDSHand(scn.GetDSCard("crush"));
            scn.SkipToPhase(Phase.DEPLOY);
            assertFalse(id, scn.DSDeployAvailable(scn.GetDSCard("crush")));
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.AttachCardsTo(scn.GetDSCard("castle"), scn.GetDSCard("visage"));
            int turn = scn.GetDSTurnCount();
            stepUntil(scn, () -> scn.GetDSTurnCount() > turn && scn.AwaitingDSDeployPhaseActions());
            assertEquals(id, id.endsWith("o"), scn.DSDeployAvailable(scn.GetDSCard("crush")));
        }
    }

    @Test
    public void CrushTheRebellionDeploysMustafarThenDevastatorForLessThere() {
        var scn = scenario("D:crush=218_9o", "D:mustafar=210_39", "D:devastator=1_301", "D:platform=211_18", "L:x=1_28");
        var crush = scn.GetDSCard("crush");
        var devastator = scn.GetDSCard("devastator");
        var mustafar = scn.GetDSCard("mustafar");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(crush);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(mustafar, scn.GetDSCard("platform"));
        scn.DSUseCardAction(crush, "Deploy card from Reserve Deck");
        stepUntil(scn, () -> scn.DSHasCardChoiceAvailable(mustafar));
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSCard("platform")));
        scn.DSChooseCard(mustafar);
        stepUntil(scn, () -> scn.AwaitingLSDeployPhaseActions() || scn.AwaitingDSDeployPhaseActions());
        assertEquals(Zone.LOCATIONS, mustafar.getZone());
        assertFalse(offered(scn, scn.DS, crush, "Deploy card from Reserve Deck")); // once per turn
        scn.MoveCardsToDSHand(devastator);
        toPhase(scn, scn.DS, Phase.DEPLOY, 10);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(devastator);
        if (scn.DSHasCardChoiceAvailable(mustafar))
            scn.DSChooseCard(mustafar);
        settle(scn);
        assertEquals(mustafar, devastator.getAtLocation());
        assertEquals(force - 5, scn.GetDSForcePileCount());
        assertEquals(6, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), devastator), 0.001);
    }
}
