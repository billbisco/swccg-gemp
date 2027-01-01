package com.gempukku.swccgo.achievements.b01;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Drunkards, Gamblers And Fools (drunkards-gamblers-and-fools), Species, 3 points, Generic.
 * Catalog wording: "You have 3 or more Devaronians on table."
 * <p>
 * Added by Bill 23 Dec 2026. The name is from Devaronian's lore: "Regarded as drunkards, gamblers and fools by many
 * species." Light: three Devaronians (6_010). Dark has one Devaronian, Labria (1_184); it can earn it only with two
 * Devaronians won as sabacc stakes, which are stolen and become Dark's (StealOneCardIntoCardPileEffect sets the owner).
 */
public class Achievement_drunkards_gamblers_and_fools_Tests {
    private static final String ID = "drunkards-gamblers-and-fools";

    private static VirtualTableScenario table() {
        return B01Table.open(
                new HashMap<>() {{
                    put("dev1", "6_010");
                    put("dev2", "6_010");
                    put("dev3", "6_010");
                }},
                new HashMap<>() {{
                    put("labria", "1_184");
                }});
    }

    @Test
    public void DrunkardsGamblersAndFoolsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Drunkards, Gamblers And Fools", row.name());
        assertEquals("You have 3 or more Devaronians on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Species", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void ThirdDevaronianDeployedEarnsItForLightOnly() {
        var scn = table();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("dev1"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("dev2"));
        awards.AssertNobodyEarned(ID);

        B01Table.lightDeploys(scn, scn.GetLSCard("dev3"), site, 3);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TwoDevaroniansDoNotEarnIt() {
        var scn = table();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("dev1"));

        B01Table.lightDeploys(scn, scn.GetLSCard("dev2"), site, 3);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void LabriaWithTwoDevaroniansWonInSabaccEarnsItForDark() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // Two Devaronians won as sabacc stakes: stealing makes Dark their owner, then Dark has them on table.
        var won1 = scn.GetLSCard("dev1");
        var won2 = scn.GetLSCard("dev2");
        won1.setOwner(scn.DS);
        won2.setOwner(scn.DS);
        scn.MoveCardsToLocation(site, won1, won2);
        awards.AssertNobodyEarned(ID);

        B01Table.darkDeploys(scn, scn.GetDSCard("labria"), site, 3);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void LabriaWithLightsDevaroniansDoesNotEarnItForDark() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // Light's own two Devaronians are not Dark's.
        scn.MoveCardsToLocation(site, scn.GetLSCard("dev1"), scn.GetLSCard("dev2"));

        B01Table.darkDeploys(scn, scn.GetDSCard("labria"), site, 3);

        awards.AssertNobodyEarned(ID);
    }
}
