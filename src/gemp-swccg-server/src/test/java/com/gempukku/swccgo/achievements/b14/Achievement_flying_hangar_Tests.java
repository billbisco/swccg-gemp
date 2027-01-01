package com.gempukku.swccgo.achievements.b14;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Flying Hangar (flying-hangar), Ships and places, 3 points, Generic.
 * Catalog wording: "Your capital starship carries 4 or more starfighters at once."
 * Dark: an Imperial-Class Star Destroyer (1_302) carrying three TIE Fighters (1_304) gets a fourth deployed aboard.
 * Light: Home One (9_74) carrying three X-wings (1_146) gets a fourth deployed aboard.
 * Near miss: the Star Destroyer carrying two TIEs gets a third.
 */
public class Achievement_flying_hangar_Tests {
    private static final String ID = "flying-hangar";

    private static VirtualTableScenario ready() {
        var scn = FleetHarness.scenario(
                Map.of("kashyyyk", "2_64", "homeOne", "9_74", "x1", "1_146", "x2", "1_146", "x3", "1_146", "x4", "1_146"),
                Map.of("kessel", "1_288", "isd", "1_302", "t1", "1_304", "t2", "1_304", "t3", "1_304", "t4", "1_304"));
        scn.StartGame();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveLocationToTable(kashyyyk);
        scn.MoveLocationToTable(scn.GetDSCard("kessel"));
        scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard("homeOne"), scn.GetDSCard("isd"));
        return scn;
    }

    /** Puts starfighters in the capital starship's starfighter capacity (table setup). */
    private static void aboard(VirtualTableScenario scn, PhysicalCardImpl capital, PhysicalCardImpl... fighters) {
        for (PhysicalCardImpl fighter : fighters) {
            scn.RemoveCardZone(fighter);
            scn.gameState().attachCardInStarfighterOrTIECapacitySlot(fighter, capital);
        }
    }

    @Test
    public void AFourthTieDeployedAboardTheStarDestroyerEarnsItForDarkOnly() {
        var scn = ready();
        var isd = scn.GetDSCard("isd");
        aboard(scn, isd, scn.GetDSCard("t1"), scn.GetDSCard("t2"), scn.GetDSCard("t3"));
        var awards = AchievementRecorder.attach(scn);

        // TIE Fighter deploys for 1, aboard the Star Destroyer (it may add 4 TIEs).
        FleetHarness.darkDeploys(scn, scn.GetDSCard("t4"), isd, 1);

        assertEquals(isd, scn.GetDSCard("t4").getAttachedTo());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void AFourthXwingDeployedAboardHomeOneEarnsItForLightOnly() {
        var scn = ready();
        var homeOne = scn.GetLSCard("homeOne");
        aboard(scn, homeOne, scn.GetLSCard("x1"), scn.GetLSCard("x2"), scn.GetLSCard("x3"));
        var awards = AchievementRecorder.attach(scn);

        // X-wing deploys for 2, aboard Home One (unlimited starfighters).
        FleetHarness.lightDeploys(scn, scn.GetLSCard("x4"), homeOne, 2);

        assertEquals(homeOne, scn.GetLSCard("x4").getAttachedTo());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void AThirdTieAboardEarnsNothing() {
        var scn = ready();
        var isd = scn.GetDSCard("isd");
        aboard(scn, isd, scn.GetDSCard("t1"), scn.GetDSCard("t2"));
        var awards = AchievementRecorder.attach(scn);

        FleetHarness.darkDeploys(scn, scn.GetDSCard("t3"), isd, 1);

        assertEquals(isd, scn.GetDSCard("t3").getAttachedTo());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void FlyingHangarCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Flying Hangar", row.name());
        assertEquals("Your capital starship carries 4 or more starfighters at once.", row.description());
        assertEquals(3, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Generic", row.side());
    }
}
