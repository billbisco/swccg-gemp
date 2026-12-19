package com.gempukku.swccgo.achievements.b28;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Sworn Protectors (sworn-protectors), People, 3 points, Dark Side.
 * Catalog wording: "You win a battle in which your Royal Guard armed with a Force Pike takes part."
 * <p>
 * A Royal Guard (Death Star II, power 3), with or without a Force Pike (Death Star II), battles a Rebel Trooper (power 1)
 * at Tatooine: Marketplace. Nobody draws battle destiny.
 */
public class Achievement_sworn_protectors_Tests {
    private static final String ID = "sworn-protectors";

    private static VirtualTableScenario table() {
        return B28Table.open(
                new HashMap<>() {{
                    put("rebel", "1_28");       // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("guard", "9_119");      // Royal Guard
                    put("pike", "9_179");       // Force Pike
                }});
    }

    @Test
    public void SwornProtectorsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Sworn Protectors", row.name());
        assertEquals("You win a battle in which your Royal Guard armed with a Force Pike takes part.", row.description());
        assertEquals(3, row.points());
        assertEquals("Professions & Droids", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void RoyalGuardWithAForcePikeWinningEarnsItForDarkOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("guard"), scn.GetLSCard("rebel"));
        scn.AttachCardsTo(scn.GetDSCard("guard"), scn.GetDSCard("pike"));

        // Royal Guard 3 against the Rebel Trooper's 1.
        B28Table.darkBattlesAndWins(scn, marketplace, 2);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void UnarmedRoyalGuardWinningDoesNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("guard"), scn.GetLSCard("rebel"));

        B28Table.darkBattlesAndWins(scn, marketplace, 2);

        awards.AssertNobodyEarned(ID);
    }
}
