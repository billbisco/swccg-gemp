package com.gempukku.swccgo.achievements.force;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * The Dark Side Are They (the-dark-side-are-they), Force group, 3 points.
 * Catalog wording: "Your Anger, Fear, Aggression resolves."
 */
public class Achievement_the_dark_side_are_they_Tests {
    private static final String ID = "the-dark-side-are-they";
    private static final String CONSUME = "consume-you-it-will";

    private VirtualTableScenario open() {
        return Inserts.open(
                new HashMap<>() {{
                    put("anger", "4_016");
                }},
                new HashMap<>()
        );
    }

    @Test
    public void TheDarkSideAreTheyCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("The Dark Side Are They", row.name());
        assertEquals("Your Anger, Fear, Aggression resolves.", row.description());
        assertEquals(3, row.points());
        assertEquals("Force", row.group());
    }

    @Test
    public void AngerResolvingEarnsItForLightSideAndConsumeForDarkSide() {
        var scn = open();
        var anger = scn.GetLSCard("anger");

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        Inserts.lightResolves(scn, anger);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertEarned(scn.DS, CONSUME);
        assertEquals(1, awards.Count(scn.LS, ID));
        assertEquals(1, awards.Count(scn.DS, CONSUME));
    }

    @Test
    public void LeavingAngerInHandEarnsNothing() {
        var scn = open();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToHand(scn.GetLSCard("anger"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.PassAllResponses();

        awards.AssertNobodyEarned(ID);
        awards.AssertNobodyEarned(CONSUME);
    }
}
