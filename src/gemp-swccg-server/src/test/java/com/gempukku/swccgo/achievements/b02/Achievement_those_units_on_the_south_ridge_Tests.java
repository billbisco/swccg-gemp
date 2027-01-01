package com.gempukku.swccgo.achievements.b02;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * Those Units On The South Ridge (those-units-on-the-south-ridge), Force, 3 points, Light Side.
 * Catalog wording: "You Force drain at an exterior site where you have a Vaporator and a Hydroponics Station."
 * <p>
 * Changed by Bill 21 Dec 2026: any exterior site (was an exterior Tatooine site), so a Farm that lets the devices
 * deploy elsewhere qualifies too. Section Force (it no longer names a location).
 * Vaporator: "Use 1 Force to deploy on any Tatooine site." Hydroponics Station: "Use 1 Force to deploy on any exterior
 * Tatooine site." A Moisture Farmer holds Tatooine: Marketplace (exterior, 1 Light Side icon) and Light drains there.
 */
public class Achievement_those_units_on_the_south_ridge_Tests {
    private static final String ID = "those-units-on-the-south-ridge";

    private static VirtualTableScenario table() {
        return B02Table.open(
                new HashMap<>() {{
                    put("farmer", "7_033");     // Moisture Farmer
                    put("vaporator", "1_041");
                    put("hydroponics", "1_037");
                    put("forest", "8_072");     // Endor: Dense Forest (exterior, 1 Dark Side icon)
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                }});
    }

    @Test
    public void ThoseUnitsOnTheSouthRidgeCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Those Units On The South Ridge", row.name());
        assertEquals("You Force drain at an exterior site where you have a Vaporator and a Hydroponics Station.", row.description());
        assertEquals(3, row.points());
        assertEquals("Force", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void DrainingWithAVaporatorAndAHydroponicsStationThereEarnsItForLightOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("farmer"));
        // The devices go on the site once Light reaches its control phase (Hydroponics Station would otherwise offer
        // its draw-into-hand trigger during the activate phase).
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.AttachCardsTo(marketplace, scn.GetLSCard("vaporator"), scn.GetLSCard("hydroponics"));
        int lostBefore = scn.GetDSLostPileCount();

        scn.LSForceDrainAt(marketplace);
        scn.PassAllResponses();
        // 1 Light Side icon: Dark loses 1 Force.
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveForceDrain());
        assertEquals(1, scn.GetDSLostPileCount() - lostBefore);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void DrainingAtAnExteriorSiteOffTatooineEarnsItForLightOnly() {
        var scn = table();
        var forest = scn.GetLSCard("forest");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(forest);
        scn.MoveCardsToLocation(forest, scn.GetLSCard("farmer"));
        scn.SkipToLSTurn(Phase.CONTROL);
        // The devices are put on Endor: Dense Forest directly (in a game a Farm is what lets them deploy off Tatooine).
        scn.AttachCardsTo(forest, scn.GetLSCard("vaporator"), scn.GetLSCard("hydroponics"));
        int lostBefore = scn.GetDSLostPileCount();

        scn.LSForceDrainAt(forest);
        scn.PassAllResponses();
        // 1 Dark Side icon: Dark loses 1 Force.
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveForceDrain());
        assertEquals(1, scn.GetDSLostPileCount() - lostBefore);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void DrainingAtAnInteriorSiteWithBothDevicesEarnsNothing() {
        var scn = table();
        var walkway = scn.GetLSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // Cloud City: Chasm Walkway is an interior site.
        scn.MoveCardsToLocation(walkway, scn.GetLSCard("farmer"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.AttachCardsTo(walkway, scn.GetLSCard("vaporator"), scn.GetLSCard("hydroponics"));
        int lostBefore = scn.GetDSLostPileCount();

        scn.LSForceDrainAt(walkway);
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(1, scn.GetDSLostPileCount() - lostBefore);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void DrainingWithOnlyAVaporatorThereEarnsNothing() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("farmer"));
        scn.AttachCardsTo(marketplace, scn.GetLSCard("vaporator"));
        scn.SkipToLSTurn(Phase.CONTROL);
        int lostBefore = scn.GetDSLostPileCount();

        scn.LSForceDrainAt(marketplace);
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(1, scn.GetDSLostPileCount() - lostBefore);

        awards.AssertNobodyEarned(ID);
    }
}
