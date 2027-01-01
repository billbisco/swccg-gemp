package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Incoming (incoming), Plays group, 3 points.
 * Catalog wording: "You react to a battle, or away from a battle."
 * <p>
 * A Shistavanen Wolfman moves to Dark's battle as a 'react' (see {@link Reacts}). The reacting player earns it.
 */
public class Achievement_incoming_Tests {
    private static final String ID = "incoming";

    @Test
    public void IncomingCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Incoming", row.name());
        assertEquals("You react to a battle, or away from a battle.", row.description());
        assertEquals(3, row.points());
        assertEquals("Battle", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void AWolfmanReactingToDarksBattleEarnsItForLightOnly() {
        var scn = Reacts.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        Reacts.darkBattles(scn);
        Reacts.react(scn, scn.GetLSCard("wolfman1"));
        scn.PassAllResponses();

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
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
