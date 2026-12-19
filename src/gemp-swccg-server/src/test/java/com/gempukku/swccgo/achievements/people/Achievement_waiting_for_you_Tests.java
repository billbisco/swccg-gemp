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
 * Waiting For You (waiting-for-you), People, 3 points, Generic.
 * Catalog wording: "Your Greedo threatens an opponent's smuggler."
 * <p>
 * Greedo (2_089, Dark): "During opponent's control phase, may 'threaten' one smuggler at same site. Opponent may use
 * all Force Pile cards to cancel threat, allowing you to activate same amount. Otherwise, draw destiny. If destiny +
 * Greedo's ability &gt; 6, smuggler lost." Greedo is Dark only.
 */
public class Achievement_waiting_for_you_Tests {
    private static final String ID = "waiting-for-you";

    @Test
    public void WaitingForYouCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Waiting For You", row.name());
        assertEquals("Your Greedo threatens an opponent's smuggler.", row.description());
        assertEquals(3, row.points());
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
    public void GreedoThreatensHanAndEarnsItForDarkOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        greedoThreatensHan(scn);
        // Light lets the threat stand: destiny 6 + Greedo's ability 1 = 7 > 6, Han is lost.
        scn.PrepareDSDestiny(6);
        scn.LSChooseNo();
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("han"));

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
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
