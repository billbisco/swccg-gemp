package com.gempukku.swccgo.achievements.b01;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Cantina Band (cantina-band), People, 5 points, Generic.
 * Catalog wording: "You win a battle in which all your characters are musicians."
 * <p>
 * Battles at Tatooine: Marketplace with too little ability for battle destiny, so power alone decides.
 */
public class Achievement_cantina_band_Tests {
    private static final String ID = "cantina-band";

    private static VirtualTableScenario table() {
        return B01Table.open(
                new HashMap<>() {{
                    put("kitonak1", "6_023");   // power 1, +1 at a Tatooine site
                    put("kitonak2", "6_023");
                    put("rebel", "1_028");      // Rebel Trooper, power 1, no musician
                }},
                new HashMap<>() {{
                    put("rappertunie", "7_198"); // power 3
                    put("techmor", "2_105");     // power 1
                    put("trooper", "1_194");     // Stormtrooper, power 1
                }});
    }

    @Test
    public void CantinaBandCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Cantina Band", row.name());
        assertEquals("You win a battle in which all your characters are musicians.", row.description());
        assertEquals(5, row.points());
        assertEquals("Professions & Droids", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void TwoKitonaksWinningABattleEarnItForLightOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("kitonak1"), scn.GetLSCard("kitonak2"), scn.GetDSCard("trooper"));

        // Kitonaks are power 2 each at a Tatooine site: 4 against the Stormtrooper's 1. Dark owes 3.
        B01Table.lightBattlesAndWins(scn, site, 3);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void RappertunieAndTechMorWinningABattleEarnItForDarkOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("rappertunie"), scn.GetDSCard("techmor"), scn.GetLSCard("rebel"));

        // 3 + 1 = 4 against the Rebel Trooper's 1. Light owes 3.
        B01Table.darkBattlesAndWins(scn, site, 3);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void AKitonakAndARebelTrooperWinningDoNotEarnIt() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("kitonak1"), scn.GetLSCard("rebel"), scn.GetDSCard("trooper"));

        // 2 + 1 = 3 against 1: Light wins, but the Rebel Trooper is no musician.
        B01Table.lightBattlesAndWins(scn, site, 2);

        awards.AssertNobodyEarned(ID);
    }
}
