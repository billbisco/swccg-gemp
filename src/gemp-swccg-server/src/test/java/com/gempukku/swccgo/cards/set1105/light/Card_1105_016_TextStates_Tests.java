package com.gempukku.swccgo.cards.set1105.light;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import org.junit.Test;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.zone;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.again;
import static org.junit.Assert.assertEquals;

/** Polarized Negative Power Coupling (V), printed text of the slip: every Used Interrupt is stacked. */
public class Card_1105_016_TextStates_Tests {
    @Test
    public void PolarizedNegativePowerCouplingPrintedTextStacksEachUsedInterruptOfEitherPlayerWithoutChoice() {
        for (String id : new String[]{"1105_16o", "1105_16"}) {
            var scn = scenario("L:polarized=" + id, "L:own=4_54", "D:crew=1_266");
            var polarized = scn.GetLSCard("polarized");
            var crew = scn.GetDSCard("crew");
            scn.StartGame();
            scn.MoveCardsToLSSideOfTable(polarized);
            scn.MoveCardsToDSHand(crew);
            scn.MoveCardsToLSHand(scn.GetLSCard("own"));
            scn.SkipToPhase(Phase.CONTROL);
            scn.DSPlayCard(crew);
            // Light Side passes every choice
            stepUntil(scn, () -> crew.getZone() == Zone.STACKED || zone(crew) == Zone.USED_PILE);
            boolean original = id.endsWith("o");
            assertEquals(id, original, scn.IsStackedOn(polarized, crew));
            if (original) {
                scn.SkipToLSTurn(Phase.CONTROL);
                int force = scn.GetLSForcePileCount();
                scn.LSUseCardAction(polarized, "Place a card here in Used Pile");
                again(scn, scn.LS);
                assertEquals(force - 2, scn.GetLSForcePileCount());
                assertEquals(Zone.USED_PILE, zone(crew));
                assertEquals(scn.DS, crew.getOwner());
            }
        }
    }

    @Test
    public void PolarizedNegativePowerCouplingPrintedTextStacksYourOwnUsedInterruptToo() {
        for (String id : new String[]{"1105_16o", "1105_16"}) {
            var scn = scenario("L:polarized=" + id, "L:stew=4_72", "L:x=1_28", "D:x=1_194");
            var polarized = scn.GetLSCard("polarized");
            var stew = scn.GetLSCard("stew");
            scn.StartGame();
            scn.MoveCardsToLSSideOfTable(polarized);
            scn.MoveCardsToLSHand(stew, scn.GetLSCard("x"));
            scn.SkipToPhase(Phase.CONTROL);
            scn.DSPass();
            scn.LSPlayCard(stew);
            stepUntil(scn, () -> stew.getZone() == Zone.STACKED || zone(stew) == Zone.USED_PILE);
            assertEquals(id, id.endsWith("o"), scn.IsStackedOn(polarized, stew));
        }
    }
}
