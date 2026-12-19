package com.gempukku.swccgo.achievements.b06;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Spare Parts (spare-parts), People, 3 points, Generic.
 * Catalog wording: "You have droids of 4 or more different model types on table."
 * <p>
 * Three droids of different model types wait on table; a fourth is deployed. Light: R2-D2 (astromech), C-3PO
 * (protocol), WED-9-M1 'Bantha' Droid (maintenance), then 2-1B (medical). Dark: EG-6 (power), MSE-6 'Mouse' Droid
 * (messenger), IT-O (interrogator), then EV-9D9 (supervisor).
 */
public class Achievement_spare_parts_Tests {
    private static final String ID = "spare-parts";

    private static VirtualTableScenario table() {
        return B06Table.open(
                new HashMap<>() {{
                    put("r2", "2_14");          // R2-D2 (Artoo-Detoo): astromech
                    put("c3po", "1_5");         // C-3PO (See-Threepio): protocol
                    put("wed", "1_32");         // WED-9-M1 'Bantha' Droid: maintenance
                    put("too_onebee", "3_1");   // 2-1B (Too-Onebee): medical
                    put("k3po", "3_12");        // K-3PO (Kay-Threepio): protocol again
                }},
                new HashMap<>() {{
                    put("eg6", "1_175");        // EG-6 (Eegee-Six): power
                    put("mouse", "1_188");      // MSE-6 'Mouse' Droid: messenger
                    put("ito", "2_93");         // IT-O (Eyetee-Oh): interrogator
                    put("ev9d9", "6_102");      // EV-9D9: supervisor
                }});
    }

    @Test
    public void SparePartsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Spare Parts", row.name());
        assertEquals("You have droids of 4 or more different model types on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Professions & Droids", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void FourthLightDroidModelDeployedEarnsItForLightOnly() {
        var scn = table();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("r2"), scn.GetLSCard("c3po"), scn.GetLSCard("wed"));

        // 2-1B deploys for 2: astromech, protocol, maintenance and medical.
        B06Table.lightDeploys(scn, scn.GetLSCard("too_onebee"), site, 2);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void FourthDarkDroidModelDeployedEarnsItForDarkOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("eg6"), scn.GetDSCard("mouse"), scn.GetDSCard("ito"));

        // EV-9D9 deploys for 3: power, messenger, interrogator and supervisor.
        B06Table.darkDeploys(scn, scn.GetDSCard("ev9d9"), site, 3);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void FourDroidsOfThreeModelTypesDoNotEarnIt() {
        var scn = table();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("r2"), scn.GetLSCard("c3po"), scn.GetLSCard("wed"));

        // K-3PO is a second protocol droid: still 3 model types.
        B06Table.lightDeploys(scn, scn.GetLSCard("k3po"), site, 3);

        awards.AssertNobodyEarned(ID);
    }
}
