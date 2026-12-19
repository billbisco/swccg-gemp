package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Pray I Don't Alter It Any Further (pray-i-dont-alter-it-any-further), Plays group, 5 points.
 * Catalog wording: "You deploy Dark Deal on Bespin: Cloud City."
 * <p>
 * Dark controls Bespin: Cloud City and three Cloud City sites and deploys Dark Deal there. Presence Of The Force on the
 * same location is the near miss.
 */
public class Achievement_pray_i_dont_alter_it_any_further_Tests {
    private static final String ID = "pray-i-dont-alter-it-any-further";

    @Test
    public void PrayIDontAlterItAnyFurtherCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Pray I Don't Alter It Any Further", row.name());
        assertEquals("You deploy Dark Deal on Bespin: Cloud City.", row.description());
        assertEquals(5, row.points());
        assertEquals("Locations", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void DeployingDarkDealOnCloudCityEarnsItForDarkOnly() {
        var scn = DarkDeal.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        DarkDeal.darkDeploysOnCloudCity(scn, scn.GetDSCard("deal"));

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void DeployingAnotherEffectThereDoesNotEarnIt() {
        var scn = DarkDeal.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        DarkDeal.darkDeploysOnCloudCity(scn, scn.GetDSCard("presence"));

        awards.AssertNobodyEarned(ID);
    }
}
