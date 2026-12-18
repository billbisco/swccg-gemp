package com.gempukku.swccgo.achievements.b17;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * The Force Will Be With You, Always (the-force-will-be-with-you-always), Force group, 5 points, Generic.
 * Catalog wording: "You retrieve 10 or more Force in one game."
 * <p>
 * Two "X = copies on table" Interrupts in one game: All Wings Report In (X-wings) and Nar Shaddaa Wind Chimes
 * (Rebel Troopers) for Light, Short Range Fighters and Abyssin Ornament for Dark (see RetrievalTable).
 */
public class Achievement_the_force_will_be_with_you_always_Tests {
    private static final String ID = "the-force-will-be-with-you-always";

    @Test
    public void TheForceWillBeWithYouAlwaysCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("The Force Will Be With You, Always", row.name());
        assertEquals("You retrieve 10 or more Force in one game.", row.description());
        assertEquals(5, row.points());
        assertEquals("Force", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void FivePlusFiveEarnItForLightOnly() {
        var scn = RetrievalTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        RetrievalTable.setUp(scn);
        RetrievalTable.lightStarfighters(scn, 5);
        RetrievalTable.lightTroopers(scn, 5);
        scn.SkipToLSTurn(Phase.CONTROL);
        RetrievalTable.lightAllWings(scn, 5);
        awards.AssertNotEarned(scn.LS, ID);
        scn.DSPass();
        RetrievalTable.lightWindChimes(scn, 5);

        // 5 + 5 = 10.
        awards.AssertEarned(scn.LS, ID);
        assertEquals("10", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void FivePlusFiveEarnItForDarkOnly() {
        var scn = RetrievalTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        RetrievalTable.setUp(scn);
        RetrievalTable.darkStarfighters(scn, 5);
        RetrievalTable.darkTroopers(scn, 5);
        scn.SkipToPhase(Phase.CONTROL);
        RetrievalTable.darkShortRangeFighters(scn, 5);
        scn.LSPass();
        RetrievalTable.darkAbyssinOrnament(scn, 5);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void FivePlusFourDoNotEarnIt() {
        var scn = RetrievalTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        RetrievalTable.setUp(scn);
        RetrievalTable.lightStarfighters(scn, 5);
        RetrievalTable.lightTroopers(scn, 4);
        scn.SkipToLSTurn(Phase.CONTROL);
        RetrievalTable.lightAllWings(scn, 5);
        scn.DSPass();
        RetrievalTable.lightWindChimes(scn, 4);

        // 5 + 4 = 9.
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void FiveThisTurnAndFiveNextTurnStillCount() {
        var scn = RetrievalTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        RetrievalTable.setUp(scn);
        RetrievalTable.lightStarfighters(scn, 5);
        RetrievalTable.lightTroopers(scn, 5);
        scn.SkipToLSTurn(Phase.CONTROL);
        RetrievalTable.lightAllWings(scn, 5);
        scn.SkipToLSTurn(Phase.CONTROL);
        RetrievalTable.lightWindChimes(scn, 5);

        // The count is for the game, not the turn.
        awards.AssertEarned(scn.LS, ID);
    }
}
