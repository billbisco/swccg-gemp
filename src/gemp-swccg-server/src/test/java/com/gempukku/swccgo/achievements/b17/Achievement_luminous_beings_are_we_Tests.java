package com.gempukku.swccgo.achievements.b17;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Luminous Beings Are We (luminous-beings-are-we), Force group, 3 points, Generic.
 * Catalog wording: "You retrieve 5 or more Force in one game."
 * <p>
 * Every card retrieved is one Force: All Wings Report In and Short Range Fighters retrieve X, the copies of the
 * targeted starfighter on table (see RetrievalTable). The count is for the whole game.
 */
public class Achievement_luminous_beings_are_we_Tests {
    private static final String ID = "luminous-beings-are-we";

    @Test
    public void LuminousBeingsAreWeCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Luminous Beings Are We", row.name());
        assertEquals("You retrieve 5 or more Force in one game.", row.description());
        assertEquals(3, row.points());
        assertEquals("Force", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void FiveRetrievedWithAllWingsReportInEarnItForLightOnly() {
        var scn = RetrievalTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        RetrievalTable.setUp(scn);
        RetrievalTable.lightStarfighters(scn, 5);
        scn.SkipToLSTurn(Phase.CONTROL);
        // 5 X-wings on table, destiny 0 < 5: retrieve 5.
        RetrievalTable.lightAllWings(scn, 5);

        awards.AssertEarned(scn.LS, ID);
        assertEquals("5", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void FiveRetrievedWithShortRangeFightersEarnItForDarkOnly() {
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
    public void FourRetrievedDoNotEarnIt() {
        var scn = RetrievalTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        RetrievalTable.setUp(scn);
        RetrievalTable.lightStarfighters(scn, 4);
        scn.SkipToLSTurn(Phase.CONTROL);
        // 4 X-wings: retrieve 4, one short.
        RetrievalTable.lightAllWings(scn, 4);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void FourThisTurnAndFourNextTurnAddUpInTheGame() {
        var scn = RetrievalTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        RetrievalTable.setUp(scn);
        RetrievalTable.lightStarfighters(scn, 4);
        RetrievalTable.lightTroopers(scn, 4);
        scn.SkipToLSTurn(Phase.CONTROL);
        RetrievalTable.lightAllWings(scn, 4);
        awards.AssertNobodyEarned(ID);
        scn.SkipToLSTurn(Phase.CONTROL);
        // 4 Rebel Troopers: Nar Shaddaa Wind Chimes retrieves 4 more. 8 in the game, reported once.
        RetrievalTable.lightWindChimes(scn, 4);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }
}
