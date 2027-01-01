package com.gempukku.swccgo.cards.set219.light;

import com.gempukku.swccgo.cards.textstates.ModernTextStateTestBase;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Fenn Rau (219_35): older texts.  */
public class Card_219_035_TextStates_Tests extends ModernTextStateTestBase {
    private VirtualTableScenario start(String id) {
        var scn = game(cards("fenn", id, "bo", "217_30", "han", "1_11"), cards("vader", "1_168"));
        scn.StartGame();
        return scn;
    }

    @Test
    public void FennRauPrintedText() {
        var fenn = start("219_35o").GetLSCard("fenn");
        assertTextState(fenn, "219_35", "Printed", LocalDate.of(2022, 8, 10));
        assertGameText("[Pilot] 3. During battle, if another Mandalorian here, opponent's total power is -3. At the end of a battle here, may return Fenn Rau to hand to activate 2 Force (if Fenn Rau won a battle this turn, may also retrieve 1 Force).", fenn);
    }

    private int darkPower(String id, String companion) {
        var scn = start(id);
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("fenn"), scn.GetLSCard(companion), scn.GetDSCard("vader"));
        ready(scn, DS, Phase.BATTLE, 3);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        return scn.GetDSTotalPower();
    }

    @Test
    public void FennRauPrintedOpponentsTotalPowerMinusThreeWithAnotherMandalorian() {
        assertEquals(6 - 3, darkPower("219_35o", "bo"));
        assertEquals(6 - 2, darkPower("219_35", "bo"));
        assertEquals(6, darkPower("219_35o", "han"));
    }

    private boolean returnsToHandInBattle(VirtualTableScenario scn) {
        var site = scn.GetLSStartingLocation();
        var fenn = scn.GetLSCard("fenn");
        scn.MoveCardsToLocation(site, fenn, scn.GetDSCard("vader"));
        ready(scn, LS, Phase.BATTLE, 3);
        scn.LSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        if (!offered(scn, LS, fenn, "Activate 2 Force")) return false;
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(fenn, "Activate 2 Force");
        scn.PassAllResponses();
        assertInHand(fenn);
        assertEquals(force + 2, scn.GetLSForcePileCount());
        return true;
    }

    @Test
    public void FennRauPrintedReturnsToHandMoreThanOncePerGame() {
        for (String id : List.of("219_35o", "219_35")) {
            var scn = start(id);
            assertTrue(returnsToHandInBattle(scn));
            scn.SkipToDSTurn();
            assertEquals(id.equals("219_35o"), returnsToHandInBattle(scn));
        }
    }
}
