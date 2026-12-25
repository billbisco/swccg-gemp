package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.game.layout.LocationPlacement;
import com.gempukku.swccgo.common.LocationPlacementDirection;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_8_117_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("farm", "1_132");
                    put("alter", "1_71");
                    put("nabrun", "1_97");
                    put("speeder", "1_149"); // Luke's X-34 Landspeeder
                    put("car", "5_88"); // Cloud Car
                    put("bespin", "5_76");
                    put("clouds", "5_85");
                    put("platform", "5_83"); // Cloud City: Platform 327 (Docking Bay)
                }},
                new HashMap<>() {{
                    put("aratech", "8_117");
                    put("carida", "8_156");
                    put("bike", "8_169");
                    put("bike2", "8_169");
                    put("scout", "8_92");
                    put("scout2", "8_92");
                    put("ship", "1_301");
                    put("db94", "1_291"); //transit from here: 2 Force for the Light Side
                    put("spaceportBay", "7_289");
                    put("yavinBay", "1_297");
                    put("cantina", "1_290"); //interior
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

    @Test
    public void AratechCorporationStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("aratech").getBlueprint();

        assertEquals("Aratech Corporation", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.ENDOR);
        }});
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
    }

    /** Aratech Corporation is on Carida; two speeder bikes stand at Marketplace, the first with a biker scout aboard. */
    private void SetupSpeederBikes(VirtualTableScenario scn) {
        var marketplace = scn.GetDSStartingLocation();
        var carida = scn.GetDSCard("carida");
        var bike = scn.GetDSCard("bike");
        scn.StartGame();
        scn.MoveLocationToTable(carida);
        scn.MoveLocationToTable(scn.GetLSCard("farm"));
        scn.AttachCardsTo(carida, scn.GetDSCard("aratech"));
        scn.MoveCardsToLocation(marketplace, bike, scn.GetDSCard("bike2"), scn.GetLSCard("luke"));
        scn.BoardAsPilot(bike, scn.GetDSCard("scout"));
    }

    @Test
    public void AratechCorporationDeploysOnlyOnCarida() {
        var scn = GetScenario();
        var aratech = scn.GetDSCard("aratech");
        var carida = scn.GetDSCard("carida");
        scn.StartGame();
        scn.MoveCardsToDSHand(aratech);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveLocationToTable(carida);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(aratech);
        assertTrue(scn.DSHasCardChoiceAvailable(carida));
        assertEquals(1, scn.DSGetCardChoiceCount());
        scn.DSChooseCard(carida);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(carida, aratech));
    }

    @Test
    public void AratechCorporationAddsOneToPowerAndForfeitOfBikesPilotedByBikerScouts() {
        var scn = GetScenario();
        var bike = scn.GetDSCard("bike");
        var bike2 = scn.GetDSCard("bike2");
        SetupSpeederBikes(scn);
        // printed forfeit 3; Biker Scout Trooper adds 3 to power 1
        assertEquals(4, scn.GetForfeit(bike));
        assertEquals(5, scn.GetPower(bike));
        assertEquals(3, scn.GetForfeit(bike2));
    }

    @Test
    public void AratechCorporationLetsPilotedSpeederBikeFollowOpponentsCharacterForFree() {
        var scn = GetScenario();
        var bike = scn.GetDSCard("bike");
        var bike2 = scn.GetDSCard("bike2");
        var luke = scn.GetLSCard("luke");
        var farm = scn.GetLSCard("farm");
        SetupSpeederBikes(scn);
        scn.SkipToLSTurn(Phase.MOVE);
        int forcePile = scn.GetDSForcePileCount();
        scn.LSMoveCard(luke, farm);
        for (int i = 0; i < 6 && !(scn.DSAnyDecisionsAvailable() && scn.DSActionAvailable("follow")); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.DSUseCardAction(scn.GetDSCard("aratech"), "Have speeder bike follow");
        assertTrue(scn.DSHasCardChoiceAvailable(bike));
        assertTrue(scn.DSHasCardChoiceNotAvailable(bike2));
        scn.DSChooseCard(bike);
        scn.PassAllResponses();
        assertAtLocation(farm, luke, bike);
        assertTrue(scn.IsAboardAsPilot(bike, scn.GetDSCard("scout")));
        assertAtLocation(scn.GetDSStartingLocation(), bike2);
        assertEquals(forcePile, scn.GetDSForcePileCount());
        assertTrue(scn.AwaitingDSMovePhaseActions());
    }

    @Test
    public void AratechCorporationLetsTwoSpeederBikesFollowTheSameCharacter() {
        var scn = GetScenario();
        var bike = scn.GetDSCard("bike");
        var bike2 = scn.GetDSCard("bike2");
        var luke = scn.GetLSCard("luke");
        var farm = scn.GetLSCard("farm");
        SetupSpeederBikes(scn);
        scn.BoardAsPilot(bike2, scn.GetDSCard("scout2"));
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSMoveCard(luke, farm);
        for (int i = 0; i < 6 && !(scn.DSAnyDecisionsAvailable() && scn.DSActionAvailable("follow")); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.DSUseCardAction(scn.GetDSCard("aratech"), "Have speeder bike follow");
        scn.DSChooseCard(bike);
        for (int i = 0; i < 12 && !(scn.DSAnyDecisionsAvailable() && scn.DSActionAvailable("follow")); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.DSUseCardAction(scn.GetDSCard("aratech"), "Have speeder bike follow");
        scn.DSChooseCard(bike2);
        scn.PassAllResponses();
        assertAtLocation(farm, luke, bike, bike2);
    }

    @Test
    public void AratechCorporationDoesNotFollowYourOwnCard() {
        var scn = GetScenario();
        var scout2 = scn.GetDSCard("scout2");
        var farm = scn.GetLSCard("farm");
        SetupSpeederBikes(scn);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scout2);
        scn.SkipToPhase(Phase.MOVE);
        scn.DSMoveCard(scout2, farm);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSMovePhaseActions());
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("bike"));
    }

    /** The biker scout's bike stands at Docking Bay 94 with an opponent's character. */
    private VirtualTableScenario bikeAtDockingBay(String... locations) {
        var scn = GetScenario();
        var db94 = scn.GetDSCard("db94");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("carida"));
        scn.MoveLocationToTable(db94);
        for (String location : locations) {
            var card = scn.GetDSCard(location);
            if (location.equals("yavinBay")) {
                scn.MoveLocationToTable(card);
            }
            else {
                scn.MoveLocationToTable(card, new LocationPlacement(Title.Tatooine, null, null, db94, LocationPlacementDirection.RIGHT_OF));
            }
        }
        scn.AttachCardsTo(scn.GetDSCard("carida"), scn.GetDSCard("aratech"));
        scn.MoveCardsToLocation(db94, scn.GetDSCard("bike"), scn.GetLSCard("trooper"));
        scn.BoardAsPilot(scn.GetDSCard("bike"), scn.GetDSCard("scout"));
        scn.EnsureLSForcePile(5);
        scn.EnsureDSForcePile(5);
        return scn;
    }

    private boolean followOffered(VirtualTableScenario scn) {
        for (int i = 0; i < 12 && !scn.AwaitingDSMovePhaseActions() && !scn.AwaitingLSMovePhaseActions()
                && !scn.AwaitingDSDeployPhaseActions() && !scn.AwaitingLSDeployPhaseActions(); i++) {
            if (scn.DSAnyDecisionsAvailable() && scn.DSActionAvailable("follow")) {
                return true;
            }
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    private void transit(VirtualTableScenario scn, String toDockingBay) {
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSUseCardAction(scn.GetDSCard("db94"), "transit");
        scn.LSChooseCard(scn.GetDSCard(toDockingBay));
        scn.LSChooseCard(scn.GetLSCard("trooper"));
    }

    private void transport(VirtualTableScenario scn, PhysicalCardImpl toSite) {
        var nabrun = scn.GetLSCard("nabrun");
        scn.MoveCardsToHand(nabrun);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.PrepareLSDestiny(1); //Force to use for the transport
        scn.LSPlayCard(nabrun);
        scn.LSChooseCard(scn.GetDSCard("db94"));
        scn.LSChooseCard(toSite);
        scn.LSChooseCard(scn.GetLSCard("trooper"));
        scn.PassAllResponses();
        scn.LSChooseYes(); //use 1 Force to transport
    }

    @Test
    public void AratechCorporationDoesNotFollowDockingBayTransitToAnotherSystem() {
        var scn = bikeAtDockingBay("yavinBay");
        transit(scn, "yavinBay");
        assertFalse(followOffered(scn));
        assertAtLocation(scn.GetDSCard("yavinBay"), scn.GetLSCard("trooper"));
        assertAtLocation(scn.GetDSCard("db94"), scn.GetDSCard("bike"));
    }

    @Test
    public void AratechCorporationFollowsDockingBayTransitWithinLandspeed() {
        var scn = bikeAtDockingBay("spaceportBay");
        transit(scn, "spaceportBay");
        assertTrue(followOffered(scn));
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("aratech"), "Have speeder bike follow");
        scn.DSChooseCard(scn.GetDSCard("bike"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("spaceportBay"), scn.GetLSCard("trooper"), scn.GetDSCard("bike"));
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void AratechCorporationFollowsNabrunLeids() {
        var scn = bikeAtDockingBay();
        var marketplace = scn.GetDSStartingLocation();
        transport(scn, marketplace);
        assertTrue(followOffered(scn));
        scn.DSUseCardAction(scn.GetDSCard("aratech"), "Have speeder bike follow");
        scn.DSChooseCard(scn.GetDSCard("bike"));
        scn.PassAllResponses();
        assertAtLocation(marketplace, scn.GetLSCard("trooper"), scn.GetDSCard("bike"));
    }

    @Test
    public void AratechCorporationDoesNotFollowToInteriorSite() {
        var scn = bikeAtDockingBay("cantina");
        transport(scn, scn.GetDSCard("cantina"));
        assertFalse(followOffered(scn));
        assertAtLocation(scn.GetDSCard("cantina"), scn.GetLSCard("trooper"));
        assertAtLocation(scn.GetDSCard("db94"), scn.GetDSCard("bike"));
    }

    @Test
    public void AratechCorporationImmuneToAlterOnlyWhileYouOccupyCarida() {
        var scn = GetScenario();
        var alter = scn.GetLSCard("alter");
        var carida = scn.GetDSCard("carida");
        scn.StartGame();
        scn.MoveLocationToTable(carida);
        scn.AttachCardsTo(carida, scn.GetDSCard("aratech"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToHand(alter);

        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardPlayAvailable(alter));

        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToLocation(carida, scn.GetDSCard("ship"));
        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(scn.LSCardPlayAvailable(alter));
    }

    private VirtualTableScenario GetScenarioWithOtherCards() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("alter", "1_71"); // Alter
                    put("obi", "1_21"); // Obi-Wan Kenobi
                    put("cruiser", "9_79"); // Mon Calamari Star Cruiser
                }},
                new HashMap<>() {{
                    put("aratech", "8_117"); // Aratech Corporation
                    put("carida", "8_156"); // Carida
                    put("forest", "8_162"); // Endor: Dense Forest
                    put("clearing", "8_164"); // Endor: Forest Clearing
                    put("endor", "8_157"); // Endor
                    put("bike", "8_169"); // Speeder Bike
                    put("bike2", "8_169"); // Speeder Bike
                    put("bike3", "8_169"); // Speeder Bike
                    put("scout", "8_92"); // Biker Scout Trooper
                    put("scout2", "8_92"); // Biker Scout Trooper
                    put("pilot", "1_180"); // Imperial Pilot
                    put("tie", "1_304"); // TIE Fighter
                    put("tatooine", "1_289"); // Tatooine
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    /** A biker scout on a speeder bike and Luke at the Dense Forest. */
    private VirtualTableScenario GetEndorScenario() {
        var scn = GetScenarioWithOtherCards();
        var forest = scn.GetDSCard("forest");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("carida"));
        scn.MoveLocationToTable(forest);
        scn.MoveLocationToTable(scn.GetDSCard("clearing"));
        scn.AttachCardsTo(scn.GetDSCard("carida"), scn.GetDSCard("aratech"));
        scn.MoveCardsToLocation(forest, scn.GetDSCard("bike"), scn.GetDSCard("bike2"), scn.GetDSCard("bike3"), scn.GetLSCard("luke"));
        scn.BoardAsPilot(scn.GetDSCard("bike"), scn.GetDSCard("scout"));
        scn.BoardAsPilot(scn.GetDSCard("bike2"), scn.GetDSCard("pilot"));
        return scn;
    }

    /** Passes until the player may respond to the move; false if the action is over first. */
    private boolean mayFollow(VirtualTableScenario scn) {
        boolean offered = false;
        for (int i = 0; i < 10 && !offered && !scn.AwaitingDSMovePhaseActions(); ++i) {
            offered = scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(scn.GetDSCard("aratech"), "follow");
            if (!offered)
                scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return offered;
    }

    @Test
    public void AratechCorporationBikeMayStayBehind() {
        var scn = GetEndorScenario();
        scn.LSActivateForceCheat(2);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSMoveCard(scn.GetLSCard("luke"), scn.GetDSCard("clearing"));
        assertTrue(mayFollow(scn));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("clearing"), scn.GetLSCard("luke"));
        assertAtLocation(scn.GetDSCard("forest"), scn.GetDSCard("bike"));
    }

    @Test
    public void AratechCorporationBikeDoesNotFollowFromAnotherSiteOrYourOwnCard() {
        var scn = GetEndorScenario();
        scn.MoveCardsToLocation(scn.GetDSCard("clearing"), scn.GetDSCard("bike"));
        scn.LSActivateForceCheat(2);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSMoveCard(scn.GetLSCard("luke"), scn.GetDSCard("clearing"));
        assertFalse(mayFollow(scn));

        var own = GetEndorScenario();
        own.MoveCardsToLocation(own.GetDSCard("forest"), own.GetDSFiller(1));
        own.DSActivateForceCheat(2);
        own.SkipToPhase(Phase.MOVE);
        own.DSMoveCard(own.GetDSFiller(1), own.GetDSCard("clearing"));
        assertFalse(own.DSAnyDecisionsAvailable() && own.DSCardActionAvailable(own.GetDSCard("aratech")));
    }

    /** Carida with the Effect; the biker scout's bike at the site in the middle of three. */
    private VirtualTableScenario passThroughMiddleSite() {
        var scn = GetScenario();
        var marketplace = scn.GetDSStartingLocation();
        var db94 = scn.GetDSCard("db94");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("carida"));
        scn.MoveLocationToTable(db94, new LocationPlacement(Title.Tatooine, null, null, marketplace, LocationPlacementDirection.RIGHT_OF));
        scn.MoveLocationToTable(scn.GetLSCard("farm"), new LocationPlacement(Title.Tatooine, null, null, marketplace, LocationPlacementDirection.LEFT_OF));
        scn.AttachCardsTo(scn.GetDSCard("carida"), scn.GetDSCard("aratech"));
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("bike"));
        scn.BoardAsPilot(scn.GetDSCard("bike"), scn.GetDSCard("scout"));
        scn.MoveCardsToLocation(scn.GetLSCard("farm"), scn.GetLSCard("speeder"));
        scn.BoardAsPilot(scn.GetLSCard("speeder"), scn.GetLSCard("luke"));
        scn.LSActivateForceCheat(3);
        scn.SkipToLSTurn(Phase.MOVE);
        return scn;
    }

    @Test
    public void AratechCorporationFollowsVehicleThatMovedThroughTheSite() {
        var scn = passThroughMiddleSite();
        scn.LSMoveCard(scn.GetLSCard("speeder"), scn.GetDSCard("db94"));
        assertTrue(followOffered(scn));
        scn.DSUseCardAction(scn.GetDSCard("aratech"), "Have speeder bike follow");
        scn.DSChooseCard(scn.GetDSCard("bike"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("db94"), scn.GetLSCard("speeder"), scn.GetDSCard("bike"));
    }

    @Test
    public void AratechCorporationDoesNotFollowCloudCarToACloudSector() {
        var scn = GetScenario();
        var platform = scn.GetLSCard("platform");
        var clouds = scn.GetLSCard("clouds");
        var car = scn.GetLSCard("car");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("carida"));
        scn.MoveLocationToTable(scn.GetLSCard("bespin"));
        scn.MoveLocationToTable(clouds);
        scn.MoveLocationToTable(platform);
        scn.AttachCardsTo(scn.GetDSCard("carida"), scn.GetDSCard("aratech"));
        scn.MoveCardsToLocation(platform, car, scn.GetDSCard("bike"));
        scn.BoardAsPilot(scn.GetDSCard("bike"), scn.GetDSCard("scout"));
        scn.LSActivateForceCheat(3);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSUseCardAction(car);
        if (scn.LSHasCardChoiceAvailable(clouds))
            scn.LSChooseCard(clouds);
        assertFalse(followOffered(scn));
        assertAtLocation(clouds, car);
        assertAtLocation(platform, scn.GetDSCard("bike"));
    }
}
