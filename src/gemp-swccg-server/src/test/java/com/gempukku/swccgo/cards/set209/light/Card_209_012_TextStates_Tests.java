package com.gempukku.swccgo.cards.set209.light;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.DS;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.LS;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.assertState;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.finishBattle;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.offered;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.passUntil;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.start;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.step;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.stepTo;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Saw Gerrera as first printed (209_12o): once per game may lose the top card of Reserve Deck to cancel an
 * Interrupt that is not immune to Sense; does not cancel Trooper Assault by himself.
 */
public class Card_209_012_TextStates_Tests {
    private static VirtualTableScenario trooperAssault(String saw) {
        var scn = start("saw=" + saw + " luke=1_19", "st1=1_194 vader=1_168 assault=5_159 assault2=5_159");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("st1"), scn.GetDSCard("vader"), scn.GetLSCard("luke"), scn.GetLSCard("saw"));
        scn.MoveCardsToDSHand(scn.GetDSCard("assault"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        assertTrue(passUntil(scn, DS, scn.GetDSCard("assault"), ""));
        scn.DSPlayCard(scn.GetDSCard("assault"));
        return scn;
    }

    @Test
    public void SawGerreraPrintedTextState() {
        var scn = start("saw=209_12o", "");
        assertState(scn.GetLSCard("saw").getBlueprint(), "209_12", "Printed", LocalDate.of(2018, 7, 6), "Attrition against opponent is +1 here for each of their characters present. Opponent may not reduce your Force drains here. Once per game, if in battle with an Imperial or Rebel, may lose top card of Reserve Deck to cancel a non-[Immune to Sense] Interrupt.");
    }

    @Test
    public void SawGerreraPrintedTextCancelsAnInterruptForTheTopCardOfReserveDeckOncePerGame() {
        //test1: canceled, for 1 card of Reserve Deck; test2: once per game
        var scn = trooperAssault("209_12o");
        var saw = scn.GetLSCard("saw");
        assertTrue(offered(scn, LS, saw, "Cancel"));
        int reserve = scn.GetLSReserveDeckCount();
        int lost = scn.GetLSLostPileCount();
        scn.LSUseCardAction(saw, "Cancel");
        for (int i = 0; i < 12 && !scn.AwaitingDSWeaponsSegmentActions(); i++)
            step(scn);
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("assault")); //test1
        assertEquals(1, scn.GetPower(scn.GetDSCard("st1")));
        assertEquals(reserve - 1, scn.GetLSReserveDeckCount());
        assertEquals(lost + 1, scn.GetLSLostPileCount());
        finishBattle(scn);
        stepTo(scn, LS, Phase.CONTROL);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("st1"), scn.GetDSCard("vader"), scn.GetLSCard("luke"), saw);
        scn.MoveCardsToDSHand(scn.GetDSCard("assault2"));
        scn.EnsureDSForcePile(3);
        stepTo(scn, LS, Phase.BATTLE);
        scn.EnsureLSForcePile(3);
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        assertTrue(passUntil(scn, DS, scn.GetDSCard("assault2"), ""));
        scn.DSPlayCard(scn.GetDSCard("assault2"));
        assertFalse(offered(scn, LS, saw, "Cancel")); //test2
    }

    @Test
    public void SawGerreraPrintedTextDoesNotCancelTrooperAssaultByItself() {
        for (String saw : new String[]{"209_12", "209_12o"}) {
            var scn = trooperAssault(saw);
            for (int i = 0; i < 12 && !scn.AwaitingDSWeaponsSegmentActions(); i++)
                step(scn);
            assertEquals(saw, saw.equals("209_12") ? 1 : 3, scn.GetPower(scn.GetDSCard("st1")));
        }
    }
}
