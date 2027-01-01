package com.gempukku.swccgo.cards.set223.dark;

import com.gempukku.swccgo.cards.textstates.ModernTextStateTestBase;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.time.LocalDate;
import java.util.List;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** The Empire's Back (V) (223_25): older texts.  */
public class Card_223_025_TextStates_Tests extends ModernTextStateTestBase {
    private VirtualTableScenario start() {
        var scn = game(cards("nabrun", "1_97", "luke", "1_19", "rl", "9_54"), cards("back", "223_25o", "back2", "223_25o", "order", "8_123", "oversee", "205_18", "xizor", "10_45", "tarkin", "1_179", "piett", "9_104", "st", "1_194", "bounty", "1_302"));
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("back"), scn.GetDSCard("back2"));
        return scn;
    }

    @Test
    public void TheEmpiresBackPrintedText() {
        var back = start().GetDSCard("back");
        assertTextState(back, "223_25", "Printed", LocalDate.of(2024, 7, 20));
        assertGameText("USED: [download] Empire's New Order or Overseeing It Personally. LOST: Once per game, choose: Place an opponent's just-played Interrupt out of play. OR If Xizor (or two Imperial leaders) in battle, re-circulate.", back);
        assertEquals(CardSubtype.USED_OR_LOST, back.getBlueprint().getCardSubtype());
    }

    @Test
    public void TheEmpiresBackPrintedDeploysEmpiresNewOrderFromReserveDeck() {
        var scn = start();
        ready(scn, DS, Phase.DEPLOY, 3);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("order"), scn.GetDSCard("bounty"));
        scn.DSPlayCard(scn.GetDSCard("back"), "Deploy a card");
        scn.PassAllResponses();
        assertTrue(mayChoose(scn, DS, scn.GetDSCard("order")));
        assertFalse(mayChoose(scn, DS, scn.GetDSCard("bounty")));
        scn.DSChooseCard(scn.GetDSCard("order"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("order"));
        assertInZone(Zone.USED_PILE, scn.GetDSCard("back"));
    }

    private VirtualTableScenario battle(String... dark) {
        var scn = start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"));
        for (String name : dark) scn.MoveCardsToLocation(site, scn.GetDSCard(name));
        ready(scn, DS, Phase.BATTLE, 3);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        return scn;
    }

    @Test
    public void TheEmpiresBackPrintedRecirculatesWithXizorOrTwoImperialLeadersInBattle() {
        assertFalse(battle("tarkin", "st").DSCardPlayAvailable(scnBack(battle("tarkin", "st")), "Re-circulate"));
        for (var scn : List.of(battle("xizor"), battle("tarkin", "piett"))) {
            assertTrue(scn.GetDSUsedPileCount() > 0);
            scn.DSPlayCard(scn.GetDSCard("back"), "Re-circulate");
            scn.PassAllResponses();
            assertEquals(0, scn.GetDSUsedPileCount());
            assertInZone(Zone.LOST_PILE, scn.GetDSCard("back"));
        }
    }

    private static PhysicalCardImpl scnBack(VirtualTableScenario scn) {
        return scn.GetDSCard("back");
    }

    @Test
    public void TheEmpiresBackPrintedPlacesJustPlayedInterruptOutOfPlayOncePerGame() {
        var scn = start();
        var rl = scn.GetLSCard("nabrun");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(rl);
        ready(scn, LS, Phase.MOVE, 6);
        scn.LSPlayCard(rl);
        for (int i = 0; i < 20 && !offered(scn, DS, scn.GetDSCard("back"), "out of play"); i++) {
            if (mayChoose(scn, LS, site)) scn.LSChooseCard(site);
            else if (mayChoose(scn, LS, scn.GetLSStartingLocation())) scn.LSChooseCard(scn.GetLSStartingLocation());
            else if (mayChoose(scn, LS, scn.GetLSCard("luke"))) scn.LSChooseCard(scn.GetLSCard("luke"));
            else step(scn);
        }
        scn.DSPlayCard(scn.GetDSCard("back"), "out of play");
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, rl);
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("back"));
        // the other Lost use shares the once per game limit
        scn.MoveCardsToLocation(site, scn.GetDSCard("xizor"), scn.GetLSCard("luke"));
        ready(scn, DS, Phase.BATTLE, 3);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("back2"), "Re-circulate"));
    }
}
