package com.gempukku.swccgo.cards.set222.dark;

import com.gempukku.swccgo.cards.textstates.ModernTextStateTestBase;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Your Powers Are Weak, Old Man (V) (222_18): older texts.  */
public class Card_222_018_TextStates_Tests extends ModernTextStateTestBase {
    private VirtualTableScenario start(String id) {
        var scn = game(cards("obiwan", "1_21", "rey", "209_10", "trooper", "1_28", "clash", "5_38", "communing", "216_24", "luke", "1_19"), cards("weak", id, "vader", "1_168", "thrawn", "10_40", "st", "1_194"));
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("weak"));
        return scn;
    }

    @Test
    public void YourPowersAreWeakOldManPrintedText() {
        var weak = start("222_18o").GetDSCard("weak");
        assertTextState(weak, "222_18", "Printed", LocalDate.of(2023, 10, 1));
        assertGameText("If opponent just lost a battle, they lose 2 Force. OR During battle, if Obi-Wan is participating (or 'communing'), add one battle destiny; characters may not be 'revived' this turn. OR Cancel Clash Of Sabers targeting your Dark Jedi.", weak);
        assertEquals(CardSubtype.LOST, weak.getBlueprint().getCardSubtype());
    }

    @Test
    public void YourPowersAreWeakOldManPrintedMakesOpponentLoseTwoForceAfterLosingABattle() {
        var scn = start("222_18o");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("trooper"));
        ready(scn, DS, Phase.BATTLE, 3);
        scn.DSInitiateBattle(site);
        for (int i = 0; i < 80 && !offered(scn, DS, scn.GetDSCard("weak"), "lose 2 Force"); i++) step(scn);
        int lost = scn.GetLSLostPileCount();
        scn.DSPlayCard(scn.GetDSCard("weak"), "lose 2 Force");
        for (int i = 0; i < 20 && !scn.AwaitingLSForceLossPayment(); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.LSPayForceLossFromReserveDeck();
        assertEquals(lost + 2, scn.GetLSLostPileCount());
    }

    private boolean addsBattleDestiny(boolean obiWanInBattle, boolean communing) {
        var scn = start("222_18o");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard(obiWanInBattle ? "obiwan" : "luke"));
        if (communing) {
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("communing"));
            scn.StackCardsOn(scn.GetLSCard("communing"), scn.GetLSCard("obiwan"));
        }
        ready(scn, DS, Phase.BATTLE, 3);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        if (!scn.DSCardPlayAvailable(scn.GetDSCard("weak"), "Add one battle destiny")) return false;
        int before = scn.GetDSBattleDestinyCount();
        scn.DSPlayCard(scn.GetDSCard("weak"), "Add one battle destiny");
        scn.PassAllResponses();
        assertEquals(before + 1, scn.GetDSBattleDestinyCount());
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("weak"));
        return true;
    }

    @Test
    public void YourPowersAreWeakOldManPrintedAddsBattleDestinyIfObiWanInBattleOrCommuning() {
        assertTrue(addsBattleDestiny(true, false));
        assertTrue(addsBattleDestiny(false, true));
        assertFalse(addsBattleDestiny(false, false));
    }

    private boolean cancelsClashOfSabersTargeting(String id, String target) {
        var scn = start(id);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("rey"), scn.GetDSCard("vader"), scn.GetDSCard("thrawn"));
        scn.MoveCardsToLSHand(scn.GetLSCard("clash"));
        ready(scn, LS, Phase.CONTROL, 4);
        scn.LSPlayCard(scn.GetLSCard("clash"));
        scn.LSChooseCard(scn.GetDSCard(target));
        if (!offeredBefore(scn, DS, scn.GetDSCard("weak"), "", scn::AwaitingDSControlPhaseActions)) return false;
        scn.DSPlayCard(scn.GetDSCard("weak"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("clash"));
        return true;
    }

    @Test
    public void YourPowersAreWeakOldManPrintedCancelsClashOfSabersTargetingYourDarkJediOnly() {
        assertTrue(cancelsClashOfSabersTargeting("222_18o", "vader"));
        assertFalse(cancelsClashOfSabersTargeting("222_18o", "thrawn"));
        assertTrue(cancelsClashOfSabersTargeting("222_18", "thrawn"));
    }
}
