package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_8_053_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("alongside", "8_53");
                    put("bike", "8_83");
                    put("speeder", "3_69");
                    put("luke", "1_19");
                    put("scout", "8_15");
                    put("hiker", "3_16");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("car", "5_178");
                    put("walker", "104_5");
                    put("bantha", "1_307");
                    put("trooper", "1_194");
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
    public void GetAlongsideThatOneStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("alongside").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

        /** Snowspeeder (maneuver 4) against Cloud Car: Light Side totals its destiny + 4, Dark Side its destiny. */
        private void Race(VirtualTableScenario scn, int lightDestiny, int darkDestiny) {
            var site = scn.GetDSStartingLocation();
            scn.MoveCardsToLSHand(scn.GetLSCard("alongside"));
            scn.MoveCardsToLocation(site, scn.GetLSCard("speeder"), scn.GetDSCard("car"));
            assertEquals(4, scn.GetManeuver(scn.GetLSCard("speeder")));
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.PrepareLSDestiny(lightDestiny);
            scn.PrepareDSDestiny(darkDestiny);
            scn.LSPlayCard(scn.GetLSCard("alongside"), "Target two");
            scn.LSChooseCard(scn.GetLSCard("speeder"));
            scn.LSChooseCard(scn.GetDSCard("car"));
            scn.PassAllResponses();
            assertTrue(scn.AwaitingDSControlPhaseActions());
            assertInZone(Zone.USED_PILE, scn.GetLSCard("alongside"));
        }

    @Test
    public void GetAlongsideThatOneLosesOpponentsVehicleWithLowestTotal() {
        var scn = GetScenario();
        var speeder = scn.GetLSCard("speeder");
        var car = scn.GetDSCard("car");

        scn.StartGame();
        Race(scn, 1, 4);
        assertInZone(Zone.TOP_OF_LOST_PILE, car);
        assertAtLocation(scn.GetDSStartingLocation(), speeder);
    }

    @Test
    public void GetAlongsideThatOneLosesNeitherVehicleWhenTied() {
        var scn = GetScenario();
        var speeder = scn.GetLSCard("speeder");
        var car = scn.GetDSCard("car");

        scn.StartGame();
        Race(scn, 1, 5);
        assertAtLocation(scn.GetDSStartingLocation(), speeder, car);
    }

    @Test
    public void GetAlongsideThatOneLosesYourVehicleWithLowestTotal() {
        var scn = GetScenario();
        var speeder = scn.GetLSCard("speeder");
        var car = scn.GetDSCard("car");

        scn.StartGame();
        Race(scn, 1, 6);
        assertInZone(Zone.TOP_OF_LOST_PILE, speeder);
        assertAtLocation(scn.GetDSStartingLocation(), car);
    }

    @Test
    public void GetAlongsideThatOneRequiresTwoNonCreatureVehiclesWithManeuverAtSameSite() {
        var scn = GetScenario();
        //test1: a vehicle with armor instead of maneuver
        //test2: a creature vehicle
        //test3: a vehicle at another site
        //test4: with a legal target present it may be played
        var alongside = scn.GetLSCard("alongside");
        var speeder = scn.GetLSCard("speeder");
        var car = scn.GetDSCard("car");
        var walker = scn.GetDSCard("walker");
        var bantha = scn.GetDSCard("bantha");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(alongside);
        scn.MoveCardsToLocation(site, speeder, walker);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), car);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(alongside)); //test1 //test3
        scn.MoveCardsToLocation(site, bantha);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(alongside)); //test2
        scn.MoveCardsToLocation(site, car);
        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(scn.LSCardPlayAvailable(alongside)); //test4
    }

    @Test
    public void GetAlongsideThatOneAddsOneBattleDestinyWithLukePilotingYourSpeederBike() {
        var scn = GetScenario();
        var alongside = scn.GetLSCard("alongside");
        var bike = scn.GetLSCard("bike");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(alongside, luke);
        scn.MoveCardsToLocation(site, bike, trooper);
        scn.BoardAsPilot(bike, luke);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        int destinies = scn.GetLSBattleDestinyCount();
        scn.LSPlayCard(alongside, "Add one battle destiny");
        scn.PassAllResponses();

        assertEquals(destinies + 1, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void GetAlongsideThatOneAddsOneBattleDestinyWithAScoutPilotingYourSpeederBike() {
        var scn = GetScenario();
        var alongside = scn.GetLSCard("alongside");
        var bike = scn.GetLSCard("bike");
        var scout = scn.GetLSCard("scout");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(alongside, scout);
        scn.MoveCardsToLocation(site, bike, trooper);
        scn.BoardAsPilot(bike, scout);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);

        assertTrue(scn.LSCardPlayAvailable(alongside, "Add one battle destiny"));
    }

    @Test
    public void GetAlongsideThatOneDoesNotAddBattleDestinyWithAnotherPilotOrAScoutPassenger() {
        var scn = GetScenario();
        var alongside = scn.GetLSCard("alongside");
        var bike = scn.GetLSCard("bike");
        var han = scn.GetLSCard("han");
        var hiker = scn.GetLSCard("hiker");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(alongside, han, hiker);
        scn.MoveCardsToLocation(site, bike, trooper);
        scn.BoardAsPilot(bike, han);
        scn.BoardAsPassenger(bike, hiker);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);

        assertFalse(scn.LSCardPlayAvailable(alongside));
    }
}
