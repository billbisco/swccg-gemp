package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_6_119_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("moseisley", "1_133");
                }},
                new HashMap<>() {{
                    put("pote", "6_119");
                    put("landspeeder", "1_310");
                    put("landspeeder2", "1_310");
                    put("skrilling", "6_123");
                    put("stormtrooper", "1_194");
                    put("chamber", "6_162");
                    put("vader", "1_168");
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
    public void PoteSnitkinStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("pote").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(Species.SKRILLING, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.ALIEN);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SMUGGLER);
        }});
    }

    @Test
    public void PoteSnitkinMakesVehicleHeDrivesPowerPlusThree() {
        var scn = GetScenario();
        //test1: +3 for the vehicle he drives, not for another
        //test2: nothing as a passenger
        var pote = scn.GetDSCard("pote");
        var landspeeder = scn.GetDSCard("landspeeder");
        var landspeeder2 = scn.GetDSCard("landspeeder2");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, landspeeder, landspeeder2);
        scn.BoardAsPilot(landspeeder, pote);
        scn.BoardAsPilot(landspeeder2, stormtrooper);
        assertEquals(2 + 3, scn.GetPower(landspeeder)); //test1
        assertEquals(2, scn.GetPower(landspeeder2));
        scn.MoveCardsToDSHand(pote);
        scn.BoardAsPilot(landspeeder, vader);
        scn.BoardAsPassenger(landspeeder, pote);
        assertEquals(2, scn.GetPower(landspeeder)); //test2
    }

    @Test
    public void PoteSnitkinMakesVehicleHeDrivesMoveForFree() {
        var scn = GetScenario();
        var moseisley = scn.GetLSCard("moseisley");
        var pote = scn.GetDSCard("pote");
        var landspeeder = scn.GetDSCard("landspeeder");
        scn.StartGame();
        scn.MoveLocationToTable(moseisley);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), landspeeder);
        scn.BoardAsPilot(landspeeder, pote);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DrainDSForcePileTo(0);
        scn.SkipToPhase(Phase.MOVE);
        scn.DSMoveCard(landspeeder, moseisley);
        scn.PassAllResponses();
        assertAtLocation(moseisley, landspeeder);
    }

    @Test
    public void PoteSnitkinDoesNotMakeVehiclesDrivenByOthersMoveForFree() {
        var scn = GetScenario();
        var moseisley = scn.GetLSCard("moseisley");
        var pote = scn.GetDSCard("pote");
        var landspeeder = scn.GetDSCard("landspeeder");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(moseisley);
        scn.MoveCardsToLocation(site, landspeeder, pote);
        scn.BoardAsPilot(landspeeder, stormtrooper);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DrainDSForcePileTo(0);
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.DSCardActionAvailable(landspeeder, "Move using landspeed"));
    }

    @Test
    public void PoteSnitkinAtAudienceChamberMakesYourOtherSkrillingsPowerPlusTwoAndForfeitPlusOne() {
        var scn = GetScenario();
        //test1: anywhere on table, but not Pote himself or a stormtrooper
        //test2: nothing while he is elsewhere
        var pote = scn.GetDSCard("pote");
        var skrilling = scn.GetDSCard("skrilling");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var chamber = scn.GetDSCard("chamber");
        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), skrilling);
        scn.MoveCardsToLocation(chamber, pote, stormtrooper);
        assertEquals(2 + 2, scn.GetPower(skrilling)); //test1
        assertEquals(2 + 1, scn.GetForfeit(skrilling));
        assertEquals(2, scn.GetPower(pote));
        assertEquals(3, scn.GetForfeit(pote));
        assertEquals(1, scn.GetPower(stormtrooper));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), pote);
        assertEquals(2, scn.GetPower(skrilling)); //test2
        assertEquals(2, scn.GetForfeit(skrilling));
    }
}
