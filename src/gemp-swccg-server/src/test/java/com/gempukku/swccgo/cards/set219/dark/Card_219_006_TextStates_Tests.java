package com.gempukku.swccgo.cards.set219.dark;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.LoseCardFromTableEffect;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.info;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.settle;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.offered;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.zone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;

/** Fennec Shand: original text (2022). */
public class Card_219_006_TextStates_Tests {
    @Test
    public void FennecShandOriginalText() {
        info("219_6o", "Printed", LocalDate.of(2022, 8, 10),
                "If you just initiated battle here, battle damage against you here this turn is canceled. Once per turn, may target opponent's non-'hit' character here. If Fennec on table when target lost this turn, opponent loses 1 Force.");
    }

    @Test
    public void FennecShandCancelsBattleDamageAgainstYouWhereYouInitiateBattle() {
        for (String id : new String[]{"219_6o", "219_6"}) {
            var scn = scenario("D:fennec=" + id, "L:luke=1_19", "L:han=1_11", "L:chewie=2_3");
            var site = scn.GetLSStartingLocation();
            scn.StartGame();
            scn.MoveCardsToLocation(site, scn.GetDSCard("fennec"), scn.GetLSCard("luke"), scn.GetLSCard("han"), scn.GetLSCard("chewie"));
            scn.SkipToPhase(Phase.BATTLE);
            scn.DSUseCardAction(site, "Initiate battle");
            stepUntil(scn, () -> scn.IsActiveBattle() && scn.IsAttritionCalculated());
            stepUntil(scn, () -> scn.IsReachedDamageSegment());
            assertEquals(id, !id.endsWith("o"), scn.GetUnpaidDSBattleDamage() > 0);
        }
    }

    @Test
    public void FennecShandDoesNotCancelBattleDamageWhenOpponentInitiates() {
        var scn = scenario("D:fennec=219_6o", "L:luke=1_19", "L:han=1_11", "L:chewie=2_3");
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("fennec"), scn.GetLSCard("luke"), scn.GetLSCard("han"), scn.GetLSCard("chewie"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseCardAction(site, "Initiate battle");
        stepUntil(scn, () -> scn.IsActiveBattle() && scn.IsReachedDamageSegment());
        assertTrue(scn.GetUnpaidDSBattleDamage() > 0);
    }

    @Test
    public void FennecShandTargetLostThisTurnMakesOpponentLoseOneForce() {
        var scn = scenario("D:fennec=219_6o", "L:luke=1_19", "L:han=1_11");
        var fennec = scn.GetDSCard("fennec");
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), fennec, luke, scn.GetLSCard("han"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(fennec, "Target character");
        scn.DSChooseCard(luke);
        stepUntil(scn, () -> scn.AwaitingLSControlPhaseActions());
        scn.LSPass();
        assertFalse(offered(scn, scn.DS, fennec, "Target character"));
        int life = scn.GetLSLifeForceRemaining();
        var action = new TopLevelGameTextAction(fennec, fennec.getCardId());
        scn.DSExecuteAdHocEffect(fennec, new LoseCardFromTableEffect(action, luke));
        stepUntil(scn, () -> scn.AwaitingLSForceLossPayment());
        scn.LSPayForceLossFromReserveDeck();
        settle(scn);
        assertEquals(life - 1, scn.GetLSLifeForceRemaining());
        assertEquals(Zone.LOST_PILE, zone(luke));
    }
}
