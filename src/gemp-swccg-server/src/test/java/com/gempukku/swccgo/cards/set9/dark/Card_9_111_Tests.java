package com.gempukku.swccgo.cards.set9.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Lieutenant Endicott */
public class Card_9_111_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("platform", "5_83"); // Cloud City: Platform 327 (Docking Bay)
                    put("trooper", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("card", "9_111"); // Lieutenant Endicott
                    put("deathstar", "9_142"); // Death Star II
                    put("bay", "9_145"); // Death Star II: Docking Bay
                    put("endor", "8_157"); // Endor
                    put("forest", "8_161"); // Endor: Dark Forest
                    put("bunker", "8_160"); // Endor: Bunker
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void LieutenantEndicottStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Lieutenant Endicott", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.DEATH_STAR_II);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private int GetForceUsedToDeploy(String site) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("platform"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(scn.GetDSCard("card"), site.equals("platform") ? scn.GetLSCard("platform") : scn.GetLSStartingLocation());
        assertInZone(Zone.AT_LOCATION, scn.GetDSCard("card"));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void LieutenantEndicottDeploysForTwoLessToDockingBay() {
        assertEquals(0, GetForceUsedToDeploy("platform"));
    }

    @Test
    public void LieutenantEndicottDeploysForFullCostToOtherSite() {
        assertEquals(2, GetForceUsedToDeploy("chasm"));
    }

    /** Your move phase: the second Death Star orbits Endor (or not), Endicott is at its docking bay (or not), and Vader is at the given site. */
    private VirtualTableScenario GetMovePhase(boolean orbitsEndor, boolean endicottAtBay, String vaderSite) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("endor"));
        scn.MoveLocationToTable(scn.GetDSCard("deathstar"));
        scn.GetDSCard("deathstar").setSystemOrbited(orbitsEndor ? "Endor" : "Tatooine");
        scn.MoveLocationToTable(scn.GetDSCard("bay"));
        scn.MoveLocationToTable(scn.GetDSCard("bunker"));
        scn.MoveLocationToTable(scn.GetDSCard("forest"));
        scn.MoveCardsToLocation(endicottAtBay ? scn.GetDSCard("bay") : scn.GetLSStartingLocation(), scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSCard(vaderSite), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.MOVE);
        return scn;
    }

    @Test
    public void LieutenantEndicottAllowsYouToShuttleForFreeFromDeathStarDockingBayToExteriorSite() {
        var scn = GetMovePhase(true, true, "bay");
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("vader"), "Shuttle");
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSCard("forest")));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("bunker")));
        scn.DSChooseCard(scn.GetDSCard("forest"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("forest"), scn.GetDSCard("vader"));
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void LieutenantEndicottAllowsYouToShuttleForFreeFromExteriorSiteToDeathStarDockingBay() {
        var scn = GetMovePhase(true, true, "forest");
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("vader"), "Shuttle");
        scn.DSChooseCard(scn.GetDSCard("bay"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("bay"), scn.GetDSCard("vader"));
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void LieutenantEndicottDoesNotAllowShuttleFromInteriorSite() {
        var scn = GetMovePhase(true, true, "bunker");
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("vader"), "Shuttle"));
    }

    @Test
    public void LieutenantEndicottDoesNotAllowShuttleWhenDeathStarDoesNotOrbitThatSystem() {
        var scn = GetMovePhase(false, true, "bay");
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("vader"), "Shuttle"));
    }

    @Test
    public void LieutenantEndicottMustBeAtDeathStarDockingBayToAllowShuttle() {
        var scn = GetMovePhase(true, false, "bay");
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("vader"), "Shuttle"));
    }

    @Test
    public void LieutenantEndicottDoesNotAllowOpponentToShuttle() {
        var scn = GetMovePhase(true, true, "bay");
        scn.MoveCardsToLocation(scn.GetDSCard("forest"), scn.GetLSCard("trooper"));
        scn.SkipToLSTurn(Phase.MOVE);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("trooper"), "Shuttle"));
    }
}
