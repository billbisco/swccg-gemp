package com.gempukku.swccgo.cards.set210.light;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.modifiers.AddsBattleDestinyModifier;
import com.gempukku.swccgo.logic.modifiers.DeployCostModifier;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.info;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.offered;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** BoShek, Gritty Smuggler: original text (2019). */
public class Card_210_006_TextStates_Tests {
    @Test
    public void BoShekOriginalTextAndPrintedTitle() {
        var card = info("210_6o", "Printed", LocalDate.of(2019, 1, 7),
                "[Pilot] 3. BoShek's deploy cost may not be increased. During battle, may use 1 Force to subtract 1 from opponent's just drawn destiny or cancel an attempt to cancel and redraw a destiny. Immune to attrition < 3.");
        assertEquals("BoShek, Gritty Smuggler", card.getTitle());
        assertEquals("BoShek", card.getDisplayTitle());
    }

    @Test
    public void BoShekSubtractsFromEachDestinyDrawnByOpponent() {
        for (String id : new String[]{"210_6o", "210_6"}) {
            var scn = scenario("L:boshek=" + id, "L:luke=1_19", "D:vader=1_168", "D:tarkin=1_171");
            var boshek = scn.GetLSCard("boshek");
            var site = scn.GetLSStartingLocation();
            scn.StartGame();
            scn.MoveCardsToLocation(site, boshek, scn.GetLSCard("luke"), scn.GetDSCard("vader"), scn.GetDSCard("tarkin"));
            // Dark Side draws two battle destiny
            scn.ApplyAdHocModifier(new AddsBattleDestinyModifier(scn.GetDSCard("vader"), 1));
            scn.SkipToPhase(Phase.CONTROL);
            scn.EnsureLSForcePile(4);
            scn.SkipToPhase(Phase.BATTLE);
            scn.DSInitiateBattle(site);
            scn.SkipToPowerSegment();
            scn.PrepareDSDestiny(5);
            scn.PrepareDSDestiny(5);
            int uses = 0;
            for (int i = 0; i < 2; ++i) {
                stepUntil(scn, () -> offered(scn, scn.LS, boshek, "Subtract 1") || scn.LSDecisionAvailable("battle destiny?") || scn.AwaitingLSBattleDamagePayment() || scn.AwaitingDSBattleDamagePayment());
                if (offered(scn, scn.LS, boshek, "Subtract 1")) {
                    scn.LSUseCardAction(boshek, "Subtract 1");
                    uses++;
                    scn.PlayerPass(scn.GetDecidingPlayer());
                }
            }
            assertEquals(id, id.endsWith("o") ? 2 : 1, uses);
            stepUntil(scn, () -> !scn.IsActiveBattle());
            assertEquals(4 - uses, scn.GetLSForcePileCount());
        }
    }

    @Test
    public void BoShekDeployCostMayNotBeIncreasedAndNoKesselRunBonus() {
        for (String id : new String[]{"210_6o", "210_6"}) {
            var scn = scenario("L:boshek=" + id, "D:x=1_194");
            var boshek = scn.GetLSCard("boshek");
            scn.StartGame();
            scn.MoveCardsToLSHand(boshek);
            scn.ApplyAdHocModifier(new DeployCostModifier(scn.GetLSStartingLocation(), boshek, 2));
            assertEquals(id, id.endsWith("o") ? 3 : 5, scn.GetDeployCost(boshek));
        }
    }

    @Test
    public void BoShekCancelsEachAttemptToCancelAndRedrawADestiny() {
        for (String id : new String[]{"210_6o", "210_6"}) {
            // Close Call and Commander Igar may each cancel and redraw a destiny of Dark Side
            var scn = scenario("L:boshek=" + id, "L:obiwan=1_21", "D:closeCall=200_116", "D:igar=8_94", "D:tagge=1_178");
            var boshek = scn.GetLSCard("boshek");
            var closeCall = scn.GetDSCard("closeCall");
            var igar = scn.GetDSCard("igar");
            var site = scn.GetDSStartingLocation();
            scn.StartGame();
            scn.MoveCardsToLocation(site, scn.GetLSCard("obiwan"), boshek, igar, scn.GetDSCard("tagge"));
            scn.MoveCardsToDSHand(closeCall);
            scn.SkipToPhase(Phase.CONTROL);
            scn.DrainLSForcePileTo(0);
            scn.LSActivateForceCheat(4);
            scn.DSActivateForceCheat(6);
            scn.SkipToPhase(Phase.BATTLE);
            scn.DSInitiateBattle(site);
            scn.SkipToPowerSegment();
            scn.PrepareDSDestiny(3);
            scn.PrepareDSDestiny(5);
            int force = scn.GetLSForcePileCount();
            int canceled = 0;
            for (var source : new PhysicalCardImpl[]{closeCall, igar}) {
                stepUntil(scn, () -> scn.GetAwaitingDecision(scn.DS) != null && scn.GetAwaitingDecision(scn.DS).getDecisionParameters().containsKey("actionId")
                        && (source == closeCall ? scn.DSCardPlayAvailable(source, "re-draw") : scn.DSCardActionAvailable(source, "re-draw")) || !scn.IsActiveBattle());
                assertTrue(id, scn.IsActiveBattle());
                if (source == closeCall) scn.DSPlayCard(source, "re-draw");
                else scn.DSUseCardAction(source, "re-draw");
                for (int i = 0; i < 4 && !offered(scn, scn.LS, boshek, "cancel and redraw"); ++i)
                    scn.PlayerPass(scn.GetDecidingPlayer());
                if (offered(scn, scn.LS, boshek, "cancel and redraw")) {
                    scn.LSUseCardAction(boshek, "cancel and redraw");
                    canceled++;
                }
            }
            assertEquals(id, id.endsWith("o") ? 2 : 1, canceled);
            stepUntil(scn, () -> scn.GetDSTotalDestiny() > 0 || !scn.IsActiveBattle());
            assertEquals(id, id.endsWith("o") ? 5 : 3, scn.GetDSTotalDestiny());
            assertEquals(force - canceled, scn.GetLSForcePileCount());
        }
    }
}
