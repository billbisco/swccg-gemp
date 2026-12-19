package com.gempukku.swccgo.achievements.b28;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Senate Guard (senate-guard), People, 1 point, Generic.
 * Catalog wording: "Your Coruscant Guard adds 2 to the politics of your senator."
 * <p>
 * A Coruscant Guard and its side's senator wait at Coruscant: Galactic Senate (see {@link SenateGuards}). The guard's
 * action: "Once per turn, may use 1 Force to add 2 to politics of one of your senators present for remainder of turn."
 */
public class Achievement_senate_guard_Tests {
    private static final String ID = "senate-guard";

    @Test
    public void SenateGuardCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Senate Guard", row.name());
        assertEquals("Your Coruscant Guard adds 2 to the politics of your senator.", row.description());
        assertEquals(1, row.points());
        assertEquals("Professions & Droids", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void DarkCoruscantGuardAddingTwoToAksMoeEarnsItForDarkOnly() {
        var scn = SenateGuards.table();
        var senate = scn.GetDSCard("senate");
        var senator = scn.GetDSCard("senator");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(senate);
        scn.MoveCardsToLocation(senate, senator, scn.GetDSCard("guard1"));
        int before = SenateGuards.politics(scn, senator);

        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSUseCardAction(scn.GetDSCard("guard1"), "Add 2 to senator's politics");
        scn.DSChooseCard(senator);
        scn.PassAllResponses();

        assertEquals(before + 2, SenateGuards.politics(scn, senator));
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void LightCoruscantGuardAddingTwoToTendauBendonEarnsItForLightOnly() {
        var scn = SenateGuards.table();
        var senate = scn.GetDSCard("senate");
        var senator = scn.GetLSCard("senator");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(senate);
        scn.MoveCardsToLocation(senate, senator, scn.GetLSCard("guard1"));
        int before = SenateGuards.politics(scn, senator);

        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(2);
        scn.LSUseCardAction(scn.GetLSCard("guard1"), "Add 2 to senator's politics");
        scn.LSChooseCard(senator);
        scn.PassAllResponses();

        assertEquals(before + 2, SenateGuards.politics(scn, senator));
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void CoruscantGuardWithASenatorButNoActionDoesNotEarnIt() {
        var scn = SenateGuards.table();
        var senate = scn.GetDSCard("senate");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(senate);
        scn.MoveCardsToLocation(senate, scn.GetDSCard("senator"), scn.GetDSCard("guard1"));

        // The second guard deploys to the senator; neither uses its politics action.
        B28Table.darkDeploys(scn, scn.GetDSCard("guard2"), senate, 4);

        awards.AssertNobodyEarned(ID);
    }
}
