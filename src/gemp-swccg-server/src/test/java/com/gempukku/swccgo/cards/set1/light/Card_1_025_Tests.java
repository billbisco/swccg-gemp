package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** R4-E1 (Arfour-Eeone) */
public class Card_1_025_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("r4E1", "1_25");
                    put("speeder", "1_151"); // SoroSuub V-35 Landspeeder
                    put("speeder2", "1_151"); // SoroSuub V-35 Landspeeder
                    put("trooper", "1_28"); // Rebel Trooper
                    put("ronto", "1_152"); // Blaster
                    put("xwing", "1_146"); // X-wing
                    put("r2", "1_24"); // R2-X2 (Artoo-Extoo)
                }},
                new HashMap<>() {{
                    put("tatooine", "1_289"); // Tatooine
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
    public void R4E1StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("r4E1").getBlueprint();
        
        assertEquals("R4-E1 (Arfour-Eeone)", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(0, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(ModelType.VEHICLE, card.getModelTypes().iterator().next());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DROID);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void R4E1AddsOneToPowerManeuverAndLandspeedOfANonCreatureVehicleHeIsAboard() {
        var scn = GetScenario();
        //test1: as passenger
        //test2: not another vehicle
        var r4E1 = scn.GetLSCard("r4E1");
        var speeder = scn.GetLSCard("speeder");
        var speeder2 = scn.GetLSCard("speeder2");
        var trooper = scn.GetLSCard("trooper");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(dstart, speeder, speeder2);
        scn.BoardAsPilot(speeder, trooper);
        int power = scn.GetPower(speeder);
        int maneuver = scn.GetManeuver(speeder);
        int landspeed = scn.GetLandspeed(speeder);
        int maneuver2 = scn.GetManeuver(speeder2);
        scn.BoardAsPassenger(speeder, r4E1);
        assertEquals(power + 1, scn.GetPower(speeder)); //test1
        assertEquals(maneuver + 1, scn.GetManeuver(speeder));
        assertEquals(landspeed + 1, scn.GetLandspeed(speeder));
        assertEquals(maneuver2, scn.GetManeuver(speeder2)); //test2
    }

    @Test
    public void R4E1MayDriveTransportVehicles() {
        var scn = GetScenario();
        //test1: an astromech may not drive
        var r4E1 = scn.GetLSCard("r4E1");
        var speeder = scn.GetLSCard("speeder");
        var r2 = scn.GetLSCard("r2");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(dstart, speeder);
        scn.MoveCardsToLSHand(r4E1, r2);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(r4E1);
        scn.LSChooseCard(speeder);
        scn.LSChoose("Driver");
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(speeder, r4E1));
    }
}
