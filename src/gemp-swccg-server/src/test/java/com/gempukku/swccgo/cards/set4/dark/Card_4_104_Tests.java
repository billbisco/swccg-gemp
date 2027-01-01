package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Lieutenant Suba */
public class Card_4_104_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rebel", "1_28"); // Rebel Trooper
                    put("bay", "1_124"); // Death Star: Docking Bay 327
                }},
                new HashMap<>() {{
                    put("card", "4_104"); // Lieutenant Suba
                    put("comm", "4_159"); // Executor: Comm Station
                    put("trooper", "1_194"); // Stormtrooper
                    put("trooper2", "1_194"); // Stormtrooper
                    put("handTrooper", "1_194"); // Stormtrooper
                    put("motti", "1_164"); // Admiral Motti
                    put("support", "3_136"); // Tactical Support
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void LieutenantSubaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Lieutenant Suba", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(4, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.DAGOBAH);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Docking Bay 327 and the Executor's Comm Station are on table; Suba is at the given site. */
    private VirtualTableScenario GetSubaAt(String site) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("bay"));
        scn.MoveLocationToTable(scn.GetDSCard("comm"));
        scn.MoveCardsToLocation(GetSite(scn, site), scn.GetDSCard("card"));
        return scn;
    }

    private PhysicalCardImpl GetSite(VirtualTableScenario scn, String site) {
        return switch (site) {
            case "bay" -> scn.GetLSCard("bay");
            case "comm" -> scn.GetDSCard("comm");
            default -> scn.GetLSStartingLocation();
        };
    }

    /** The Force you use to deploy a Stormtrooper to the second site while Suba is at the first site. */
    private int GetForceUsedToDeployTrooper(String subaSite, String site) {
        var scn = GetSubaAt(subaSite);
        scn.MoveCardsToDSHand(scn.GetDSCard("handTrooper"));
        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(scn.GetDSCard("handTrooper"), GetSite(scn, site));
        assertAtLocation(GetSite(scn, site), scn.GetDSCard("handTrooper"));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void LieutenantSubaMakesYourTroopersDeployFreeToHisDeathStarOrExecutorSite() {
        assertEquals(0, GetForceUsedToDeployTrooper("bay", "bay"));
        assertEquals(0, GetForceUsedToDeployTrooper("comm", "comm"));
    }

    @Test
    public void LieutenantSubaDoesNotMakeTroopersDeployFreeElsewhere() {
        assertEquals(1, GetForceUsedToDeployTrooper("bay", "comm"));
        assertEquals(1, GetForceUsedToDeployTrooper("chasm", "chasm"));
    }

    private void AssertTrooperBonus(String site, int bonus) {
        var scn = GetSubaAt(site);
        var location = GetSite(scn, site);
        scn.MoveCardsToLocation(location, scn.GetDSCard("trooper"), scn.GetDSCard("motti"), scn.GetLSCard("rebel"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper2"));
        assertEquals(1 + bonus, scn.GetPower(scn.GetDSCard("trooper")));
        assertEquals(2 + bonus, scn.GetForfeit(scn.GetDSCard("trooper")));
        assertEquals(1, scn.GetPower(scn.GetDSCard("trooper2")));
        assertEquals(2, scn.GetForfeit(scn.GetDSCard("trooper2")));
        assertEquals(3, scn.GetPower(scn.GetDSCard("motti")));
        assertEquals(1, scn.GetPower(scn.GetLSCard("rebel")));
    }

    @Test
    public void LieutenantSubaAddsOneToPowerAndForfeitOfYourTroopersAtHisDeathStarOrExecutorSite() {
        AssertTrooperBonus("bay", 1);
        AssertTrooperBonus("comm", 1);
    }

    @Test
    public void LieutenantSubaAddsNothingToTroopersAtOtherSites() {
        AssertTrooperBonus("chasm", 0);
    }

    @Test
    public void LieutenantSubaTakesTacticalSupportIntoHandFromReserveDeckForOneForce() {
        var scn = GetSubaAt("bay");
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("support"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("support"));
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"));
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("support"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("support"));
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }

    @Test
    public void LieutenantSubaRequiresOneForceAndDeathStarOrExecutorSiteToSearch() {
        var scn = GetSubaAt("chasm");
        scn.DSActivateForceCheat(1);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
        scn = GetSubaAt("bay");
        scn.SkipToPhase(Phase.CONTROL);
        scn.DrainDSForcePileTo(0);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }
}
