package com.gempukku.swccgo.achievements.force;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Lost In The Shuffle (lost-in-the-shuffle), Force group, 3 points.
 * Catalog wording: "You cancel an opponent's insert card."
 * <p>
 * Your Insight Serves You Well is put on the table after 3,720 To 1 has been inserted. The next deploy reveals the
 * insert, and Your Insight cancels that reveal.
 */
public class Achievement_lost_in_the_shuffle_Tests {
    private static final String ID = "lost-in-the-shuffle";
    private static final String NEVER_FIRED = "it-never-fired";

    private VirtualTableScenario open() {
        return Inserts.open(
                new HashMap<>() {{
                    put("insight", "9_047");
                    put("tremor", "1_042");
                }},
                new HashMap<>() {{
                    put("toone", "4_114");
                }}
        );
    }

    @Test
    public void LostInTheShuffleCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Lost In The Shuffle", row.name());
        assertEquals("You cancel an opponent's insert card.", row.description());
        assertEquals(3, row.points());
        assertEquals("Force", row.group());
    }

    @Test
    public void CancelingAnOpponentsInsertEarnsItForLightSide() {
        var scn = open();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        Inserts.lightCancels(scn, scn.GetDSCard("toone"), scn.GetLSCard("insight"));

        awards.AssertEarned(scn.LS, ID);
        awards.AssertEarned(scn.DS, NEVER_FIRED);
        assertEquals(1, awards.Count(scn.LS, ID));
        assertEquals(1, awards.Count(scn.DS, NEVER_FIRED));
    }

    @Test
    public void ResolvingYourOwnInsertEarnsNothing() {
        var scn = open();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        Inserts.lightResolves(scn, scn.GetLSCard("tremor"));

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void LeavingTheOpponentsInsertUncanceledEarnsNothing() {
        var scn = open();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToHand(scn.GetDSCard("toone"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.PassAllResponses();

        awards.AssertNobodyEarned(ID);
        awards.AssertNobodyEarned(NEVER_FIRED);
    }
}
