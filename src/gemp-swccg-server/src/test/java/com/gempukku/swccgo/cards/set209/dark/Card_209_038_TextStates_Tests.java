package com.gempukku.swccgo.cards.set209.dark;

import com.gempukku.swccgo.common.Phase;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.LS;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.assertState;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.passUntil;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.start;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.step;
import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Lieutenant Venka (V) as first printed (209_38o): the Imperial only has to be at the site of the battle you won,
 * not in the battle.
 */
public class Card_209_038_TextStates_Tests {
    private static int forceLost(String venka, boolean imperialExcluded, boolean imperialThere) {
        var scn = start("jawa=1_12 blast=2_45", "venka=" + venka + " isd=1_302 fear=1_216 tatooine=1_289 cantina=1_290 vader=1_168 raider1=1_196 raider2=1_196");
        var site = scn.GetDSCard("cantina");
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveLocationToTable(site);
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("isd"));
        scn.BoardAsPassenger(scn.GetDSCard("isd"), scn.GetDSCard("venka"));
        scn.AttachCardsTo(scn.GetDSCard("isd"), scn.GetDSCard("fear"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("raider1"), scn.GetDSCard("raider2"), scn.GetLSCard("jawa"));
        if (imperialThere)
            scn.MoveCardsToLocation(site, scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(scn.GetLSCard("blast"));
        scn.LSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        if (imperialExcluded) {
            assertTrue(passUntil(scn, LS, scn.GetLSCard("blast"), ""));
            scn.LSPlayCard(scn.GetLSCard("blast"));
            scn.PassAllResponses();
            assertFalse(scn.IsParticipatingInBattle(scn.GetDSCard("vader")));
        }
        boolean made = false;
        for (int i = 0; i < 120 && scn.IsActiveBattle(); i++) {
            String decider = scn.GetDecidingPlayer();
            made |= scn.GetAwaitingDecision(decider).getText().startsWith("Choose Force to lose") && !scn.GetAwaitingDecision(decider).getText().contains("card from battle");
            step(scn);
        }
        assertAtLocation(site, scn.GetDSCard("raider1"));
        return made ? 2 : 0;
    }

    @Test
    public void LieutenantVenkaPrintedTextNeedsAnImperialAtTheSiteNotInTheBattle() {
        //test1: Vader is excluded from the battle that two Tusken Raiders win; test2: Vader wins it; test3: no Imperial there
        assertEquals(2, forceLost("209_38o", true, true)); //test1
        assertEquals(0, forceLost("209_38", true, true));
        assertEquals(2, forceLost("209_38o", false, true)); //test2
        assertEquals(2, forceLost("209_38", false, true));
        assertEquals(0, forceLost("209_38o", false, false)); //test3
    }

    @Test
    public void LieutenantVenkaPrintedTextState() {
        var scn = start("", "venka=209_38o");
        assertState(scn.GetDSCard("venka").getBlueprint(), "209_38", "Printed", LocalDate.of(2018, 7, 6), "Deploys -1 to Executor. While aboard a capital starship, adds 1 to armor and its defense value may not be reduced. While Fear Will Keep Them In Line here, when you win a battle at a related site where you have an Imperial, opponent loses 2 Force.");
    }
}
