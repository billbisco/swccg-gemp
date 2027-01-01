package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * We Had No Choice (this-deal-is-getting-worse-all-the-time), Plays group, 1 point.
 * Catalog wording: "An opponent deploys Dark Deal on Bespin: Cloud City."
 * <p>
 * Renamed from This Deal Is Getting Worse All The Time (Bill); the id stays. Dark controls Bespin: Cloud City and three
 * Cloud City sites and deploys Dark Deal there; Light earns it. Presence Of The Force on the same location is the near miss.
 */
public class Achievement_this_deal_is_getting_worse_all_the_time_Tests {
    private static final String ID = "this-deal-is-getting-worse-all-the-time";

    @Test
    public void WeHadNoChoiceCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("We Had No Choice", row.name());
        assertEquals("An opponent deploys Dark Deal on Bespin: Cloud City.", row.description());
        assertEquals(1, row.points());
        assertEquals("Locations", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void DarkDeployingDarkDealOnCloudCityEarnsItForLightOnly() {
        var scn = DarkDeal.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        DarkDeal.darkDeploysOnCloudCity(scn, scn.GetDSCard("deal"));

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void DarkDeployingAnotherEffectThereDoesNotEarnIt() {
        var scn = DarkDeal.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        DarkDeal.darkDeploysOnCloudCity(scn, scn.GetDSCard("presence"));

        awards.AssertNobodyEarned(ID);
    }
}
