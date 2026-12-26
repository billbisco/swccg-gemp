package com.gempukku.swccgo.cards.textstates;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.ReturnCardToHandFromTableEffect;
import org.junit.Test;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.offered;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.toPhase;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.zone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Virtual cards that targeted or canceled something else than their text says (each fails on the code before its fix). */
public class VirtualTargetsAndCancelsPlayedAsPrintedTests {
    private static final String LS = VirtualTableScenario.LS;
    private static final String DS = VirtualTableScenario.DS;

    /** "During your move phase, Landing Claw is canceled here": canceled, not only without game text. */
    @Test
    public void FlagshipCancelsLandingClawInYourMovePhase() {
        for (String id : new String[]{"1105_38", "1105_38o", "1220_32"}) {
            var scn = scenario("L:xwing=1_146", "L:claw=4_11", "D:flagship=" + id, "D:destroyer=1_302", "D:system=1_289", "D:vader=1_168");
            var system = scn.GetDSCard("system");
            scn.StartGame();
            scn.MoveLocationToTable(system);
            scn.MoveCardsToLocation(system, scn.GetDSCard("destroyer"), scn.GetLSCard("xwing"));
            scn.AttachCardsTo(scn.GetDSCard("destroyer"), scn.GetDSCard("flagship"));
            scn.AttachCardsTo(scn.GetLSCard("xwing"), scn.GetLSCard("claw"));
            toPhase(scn, DS, Phase.DEPLOY, 2);
            assertEquals(id, Zone.ATTACHED, scn.GetLSCard("claw").getZone());
            scn.SkipToPhase(Phase.MOVE);
            scn.PassAllResponses();
            assertEquals(id, Zone.LOST_PILE, zone(scn.GetLSCard("claw")));
        }
    }

    /** "I've Got A Bad Feeling About This is canceled": it may be played, and is canceled. */
    @Test
    public void HansBlasterCancelsBadFeelingWhenPlayed() {
        for (String id : new String[]{"1281_46", "2281_46"}) {
            var scn = scenario("L:blaster=" + id, "L:han=1_11", "L:feeling=1_91", "D:vader=1_168", "D:trooper=1_194");
            var site = scn.GetLSStartingLocation();
            scn.StartGame();
            scn.MoveCardsToLocation(site, scn.GetLSCard("han"), scn.GetDSCard("vader"), scn.GetDSCard("trooper"));
            scn.AttachCardsTo(scn.GetLSCard("han"), scn.GetLSCard("blaster"));
            scn.MoveCardsToLSHand(scn.GetLSCard("feeling"));
            toPhase(scn, LS, Phase.BATTLE, 6);
            scn.LSInitiateBattle(site);
            stepUntil(scn, () -> offered(scn, LS, scn.GetLSCard("feeling"), ""));
            scn.LSPlayCard(scn.GetLSCard("feeling"));
            stepUntil(scn, () -> zone(scn.GetLSCard("feeling")) == Zone.LOST_PILE);
        }
    }

