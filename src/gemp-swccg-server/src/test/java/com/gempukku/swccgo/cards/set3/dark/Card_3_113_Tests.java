package com.gempukku.swccgo.cards.set3.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Too Cold For Speeders */
public class Card_3_113_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rogue1", "3_66"); // Rogue 1
                    put("luke", "1_19"); // Luke Skywalker
                    put("tauntaun", "3_70"); // Tauntaun
                    put("trooper", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("card", "3_113"); // Too Cold For Speeders
                    put("sunsdown", "1_230"); // Sunsdown
                    put("hoth", "3_143"); // Hoth
                    put("echoCorridor", "3_146"); // Hoth: Echo Corridor
                    put("atst", "8_173"); // Tempest Scout 2
                    put("marquand", "8_106"); // Major Marquand
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DSStartingLocation("3_148"),
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TooColdForSpeedersStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Too Cold For Speeders", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void TooColdForSpeedersDeploysForTwoForce() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("card"));
        assertEquals(2, force - scn.GetDSForcePileCount());
    }

    /** Rogue 1, a tauntaun and Tempest Scout 2 at a marker site (Ice Plains) or at Echo Corridor. */
    private VirtualTableScenario GetVehicleScenario(boolean markerSite, boolean nighttime) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("hoth"));
        scn.MoveLocationToTable(scn.GetDSCard("echoCorridor"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        if (nighttime)
            scn.AttachCardsTo(scn.GetDSCard("hoth"), scn.GetDSCard("sunsdown"));
        var site = markerSite ? scn.GetDSStartingLocation() : scn.GetDSCard("echoCorridor");
        scn.MoveCardsToLocation(site, scn.GetLSCard("rogue1"), scn.GetLSCard("tauntaun"), scn.GetDSCard("atst"));
        scn.BoardAsPilot(scn.GetLSCard("rogue1"), scn.GetLSCard("luke"));
        scn.BoardAsPassenger(scn.GetLSCard("tauntaun"), scn.GetLSCard("trooper"));
        scn.BoardAsPilot(scn.GetDSCard("atst"), scn.GetDSCard("marquand"));
        assertEquals(nighttime, scn.IsNighttimeAt(site));
        return scn;
    }

    @Test
    public void TooColdForSpeedersMakesNonCreatureVehiclesAtNighttimeMarkerSitesPowerManeuverAndLandspeedZero() {
        var scn = GetVehicleScenario(true, true);
        assertEquals(0, scn.GetPower(scn.GetLSCard("rogue1")));
        assertEquals(0, scn.GetManeuver(scn.GetLSCard("rogue1")));
        assertEquals(0, scn.GetLandspeed(scn.GetLSCard("rogue1")));
    }

    @Test
    public void TooColdForSpeedersAlsoAffectsYourOwnVehicles() {
        var scn = GetVehicleScenario(true, true);
        assertEquals(0, scn.GetPower(scn.GetDSCard("atst")));
        assertEquals(0, scn.GetLandspeed(scn.GetDSCard("atst")));
    }

    @Test
    public void TooColdForSpeedersDoesNotAffectCreatureVehicles() {
        var night = GetVehicleScenario(true, true);
        assertEquals(1, night.GetPower(night.GetLSCard("tauntaun")));
        assertEquals(2, night.GetManeuver(night.GetLSCard("tauntaun")));
        assertTrue(night.GetLandspeed(night.GetLSCard("tauntaun")) > 0);
    }

    @Test
    public void TooColdForSpeedersRequiresNighttimeConditionsAndAMarkerSite() {
        for (var scn : new VirtualTableScenario[]{GetVehicleScenario(true, false), GetVehicleScenario(false, true)}) {
            assertTrue(scn.GetPower(scn.GetLSCard("rogue1")) > 0);
            assertEquals(4, scn.GetManeuver(scn.GetLSCard("rogue1")));
            assertTrue(scn.GetLandspeed(scn.GetLSCard("rogue1")) > 0);
        }
    }
}
