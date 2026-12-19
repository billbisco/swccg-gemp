package com.gempukku.swccgo.achievements.b14;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * Engage Those Star Destroyers (engage-those-star-destroyers), Ships and places, 3 points, Light Side.
 * Catalog wording: "An opponent's Star Destroyer is lost in a battle you win."
 * Light's two Mon Calamari Star Cruisers (9_79) beat Dark's Imperial-Class Star Destroyer (1_302) at Kashyyyk (2_64)
 * and Dark forfeits the Star Destroyer to the battle damage.
 * Near miss: Dark pays the battle damage from its Reserve Deck, so no Star Destroyer is lost.
 */
public class Achievement_engage_those_star_destroyers_Tests {
    private static final String ID = "engage-those-star-destroyers";

    /** Light's two Mon Calamari Star Cruisers (9_79) face Dark's Imperial-Class Star Destroyer (1_302) at Kashyyyk (2_64). */
    private static VirtualTableScenario ready() {
        var scn = FleetHarness.scenario(
                Map.of("kashyyyk", "2_64", "cruiser1", "9_79", "cruiser2", "9_79"),
                Map.of("isd", "1_302"));
        scn.StartGame();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveLocationToTable(kashyyyk);
        scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard("cruiser1"), scn.GetLSCard("cruiser2"), scn.GetDSCard("isd"));
        return scn;
    }

    /** Light battles: 7 + 7 = 14 against the Star Destroyer's 8, so Dark owes 6. */
    private static void lightWins(VirtualTableScenario scn) {
        FleetHarness.lightBattlesAndWins(scn, scn.GetLSCard("kashyyyk"), 6);
    }

    @Test
    public void TheStarDestroyerForfeitedInABattleLightWinsEarnsItForLightOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        lightWins(scn);
        // Dark forfeits the Star Destroyer (forfeit 9 covers the 6).
        scn.DSPayBattleDamageFromCardInPlay(scn.GetDSCard("isd"));

        assertFalse(scn.IsActiveBattle());
        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("isd").getZone());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void PayingTheDamageFromTheReserveDeckEarnsNothing() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        lightWins(scn);
        // Dark loses 6 cards from its Reserve Deck and keeps the Star Destroyer.
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();

        assertFalse(scn.IsActiveBattle());
        assertEquals(Zone.AT_LOCATION, scn.GetDSCard("isd").getZone());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void EngageThoseStarDestroyersCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Engage Those Star Destroyers", row.name());
        assertEquals("An opponent's Star Destroyer is lost in a battle you win.", row.description());
        assertEquals(3, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Light Side", row.side());
    }
}
