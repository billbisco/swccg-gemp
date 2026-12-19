package com.gempukku.swccgo.achievements.b04;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Klaatu Barada Nikto (klaatu-barada-nikto), People, 3 points, Dark Side.
 * Catalog wording: "You have Klaatu, Barada and another Nikto at the same site."
 * <p>
 * Klaatu and Barada wait on table; Dark deploys a Nikto to Jabba's Palace: Audience Chamber.
 */
public class Achievement_klaatu_barada_nikto_Tests {
    private static final String ID = "klaatu-barada-nikto";

    private static VirtualTableScenario table() {
        return B04Table.open(
                new HashMap<>() {{

                }},
                new HashMap<>() {{
                    put("klaatu", "6_112");     // Klaatu (Jabba's Palace), a Nikto
                    put("barada", "6_096");     // Barada (Jabba's Palace), a Klatooinian
                    put("nikto", "6_115");     // Nikto (Jabba's Palace), deploys only to a Jabba's Palace site
                }});
    }

    @Test
    public void KlaatuBaradaNiktoCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Klaatu Barada Nikto", row.name());
        assertEquals("You have Klaatu, Barada and another Nikto at the same site.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void NiktoDeployedToKlaatuAndBaradasSiteEarnsItForDarkOnly() {
        var scn = table();
        var chamber = B04Table.chamber(scn);
        B04Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(chamber, scn.GetDSCard("klaatu"), scn.GetDSCard("barada"));
        awards.AssertNobodyEarned(ID);

        // The Nikto deploys for 3 to the Audience Chamber: Klaatu, Barada and another Nikto there.
        B04Table.darkDeploys(scn, scn.GetDSCard("nikto"), chamber, 3);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void BaradaAtAnotherSiteDoesNotEarnIt() {
        var scn = table();
        var chamber = B04Table.chamber(scn);
        B04Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(chamber, scn.GetDSCard("klaatu"));
        scn.MoveCardsToLocation(B04Table.marketplace(scn), scn.GetDSCard("barada"));

        // The Nikto deploys to the Audience Chamber, but Barada is at Tatooine: Marketplace.
        B04Table.darkDeploys(scn, scn.GetDSCard("nikto"), chamber, 3);

        awards.AssertNobodyEarned(ID);
    }
}
