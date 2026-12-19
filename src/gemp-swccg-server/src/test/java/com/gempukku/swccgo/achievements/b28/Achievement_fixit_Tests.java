package com.gempukku.swccgo.achievements.b28;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Fixit (fixit), People, 3 points, Generic.
 * Catalog wording: "Your medical droid sends your character to your Used Pile instead of your Lost Pile."
 * <p>
 * 2-1B (Hoth, Light): "Once per turn, one of your non-droid characters just lost from same site may be placed in your
 * Used Pile." Dark's Luke? Luuuuke! (1_223) makes Light's Rebel Guard (forfeit 1) lost at the Chasm Walkway.
 * FX-10 (Hoth, Dark): "Once per turn, one of your 'hit' non-droid characters at same or adjacent site may be placed in
 * your Used Pile instead of Lost Pile when forfeited." Light's Rebel Trooper fires a Blaster Rifle (1_153) at Dark's
 * Stormtrooper in a battle at Tatooine: Marketplace; Dark forfeits the hit Stormtrooper to the battle damage.
 */
public class Achievement_fixit_Tests {
    private static final String ID = "fixit";

    private static VirtualTableScenario table() {
        return B28Table.open(
                new HashMap<>() {{
                    put("twoOneB", "3_1");      // 2-1B (Too-Onebee)
                    put("guard", "1_26");       // Rebel Guard
                    put("rebel1", "1_28");      // Rebel Trooper
                    put("rebel2", "1_28");
                    put("rebel3", "1_28");
                    put("rifle", "1_153");      // Blaster Rifle
                }},
                new HashMap<>() {{
                    put("luuuuke", "1_223");    // Luke? Luuuuke!
                    put("fx10", "3_86");        // FX-10 (Effex-ten)
                    put("trooper", "1_194");    // Stormtrooper
                }});
    }

    /** Dark's deploy phase: Luke? Luuuuke! targets the Rebel Guard at the Chasm Walkway; its forfeit reaches zero and it is lost. */
    private static void luuuukeMakesTheRebelGuardLost(VirtualTableScenario scn) {
        scn.MoveCardsToDSHand(scn.GetDSCard("luuuuke"));
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("luuuuke"));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.DSChooseCard(scn.GetLSCard("guard"));
        scn.PassResponses("Deploying");
        scn.PassResponses("FORFEIT_REDUCED_TO_ZERO");
        scn.PassResponses("ABOUT_TO_BE_LOST_FROM_TABLE");
        scn.PassResponses("ABOUT_TO_BE_LOST_FROM_TABLE");
        scn.PassResponses("LOST_FROM_TABLE");
    }

    @Test
    public void FixitCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Fixit", row.name());
        assertEquals("Your medical droid sends your character to your Used Pile instead of your Lost Pile.", row.description());
        assertEquals(3, row.points());
        assertEquals("Professions & Droids", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void TwoOneBPlacingTheLostRebelGuardInTheUsedPileEarnsItForLightOnly() {
        var scn = table();
        var walkway = scn.GetLSStartingLocation();
        PhysicalCardImpl guard = scn.GetLSCard("guard");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(walkway, guard, scn.GetLSCard("twoOneB"));

        luuuukeMakesTheRebelGuardLost(scn);
        scn.LSExpectDecision("Just lost");
        scn.LSUseCardAction(scn.GetLSCard("twoOneB"));
        scn.PassAllResponses();

        assertEquals(guard, scn.GetTopOfLSUsedPile());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TwoOneBAtAnotherSiteDoesNotEarnIt() {
        var scn = table();
        PhysicalCardImpl guard = scn.GetLSCard("guard");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), guard);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("twoOneB"));

        luuuukeMakesTheRebelGuardLost(scn);
        scn.PassAllResponses();

        assertEquals(guard, scn.GetTopOfLSLostPile());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void FX10PlacingTheForfeitedHitStormtrooperInTheUsedPileEarnsItForDarkOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        PhysicalCardImpl trooper = scn.GetDSCard("trooper");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("rebel1"), scn.GetLSCard("rebel2"), scn.GetLSCard("rebel3"), trooper,
                scn.GetDSCard("fx10"));
        scn.AttachCardsTo(scn.GetLSCard("rebel1"), scn.GetLSCard("rifle"));

        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(3);
        scn.LSInitiateBattle(marketplace);
        scn.PassAllResponses();
        scn.PrepareLSDestiny(5);
        scn.LSUseCardAction(scn.GetLSCard("rifle"), "Fire");
        scn.LSChooseCard(trooper);
        scn.PassAllResponses();
        assertTrue(trooper.isHit());

        // Three Rebel Troopers 1 + 1 + 1 = 3 against the Stormtrooper 1 and FX-10 1: Dark owes 1.
        scn.SkipToDamageSegment(false);
        assertEquals(1, scn.GetUnpaidDSBattleDamage());
        scn.DSChooseCard(trooper);
        scn.DSExpectDecision("About to forfeit");
        scn.DSUseCardAction(scn.GetDSCard("fx10"), "Place Stormtrooper in Used Pile");
        scn.PassAllResponses();

        assertEquals(trooper, scn.GetTopOfDSUsedPile());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }
}
