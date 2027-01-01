package com.gempukku.swccgo.cards.set209.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;

public class Card_209_026_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("landingPad", "209_26");
                    put("coruscantBay", "12_74"); // Coruscant: Docking Bay
                    put("scarif", "209_23");
                    put("trooper", "1_28");
                    put("speeder", "3_66"); // Rogue 1 (combat vehicle)
                }},
                new HashMap<>() {{
                    put("gate", "216_18"); // Shield Gate
                    put("stormtrooper", "1_194");
                    put("scout", "8_172"); // Tempest Scout 1 (combat vehicle)
                    put("droid", "1_175"); // EG-6
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void ScarifLandingPadNineStatsAreCorrect() {
        /**
         * Title: Scarif: Landing Pad Nine (Docking Bay)
         * Side: Light
         * Type: Location
         * Subtype: SITE
         * Uniqueness: UNIQUE
         * Destiny: 0
         * Icons: Dark Force, Light Force, Exterior Site, Planet, Scomp Link, Endor, Virtual Set 9
         * Keywords: Docking Bay
         * Set: Virtual Set 9
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("landingPad").getBlueprint();

        assertEquals("Scarif: Landing Pad Nine (Docking Bay)", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetLSCard("landingPad")));
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetLSCard("landingPad")));
        assertEquals("Your docking bay transit from here requires 2 Force. Your combat vehicles deploy +1 here.", card.getLocationDarkSideGameText());
        assertEquals("Your docking bay transit to or from here requires +1 Force (+4 Force if Shield Gate on table).", card.getLocationLightSideGameText());
        assertEquals(ExpansionSet.SET_9, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.SCOMP_LINK);
            add(Icon.ENDOR);
            add(Icon.VIRTUAL_SET_9);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DOCKING_BAY);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Table(boolean gate) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("scarif"));
        scn.MoveLocationToTable(scn.GetLSCard("landingPad"));
        scn.MoveLocationToTable(scn.GetLSCard("coruscantBay"));
        if (gate) scn.AttachCardsTo(scn.GetLSCard("scarif"), scn.GetDSCard("gate"));
        return scn;
    }

    private int LSPaysBetween(String from, String to, boolean gate) {
        var scn = Table(gate);
        scn.MoveCardsToLocation(scn.GetLSCard(from), scn.GetLSCard("trooper"));
        return LSTransitCost(scn, scn.GetLSCard(from), scn.GetLSCard(to), scn.GetLSCard("trooper"));
    }

    private int DSPaysBetween(String from, String to, boolean gate) {
        var scn = Table(gate);
        scn.MoveCardsToLocation(scn.GetLSCard(from), scn.GetDSCard("stormtrooper"));
        return DSTransitCost(scn, scn.GetLSCard(from), scn.GetLSCard(to), scn.GetDSCard("stormtrooper"));
    }

    @Test
    public void ScarifLandingPadNineLightSideTransitFromHereRequiresOneMoreForceOrFourWithShieldGate() {
        assertEquals(1, LSPaysBetween("landingPad", "coruscantBay", false));
        assertEquals(4, LSPaysBetween("landingPad", "coruscantBay", true));
    }

    @Test
    public void ScarifLandingPadNineLightSideTransitToHereRequiresOneMoreForceOrFourWithShieldGate() {
        // Coruscant: Docking Bay requires 1 Force
        assertEquals(1 + 1, LSPaysBetween("coruscantBay", "landingPad", false));
        assertEquals(1 + 4, LSPaysBetween("coruscantBay", "landingPad", true));
    }

    @Test
    public void ScarifLandingPadNineDarkSideTransitFromHereRequiresTwoForceAndToHereNoMore() {
        //test1: from here; test2: Shield Gate changes nothing; test3: to here, only the 2 Force of Coruscant: Docking Bay
        assertEquals(2, DSPaysBetween("landingPad", "coruscantBay", false)); //test1
        assertEquals(2, DSPaysBetween("landingPad", "coruscantBay", true)); //test2
        assertEquals(2, DSPaysBetween("coruscantBay", "landingPad", true)); //test3
    }

    private int DSDeployCost(String card, String site) {
        var scn = Table(false);
        scn.MoveCardsToDSHand(scn.GetDSCard(card));
        DSReady(scn, 8);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard(card));
        scn.DSChooseCard(scn.GetLSCard(site));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard(site), scn.GetDSCard(card));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void ScarifLandingPadNineDarkSideCombatVehiclesDeployPlusOneHere() {
        //test1: here; test2: elsewhere; test3: a character
        assertEquals(2 + 1, DSDeployCost("scout", "landingPad")); //test1
        assertEquals(2, DSDeployCost("scout", "coruscantBay")); //test2
        assertEquals(1, DSDeployCost("droid", "landingPad")); //test3
    }

    @Test
    public void ScarifLandingPadNineDoesNotRaiseDeployCostOfLightSideCombatVehicles() {
        var scn = Table(false);
        scn.MoveCardsToLSHand(scn.GetLSCard("speeder"));
        LSReady(scn, 8);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("speeder"));
        scn.LSChooseCard(scn.GetLSCard("landingPad"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("landingPad"), scn.GetLSCard("speeder"));
        assertEquals(scn.GetLSCard("speeder").getBlueprint().getDeployCost(), force - scn.GetLSForcePileCount(), scn.epsilon);
    }

    private int LSTransitCost(VirtualTableScenario scn, PhysicalCardImpl from, PhysicalCardImpl to, PhysicalCardImpl mover) {
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(8);
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(from, "Docking bay transit");
        scn.LSChooseCard(to);
        scn.LSChooseCard(mover);
        scn.PassAllResponses();
        assertAtLocation(to, mover);
        return force - scn.GetLSForcePileCount();
    }

    private int DSTransitCost(VirtualTableScenario scn, PhysicalCardImpl from, PhysicalCardImpl to, PhysicalCardImpl mover) {
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(8);
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(from, "Docking bay transit");
        scn.DSChooseCard(to);
        scn.DSChooseCard(mover);
        scn.PassAllResponses();
        assertAtLocation(to, mover);
        return force - scn.GetDSForcePileCount();
    }

    private void LSReady(VirtualTableScenario scn, int force) {
        scn.SkipToLSTurn();
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
    }

    private void DSReady(VirtualTableScenario scn, int force) {
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
    }
}
