package com.gempukku.swccgo.cards.set200.light;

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

/** Don't Do That Again (V): the first published text (200_26o) and its first errata (200_26o1) against today's card (200_26). */
public class Card_200_026_TextStates_Tests extends ModernTextStateSupport {
    private VirtualTableScenario start(String id) {
        var scn = table(cards("immediate=9_44", "luke=1_19", "corellia=2_61", "shield=" + (id == null ? "200_26" : id)), cards("ice=3_104", "sand=6_148", "stomach=8_135", "comeback=3_126", "mob=9_129", "tie=1_304", "storm=1_194"));
        if (id != null) scn.MoveCardsToLSSideOfTable(scn.GetLSCard("shield"));
        return scn;
    }

    @Test
    public void DontDoThatAgainOlderTexts() {
        identity("200_26o", "Printed", "Plays on table. Once per game, may [upload] an Immediate Effect. While opponent occupies no battleground systems, Mobilization Points is suspended. 'Missing' on Always Thinking With Your Stomach is treated as 'landspeed = 0 for remainder of turn.'",
                Icon.DEFENSIVE_SHIELD, Icon.REFLECTIONS_III, Icon.EPISODE_I, Icon.VIRTUAL_DEFENSIVE_SHIELD);
        identity("200_26o1", "PC-E1", "Plays on table. Always Thinking With Your Stomach, Ice Storm, and Sandwhirl are canceled. Once per game, may [upload] an Immediate Effect. Unless opponent occupies a battleground system, Mobilization Points is suspended.",
                Icon.DEFENSIVE_SHIELD, Icon.REFLECTIONS_III, Icon.EPISODE_I, Icon.VIRTUAL_DEFENSIVE_SHIELD);
    }

    @Test
    public void DontDoThatAgainOriginalLeavesIceStormAndSandwhirlOnTable() {
        for (String id : List.of("200_26o", "200_26o1", "200_26")) {
            var scn = start(id);
            scn.SkipToPhase(Phase.DEPLOY);
            scn.AttachCardsTo(scn.GetLSStartingLocation(), scn.GetDSCard("ice"));
            scn.AttachCardsTo(scn.GetDSStartingLocation(), scn.GetDSCard("sand"));
            stepUntil(scn, () -> scn.GetCurrentPhase() == Phase.BATTLE);
            assertEquals(id.equals("200_26o"), scn.GetDSCard("ice").getZone().isInPlay());
            assertEquals(id.equals("200_26o"), scn.GetDSCard("sand").getZone().isInPlay());
        }
    }

    @Test
    public void DontDoThatAgainFirstErrataDoesNotCancelHeHasntComeBackYet() {
        for (String id : List.of("200_26o", "200_26o1", "200_26")) {
            var scn = start(id);
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
            scn.MoveCardsToDSHand(scn.GetDSCard("comeback"));
            scn.SkipToPhase(Phase.CONTROL);
            scn.PrepareDSDestiny(5);
            scn.DSPlayCard(scn.GetDSCard("comeback"));
            pick(scn, DS, scn.GetLSCard("luke"));
            settle(scn);
            assertEquals(!id.equals("200_26"), scn.GetLSCard("luke").isMissing());
        }
    }

    private VirtualTableScenario thinking(String id) {
        var scn = start(id);
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(scn.GetDSCard("stomach"));
        stepTo(scn, LS, Phase.CONTROL);
        scn.LSForceDrainAt(site);
        passUntil(scn, DS, scn.GetDSCard("stomach"), "Cancel Force drain");
        scn.PrepareDSDestiny(5);
        scn.DSPlayCard(scn.GetDSCard("stomach"), "Cancel Force drain");
        settle(scn);
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("stomach"));
        return scn;
    }

    @Test
    public void DontDoThatAgainOriginalMakesAlwaysThinkingWithYourStomachSetLandspeedToZeroInsteadOfMissing() {
        //test1: original; test2: no shield, missing; test3: first errata, the Interrupt is canceled
        var scn = thinking("200_26o");
        assertFalse(scn.GetLSCard("luke").isMissing()); //test1
        assertEquals(0, querying(scn).getLandspeed(scn.gameState(), scn.GetLSCard("luke")), E);
        assertTrue(thinking(null).GetLSCard("luke").isMissing()); //test2
        scn = thinking("200_26o1");
        assertFalse(scn.GetLSCard("luke").isMissing()); //test3
        assertEquals(1, querying(scn).getLandspeed(scn.gameState(), scn.GetLSCard("luke")), E);
    }

    @Test
    public void DontDoThatAgainOlderTextsTakeImmediateEffectOncePerGameAndSuspendMobilizationPoints() {
        for (String id : List.of("200_26o", "200_26o1")) {
            var scn = start(id);
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("mob"));
            scn.MoveLocationToTable(scn.GetLSCard("corellia"));
            stepTo(scn, LS, Phase.CONTROL);
            assertTrue(scn.GetDSCard("mob").isSuspended());
            scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("immediate"));
            scn.LSUseCardAction(scn.GetLSCard("shield"), "Immediate Effect");
            pick(scn, LS, scn.GetLSCard("immediate"));
            settle(scn);
            assertInHand(scn.GetLSCard("immediate"));
            scn.MoveCardsToLocation(scn.GetLSCard("corellia"), scn.GetDSCard("tie"));
            stepTo(scn, LS, Phase.DEPLOY);
            assertFalse(scn.GetDSCard("mob").isSuspended());
            stepTo(scn, DS, Phase.CONTROL);
            stepTo(scn, LS, Phase.CONTROL);
            assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("shield"), "Immediate Effect"));
        }
    }
}
