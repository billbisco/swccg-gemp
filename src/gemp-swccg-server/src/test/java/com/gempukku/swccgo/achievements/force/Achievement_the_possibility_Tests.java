package com.gempukku.swccgo.achievements.force;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * The Possibility (the-possibility), Force group, 1 point.
 * Catalog wording: "You lose Force to Never Tell Me The Odds or 3,720 To 1."
 */
public class Achievement_the_possibility_Tests {
    private static final String ID = "the-possibility";
    private static final String NUMBERS = "numbers";

    private VirtualTableScenario open() {
        return Inserts.open(
                new HashMap<>() {{
                    put("odds", "4_027");
                }},
                new HashMap<>() {{
                    put("toone", "4_114");
                }}
        );
    }

    @Test
    public void ThePossibilityCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("The Possibility", row.name());
        assertEquals("You lose Force to Never Tell Me The Odds or 3,720 To 1.", row.description());
        assertEquals(1, row.points());
        assertEquals("Force", row.group());
    }

    @Test
    public void LosingToNeverTellMeTheOddsEarnsItForDarkSide() {
        var scn = open();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSFiller(3));
        Inserts.lightResolves(scn, scn.GetLSCard("odds"));
        scn.DSChooseCard(scn.GetTopOfDSForcePile());
        scn.PassAllResponses();

        awards.AssertEarned(scn.DS, ID);
        awards.AssertEarned(scn.LS, NUMBERS);
        assertEquals(1, awards.Count(scn.DS, ID));
    }

    @Test
    public void LosingToThreeThousandSevenHundredTwentyToOneEarnsItForLightSide() {
        var scn = open();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSFiller(3));
        scn.MoveCardsToTopOfLSForcePile(scn.GetLSFiller(4));
        Inserts.darkResolves(scn, scn.GetDSCard("toone"));
        scn.LSChooseCard(scn.GetTopOfLSForcePile());
        scn.PassAllResponses();

        awards.AssertEarned(scn.LS, ID);
        awards.AssertEarned(scn.DS, NUMBERS);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void EqualDestinyTotalsLoseNoForce() {
        var scn = open();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSFiller(3));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSFiller(3));
        Inserts.darkResolves(scn, scn.GetDSCard("toone"));

        awards.AssertNobodyEarned(ID);
        awards.AssertNobodyEarned(NUMBERS);
    }
}
