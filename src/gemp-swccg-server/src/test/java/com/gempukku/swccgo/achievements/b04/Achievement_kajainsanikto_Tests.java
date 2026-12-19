package com.gempukku.swccgo.achievements.b04;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Kajain'sa'Nikto (kajainsanikto), People, 3 points, Dark Side.
 * Catalog wording: "You have 3 or more Niktos on table."
 * <p>
 * Two Niktos wait at Jabba's Palace: Audience Chamber; Dark deploys one more character there.
 */
public class Achievement_kajainsanikto_Tests {
    private static final String ID = "kajainsanikto";

    private static VirtualTableScenario table() {
        return B04Table.open(
                new HashMap<>() {{

                }},
                new HashMap<>() {{
                    put("nikto1", "6_115");     // Nikto (Jabba's Palace), deploys only to a Jabba's Palace site
                    put("nikto2", "6_115");
                    put("nikto3", "6_115");
                    put("barada", "6_096");     // Barada (Jabba's Palace): a Klatooinian, not a Nikto
                }});
    }

    @Test
    public void KajainsaNiktoCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Kajain'sa'Nikto", row.name());
        assertEquals("You have 3 or more Niktos on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Species", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void ThirdNiktoDeployedEarnsItForDarkOnly() {
        var scn = table();
        var chamber = B04Table.chamber(scn);
        B04Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(chamber, scn.GetDSCard("nikto1"), scn.GetDSCard("nikto2"));
        awards.AssertNobodyEarned(ID);

        // A third Nikto deploys for 3: 3 Niktos on table.
        B04Table.darkDeploys(scn, scn.GetDSCard("nikto3"), chamber, 3);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TwoNiktosAndBaradaDoNotEarnIt() {
        var scn = table();
        var chamber = B04Table.chamber(scn);
        B04Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(chamber, scn.GetDSCard("nikto1"), scn.GetDSCard("nikto2"));

        // Barada deploys for 5: he is a Klatooinian, so still only 2 Niktos.
        B04Table.darkDeploys(scn, scn.GetDSCard("barada"), chamber, 5);

        awards.AssertNobodyEarned(ID);
    }
}
