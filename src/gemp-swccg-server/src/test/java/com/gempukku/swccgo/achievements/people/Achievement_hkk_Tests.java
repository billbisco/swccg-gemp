package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import java.util.HashMap;
import org.junit.Test;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;

/**
 * —Hkk! (hkk), People, 1 point, Generic.
 * Catalog wording: "Your character is choked by an opponent's Vader."
 * <p>
 * Any Vader, any choke (Bill, 21 Dec 2026). Darth Vader, Dark Lord Of The Sith (7_175) chokes a Rebel Trooper
 * (ability 1) in a battle: lost if destiny &gt; ability. Physical Choke with Darth Vader present does the same
 * ({@link ChokeTable}). When the Introductory Vader chokes one of Dark's own Imperials, nobody earns this row.
 */
public class Achievement_hkk_Tests {
    private static final String ID = "hkk";

    @Test
    public void HkkCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("—Hkk!", row.name());
        assertEquals("Your character is choked by an opponent's Vader.", row.description());
        assertEquals(1, row.points());
        assertEquals("Jedi & Sith", row.group());
        assertEquals("Generic", row.side());
    }

    private static VirtualTableScenario table() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_028");
                }},
                new HashMap<>() {{
                    put("vader", "7_175");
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

    /** Dark battles at its Marketplace and uses Vader's choke on the trooper with {@code destiny} on top. */
    private static void vaderChokes(VirtualTableScenario scn, int destiny) {
        var site = scn.GetDSStartingLocation();
        var trooper = scn.GetLSCard("trooper");
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), trooper);
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureDSForcePile(5);
        scn.DSInitiateBattle(site);
        scn.DSExpectDecision("Choose weapons segment action");
        assertEquals(1, scn.GetAbility(trooper));
        scn.PrepareDSDestiny(destiny);

        scn.DSUseCardAction(scn.GetDSCard("vader"), "Choke");
        scn.DSChooseCard(trooper);
        // Light passes; destiny is drawn and compared with the trooper's ability.
        scn.PassAllResponses();
    }

    @Test
    public void TrooperChokedByVaderEarnsItForLightOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 2 > ability 1: choked.
        vaderChokes(scn, 2);
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("trooper"));

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TrooperThatSurvivesTheChokeEarnsNothing() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 1 is not > ability 1.
        vaderChokes(scn, 1);
        assertEquals(Zone.AT_LOCATION, scn.GetLSCard("trooper").getZone());

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void TrooperChokedByPhysicalChokeWithVaderPresentEarnsItForLightOnly() {
        var scn = ChokeTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 2 > ability 1: choked.
        ChokeTable.physicalChoke(scn, "vader", 2);
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("trooper"));

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void IntroVaderChokingHisOwnStormtrooperEarnsNobodyThisRow() {
        var scn = ChokeTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 5 > 4: Vader chokes one of Dark's own Imperials.
        ChokeTable.lightBeatsIntroVader(scn, 5);
        ChokeTable.introVaderChokesTheStormtrooper(scn);
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("stormtrooper"));

        awards.AssertNobodyEarned(ID);
    }
}
