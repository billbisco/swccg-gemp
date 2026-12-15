package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * Here They Come! (here-they-come), Ships and places, 1 point, Generic. The "it happened to you" row of Bombing Run.
 * Catalog wording: "An opponent wins a battle against you at a Bombing Run."
 * Bombing Run (4_117) is deployed on Tatooine: Dune Sea. The player who loses a battle there earns it.
 * Dark: Kitik Keed'kak (power 8) and DS-61-3 (power 3) against Leesub Sirln (power 1).
 * Light: Obi-Wan (5), Luke (3) and Leia (3) against Labria (1).
 */
public class Achievement_here_they_come_Tests {
    private static final String ID = "here-they-come";

    private VirtualTableScenario ready() {
        var scn = new VirtualTableScenario(
                new HashMap<>(Map.of("duneSea", "1_130", "jawaCamp", "1_131", "leesub", "1_016",
                        "obiwan", "1_021", "luke", "1_019", "leia", "1_017")),
                new HashMap<>(Map.of("bombingRun", "4_117", "kitik", "1_183", "ds613", "1_174", "labria", "1_184")),
                20,
                20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
        scn.StartGame();
        var duneSea = scn.GetLSCard("duneSea");
        scn.MoveLocationToTable(duneSea);
        scn.MoveLocationToTable(scn.GetLSCard("jawaCamp"));
        scn.AttachCardsTo(duneSea, scn.GetDSCard("bombingRun"));
        return scn;
    }

    /** Dark wins with 11 against 1: Light owes 10 battle damage and pays it from its Reserve Deck. */
    private static void darkWinsAt(VirtualTableScenario scn, PhysicalCardImpl site) {
        scn.MoveCardsToLocation(site, scn.GetDSCard("kitik"), scn.GetDSCard("ds613"), scn.GetLSCard("leesub"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSActivateForceCheat(2);
        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        assertEquals(10, scn.GetUnpaidLSBattleDamage());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
    }

    @Test
    public void HereTheyComeCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Here They Come!", row.name());
        assertEquals("An opponent wins a battle against you at a Bombing Run.", row.description());
        assertEquals(1, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void LosingABattleToDarkAtTheBombingRunEarnsItForLightSideOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        darkWinsAt(scn, scn.GetLSCard("duneSea"));

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        awards.AssertEarned(scn.DS, "bombing-run");
    }

    @Test
    public void LosingABattleToLightAtTheBombingRunEarnsItForDarkSideOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);
        var duneSea = scn.GetLSCard("duneSea");
        // 5 + 3 + 3 = 11 against 1: Dark owes 10.
        scn.MoveCardsToLocation(duneSea, scn.GetLSCard("obiwan"), scn.GetLSCard("luke"), scn.GetLSCard("leia"),
                scn.GetDSCard("labria"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(2);

        scn.LSInitiateBattle(duneSea);
        // Light's characters here get an optional response to the battle starting: pass it.
        scn.PassAllResponses();
        scn.LSExpectDecision("Choose weapons segment action");
        scn.SkipToDamageSegment(false);
        assertEquals(10, scn.GetUnpaidDSBattleDamage());
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TheSameLossAtASiteWithoutABombingRunEarnsNothing() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        darkWinsAt(scn, scn.GetLSCard("jawaCamp"));

        awards.AssertNobodyEarned(ID);
    }
}
