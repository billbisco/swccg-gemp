package com.gempukku.swccgo.cards.set1105.dark;

import com.gempukku.swccgo.common.Phase;
import org.junit.Test;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Punishing One (V), printed text of the slip: adds the printed power of an opponent's starfighter to attrition. */
public class Card_1105_046_TextStates_Tests {
    @Test
    public void PunishingOnePrintedTextAddsPrintedPowerOfAnOpponentsStarfighterOncePerBattleWithDengarPiloting() {
        for (boolean dengarPiloting : new boolean[]{true, false}) {
            for (String starfighter : new String[]{"1_146", "2_70"}) {
                var scn = scenario("D:punishing=1105_46o", "D:dengar=1220_10", "D:other=1220_19", "D:tatooine=1_289", "L:ship=" + starfighter, "L:luke=1_19");
                var punishing = scn.GetDSCard("punishing");
                var ship = scn.GetLSCard("ship");
                var tatooine = scn.GetDSCard("tatooine");
                scn.StartGame();
                scn.MoveLocationToTable(tatooine);
                scn.MoveCardsToLocation(tatooine, punishing, ship);
                scn.BoardAsPilot(punishing, scn.GetDSCard(dengarPiloting ? "dengar" : "other"));
                scn.BoardAsPilot(ship, scn.GetLSCard("luke"));
                int x = Math.round(ship.getBlueprint().getPower());
                assertEquals(dengarPiloting ? x : 0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), punishing), 0.001);
                scn.SkipToPhase(Phase.BATTLE);
                scn.DSInitiateBattle(tatooine);
                stepUntil(scn, () -> scn.AwaitingDSWeaponsSegmentActions());
                assertEquals(dengarPiloting, scn.DSCardActionAvailable(punishing, "Add " + x + " to attrition"));
                if (dengarPiloting) {
                    scn.DSUseCardAction(punishing, "Add " + x + " to attrition");
                    stepUntil(scn, () -> scn.AwaitingDSWeaponsSegmentActions());
                    assertFalse("once per battle", scn.DSCardActionAvailable(punishing, "to attrition"));
                    scn.PrepareDSDestiny(0);
                    scn.SkipToDamageSegment(true);
                    assertEquals(x, scn.GetUnpaidLSAttrition());
                }
            }
        }
    }
}
