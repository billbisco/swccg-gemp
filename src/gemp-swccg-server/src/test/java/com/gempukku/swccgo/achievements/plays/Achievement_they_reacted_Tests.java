package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * They Reacted (they-reacted), Plays group, 1 point.
 * Catalog wording: "An opponent reacts to a battle with you, or away from a battle with you."
 * <p>
 * A Shistavanen Wolfman moves to Dark's battle as a 'react' (see {@link Reacts}). Dark, whose battle it is, earns it.
 */
public class Achievement_they_reacted_Tests {
    private static final String ID = "they-reacted";

    @Test
    public void TheyReactedCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("They Reacted", row.name());
        assertEquals("An opponent reacts to a battle with you, or away from a battle with you.", row.description());
        assertEquals(1, row.points());
        assertEquals("Battle", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void AWolfmanReactingToDarksBattleEarnsItForDarkOnly() {
        var scn = Reacts.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        Reacts.darkBattles(scn);
        Reacts.react(scn, scn.GetLSCard("wolfman1"));
        scn.PassAllResponses();

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void NotReactingDoesNotEarnIt() {
        var scn = Reacts.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        Reacts.darkBattles(scn);
        scn.PassAllResponses();
        scn.DSExpectDecision("weapons segment");

        awards.AssertNobodyEarned(ID);
    }
}
