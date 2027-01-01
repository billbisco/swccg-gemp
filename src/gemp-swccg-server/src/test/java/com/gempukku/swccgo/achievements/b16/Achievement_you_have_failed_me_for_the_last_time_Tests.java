package com.gempukku.swccgo.achievements.b16;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * You Have Failed Me For The Last Time (you-have-failed-me-for-the-last-time), People, 1 point, Generic.
 * Catalog wording: "Your admiral is lost."
 * Light's Chewbacca (2_3) beats Dark's Admiral Motti (1_164) at Tatooine: Marketplace and Dark forfeits Motti to the
 * battle damage. Dark's Darth Vader (1_168) beats Light's Admiral Ackbar (9_6) at Cloud City: Chasm Walkway and Light
 * forfeits Ackbar. The admiral's owner earns it (the inverse row of As Clumsy As He Is Stupid).
 * Near miss: Dark forfeits Captain Piett (3_85), who is not an admiral, the same way.
 */
public class Achievement_you_have_failed_me_for_the_last_time_Tests {
    private static final String ID = "you-have-failed-me-for-the-last-time";

    private static VirtualTableScenario ready() {
        var scn = OrdersHarness.scenario(
                Map.of("chewie", "2_3", "ackbar", "9_6"),
                Map.of("motti", "1_164", "captainPiett", "3_85", "vader", "1_168"));
        scn.StartGame();
        return scn;
    }

    /** Light's Chewbacca (power 6) beats Dark's {@code officer} alone at the Marketplace; Dark forfeits the officer. */
    private static void lightBeatsAndDarkForfeits(VirtualTableScenario scn, String officer, int damage) {
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("chewie"), scn.GetDSCard(officer));
        OrdersHarness.lightBattlesAndWins(scn, site, damage);
        scn.DSPayBattleDamageFromCardInPlay(scn.GetDSCard(officer));
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetDSCard(officer).getZone());
    }

    @Test
    public void MottiLostEarnsItForDarkOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        // Chewbacca 6 against Motti's 3: Dark owes 3, paid by forfeiting Motti (forfeit 5).
        lightBeatsAndDarkForfeits(scn, "motti", 3);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void AckbarLostEarnsItForLightOnly() {
        var scn = ready();
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("ackbar"));
        var awards = AchievementRecorder.attach(scn);

        // Vader 6 against Ackbar's 3: Light owes 3, paid by forfeiting Ackbar (forfeit 7).
        OrdersHarness.darkBattlesAndWins(scn, site, 3);
        scn.LSPayBattleDamageFromCardInPlay(scn.GetLSCard("ackbar"));
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("ackbar").getZone());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ACaptainLostEarnsNothing() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        // Chewbacca 6 against Captain Piett's 2: Dark owes 4, paid by forfeiting Piett (forfeit 4).
        lightBeatsAndDarkForfeits(scn, "captainPiett", 4);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void YouHaveFailedMeForTheLastTimeCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("You Have Failed Me For The Last Time", row.name());
        assertEquals("Your admiral is lost.", row.description());
        assertEquals(1, row.points());
        assertEquals("Professions & Droids", row.group());
        assertEquals("Generic", row.side());
    }
}
