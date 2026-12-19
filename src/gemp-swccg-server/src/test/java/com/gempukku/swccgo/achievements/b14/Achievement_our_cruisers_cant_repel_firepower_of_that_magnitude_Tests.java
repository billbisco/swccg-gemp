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
 * Our Cruisers Can't Repel Firepower Of That Magnitude (our-cruisers-cant-repel-firepower-of-that-magnitude), Ships and places, 1 point, Light Side.
 * Catalog wording: "Your Star Cruiser is lost."
 * Dark's two Imperial-Class Star Destroyers (1_302) beat Light's Mon Calamari Star Cruiser (9_79) at Kashyyyk (2_64)
 * and Light forfeits the Star Cruiser to the battle damage.
 * Near miss: Light pays the battle damage from its Reserve Deck and the Star Cruiser survives.
 */
public class Achievement_our_cruisers_cant_repel_firepower_of_that_magnitude_Tests {
    private static final String ID = "our-cruisers-cant-repel-firepower-of-that-magnitude";

    /** Dark's two Imperial-Class Star Destroyers (1_302) face Light's Mon Calamari Star Cruiser (9_79) at Kashyyyk (2_64). */
    private static VirtualTableScenario ready() {
        var scn = FleetHarness.scenario(
                Map.of("kashyyyk", "2_64", "cruiser", "9_79"),
                Map.of("isd1", "1_302", "isd2", "1_302"));
        scn.StartGame();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveLocationToTable(kashyyyk);
        scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard("cruiser"), scn.GetDSCard("isd1"), scn.GetDSCard("isd2"));
        return scn;
    }

    /** Dark battles: 8 + 8 = 16 against the Star Cruiser's 7, so Light owes 9. */
    private static void darkWins(VirtualTableScenario scn) {
        FleetHarness.darkBattlesAndWins(scn, scn.GetLSCard("kashyyyk"), 9);
    }

    @Test
    public void TheStarCruiserForfeitedToBattleDamageEarnsItForLightOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        darkWins(scn);
        // Light forfeits the Star Cruiser (forfeit 9 covers the 9).
        scn.LSPayBattleDamageFromCardInPlay(scn.GetLSCard("cruiser"));

        assertFalse(scn.IsActiveBattle());
        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("cruiser").getZone());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void AStarCruiserThatSurvivesTheBattleEarnsNothing() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        darkWins(scn);
        // Light loses 9 cards from its Reserve Deck and keeps the Star Cruiser.
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();

        assertFalse(scn.IsActiveBattle());
        assertEquals(Zone.AT_LOCATION, scn.GetLSCard("cruiser").getZone());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void OurCruisersCantRepelFirepowerOfThatMagnitudeCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Our Cruisers Can't Repel Firepower Of That Magnitude", row.name());
        assertEquals("Your Star Cruiser is lost.", row.description());
        assertEquals(1, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Light Side", row.side());
    }
}
