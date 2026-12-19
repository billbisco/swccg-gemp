package com.gempukku.swccgo.achievements.b07;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Contract Killers (contract-killers), People, 3 points, Dark Side.
 * Catalog wording: "You have 3 or more assassins on table."
 * <p>
 * Dannik Jerriko and Kithaba wait at Tatooine: Marketplace; Dengar (all three assassins) is deployed there.
 * Near miss: the third card is Bossk, a bounty hunter but no assassin.
 */
public class Achievement_contract_killers_Tests {
    private static final String ID = "contract-killers";

    private static VirtualTableScenario table() {
        return B07Table.open(
                new HashMap<>(),
                new HashMap<>() {{
                    put("dannik", "2_84");     // Dannik Jerriko
                    put("kithaba", "6_111");     // Kithaba
                    put("dengar", "4_100");     // Dengar
                    put("bossk", "4_92");     // Bossk: not an assassin
                }});
    }

    @Test
    public void ContractKillersCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Contract Killers", row.name());
        assertEquals("You have 3 or more assassins on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Professions & Droids", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void ThirdAssassinDeployedEarnsItForDarkOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("dannik"), scn.GetDSCard("kithaba"));

        B07Table.darkDeploys(scn, scn.GetDSCard("dengar"), site, 6);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TwoAssassinsAndBosskDoNotEarnIt() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("dannik"), scn.GetDSCard("kithaba"));

        B07Table.darkDeploys(scn, scn.GetDSCard("bossk"), site, 6);

        awards.AssertNobodyEarned(ID);
    }
}
