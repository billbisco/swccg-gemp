package com.gempukku.swccgo.achievements.b20;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Begin The Evacuation (begin-the-evacuation), Force, 3 points, Light Side.
 * Catalog wording: "Your The First Transport Is Away! retrieves 6 or more Force."
 * <p>
 * Played with real cards in UtinniRetrievalTable: Luminous, a Medium Transport, flies from Hoth: Echo Docking Bay
 * to Ord Mantell, where The First Transport Is Away! waits. X = twice the passengers aboard when it deploys.
 */
public class Achievement_begin_the_evacuation_Tests {
    private static final String ID = "begin-the-evacuation";

    @Test
    public void BeginTheEvacuationCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Begin The Evacuation", row.name());
        assertEquals("Your The First Transport Is Away! retrieves 6 or more Force.", row.description());
        assertEquals(3, row.points());
        assertEquals("Force", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void ThreePassengersRetrieveSixAndEarnItForLightOnly() {
        var scn = UtinniRetrievalTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        UtinniRetrievalTable.firstTransport(scn, scn.GetLSCard("trooper1"), scn.GetLSCard("trooper2"), scn.GetLSCard("trooper3"));

        // X = 2 x 3 passengers = 6 of the 10 come back.
        assertEquals(4, scn.GetLSLostPileCount());
        awards.AssertEarned(scn.LS, ID);
        assertEquals("6", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void TwoPassengersRetrieveFourAndDoNotEarnIt() {
        var scn = UtinniRetrievalTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        UtinniRetrievalTable.firstTransport(scn, scn.GetLSCard("trooper1"), scn.GetLSCard("trooper2"));

        // X = 2 x 2 passengers = 4.
        assertEquals(6, scn.GetLSLostPileCount());
        awards.AssertNobodyEarned(ID);
    }
}
