package com.gempukku.swccgo.cards;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.DS;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.LS;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.offered;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.passUntil;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.start;
import static org.junit.Assert.assertTrue;

/**
 * Odin Nesloor & First Aid and Lana Dobreed & Sacrifice: the [Immune to Sense] symbol is printed only after "Cancel
 * Disarmed." (2018 and 2021 card images), so the first option can be canceled with Sense.
 */
public class FirstAidSacrificeSenseTests {
    private void firstAidCanBeSensed(String id) {
        var scn = start("combo=" + id + " target=1_19 other=1_21", "shooter=1_168 friend=1_194 saber=208_59 sense=1_267");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("shooter"), scn.GetDSCard("friend"), scn.GetLSCard("target"), scn.GetLSCard("other"));
        scn.AttachCardsTo(scn.GetDSCard("shooter"), scn.GetDSCard("saber"));
        scn.MoveCardsToLSHand(scn.GetLSCard("combo"));
        scn.MoveCardsToDSHand(scn.GetDSCard("sense"));
        scn.SkipToDSTurn();
        scn.LSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureDSForcePile(4);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(6);
        scn.PrepareDSDestiny(6);
        scn.DSUseCardAction(scn.GetDSCard("saber"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("target"));
        assertTrue(passUntil(scn, LS, scn.GetLSCard("combo"), "Prevent forfeit"));
        scn.LSPlayCard(scn.GetLSCard("combo"), "Prevent forfeit");
        assertTrue(senseOffered(scn, DS));
    }

    private void sacrificeCanBeSensed(String id) {
        var scn = start("shooter=1_19 friend=1_21 saber=3_71 sense=1_109", "combo=" + id + " target=1_194 other=1_168");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("shooter"), scn.GetLSCard("friend"), scn.GetDSCard("target"), scn.GetDSCard("other"));
        scn.AttachCardsTo(scn.GetLSCard("shooter"), scn.GetLSCard("saber"));
        scn.MoveCardsToDSHand(scn.GetDSCard("combo"));
        scn.MoveCardsToLSHand(scn.GetLSCard("sense"));
        scn.SkipToLSTurn();
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureLSForcePile(4);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareLSDestiny(6);
        scn.PrepareLSDestiny(6);
        scn.LSUseCardAction(scn.GetLSCard("saber"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("target"));
        assertTrue(passUntil(scn, DS, scn.GetDSCard("combo"), "Prevent forfeit"));
        scn.DSPlayCard(scn.GetDSCard("combo"), "Prevent forfeit");
        assertTrue(senseOffered(scn, LS));
    }

    /** Passes only the responses to the Force used, so the interrupt can't resolve unnoticed. */
    private boolean senseOffered(VirtualTableScenario scn, String player) {
        var sense = player.equals(DS) ? scn.GetDSCard("sense") : scn.GetLSCard("sense");
        for (int i = 0; i < 8 && !offered(scn, player, sense, ""); i++) {
            String decider = scn.GetDecidingPlayer();
            if (scn.DecisionAvailable(decider, " action or Pass"))
                return false;
            scn.PlayerPass(decider);
        }
        return offered(scn, player, sense, "");
    }

    @Test
    public void FirstAidOptionOfTheLightCardCanBeSensed() {
        firstAidCanBeSensed("209_21");
        firstAidCanBeSensed("209_21o");
    }

    @Test
    public void SacrificeOptionOfTheDarkCardCanBeSensed() {
        sacrificeCanBeSensed("209_48");
        sacrificeCanBeSensed("209_48o");
    }
}
