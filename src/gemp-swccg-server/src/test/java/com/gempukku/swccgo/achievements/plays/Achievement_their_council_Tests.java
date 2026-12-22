package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Their Council (their-council), Plays group, 1 point.
 * Catalog wording: "An opponent has 6 or more Jedi Knights and/or Jedi Masters on table (any mix)."
 * <p>
 * Light deploys its sixth Jedi (see The Council). Dark earns it.
 */
public class Achievement_their_council_Tests {
    private static final String ID = "their-council";

    @Test
    public void TheirCouncilCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Their Council", row.name());
        assertEquals("An opponent has 6 or more Jedi Knights and/or Jedi Masters on table (any mix).", row.description());
        assertEquals(1, row.points());
        assertEquals("Jedi & Sith", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void LightsSixthJediEarnsItForDarkOnly() {
        var scn = Deploys.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        Deploys.sixthJedi(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void FiveJediAndATrooperDoNotEarnIt() {
        var scn = Deploys.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        Deploys.fiveJediAndATrooper(scn);

        awards.AssertNobodyEarned(ID);
    }
}
