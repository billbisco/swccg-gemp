package com.gempukku.swccgo.cards.set208.dark;

import com.gempukku.swccgo.common.Phase;
import org.junit.Test;

import java.util.Map;

import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.assertTextState;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.offeredBefore;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.start;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.step;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.stepUntil;
import static org.junit.Assert.assertEquals;

/**
 * Lord Maul With Lightsaber (Virtual Set 8): 208_34o, the first printing (30 November 2017 to 12 May 2020).
 */
public class Card_208_034_TextStates_Tests {
    @Test
    public void LordMaulWithLightsaberPrintedText() {
        assertTextState("208_34o", "During battle with a Jedi (unless Obi-Wan here), your battle and weapon destiny draws are +1. Permanent weapon is •Maul's Lightsaber (may target a character for free; draw two destiny; target hit, and its forfeit = 0, if total destiny > defense value).",
                "Printed", "2017-11-30", "2020-05-12");
    }

    /** Dark Side's battle destiny total with one destiny of 3 in battle against the character. */
    private static int battleDestiny(String id, String opponent, boolean obiWan) {
        var scn = start(Map.of("opponent", opponent, "obiwan", "1_21"), Map.of("maul", id));
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("maul"), scn.GetLSCard("opponent"));
        if (obiWan)
            scn.MoveCardsToLocation(site, scn.GetLSCard("obiwan"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.SkipToPowerSegment();
        scn.PrepareDSDestiny(3);
        int best = 0;
        for (int i = 0; i < 60 && scn.IsActiveBattle() && !scn.IsReachedDamageSegment(); ++i) {
            step(scn);
            if (scn.IsActiveBattle())
                best = Math.max(best, scn.GetDSTotalDestiny());
        }
        return best;
    }

    @Test
    public void LordMaulWithLightsaberPrintedAddsToBattleDestinyOnlyAgainstAJedi() {
        //test1: with Yoda; test2: with Han; test3: with Obi-Wan here; the current card always adds 1
        assertEquals(4, battleDestiny("208_34o", "4_2", false)); //test1
        assertEquals(3, battleDestiny("208_34o", "1_11", false)); //test2
        assertEquals(3, battleDestiny("208_34o", "4_2", true)); //test3
        assertEquals(4, battleDestiny("208_34", "1_11", false));
    }

    @Test
    public void LordMaulWithLightsaberPrintedAddsToEachWeaponDestinyAgainstAJedi() {
        //two destinies of 3: 6 < Yoda's defense value 7 < 8
        for (String id : new String[]{"208_34o", "208_34"}) {
            var scn = start(Map.of("yoda", "4_2"), Map.of("maul", id));
            var site = scn.GetDSStartingLocation();
            scn.MoveCardsToLocation(site, scn.GetDSCard("maul"), scn.GetLSCard("yoda"));
            assertEquals(7, scn.GetDefense(scn.GetLSCard("yoda")));
            scn.SkipToPhase(Phase.BATTLE);
            scn.DSStartBattleAndSkipToWeaponsSegment(site);
            scn.PrepareDSDestiny(3);
            scn.PrepareDSDestiny(3);
            scn.DSUseCardAction(scn.GetDSCard("maul"), "Fire");
            scn.DSChooseCard(scn.GetLSCard("yoda"));
            stepUntil(scn, scn::AwaitingLSWeaponsSegmentActions);
            assertEquals(id, id.equals("208_34o"), scn.GetLSCard("yoda").isHit());
        }
    }

    @Test
    public void LordMaulWithLightsaberPrintedDoesNotAddToForceDrain() {
        for (String id : new String[]{"208_34o", "208_34"}) {
            var scn = start(Map.of(), Map.of("maul", id));
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("maul"));
            scn.SkipToPhase(Phase.CONTROL);
            scn.DSForceDrainAt(scn.GetDSStartingLocation());
            assertEquals(id, id.equals("208_34"), offeredBefore(scn, scn.DS, scn.GetDSCard("maul"), "Add 1 to Force drain", scn::AwaitingLSControlPhaseActions));
        }
    }
}
