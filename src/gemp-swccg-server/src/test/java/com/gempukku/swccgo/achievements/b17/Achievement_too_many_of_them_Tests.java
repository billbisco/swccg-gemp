package com.gempukku.swccgo.achievements.b17;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Too Many Of Them (too-many-of-them), Force group, 3 points, Generic.
 * Catalog wording: "Your Abyssin Ornament, Nar Shaddaa Wind Chimes, Short Range Fighters or All Wings Report In retrieves 4 or more Force."
 * <p>
 * All Wings Report In, Short Range Fighters, Nar Shaddaa Wind Chimes and Abyssin Ornament retrieve X, the copies of
 * the targeted card you have on table (see RetrievalTable). 4 copies make it.
 */
public class Achievement_too_many_of_them_Tests {
    private static final String ID = "too-many-of-them";

    @Test
    public void TooManyOfThemCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Too Many Of Them", row.name());
        assertEquals("Your Abyssin Ornament, Nar Shaddaa Wind Chimes, Short Range Fighters or All Wings Report In retrieves 4 or more Force.", row.description());
        assertEquals(3, row.points());
        assertEquals("Force", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void FourXWingsEarnItForLightOnly() {
        var scn = RetrievalTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        RetrievalTable.setUp(scn);
        RetrievalTable.lightStarfighters(scn, 4);
        scn.SkipToLSTurn(Phase.CONTROL);
        RetrievalTable.lightAllWings(scn, 4);

        awards.AssertEarned(scn.LS, ID);
        assertEquals("4", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void FourStormtroopersWithAbyssinOrnamentEarnItForDarkOnly() {
        var scn = RetrievalTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        RetrievalTable.setUp(scn);
        RetrievalTable.darkTroopers(scn, 4);
        scn.SkipToPhase(Phase.CONTROL);
        RetrievalTable.darkAbyssinOrnament(scn, 4);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ThreeXWingsDoNotEarnIt() {
        var scn = RetrievalTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        RetrievalTable.setUp(scn);
        RetrievalTable.lightStarfighters(scn, 3);
        scn.SkipToLSTurn(Phase.CONTROL);
        RetrievalTable.lightAllWings(scn, 3);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void FourRetrievedByTwoOtherCardsDoNotEarnIt() {
        var scn = RetrievalTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        RetrievalTable.setUp(scn);
        RetrievalTable.lightStarfighters(scn, 2);
        RetrievalTable.lightTroopers(scn, 2);
        scn.SkipToLSTurn(Phase.CONTROL);
        RetrievalTable.lightAllWings(scn, 2);
        scn.DSPass();
        RetrievalTable.lightWindChimes(scn, 2);

        // 4 in all, but no one card retrieved 4.
        awards.AssertNobodyEarned(ID);
    }
}
