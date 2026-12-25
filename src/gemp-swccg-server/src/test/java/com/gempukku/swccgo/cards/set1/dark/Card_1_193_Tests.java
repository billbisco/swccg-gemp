package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** R4-M9 (Arfour-Emmnine) */
public class Card_1_193_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("card", "1_193"); // R4-M9 (Arfour-Emmnine)
                    put("floater", "2_157"); // Mobquet A-1 Deluxe Floater
                    put("floater2", "2_157"); // Mobquet A-1 Deluxe Floater
                    put("trooper", "1_194"); // Stormtrooper
                    put("bantha", "1_307"); // Bantha
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void R4M9StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("R4-M9 (Arfour-Emmnine)", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DROID);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void R4M9AddsOneToPowerManeuverAndLandspeedOfVehicleItIsAboard() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("floater"), scn.GetDSCard("floater2"));
        scn.BoardAsPilot(scn.GetDSCard("floater"), scn.GetDSCard("trooper"));
        scn.BoardAsPilot(scn.GetDSCard("floater2"), scn.GetDSFiller(1));
        scn.BoardAsPassenger(scn.GetDSCard("floater"), scn.GetDSCard("card"));
        assertEquals(2 + 1, scn.GetPower(scn.GetDSCard("floater")));
        assertEquals(5 + 1, scn.GetManeuver(scn.GetDSCard("floater")));
        assertEquals(3 + 1, scn.GetLandspeed(scn.GetDSCard("floater")));
        assertEquals(5, scn.GetManeuver(scn.GetDSCard("floater2")));
    }

    @Test
    public void R4M9DoesNotAddToCreatureVehicleItIsAboard() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("bantha"));
        int power = scn.GetPower(scn.GetDSCard("bantha"));
        int landspeed = scn.GetLandspeed(scn.GetDSCard("bantha"));
        scn.BoardAsPassenger(scn.GetDSCard("bantha"), scn.GetDSCard("card"));
        assertEquals(power, scn.GetPower(scn.GetDSCard("bantha")));
        assertEquals(landspeed, scn.GetLandspeed(scn.GetDSCard("bantha")));
    }

    @Test
    public void R4M9MayDriveTransportVehicle() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("floater"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        scn.DSChooseCard(scn.GetDSCard("floater"));
        scn.DSChoose("Driver");
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(scn.GetDSCard("floater"), scn.GetDSCard("card")));
    }
}
