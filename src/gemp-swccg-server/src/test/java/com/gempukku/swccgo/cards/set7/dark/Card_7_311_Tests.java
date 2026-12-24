package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;

public class Card_7_311_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rebel", "1_28");
                    put("falcon", "109_2");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("cloudCar", "7_311");
                    put("cloudCity", "5_165");
                    put("trooper", "1_194");
                    put("tie", "1_304");
                    put("bespin", "5_164");
                }},
                20,
                20,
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
    public void CombatCloudCarStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("cloudCar").getBlueprint();

        assertEquals("Combat Cloud Car", card.getTitle());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.COMBAT, card.getCardSubtype());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(5, card.getLandspeed(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.VEHICLE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VEHICLE);
            add(Icon.SPECIAL_EDITION);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ENCLOSED);
        }});
    }

    @Test
    public void CombatCloudCarAddsOneToPowerAndManeuverOnlyAtCloudSectors() {
        var scn = GetScenario();
        var cloudCar = scn.GetDSCard("cloudCar");
        var cloudCity = scn.GetDSCard("cloudCity");
        var bespin = scn.GetDSCard("bespin");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(bespin);
        scn.MoveLocationToTable(cloudCity);
        scn.MoveCardsToLocation(dsSite, cloudCar);
        assertEquals(3, scn.GetPower(cloudCar));
        assertEquals(4, scn.GetManeuver(cloudCar));
        assertEquals(2, scn.GetDSAbilityAtLocation(dsSite));
        scn.MoveCardsToLocation(cloudCity, cloudCar);
        assertEquals(4, scn.GetPower(cloudCar));
        assertEquals(5, scn.GetManeuver(cloudCar));
    }

    @Test
    public void CombatCloudCarMayDeployAsReactToCloudSector() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var cloudCar = scn.GetDSCard("cloudCar");
        var cloudCity = scn.GetDSCard("cloudCity");
        var tie = scn.GetDSCard("tie");
        var bespin = scn.GetDSCard("bespin");

        scn.StartGame();
        scn.MoveLocationToTable(bespin);
        scn.MoveLocationToTable(cloudCity);
        scn.MoveCardsToLocation(cloudCity, tie, xwing);
        scn.MoveCardsToDSHand(cloudCar);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(4);
        scn.LSUseCardAction(cloudCity, "Initiate battle");
        scn.PassForceUseResponses();
        for (int i = 0; i < 30 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(cloudCar)); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSUseCardAction(cloudCar);
        scn.DSChooseCard(cloudCity);
        scn.PassAllResponses();
        assertAtLocation(cloudCity, cloudCar);
    }

    @Test
    public void CombatCloudCarMayMoveLikeStarfighterAtCloudSector() {
        var scn = GetScenario();
        var cloudCar = scn.GetDSCard("cloudCar");
        var cloudCity = scn.GetDSCard("cloudCity");
        var bespin = scn.GetDSCard("bespin");

        scn.StartGame();
        scn.MoveLocationToTable(bespin);
        scn.MoveLocationToTable(cloudCity);
        scn.MoveCardsToLocation(cloudCity, cloudCar);
        scn.SkipToPhase(Phase.MOVE);
        System.out.println("DBG " + scn.GetDSAvailableActions());
    }
}
