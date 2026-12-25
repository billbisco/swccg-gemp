package com.gempukku.swccgo.cards.set200.dark;

import com.gempukku.swccgo.cards.ModernTextStateSupport;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Fanfare (V): the first published text (200_95o) against today's card (200_95). */
public class Card_200_095_TextStates_Tests extends ModernTextStateSupport {
    private VirtualTableScenario start(String id) {
        var scn = table(cards("litw=8_57", "engage=4_30", "ice=3_34", "staging=9_36", "luke=1_19"), cards("shield=" + (id == null ? "200_95" : id), "immediate=2_127", "vader=1_168", "storm=1_194", "sand=6_148"));
        if (id != null) scn.MoveCardsToDSSideOfTable(scn.GetDSCard("shield"));
        return scn;
    }

    @Test
    public void FanfareOriginalText() {
        identity("200_95o", "Printed", "Plays on table. Cancels Order To Engage and Scramble. Once per game, may [upload] an Immediate Effect. While opponent occupies no battleground systems, Staging Areas is suspended. 'Missing' on Lost In The Wilderness is treated as 'landspeed = 0 for remainder of turn.'",
                Icon.DEFENSIVE_SHIELD, Icon.REFLECTIONS_III, Icon.VIRTUAL_DEFENSIVE_SHIELD);
    }

    @Test
    public void FanfareOriginalCancelsOrderToEngageButNotSandwhirl() {
        for (String id : List.of("200_95o", "200_95")) {
            var scn = start(id);
            scn.MoveCardsToDSSideOfTable(scn.GetLSCard("engage"));
            scn.SkipToPhase(Phase.DEPLOY);
            scn.AttachCardsTo(scn.GetDSStartingLocation(), scn.GetDSCard("sand"));
            stepUntil(scn, () -> scn.GetCurrentPhase() == Phase.BATTLE);
            assertFalse(scn.GetLSCard("engage").getZone().isInPlay());
            assertEquals(id.endsWith("o"), scn.GetDSCard("sand").getZone().isInPlay());
        }
    }

    private VirtualTableScenario wilderness(String id) {
        var scn = start(id);
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(scn.GetLSCard("litw"));
        stepTo(scn, DS, Phase.CONTROL);
        scn.DSForceDrainAt(site);
        passUntil(scn, LS, scn.GetLSCard("litw"), "Cancel Force drain");
        scn.PrepareLSDestiny(5);
        scn.LSPlayCard(scn.GetLSCard("litw"), "Cancel Force drain");
        settle(scn);
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("litw"));
        return scn;
    }

    @Test
    public void FanfareOriginalMakesLostInTheWildernessSetLandspeedToZeroInsteadOfMissing() {
        //test1: original; test2: no shield, missing; test3: today's card cancels the Interrupt
        var scn = wilderness("200_95o");
        assertFalse(scn.GetDSCard("vader").isMissing()); //test1
        assertEquals(0, querying(scn).getLandspeed(scn.gameState(), scn.GetDSCard("vader")), E);
        assertTrue(wilderness(null).GetDSCard("vader").isMissing()); //test2
        scn = wilderness("200_95");
        assertFalse(scn.GetDSCard("vader").isMissing()); //test3
        assertEquals(1, querying(scn).getLandspeed(scn.gameState(), scn.GetDSCard("vader")), E);
    }

    @Test
    public void FanfareOriginalTakesImmediateEffectIntoHand() {
        var scn = start("200_95o");
        stepTo(scn, DS, Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("immediate"));
        scn.DSUseCardAction(scn.GetDSCard("shield"), "Immediate Effect");
        pick(scn, DS, scn.GetDSCard("immediate"));
        settle(scn);
        assertInHand(scn.GetDSCard("immediate"));
    }
}
