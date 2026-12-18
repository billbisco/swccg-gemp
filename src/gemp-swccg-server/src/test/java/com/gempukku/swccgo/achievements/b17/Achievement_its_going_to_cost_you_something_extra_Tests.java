package com.gempukku.swccgo.achievements.b17;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * It's Going To Cost You Something Extra (its-going-to-cost-you-something-extra), Force group, 3 points, Generic.
 * Catalog wording: "You retrieve Force after paying for it under an opponent's Secret Plans or Aim High."
 * <p>
 * Secret Plans (Dark) and Aim High (Light): "whenever opponent retrieves X cards, opponent must first use X Force or
 * that retrieval is canceled." The retrieving player pays 5 to retrieve 5 (see RetrievalTable).
 */
public class Achievement_its_going_to_cost_you_something_extra_Tests {
    private static final String ID = "its-going-to-cost-you-something-extra";

    @Test
    public void ItsGoingToCostYouSomethingExtraCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("It's Going To Cost You Something Extra", row.name());
        assertEquals("You retrieve Force after paying for it under an opponent's Secret Plans or Aim High.", row.description());
        assertEquals(3, row.points());
        assertEquals("Force", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void LightPaysUnderSecretPlansAndRetrievesEarningItForLightOnly() {
        var scn = RetrievalTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        RetrievalTable.setUp(scn);
        RetrievalTable.lightStarfighters(scn, 5);
        scn.SkipToLSTurn(Phase.CONTROL);
        RetrievalTable.lightPaysSecretPlans(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void DarkPaysUnderAimHighAndRetrievesEarningItForDarkOnly() {
        var scn = RetrievalTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        RetrievalTable.setUp(scn);
        RetrievalTable.darkStarfighters(scn, 5);
        scn.SkipToPhase(Phase.CONTROL);
        RetrievalTable.darkPaysAimHigh(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void RefusingToPayDoesNotEarnIt() {
        var scn = RetrievalTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        RetrievalTable.setUp(scn);
        RetrievalTable.lightStarfighters(scn, 5);
        scn.SkipToLSTurn(Phase.CONTROL);
        RetrievalTable.lightRefusesSecretPlans(scn);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void RetrievingWithNoSecretPlansDoesNotEarnIt() {
        var scn = RetrievalTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        RetrievalTable.setUp(scn);
        RetrievalTable.lightStarfighters(scn, 5);
        scn.SkipToLSTurn(Phase.CONTROL);
        RetrievalTable.lightAllWings(scn, 5);

        awards.AssertNobodyEarned(ID);
    }
}
