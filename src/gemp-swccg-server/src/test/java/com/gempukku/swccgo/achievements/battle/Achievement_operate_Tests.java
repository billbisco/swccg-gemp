package com.gempukku.swccgo.achievements.battle;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Operate, Battle group, 3 points.
 * Catalog wording: "You make a character that was just hit or just Disarmed be lost."
 * Dr. Evazan does both. Dark Strike and Blaster Proficiency do the hit. The weapon's owner is not the earner
 * unless that same player plays the card. A hit that is not lost, and a hit lost later by battle damage, earn nothing.
 */
public class Achievement_operate_Tests {
    private static final String ID = "operate";

    @Test
    public void OperateCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Operate", row.name());
        assertEquals("You make a character that was just hit or just Disarmed be lost.", row.description());
        assertEquals(3, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void EvazanOperatingOnACharacterHanJustHitEarnsItForDarkSideOnly() {
        var scn = hitScenario();
        var site = scn.GetDSStartingLocation();
        var trooper = scn.GetDSCard("trooper");
        var evazan = scn.GetDSCard("evazan");

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("han"), trooper, evazan);
        scn.AttachCardsTo(scn.GetLSCard("han"), scn.GetLSCard("rifle"));
        // Destiny 6 + 1 = 7, greater than a stormtrooper's defense. Han's rifle hits. Evazan, not Han, makes the trooper lost.
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(3);

        fireHanAt(scn, site, trooper);
        // Han fired, so Dark is asked first. Evazan, not the rifle, makes the trooper lost.
        scn.DSUseCardAction(evazan, "'Operate'");
        scn.DSChooseCard(trooper);
        scn.PassAllResponses();
        assertTrue(scn.GetDSLostPile().contains(trooper));

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void AHitThatIsNotLostDoesNotEarnOperate() {
        var scn = hitScenario();
        var site = scn.GetDSStartingLocation();
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("han"), trooper, scn.GetDSCard("evazan"));
        scn.AttachCardsTo(scn.GetLSCard("han"), scn.GetLSCard("rifle"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(3);

        fireHanAt(scn, site, trooper);
        scn.DSPass();
        scn.PassAllResponses();
        assertTrue(trooper.isHit());
        assertTrue(trooper.getZone().isInPlay());

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void AHitCharacterLostLaterForBattleDamageDoesNotEarnOperate() {
        var scn = hitScenario();
        var site = scn.GetDSStartingLocation();
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // Han power 3 against the trooper's 1 and Evazan's 1. Abilities are 3, 1, and 2, so nobody is offered destiny.
        // The trooper is hit, Evazan passes, then Dark loses the battle and forfeits him.
        scn.MoveCardsToLocation(site, scn.GetLSCard("han"), trooper, scn.GetDSCard("evazan"));
        scn.AttachCardsTo(scn.GetLSCard("han"), scn.GetLSCard("rifle"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(3);

        fireHanAt(scn, site, trooper);
        // Decline Operate, finish the hit window, then the weapons and power segments.
        scn.DSPass();
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        scn.PassPowerSegmentActions();
        scn.PassAllResponsesUntil("forfeit");
        assertEquals(1, scn.GetUnpaidDSBattleDamage());
        // Forfeit 2 pays the 1 battle damage. That forfeit is not the just-hit loss.
        scn.DSPayBattleDamageFromCardInPlay(trooper);
        scn.PassAllResponses();

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void EvazanOperatingOnACharacterJustDisarmedEarnsItForDarkSideOnly() {
        var scn = hitScenario();
        var site = scn.GetDSStartingLocation();
        var trooper = scn.GetDSCard("trooper");
        var evazan = scn.GetDSCard("evazan");

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("han"), trooper, evazan);
        scn.AttachCardsTo(scn.GetLSCard("han"), scn.GetLSCard("rifle"));
        scn.AttachCardsTo(trooper, scn.GetDSCard("drifle"));
        scn.MoveCardsToLSHand(scn.GetLSCard("disarmed"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(5);

        scn.LSPlayCard(scn.GetLSCard("disarmed"));
        scn.LSChooseCard(trooper);
        scn.PassResponses("Deploying");
        scn.PassForceUseResponses();
        scn.PassResponses("ABOUT_TO_BE_LOST");
        scn.PassResponses("LOST_FROM_TABLE");
        assertTrue(trooper.isDisarmed());
        scn.DSUseCardAction(evazan, "'Operate'");
        scn.DSChooseCard(trooper);
        scn.PassAllResponses();
        assertTrue(scn.GetDSLostPile().contains(trooper));

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void DarkStrikeMakingAJustHitCharacterLostEarnsItForDarkSide() {
        var scn = hitScenario();
        var site = scn.GetDSStartingLocation();
        var leia = scn.GetLSCard("leia");

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("han"), leia, scn.GetDSCard("trooper"));
        scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("drifle"));
        scn.MoveCardsToDSHand(scn.GetDSCard("strike"));
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);

        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PrepareDSDestiny(6);
        scn.DSUseCardAction(scn.GetDSCard("drifle"), "Fire");
        scn.DSChooseCard(leia);
        passDarkFireToHitWindow(scn);
        // Dark fired, so Light is asked first and has nothing to play.
        scn.LSPass();
        scn.DSPlayCard(scn.GetDSCard("strike"), "Make ");
        scn.DSChooseCard(leia);
        // The 1 Force is chosen after the force-loss response window.
        scn.PassResponses("FORCE_LOSS_INITIATED");
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetTopOfDSForcePile());
        scn.PassAllResponses();
        assertTrue(scn.GetLSLostPile().contains(leia));

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void BlasterProficiencyMakingAJustHitCharacterLostEarnsItForLightSide() {
        var scn = hitScenario();
        var site = scn.GetDSStartingLocation();
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("han"), trooper);
        scn.AttachCardsTo(scn.GetLSCard("han"), scn.GetLSCard("rifle"));
        scn.MoveCardsToLSHand(scn.GetLSCard("blaster"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(4);

        fireHanAt(scn, site, trooper);
        // Han fired, so Dark is asked first and passes. Blaster Proficiency then costs 1 Force.
        scn.DSPass();
        scn.LSPlayCard(scn.GetLSCard("blaster"), "Make ");
        scn.LSChooseCard(trooper);
        // The 1 Force is chosen after the force-loss response window.
        scn.PassResponses("FORCE_LOSS_INITIATED");
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetTopOfLSForcePile());
        scn.PassAllResponses();
        assertTrue(scn.GetDSLostPile().contains(trooper));

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    private VirtualTableScenario hitScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_011");
                    put("leia", "1_017");
                    put("rifle", "1_153");
                    put("disarmed", "1_048");
                    put("blaster", "5_035");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("evazan", "1_172");
                    put("drifle", "1_312");
                    put("strike", "5_135");
                }},
                40, 40,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    /** Han fires his blaster at the trooper and the responses run up to the just-hit window. */
    private static void fireHanAt(VirtualTableScenario scn, PhysicalCardImpl site, PhysicalCardImpl trooper) {
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PrepareLSDestiny(6);
        scn.LSUseCardAction(scn.GetLSCard("rifle"), "Fire");
        scn.LSChooseCard(trooper);
        passHanFireToHitWindow(scn);
    }

    /**
     * Han may cancel the weapon destiny he just drew. Decline that, then stop on the just-hit window.
     * Passing "HIT" would also pass "ABOUT_TO_BE_HIT", so that step is named in full and the hit window is left open.
     */
    private static void passHanFireToHitWindow(VirtualTableScenario scn) {
        scn.PassResponses("Fire ");
        scn.PassForceUseResponses();
        scn.PassResponses("Fire ");
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("DESTINY_DRAWN");
        scn.LSExpectDecision("Just drew");
        scn.LSPass();
        passHitSetup(scn);
    }

    /** A dark weapon has no Han redraw. Stop on the just-hit window. */
    private static void passDarkFireToHitWindow(VirtualTableScenario scn) {
        scn.PassResponses("Fire ");
        scn.PassForceUseResponses();
        scn.PassResponses("Fire ");
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("DESTINY_DRAWN");
        // Light is asked about the just-drawn destiny before Dark's hit window opens. Do not pass Dark here.
        scn.LSPass();
        passHitSetup(scn);
    }

    private static void passHitSetup(VirtualTableScenario scn) {
        scn.PassResponses("COMPLETE_DESTINY_DRAW");
        scn.PassResponses("DRAWING_DESTINY_COMPLETE");
        scn.PassResponses("ABOUT_TO_BE_HIT");
        scn.PassResponses("FORFEIT_REDUCED_TO_ZERO");
    }
}
