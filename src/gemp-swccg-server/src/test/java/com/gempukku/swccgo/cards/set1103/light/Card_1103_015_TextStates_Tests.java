package com.gempukku.swccgo.cards.set1103.light;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import org.junit.Test;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.offered;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.again;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Merc Sunlet (V), printed text of the slip: needs more cards in your Lost Pile than your opponent. */
public class Card_1103_015_TextStates_Tests {
    @Test
    public void MercSunletPrintedTextReducesForceLossOnlyWithMoreCardsInYourLostPile() {
        for (int opponentsLost = 0; opponentsLost < 2; ++opponentsLost) {
            for (String id : new String[]{"1103_15o", "1103_15"}) {
                var scn = scenario("L:merc=" + id, "L:junk=1_3", "D:trooper=1_194", "D:lost=1_177");
                var junk = scn.GetLSCard("junk");
                var site = scn.GetDSStartingLocation();
                scn.StartGame();
                scn.MoveCardsToLSSideOfTable(scn.GetLSCard("merc"));
                scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"));
                scn.MoveCardsToTopOfLSLostPile(junk);
                if (opponentsLost == 1)
                    scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("lost"));
                scn.EnsureLSForcePile(3);
                scn.SkipToPhase(Phase.CONTROL);
                int life = scn.GetLSLifeForceRemaining();
                scn.DSForceDrainAt(site);
                stepUntil(scn, () -> offered(scn, scn.LS, "Reduce Force loss") || scn.LSDecisionAvailable("Choose Force to lose"));
                boolean offered = opponentsLost == 0 || !id.endsWith("o");
                assertEquals(id + " " + opponentsLost, offered, offered(scn, scn.LS, "Reduce Force loss"));
                if (offered) {
                    scn.LSChooseAction("Reduce Force loss");
                    scn.LSDecided(1);
                    stepUntil(scn, () -> junk.getZone() == Zone.OUT_OF_PLAY);
                    again(scn, scn.DS);
                    assertEquals(life, scn.GetLSLifeForceRemaining());
                }
            }
        }
    }

    @Test
    public void MercSunletPrintedTextStopsYouFromPlayingOutOfCommission() {
        for (String id : new String[]{"1103_15o", "1103_15"}) {
            var scn = scenario("L:merc=" + id, "L:ooc=223_41", "D:x=1_194");
            var ooc = scn.GetLSCard("ooc");
            scn.StartGame();
            scn.MoveCardsToLSHand(ooc);
            scn.SkipToLSTurn(Phase.CONTROL);
            assertTrue(scn.LSCardPlayAvailable(ooc));
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("merc"));
            scn.SkipToPhase(Phase.DEPLOY);
            assertEquals(id, !id.endsWith("o"), scn.LSCardPlayAvailable(ooc));
        }
    }
}
