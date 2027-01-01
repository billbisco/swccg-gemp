package com.gempukku.swccgo.cards.set221.light;

import com.gempukku.swccgo.cards.textstates.ModernTextStateTestBase;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Either Way, You Win (V) (221_57): older texts.  */
public class Card_221_057_TextStates_Tests extends ModernTextStateTestBase {
    private VirtualTableScenario start() {
        var scn = game(cards("win", "221_57o", "win2", "221_57o", "quigon", "11_10", "credits", "221_56", "junkyard", "12_87", "luke", "1_19", "saber", "1_155", "blaster", "1_152", "credit1", "1_28", "credit2", "1_28", "han", "1_11"),
                cards("maul", "14_77", "thrawn", "10_40", "away", "10_45", "watto", "11_65"));
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("junkyard"));
        scn.MoveCardsToLSHand(scn.GetLSCard("win"));
        return scn;
    }

    @Test
    public void EitherWayYouWinPrintedText() {
        var win = start().GetLSCard("win");
        assertTextState(win, "221_57", "Printed", LocalDate.of(2023, 6, 18));
        assertGameText("If [Tatooine] or [Coruscant] Qui-Gon in battle, he is power +1 for each 'credit.' OR Once per game, if a battle just initiated at Watto's Junkyard involving Qui-Gon, target a character. Lightsabers may not be fired this battle. Unless target is Watto or a Dark Jedi, cancel target's game text.", win);
    }

    @Test
    public void EitherWayYouWinPrintedAddsOneToQuiGonsPowerForEachCredit() {
        var scn = start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("credits"));
        scn.StackCardsFaceDownOn(scn.GetLSCard("credits"), scn.GetLSCard("credit1"), scn.GetLSCard("credit2"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("quigon"), scn.GetDSCard("thrawn"));
        ready(scn, LS, Phase.BATTLE, 3);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        int power = scn.GetPower(scn.GetLSCard("quigon"));
        scn.LSPlayCard(scn.GetLSCard("win"));
        scn.PassAllResponses();
        assertEquals(power + 2, scn.GetPower(scn.GetLSCard("quigon")));
    }

    private VirtualTableScenario battleAtJunkyard(String target) {
        var scn = start();
        var site = scn.GetLSCard("junkyard");
        scn.MoveCardsToLocation(site, scn.GetLSCard("quigon"), scn.GetLSCard("luke"), scn.GetLSCard("han"), scn.GetDSCard("maul"), scn.GetDSCard("thrawn"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("away"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("saber"));
        scn.AttachCardsTo(scn.GetLSCard("han"), scn.GetLSCard("blaster"));
        ready(scn, LS, Phase.BATTLE, 5);
        scn.LSInitiateBattle(site);
        for (int i = 0; i < 10 && !offered(scn, LS, scn.GetLSCard("win"), "Target character"); i++) step(scn);
        scn.LSPlayCard(scn.GetLSCard("win"), "Target character");
        scn.LSChooseCard(scn.GetDSCard(target));
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        return scn;
    }

    @Test
    public void EitherWayYouWinPrintedCancelsTargetsGameTextUnlessDarkJediAndStopsLightsabersOnly() {
        for (String target : List.of("thrawn", "maul", "away")) {
            var scn = battleAtJunkyard(target);
            assertEquals(target, !target.equals("maul"), scn.game().getModifiersQuerying().isGameTextCanceled(scn.gameState(), scn.GetDSCard(target)));
            assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("saber"), "Fire"));
            assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("blaster"), "Fire"));
        }
    }

    @Test
    public void EitherWayYouWinPrintedDoesNotPlayDefensiveShields() {
        var scn = start();
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("win")));
    }
}
