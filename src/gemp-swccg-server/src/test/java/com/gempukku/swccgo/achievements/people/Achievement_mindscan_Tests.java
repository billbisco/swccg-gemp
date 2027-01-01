package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import java.util.HashMap;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * Mindscan (mindscan), People, 3 points, Generic.
 * Catalog wording: "Your Bane Malar mindscans an opponent's character."
 * <p>
 * Bane Malar (6_095, Dark): "At the start of a battle, may use 1 Force to 'mindscan' one opponent's non-droid
 * character of lesser ability present." Bane Malar is Dark only.
 */
public class Achievement_mindscan_Tests {
    private static final String ID = "mindscan";

    @Test
    public void MindscanCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Mindscan", row.name());
        assertEquals("Your Bane Malar mindscans an opponent's character.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Generic", row.side());
    }

    private static VirtualTableScenario table() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_028");
                    put("luke", "1_019");
                }},
                new HashMap<>() {{
                    put("bane", "6_095");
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

    /** Dark battles at its Marketplace with Bane Malar (ability 4) against {@code opponent}. */
    private static void baneBattles(VirtualTableScenario scn, String opponent) {
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("bane"), scn.GetLSCard(opponent));
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureDSForcePile(5);
        scn.DSInitiateBattle(site);
    }

    @Test
    public void BaneMalarMindscansTheTrooperAndEarnsItForDarkOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Rebel Trooper ability 1 < Bane Malar's 4.
        baneBattles(scn, "trooper");
        scn.DSUseCardAction(scn.GetDSCard("bane"), "Mindscan a character");
        scn.DSChooseCard(scn.GetLSCard("trooper"));
        scn.PassAllResponses();
        scn.DSExpectDecision("Choose weapons segment action");

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void CharacterOfEqualAbilityCannotBeMindscanned() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Luke's ability 4 is not lesser than Bane Malar's 4: no mindscan is offered.
        baneBattles(scn, "luke");
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("bane"), "Mindscan"));
        scn.PassAllResponses();
        scn.DSExpectDecision("Choose weapons segment action");

        awards.AssertNobodyEarned(ID);
    }
}
