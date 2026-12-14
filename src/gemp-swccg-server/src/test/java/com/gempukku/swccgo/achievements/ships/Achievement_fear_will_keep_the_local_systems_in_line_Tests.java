package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Fear Will Keep the Local Systems in Line (fear-will-keep-the-local-systems-in-line), Ships and places, 3 points.
 * Catalog wording: "You blow away a planet system."
 * <p>
 * The planet is blown away by Commence Primary Ignition (V), 1271_18, the way a player would do it: deploy it to blow
 * away Alderaan, then fire the Superlaser at Dantooine in a later control phase.
 */
public class Achievement_fear_will_keep_the_local_systems_in_line_Tests {
    private static final String ID = "fear-will-keep-the-local-systems-in-line";

    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(Map.of("alderaan", "1_121", "yavin", "1_135", "throne", "1_138")),
                new HashMap<>(Map.ofEntries(Map.entry("ignition", "1271_18"), Map.entry("core", "1271_22"),
                        Map.entry("deathStar", "2_143"), Map.entry("laser", "2_161"), Map.entry("dantooine", "1_282"),
                        Map.entry("corridor", "1_284"), Map.entry("bay", "1_285"), Map.entry("military", "1_286"),
                        Map.entry("warRoom", "1_287"), Map.entry("ship", "1_301"))),
                40,
                40,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void FearWillKeepTheLocalSystemsInLineCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Fear Will Keep the Local Systems in Line", row.name());
        assertEquals("You blow away a planet system.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void BlowingAwayAlderaanWithCommencePrimaryIgnitionEarnsItForDarkSideOnly() {
        var scn = deathStarOverAlderaan();
        var awards = AchievementRecorder.attach(scn);

        deployIgnitionAndBlowAwayAlderaan(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ALaterShotThatBlowsAwayDantooineEarnsItAgain() {
        var scn = deathStarOverAlderaan();
        var awards = AchievementRecorder.attach(scn);
        deployIgnitionAndBlowAwayAlderaan(scn);
        var dantooine = laterShotAtDantooine(scn);
        // Destiny 4 + 2 (Dark controls Dantooine) + Y 4 (Death Star sites, no Light presence) - Z 0 = 10 > 8.
        scn.MoveCardsToLocation(dantooine, scn.GetDSCard("ship"));
        scn.PrepareDSDestiny(4);

        scn.DSUseCardAction(scn.GetDSCard("ignition"), "Fire Superlaser at Dantooine");
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();

        assertTrue(dantooine.isBlownAway());
        assertEquals(2, awards.Count(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void AMissedShotEarnsNothing() {
        var scn = deathStarOverAlderaan();
        deployIgnitionAndBlowAwayAlderaan(scn);
        var dantooine = laterShotAtDantooine(scn);
        var awards = AchievementRecorder.attach(scn);
        // Destiny 4 + Y 4 - Z 0 = 8, not more than 8: the shot misses (no control bonus).
        scn.PrepareDSDestiny(4);

        scn.DSUseCardAction(scn.GetDSCard("ignition"), "Fire Superlaser at Dantooine");
        scn.PassAllResponses();

        assertFalse(dantooine.isBlownAway());
        awards.AssertNobodyEarned(ID);
    }

    /** Death Star orbiting Alderaan with the Superlaser and Central Core: Commence Primary Ignition can deploy. */
    private VirtualTableScenario deathStarOverAlderaan() {
        var scn = GetScenario();
        scn.StartGame();
        var deathStar = scn.GetDSCard("deathStar");
        scn.MoveLocationToTable(deathStar);
        scn.MoveLocationToTable(scn.GetLSCard("alderaan"));
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveLocationToTable(scn.GetLSCard("yavin"));
        scn.MoveLocationToTable(scn.GetDSCard("core"));
        deathStar.setSystemOrbited(Title.Alderaan);
        scn.AttachCardsTo(deathStar, scn.GetDSCard("laser"));
        scn.MoveCardsToDSHand(scn.GetDSCard("ignition"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        return scn;
    }

    private static void deployIgnitionAndBlowAwayAlderaan(VirtualTableScenario scn) {
        scn.DSDeployCard(scn.GetDSCard("ignition"));
        scn.DSChooseCard(scn.GetDSCard("deathStar"));
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("alderaan").isBlownAway());
    }

    /** Four Death Star sites, Death Star moved over Dantooine, Dark's next control phase. */
    private static com.gempukku.swccgo.game.PhysicalCardImpl laterShotAtDantooine(VirtualTableScenario scn) {
        for (String name : List.of("corridor", "bay", "military", "warRoom"))
            scn.MoveLocationToTable(scn.GetDSCard(name));
        scn.MoveLocationToTable(scn.GetLSCard("throne"));
        scn.GetDSCard("deathStar").setSystemOrbited(Title.Dantooine);
        scn.SkipToDSTurn(Phase.CONTROL);
        return scn.GetDSCard("dantooine");
    }
}
