package com.gempukku.swccgo.achievements.b10;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Mounted Patrol (mounted-patrol), Battle, 3 points, Generic.
 * Catalog wording: "Your Dewback ridden by a Sandtrooper or your Ronto ridden by a Jawa is in a battle where you draw
 * battle destiny."
 * <p>
 * Bill, 18 Dec 2026: the battle need not be won, and any source of the draw counts.
 * Battles at Tatooine: Marketplace. A lone rider has too little ability to draw battle destiny; the mount's own text
 * lets it draw one: Dewback (7_312, power 2; its rider Sandtrooper 7_201 adds his power 2) "When 'ridden' by a Sandtrooper, may draw one battle destiny if not able
 * to otherwise", Ronto (7_155, power 3) the same when ridden by a Jawa (1_12, power 1). The opponent's single trooper draws none.
 * Losing: Light's Chewbacca (2_3, power 6, ability 2: no battle destiny) beats the Dewback pair's 2 + 2 + destiny 0.
 * Near misses use Darth Vader (1_168, ability 6, "adds 1 to each of your battle destiny draws") for Dark's draw: an
 * unridden Dewback beside him, or the ridden Dewback at another site.
 */
public class Achievement_mounted_patrol_Tests {
    private static final String ID = "mounted-patrol";

    private static VirtualTableScenario table() {
        return B10Table.open(
                new HashMap<>() {{
                    put("ronto", "7_155");
                    put("jawa", "1_12");
                    put("rebel", "1_28");
                    put("chewie", "2_3");
                }},
                new HashMap<>() {{
                    put("dewback", "7_312");
                    put("sandtrooper", "7_201");
                    put("trooper", "1_194");
                    put("vader", "1_168");
                }});
    }

    @Test
    public void MountedPatrolCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Mounted Patrol", row.name());
        assertEquals("Your Dewback ridden by a Sandtrooper or your Ronto ridden by a Jawa is in a battle where you draw battle destiny.", row.description());
        assertEquals(3, row.points());
        assertEquals("Vehicles", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void DewbackRiddenByASandtrooperDrawingDestinyAndWinningEarnsItForDarkOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("dewback"), scn.GetLSCard("rebel"));
        scn.BoardAsPassenger(scn.GetDSCard("dewback"), scn.GetDSCard("sandtrooper"));

        scn.DSActivateForceCheat(1);
        scn.SkipToPhase(Phase.BATTLE);
        scn.PrepareDSDestiny(3);
        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(true);
        // Dewback 2 + Sandtrooper 2 + destiny 3 = 7 against 1: Light owes 6.
        assertEquals(1, scn.GetDSBattleDestinyCount());
        assertEquals(6, scn.GetUnpaidLSBattleDamage());
        // Destiny 3 is also attrition against Light: the Rebel Trooper is forfeited.
        assertEquals(3, scn.GetUnpaidLSAttrition());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("rebel"));
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void RontoRiddenByAJawaDrawingDestinyAndWinningEarnsItForLightOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("ronto"), scn.GetDSCard("trooper"));
        scn.BoardAsPassenger(scn.GetLSCard("ronto"), scn.GetLSCard("jawa"));

        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(1);
        scn.PrepareLSDestiny(2);
        scn.LSInitiateBattle(site);
        scn.SkipToDamageSegment(true);
        // Ronto 3 + Jawa 1 + destiny 2 = 6 against 1: Dark owes 5.
        assertEquals(1, scn.GetLSBattleDestinyCount());
        assertEquals(5, scn.GetUnpaidDSBattleDamage());
        // Destiny 2 is also attrition against Dark: the Stormtrooper is forfeited.
        assertEquals(2, scn.GetUnpaidDSAttrition());
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("trooper"));
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void DewbackWinningWithoutDrawingDestinyDoesNotEarnIt() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("dewback"), scn.GetLSCard("rebel"));
        scn.BoardAsPassenger(scn.GetDSCard("dewback"), scn.GetDSCard("sandtrooper"));

        // Dark declines its battle destiny: 2 + 2 = 4 against 1, Light owes 3.
        B10Table.darkBattlesAndWins(scn, site, 3);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void DewbackRiddenByASandtrooperDrawingDestinyAndLosingStillEarnsItForDarkOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("dewback"), scn.GetLSCard("chewie"));
        scn.BoardAsPassenger(scn.GetDSCard("dewback"), scn.GetDSCard("sandtrooper"));

        scn.DSActivateForceCheat(1);
        scn.SkipToPhase(Phase.BATTLE);
        scn.PrepareDSDestiny(0);
        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(true);
        // Dewback 2 + Sandtrooper 2 + destiny 0 = 4 against Chewbacca's 6 (ability 2, no draw): Dark loses and owes 2.
        assertEquals(1, scn.GetDSBattleDestinyCount());
        assertEquals(0, scn.GetLSBattleDestinyCount());
        assertTrue(scn.LSWonBattle());
        assertEquals(2, scn.GetUnpaidDSBattleDamage());
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void VaderDrawingBesideAnUnriddenDewbackDoesNotEarnIt() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // The Sandtrooper stands at the site but does not ride the Dewback.
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetDSCard("dewback"), scn.GetDSCard("sandtrooper"),
                scn.GetLSCard("rebel"));

        vaderBattlesTheRebelTrooper(scn, site, 13);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void VaderDrawingWhileTheRiddenDewbackIsAtAnotherSiteDoesNotEarnIt() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("rebel"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("dewback"));
        scn.BoardAsPassenger(scn.GetDSCard("dewback"), scn.GetDSCard("sandtrooper"));

        vaderBattlesTheRebelTrooper(scn, site, 9);

        awards.AssertNobodyEarned(ID);
    }

    /**
     * Dark battles the Rebel Trooper (power 1) at {@code site} with Vader there and draws destiny 3, which Vader makes 4;
     * Light owes {@code damage} and pays it from the Reserve Deck, then forfeits the Rebel Trooper to attrition 4.
     */
    private static void vaderBattlesTheRebelTrooper(VirtualTableScenario scn, PhysicalCardImpl site, int damage) {
        scn.DSActivateForceCheat(1);
        scn.SkipToPhase(Phase.BATTLE);
        scn.PrepareDSDestiny(3);
        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(true);
        assertEquals(1, scn.GetDSBattleDestinyCount());
        assertTrue(scn.DSWonBattle());
        assertEquals(damage, scn.GetUnpaidLSBattleDamage());
        assertEquals(4, scn.GetUnpaidLSAttrition());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("rebel"));
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
    }
}
