package com.gempukku.swccgo.achievements.b13;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Off The Assembly Line (off-the-assembly-line), Ships and places, 3 points, Dark Side.
 * Catalog wording: "Your TIE squadron arrives (deployed or by replacing TIEs) while your Sienar Fleet Systems is on table."
 * <p>
 * Bill, 18 Dec 2026: a squadron that comes in by replacement counts too. Sienar Fleet Systems (7_241) sits on Wakeelmui
 * (7_295), with 3 TIE Fighters (1_304) in Dark's Lost Pile for its retrieval. Ways a TIE squadron arrives:
 * <ul>
 *   <li>Death Star Assault Squadron (7_303) deploys normally; Sienar Fleet Systems retrieves 3.</li>
 *   <li>TIE Assault Squadron (2_153, "Replaces 3 TIE/lns at one location") replaces 3 TIE Fighters (TIE/ln) through the
 *       "Replace cards" action. GEMP does not count a replacement as deploying, so Sienar Fleet Systems retrieves
 *       nothing there (asserted below as current GEMP behaviour; whether it should is a separate rules question).</li>
 *   <li>Atmospheric Assault (5_131, "During your deploy phase, deploy one TIE Assault Squadron for free (no replacement
 *       is necessary)") deploys TIE Assault Squadron directly; Sienar Fleet Systems retrieves 3.</li>
 * </ul>
 * Near misses: a TIE Fighter (not a squadron) deploys; TIE Assault Squadron replaces TIEs without Sienar Fleet Systems.
 */
public class Achievement_off_the_assembly_line_Tests {
    private static final String ID = "off-the-assembly-line";

    private static VirtualTableScenario ready(boolean sienarOnTable) {
        var dark = new HashMap<String, String>();
        dark.put("wakeelmui", "7_295");
        dark.put("sienar", "7_241");
        dark.put("dsas", "7_303");
        dark.put("tas", "2_153");
        dark.put("atmospheric", "5_131");
        dark.put("tie", "1_304");
        dark.put("tie1", "1_304");
        dark.put("tie2", "1_304");
        dark.put("tie3", "1_304");
        dark.put("lost1", "1_304");
        dark.put("lost2", "1_304");
        dark.put("lost3", "1_304");
        var scn = TieHarness.scenario(new HashMap<>(), dark);
        scn.StartGame();
        var wakeelmui = scn.GetDSCard("wakeelmui");
        scn.MoveLocationToTable(wakeelmui);
        if (sienarOnTable)
            scn.AttachCardsTo(wakeelmui, scn.GetDSCard("sienar"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("lost1"), scn.GetDSCard("lost2"), scn.GetDSCard("lost3"));
        return scn;
    }

    /**
     * 3 TIE Fighters at Wakeelmui; in Dark's deploy phase TIE Assault Squadron replaces them ("Replace cards": choose the
     * location, the 3 TIEs, then the order they go to the Used Pile).
     */
    private static void darkReplacesThreeTies(VirtualTableScenario scn) {
        var wakeelmui = scn.GetDSCard("wakeelmui");
        var tas = scn.GetDSCard("tas");
        var tie1 = scn.GetDSCard("tie1");
        var tie2 = scn.GetDSCard("tie2");
        var tie3 = scn.GetDSCard("tie3");
        scn.MoveCardsToLocation(wakeelmui, tie1, tie2, tie3);
        scn.MoveCardsToDSHand(tas);
        scn.DSActivateForceCheat(10);
        scn.SkipToPhase(Phase.DEPLOY);
        int usedBefore = scn.GetDSUsedPileCount();

        scn.DSUseCardAction(tas, "Replace cards");
        scn.DSChooseCard(wakeelmui);
        scn.DSChooseCards(tie1, tie2, tie3);
        // Order of the replaced TIEs in the Used Pile; the last one goes on its own.
        scn.DSChooseCard(tie1);
        scn.DSChooseCard(tie2);
        scn.PassAllResponses();

        assertEquals(wakeelmui, tas.getAtLocation());
        assertEquals(usedBefore + 3, scn.GetDSUsedPileCount());
    }

    @Test
    public void OffTheAssemblyLineCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Off The Assembly Line", row.name());
        assertEquals("Your TIE squadron arrives (deployed or by replacing TIEs) while your Sienar Fleet Systems is on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void DeployingDeathStarAssaultSquadronRetrievesThreeAndEarnsItForDarkOnly() {
        var scn = ready(true);
        var awards = AchievementRecorder.attach(scn);

        // Death Star Assault Squadron deploys for 12; Sienar Fleet Systems retrieves 3 for a TIE squadron.
        TieHarness.darkDeploys(scn, scn.GetDSCard("dsas"), scn.GetDSCard("wakeelmui"), 12);

        assertEquals(scn.GetDSCard("wakeelmui"), scn.GetDSCard("dsas").getAtLocation());
        assertEquals(0, scn.GetDSLostPileCount());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TieAssaultSquadronReplacingThreeTiesEarnsItForDarkOnly() {
        var scn = ready(true);
        var awards = AchievementRecorder.attach(scn);

        darkReplacesThreeTies(scn);

        // Replacement is not a deploy in GEMP: Sienar Fleet Systems retrieves nothing, the Lost Pile keeps its 3 cards.
        assertEquals(3, scn.GetDSLostPileCount());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void AtmosphericAssaultDeployingTieAssaultSquadronRetrievesThreeAndEarnsIt() {
        var scn = ready(true);
        var awards = AchievementRecorder.attach(scn);
        var wakeelmui = scn.GetDSCard("wakeelmui");
        var tas = scn.GetDSCard("tas");
        var atmospheric = scn.GetDSCard("atmospheric");
        scn.MoveCardsToDSHand(tas, atmospheric);
        scn.DSActivateForceCheat(10);
        scn.SkipToPhase(Phase.DEPLOY);

        // Atmospheric Assault: TIE Assault Squadron deploys for free, no TIEs replaced.
        // Wakeelmui is the only place it can go, so the game picks it.
        scn.DSPlayCard(atmospheric, "Deploy a TIE Assault Squadron for free");
        scn.PassAllResponses();

        assertEquals(wakeelmui, tas.getAtLocation());
        // A deploy, so Sienar Fleet Systems retrieves 3 for a TIE squadron: the Lost Pile's 3 TIEs come back
        // (Atmospheric Assault, a Lost Interrupt, is now the only card there).
        assertEquals(1, scn.GetDSLostPileCount());
        assertEquals(Zone.TOP_OF_LOST_PILE, atmospheric.getZone());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void DeployingATieFighterRetrievesOneAndEarnsNothing() {
        var scn = ready(true);
        var awards = AchievementRecorder.attach(scn);

        // TIE Fighter deploys for 1; Sienar Fleet Systems retrieves 1. Not a squadron.
        TieHarness.darkDeploys(scn, scn.GetDSCard("tie"), scn.GetDSCard("wakeelmui"), 1);

        assertEquals(scn.GetDSCard("wakeelmui"), scn.GetDSCard("tie").getAtLocation());
        assertEquals(2, scn.GetDSLostPileCount());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void ReplacingTiesWithoutSienarFleetSystemsEarnsNothing() {
        var scn = ready(false);
        var awards = AchievementRecorder.attach(scn);

        // The same replacement at Wakeelmui, but Sienar Fleet Systems is not on table.
        darkReplacesThreeTies(scn);

        awards.AssertNobodyEarned(ID);
    }
}
