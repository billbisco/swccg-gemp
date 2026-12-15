package com.gempukku.swccgo.achievements.force;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Numbers (numbers), Force group, 3 points.
 * Catalog wording: "An opponent loses Force to your Never Tell Me The Odds or your 3,720 To 1."
 * <p>
 * The revealing trooper has destiny 1. With no opposing character, the opponent's total is 0 and that opponent
 * loses 1 Force. A matching destiny 1 character on the other side is a tie, so nobody loses Force.
 */
public class Achievement_numbers_Tests {
    private static final String ID = "numbers";
    private static final String POSSIBILITY = "the-possibility";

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
    public void NumbersCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Numbers", row.name());
        assertEquals("An opponent loses Force to your Never Tell Me The Odds or your 3,720 To 1.", row.description());
        assertEquals(3, row.points());
        assertEquals("Force", row.group());
    }

    @Test
    public void NeverTellMeTheOddsMakesDarkSideLoseForce() {
        var scn = open();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSFiller(3));
        Inserts.lightResolves(scn, scn.GetLSCard("odds"));
        scn.DSChooseCard(scn.GetTopOfDSForcePile());
        scn.PassAllResponses();

        awards.AssertEarned(scn.LS, ID);
        awards.AssertEarned(scn.DS, POSSIBILITY);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void ThreeThousandSevenHundredTwentyToOneMakesLightSideLoseForce() {
        var scn = open();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSFiller(3));
        scn.MoveCardsToTopOfLSForcePile(scn.GetLSFiller(4));
        Inserts.darkResolves(scn, scn.GetDSCard("toone"));
        scn.LSChooseCard(scn.GetTopOfLSForcePile());
        scn.PassAllResponses();

        awards.AssertEarned(scn.DS, ID);
        awards.AssertEarned(scn.LS, POSSIBILITY);
        assertEquals(1, awards.Count(scn.DS, ID));
    }

    @Test
    public void EqualDestinyTotalsLoseNoForce() {
        var scn = open();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSFiller(3));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSFiller(3));
        Inserts.lightResolves(scn, scn.GetLSCard("odds"));

        awards.AssertNobodyEarned(ID);
        awards.AssertNobodyEarned(POSSIBILITY);
    }
}
