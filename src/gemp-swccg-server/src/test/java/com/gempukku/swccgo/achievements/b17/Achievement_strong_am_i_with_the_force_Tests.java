package com.gempukku.swccgo.achievements.b17;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Strong Am I With The Force (strong-am-i-with-the-force), Force group, 5 points, Generic.
 * Catalog wording: "You retrieve 5 or more Force in one turn."
 * <p>
 * Retrieval in one turn (see RetrievalTable). The count starts again each turn.
 */
public class Achievement_strong_am_i_with_the_force_Tests {
    private static final String ID = "strong-am-i-with-the-force";

    @Test
    public void StrongAmIWithTheForceCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Strong Am I With The Force", row.name());
        assertEquals("You retrieve 5 or more Force in one turn.", row.description());
        assertEquals(5, row.points());
        assertEquals("Force", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void FiveInOneTurnEarnItForLightOnly() {
        var scn = RetrievalTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        RetrievalTable.setUp(scn);
        RetrievalTable.lightStarfighters(scn, 5);
        scn.SkipToLSTurn(Phase.CONTROL);
        RetrievalTable.lightAllWings(scn, 5);

        awards.AssertEarned(scn.LS, ID);
        assertEquals("5", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void FiveInOneTurnEarnItForDarkOnly() {
        var scn = RetrievalTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        RetrievalTable.setUp(scn);
        RetrievalTable.darkStarfighters(scn, 5);
        scn.SkipToPhase(Phase.CONTROL);
        RetrievalTable.darkShortRangeFighters(scn, 5);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void FourInOneTurnDoNotEarnIt() {
        var scn = RetrievalTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        RetrievalTable.setUp(scn);
        RetrievalTable.lightStarfighters(scn, 4);
        scn.SkipToLSTurn(Phase.CONTROL);
        RetrievalTable.lightAllWings(scn, 4);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void FourThisTurnAndFourNextTurnDoNotEarnIt() {
        var scn = RetrievalTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        RetrievalTable.setUp(scn);
        RetrievalTable.lightStarfighters(scn, 4);
        RetrievalTable.lightTroopers(scn, 4);
        scn.SkipToLSTurn(Phase.CONTROL);
        RetrievalTable.lightAllWings(scn, 4);
        scn.SkipToLSTurn(Phase.CONTROL);
        RetrievalTable.lightWindChimes(scn, 4);

        // 8 in the game (Luminous Beings Are We), never 5 in one turn.
        awards.AssertNobodyEarned(ID);
        awards.AssertEarned(scn.LS, "luminous-beings-are-we");
    }
}
