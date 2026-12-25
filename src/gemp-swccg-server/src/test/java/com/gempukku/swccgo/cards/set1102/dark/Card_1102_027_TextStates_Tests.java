package com.gempukku.swccgo.cards.set1102.dark;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import org.junit.Test;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.zone;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.toPhase;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.selectable;
import static org.junit.Assert.assertEquals;

/** Bantha (V), printed text of the slip: takes a Bantha Herd into hand. */
public class Card_1102_027_TextStates_Tests {
    @Test
    public void BanthaPrintedTextGoesToUsedPileToTakeABanthaHerdIntoHandAnyTimeInYourTurn() {
        for (Phase phase : new Phase[]{Phase.CONTROL, Phase.DEPLOY, Phase.MOVE}) {
            for (String id : new String[]{"1102_27o", "1102_27"}) {
                var scn = scenario("D:bantha=" + id, "D:herd=7_221", "D:site=1_294", "L:x=1_28");
                var bantha = scn.GetDSCard("bantha");
                var herd = scn.GetDSCard("herd");
                scn.StartGame();
                scn.MoveLocationToTable(scn.GetDSCard("site"));
                scn.MoveCardsToLocation(scn.GetDSCard("site"), bantha);
                scn.MoveCardsToTopOfDSReserveDeck(herd);
                toPhase(scn, scn.DS, phase, 3);
                boolean original = id.endsWith("o");
                assertEquals(id + " " + phase, original, scn.DSCardActionAvailable(bantha, "Take Bantha Herd into hand"));
                if (original) {
                    scn.MoveCardsToTopOfDSReserveDeck(herd);
                    scn.DSUseCardAction(bantha, "Take Bantha Herd into hand");
                    stepUntil(scn, () -> selectable(scn, scn.DS, herd));
                    scn.DSChooseCard(herd);
                    stepUntil(scn, () -> herd.getZone() == Zone.HAND);
                    assertEquals(Zone.USED_PILE, zone(bantha));
                }
            }
        }
    }

    @Test
    public void BanthaPrintedTextRaisesTuskenRaidersPresentNotThoseInsideASandcrawler() {
        for (String id : new String[]{"1102_27o", "1102_27"}) {
            var scn = scenario("D:bantha=" + id, "D:tusken=1_196", "D:crawler=1_309", "D:site=1_294", "L:x=1_28");
            var tusken = scn.GetDSCard("tusken");
            var site = scn.GetDSCard("site");
            scn.StartGame();
            scn.MoveLocationToTable(site);
            scn.MoveCardsToLocation(site, scn.GetDSCard("bantha"), tusken, scn.GetDSCard("crawler"));
            assertEquals(2, scn.GetPower(tusken));
            scn.BoardAsPassenger(scn.GetDSCard("crawler"), tusken);
            assertEquals(id, id.endsWith("o") ? 1 : 2, scn.GetPower(tusken));
        }
    }
}
