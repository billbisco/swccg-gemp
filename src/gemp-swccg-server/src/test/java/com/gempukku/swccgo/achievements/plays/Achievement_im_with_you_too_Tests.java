package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * I'm With You Too (im-with-you-too), Plays group, 5 points.
 * Catalog wording: "You have That's One, Count Me In, and I'm With You Too all on table."
 * <p>
 * That's One is on Chewie and Count Me In on Leia; Light deploys I'm With You Too on Luke.
 */
public class Achievement_im_with_you_too_Tests {
    private static final String ID = "im-with-you-too";

    @Test
    public void ImWithYouTooCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("I'm With You Too", row.name());
        assertEquals("You have That's One, Count Me In, and I'm With You Too all on table.", row.description());
        assertEquals(5, row.points());
        assertEquals("Interrupts & Effects", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void DeployingImWithYouTooOnLukeEarnsItForLightOnly() {
        var scn = Deploys.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        Deploys.completeTheChain(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ThatsOneAndCountMeInAloneDoNotEarnIt() {
        var scn = Deploys.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        Deploys.twoOfTheChain(scn);

        awards.AssertNobodyEarned(ID);
    }
}
