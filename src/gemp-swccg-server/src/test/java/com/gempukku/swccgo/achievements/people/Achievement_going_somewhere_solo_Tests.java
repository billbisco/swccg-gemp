package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import java.util.HashMap;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;

/**
 * Going Somewhere, Solo? (going-somewhere-solo), People, 1 point, Generic. The "it happened to you" row of
 * Waiting For You.
 * Catalog wording: "Your smuggler is threatened by an opponent's Greedo."
 * <p>
 * Greedo (2_089, Dark): "During opponent's control phase, may 'threaten' one smuggler at same site. Opponent may use
 * all Force Pile cards to cancel threat, allowing you to activate same amount. Otherwise, draw destiny. If destiny +
 * Greedo's ability &gt; 6, smuggler lost." Greedo is Dark only, so only Light's smugglers can be threatened.
 */
public class Achievement_going_somewhere_solo_Tests {
    private static final String ID = "going-somewhere-solo";

    @Test
    public void GoingSomewhereSoloCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Going Somewhere, Solo?", row.name());
        assertEquals("Your smuggler is threatened by an opponent's Greedo.", row.description());
        assertEquals(1, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Generic", row.side());
    }

    private static VirtualTableScenario table() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_011");
                }},
                new HashMap<>() {{
                    put("greedo", "2_089");
                }},
                10,
                10,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    /** Greedo and Han Solo (a smuggler, ability 3) at Dark's Marketplace. Greedo threatens in Light's control phase. */
    private static void greedoThreatensHan(VirtualTableScenario scn) {
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("greedo"), scn.GetLSCard("han"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.LSPass();
        scn.DSUseCardAction(scn.GetDSCard("greedo"), "'Threaten' smuggler");
        scn.DSChooseCard(scn.GetLSCard("han"));
        scn.PassAllResponses();
        scn.LSExpectDecision("Do you want to cancel threat by using all Force Pile cards?");
    }

    @Test
    public void HanThreatenedByGreedoEarnsItForLightSideOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        greedoThreatensHan(scn);
        // Light lets the threat stand: destiny 6 + Greedo's ability 1 = 7 > 6, Han is lost.
        scn.PrepareDSDestiny(6);
        scn.LSChooseNo();
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("han"));

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        awards.AssertEarned(scn.DS, "waiting-for-you");
    }

    @Test
    public void HanSurvivingTheThreatStillEarnsIt() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        greedoThreatensHan(scn);
        // Light lets the threat stand: destiny 1 + Greedo's ability 1 = 2, not > 6, Han stays. The threat was made.
        scn.PrepareDSDestiny(1);
        scn.LSChooseNo();
        scn.PassAllResponses();
        assertEquals(Zone.AT_LOCATION, scn.GetLSCard("han").getZone());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ThreatCanceledWithTheForcePileEarnsNothing() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        greedoThreatensHan(scn);
        // Light uses all 3 Force Pile cards to cancel; Dark declines to activate the same amount.
        scn.LSChooseYes();
        scn.PassAllResponses();
        scn.DSChooseNo();
        scn.PassAllResponses();
        assertEquals(Zone.AT_LOCATION, scn.GetLSCard("han").getZone());

        awards.AssertNobodyEarned(ID);
    }
}
