package com.gempukku.swccgo.cards;

import com.gempukku.swccgo.cards.set1281.light.Card_1281_037_Tests;
import com.gempukku.swccgo.cards.legacy.MissionTestSupport;
import com.gempukku.swccgo.cards.set1273.dark.LegacyVb73DarkTestSupport;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** The clauses that set the Virtual Legacy states coded on 24 December 2026 apart from their neighbors, played out. */
public class LegacyBatchDec24GameplayTests {
    private static VirtualTableScenario scenario(HashMap<String, String> light, HashMap<String, String> dark) {
        return new VirtualTableScenario(light, dark, 20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    private VirtualTableScenario lightControlsThreeNarShaddaaSites(String chartsId) {
        var scn = scenario(new HashMap<>() {{
            put("charts", chartsId);
            put("rest", "1281_39");
            put("street", "1281_40");
            put("undercity", "1281_41");
            put("narshaddaa", "200_58");
            put("lando", "601_50");
            put("leia", "1_17");
            put("han", "1_11");
        }}, new HashMap<>());
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("narshaddaa"));
        scn.MoveLocationToTable(scn.GetLSCard("rest"));
        scn.MoveLocationToTable(scn.GetLSCard("street"));
        scn.MoveLocationToTable(scn.GetLSCard("undercity"));
        scn.AttachCardsTo(scn.GetLSCard("rest"), scn.GetLSCard("charts"));
        scn.MoveCardsToLocation(scn.GetLSCard("rest"), scn.GetLSCard("lando"));
        scn.MoveCardsToLocation(scn.GetLSCard("street"), scn.GetLSCard("leia"));
        scn.MoveCardsToLocation(scn.GetLSCard("undercity"), scn.GetLSCard("han"));
        scn.SkipToLSTurn(Phase.CONTROL);
        return scn;
    }

    @Test
    public void ImperialNavigationChartsFirstPrintingStealIsOptional() {
        var scn = lightControlsThreeNarShaddaaSites("2281_4032");
        var charts = scn.GetLSCard("charts");
        assertEquals(Zone.ATTACHED, charts.getZone()); // not stolen by itself
        assertTrue(scn.LSCardActionAvailable(charts, "Steal"));
        scn.LSUseCardAction(charts, "Steal");
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, charts);
    }

    @Test
    public void ImperialNavigationChartsErrataStealsWithoutBeingAsked() {
        var scn = lightControlsThreeNarShaddaaSites("2281_1032");
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("charts"));
    }

    @Test
    public void ScoundrelsLuckFirstPrintingDoesNotStackAnInactiveScoundrelEffect() {
        var helper = new Card_1281_037_Tests();
        assertFalse(helper.inactiveScoundrelEffectStackedAtStartOfTurn("2281_4037"));
    }

    @Test
    public void KesselSurveillanceSystemFirstPrintingDeploysSpiceMineAdministratorHere() {
        var scn = scenario(new HashMap<>(), new HashMap<>() {{
            put("surveillance", "2273_4010");
            put("office", "1273_18");
            put("doole", "1273_9");
        }});
        scn.StartGame();
        MissionTestSupport.ensurePlanetLayout(scn, "Kessel", 8);
        var office = scn.GetDSCard("office");
        var surveillance = scn.GetDSCard("surveillance");
        var doole = scn.GetDSCard("doole");
        scn.MoveLocationToTable(office);
        scn.AttachCardsTo(office, surveillance);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(doole);
        scn.DSUseCardAction(surveillance, "Deploy Spice Mine Administrator here");
        LegacyVb73DarkTestSupport.resolveUntil(scn, () -> doole.getZone() == Zone.AT_LOCATION);
        assertEquals(office, doole.getAtLocation());
    }

    private VirtualTableScenario huntDownScenario(String huntId) {
        return new VirtualTableScenario(new HashMap<>(), new HashMap<>() {{
            put("hunt", huntId);
            put("system", "7_275");
            put("city", "7_277");
            put("plans", "601_73");
            put("trace", "1240_40");
            put("shadow", "601_95");
        }}, 20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DoNothingSetup,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    /** Starts the game with the objective and answers its deployment choices; true when If The Trace Was Correct was offered. */
    private static boolean traceOfferedWhenObjectiveDeploys(VirtualTableScenario scn) {
        PhysicalCardImpl trace = scn.GetDSCard("trace");
        scn.StartGame();
        assertTrue(scn.DSDecisionAvailable("Choose where to deploy")); // A Sith's Plans, on Imperial City
        scn.DSChooseCard(scn.GetDSCard("city"));
        if (!scn.DSHasCardChoiceAvailable(trace)) {
            assertEquals(Phase.ACTIVATE, scn.GetCurrentPhase()); // the objective finished deploying without it
            return false;
        }
        scn.DSChooseCard(trace);
        assertTrue(trace.getZone().isInPlay());
        return true;
    }

    @Test
    public void HuntDownPcCardImageMayAlsoDeployIfTheTraceWasCorrect() {
        assertTrue(traceOfferedWhenObjectiveDeploys(huntDownScenario("2240_3058")));
    }

    @Test
    public void HuntDownCurrentTextMayNotDeployIfTheTraceWasCorrect() {
        assertFalse(traceOfferedWhenObjectiveDeploys(huntDownScenario("1240_58")));
    }

    @Test
    public void HuntDownPcCardImageTakesRogueShadowIntoHand() {
        var scn = scenario(new HashMap<>(), new HashMap<>() {{
            put("hunt", "2240_3058");
            put("shadow", "601_95");
        }});
        var hunt = scn.GetDSCard("hunt");
        var shadow = scn.GetDSCard("shadow");
        scn.MoveOutOfPlay(hunt);
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(hunt);
        hunt.setObjectiveDeploymentComplete(true);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(shadow);
        scn.DSUseCardAction(hunt, "Take Rogue Shadow");
        scn.DSChooseCard(shadow);
        scn.PassAllResponses();
        assertInZone(Zone.HAND, shadow);
    }

    @Test
    public void MaraJadeWithLightsaberOlderPrintingsArePowerPlusOneWithLukeOnTable() {
        for (String id : new String[]{"2240_10", "2240_1010"}) {
            var scn = scenario(new HashMap<>() {{
                put("luke", "1_19");
            }}, new HashMap<>() {{
                put("mara", id);
            }});
            var mara = scn.GetDSCard("mara");
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), mara);
            assertEquals(id, 4, scn.GetPower(mara));
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
            assertEquals(id, 5, scn.GetPower(mara));
        }
    }

    @Test
    public void BailOrganaFatherOfRebellionOlderPrintingsRetrieveOneForceWhenARebelBattles() {
        for (String id : new String[]{"2272_14", "2272_1014", "2272_2014"}) {
            var scn = scenario(new HashMap<>() {{
                put("bail", id);
                put("han", "1_11");
            }}, new HashMap<>() {{
                put("trooper", "1_194");
            }});
            var site = scn.GetLSStartingLocation();
            scn.StartGame();
            scn.MoveCardsToLocation(site, scn.GetLSCard("bail"), scn.GetLSCard("han"), scn.GetDSCard("trooper"));
            scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(1));
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.LSInitiateBattle(site);
            for (int i = 0; i < 4 && !scn.LSAnyDecisionsAvailable(); i++)
                scn.DSPass();
            assertTrue(id, scn.LSCardActionAvailable(scn.GetLSCard("bail"), "Retrieve 1 Force"));
        }
    }
}
