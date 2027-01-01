package com.gempukku.swccgo.achievements.b04;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Palace Guards (palace-guards), People, 3 points, Dark Side.
 * Catalog wording: "You win a battle you are defending at a Jabba's Palace site in which 2 or more of your Gamorreans, Niktos or Weequay take part."
 * <p>
 * A Gamorrean Guard and a Nikto stand at Jabba's Palace: Audience Chamber against a Rebel Trooper. Nobody draws
 * battle destiny, so power alone decides.
 */
public class Achievement_palace_guards_Tests {
    private static final String ID = "palace-guards";

    private static VirtualTableScenario table() {
        return B04Table.open(
                new HashMap<>() {{
                    put("rebel", "1_028");     // Rebel Trooper (Premiere), power 1
                }},
                new HashMap<>() {{
                    put("guard", "6_105");     // Gamorrean Guard (Jabba's Palace), power 4
                    put("nikto", "6_115");     // Nikto (Jabba's Palace), power 2, +2 defending a battle at a Jabba's Palace site
                }});
    }

    @Test
    public void PalaceGuardsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Palace Guards", row.name());
        assertEquals("You win a battle you are defending at a Jabba's Palace site in which 2 or more of your Gamorreans, Niktos or Weequay take part.", row.description());
        assertEquals(3, row.points());
        assertEquals("Jabba's Palace", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void DefendingAtTheAudienceChamberAndWinningEarnsItForDarkOnly() {
        var scn = table();
        var chamber = B04Table.chamber(scn);
        var nikto = scn.GetDSCard("nikto");
        B04Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(chamber, scn.GetDSCard("guard"), nikto, scn.GetLSCard("rebel"));

        // Light attacks. Gamorrean Guard 4 + Nikto 2 + 2 (defending at a Jabba's Palace site) = 8 against 1: Light owes 7.
        B04Table.lightBattlesAndLoses(scn, chamber, 7);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void AttackingAtTheAudienceChamberAndWinningDoesNotEarnIt() {
        var scn = table();
        var chamber = B04Table.chamber(scn);
        B04Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(chamber, scn.GetDSCard("guard"), scn.GetDSCard("nikto"), scn.GetLSCard("rebel"));

        // Dark attacks: Gamorrean Guard 4 + Nikto 2 = 6 against 1. Dark wins, but not defending. Light owes 5.
        B04Table.darkBattlesAndWins(scn, chamber, 5);

        awards.AssertNobodyEarned(ID);
    }
}
