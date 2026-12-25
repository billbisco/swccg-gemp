package com.gempukku.swccgo.cards.set209.dark;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.DS;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.assertState;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.passUntil;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.start;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.step;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Lana Dobreed & Sacrifice as first printed (209_48o): the character whose forfeit it keeps may still satisfy
 * attrition.
 */
public class Card_209_048_TextStates_Tests {
    private static VirtualTableScenario attritionAfterPlaying(String id) {
        var scn = start("shooter=1_19 friend=1_21 saber=3_71", "combo=" + id + " target=1_194 other=1_168");
        var site = scn.GetLSStartingLocation();
        var target = scn.GetDSCard("target");
        scn.MoveCardsToLocation(site, scn.GetLSCard("shooter"), scn.GetLSCard("friend"), target, scn.GetDSCard("other"));
        scn.AttachCardsTo(scn.GetLSCard("shooter"), scn.GetLSCard("saber"));
        scn.MoveCardsToDSHand(scn.GetDSCard("combo"));
        scn.SkipToLSTurn();
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareLSDestiny(6);
        scn.PrepareLSDestiny(6);
        scn.LSUseCardAction(scn.GetLSCard("saber"), "Fire");
        scn.LSChooseCard(target);
        assertTrue(passUntil(scn, DS, scn.GetDSCard("combo"), "Prevent forfeit"));
        int force = scn.GetDSForcePileCount();
        int forfeit = scn.GetForfeit(target);
        scn.DSPlayCard(scn.GetDSCard("combo"), "Prevent forfeit");
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount());
        assertTrue(target.isHit());
        assertEquals(forfeit, scn.GetForfeit(target));
        scn.PassWeaponsSegmentActions();
        scn.PrepareLSDestiny(6);
        for (int i = 0; i < 40 && !scn.AwaitingDSAttritionPayment(); i++)
            step(scn);
        return scn;
    }

    private static boolean mayBeForfeitedToAttrition(String id) {
        var scn = attritionAfterPlaying(id);
        int attrition = scn.GetUnpaidDSAttrition();
        assertTrue(attrition > 0);
        scn.DSPayAttritionFromCardInPlay(scn.GetDSCard("target"));
        scn.PassAllResponses();
        //with the attrition satisfied and no battle damage left the battle is over
        return !scn.IsActiveBattle() || scn.GetUnpaidDSAttrition() < attrition;
    }

    @Test
    public void LanaDobreedAndSacrificePrintedTextLetsTheSavedCharacterSatisfyAttrition() {
        assertTrue(mayBeForfeitedToAttrition("209_48o"));
        assertFalse(mayBeForfeitedToAttrition("209_48"));
    }

    @Test
    public void LanaDobreedAndSacrificePrintedTextState() {
        var scn = start("", "combo=209_48o");
        assertState(scn.GetDSCard("combo").getBlueprint(), "209_48", "Printed", LocalDate.of(2018, 7, 6), "If your character is about to be hit, use 1 Force (free if by a [Permanent Weapon] weapon) to prevent its forfeit from being reduced for remainder of turn. OR Cancel Disarmed. [Immune to Sense.] OR Cancel a 'react.' OR During your move phase, target any or all of your characters at one site to 'transport' (relocate) to an exterior or battleground site. Draw destiny. Use that much Force to 'transport,' or place Interrupt in Lost Pile.");
    }
}
