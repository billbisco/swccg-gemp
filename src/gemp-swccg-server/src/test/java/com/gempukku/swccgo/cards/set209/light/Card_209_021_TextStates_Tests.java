package com.gempukku.swccgo.cards.set209.light;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.LS;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.assertState;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.passUntil;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.start;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.step;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Odin Nesloor & First Aid as first printed (209_21o): the character whose forfeit it keeps may still satisfy
 * attrition.
 */
public class Card_209_021_TextStates_Tests {
    private static VirtualTableScenario attritionAfterPlaying(String id) {
        var scn = start("combo=" + id + " target=1_19 other=1_21", "shooter=1_168 friend=1_194 saber=208_59");
        var site = scn.GetDSStartingLocation();
        var target = scn.GetLSCard("target");
        scn.MoveCardsToLocation(site, scn.GetDSCard("shooter"), scn.GetDSCard("friend"), target, scn.GetLSCard("other"));
        scn.AttachCardsTo(scn.GetDSCard("shooter"), scn.GetDSCard("saber"));
        scn.MoveCardsToLSHand(scn.GetLSCard("combo"));
        scn.SkipToDSTurn();
        scn.LSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(6);
        scn.PrepareDSDestiny(6);
        scn.DSUseCardAction(scn.GetDSCard("saber"), "Fire");
        scn.DSChooseCard(target);
        assertTrue(passUntil(scn, LS, scn.GetLSCard("combo"), "Prevent forfeit"));
        int force = scn.GetLSForcePileCount();
        int forfeit = scn.GetForfeit(target);
        scn.LSPlayCard(scn.GetLSCard("combo"), "Prevent forfeit");
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
        assertTrue(target.isHit());
        assertEquals(forfeit, scn.GetForfeit(target));
        scn.PassWeaponsSegmentActions();
        scn.PrepareDSDestiny(6);
        for (int i = 0; i < 40 && !scn.AwaitingLSAttritionPayment(); i++)
            step(scn);
        return scn;
    }

    private static boolean mayBeForfeitedToAttrition(String id) {
        var scn = attritionAfterPlaying(id);
        int attrition = scn.GetUnpaidLSAttrition();
        assertTrue(attrition > 0);
        scn.LSPayAttritionFromCardInPlay(scn.GetLSCard("target"));
        scn.PassAllResponses();
        //with the attrition satisfied and no battle damage left the battle is over
        return !scn.IsActiveBattle() || scn.GetUnpaidLSAttrition() < attrition;
    }

    @Test
    public void OdinNesloorAndFirstAidPrintedTextLetsTheSavedCharacterSatisfyAttrition() {
        assertTrue(mayBeForfeitedToAttrition("209_21o"));
        assertFalse(mayBeForfeitedToAttrition("209_21"));
    }

    @Test
    public void OdinNesloorAndFirstAidPrintedTextState() {
        var scn = start("combo=209_21o", "");
        assertState(scn.GetLSCard("combo").getBlueprint(), "209_21", "Printed", LocalDate.of(2018, 7, 6), "If your character is about to be hit, use 1 Force (free if by a [Permanent Weapon] weapon) to prevent its forfeit from being reduced (and character is immune to Dr. Evazan) for remainder of turn. OR Cancel Disarmed. [Immune to Sense.] OR Cancel a 'react.' OR During your move phase, target any or all of your characters at one site to 'transport' (relocate) to an exterior or battleground site. Draw destiny. Use that much Force to 'transport,' or place Interrupt in Lost Pile.");
    }
}
