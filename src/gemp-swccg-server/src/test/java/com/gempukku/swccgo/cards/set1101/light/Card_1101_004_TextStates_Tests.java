package com.gempukku.swccgo.cards.set1101.light;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import org.junit.Test;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.settle;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.zone;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.again;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Han's Heavy Blaster Pistol (V), printed text of the slip: targets characters only. */
public class Card_1101_004_TextStates_Tests {
    @Test
    public void HansHeavyBlasterPistolPrintedTextMayNotTargetACreature() {
        for (String id : new String[]{"1101_4o", "1101_4"}) {
            var scn = scenario("L:blaster=" + id, "L:han=1_11", "D:mynock=4_110");
            var blaster = scn.GetLSCard("blaster");
            var site = scn.GetDSStartingLocation();
            scn.StartGame();
            scn.MoveCardsToLocation(site, scn.GetLSCard("han"), scn.GetDSCard("mynock"));
            scn.AttachCardsTo(scn.GetLSCard("han"), blaster);
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.LSUseCardAction(site, "attack");
            settle(scn);
            assertEquals(scn.LS, scn.GetDecidingPlayer());
            assertEquals(id, !id.endsWith("o"), scn.LSCardActionAvailable(blaster, "Fire"));
        }
    }

    @Test
    public void HansHeavyBlasterPistolPrintedTextFiresAtACharacterInControlPhaseForOneForce() {
        var scn = scenario("L:blaster=1101_4o", "L:han=1_11", "D:trooper=1_194");
        var blaster = scn.GetLSCard("blaster");
        var trooper = scn.GetDSCard("trooper");
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("han"), trooper);
        scn.AttachCardsTo(scn.GetLSCard("han"), blaster);
        scn.SkipToLSTurn(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        int life = scn.GetDSLifeForceRemaining();
        scn.PrepareLSDestiny(5);
        scn.LSUseCardAction(blaster, "Fire during control phase");
        stepUntil(scn, () -> trooper.isHit() || zone(trooper) == Zone.LOST_PILE);
        again(scn, scn.LS);
        assertEquals(force - 1, scn.GetLSForcePileCount());
        assertEquals(life - 1, scn.GetDSLifeForceRemaining());
        assertFalse(scn.LSCardActionAvailable(blaster, "Fire during control phase"));
    }
}
