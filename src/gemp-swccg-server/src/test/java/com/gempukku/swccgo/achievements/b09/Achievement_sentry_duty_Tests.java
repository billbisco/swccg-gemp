package com.gempukku.swccgo.achievements.b09;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Sentry Duty (sentry-duty), Plays, 3 points, Generic.
 * Catalog wording: "You have a sentry Effect on table together with the character who doubles it: Hoth Sentry with
 * General McQuarrie on Hoth, Death Star Sentry with Corporal Grenwick on Death Star, or Yavin Sentry with Grondorn
 * Muse on Yavin 4."
 * <p>
 * The sentry Effect is already on its site; the partner is deployed from hand, which is when the board is checked.
 */
public class Achievement_sentry_duty_Tests {
    private static final String ID = "sentry-duty";

    private static VirtualTableScenario table() {
        return B09Table.open(
                new HashMap<>() {{
                    put("ridge", "3_62");       // Hoth: North Ridge (4th Marker)
                    put("hothSentry", "7_64");  // Hoth Sentry
                    put("mcquarrie", "7_18");   // General McQuarrie
                }},
                new HashMap<>() {{
                    put("corridor", "1_286");   // Death Star: Level 4 Military Corridor
                    put("dsSentry", "1_213");   // Death Star Sentry
                    put("grenwick", "7_171");   // Corporal Grenwick
                }});
    }

    @Test
    public void SentryDutyCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Sentry Duty", row.name());
        assertEquals("You have a sentry Effect on table together with the character who doubles it: Hoth Sentry with General McQuarrie on Hoth, Death Star Sentry with Corporal Grenwick on Death Star, or Yavin Sentry with Grondorn Muse on Yavin 4.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void GrenwickDeployingToTheDeathStarWithItsSentryEarnsItForDarkOnly() {
        var scn = table();
        var corridor = scn.GetDSCard("corridor");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(corridor);
        scn.AttachCardsTo(corridor, scn.GetDSCard("dsSentry"));

        B09Table.darkDeploys(scn, scn.GetDSCard("grenwick"), corridor, 6);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void McQuarrieDeployingToHothWithItsSentryEarnsItForLightOnly() {
        var scn = table();
        var ridge = scn.GetLSCard("ridge");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(ridge);
        scn.AttachCardsTo(ridge, scn.GetLSCard("hothSentry"));

        B09Table.lightDeploys(scn, scn.GetLSCard("mcquarrie"), ridge, 6);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void GrenwickDeployingOffTheDeathStarDoesNotEarnIt() {
        var scn = table();
        var corridor = scn.GetDSCard("corridor");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(corridor);
        scn.AttachCardsTo(corridor, scn.GetDSCard("dsSentry"));

        // Grenwick goes to Tatooine: Marketplace. His sentry is on table, but he is not on Death Star.
        B09Table.darkDeploys(scn, scn.GetDSCard("grenwick"), scn.GetDSStartingLocation(), 6);

        awards.AssertNobodyEarned(ID);
    }
}
