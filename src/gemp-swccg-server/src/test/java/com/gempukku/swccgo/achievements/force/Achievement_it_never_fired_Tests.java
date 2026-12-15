package com.gempukku.swccgo.achievements.force;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * It Never Fired (it-never-fired), Force group, 1 point.
 * Catalog wording: "Your insert card is canceled."
 */
public class Achievement_it_never_fired_Tests {
    private static final String ID = "it-never-fired";
    private static final String SHUFFLE = "lost-in-the-shuffle";

    private VirtualTableScenario open() {
        return Inserts.open(
                new HashMap<>() {{
                    put("insight", "9_047");
                }},
                new HashMap<>() {{
                    put("toone", "4_114");
                }}
        );
    }

    @Test
    public void ItNeverFiredCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("It Never Fired", row.name());
        assertEquals("Your insert card is canceled.", row.description());
        assertEquals(1, row.points());
        assertEquals("Force", row.group());
    }

    @Test
    public void CanceledInsertEarnsItForTheOwner() {
        var scn = open();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        Inserts.lightCancels(scn, scn.GetDSCard("toone"), scn.GetLSCard("insight"));

        awards.AssertEarned(scn.DS, ID);
        awards.AssertEarned(scn.LS, SHUFFLE);
        assertEquals(1, awards.Count(scn.DS, ID));
    }

    @Test
    public void AnInsertThatResolvesEarnsNothing() {
        var scn = open();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        Inserts.darkResolves(scn, scn.GetDSCard("toone"));

        awards.AssertNotEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }
}
