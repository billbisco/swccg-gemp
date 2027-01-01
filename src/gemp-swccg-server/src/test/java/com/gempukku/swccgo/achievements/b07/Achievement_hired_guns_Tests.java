package com.gempukku.swccgo.achievements.b07;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Hired Guns (hired-guns), People, 3 points, Generic.
 * Catalog wording: "You have 2 or more mercenaries on table."
 * <p>
 * Bill, 18 Dec 2026: 2 mercenaries, so Light can earn it with Decipher-era cards alone.
 * Dark: an Abyssin waits at Tatooine: Marketplace; the second Abyssin is deployed there.
 * Light: Rakes Jevorik (15_12) waits at Light's starting site; Doallyn (6_38, gambler and mercenary) is deployed there.
 * Near misses: Dark's second card is Wooof (a smuggler, no mercenary); Light's second card is a Rebel Guard (1_26, no
 * mercenary) deployed beside Rakes Jevorik.
 */
public class Achievement_hired_guns_Tests {
    private static final String ID = "hired-guns";

    private static VirtualTableScenario table() {
        return B07Table.open(
                new HashMap<>() {{
                    put("rakes", "15_12");     // Rakes Jevorik
                    put("doallyn", "6_38");     // Doallyn
                    put("guard", "1_26");     // Rebel Guard: no mercenary
                }},
                new HashMap<>() {{
                    put("abyssin1", "6_91");     // Abyssin
                    put("abyssin2", "6_91");
                    put("wooof", "6_136");     // Wooof: a smuggler
                }});
    }

    @Test
    public void HiredGunsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Hired Guns", row.name());
        assertEquals("You have 2 or more mercenaries on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Professions & Droids", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void SecondAbyssinDeployedEarnsItForDarkOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("abyssin1"));

        B07Table.darkDeploys(scn, scn.GetDSCard("abyssin2"), site, 6);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void DoallynJoiningRakesJevorikEarnsItForLightOnly() {
        var scn = table();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("rakes"));

        B07Table.lightDeploys(scn, scn.GetLSCard("doallyn"), site, 6);

        assertEquals(site, scn.GetLSCard("doallyn").getAtLocation());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void OneMercenaryAndASmugglerDoNotEarnIt() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("abyssin1"));

        B07Table.darkDeploys(scn, scn.GetDSCard("wooof"), site, 6);

        assertEquals(site, scn.GetDSCard("wooof").getAtLocation());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void RakesJevorikAndARebelGuardDoNotEarnIt() {
        var scn = table();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("rakes"));

        B07Table.lightDeploys(scn, scn.GetLSCard("guard"), site, 6);

        assertEquals(site, scn.GetLSCard("guard").getAtLocation());
        awards.AssertNobodyEarned(ID);
    }
}
