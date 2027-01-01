package com.gempukku.swccgo.achievements.b10;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

/**
 * Leia, Hear Me (leia-hear-me), People, 3 points, Generic.
 * Catalog wording: "You rescue your character from Weather Vane (with your starship or vehicle, or with Rescue In The
 * Clouds)."
 * <p>
 * Weather Vane (Light 5_30, Dark 5_127): "Any character here may be captured or rescued by a player's starship or
 * vehicle controlling Cloud City during that player's control phase." A character reaches it through Into The
 * Ventilation Shaft, Lefty (5_54, Light: "Relocate one of your characters from a Cloud City site to Weather Vane") or
 * Slip Sliding Away (1106_44, Dark: "... OR Relocate your character at an interior Cloud City site to Weather Vane").
 * Rescue In The Clouds (5_67) USED: "If you have a character on Weather Vane, place that character on your Used Pile."
 * Light's starting site Cloud City: Chasm Walkway is an interior Cloud City site; Dark's Cloud Car (5_178, permanent
 * pilot) alone at Bespin: Cloud City (5_165) controls it.
 */
public class Achievement_leia_hear_me_Tests {
    private static final String ID = "leia-hear-me";

    private static VirtualTableScenario table() {
        return B10Table.open(
                new HashMap<>() {{
                    put("vane", "5_30");
                    put("luke", "1_19");
                    put("lefty", "5_54");
                    put("rescue", "5_67");
                }},
                new HashMap<>() {{
                    put("vane", "5_127");
                    put("sector", "5_165");
                    put("car", "5_178");
                    put("trooper", "1_194");
                    put("slip", "1106_44");
                }});
    }

    @Test
    public void LeiaHearMeCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Leia, Hear Me", row.name());
        assertEquals("You rescue your character from Weather Vane (with your starship or vehicle, or with Rescue In The Clouds).", row.description());
        assertEquals(3, row.points());
        assertEquals("Captives & Creatures", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void RescueInTheCloudsSavingLukeEarnsItForLightOnly() {
        var scn = table();
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("vane"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke);
        scn.MoveCardsToLSHand(scn.GetLSCard("lefty"), scn.GetLSCard("rescue"));

        scn.SkipToLSTurn(Phase.CONTROL);
        putLukeOnWeatherVane(scn);
        scn.LSPlayCard(scn.GetLSCard("rescue"), "USED");
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        assertTrue(scn.GetLSUsedPile().contains(luke));

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ACloudCarRescuingAStormtrooperEarnsItForDarkOnly() {
        var scn = table();
        var trooper = scn.GetDSCard("trooper");
        var sector = scn.GetDSCard("sector");
        var car = scn.GetDSCard("car");
        scn.StartGame();
        scn.MoveLocationToTable(sector);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("vane"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), trooper);
        scn.MoveCardsToLocation(sector, car);
        scn.MoveCardsToDSHand(scn.GetDSCard("slip"));

        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(scn.GetDSCard("slip"), "Relocate");
        scn.DSChooseCard(trooper);
        scn.PassAllResponses();
        assertEquals(Zone.STACKED, trooper.getZone());
        scn.LSPass();
        scn.DSUseCardAction(scn.GetDSCard("vane"), "Rescue");
        scn.DSChooseCard(car);
        scn.PassAllResponses();
        assertSame(car, trooper.getAttachedTo());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ACloudCarCapturingLukeFromWeatherVaneDoesNotEarnIt() {
        var scn = table();
        var luke = scn.GetLSCard("luke");
        var sector = scn.GetDSCard("sector");
        scn.StartGame();
        scn.MoveLocationToTable(sector);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("vane"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke);
        scn.MoveCardsToLocation(sector, scn.GetDSCard("car"));
        scn.MoveCardsToLSHand(scn.GetLSCard("lefty"));

        scn.SkipToLSTurn(Phase.CONTROL);
        putLukeOnWeatherVane(scn);
        // Dark's next control phase: its Cloud Car controls Cloud City and captures Luke (not a rescue).
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSUseCardAction(scn.GetLSCard("vane"), "Capture");
        scn.PassAllResponses();
        // Captured with nobody at Cloud City to escort him, Luke 'escapes' to Light's Used Pile.
        assertTrue(scn.GetLSUsedPile().contains(luke));

        awards.AssertNobodyEarned(ID);
    }

    /** Light plays Into The Ventilation Shaft, Lefty on Luke at Cloud City: Chasm Walkway; Dark passes. */
    private static void putLukeOnWeatherVane(VirtualTableScenario scn) {
        var luke = scn.GetLSCard("luke");
        scn.LSPlayCard(scn.GetLSCard("lefty"));
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        assertEquals(Zone.STACKED, luke.getZone());
        scn.DSPass();
    }
}
