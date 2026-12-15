package com.gempukku.swccgo.achievements.force;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Consume You It Will (consume-you-it-will), Force group, 1 point.
 * Catalog wording: "An opponent's Anger, Fear, Aggression resolves against you."
 */
public class Achievement_consume_you_it_will_Tests {
    private static final String ID = "consume-you-it-will";
    private static final String DARK_SIDE = "the-dark-side-are-they";

    private VirtualTableScenario open() {
        return Inserts.open(
                new HashMap<>() {{
                    put("anger", "4_016");
                }},
                new HashMap<>()
        );
    }

    @Test
    public void ConsumeYouItWillCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Consume You It Will", row.name());
        assertEquals("An opponent's Anger, Fear, Aggression resolves against you.", row.description());
        assertEquals(1, row.points());
        assertEquals("Force", row.group());
    }

    @Test
    public void OpponentsAngerResolvingEarnsItForDarkSide() {
        var scn = open();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        Inserts.lightResolves(scn, scn.GetLSCard("anger"));

        awards.AssertEarned(scn.DS, ID);
        awards.AssertEarned(scn.LS, DARK_SIDE);
        assertEquals(1, awards.Count(scn.DS, ID));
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
    }
}
