package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Full Response (full-response), Plays group, 5 points.
 * Catalog wording: "You react to one battle with 3 or more cards."
 * <p>
 * Light's three Shistavanen Wolfmen react to the same battle (see {@link Reacts}). Counts are at least: the
 * third react reports it.
 */
public class Achievement_full_response_Tests {
    private static final String ID = "full-response";

    @Test
    public void FullResponseCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Full Response", row.name());
        assertEquals("You react to one battle with 3 or more cards.", row.description());
        assertEquals(5, row.points());
        assertEquals("Battle", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void ThreeWolfmenReactingToOneBattleEarnItForLightOnly() {
        var scn = Reacts.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        Reacts.darkBattles(scn);
        Reacts.react(scn, scn.GetLSCard("wolfman1"));
        Reacts.react(scn, scn.GetLSCard("wolfman2"));
        Reacts.react(scn, scn.GetLSCard("wolfman3"));
        scn.PassAllResponses();

        awards.AssertEarned(scn.LS, ID);
        assertEquals("3", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TwoWolfmenReactingDoNotEarnIt() {
        var scn = Reacts.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        Reacts.darkBattles(scn);
        Reacts.react(scn, scn.GetLSCard("wolfman1"));
        Reacts.react(scn, scn.GetLSCard("wolfman2"));
        scn.PassAllResponses();

        awards.AssertNobodyEarned(ID);
    }
}
