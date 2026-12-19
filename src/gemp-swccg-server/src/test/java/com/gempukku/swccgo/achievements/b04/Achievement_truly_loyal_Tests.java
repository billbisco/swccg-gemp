package com.gempukku.swccgo.achievements.b04;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Truly Loyal (truly-loyal), People, 3 points, Dark Side.
 * Catalog wording: "You win a battle in which your Ephant Mon and your Jabba both take part."
 * <p>
 * Ephant Mon and Jabba The Hutt battle a Rebel Trooper at Tatooine: Marketplace. Nobody draws battle destiny, so
 * power alone decides.
 */
public class Achievement_truly_loyal_Tests {
    private static final String ID = "truly-loyal";

    private static VirtualTableScenario table() {
        return B04Table.open(
                new HashMap<>() {{
                    put("rebel", "1_028");     // Rebel Trooper (Premiere), power 1
                }},
                new HashMap<>() {{
                    put("ephant", "6_101");     // Ephant Mon (Jabba's Palace), power 2, +2 with Jabba in a battle
                    put("jabba", "6_109");     // Jabba The Hutt (Jabba's Palace), power 3
                    put("chevin", "6_099");     // Chevin (Jabba's Palace), power 2: not a Jabba
                }});
    }

    @Test
    public void TrulyLoyalCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Truly Loyal", row.name());
        assertEquals("You win a battle in which your Ephant Mon and your Jabba both take part.", row.description());
        assertEquals(3, row.points());
        assertEquals("Jabba's Palace", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void EphantMonAndJabbaWinningABattleEarnItForDarkOnly() {
        var scn = table();
        var site = B04Table.marketplace(scn);
        B04Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("ephant"), scn.GetDSCard("jabba"), scn.GetLSCard("rebel"));

        // Ephant Mon 2 + 2 (with Jabba in a battle) + Jabba 3 = 7 against 1: Light owes 6.
        B04Table.darkBattlesAndWins(scn, site, 6);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void EphantMonAndAChevinWinningDoNotEarnIt() {
        var scn = table();
        var site = B04Table.marketplace(scn);
        B04Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("ephant"), scn.GetDSCard("chevin"), scn.GetLSCard("rebel"));

        // Ephant Mon 2 + Chevin 2 = 4 against 1: Dark wins without Jabba. Light owes 3.
        B04Table.darkBattlesAndWins(scn, site, 3);

        awards.AssertNobodyEarned(ID);
    }
}
