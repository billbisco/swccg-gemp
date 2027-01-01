package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.CardSubtype;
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
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_7_153_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("patrol", "7_153");
                    put("driver", "1_28");
                    put("passenger", "1_28");
                    put("trooper", "1_28");
                    put("cloudCity", "5_77");
                    put("bespin", "5_76");
                    put("clouds", "5_85");
                    put("coruscantBay", "12_74");
                    put("pilot", "1_19");
                }},
                new HashMap<>() {{
                    put("walker", "1_194");
                    put("mosEisley", "1_295");
                }},
                20, 20,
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
    public void PatrolCraftStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("patrol").getBlueprint();

        assertEquals("Patrol Craft", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(3, card.getManeuver(), scn.epsilon);
        assertEquals(3, card.getLandspeed(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.TRANSPORT, card.getCardSubtype());
        assertEquals(1, card.getPilotCapacity());
        assertEquals(1, card.getPassengerCapacity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.VEHICLE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.VEHICLE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ENCLOSED);
        }});
    }

    @Test
    public void PatrolCraftIsPowerPlusOneAtCoruscantOrBespinOnly() {
        var scn = GetScenario();
        var patrol = scn.GetLSCard("patrol");
        var driver = scn.GetLSCard("driver");
        var cloudCity = scn.GetLSCard("cloudCity");
        var bespin = scn.GetLSCard("bespin");
        var coruscantBay = scn.GetLSCard("coruscantBay");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(coruscantBay);
        scn.MoveLocationToTable(bespin);
        scn.MoveLocationToTable(cloudCity);
        scn.MoveCardsToLocation(dsSite, patrol);
        scn.BoardAsPilot(patrol, driver);
        assertEquals(1, scn.GetPower(patrol));
        scn.MoveCardsToLocation(coruscantBay, patrol);
        assertEquals(2, scn.GetPower(patrol));
        scn.MoveCardsToLocation(cloudCity, patrol);
        assertEquals(2, scn.GetPower(patrol));
    }

    @Test
    public void PatrolCraftCarriesOneDriverAndOnePassenger() {
        var scn = GetScenario();
        var patrol = scn.GetLSCard("patrol");
        var driver = scn.GetLSCard("driver");
        var passenger = scn.GetLSCard("passenger");
        var trooper = scn.GetLSCard("trooper");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, patrol);
        scn.MoveCardsToLSHand(driver, passenger, trooper);
        scn.LSActivateForceCheat(6);
        scn.SkipToLSTurn(Phase.DEPLOY);
        for (var person : new PhysicalCardImpl[]{driver, passenger}) {
            scn.LSDeployCard(person);
            scn.LSChooseCard(patrol);
            if (person == driver)
                scn.LSChoose("Driver");
            scn.PassAllResponses();
            if (scn.AwaitingDSDeployPhaseActions())
                scn.DSPass();
        }
        assertTrue(scn.IsAboard(patrol, driver, passenger));
        scn.LSDeployCard(trooper);
        assertTrue(scn.LSHasCardChoiceNotAvailable(patrol));
    }

    @Test
    public void PatrolCraftDeploysAsReactToOpponentsForceDrain() {
        var scn = GetScenario();
        var patrol = scn.GetLSCard("patrol");
        var walker = scn.GetDSCard("walker");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, walker);
        scn.MoveCardsToLSHand(patrol);
        scn.LSActivateForceCheat(3);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(dsSite);
        scn.LSPlayCard(patrol);
        scn.PassAllResponses();
        scn.LSChooseCard(dsSite);
        scn.PassAllResponses();
        assertAtLocation(dsSite, patrol);
    }

    @Test
    public void PatrolCraftMovesAsReactToOpponentsForceDrain() {
        var scn = GetScenario();
        var patrol = scn.GetLSCard("patrol");
        var driver = scn.GetLSCard("driver");
        var cloudCity = scn.GetLSCard("cloudCity");
        var coruscantBay = scn.GetLSCard("coruscantBay");
        var walker = scn.GetDSCard("walker");
        var mosEisley = scn.GetDSCard("mosEisley");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(coruscantBay);
        scn.MoveLocationToTable(cloudCity);
        scn.MoveLocationToTable(mosEisley);
        scn.MoveCardsToLocation(mosEisley, patrol);
        scn.BoardAsPilot(patrol, driver);
        scn.MoveCardsToLocation(dsSite, walker);
        scn.LSActivateForceCheat(3);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(dsSite);
        scn.LSExpectDecision("orce drain");
        assertTrue(scn.IsAdjacentTo(mosEisley, dsSite));
        scn.LSUseCardAction(patrol, "react");
        scn.LSChooseCard(dsSite);
        scn.PassAllResponses();
        assertAtLocation(dsSite, patrol);
    }

    @Test
    public void PatrolCraftMovesLikeAStarfighterBetweenCloudSectors() {
        var scn = GetScenario();
        var patrol = scn.GetLSCard("patrol");
        var cloudCity = scn.GetLSCard("cloudCity");
        var bespin = scn.GetLSCard("bespin");
        var clouds = scn.GetLSCard("clouds");
        var pilot = scn.GetLSCard("pilot");

        scn.StartGame();
        scn.MoveLocationToTable(bespin);
        scn.MoveLocationToTable(cloudCity);
        scn.MoveLocationToTable(clouds);
        scn.MoveCardsToLocation(cloudCity, patrol);
        scn.BoardAsPilot(patrol, pilot);
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.MOVE);
        assertTrue(scn.LSMoveAvailable(patrol));
        scn.LSMoveCard(patrol, clouds);
        scn.PassAllResponses();
        assertAtLocation(clouds, patrol);
    }
}
