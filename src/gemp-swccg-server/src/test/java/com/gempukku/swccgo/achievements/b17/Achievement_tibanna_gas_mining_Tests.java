package com.gempukku.swccgo.achievements.b17;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Tibanna Gas Mining (tibanna-gas-mining), Force group, 3 points, Dark Side.
 * Catalog wording: "You have 2 Floating Refineries on table at once."
 * <p>
 * Bill, 18 Dec 2026: the proposal said 3, but Floating Refinery (7_216) is restricted to 2, so the row needs 2. Only the
 * title Floating Refinery counts, not the Virtual Tibanna Floating Refinery (1274_4). Table: Bespin system (5_164) with
 * two cloud sectors, Clouds (5_174) and Bespin: Cloud City (5_165). Floating Refinery deploys "on a cloud sector (limit
 * one per sector)"; Dark deploys one for real onto Bespin: Cloud City in its deploy phase.
 */
public class Achievement_tibanna_gas_mining_Tests {
    private static final String ID = "tibanna-gas-mining";

    private static VirtualTableScenario table() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("bespin", "5_164");
                    put("clouds", "5_174");
                    put("cloudCitySector", "5_165");
                    put("refinery1", "7_216");
                    put("refinery2", "7_216");
                    put("tibannaRefinery", "1274_4");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    /**
     * Puts Bespin and its two cloud sectors on table and refinery2 in Dark's hand, then goes to Dark's deploy
     * phase. {@code onClouds} (if any) is put on Clouds only then, so Floating Refinery's "draw activated Force into
     * hand" never comes up in the activate phase.
     */
    private static void setUp(VirtualTableScenario scn, String onClouds) {
        scn.MoveLocationToTable(scn.GetDSCard("bespin"));
        scn.MoveLocationToTable(scn.GetDSCard("clouds"));
        scn.MoveLocationToTable(scn.GetDSCard("cloudCitySector"));
        scn.MoveCardsToDSHand(scn.GetDSCard("refinery2"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        if (onClouds != null)
            scn.AttachCardsTo(scn.GetDSCard("clouds"), scn.GetDSCard(onClouds));
    }

    /** Dark deploys refinery2 onto Bespin: Cloud City in its deploy phase. */
    private static void darkDeploysRefinery(VirtualTableScenario scn) {
        var sector = scn.GetDSCard("cloudCitySector");
        var refinery = scn.GetDSCard("refinery2");
        scn.DSDeployCard(refinery);
        scn.DSChooseCard(sector);
        scn.PassAllResponses();
        assertEquals(sector, refinery.getAttachedTo());
    }

    @Test
    public void TibannaGasMiningCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Tibanna Gas Mining", row.name());
        assertEquals("You have 2 Floating Refineries on table at once.", row.description());
        assertEquals(3, row.points());
        assertEquals("Force", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void DeployingTheSecondFloatingRefineryEarnsItForDarkOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        setUp(scn, "refinery1");
        darkDeploysRefinery(scn);
        // Floating Refinery on Clouds + Floating Refinery on Bespin: Cloud City = 2.
        assertEquals(scn.GetDSCard("clouds"), scn.GetDSCard("refinery1").getAttachedTo());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void OneFloatingRefineryDoesNotEarnIt() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        setUp(scn, null);
        darkDeploysRefinery(scn);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void TibannaFloatingRefineryDoesNotCountAsTheSecond() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        setUp(scn, "tibannaRefinery");
        darkDeploysRefinery(scn);
        // Tibanna Floating Refinery on Clouds + Floating Refinery on Bespin: Cloud City: only 1 titled Floating Refinery.
        assertEquals(scn.GetDSCard("clouds"), scn.GetDSCard("tibannaRefinery").getAttachedTo());

        awards.AssertNobodyEarned(ID);
    }
}
