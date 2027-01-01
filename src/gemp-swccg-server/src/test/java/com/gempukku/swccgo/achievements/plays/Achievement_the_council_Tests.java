package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * The Council (the-council), Plays group, 5 points.
 * Catalog wording: "You have 6 or more Jedi Knights and/or Jedi Masters on table (any mix)."
 * <p>
 * Five Jedi Masters (Depa Billaba, Mace Windu, Master Qui-Gon, Plo Koon, Yoda) are at Light's site and Light
 * deploys Ki-Adi-Mundi (ability 6, a Jedi Knight) there. Counts are at least.
 */
public class Achievement_the_council_Tests {
    private static final String ID = "the-council";

    @Test
    public void TheCouncilCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("The Council", row.name());
        assertEquals("You have 6 or more Jedi Knights and/or Jedi Masters on table (any mix).", row.description());
        assertEquals(5, row.points());
        assertEquals("Jedi & Sith", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void TheSixthJediEarnsItForLightOnly() {
        var scn = Deploys.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        Deploys.sixthJedi(scn);

        awards.AssertEarned(scn.LS, ID);
        assertEquals("6", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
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