    /** A character weapon targets opponent's characters present, and firing it "using 1 Force" needs that Force. */
    @Test
    public void LukesHuntingRifleTargetsOnlyOpponentsCharactersPresentAndNeedsOneForce() {
        for (String id : new String[]{"1115_19", "1210_172"}) {
            for (int force : new int[]{1, 0}) {
                var scn = scenario("L:rifle=" + id, "L:luke=1_19", "L:han=1_11", "D:one=1_194", "D:two=1_194");
                var site = scn.GetLSStartingLocation();
                var rifle = scn.GetLSCard("rifle");
                scn.StartGame();
                scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetLSCard("han"), scn.GetDSCard("one"), scn.GetDSCard("two"));
                scn.AttachCardsTo(scn.GetLSCard("luke"), rifle);
                toPhase(scn, LS, Phase.BATTLE, force + 1);
                scn.LSInitiateBattle(site);
                scn.PassAllResponses();
                assertEquals(id, force, scn.GetLSForcePileCount());
                assertEquals(id, force == 1, offered(scn, LS, rifle, "Fire"));
                if (force == 1) {
                    scn.LSUseCardAction(rifle, "Fire");
                    assertTrue(id, scn.LSHasCardChoicesAvailable(scn.GetDSCard("one"), scn.GetDSCard("two")));
                    assertTrue(id, scn.LSHasCardChoicesNotAvailable(scn.GetLSCard("luke"), scn.GetLSCard("han")));
                }
            }
        }
    }

    @Test
    public void HomingMissileTargetsOnlyOpponentsCardsPresent() {
        for (String id : new String[]{"1115_60", "1230_60"}) {
            var scn = scenario("L:luke=1_19", "L:han=1_11", "L:away=1_28", "D:missile=" + id, "D:boba=5_91", "D:vader=1_168");
            var site = scn.GetDSStartingLocation();
            scn.StartGame();
            scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetLSCard("han"), scn.GetDSCard("boba"), scn.GetDSCard("vader"));
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("away"));
            scn.AttachCardsTo(scn.GetDSCard("boba"), scn.GetDSCard("missile"));
            toPhase(scn, DS, Phase.BATTLE, 6);
            scn.DSInitiateBattle(site);
            scn.PassAllResponses();
            stepUntil(scn, () -> scn.GetDecidingPlayer().equals(DS));
            scn.DSUseCardAction(scn.GetDSCard("missile"), "Fire");
            assertTrue(id, scn.DSHasCardChoicesAvailable(scn.GetLSCard("luke"), scn.GetLSCard("han")));
            assertTrue(id, scn.DSHasCardChoicesNotAvailable(scn.GetDSCard("boba"), scn.GetDSCard("vader")));
            assertTrue(id, scn.DSHasCardChoicesNotAvailable(scn.GetLSCard("away")));
        }
    }

    /** "Opponent's ... Effects deployed on this site are suspended": not one deployed on a character there. */
    @Test
    public void SecurityPrecautionsSuspendsOnlyEffectsDeployedOnTheSite() {
        var scn = scenario("L:effect=1109_8", "L:armor=1111_14", "L:luke=1_19", "D:security=1230_37", "D:trooper=1_194");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("trooper"));
        scn.AttachCardsTo(site, scn.GetLSCard("effect"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("armor"));
        scn.AttachCardsTo(site, scn.GetDSCard("security"));
        toPhase(scn, DS, Phase.DEPLOY, 2);
        assertTrue(scn.GetLSCard("effect").isSuspended());
        assertFalse(scn.GetLSCard("armor").isSuspended());
    }

    /** "While your weapon here, ... and, during battle, may place your trooper here ... in Used Pile to cancel the firing". */
    @Test
    public void SecurityPrecautionsCancelsAFiringOnlyWhileYourWeaponIsThere() {
        for (boolean weapon : new boolean[]{true, false}) {
            var scn = scenario("L:luke=1_19", "L:saber=1_155", "D:security=1230_37", "D:trooper=1_194", "D:vader=1_168", "D:own=1_324");
            var site = scn.GetDSStartingLocation();
            scn.StartGame();
            scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("trooper"), scn.GetDSCard("vader"));
            scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("saber"));
            scn.AttachCardsTo(site, scn.GetDSCard("security"));
            if (weapon)
                scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("own"));
            toPhase(scn, LS, Phase.BATTLE, 6);
            scn.LSInitiateBattle(site);
            scn.PassAllResponses();
            stepUntil(scn, () -> scn.GetDecidingPlayer().equals(LS));
            scn.LSUseCardAction(scn.GetLSCard("saber"), "Fire");
            scn.LSChooseCard(scn.GetDSCard("trooper"));
            stepUntil(scn, () -> scn.GetDecidingPlayer().equals(DS) && scn.DSDecisionAvailable("Fire "));
            assertEquals(weapon, offered(scn, DS, scn.GetDSCard("security"), ""));
        }
    }

    /** "When lost from Endor ..., may place this starship ... in owner's Used Pile": not when it returns to hand. */
    @Test
    public void ObsidianTenGoesToUsedPileOnlyWhenLost() {
        for (String id : new String[]{"1112_39", "1220_75"}) {
            var scn = scenario("L:x=1_28", "D:tie=" + id, "D:system=8_157", "D:pilot=1_168");
            var tie = scn.GetDSCard("tie");
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetDSCard("system"));
            scn.MoveCardsToLocation(scn.GetDSCard("system"), tie);
            scn.BoardAsPilot(tie, scn.GetDSCard("pilot"));
            toPhase(scn, DS, Phase.DEPLOY, 2);
            var action = new TopLevelGameTextAction(tie, DS, tie.getCardId());
            action.appendEffect(new ReturnCardToHandFromTableEffect(action, tie));
            scn.carryOutEffectInPhaseActionByPlayer(DS, action);
            for (int i = 0; i < 20 && tie.getZone() != Zone.HAND; i++) {
                assertFalse(id, offered(scn, DS, tie, ""));
                scn.PlayerPass(scn.GetDecidingPlayer());
            }
            assertEquals(id, Zone.HAND, tie.getZone());
        }
    }
}
