package com.gempukku.swccgo.achievements.b04;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Avenge The Invasion (avenge-the-invasion), People, 3 points, Light Side.
 * Catalog wording: "You win a battle in which your Elom and an opponent's Imperial take part."
 * <p>
 * Light's Elom battles at Tatooine: Marketplace. Nobody draws battle destiny, so power alone decides.
 */
public class Achievement_avenge_the_invasion_Tests {
    private static final String ID = "avenge-the-invasion";

    private static VirtualTableScenario table() {
        return B04Table.open(
                new HashMap<>() {{
                    put("elom", "6_012");     // Elom (Jabba's Palace), power 1, +3 at same site as an Imperial
                    put("rebel1", "1_028");     // Rebel Trooper (Premiere), power 1
                    put("rebel2", "1_028");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");     // Stormtrooper (Premiere), power 1, Imperial
                    put("chevin", "6_099");     // Chevin (Jabba's Palace), power 2: not an Imperial
                }});
    }

    @Test
    public void AvengeTheInvasionCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Avenge The Invasion", row.name());
        assertEquals("You win a battle in which your Elom and an opponent's Imperial take part.", row.description());
        assertEquals(3, row.points());
        assertEquals("Species", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void ElomBeatingAStormtrooperEarnsItForLightOnly() {
        var scn = table();
        var site = B04Table.marketplace(scn);
        var elom = scn.GetLSCard("elom");
        B04Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, elom, scn.GetDSCard("trooper"));
        assertEquals(4, scn.GetPower(elom));

        // Elom 1 + 3 = 4 against 1: Dark owes 3.
        B04Table.lightBattlesAndWins(scn, site, 3);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ElomBeatingAChevinDoesNotEarnIt() {
        var scn = table();
        var site = B04Table.marketplace(scn);
        B04Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("elom"), scn.GetLSCard("rebel1"), scn.GetLSCard("rebel2"), scn.GetDSCard("chevin"));

        // Elom 1 + 1 + 1 = 3 against the Chevin's 2 (no Imperial there): Dark owes 1.
        B04Table.lightBattlesAndWins(scn, site, 1);

        awards.AssertNobodyEarned(ID);
    }
}
